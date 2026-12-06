package com.supermarket.cart.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "cart_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)   // JPA needs it; outsiders use builder
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "grocery_id", nullable = false, unique = true)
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
    private CartItem(Long groceryId, String groceryName, int quantity, BigDecimal unitPrice) {
        this.groceryId = groceryId;
        this.groceryName = groceryName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        calculateTotal();                 // total is never passed in, always calculated
    }

    // same item added again -> 2 milk + 3 milk = 5 milk
    public void increaseQuantity(int extraQuantity) {
        this.quantity = this.quantity + extraQuantity;
        calculateTotal();
    }

    // set exact quantity
    public void changeQuantity(int newQuantity) {
        this.quantity = newQuantity;
        calculateTotal();
    }

    // total = quantity x unit price
    private void calculateTotal() {
        BigDecimal quantityAsDecimal = BigDecimal.valueOf(this.quantity);
        this.totalPrice = this.unitPrice.multiply(quantityAsDecimal);
    }
}
