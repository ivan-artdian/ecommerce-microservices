package com.ecommerce.order.domain.exception;

public class OutOfStockException extends RuntimeException {
    public OutOfStockException(String message) { super(message); }
}
