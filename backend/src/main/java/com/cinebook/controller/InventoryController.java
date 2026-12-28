package com.cinebook.controller;

import com.cinebook.dto.InventoryChange;
import com.cinebook.dto.InventoryItem;
import com.cinebook.service.InventoryService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/stock")
public class InventoryController {

  private final InventoryService stock;

  InventoryController(InventoryService stock) {

    this.stock = stock;
  }

  @GetMapping("/{venue}")
  public List<InventoryItem> list(@PathVariable int venue) {

    return stock.view(venue);
  }

  @PutMapping("/{venue}/{id}")
  public InventoryItem edit(
      @PathVariable int venue, @PathVariable String id, @RequestBody InventoryChange body) {

    return stock.edit(venue, id, body);
  }
}
