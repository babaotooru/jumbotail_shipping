package com.jumbotail.shipping.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.jumbotail.shipping.model.TransportMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for the shipping charge calculation API.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ShippingChargeResponse {

    /** Total shipping charge in Rs */
    private Double shippingCharge;

    /** Breakdown of charges */
    private ChargeBreakdown breakdown;

    /** For combined calculation endpoint */
    private NearestWarehouseResponse nearestWarehouse;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChargeBreakdown {
        private Double flatCourierCharge;
        private Double distanceCharge;
        private Double expressCharge;
        private Double distanceKm;
        private TransportMode transportMode;
        private Double weightKg;
    }
}
