package com.supermarket.cart.dto;

import java.math.BigDecimal;

public record GroceryResponse(  // only the fields cart needs;

    Long id,
    String name,   // cart_items.grocery_name
    BigDecimal price   // cart_items.unit_price

) {}
