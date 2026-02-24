package com.jumbotail.shipping.exception;

/**
 * Thrown when a shipping charge cannot be calculated due to business rule violations,
 * e.g., no active warehouses, unsupported delivery location.
 */
public class ShippingCalculationException extends RuntimeException {
    public ShippingCalculationException(String message) {
        super(message);
    }
}
