package com.supermarket.billing.exception;

public class BadRequestException extends RuntimeException {   //empty cart -> 400

    public BadRequestException(String message) {
        super(message);
    }
}