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
| `totalDiscountAmount` | `BigDecimal` | Sum of discounts applied across qualifying product lines |
| `netValue` | `BigDecimal` | `grossValue - totalDiscountAmount` |
| `discountDetails` | `String` | Human-readable summary of the discount rule |
| `productBreakdown` | `ProductValuationDto[]` | Line items containing `productId`, `productName`, `quantity`, `unitPrice`, `lineGrossValue`, `discountApplied`, and `lineNetValue` |

**Sample Response:**

```json
{
  "grossValue": 60000.00,
  "totalDiscountAmount": 6000.00,
  "netValue": 54000.00,
  "discountDetails": "A 10% discount is applied to any product line with a total value over $5000.00.",
  "productBreakdown": [
    {
      "productId": 1,
      "productName": "Laptop",
      "quantity": 10,
      "unitPrice": 5000.00,
      "lineGrossValue": 50000.00,
      "discountApplied": 5000.00,
      "lineNetValue": 45000.00
    },
    {
      "productId": 2,
      "productName": "Monitor",
      "quantity": 10,
      "unitPrice": 1000.00,
      "lineGrossValue": 10000.00,
      "discountApplied": 1000.00,
      "lineNetValue": 9000.00
    }
  ]
}
```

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

## Running Tests

```bash
mvn test
```

The test suite includes JUnit 5 + Mockito unit tests for `InventoryService` and a `@SpringBootTest` + `MockMvc` integration test for `GET /api/inventory/value` against the seeded H2 database.
