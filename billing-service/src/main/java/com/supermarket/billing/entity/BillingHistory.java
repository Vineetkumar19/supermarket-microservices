package com.supermarket.billing.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "billing_history")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)   // JPA needs it; outsiders use builder
public class BillingHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "total_items", nullable = false)
    private int totalItems;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @CreationTimestamp      // set once when bill is saved
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Builder
    private BillingHistory(int totalItems, BigDecimal totalAmount) {
        this.totalItems = totalItems;
        this.totalAmount = totalAmount;
    }
}
