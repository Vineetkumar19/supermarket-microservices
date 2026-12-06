package com.supermarket.stock.dto;

public record GroceryResponse (
        Long id,
        String name,
        boolean active
) {}
