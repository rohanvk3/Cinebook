package com.cinebook.service;

import static org.springframework.http.HttpStatus.BAD_GATEWAY;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;
import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;

import com.cinebook.dto.TmdbResult;
import com.cinebook.entity.ImportedMovie;
import com.cinebook.repository.TmdbRepository;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.StringJoiner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TmdbService {

  private final TmdbRepository repository;
  private final RestClient client;

  TmdbService(TmdbRepository repository, @Value("${TMDB_READ_TOKEN:}") String token) {
    this.repository = repository;
    var factory = new SimpleClientHttpRequestFactory();
    factory.setConnectTimeout(4000);
    factory.setReadTimeout(8000);
    client =
        token.isBlank()
            ? null
            : RestClient.builder()
                .baseUrl("https://api.themoviedb.org/3")
                .requestFactory(factory)
                .defaultHeaders(h -> h.setBearerAuth(token.strip()))
                .build();
  }

  public String checkConnection() {
    if (!configured()) return "Not configured";
    try {
      return get("/authentication", "").path("success").asBoolean()
          ? "Connected"
          : "Check read token";
    } catch (ResponseStatusException e) {
      return "Check read token or network";
    }
  }

  boolean configured() {
    return client != null;
  }

  JsonNode get(String path, Object parameter) {
    if (client == null)
      throw new ResponseStatusException(
          SERVICE_UNAVAILABLE,
          "Set TMDB_READ_TOKEN on the backend and restart CineBook to enable search.");
    try {
      return Objects.requireNonNull(
          client.get().uri(path, parameter).retrieve().body(JsonNode.class));
    } catch (RestClientException | NullPointerException ex) {
      throw new ResponseStatusException(
          BAD_GATEWAY, "TMDB request failed. Check the token and network, then retry.");
    }
  }

  static String poster(JsonNode movie) {
    String path = movie.path("poster_path").asText("");
    return path.matches("/[a-zA-Z0-9_-]+[.](jpg|png)")
        ? "https://image.tmdb.org/t/p/w500" + path
        : "";
  }

  static String trailer(JsonNode movie) {
    for (var v : movie.path("videos").path("results")) {
      String key = v.path("key").asText();
      if (v.path("official").asBoolean()
          && "Trailer".equals(v.path("type").asText())
          && "YouTube".equals(v.path("site").asText())
          && key.matches("[a-zA-Z0-9_-]{11}")) return key;
    }
    return null;
  }

  public List<TmdbResult> search(String q) {
    if (q.isBlank() || q.length() > 100)
      throw new ResponseStatusException(BAD_REQUEST, "Enter a film title");
    List<TmdbResult> list = new ArrayList<>();
    for (var m : get("/search/movie?include_adult=false&query={q}", q.strip()).path("results")) {
      if (!m.path("adult").asBoolean() && m.path("id").asInt() > 0)
        list.add(
            new TmdbResult(
                m.path("id").asInt(),
                m.path("title").asText(),
                m.path("release_date").asText(""),
                poster(m)));
    }
    return list;
  }

  static String names(JsonNode rows, String job, int max) {
    StringJoiner out = new StringJoiner(", ");
    for (var row : rows) {
      if (job != null && !job.equals(row.path("job").asText())) continue;
      String name = row.path("name").asText("");
      if (!name.isBlank() && name.length() + out.length() + (out.length() == 0 ? 0 : 2) <= max)
        out.add(name);
    }
    return out.length() == 0 ? "Unlisted" : out.toString();
  }

  static String portraits(JsonNode cast) {
    var images = com.fasterxml.jackson.databind.node.JsonNodeFactory.instance.objectNode();
    for (var actor : cast) {
      String path = actor.path("profile_path").asText("");
      String name = actor.path("name").asText("");
      if (!name.isBlank() && name.length() <= 100 && path.matches("/[a-zA-Z0-9_-]+[.](jpg|png)"))
        images.put(name, "https://image.tmdb.org/t/p/w185" + path);
      if (images.size() >= 12) break;
    }
    return images.toString();
  }

  public void refreshPhotos(int id) {
    if (repository.findMovie(id).isEmpty())
      throw new ResponseStatusException(NOT_FOUND, "Import this film first.");
    var m = get("/movie/{id}?append_to_response=credits", id);
    if (m.path("id").asInt() != id
        || m.path("adult").asBoolean()
        || !m.path("credits").path("cast").isArray())
      throw new ResponseStatusException(UNPROCESSABLE_ENTITY, "No cast information available.");
    repository.updatePortraits(portraits(m.path("credits").path("cast")), id);
  }

  public Map<?, ?> add(int id) {
    return insert(id, get("/movie/{id}?append_to_response=credits,videos", id));
  }

  Map<?, ?> insert(int id, JsonNode m) {
    int minutes = m.path("runtime").asInt();
    String title = m.path("title").asText("").strip();
    if (id <= 0
        || id != m.path("id").asInt()
        || m.path("adult").asBoolean()
        || title.isEmpty()
        || title.length() > 80
        || minutes < 1
        || minutes > 240)
      throw new ResponseStatusException(
          UNPROCESSABLE_ENTITY, "This title or runtime is unsupported. Check the film details.");
    String overview = m.path("overview").asText("");
    String language =
        Locale.forLanguageTag(m.path("original_language").asText(""))
            .getDisplayLanguage(Locale.ENGLISH);
    var credits = m.path("credits");
    var result =
        repository.insertMovie(
            new ImportedMovie(
                id,
                title,
                names(m.path("genres"), null, 50),
                language.isBlank() ? "Unknown" : language,
                minutes,
                overview.isBlank()
                    ? "Synopsis unavailable."
                    : overview.substring(0, Math.min(overview.length(), 1000)),
                names(credits.path("crew"), "Director", 100),
                names(credits.path("cast"), null, 250),
                poster(m),
                trailer(m),
                m.path("vote_average").asDouble(),
                m.path("vote_count").asInt(),
                portraits(credits.path("cast"))));
    if (result.isEmpty())
      throw new ResponseStatusException(CONFLICT, "This film or title already exists in Movies.");
    return result.get(0);
  }
}
