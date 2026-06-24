package com.ecommerce.product.domain.exception;

public class InvalidProductDataException extends RuntimeException {
    public InvalidProductDataException(String message) { super(message); }
}
