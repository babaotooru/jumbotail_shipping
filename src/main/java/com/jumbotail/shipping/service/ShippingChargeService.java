package com.jumbotail.shipping.service;

import com.jumbotail.shipping.dto.NearestWarehouseResponse;
import com.jumbotail.shipping.dto.ShippingCalculationRequest;
import com.jumbotail.shipping.dto.ShippingChargeResponse;
import com.jumbotail.shipping.exception.ResourceNotFoundException;
import com.jumbotail.shipping.exception.ShippingCalculationException;
import com.jumbotail.shipping.model.*;
import com.jumbotail.shipping.repository.CustomerRepository;
import com.jumbotail.shipping.repository.ProductRepository;
import com.jumbotail.shipping.util.DistanceCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Core service for shipping charge calculation.
 *
 * Charge formula:
 *   Total = flatCourierCharge + distanceCharge [+ expressCharge]
 *
 * Where:
 *   distanceCharge = distance(km) × chargeableWeight(kg) × ratePerKmPerKg
 *   expressCharge  = 1.2 × chargeableWeight(kg)  [only for EXPRESS]
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ShippingChargeService {

    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final WarehouseService warehouseService;

    // Injected list of all strategy beans — Spring auto-collects them
    private final List<ShippingRateStrategy> shippingStrategies;

    /**
     * Calculates the shipping charge from a warehouse to a customer.
     * Cached by warehouseId + customerId + deliverySpeed.
     *
     * @param warehouseId   ID of the dispatch warehouse
     * @param customerId    ID of the destination customer (Kirana store)
     * @param productId     ID of the product being shipped (for weight)
     * @param deliverySpeed STANDARD or EXPRESS
     * @return ShippingChargeResponse with total charge and breakdown
     */
    @Cacheable(value = "shippingCharge", key = "#warehouseId + '-' + #customerId + '-' + #productId + '-' + #deliverySpeed")
    public ShippingChargeResponse calculateShippingCharge(
            Long warehouseId, Long customerId, Long productId, String deliverySpeed) {

        log.info("Calculating shipping charge: warehouseId={}, customerId={}, productId={}, speed={}",
                warehouseId, customerId, productId, deliverySpeed);

        // Validate inputs
        Warehouse warehouse = warehouseService.getWarehouseById(warehouseId);
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));
        DeliverySpeed speed = DeliverySpeed.fromString(deliverySpeed);

        // Calculate distance from warehouse to customer
        double distanceKm = DistanceCalculator.calculateDistanceKm(
                warehouse.getLatitude(), warehouse.getLongitude(),
                customer.getLatitude(), customer.getLongitude()
        );

        if (distanceKm <= 0) {
            throw new ShippingCalculationException("Warehouse and customer appear to be at the same location.");
        }

        // Use chargeable weight (max of actual vs volumetric)
        double chargeableWeightKg = product.getChargeableWeightKg();

        // Select transport mode using Strategy Pattern
        ShippingRateStrategy strategy = shippingStrategies.stream()
                .filter(s -> s.isApplicable(distanceKm))
                .findFirst()
                .orElseThrow(() -> new ShippingCalculationException(
                        "No transport mode available for distance: " + distanceKm + " km"));

        TransportMode transportMode = strategy.getTransportMode();
        double distanceCharge = strategy.calculateDistanceCharge(distanceKm, chargeableWeightKg);
        double flatCourierCharge = speed.getFlatCourierCharge();
        double expressCharge = speed.getExpressRatePerKg() * chargeableWeightKg;

        double totalCharge = flatCourierCharge + distanceCharge + expressCharge;
        // Round to 2 decimal places
        totalCharge = Math.round(totalCharge * 100.0) / 100.0;

        log.info("Shipping charge calculated: Rs {} (distance={:.2f}km, mode={}, weight={}kg)",
                totalCharge, distanceKm, transportMode, chargeableWeightKg);

        return ShippingChargeResponse.builder()
                .shippingCharge(totalCharge)
                .breakdown(ShippingChargeResponse.ChargeBreakdown.builder()
                        .flatCourierCharge(flatCourierCharge)
                        .distanceCharge(Math.round(distanceCharge * 100.0) / 100.0)
                        .expressCharge(Math.round(expressCharge * 100.0) / 100.0)
                        .distanceKm(Math.round(distanceKm * 100.0) / 100.0)
                        .transportMode(transportMode)
                        .weightKg(chargeableWeightKg)
                        .build())
                .build();
    }

    /**
     * Combined API: finds the nearest warehouse for the seller, then calculates the
     * full shipping charge from that warehouse to the customer.
     *
     * @param request contains sellerId, productId, customerId, deliverySpeed
     * @return ShippingChargeResponse including warehouse info and charge breakdown
     */
    public ShippingChargeResponse calculateCombinedShippingCharge(ShippingCalculationRequest request) {
        log.info("Combined shipping calculation: sellerId={}, productId={}, customerId={}, speed={}",
                request.getSellerId(), request.getProductId(), request.getCustomerId(), request.getDeliverySpeed());

        // Step 1: Find nearest warehouse to seller
        NearestWarehouseResponse nearestWarehouse = warehouseService.findNearestWarehouse(request.getSellerId());

        // Step 2: Calculate shipping from that warehouse to customer
        ShippingChargeResponse chargeResponse = calculateShippingCharge(
                nearestWarehouse.getWarehouseId(),
                request.getCustomerId(),
                request.getProductId(),
                request.getDeliverySpeed()
        );

        // Step 3: Combine results
        chargeResponse.setNearestWarehouse(nearestWarehouse);
        return chargeResponse;
    }
}
