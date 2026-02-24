package com.jumbotail.shipping.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jumbotail.shipping.dto.ShippingCalculationRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for all three shipping APIs.
 * Uses the full Spring Boot context with H2 in-memory database and seeded test data.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ShippingControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ==================== Warehouse API ====================

    @Test
    void testGetNearestWarehouse_ValidSeller() throws Exception {
        mockMvc.perform(get("/api/v1/warehouse/nearest")
                .param("sellerId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.warehouseId").exists())
                .andExpect(jsonPath("$.warehouseName").exists())
                .andExpect(jsonPath("$.warehouseLocation.lat").exists());
    }

    @Test
    void testGetNearestWarehouse_InvalidSeller() throws Exception {
        mockMvc.perform(get("/api/v1/warehouse/nearest")
                .param("sellerId", "9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void testGetNearestWarehouse_MissingSellerId() throws Exception {
        mockMvc.perform(get("/api/v1/warehouse/nearest"))
                .andExpect(status().isBadRequest());
    }

    // ==================== Shipping Charge API ====================

    @Test
    void testGetShippingCharge_Standard() throws Exception {
        mockMvc.perform(get("/api/v1/shipping-charge")
                .param("warehouseId", "1")
                .param("customerId", "1")
                .param("productId", "2")
                .param("deliverySpeed", "standard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shippingCharge").isNumber())
                .andExpect(jsonPath("$.breakdown.transportMode").exists())
                .andExpect(jsonPath("$.breakdown.flatCourierCharge").value(10.0));
    }

    @Test
    void testGetShippingCharge_Express() throws Exception {
        mockMvc.perform(get("/api/v1/shipping-charge")
                .param("warehouseId", "1")
                .param("customerId", "1")
                .param("productId", "2")
                .param("deliverySpeed", "express"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shippingCharge").isNumber())
                .andExpect(jsonPath("$.breakdown.expressCharge").isNumber());
    }

    @Test
    void testGetShippingCharge_InvalidDeliverySpeed() throws Exception {
        mockMvc.perform(get("/api/v1/shipping-charge")
                .param("warehouseId", "1")
                .param("customerId", "1")
                .param("productId", "2")
                .param("deliverySpeed", "OVERNIGHT"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    void testGetShippingCharge_WarehouseNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/shipping-charge")
                .param("warehouseId", "9999")
                .param("customerId", "1")
                .param("productId", "2")
                .param("deliverySpeed", "standard"))
                .andExpect(status().isNotFound());
    }

    // ==================== Combined API ====================

    @Test
    void testCalculateCombinedCharge_Express() throws Exception {
        ShippingCalculationRequest request = new ShippingCalculationRequest(1L, 2L, 1L, "express");

        mockMvc.perform(post("/api/v1/shipping-charge/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shippingCharge").isNumber())
                .andExpect(jsonPath("$.nearestWarehouse.warehouseId").exists())
                .andExpect(jsonPath("$.nearestWarehouse.warehouseLocation").exists());
    }

    @Test
    void testCalculateCombinedCharge_Standard() throws Exception {
        ShippingCalculationRequest request = new ShippingCalculationRequest(1L, 2L, 2L, "standard");

        mockMvc.perform(post("/api/v1/shipping-charge/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shippingCharge").isNumber());
    }

    @Test
    void testCalculateCombinedCharge_MissingFields() throws Exception {
        String incompleteRequest = "{\"sellerId\": 1}";

        mockMvc.perform(post("/api/v1/shipping-charge/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(incompleteRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"));
    }

    @Test
    void testCalculateCombinedCharge_SellerNotFound() throws Exception {
        ShippingCalculationRequest request = new ShippingCalculationRequest(9999L, 1L, 1L, "standard");

        mockMvc.perform(post("/api/v1/shipping-charge/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }
}
