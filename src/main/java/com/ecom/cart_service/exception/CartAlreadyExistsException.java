package com.ecom.cart_service.exception;

public class CartAlreadyExistsException  extends RuntimeException {
    public CartAlreadyExistsException(String message) {
        super(message);
    }
}
