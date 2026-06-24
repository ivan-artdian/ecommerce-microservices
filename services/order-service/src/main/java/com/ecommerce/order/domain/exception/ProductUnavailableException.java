package com.ecommerce.order.domain.exception;

public class ProductUnavailableException extends RuntimeException {
    public ProductUnavailableException(String message) { super(message); }
}
