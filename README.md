# Aegis Emergency Incident Response System

The application is split into six Spring Boot services:

| Service | Purpose | Local port |
| --- | --- | ---: |
| API Gateway | Single ingress point; Eureka-backed `lb://` routes | 8080 |
| Auth Service | Responder/official registration and JWT login | 8083 |
| Incident Service | Incident reporting, lookup, and status | 8084 |
| Resource Service | Rescue asset registration, availability, and lookup | 8085 |
| Response Service | Dispatch workflow and cross-service coordination | 8086 |
| Eureka Server | Service registration and discovery | 8761 |

All service-to-service HTTP calls use Eureka service IDs and Spring Cloud
LoadBalancer. The gateway forwards the original `/auth`, `/incidents`,
`/resources`, and `/responses` paths. Application APIs require a bearer JWT;
only auth registration/login and actuator health/info endpoints are public.

## Run locally with Docker Compose

Docker Desktop with Compose and an internet connection are required.

1. Copy `.env.example` to `.env`.
2. Generate a fresh 32-byte signing key and base64 encode it in PowerShell:

   ```powershell
   $bytes = [byte[]]::new(32)
   [Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
   [Convert]::ToBase64String($bytes)
   ```

   Set the resulting value as `JWT_SECRET`. Replace the bootstrap official
   email/password with values suitable for a local development environment.
   Never use the example values or development fallback key in production.
3. Start all services:

   ```powershell
   docker compose up --build -d
   ```
4. Open the Eureka dashboard at `http://localhost:8761`, the API through
   `http://localhost:8080`, and the database consoles at the URLs in the
   database section below. View startup logs with
   `docker compose logs -f api-gateway auth-service incident-service resource-service response-service`.
5. Stop the stack with `docker compose down`. The named H2 data volumes persist;
   remove them only when intentionally resetting the local demo data.

The official account is created once at auth-service startup from the bootstrap
environment variables. Public `/auth/register` only creates `RESPONDER` users.
An authenticated official can create another official with
`POST /auth/register/official`.

## Postman sign-in and security demo

1. Start the services using Docker Compose above.
2. In Postman, import `postman/Aegis Emergency Response.postman_collection.json`
   and `postman/Aegis Local.postman_environment.json`, then select the **Aegis
   Local** environment.
3. Set `officialPassword` to the bootstrap official password. Set
   `responderPassword` to a new password of at least 8 characters.
4. Run the collection requests in order. Run **Register responder** only the
   first time for the configured username; then run both sign-ins. Postman
   saves each returned JWT to its role-specific environment variable.
5. The collection verifies successful official/responder login, a protected
   profile, `401` without a token, `403` when a responder attempts official-only
   resource creation, incident/resource creation, and responder dispatch.

The login response includes the account role, a one-hour JWT, `tokenType:
"Bearer"`, and `expiresInSeconds`. Postman attaches the corresponding token
automatically to protected requests. Do not share exported environments after
adding passwords or tokens.

## Manual Postman requests (no collection required)

Use these steps when entering each request yourself in Postman. If you are not
using Docker Compose, open six VS Code terminals at the repository root and run
one command in each. Leave all six terminals running. Start Eureka first:

```powershell
mvn -f .\eureka-server\pom.xml spring-boot:run
```

Then start the five application services (one command per terminal):

In the terminal you use for **auth-service**, set the initial official account
before running Maven. Use your own password (at least 8 characters):

```powershell
$env:AEGIS_BOOTSTRAP_OFFICIAL_USERNAME = "official"
$env:AEGIS_BOOTSTRAP_OFFICIAL_EMAIL = "official@example.test"
$env:AEGIS_BOOTSTRAP_OFFICIAL_PASSWORD = "ChooseYourOwnPassword123!"
mvn -f .\auth-service\pom.xml spring-boot:run
```

For local testing, all services use the same development JWT key by default.
Do not use the development key or example account outside a local demo. If you
set a custom `JWT_SECRET`, set the same value in the terminal for auth, incident,
resource, and response services before starting each one.

```powershell
mvn -f .\incident-service\pom.xml spring-boot:run
```

```powershell
mvn -f .\resource-service\pom.xml spring-boot:run
```

