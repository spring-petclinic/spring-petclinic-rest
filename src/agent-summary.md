# Repository Summary — Spring PetClinic REST

## Overview

This workspace holds the source tree (`src/` contents) of **Spring PetClinic REST**, a Spring Boot REST backend for a veterinary clinic: owners, pets, pet types, visits, vets, specialties and users.

- 133 files under two top-level folders: `main/` and `test/`
- No build file (`pom.xml`), README or git metadata in this workspace
- Default run: profiles `h2,spring-data-jpa`, port `9966`, context path `/petclinic/`

## Directory Tree

```
workspace/
├── main/
│   ├── java/org/springframework/samples/petclinic/
│   │   ├── PetClinicApplication.java      # Spring Boot entry point
│   │   ├── config/                        # SwaggerConfig (springdoc / OpenAPI UI)
│   │   ├── mapper/                        # MapStruct mappers: entity <-> DTO
│   │   ├── model/                         # JPA entities
│   │   ├── repository/                    # Repository interfaces
│   │   │   ├── jdbc/                      #   Spring JDBC implementation
│   │   │   ├── jpa/                       #   Plain JPA (EntityManager) implementation
│   │   │   └── springdatajpa/             #   Spring Data JPA implementation
│   │   ├── rest/
│   │   │   ├── advice/                    # ExceptionControllerAdvice (global error handling)
│   │   │   ├── controller/                # BindingErrorsResponse
│   │   │   │   ├── v1/                    #   CRUD controllers for every resource
│   │   │   │   └── v2/                    #   Paged owner/pet listing controllers
│   │   │   └── validation/                # @PetAgeValidation + PetAgeValidator
│   │   ├── security/                      # Basic auth config, disabled-security config, Roles
│   │   ├── service/                       # ClinicService, UserService + implementations
│   │   └── util/                          # EntityUtils, CallMonitoringAspect
│   └── resources/
│       ├── application*.properties        # Base config + h2/hsqldb/mysql/postgres profiles
│       ├── openapi.yml                    # API contract (source of generated DTOs/API interfaces)
│       ├── logback.xml
│       ├── db/{h2,hsqldb,mysql,postgres}/ # schema.sql + data.sql for each database
│       └── messages/                      # i18n: default, en, de
└── test/
    ├── java/org/springframework/
    │   ├── validation/                    # PetAgeValidatorTest
    │   └── samples/petclinic/
    │       ├── SpringConfigTests.java
    │       ├── model/                     # ValidatorTests
    │       ├── rest/controller/           # Controller tests (v1 per resource + V2RestControllersTests)
    │       └── service/
    │           ├── clinicService/         # Abstract tests run against each repository layer
    │           └── userService/           # Same pattern for UserService
    ├── resources/application.properties
    ├── jmeter/                            # CRUD load-test plan + README
    └── postman/                           # Postman README
```

## Architecture

Layers, from the outside in:

**REST controller → MapStruct mapper → Service → Repository → Database**

- **Controllers** implement API interfaces generated from `openapi.yml` (for example `OwnerRestControllerV2 implements OwnerV2Api`). Access is guarded with `@PreAuthorize("hasRole(@roles.…)")`.
- **Mappers** (`OwnerMapper`, `PetMapper`, `VetMapper`, …) convert between JPA entities and the generated DTOs.
- **Services**: `ClinicService` covers the clinic domain and `UserService` covers user management.
- **Repositories** are interfaces with three interchangeable implementations. The active Spring profile picks one.

### Profiles

Pick two profiles in `spring.profiles.active`:

| Purpose          | Options                                  | Default           |
|------------------|------------------------------------------|-------------------|
| Database         | `h2`, `hsqldb`, `mysql`, `postgres`      | `h2`              |
| Repository layer | `jdbc`, `jpa`, `spring-data-jpa`         | `spring-data-jpa` |

- Schema and seed data reload on every start (`spring.sql.init.mode=always`).
- Docker Compose support is turned on only by the mysql and postgres profiles.
- Security is off by default (`petclinic.security.enable=false`). When enabled, it uses basic authentication with role-based access from `Roles`.

## API

The API is defined in `main/resources/openapi.yml` and served under `/petclinic/api`. Swagger UI is provided by springdoc.

- **v1 (CRUD):** `/owners`, `/owners/{ownerId}`, `/owners/{ownerId}/pets[/{petId}[/visits]]`, `/pets`, `/pettypes`, `/visits`, `/specialties`, `/vets`, `/users`, and `/oops` (an error demo)
- **v2 (paged):** `/v2/owners` (optional `lastName` filter, plus `page` and `size`; default page size 20, sorted by id) and `/v2/pets`

## Resources

- **Database scripts:** `schema.sql` and `data.sql` for each of H2, HSQLDB, MySQL and PostgreSQL
- **i18n:** `messages.properties`, `messages_en.properties` and `messages_de.properties`
- **Logging:** `logback.xml`

## Tests and Tooling

- **Service tests:** `AbstractClinicServiceTests` and `AbstractUserServiceTests` hold shared test cases. Each concrete subclass runs them against one repository layer: JPA, Spring Data JPA, H2 JDBC or HSQLDB JDBC.
- **Controller tests:** one class per v1 controller, plus `V2RestControllersTests`
- **Validation tests:** `PetAgeValidatorTest` and `ValidatorTests`
- **Load testing:** `test/jmeter/petclinic-jmeter-crud-benchmark.jmx` runs CRUD operations on owners, pets and visits. You can set `threads`, `duration`, `ops` and `ramp_time`.
- **Postman:** a README in `test/postman/`. No collection file is present; there is only a stray `.DS_Store`.

## Notes

- **Generated code:** the `rest.dto` and `rest.api` packages are generated from `openapi.yml` at build time, so they aren't in the source tree.
- **Missing project files:** the build file and top-level project files are not in this workspace.
- **Open TODO:** `JdbcPetRepositoryImpl.java:147` reads `// TODO add visits`, so in the JDBC layer, listing all pets returns them without their visits.
