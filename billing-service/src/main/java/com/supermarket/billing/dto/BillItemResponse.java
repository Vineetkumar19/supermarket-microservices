package com.supermarket.billing.dto;

import com.supermarket.billing.entity.BillingHistoryItem;

import java.math.BigDecimal;

public record BillItemResponse(    // one line on the bill
        Long groceryId,
        String groceryName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal totalPrice
) {
    public static BillItemResponse from(BillingHistoryItem item) {   // entity -> response
        return new BillItemResponse(
                item.getGroceryId(),
                item.getGroceryName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getTotalPrice()
        );
    }
}
