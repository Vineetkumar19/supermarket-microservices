package com.supermarket.billing.exception;

public class InsufficientStockException extends RuntimeException {   // 409

    public InsufficientStockException(String message) {
        super(message);
    }
}