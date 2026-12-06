package com.supermarket.cart.dto;

import com.supermarket.cart.entity.CartItem;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record CartItemResponse(
        Long id,
        Long groceryId,
        String groceryName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal totalPrice
) {
    public static CartItemResponse from(CartItem item) {   // entity -> response in one place
        return CartItemResponse.builder()
                .id(item.getId())
                .groceryId(item.getGroceryId())
                .groceryName(item.getGroceryName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .totalPrice(item.getTotalPrice())
                .build();
    }
}