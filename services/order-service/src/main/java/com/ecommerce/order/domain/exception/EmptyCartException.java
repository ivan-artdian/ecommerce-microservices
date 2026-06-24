package com.ecommerce.order.domain.exception;

public class EmptyCartException extends RuntimeException {
    public EmptyCartException(String message) { super(message); }
}
