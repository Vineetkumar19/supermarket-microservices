package com.supermarket.cart.repository;

import com.supermarket.cart.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem,Long> {

    // all cart items,
    List<CartItem> findAllByOrderByIdAsc();

    // is this grocery already in cart? -> used for same item again, increase quantity
    Optional<CartItem> findByGroceryId(Long groceryId);
}


