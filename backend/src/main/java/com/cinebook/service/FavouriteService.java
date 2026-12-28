package com.cinebook.service;

import com.cinebook.repository.FavouriteRepository;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FavouriteService {

  private final FavouriteRepository repository;

  FavouriteService(FavouriteRepository repository) {
    this.repository = repository;
  }

  public List<Integer> mine(Principal p) {
    return repository.theatres(Integer.parseInt(p.getName()));
  }

  public void save(Principal p, int id) {
    if (repository.save(Integer.parseInt(p.getName()), id) == 0 && !mine(p).contains(id))
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cinema no longer available");
  }

  public void delete(Principal p, int id) {
    repository.remove(Integer.parseInt(p.getName()), id);
  }
}
