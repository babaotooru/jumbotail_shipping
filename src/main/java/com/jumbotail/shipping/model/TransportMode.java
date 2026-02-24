package com.jumbotail.shipping.model;

/**
 * Transport modes available for shipping.
 * Mode is determined by distance from warehouse to customer.
 */
public enum TransportMode {
    /**
     * Used for distances > 500km.
     * Rate: 1 Rs per km per kg
     */
    AEROPLANE(1.0, 500.0, Double.MAX_VALUE),

    /**
     * Used for distances between 100km and 500km.
     * Rate: 2 Rs per km per kg
     */
    TRUCK(2.0, 100.0, 500.0),

    /**
     * Used for distances 0-100km.
     * Rate: 3 Rs per km per kg
     */
    MINI_VAN(3.0, 0.0, 100.0);

    /** Rate in Rs per km per kg */
    private final double ratePerKmPerKg;
    private final double minDistanceKm;
    private final double maxDistanceKm;

    TransportMode(double ratePerKmPerKg, double minDistanceKm, double maxDistanceKm) {
        this.ratePerKmPerKg = ratePerKmPerKg;
        this.minDistanceKm = minDistanceKm;
        this.maxDistanceKm = maxDistanceKm;
    }

    public double getRatePerKmPerKg() {
        return ratePerKmPerKg;
    }

    /**
     * Determines the appropriate transport mode based on distance.
     *
     * @param distanceKm distance in kilometers
     * @return applicable TransportMode
     */
    public static TransportMode fromDistance(double distanceKm) {
        for (TransportMode mode : values()) {
            if (distanceKm >= mode.minDistanceKm && distanceKm < mode.maxDistanceKm) {
                return mode;
            }
        }
        // Fallback: aeroplane for any distance >= 500
        return AEROPLANE;
    }
}
