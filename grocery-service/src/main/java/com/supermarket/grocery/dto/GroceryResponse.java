package com.supermarket.grocery.dto;

import com.supermarket.grocery.entity.Grocery;
import com.supermarket.grocery.entity.Unit;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;

// Output to client; entity never leaves the service
@Builder
public record GroceryResponse(
        Long id,
        String name,
        String category,
        BigDecimal price,
        Unit unit,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {


    public static GroceryResponse from(Grocery g) {  // input: one entity   → output: one DTO
        return GroceryResponse.builder()
                .id(g.getId())
                .name(g.getName())
                .category(g.getCategory())
                .price(g.getPrice())
                .unit(g.getUnit())
                .active(g.isActive())
                .createdAt(g.getCreatedAt())
                .updatedAt(g.getUpdatedAt())
                .build();
    }
}
