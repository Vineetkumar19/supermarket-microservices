package com.supermarket.billing.client;

import com.supermarket.billing.dto.CartResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "cart-service", url = "${services.cart.url}")
public interface CartClient {

    @GetMapping("/api/cart")
    CartResponse getCart();      // read cart items

    @DeleteMapping("/api/cart")
    void clearCart();            // empty cart after bill is saved
}