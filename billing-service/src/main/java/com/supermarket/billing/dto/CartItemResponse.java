package com.supermarket.billing.dto;

import java.math.BigDecimal;

public record CartItemResponse(   // one cart line, same fields cart-service sends
        Long id,
        Long groceryId,
        String groceryName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal totalPrice
) {}
