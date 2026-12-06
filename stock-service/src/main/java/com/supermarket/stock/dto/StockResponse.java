package com.supermarket.stock.dto;

import com.supermarket.stock.entity.Stock;
import lombok.Builder;

import java.time.Instant;

@Builder
public record StockResponse (
        Long id,
        Long groceryId,
        String location,
        int quantity,
        Instant lastUpdated
) {
    public static StockResponse from(Stock s){  // entity -> response in one place
        return StockResponse.builder()
                .id(s.getId())
                .groceryId(s.getGroceryId())
                .location(s.getLocation())
                .quantity(s.getQuantity())
                .lastUpdated(s.getLastUpdated())
                .build();
    }

}


