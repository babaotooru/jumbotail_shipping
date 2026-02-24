package com.jumbotail.shipping.model;

/**
 * Delivery speed options available to customers.
 * Each tier adds different charges on top of the base shipping cost.
 */
public enum DeliverySpeed {

    /**
     * Standard delivery:
     * Rs 10 flat courier charge + calculated shipping charge
     */
    STANDARD(10.0, 0.0),

    /**
     * Express delivery:
     * Rs 10 flat courier charge + Rs 1.2 per kg extra + calculated shipping charge
     */
    EXPRESS(10.0, 1.2);

    /** Fixed courier handling charge in Rs */
    private final double flatCourierCharge;

    /** Extra charge per kg for faster delivery */
    private final double expressRatePerKg;

    DeliverySpeed(double flatCourierCharge, double expressRatePerKg) {
        this.flatCourierCharge = flatCourierCharge;
        this.expressRatePerKg = expressRatePerKg;
    }

    public double getFlatCourierCharge() {
        return flatCourierCharge;
    }

    public double getExpressRatePerKg() {
        return expressRatePerKg;
    }

    /**
     * Parses a string to DeliverySpeed, case-insensitive.
     */
    public static DeliverySpeed fromString(String value) {
        try {
            return DeliverySpeed.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid delivery speed: '" + value + "'. Accepted values: STANDARD, EXPRESS"
            );
        }
    }
}
