# Jumbotail B2B Shipping Charge Estimator

A Spring Boot REST API application for calculating shipping charges in a B2B e-commerce marketplace for Kirana stores.

---

## Architecture & Design Patterns

- **Strategy Pattern** — `ShippingRateStrategy` interface with three implementations (`AeroplaneStrategy`, `TruckStrategy`, `MiniVanStrategy`) makes adding new transport modes trivial without modifying existing code.
- **Repository Pattern** — Spring Data JPA repositories abstract the data layer.
- **DTO Pattern** — Separate request/response DTOs decouple API contracts from database models.
- **Caching** — Caffeine cache on `nearestWarehouse` and `shippingCharge` endpoints (TTL: 60s).
- **Global Exception Handling** — `@RestControllerAdvice` ensures consistent JSON error responses.

---

## Prerequisites

- Java 17+
- Maven 3.8+

---

## Run the Application

```bash
mvn spring-boot:run
```

The server starts at **http://localhost:8080**

### Useful URLs

| URL | Description |
|-----|-------------|
| http://localhost:8080/swagger-ui.html | Interactive API docs (Swagger UI) |
| http://localhost:8080/h2-console | H2 in-memory database console |
| http://localhost:8080/api-docs | OpenAPI JSON spec |

H2 Console: JDBC URL `jdbc:h2:mem:jumbotaildb`, Username `sa`, Password *(blank)*

---

## Seeded Test Data

### Customers (Kirana Stores)
| ID | Name | Location |
|----|------|----------|
| 1 | Shree Kirana Store | lat: 11.232, lng: 23.445495 |
| 2 | Andheri Mini Mart | lat: 17.232, lng: 33.445495 |
| 3 | Raj General Store | lat: 19.076, lng: 72.877 |

### Sellers
| ID | Name | Location |
|----|------|----------|
| 1 | Nestle India | Bangalore |
| 2 | Rice Traders Co | Chennai |
| 3 | Sugar Mills India | Pune |

### Products
| ID | Name | Weight | Price |
|----|------|--------|-------|
| 1 | Maggie 500g Packet | 0.5 kg | Rs 10 |
| 2 | Rice Bag 10Kg | 10 kg | Rs 500 |
| 3 | Sugar Bag 25Kg | 25 kg | Rs 700 |
| 4 | Maggie 200g Packet | 0.2 kg | Rs 5 |
| 5 | Toor Dal 5Kg | 5 kg | Rs 300 |

### Warehouses
| ID | Name | Location |
|----|------|----------|
| 1 | BLR_Warehouse | lat: 12.99999, lng: 37.923273 |
| 2 | MUMB_Warehouse | lat: 11.99999, lng: 27.923273 |
| 3 | DEL_Warehouse | lat: 28.70406, lng: 77.10249 |

---

## API Reference

### 1. GET `/api/v1/warehouse/nearest`

Returns the closest active warehouse to the seller's location.

```http
GET /api/v1/warehouse/nearest?sellerId=1
```

```json
{
  "warehouseId": 1,
  "warehouseName": "BLR_Warehouse",
  "warehouseLocation": { "lat": 12.99999, "lng": 37.923273 },
  "distanceFromSellerKm": 284.5
}
```

---

### 2. GET `/api/v1/shipping-charge`

Calculates the shipping cost from a warehouse to a customer.

```http
GET /api/v1/shipping-charge?warehouseId=1&customerId=2&productId=2&deliverySpeed=standard
```

```json
{
  "shippingCharge": 2450.00,
  "breakdown": {
    "flatCourierCharge": 10.0,
    "distanceCharge": 2440.0,
    "expressCharge": 0.0,
    "distanceKm": 1220.0,
    "transportMode": "AEROPLANE",
    "weightKg": 10.0
  }
}
```

---

### 3. POST `/api/v1/shipping-charge/calculate`

All-in-one: finds nearest warehouse for seller, computes full shipping to customer.

```json
// Request
{ "sellerId": 1, "productId": 2, "customerId": 1, "deliverySpeed": "express" }

// Response
{
  "shippingCharge": 2474.0,
  "breakdown": { "transportMode": "AEROPLANE", "expressCharge": 24.0, ... },
  "nearestWarehouse": { "warehouseId": 1, "warehouseName": "BLR_Warehouse", ... }
}
```

---

## Shipping Charge Formula

```
Total = flatCourierCharge + distanceCharge [+ expressCharge]

distanceCharge  = distance(km) x chargeableWeight(kg) x rate(Rs/km/kg)
expressCharge   = 1.2 x chargeableWeight(kg)  [EXPRESS only]
chargeableWeight = max(actualWeight, volumetricWeight)
volumetricWeight = (L x W x H cm) / 5000
```

### Transport Mode

| Mode | Distance | Rate |
|------|----------|------|
| Mini Van | 0-100 km | Rs 3/km/kg |
| Truck | 100-500 km | Rs 2/km/kg |
| Aeroplane | 500+ km | Rs 1/km/kg |

### Delivery Speed

| Speed | Flat Charge | Extra |
|-------|-------------|-------|
| STANDARD | Rs 10 | None |
| EXPRESS | Rs 10 | Rs 1.2/kg |

---

## Error Responses

```json
{ "status": 404, "error": "Not Found", "message": "Seller not found with ID: 999", "path": "...", "timestamp": "..." }
```

| Status | Scenario |
|--------|----------|
| 400 | Missing/invalid params or delivery speed |
| 404 | Entity not found |
| 422 | No active warehouses, business rule violation |
| 500 | Unexpected server error |

---

## Running Tests

```bash
mvn test
```

Tests cover: Haversine distance calculation, nearest warehouse selection, all transport modes, express surcharge, volumetric weight, and all 3 API endpoints (happy paths + all error cases).
