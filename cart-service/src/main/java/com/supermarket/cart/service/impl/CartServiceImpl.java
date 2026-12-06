package com.supermarket.cart.service.impl;

import com.supermarket.cart.client.GroceryClient;
import com.supermarket.cart.dto.CartItemRequest;
import com.supermarket.cart.dto.CartItemResponse;
import com.supermarket.cart.dto.CartResponse;
import com.supermarket.cart.dto.GroceryResponse;
import com.supermarket.cart.dto.UpdateQuantityRequest;
import com.supermarket.cart.entity.CartItem;
import com.supermarket.cart.exception.ResourceNotFoundException;
import com.supermarket.cart.repository.CartItemRepository;
import com.supermarket.cart.service.CartService;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CartServiceImpl implements CartService {

    private final CartItemRepository cartItemRepository;   // talks to DB
    private final GroceryClient groceryClient;             // talks to grocery-service

    @Override
    public boolean isInCart(Long groceryId) {
        Optional<CartItem> existing = cartItemRepository.findByGroceryId(groceryId);
        return existing.isPresent();
    }

    @Override
    @Transactional
    public CartItemResponse addItem(CartItemRequest request) {
        Long groceryId = request.groceryId();
        int quantity = request.quantity();

        // 1. already in cart? -> just increase quantity
        Optional<CartItem> existing = cartItemRepository.findByGroceryId(groceryId);
        if (existing.isPresent()) {
            CartItem item = existing.get();
            item.increaseQuantity(quantity);               // 2 milk + 3 milk = 5 milk
            cartItemRepository.flush();                     // dirty checking -> UPDATE
            log.info("Increased grocery {} in cart to {}", groceryId, item.getQuantity());
            return CartItemResponse.from(item);
        }

        // 2. new item -> ask grocery-service for name and price
        GroceryResponse grocery = fetchGrocery(groceryId);

        // 3. save new cart line
        CartItem newItem = CartItem.builder()
                .groceryId(groceryId)
                .groceryName(grocery.name())
                .quantity(quantity)
                .unitPrice(grocery.price())
                .build();
        CartItem saved = cartItemRepository.saveAndFlush(newItem);

        log.info("Added grocery {} to cart", groceryId);
        return CartItemResponse.from(saved);
    }

    @Override
    public CartResponse getCart() {
        List<CartItem> items = cartItemRepository.findAllByOrderByIdAsc();

        List<CartItemResponse> responses = new ArrayList<>();
        BigDecimal cartTotal = BigDecimal.ZERO;

        for (int i = 0; i < items.size(); i++) {
            CartItem item = items.get(i);
            responses.add(CartItemResponse.from(item));
            cartTotal = cartTotal.add(item.getTotalPrice());   // add each line total
        }
        return new CartResponse(responses, cartTotal);
    }

    @Override
    @Transactional
    public CartItemResponse updateQuantity(Long id, UpdateQuantityRequest request) {
        CartItem item = findItemOrThrow(id);
        item.changeQuantity(request.quantity());           // total recalculated inside entity
        cartItemRepository.flush();
        return CartItemResponse.from(item);
    }

    @Override
    @Transactional
    public void removeItem(Long id) {
        CartItem item = findItemOrThrow(id);
        cartItemRepository.delete(item);
    }

    @Override
    @Transactional
    public void clearCart() {
        cartItemRepository.deleteAll();
        log.info("Cart cleared");
    }

    // find cart line by id, or 404
    private CartItem findItemOrThrow(Long id) {
        Optional<CartItem> found = cartItemRepository.findById(id);
        if (found.isEmpty()) {
            throw new ResourceNotFoundException("Cart item", id);
        }
        return found.get();
    }


    // if it is down, FeignException goes to GlobalExceptionHandler -> 503
    private GroceryResponse fetchGrocery(Long groceryId) {
        try {
            return groceryClient.getById(groceryId);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Grocery", groceryId);
        }
    }
}