package com.supermarket.cart.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CartItemRequest(

        @NotNull @Positive
        Long groceryId,          // which item

        @NotNull @Positive
        Integer quantity         // how many to add
) {}