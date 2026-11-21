# BAS World Backend

The BAS World backend is a REST API for managing the product catalog and its supporting data. It is built with Spring Boot and exposes endpoints for products, categories, subcategories, countries, depots, and eligibility rules.

## Features

- Create, read, update, delete, and filter products.
- Manage product categories and subcategories for physical products, services, and documents.
- Manage countries, depots, product availability by depot, and eligibility rules.
- Validate request data and map between API DTOs and persistence entities.
- Publish availability updates over WebSocket and optionally send product availability webhooks.
- Seed a sample catalog on startup when the corresponding tables are empty.
- Explore the API through the generated Swagger UI.

## Technology

- Java 21
- Spring Boot 4
- Spring MVC, Spring Data JPA, Bean Validation, and WebSocket/STOMP
- Gradle Wrapper
- H2 for local development and tests; MySQL support for deployed environments

## Project Structure

```text
src/
  main/
    java/com/basworld_backend/
      config/       Application configuration, data seeding, CORS, and WebSocket setup
      controller/   HTTP and WebSocket entry points
      dto/          Request and response models
      entity/       JPA entities and domain enums
      exception/    Shared API exception handling
      mapper/       DTO/entity conversion
      repository/   Spring Data persistence interfaces
      service/      Business logic
    resources/      Spring configuration and environment profiles
  test/             Unit, service, controller, and HTTP-related tests
```

`test.http` contains example HTTP requests. The `application-local.properties` profile uses an in-memory H2 database. The default configuration also uses H2, so the API can be started without a separate database server.

## Run Locally

### Requirements

- Java 21
- A POSIX shell for the commands below (macOS and Linux are supported)

### Quick start

From the backend repository root:

```bash
./gradlew bootRun
```

The API starts at `http://localhost:8080`. The default H2 database is in memory and uses `create-drop`, so its data is recreated when the application restarts. The data loader inserts sample records when the relevant tables are empty.

To explicitly select the local profile:

```bash
./gradlew bootRun --args='--spring.profiles.active=local'
```

### Useful commands

```bash
./gradlew test        # Run the test suite
./gradlew clean build # Compile, test, and package the application
```

## API and Local Tools

- Swagger UI: `http://localhost:8080/docs`
- OpenAPI document: `http://localhost:8080/api-docs`
- H2 console: `http://localhost:8080/h2-console`
- Actuator health check: `http://localhost:8080/actuator/health`
- REST resources are namespaced under `/api` (for example, `/api/products` and `/api/categories`).
- The WebSocket endpoint is `/ws` and uses STOMP destinations.

## Database Profiles

The default and `local` configurations use H2. The `dev` configuration is intended for a MySQL environment and expects a reachable database. Configure database connection values through environment-specific settings rather than committing credentials. See `Docker.md` for the existing container deployment notes.

## Docker

The backend Docker image uses a multistage build:

1. The build stage uses Gradle 8.7 with Java 21 and generates the Spring Boot JAR without running tests.
2. The runtime stage uses Eclipse Temurin 21 JRE on Alpine.
3. The application runs as a non-root `appuser` on port `8080`.

Build and run the backend locally:

```bash
cd BasworldBackend

docker build -t basworld-backend:local .
docker run --rm -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=local \
  basworld-backend:local
```

For MySQL deployment, activate the `dev` profile and provide the database variables:

```bash
docker run --rm -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=dev \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://db:3306/app_db \
  -e SPRING_DATASOURCE_USERNAME=app_user \
  -e SPRING_DATASOURCE_PASSWORD=app_password \
  basworld-backend:local
```

The container health endpoint is:

```text
http://localhost:8080/actuator/health
```

## CI/CD with GitLab

The `.gitlab-ci.yml` pipeline contains four stages:

```text
build -> test -> push -> deploy
```

### 1. Build

The `build` stage runs:

```bash
./gradlew assemble
```

This compiles the application and assembles its artifacts. `GRADLE_OPTS=-Dorg.gradle.daemon=false` keeps Gradle from leaving a daemon process running in the CI environment.

### 2. Test

The `test` stage runs:

```bash
./gradlew test
```

The test profile uses an isolated H2 in-memory database, so CI tests do not require MySQL.

### 3. Push

The `push` stage builds the Docker image and pushes two tags to the private registry:

- `145.220.72.102:5000/basworld-backend-main:latest`
- `145.220.72.102:5000/basworld-backend-main:p<Pipeline IID>`

For example:

```bash
docker build -t 145.220.72.102:5000/basworld-backend-main:latest .
docker push 145.220.72.102:5000/basworld-backend-main:latest
```

The pipeline image should be authenticated to `145.220.72.102:5000`. The numbered tag uses GitLab's `CI_PIPELINE_IID`, allowing an immutable image to be traced back to a pipeline run.

The push stage runs for:

- the `main` branch
- the `docker` branch

### 4. Deploy

The `deploy` stage connects through SSH to the deployment VM and updates Docker Compose services.

Required GitLab CI/CD variables:

- `SSH_PRIVATE_KEY_B64`: Base64-encoded private key for the deployment user.

Deployment configuration variables in `.gitlab-ci.yml`:

- `DEPLOY_HOST=145.220.72.102`
- `DEPLOY_USER=ubuntu`
- `COMPOSE_PATH=/home/ubuntu/docker-compose.local.yml`
- `PRIVATE_REGISTRY=145.220.72.102:5000`
- `BACKEND_IMAGE=145.220.72.102:5000/basworld-backend-main`

The deploy job decodes the SSH key, restricts it to mode `600`, adds the deployment host to `known_hosts`, and runs:

```bash
docker compose -f /home/ubuntu/docker-compose.local.yml pull
docker compose -f /home/ubuntu/docker-compose.local.yml down
docker compose -f /home/ubuntu/docker-compose.local.yml up -d --remove-orphans
docker image prune -f
```

The deploy stage runs only for `main`.

## Deployment Architecture

```text
GitLab CI/CD
  -> Gradle assemble
  -> Gradle tests with H2
  -> Docker image build
  -> Private Docker registry
  -> SSH deployment
  -> Docker Compose on 145.220.72.102
       -> Spring Boot backend on port 8080
       -> Next.js frontend on port 3000
       -> MySQL database
```

The backend deployment container should activate `SPRING_PROFILES_ACTIVE=dev` and receive the MySQL connection values. Database credentials should be stored in the VM Compose file or deployment environment, not in this repository.
