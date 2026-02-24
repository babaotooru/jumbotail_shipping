package com.jumbotail.shipping.exception;

/**
 * Thrown when a requested entity (Customer, Seller, Product, Warehouse) is not found.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
