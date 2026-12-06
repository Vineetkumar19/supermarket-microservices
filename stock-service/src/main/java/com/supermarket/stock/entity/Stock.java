package com.supermarket.stock.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name ="stocks")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)  //JPA needs it; outsiders use builder

public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "grocery_id", nullable = false )
    private Long groceryId;  // plain id, verified via Feign

    @Column(nullable = false, length = 150)
    private String location;

    @Column(nullable = false)
    private int quantity;

    @UpdateTimestamp
    @Column(name = "last_updated", nullable = false)    // auto-set on insert and every update
    private Instant lastUpdated;

    @Builder
    private Stock(Long groceryId, String location, int quantity){
        this.groceryId = groceryId;
        this.location = location;
        this.quantity = quantity;
    }

    public void update(String location, int quantity){
        this.location = location;
        this.quantity = quantity;
    }

    public void reduce(int soldQty){
        this.quantity -= soldQty;
    }
}
