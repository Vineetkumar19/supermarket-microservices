package com.supermarket.grocery.service;


import com.supermarket.grocery.dto.GroceryRequest;
import com.supermarket.grocery.dto.GroceryResponse;

import java.util.List;

// Contract; controller depends on this, not the impl
public interface GroceryService {

    List<GroceryResponse> getAll(String category);              // all active products, or only this category if given

    GroceryResponse getById(Long id);                             // one active product, 404 if missing

    GroceryResponse create(GroceryRequest request);               // save new product, 409 if name exists

    GroceryResponse update(Long id, GroceryRequest request);      // change all 4 fields of this id

    void delete(Long id);                                         // soft delete (is_active = false), nothing to return
}
