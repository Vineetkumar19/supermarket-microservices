package com.supermarket.grocery.dto;

import com.supermarket.grocery.entity.Unit;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

// Input from client: no id, no dates, no active flag
public record
GroceryRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Size(max = 100) String category,
        @NotNull @DecimalMin("0.01") @Digits(integer = 8, fraction = 2) BigDecimal price,   // matches DECIMAL(10,2)
        @NotNull Unit unit   // invalid value -> 400
) {
}
