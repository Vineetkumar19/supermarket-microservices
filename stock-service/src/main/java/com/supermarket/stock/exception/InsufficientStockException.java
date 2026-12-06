package com.supermarket.stock.exception;

public class InsufficientStockException  extends RuntimeException{

    // selling more than we have -> 409
    public InsufficientStockException(String message){
        super(message);
    }
}
