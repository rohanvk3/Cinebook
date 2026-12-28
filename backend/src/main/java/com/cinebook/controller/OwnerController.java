package com.cinebook.controller;

import com.cinebook.dto.OwnerAssignment;
import com.cinebook.service.OwnerService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/owners")
public class OwnerController {
  private final OwnerService service;

  public OwnerController(OwnerService service) {
    this.service = service;
  }

  @GetMapping
  public List<?> list() {
    return service.list();
  }

  @PostMapping
  public void assign(@Valid @RequestBody OwnerAssignment request) {
    service.assign(request);
  }

  @DeleteMapping("/{id}")
  public void revoke(@PathVariable int id) {
    service.revoke(id);
  }
}
