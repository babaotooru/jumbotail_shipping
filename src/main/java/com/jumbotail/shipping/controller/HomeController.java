package com.jumbotail.shipping.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Simple controller that exposes a root endpoint to avoid 404s when
 * hitting "/". Mirrors the behaviour of the Node/Express version.
 */
@RestController
public class HomeController {

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> home() {
        Map<String, Object> body = new HashMap<>();
        body.put("success", true);
        body.put("message", "Jumbotail Shipping Estimator API");
        body.put("health", "/health");
        body.put("docs", "/api/v1");
        return ResponseEntity.ok(body);
    }
}
