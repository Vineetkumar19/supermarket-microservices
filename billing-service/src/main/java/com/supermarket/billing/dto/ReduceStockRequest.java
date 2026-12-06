package com.supermarket.billing.dto;

public record ReduceStockRequest(  // sent to PUT /api/stocks/reduce
        Long groceryId,
        Integer quantity
) {}
