package com.jumbotail.shipping.controller;

import com.jumbotail.shipping.dto.ShippingCalculationRequest;
import com.jumbotail.shipping.dto.ShippingChargeResponse;
import com.jumbotail.shipping.service.ShippingChargeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**

* REST controller for shipping charge calculation APIs.
  */
  @RestController
  @RequestMapping("/api/v1/shipping-charge")
  @Tag(name = "Shipping Charge", description = "APIs for calculating shipping charges")
  public class ShippingChargeController {

  private final ShippingChargeService shippingChargeService;

  // ✅ Manual Constructor (since Lombok is not working)
  public ShippingChargeController(ShippingChargeService shippingChargeService) {
  this.shippingChargeService = shippingChargeService;
  }

  @GetMapping
  @Operation(
  summary = "Calculate shipping charge from warehouse to customer",
  description = "Calculates the shipping cost based on distance, product weight, transport mode, and selected delivery speed."
  )
  @ApiResponses({
  @ApiResponse(responseCode = "200", description = "Shipping charge calculated successfully"),
  @ApiResponse(responseCode = "400", description = "Invalid or missing parameters"),
  @ApiResponse(responseCode = "404", description = "Warehouse, customer, or product not found")
  })
  public ResponseEntity<ShippingChargeResponse> getShippingCharge(
  @RequestParam Long warehouseId,
  @RequestParam Long customerId,
  @RequestParam Long productId,
  @RequestParam String deliverySpeed
  ) {
  ShippingChargeResponse response = shippingChargeService.calculateShippingCharge(
  warehouseId, customerId, productId, deliverySpeed);
  return ResponseEntity.ok(response);
  }

  @PostMapping("/calculate")
  @Operation(
  summary = "Calculate shipping charge for a seller-to-customer order"
  )
  public ResponseEntity<ShippingChargeResponse> calculateCombinedShippingCharge(
  @Valid @RequestBody ShippingCalculationRequest request
  ) {
  ShippingChargeResponse response = shippingChargeService.calculateCombinedShippingCharge(request);
  return ResponseEntity.ok(response);
  }
  }
