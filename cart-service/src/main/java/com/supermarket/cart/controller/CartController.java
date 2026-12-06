package com.supermarket.cart.controller;

import com.supermarket.cart.dto.CartItemRequest;
import com.supermarket.cart.dto.CartItemResponse;
import com.supermarket.cart.dto.CartResponse;
import com.supermarket.cart.dto.UpdateQuantityRequest;
import com.supermarket.cart.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController                  // HTTP only
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    // POST /api/cart -> 201 if new item, 200 if quantity increased
    @PostMapping
    public ResponseEntity<CartItemResponse> addItem(@Valid @RequestBody CartItemRequest request) {
        boolean alreadyInCart = cartService.isInCart(request.groceryId());
        CartItemResponse item = cartService.addItem(request);

        if (alreadyInCart) {
            return ResponseEntity.ok(item);                              // 200
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(item);     // 201
    }

    // GET /api/cart -> all items + cart total
    @GetMapping
    public ResponseEntity<CartResponse> getCart() {
        CartResponse cart = cartService.getCart();
        return ResponseEntity.ok(cart);
    }

    // PUT /api/cart/5 -> change quantity
    @PutMapping("/{id}")
    public ResponseEntity<CartItemResponse> updateQuantity(@PathVariable Long id,
                                                           @Valid @RequestBody UpdateQuantityRequest request) {
        CartItemResponse updated = cartService.updateQuantity(id, request);
        return ResponseEntity.ok(updated);
    }

    // DELETE /api/cart/5 -> remove one item, 204
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeItem(@PathVariable Long id) {
        cartService.removeItem(id);
        return ResponseEntity.noContent().build();
    }

    // DELETE /api/cart -> clear whole cart, 204 (billing uses this)
    @DeleteMapping
    public ResponseEntity<Void> clearCart() {
        cartService.clearCart();
        return ResponseEntity.noContent().build();
    }
}