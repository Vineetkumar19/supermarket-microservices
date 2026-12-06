package com.supermarket.grocery.service;

import com.supermarket.grocery.dto.GroceryRequest;
import com.supermarket.grocery.dto.GroceryResponse;

import java.util.List;

// Contract; controller depends on this, not the impl
public interface GroceryService {

    List<GroceryResponse> getAll(String category);

    GroceryResponse getById(Long id);

    GroceryResponse create(GroceryRequest request);

    GroceryResponse update(Long id, GroceryRequest request);

    void delete(Long id);
}
