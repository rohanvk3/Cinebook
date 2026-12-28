package com.cinebook.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.cinebook.repository.TmdbRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

class TmdbTest {

  @Test
  void retainOnlyValidPortraitPaths() throws Exception {
    var mapper = new ObjectMapper();
    var data =
        mapper.readTree(
            """
[{"name":"Actor","profile_path":"/profile.jpg"},{"name":"Missing","profile_path":null},{"name":"Other","profile_path":"https://example.com/not-tmdb.png"}]
""");
    var images = mapper.readTree(TmdbService.portraits(data));
    assertEquals(1, images.size());
    assertEquals("https://image.tmdb.org/t/p/w185/profile.jpg", images.get("Actor").asText());
  }

  @Test
  void importsOfficialTrailerAndPosterOnly() throws Exception {
    var data =
        new ObjectMapper()
            .readTree(
                """
{"id":42,"title":"Test Movie","runtime":119,"poster_path":"/a.jpg","original_language":"hi",
 "credits":{"crew":[{"name":"Rani","job":"Director"}]},
 "videos":{"results":[
 {"type":"Teaser","site":"YouTube","official":true,"key":"abcdefghijk"},
 {"type":"Trailer","site":"YouTube","official":false,"key":"abcdefghijk"},
 {"type":"Trailer","site":"YouTube","official":true,"key":"https://abc"},
 {"type":"Trailer","site":"YouTube","official":true,"key":"aB1_cD2-eF3"}]}}
""");
    assertEquals("aB1_cD2-eF3", TmdbService.trailer(data));
    assertEquals("https://image.tmdb.org/t/p/w500/a.jpg", TmdbService.poster(data));
    assertEquals("Rani", TmdbService.names(data.path("credits").path("crew"), "Director", 100));
    assertEquals("", TmdbService.poster(data.path("credits")));
    assertNull(TmdbService.trailer(data.path("credits")));
    JdbcTemplate db =
        new JdbcTemplate() {
          @Override
          public List<Map<String, Object>> queryForList(String sql, Object... args) {
            assertEquals("Hindi", args[3]);
            assertEquals("aB1_cD2-eF3", args[9]);
            return List.of(Map.of("id", 1));
          }
        };
    TmdbService tmdb =
        new TmdbService(new TmdbRepository(db), "") {
          @Override
          JsonNode get(String path, Object id) {
            return data;
          }
        };
    assertEquals(1, tmdb.add(42).get("id"));
    assertThrows(
        ResponseStatusException.class,
        () -> new TmdbService(new TmdbRepository(db), "").search("Test Movie"));
  }
}
