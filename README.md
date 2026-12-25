# Inventory Valuation API

A layered REST API built with **Java 17** and **Spring Boot 3.2** for calculating gross, discounted, and net inventory valuation with per-product breakdowns.

## Tech Stack

- **Java 17** & **Spring Boot 3.2.5**
- **Spring Web** & **Spring Data JPA**
- **H2** in-memory database (seeded via `data.sql`)
- **Maven** & **Dev Containers**

## Architecture

```text
src/main/java/com/interview/inventory/
├── InventoryApplication.java
├── controller/
│   └── InventoryController.java      # GET /api/inventory/value
├── service/
│   └── InventoryService.java         # Valuation & 10% line-discount logic
├── repository/
│   └── ProductRepository.java        # Spring Data JPA repository
├── model/
│   └── Product.java                  # JPA entity
└── dto/
    ├── InventoryValueResponse.java   # Summary + breakdown payload
    └── ProductValuationDto.java      # Per-product valuation item
```

## API Endpoint

### `GET /api/inventory/value`

Returns total inventory valuation across all stored products. Product lines whose gross value exceeds `$5000.00` receive a `10%` discount.

**Response Fields (`InventoryValueResponse`):**

| Field | Type | Description |
| --- | --- | --- |
| `grossValue` | `BigDecimal` | Combined gross value of all product lines |
| `totalDiscountAmount` | `BigDecimal` | Discount total reported by the service |
| `netValue` | `BigDecimal` | `grossValue - totalDiscountAmount` |
| `discountDetails` | `String` | Human-readable summary of the discount rule |
| `productBreakdown` | `ProductValuationDto[]` | Line items containing `productId`, `productName`, `quantity`, `unitPrice`, `lineGrossValue`, `discountApplied`, and `lineNetValue` |

## Seed Data

On startup (`spring.jpa.defer-datasource-initialization=true`), `src/main/resources/data.sql` loads:

| ID | Name | Unit Price | Quantity |
| --- | --- | --- | --- |
| 1 | Laptop | `5000.00` | `10` |
| 2 | Monitor | `1000.00` | `10` |

## Running Locally

```bash
mvn spring-boot:run
```

Then query the endpoint:

```bash
curl http://localhost:8080/api/inventory/value
```

The H2 console is available at [http://localhost:8080/h2-console](http://localhost:8080/h2-console) using JDBC URL `jdbc:h2:mem:inventorydb`, user `sa`, and an empty password.
