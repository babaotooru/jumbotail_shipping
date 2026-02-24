package com.jumbotail.shipping.controller;

import com.jumbotail.shipping.dto.NearestWarehouseResponse;
import com.jumbotail.shipping.service.WarehouseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for warehouse-related APIs.
 */
@RestController
@RequestMapping("/api/v1/warehouse")
@RequiredArgsConstructor
@Tag(name = "Warehouse", description = "APIs for warehouse discovery and management")
public class WarehouseController {

    private final WarehouseService warehouseService;

    /**
     * GET /api/v1/warehouse/nearest
     *
     * Returns the nearest active warehouse where a seller can drop off their product.
     * Uses Haversine formula to calculate distances from seller's location.
     *
     * @param sellerId  ID of the seller looking for a drop-off point
     * @return nearest warehouse with its location and distance
     */
    @GetMapping("/nearest")
    @Operation(
        summary = "Get nearest warehouse for a seller",
        description = "Returns the closest active Jumbotail warehouse to a seller's location. " +
                      "The seller should drop off products at this warehouse."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Nearest warehouse found successfully"),
        @ApiResponse(responseCode = "400", description = "Missing or invalid parameters"),
        @ApiResponse(responseCode = "404", description = "Seller not found"),
        @ApiResponse(responseCode = "422", description = "No active warehouses available")
    })
    public ResponseEntity<NearestWarehouseResponse> getNearestWarehouse(
            @Parameter(description = "Seller ID", required = true, example = "1")
            @RequestParam Long sellerId
    ) {
        NearestWarehouseResponse response = warehouseService.findNearestWarehouse(sellerId);
        return ResponseEntity.ok(response);
    }
}
