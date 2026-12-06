package com.supermarket.stock.dto;

public record ReduceStockRequest(   // one bill line: which grocery, how many sold
              Long groceryId,
             Integer quantity
) {}
