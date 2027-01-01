package com.ha.api.order;

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(String reference) {
        super("Order " + reference + " was not found.");
    }
}
