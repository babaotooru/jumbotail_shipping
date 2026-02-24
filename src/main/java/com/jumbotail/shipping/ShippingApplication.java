package com.jumbotail.shipping;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * Main entry point for the Jumbotail B2B Shipping Charge Estimator.
 *
 * This application provides APIs for:
 * - Finding the nearest warehouse for sellers
 * - Calculating shipping charges based on distance and transport mode
 * - Combined seller-to-customer shipping charge calculation
 */
@SpringBootApplication
@EnableCaching
@OpenAPIDefinition(
    info = @Info(
        title = "Jumbotail Shipping Charge Estimator API",
        version = "1.0",
        description = "B2B e-commerce shipping charge calculation for Kirana store marketplace",
        contact = @Contact(name = "Jumbotail", email = "shreya.palit@jumbotail.com")
    )
)
public class ShippingApplication {
    public static void main(String[] args) {
        SpringApplication.run(ShippingApplication.class, args);
    }
}
