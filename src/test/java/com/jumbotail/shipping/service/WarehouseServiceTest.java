package com.jumbotail.shipping.service;

import com.jumbotail.shipping.exception.ResourceNotFoundException;
import com.jumbotail.shipping.exception.ShippingCalculationException;
import com.jumbotail.shipping.model.Seller;
import com.jumbotail.shipping.model.Warehouse;
import com.jumbotail.shipping.repository.SellerRepository;
import com.jumbotail.shipping.repository.WarehouseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for WarehouseService.
 */
@ExtendWith(MockitoExtension.class)
class WarehouseServiceTest {

    @Mock private WarehouseRepository warehouseRepository;
    @Mock private SellerRepository sellerRepository;

    @InjectMocks
    private WarehouseService warehouseService;

    private Seller seller;
    private Warehouse warehouse1;
    private Warehouse warehouse2;

    @BeforeEach
    void setUp() {
        seller = Seller.builder()
                .id(1L).name("Nestle India")
                .latitude(12.9716).longitude(77.5946).build();

        warehouse1 = Warehouse.builder()
                .id(1L).name("BLR_Warehouse")
                .latitude(12.99999).longitude(77.923273).active(true).build();

        warehouse2 = Warehouse.builder()
                .id(2L).name("MUMB_Warehouse")
                .latitude(11.99999).longitude(27.923273).active(true).build();
    }

    @Test
    void testFindNearestWarehouse_ReturnsClosest() {
        when(sellerRepository.findById(1L)).thenReturn(Optional.of(seller));
        when(warehouseRepository.findByActiveTrue()).thenReturn(List.of(warehouse1, warehouse2));

        var result = warehouseService.findNearestWarehouse(1L);

        assertThat(result).isNotNull();
        // BLR_Warehouse is much closer to Bangalore seller
        assertThat(result.getWarehouseId()).isEqualTo(1L);
        assertThat(result.getWarehouseName()).isEqualTo("BLR_Warehouse");
    }

    @Test
    void testFindNearestWarehouse_SellerNotFound() {
        when(sellerRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> warehouseService.findNearestWarehouse(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Seller not found");
    }

    @Test
    void testFindNearestWarehouse_NoActiveWarehouses() {
        when(sellerRepository.findById(1L)).thenReturn(Optional.of(seller));
        when(warehouseRepository.findByActiveTrue()).thenReturn(Collections.emptyList());

        assertThatThrownBy(() -> warehouseService.findNearestWarehouse(1L))
                .isInstanceOf(ShippingCalculationException.class)
                .hasMessageContaining("No active warehouses");
    }

    @Test
    void testGetWarehouseById_NotFound() {
        when(warehouseRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> warehouseService.getWarehouseById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Warehouse not found");
    }
}
