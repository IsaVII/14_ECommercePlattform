# ECommerce Plattform

Lexicon course workshop project (Spring Boot + Data JPA) modeling the domain of an e-commerce backend: customers, addresses, profiles, categories, products, promotions and orders, with their JPA relationships and Spring Data repositories.

There is no REST API, service layer, or UI — the current code consists of JPA entities, Spring Data repository interfaces, and a startup data seeder.

## Tech stack

- Java 27
- Spring Boot 4.2.0
  - `spring-boot-starter-data-jpa`
  - `spring-boot-starter-webmvc`
  - `spring-boot-starter-validation`
  - `spring-boot-h2console`
  - `spring-boot-devtools` (runtime, optional)
- PostgreSQL (`org.postgresql:postgresql`, runtime) — the configured datasource, run via Docker Compose
- H2 (runtime) — available as a dependency but not the active datasource
- Lombok
- Maven (via the included wrapper)

## Prerequisites

- JDK 27
- Docker (to run PostgreSQL via `docker-compose.yml`), or your own PostgreSQL instance
- No local Maven install needed — use the included wrapper (`mvnw` / `mvnw.cmd`)

## Getting started

### 1. Start the database

```bash
docker compose up -d
```

This starts PostgreSQL 16, exposed on `localhost:5433`, with database `ecommerce_platform` / user `postgres` / password `postgres` (see `docker-compose.yml`).

### 2. Configuration

The datasource is configured in `src/main/resources/application.properties`:

| Property | Description | Current value |
|---|---|---|
| `spring.application.name` | Application name | `13_GW_ECommercePlattform` |
| `server.port` | HTTP port | `8081` |
| `spring.datasource.url` | JDBC URL | `jdbc:postgresql://localhost:5433/ecommerce_platform` |
| `spring.datasource.username` | DB user | `postgres` |
| `spring.datasource.password` | DB password | `postgres` |
| `spring.jpa.hibernate.ddl-auto` | Schema generation strategy | `update` |
| `spring.jpa.show-sql` | Log generated SQL | `true` |

Adjust these if your local setup differs from the Docker Compose defaults.

### 3. Build

```bash
./mvnw clean install
```

### 4. Run

```bash
./mvnw spring-boot:run
```

The app starts on `http://localhost:8081`. On startup:

1. Hibernate (`ddl-auto=update`) creates/updates all tables in the `ecommerce_platform` schema.
2. `DataSeeder` inserts a fixed set of categories and products, skipping any that already exist (safe to restart).
3. `DataPrinter` prints all categories and products currently in the database to the console.

## Domain model

### Entities (`src/main/java/se/lexicon/entity`)

- **`Address`** — standalone entity (`addresses` table). `street`, `city`, `zipCode` required.
- **`UserProfile`** — (`user_profiles` table). `nickname`, `phoneNumber` required; `bio` optional. Inverse side of the one-to-one with `Customer` (`mappedBy = "profile"`).
- **`Customer`** — (`customers` table). `firstName`, `lastName` required. Owns two one-to-one relationships:
  - `address` — unidirectional, required, `CascadeType.ALL` + orphan removal.
  - `profile` — bidirectional, optional, `CascadeType.ALL` + orphan removal.
  - `createdAt` set automatically via `@PrePersist`.
- **`Category`** — (`categories` table). `name`; one-to-many to `Product` (`mappedBy = "category"`).
- **`Product`** — (`products` table). `name`, `imageUrls`, `price`. Many-to-one to `Category` (lazy, required) and many-to-many to `Promotion` via join table `products_promotions`.
- **`Promotion`** — (`promotions` table). `code`, `startDate`, `endDate`. Inverse side of the many-to-many with `Product`.
- **`Order`** — (`orders` table). `orderDate`, `orderStatus` (`OrderStatus` enum). Many-to-one to `Customer` (lazy, required); one-to-many to `OrderItem` (`CascadeType.ALL` + orphan removal). `@PrePersist` sets `orderDate` and rejects orders with no items.
- **`OrderItem`** — (`order_items` table). `quantity`, `priceAtPurchase`. Many-to-one to `Order` and to `Product`.
- **`OrderStatus`** — enum used by `Order`.

### Repositories (`src/main/java/se/lexicon/repository`)

All extend `JpaRepository` and are plain Spring Data interfaces (no custom implementations, no service layer on top).

- **`CustomerRepository`**: `findByEmail`, `findByLastNameIgnoreCase`, `findByAddress_City`, `findByEmailContaining`, `findByCreatedAtAfter`, `findByCreatedAtBetween`, `countByAddress_City`.
- **`AddressRepository`**: `findByZipCode`, `findByCity`, `findByStreet`, `countByZipCode`, `findByZipCodeStartingWith`.
- **`UserProfileRepository`**: `findByNickname`, `findByPhoneNumberContaining`, `findByCustomer_CreatedAtGreaterThan`.
- **`CategoryRepository`**: `findByNameIgnoreCase`, `existsByNameIgnoreCase`, `findByNameContainingIgnoreCase`.
- **`ProductRepository`**: `findByCategoryNameIgnoreCase`, `findByPriceBetween`, `findByNameContainingIgnoreCase`, `findByPriceLessThan`, `findByOrderByPriceAsc`/`Desc`, `countByCategoryNameIgnoreCase`, `findByCategoryId`, `existsByNameIgnoreCase`.
- **`PromotionRepository`**: `findByCodeIgnoreCase`, `findByStartDateAfter`, `findByEndDateBefore`, `findByEndDateIsNull`, `findActiveOn` (custom `@Query`), `findActiveToday` (default method).
- **`OrderRepository`**: `findByCustomerId`, `findByOrderStatus` (with `@EntityGraph` fetching `items`), `findByOrderDateAfter`, `findByOrderDateBetween`, `findByItemsProductId`, `countByOrderStatus`, `findByCustomerIdAndOrderStatus`.

### Data seeding (`src/main/java/se/lexicon/config`)

- **`DataSeeder`** (`CommandLineRunner`, `@Order(1)`) — inserts a fixed set of categories (`Electronics`, `Clothing`, `Books`) and products linked to them, each guarded by an existence check so re-running the app never creates duplicates.
- **`DataPrinter`** (`CommandLineRunner`, `@Order(2)`) — runs after the seeder and prints every category and product in the database to the console, inside a read-only transaction (needed to resolve each product's lazy `category` reference).

## Running tests

```bash
./mvnw test
```

The only test currently present is `ApplicationTests.contextLoads()`, which verifies the Spring context starts successfully. There are no repository or entity-level tests yet.

## Project structure

```
src/main/java/se/lexicon/
├── Application.java              # Spring Boot entry point
├── config/
│   ├── DataSeeder.java            # Seeds categories + products on startup (idempotent)
│   └── DataPrinter.java           # Prints all categories + products after seeding
├── entity/
│   ├── Customer.java
│   ├── Address.java
│   ├── UserProfile.java
│   ├── Category.java
│   ├── Product.java
│   ├── Promotion.java
│   ├── Order.java
│   ├── OrderItem.java
│   └── OrderStatus.java
└── repository/
    ├── CustomerRepository.java
    ├── AddressRepository.java
    ├── UserProfileRepository.java
    ├── CategoryRepository.java
    ├── ProductRepository.java
    ├── PromotionRepository.java
    └── OrderRepository.java
src/main/resources/
└── application.properties         # Datasource + JPA configuration
src/test/java/se/lexicon/
└── ApplicationTests.java          # Spring context load test
docker-compose.yml                 # PostgreSQL 16 for local development
```
