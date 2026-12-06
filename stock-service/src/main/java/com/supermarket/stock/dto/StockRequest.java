package com.supermarket.stock.dto;

import jakarta.validation.constraints.*;

public record StockRequest (

    @NotNull @Positive
    Long groceryId,    // must exist in grocery-service (checked via Feign)

    @NotBlank @Size(max = 150)
    String location,   // matches VARCHAR(150)

    @NotNull @PositiveOrZero
    Integer quantity   // 0 allowed, negative not
) {}
