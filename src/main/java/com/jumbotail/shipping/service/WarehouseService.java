package com.jumbotail.shipping.service;

import com.jumbotail.shipping.dto.NearestWarehouseResponse;
import com.jumbotail.shipping.exception.ResourceNotFoundException;
import com.jumbotail.shipping.exception.ShippingCalculationException;
import com.jumbotail.shipping.model.Seller;
import com.jumbotail.shipping.model.Warehouse;
import com.jumbotail.shipping.repository.SellerRepository;
import com.jumbotail.shipping.repository.WarehouseRepository;
import com.jumbotail.shipping.util.DistanceCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * Service for warehouse-related operations.
 * Finds the nearest active warehouse to a given seller using Haversine distance.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final SellerRepository sellerRepository;

    /**
     * Finds the nearest active warehouse to a seller.
     * Result is cached by sellerId for 60 seconds (warehouse locations rarely change).
     *
     * @param sellerId ID of the seller
     * @return NearestWarehouseResponse with warehouse details and distance
     */
    @Cacheable(value = "nearestWarehouse", key = "#sellerId")
    public NearestWarehouseResponse findNearestWarehouse(Long sellerId) {
        log.info("Finding nearest warehouse for seller ID: {}", sellerId);

        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("Seller not found with ID: " + sellerId));

        List<Warehouse> activeWarehouses = warehouseRepository.findByActiveTrue();
        if (activeWarehouses.isEmpty()) {
            throw new ShippingCalculationException("No active warehouses available in the system.");
        }

        // Find warehouse with minimum Haversine distance from seller
        Warehouse nearest = activeWarehouses.stream()
                .min(Comparator.comparingDouble(w ->
                        DistanceCalculator.calculateDistanceKm(
                                seller.getLatitude(), seller.getLongitude(),
                                w.getLatitude(), w.getLongitude()
                        )
                ))
                .orElseThrow(() -> new ShippingCalculationException("Could not determine nearest warehouse."));

        double distanceKm = DistanceCalculator.calculateDistanceKm(
                seller.getLatitude(), seller.getLongitude(),
                nearest.getLatitude(), nearest.getLongitude()
        );

        log.info("Nearest warehouse for seller {}: {} ({:.2f} km)", sellerId, nearest.getName(), distanceKm);

        return NearestWarehouseResponse.builder()
                .warehouseId(nearest.getId())
                .warehouseName(nearest.getName())
                .warehouseLocation(NearestWarehouseResponse.LocationDto.builder()
                        .lat(nearest.getLatitude())
                        .lng(nearest.getLongitude())
                        .build())
                .distanceFromSellerKm(Math.round(distanceKm * 100.0) / 100.0)
                .build();
    }

    /**
     * Retrieves a warehouse by ID.
     */
    public Warehouse getWarehouseById(Long warehouseId) {
        return warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found with ID: " + warehouseId));
    }
}
