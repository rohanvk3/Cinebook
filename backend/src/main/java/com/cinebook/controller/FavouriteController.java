package com.cinebook.controller;

import com.cinebook.service.FavouriteService;
import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/favourites")
public class FavouriteController {
  private final FavouriteService service;

  public FavouriteController(FavouriteService service) {
    this.service = service;
  }

  @GetMapping
  public List<Integer> mine(Principal p) {
    return service.mine(p);
  }

  @PutMapping("/{id}")
  public void save(Principal p, @PathVariable int id) {
    service.save(p, id);
  }

  @DeleteMapping("/{id}")
  public void delete(Principal p, @PathVariable int id) {
    service.delete(p, id);
  }
}
