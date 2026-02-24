package com.jumbotail.shipping.service.impl;

import com.jumbotail.shipping.model.TransportMode;
import com.jumbotail.shipping.service.ShippingRateStrategy;
import org.springframework.stereotype.Component;

/**
 * Concrete shipping rate strategies for each transport mode.
 * Each class encapsulates the rate and applicability rules for one mode.
 */
public class ShippingRateStrategies {

    /**
     * Aeroplane strategy — applies for distances > 500km.
     * Rate: 1 Rs/km/kg
     */
    @Component
    public static class AeroplaneStrategy implements ShippingRateStrategy {

        @Override
        public double calculateDistanceCharge(double distanceKm, double weightKg) {
            return TransportMode.AEROPLANE.getRatePerKmPerKg() * distanceKm * weightKg;
        }

        @Override
        public TransportMode getTransportMode() {
            return TransportMode.AEROPLANE;
        }

        @Override
        public boolean isApplicable(double distanceKm) {
            return distanceKm >= 500.0;
        }
    }

    /**
     * Truck strategy — applies for distances 100–500km.
     * Rate: 2 Rs/km/kg
     */
    @Component
    public static class TruckStrategy implements ShippingRateStrategy {

        @Override
        public double calculateDistanceCharge(double distanceKm, double weightKg) {
            return TransportMode.TRUCK.getRatePerKmPerKg() * distanceKm * weightKg;
        }

        @Override
        public TransportMode getTransportMode() {
            return TransportMode.TRUCK;
        }

        @Override
        public boolean isApplicable(double distanceKm) {
            return distanceKm >= 100.0 && distanceKm < 500.0;
        }
    }

    /**
     * Mini Van strategy — applies for distances 0–100km.
     * Rate: 3 Rs/km/kg
     */
    @Component
    public static class MiniVanStrategy implements ShippingRateStrategy {

        @Override
        public double calculateDistanceCharge(double distanceKm, double weightKg) {
            return TransportMode.MINI_VAN.getRatePerKmPerKg() * distanceKm * weightKg;
        }

        @Override
        public TransportMode getTransportMode() {
            return TransportMode.MINI_VAN;
        }

        @Override
        public boolean isApplicable(double distanceKm) {
            return distanceKm >= 0.0 && distanceKm < 100.0;
        }
    }
}
