package com.cinebook.service;

import static org.springframework.http.HttpStatus.CONFLICT;

import com.cinebook.dto.OwnerAssignment;
import com.cinebook.repository.OwnerRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OwnerService {

  private final OwnerRepository repository;

  OwnerService(OwnerRepository repository) {
    this.repository = repository;
  }

  public List<?> list() {
    return repository.listOwners();
  }

  public void assign(OwnerAssignment request) {
    int changed = repository.assign(request.theatre(), request.email().toLowerCase(Locale.ROOT));
    if (changed == 0)
      throw new ResponseStatusException(
          CONFLICT,
          "Choose an existing cinema and a registered customer outside the demo accounts.");
  }

  public void revoke(int id) {
    if (repository.revoke(id) == 0)
      throw new ResponseStatusException(CONFLICT, "Choose an assigned non-demo account.");
  }
}
