package com.ha.api.order;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String product, int available, int requested) {
        super(product + " has " + available + " available; " + requested + " requested.");
    }
}