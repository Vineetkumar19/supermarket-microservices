package com.supermarket.cart.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(
        List<CartItemResponse> items,   // all lines
        BigDecimal cartTotal            // sum of all total_price
) {}