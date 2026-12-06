package com.supermarket.cart.service;

import com.supermarket.cart.dto.CartItemRequest;
import com.supermarket.cart.dto.CartItemResponse;
import com.supermarket.cart.dto.CartResponse;
import com.supermarket.cart.dto.UpdateQuantityRequest;

public interface CartService {

    boolean isInCart(Long groceryId);    // controller uses it: 201 new or 200 increased

    CartItemResponse addItem(CartItemRequest request);

    CartResponse getCart();           // all items + cart total

    CartItemResponse updateQuantity(Long id, UpdateQuantityRequest request);

    void removeItem(Long id);

    void clearCart();            // billing calls this after checkout
}