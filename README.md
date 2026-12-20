# weekendapp

A small Spring Boot 3 / Java 17 REST API for managing "weekend plans", backed by PostgreSQL (run via Docker).
Built to be deployed on Kubernetes: **every response carries the id (name) of the pod that served it**, and the app
exposes separate **liveness** and **readiness** endpoints.

## Features

- CRUD endpoints for weekend plans (`GET`, `POST`, `PUT`, `DELETE`)
- `GET /health/live` (liveness) and `GET /health/ready` (readiness, checks the DB)
- Pod id in **every** response, in two places:
  - JSON body field `podId`
  - HTTP response header `X-Pod-Id`
- Unit tests (service + controllers) that need **no database**, so they run anywhere in CI/CD
- Dockerfile, docker-compose (Postgres), Kubernetes manifest, Postman collection, GitHub Actions workflow

## Project layout

```
weekendapp
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── k8s/weekendapp.yaml
├── postman/weekendapp.postman_collection.json
├── .github/workflows/ci.yml
└── src
    ├── main/java/com/weekendapp
    │   ├── config       PodInfo, PodIdHeaderFilter
    │   ├── controller   WeekendPlanController, HealthController
    │   ├── dto          WeekendPlanRequest, ApiResponse
    │   ├── exception    ResourceNotFoundException, GlobalExceptionHandler
    │   ├── model        WeekendPlan (JPA entity)
    │   ├── repository   WeekendPlanRepository
    │   └── service      WeekendPlanService
    └── test/java/com/weekendapp  (unit tests)
```

## Prerequisites

- Java 17+
- Maven 3.8+
- Docker (with Docker Compose v2)

## Run it locally

1. **Start PostgreSQL in Docker** (container `weekendapp-db`, database `weekendapp`):

   ```bash
   docker compose up -d
   ```

2. **Start the app:**

   ```bash
   mvn spring-boot:run
   ```

   The app listens on `http://localhost:8080`. Tables are created automatically (`ddl-auto: update`).

3. **Try it:**

   ```bash
   curl -i http://localhost:8080/health/live
   curl -i http://localhost:8080/health/ready
   curl -i -X POST http://localhost:8080/api/plans \
     -H "Content-Type: application/json" \
     -d '{"title":"Hiking","description":"Morning hike","location":"Mountains","planDate":"2026-12-26"}'
   ```

   Locally, `podId` is your machine's hostname because no `POD_NAME` is set.

### Run everything in Docker (app + DB)

```bash
docker compose --profile full up --build
```

## Configuration

All values have local defaults and can be overridden with environment variables:

| Variable      | Default                                       | Description                          |
|---------------|-----------------------------------------------|--------------------------------------|
| `DB_URL`      | `jdbc:postgresql://localhost:5432/weekendapp` | JDBC URL                             |
| `DB_USER`     | `weekend`                                     | DB user                              |
| `DB_PASSWORD` | `weekend`                                     | DB password                          |
| `SERVER_PORT` | `8080`                                        | HTTP port                            |
| `POD_NAME`    | falls back to `HOSTNAME`, then `unknown-pod`  | Value returned as `podId`            |

## API

Base path: `/api/plans`

| Method | Path              | Description        | Success |
|--------|-------------------|--------------------|---------|
| GET    | `/api/plans`      | List all plans     | 200     |
| GET    | `/api/plans/{id}` | Get one plan       | 200 (404 if missing) |
| POST   | `/api/plans`      | Create a plan      | 201 (400 if `title` is blank) |
| PUT    | `/api/plans/{id}` | Update a plan      | 200 (404 if missing) |
| DELETE | `/api/plans/{id}` | Delete a plan      | 200 (404 if missing) |

Request body for POST / PUT:

```json
{
  "title": "Hiking trip",
  "description": "Morning hike with friends",
  "location": "Mountains",
  "planDate": "2026-12-26"
}
```

Response envelope:

```json
{
  "podId": "weekendapp-6d9f7c8b5-x2k4j",
  "data": { "id": 1, "title": "Hiking trip", "description": "...", "location": "Mountains", "planDate": "2026-12-26" }
}
```

Health endpoints:

| Path            | Purpose   | Returns                                                         |
|-----------------|-----------|-----------------------------------------------------------------|
| `/health/live`  | Liveness  | `200 {"status":"UP","podId":"..."}`                             |
| `/health/ready` | Readiness | `200` when the DB is reachable, otherwise `503` (with `podId`)  |

## Unit tests

```bash
mvn test
```

The tests use Mockito and `@WebMvcTest`, so **no database or Docker is needed**. This is what your CI/CD pipeline
should run. A ready-made GitHub Actions workflow is in `.github/workflows/ci.yml`; for other CI systems the commands
are `mvn -B test` then `mvn -B package -DskipTests`.

## Postman

1. Postman → **Import** → select `postman/weekendapp.postman_collection.json`.
2. Collection variables: `baseUrl` (default `http://localhost:8080`) and `planId` (auto-set by "Create plan").
3. Run requests in order, or use the Collection Runner. Each request asserts the status code and the `X-Pod-Id` header.

After deploying to k8s, change `baseUrl` to your Service / Ingress / port-forward address.

## Deploy to Kubernetes

1. Build and push the image:

   ```bash
   docker build -t your-registry/weekendapp:1.0.0 .
   docker push your-registry/weekendapp:1.0.0
   ```

2. Edit `k8s/weekendapp.yaml`: set the `image` and the DB values in the Secret (`DB_URL` must point at a Postgres
   reachable from the cluster).

3. Apply:

   ```bash
   kubectl apply -f k8s/weekendapp.yaml
   kubectl port-forward svc/weekendapp 8080:80
   curl http://localhost:8080/health/ready
   ```

How the pod id works: the manifest sets `POD_NAME` from `metadata.name` via the Kubernetes downward API, so each
replica returns its own pod name. Call the API a few times through the Service and you will see `podId` change as
requests are load balanced.

The probes in the manifest use `/health/live` for `livenessProbe` and `/health/ready` for `readinessProbe`.

## Troubleshooting

- **`Connection refused` on startup**: Postgres is not running. Run `docker compose up -d` and check `docker ps`.
- **Port 5432 already in use**: stop your local Postgres or change the host port in `docker-compose.yml` and `DB_URL`.
- **Readiness returns 503**: the app cannot reach the DB. Check `DB_URL`, `DB_USER`, `DB_PASSWORD`.
- **Reset the database**: `docker compose down -v` removes the data volume.
