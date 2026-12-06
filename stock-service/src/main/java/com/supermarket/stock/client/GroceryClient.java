package com.supermarket.stock.client;

import com.supermarket.stock.dto.GroceryResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "grocery-service", url ="${services.grocery.url}")
public interface GroceryClient {

    @GetMapping("/api/groceries/{id}")
    GroceryResponse getById(@PathVariable("id") Long id);
}
