package com.jumbotail.shipping.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request body for the combined seller-to-customer shipping charge API.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShippingCalculationRequest {

    @NotNull(message = "sellerId is required")
    private Long sellerId;

    @NotNull(message = "productId is required")
    private Long productId;

    @NotNull(message = "customerId is required")
    private Long customerId;

    @NotNull(message = "deliverySpeed is required (STANDARD or EXPRESS)")
    private String deliverySpeed;
}
