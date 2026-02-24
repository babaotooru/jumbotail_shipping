package com.jumbotail.shipping.service;

import com.jumbotail.shipping.exception.ResourceNotFoundException;
import com.jumbotail.shipping.model.*;
import com.jumbotail.shipping.repository.CustomerRepository;
import com.jumbotail.shipping.repository.ProductRepository;
import com.jumbotail.shipping.service.impl.ShippingRateStrategies;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ShippingChargeService.
 * Covers transport mode selection, charge calculation, edge cases, and error handling.
 */
@ExtendWith(MockitoExtension.class)
class ShippingChargeServiceTest {

    @Mock private CustomerRepository customerRepository;
    @Mock private ProductRepository productRepository;
    @Mock private WarehouseService warehouseService;

    private ShippingChargeService service;

    private Warehouse warehouse;
    private Customer customer;
    private Product product;

    @BeforeEach
    void setUp() {
        // Register all strategies
        List<ShippingRateStrategy> strategies = List.of(
                new ShippingRateStrategies.AeroplaneStrategy(),
                new ShippingRateStrategies.TruckStrategy(),
                new ShippingRateStrategies.MiniVanStrategy()
        );
        service = new ShippingChargeService(customerRepository, productRepository, warehouseService, strategies);

        warehouse = Warehouse.builder()
                .id(1L).name("BLR_Warehouse")
                .latitude(12.99999).longitude(77.923273).active(true).build();

        // Customer ~50km from warehouse (Mini Van range)
        customer = Customer.builder()
                .id(1L).name("Test Kirana")
                .latitude(13.35).longitude(77.923273).build();

        product = Product.builder()
                .id(1L).name("Rice 10kg")
                .weightKg(10.0).lengthCm(100.0).widthCm(80.0).heightCm(50.0)
                .sellingPrice(BigDecimal.valueOf(500))
                .build();
    }

    @Test
    void testStandardDelivery_MiniVanDistance() {
        when(warehouseService.getWarehouseById(1L)).thenReturn(warehouse);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        var result = service.calculateShippingCharge(1L, 1L, 1L, "standard");

        assertThat(result).isNotNull();
        assertThat(result.getShippingCharge()).isGreaterThan(0);
        assertThat(result.getBreakdown().getTransportMode()).isEqualTo(TransportMode.MINI_VAN);
        assertThat(result.getBreakdown().getExpressCharge()).isEqualTo(0.0);
    }

    @Test
    void testExpressDelivery_AddsExpressSurcharge() {
        when(warehouseService.getWarehouseById(1L)).thenReturn(warehouse);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        var standardResult = service.calculateShippingCharge(1L, 1L, 1L, "standard");
        var expressResult = service.calculateShippingCharge(1L, 1L, 1L, "express");

        // Express should always cost more than standard
        assertThat(expressResult.getShippingCharge()).isGreaterThan(standardResult.getShippingCharge());
        // Express surcharge = 1.2 * 10kg = 12 Rs
        assertThat(expressResult.getBreakdown().getExpressCharge()).isEqualTo(12.0);
    }

    @Test
    void testAeroplane_LongDistance() {
        // Customer very far away (>500km)
        Customer farCustomer = Customer.builder()
                .id(2L).latitude(28.7041).longitude(77.1025).build(); // Delhi

        when(warehouseService.getWarehouseById(1L)).thenReturn(warehouse);
        when(customerRepository.findById(2L)).thenReturn(Optional.of(farCustomer));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        var result = service.calculateShippingCharge(1L, 2L, 1L, "standard");

        assertThat(result.getBreakdown().getTransportMode()).isEqualTo(TransportMode.AEROPLANE);
    }

    @Test
    void testCustomerNotFound_ThrowsException() {
        when(warehouseService.getWarehouseById(1L)).thenReturn(warehouse);
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> service.calculateShippingCharge(1L, 999L, 1L, "standard"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Customer not found");
    }

    @Test
    void testProductNotFound_ThrowsException() {
        when(warehouseService.getWarehouseById(1L)).thenReturn(warehouse);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.calculateShippingCharge(1L, 1L, 999L, "standard"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Product not found");
    }

    @Test
    void testInvalidDeliverySpeed_ThrowsException() {
        when(warehouseService.getWarehouseById(1L)).thenReturn(warehouse);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> service.calculateShippingCharge(1L, 1L, 1L, "SUPER_FAST"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid delivery speed");
    }

    @Test
    void testVolumetricWeight_UsedWhenHigher() {
        // 100×80×50 cm = 400,000 cm³ / 5000 = 80 kg volumetric > 10 kg actual
        // So chargeable weight should be 80 kg
        assertThat(product.getVolumetricWeightKg()).isEqualTo(80.0);
        assertThat(product.getChargeableWeightKg()).isEqualTo(80.0);
    }
}
