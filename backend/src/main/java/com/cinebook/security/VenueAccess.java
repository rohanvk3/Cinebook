package com.cinebook.security;

import com.cinebook.repository.OwnerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/** All shared business endpoints check the authenticated account's current assignment. */
@Component
public class VenueAccess {

  private final OwnerRepository repository;

  VenueAccess(OwnerRepository repository) {
    this.repository = repository;
  }

  public Integer restrict(Integer requested) {
    var auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("SCOPE_ADMIN")))
      return requested;
    var rows = repository.ownedTheatre(Integer.parseInt(auth.getName()));
    if (rows.isEmpty() || (requested != null && !requested.equals(rows.get(0))))
      throw new ResponseStatusException(
          HttpStatus.FORBIDDEN, "This cinema is outside your assignment");
    return rows.get(0);
  }
}
