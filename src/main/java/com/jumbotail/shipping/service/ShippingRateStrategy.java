package com.jumbotail.shipping.service;

import com.jumbotail.shipping.model.TransportMode;

/**
 * Strategy interface for shipping rate calculation.
 * Allows easy extension for new transport modes or rate structures
 * without modifying existing code (Open/Closed Principle).
 */
public interface ShippingRateStrategy {

    /**
     * Calculates the distance-based shipping charge.
     *
     * @param distanceKm  distance from warehouse to customer in km
     * @param weightKg    chargeable weight of the product in kg
     * @return calculated shipping charge in Rs
     */
    double calculateDistanceCharge(double distanceKm, double weightKg);

    /**
     * Returns the transport mode this strategy applies to.
     */
    TransportMode getTransportMode();

    /**
     * Returns true if this strategy is applicable for the given distance.
     */
    boolean isApplicable(double distanceKm);
}