```powershell
mvn -f .\response-service\pom.xml spring-boot:run
```

```powershell
mvn -f .\api-gateway\pom.xml spring-boot:run
```

Wait until startup completes and the Eureka dashboard at
`http://localhost:8761` lists the services. Use Docker Compose instead if you
prefer starting all six together. Send every API request through the gateway at
`http://localhost:8080`; do not open the gateway root `/`, because it has no
home page. For each request, choose the method and URL below. For JSON requests,
select **Body > raw > JSON** and paste the body.

### 1. Register a field responder

Run this once for each new responder. Change the username, email, and password
to your own test values.

```http
POST http://localhost:8080/auth/register
Content-Type: application/json

{
  "username": "responder-1",
  "email": "responder-1@example.test",
  "password": "ResponderPass123!",
  "role": "RESPONDER"
}
```

Expected: `201 Created`. Public registration only creates responders.

### 2. Sign in as an official

The official account must already have been created from the
`AEGIS_BOOTSTRAP_OFFICIAL_*` settings when the auth service starts.

```http
POST http://localhost:8080/auth/login
Content-Type: application/json

{
  "username": "official",
  "password": "<your-bootstrap-official-password>"
}
```

Expected: `200 OK`, with `token`, `tokenType` (`Bearer`), `expiresInSeconds`,
`username`, and `role` (`OFFICIAL`). Copy `token` for the official-only requests
below.

### 3. Sign in as the responder

```http
POST http://localhost:8080/auth/login
Content-Type: application/json

{
  "username": "responder-1",
  "password": "ResponderPass123!"
}
```

Expected: `200 OK` and role `RESPONDER`. Copy this `token` separately from the
official token.

### 4. Check the authenticated official profile

Set **Authorization > Auth Type** to **Bearer Token** and paste the official
token (without typing the word `Bearer`; Postman adds it).

```http
GET http://localhost:8080/auth/profile
Authorization: Bearer <official-token>
```

Expected: `200 OK`, username `official`, and authority `ROLE_OFFICIAL`.

### 5. Report an incident as official

Choose **Authorization > Bearer Token** and use the official token.

```http
POST http://localhost:8080/incidents
Authorization: Bearer <official-token>
Content-Type: application/json

{
  "incidentType": "Flood",
  "location": "Zone 4",
  "severity": "CRITICAL",
  "description": "Water rising near residential area"
}
```

Expected: `201 Created`. Copy the returned `id`; use it as `<incident-id>` in
the dispatch request.

### 6. Add a rescue resource as official

Use the official token.

```http
POST http://localhost:8080/resources
Authorization: Bearer <official-token>
Content-Type: application/json

{
  "resourceType": "Rescue Boat",
  "resourceName": "Boat 12",
  "location": "Zone 2",
  "quantity": 1
}
```

Expected: `201 Created` with availability `AVAILABLE`. Copy the returned `id`
as `<resource-id>`.

### 7. Dispatch the response as a responder

Use the responder token here. The response service checks that both records
exist, marks the resource `DEPLOYED`, marks the incident `IN_PROGRESS`, and
creates the response record.

```http
POST http://localhost:8080/responses
Authorization: Bearer <responder-token>
Content-Type: application/json

{
  "incidentId": <incident-id>,
  "resourceId": <resource-id>,
  "notes": "Boat team dispatched"
}
```

Replace `<incident-id>` and `<resource-id>` with the numeric IDs returned by
steps 5 and 6 (without angle brackets or quotes). Expected: `201 Created` with
response status `DISPATCHED`.

### 8. Verify the saved records

For these requests, select **Authorization > Bearer Token** and provide either
valid role's token.

```http
GET http://localhost:8080/incidents
GET http://localhost:8080/resources
GET http://localhost:8080/responses
```

Expected: `200 OK` and JSON arrays containing the records created above. You
can also inspect the database directly using the H2 Console instructions below.

### 9. Demonstrate rejected access

Send this request with **Authorization > No Auth**:

```http
GET http://localhost:8080/incidents
```

Expected: `401 Unauthorized`.

Send this request with the **responder token**:

```http
POST http://localhost:8080/resources
Authorization: Bearer <responder-token>
Content-Type: application/json

{
  "resourceType": "Test",
  "resourceName": "Should not be created",
  "location": "Zone 1",
  "quantity": 1
}
```

