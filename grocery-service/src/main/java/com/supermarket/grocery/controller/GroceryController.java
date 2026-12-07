package com.supermarket.grocery.controller;

import com.supermarket.grocery.dto.GroceryRequest;
import com.supermarket.grocery.dto.GroceryResponse;
import com.supermarket.grocery.service.GroceryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController   // HTTP only
@RequestMapping("/api/groceries")
@RequiredArgsConstructor
public class GroceryController {

    private final GroceryService groceryService;

    @PostMapping
    public ResponseEntity<GroceryResponse> create(@Valid @RequestBody GroceryRequest request) {
        GroceryResponse created = groceryService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);   // 201 Created
    }

    @GetMapping
    public ResponseEntity<List<GroceryResponse>> getAll(@RequestParam(required = false) String category) {   // ?category=dairy
        return ResponseEntity.ok(groceryService.getAll(category));  //200 OK

    }

    @GetMapping("/{id}")
    public ResponseEntity<GroceryResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(groceryService.getById(id));  //200 OK, 404 NOT FOUND, 409
    }

    @PutMapping("/{id}")
    public ResponseEntity<GroceryResponse> update(@PathVariable Long id, @Valid @RequestBody GroceryRequest request) {
        return ResponseEntity.ok(groceryService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        groceryService.delete(id);
        return ResponseEntity.noContent().build();          // 204 No Content

    }
}
