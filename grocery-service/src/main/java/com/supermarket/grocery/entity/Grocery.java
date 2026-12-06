package com.supermarket.grocery.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "groceries")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)    // for JPA only, not for us
// No @Setter/@Data: state changes only through methods below
public class Grocery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)    // DB generates id (BIGSERIAL)
    private Long id;

    @Column(nullable = false, unique = true, length = 255)
    private String name;

    @Column(nullable = false, length = 100)
    private String category;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;                               // BigDecimal for money, never double

    @Enumerated(EnumType.STRING)                            // store "KG", not 0/1/2
    @Column(nullable = false, length = 10)
    private Unit unit;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;                          // soft delete flag

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Builder                                                // id/dates not settable by caller
    private Grocery(String name, String category, BigDecimal price, Unit unit) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.unit = unit;
    }

    public void update(String name, String category, BigDecimal price, Unit unit) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.unit = unit;
    }

    // Soft delete: keep row for old bills and stock
    public void deactivate() {
        this.active = false;
    }
}