Expected: `403 Forbidden`, because only officials can create resources.

If Postman returns `401` on a protected request, sign in again and replace the
token. JWTs expire after one hour. If responder registration returns `409
Conflict`, that username or email already exists; choose a different one or
sign in with the existing responder.

## Show the database in a browser

Each data-owning service has a local H2 web console. Start the services, then
open the console for the database you want to show:

| Database | Console URL | JDBC URL |
| --- | --- | --- |
| Auth | `http://localhost:8083/h2-console` | `jdbc:h2:file:./data/aegis_auth` |
| Incidents | `http://localhost:8084/h2-console` | `jdbc:h2:file:./data/aegis_incident` |
| Resources | `http://localhost:8085/h2-console` | `jdbc:h2:file:./data/aegis_resource` |
| Responses | `http://localhost:8086/h2-console` | `jdbc:h2:file:./data/aegis_response;MODE=PostgreSQL` |

In the H2 Console sign-in page use **User Name** `sa`, leave **Password**
empty, replace **JDBC URL** with the matching URL from the table, and click
**Connect**. Expand the schema and run `SELECT * FROM USERS`,
`SELECT * FROM INCIDENTS`, `SELECT * FROM RESOURCES`, or
`SELECT * FROM RESPONSES` in the SQL input to show saved records.

When running with Docker Compose, the consoles are bound to the local computer
only. In local Maven runs, use the same URLs and JDBC settings. Console access
is intended for a local classroom/demo environment; disable it and secure
service ports for any deployment exposed to a network.

## API workflow

All sample requests use the gateway. Store the returned token and send it as
`Authorization: Bearer <token>` for protected endpoints.

```http
POST /auth/login
Content-Type: application/json

{"username":"official","password":"<bootstrap-password>"}
```

```http
POST /auth/register
Content-Type: application/json

{"username":"responder-1","email":"responder@example.test","password":"<unique-password>","role":"RESPONDER"}
```

With an official token, create an incident:

```http
POST /incidents
Authorization: Bearer <official-token>
Content-Type: application/json

{"incidentType":"Flood","location":"Zone 4","severity":"CRITICAL","description":"Water rising near residential area"}
```

With an official token, register a resource:

```http
POST /resources
Authorization: Bearer <official-token>
Content-Type: application/json

{"resourceType":"Rescue Boat","resourceName":"Boat 12","location":"Zone 2","quantity":1}
```

With an official or responder token, dispatch a response (the response service
verifies the incident/resource, updates both services, then records dispatch):

```http
POST /responses
Authorization: Bearer <responder-token>
Content-Type: application/json

{"incidentId":1,"resourceId":1,"notes":"Boat team dispatched"}
```

Role permissions:

| Operation | Required role |
| --- | --- |
| Register as responder | Public (role is fixed to `RESPONDER`) |
| Register an official account | `OFFICIAL` |
| Report/read incidents | `OFFICIAL` or `RESPONDER` |
| Change incident status | `OFFICIAL` or `RESPONDER` |
| Read resources | `OFFICIAL` or `RESPONDER` |
| Create resources | `OFFICIAL` |
| Update resource availability | `OFFICIAL` or `RESPONDER` |
| Create/read/update response status | `OFFICIAL` or `RESPONDER` |

Invalid/expired JWTs return `401`; valid tokens without the required role return
`403`. Request validation errors return `400`; missing records return `404`.

## Tests and builds

Run each service's unit tests from the repository root:

```powershell
Get-ChildItem -Directory | Where-Object { Test-Path (Join-Path $_.FullName 'pom.xml') } | ForEach-Object {
    mvn -f (Join-Path $_.FullName 'pom.xml') test
    if ($LASTEXITCODE -ne 0) { throw "Maven tests failed in $($_.Name)" }
}
```

## Deployment notes

Compose is a single-host demonstration deployment using H2 volumes. Eureka and
the gateway load-balance requests across registered instances, but production
replicas of the stateful services must use a shared external database rather
than sharing these local H2 files. Deploy behind HTTPS, use a managed secret
store for `JWT_SECRET` and bootstrap credentials, and configure health-based
readiness and external monitoring before production use.
