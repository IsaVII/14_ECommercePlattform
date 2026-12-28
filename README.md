# ECommerce Plattform

Lexicon course workshop project (Spring Boot + Data JPA). This is **Part 1** of the workshop: it builds the domain foundation for an e-commerce backend, focused on modeling **One-to-One JPA relationships** between `Customer`, `Address` and `UserProfile`.

There is no REST API, service layer, or UI yet — the current code consists of JPA entities and Spring Data repository interfaces only.

## Tech stack

- Java 27
- Spring Boot 4.2.0
  - `spring-boot-starter-data-jpa`
  - `spring-boot-starter-webmvc`
  - `spring-boot-starter-validation`
  - `spring-boot-h2console`
  - `spring-boot-devtools` (runtime, optional)
- MySQL (`mysql-connector-j`, runtime) — the configured datasource
- H2 (runtime) — available as a dependency but not the active datasource (see [Configuration](#configuration))
- Lombok
- Maven (via the included wrapper)

## Prerequisites

- JDK 27
- A running MySQL server reachable at `localhost:3306` (or adjust `application.properties` to match your setup)
- No local Maven install needed — use the included wrapper (`mvnw` / `mvnw.cmd`)

## Getting started

### Configuration

The datasource is configured in `src/main/resources/application.properties`:

| Property | Description | Current value |
|---|---|---|
| `spring.application.name` | Application name | `13_GW_ECommercePlattform` |
| `server.port` | HTTP port | `8081` |
| `spring.datasource.url` | JDBC URL (auto-creates the DB if missing) | `jdbc:mysql://localhost:3306/ecommerce_platform?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC` |
| `spring.datasource.username` | DB user | `root` |
| `spring.datasource.password` | DB password | `root` |
| `spring.jpa.hibernate.ddl-auto` | Schema generation strategy | `update` |
| `spring.jpa.show-sql` | Log generated SQL | `true` |

Update the username/password/URL to match your local MySQL instance before running the app. With `createDatabaseIfNotExist=true`, the `ecommerce_platform` schema is created automatically on first connection if it doesn't exist.

### Build

```bash
./mvnw clean install
```

### Run

```bash
./mvnw spring-boot:run
```

The app starts on `http://localhost:8081`. On startup, Hibernate (with `ddl-auto=update`) creates/updates the `customers`, `addresses` and `user_profiles` tables in the MySQL schema configured above.

## Domain model

### Entities (`src/main/java/se/lexicon/entity`)

- **`Address`** — standalone entity (`addresses` table). `street`, `city` and `zipCode` are required. Not linked back to `Customer`.
- **`UserProfile`** — (`user_profiles` table). `nickname` and `phoneNumber` are required (max length 100); `bio` is optional (max length 500). Holds the **inverse side** of a one-to-one relationship back to `Customer` (`mappedBy = "profile"`).
- **`Customer`** — (`customers` table). `firstName` and `lastName` are required (max length 100). Owns two one-to-one relationships:
  - `address` — unidirectional one-to-one, required (`address_id`, `nullable = false`), with `CascadeType.ALL` and orphan removal.
  - `profile` — bidirectional one-to-one, optional (`profile_id`), with `CascadeType.ALL` and orphan removal.
  - `createdAt` is set automatically on insert via `@PrePersist`.

### Repositories (`src/main/java/se/lexicon/repository`)

All extend `JpaRepository` and are plain Spring Data interfaces (no custom implementations, no service layer on top yet).

- **`CustomerRepository`**: `findByEmail`, `findByLastNameIgnoreCase`, `findByAddress_City`, `findByEmailContaining`, `findByCreatedAtAfter`, `findByCreatedAtBetween`, `countByAddress_City`.
- **`AddressRepository`**: `findByZipCode`, `findByCity`, `findByStreet`, `countByZipCode`, `findByZipCodeStartingWith`.
- **`UserProfileRepository`**: `findByNickname`, `findByPhoneNumberContaining`, `findByCustomer_CreatedAtGreaterThan`.

## Running tests

```bash
./mvnw test
```

The only test currently present is `ApplicationTests.contextLoads()`, which verifies the Spring context starts successfully. There are no repository or entity-level tests yet.

## Project structure

```
src/main/java/se/lexicon/
├── Application.java              # Spring Boot entry point
├── entity/
│   ├── Customer.java              # Owning side of both one-to-one relationships
│   ├── Address.java               # Standalone address entity
│   └── UserProfile.java           # Inverse side of the Customer<->UserProfile relationship
└── repository/
    ├── CustomerRepository.java
    ├── AddressRepository.java
    └── UserProfileRepository.java
src/main/resources/
└── application.properties         # Datasource + JPA configuration
src/test/java/se/lexicon/
└── ApplicationTests.java          # Spring context load test
```

