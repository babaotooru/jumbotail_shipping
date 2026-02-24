package com.jumbotail.shipping.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a product sold by a seller on the marketplace.
 * Product weight and dimensions are critical for shipping cost calculation.
 */
@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    /** Price at which the seller lists the product */
    @NotNull
    @DecimalMin("0.0")
    @Column(name = "selling_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal sellingPrice;

    /** Product weight in kilograms — used for shipping rate calculation */
    @NotNull
    @DecimalMin("0.01")
    @Column(name = "weight_kg", nullable = false)
    private Double weightKg;

    /** Physical dimensions in centimeters */
    @Column(name = "length_cm")
    private Double lengthCm;

    @Column(name = "width_cm")
    private Double widthCm;

    @Column(name = "height_cm")
    private Double heightCm;

    /**
     * Product category (e.g., FOOD_FMCG, STAPLES, DAIRY, BEVERAGES).
     * Useful for future category-based shipping rules.
     */
    private String category;

    /** Stock-Keeping Unit for inventory tracking */
    private String sku;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Seller seller;

    /** Current available stock quantity */
    @Column(name = "stock_quantity")
    @Min(0)
    private Integer stockQuantity;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    /**
     * Calculates the volumetric weight (cm³ / 5000) — common in logistics.
     * The higher of actual weight and volumetric weight determines shipping cost.
     * @return volumetric weight in kg
     */
    public Double getVolumetricWeightKg() {
        if (lengthCm == null || widthCm == null || heightCm == null) return weightKg;
        return (lengthCm * widthCm * heightCm) / 5000.0;
    }

    /**
     * Returns the chargeable weight: max of actual and volumetric weight.
     */
    public Double getChargeableWeightKg() {
        return Math.max(weightKg, getVolumetricWeightKg());
    }
}
