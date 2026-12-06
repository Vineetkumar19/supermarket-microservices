package com.supermarket.billing.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(        // GET /api/cart answer
        List<CartItemResponse> items,
        BigDecimal cartTotal
) {}
