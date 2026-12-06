package com.supermarket.billing.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "billing_history_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BillingHistoryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "billing_history_id", nullable = false)
    private Long billingHistoryId;
    @Column(name = "grocery_id", nullable = false)
    private Long groceryId;

    @Column(name = "grocery_name", nullable = false)
    private String groceryName;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @Builder
    private BillingHistoryItem(Long billingHistoryId, Long groceryId, String groceryName,
                               int quantity, BigDecimal unitPrice) {
        this.billingHistoryId = billingHistoryId;
        this.groceryId = groceryId;
        this.groceryName = groceryName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;

        // total = quantity x unit price
        BigDecimal quantityAsDecimal = BigDecimal.valueOf(quantity);
        this.totalPrice = unitPrice.multiply(quantityAsDecimal);
    }
}