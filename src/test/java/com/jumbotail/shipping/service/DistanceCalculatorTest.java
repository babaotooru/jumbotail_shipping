package com.jumbotail.shipping.service;

import com.jumbotail.shipping.util.DistanceCalculator;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for the Haversine distance calculator.
 */
class DistanceCalculatorTest {

    @Test
    void testZeroDistanceSamePoint() {
        double distance = DistanceCalculator.calculateDistanceKm(12.99, 77.59, 12.99, 77.59);
        assertThat(distance).isEqualTo(0.0);
    }

    @Test
    void testBangaloreToMumbaiDistance() {
        // Bangalore (12.9716, 77.5946) to Mumbai (19.0760, 72.8777)
        double distance = DistanceCalculator.calculateDistanceKm(12.9716, 77.5946, 19.0760, 72.8777);
        // Actual distance ~842 km — allow ±10km tolerance
        assertThat(distance).isBetween(830.0, 860.0);
    }

    @Test
    void testShortDistance() {
        // Very close coordinates — should be very small distance
        double distance = DistanceCalculator.calculateDistanceKm(12.99, 77.59, 12.991, 77.591);
        assertThat(distance).isGreaterThanOrEqualTo(0.0);
        assertThat(distance).isLessThan(1.0);
    }
}
