# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
# Build
mvn clean package           # Compile and package JAR
mvn clean verify            # Build with all tests

# Run
mvn spring-boot:run         # Start dev server on port 8081

# Test
mvn test                    # Run all tests
mvn test -Dtest=ClassName   # Run a single test class

# Docker
docker-compose up --build   # Build and start (app + postgres + rabbitmq)
```

Environment variables required locally (see `.env.example`):

| Variable | Required | Default |
|---|---|---|
| `DATABASE_URL` | Yes | — |
| `DATABASE_USER` | Yes | — |
| `DATABASE_PASSWORD` | Yes | — |
| `RABBITMQ_URL` | No | `amqp://guest:guest@localhost/` |
| `WHATSAPP_API_BASE_URL` | No | `https://graph.facebook.com` |
| `WHATSAPP_API_VERSION` | No | `v20.0` |
| `WHATSAPP_WEBHOOK_VERIFY_TOKEN` | No | `dev-verify-token` |

`DATABASE_URL` must point to the `cr-development` database: `jdbc:postgresql://localhost:5432/cr-development`. All tables live in the `whatsapp_gateway` schema within that database.

Tests use H2 in-memory with profile `test` (see `src/test/resources/application-test.properties`). Liquibase is disabled in test profile; H2 auto-creates the `whatsapp_gateway` schema via the JDBC URL `INIT` param.

## Project Structure

```
whatsapp-gateway/
├── src/main/java/com/crdev/whatsapp_gateway/
│   ├── WhatsappGatewayApplication.java
│   ├── app/
│   │   ├── tenant/         ← TenantController + DTOs
│   │   ├── webhook/        ← WhatsappWebhookController + Meta payload DTOs
│   │   ├── message/        ← MessageController + DTOs
│   │   └── exceptions/     ← GlobalExceptionHandler, ApiErrorResponse (Swagger error schema)
│   ├── business/
│   │   ├── tenant/         ← TenantService, mapper/, usecases/
│   │   ├── webhook/        ← WhatsappWebhookService, WhatsappMessageSenderService, usecases/
│   │   ├── message/        ← MessageLogService, mapper/, specs/, usecases/
│   │   └── queue/          ← WhatsappEventPublisher, WhatsappEventConsumer,
│   │                          CallbackForwarderService, dto/
│   ├── data/
│   │   ├── tenant/         ← TenantEntity, TenantRepository
│   │   └── message/        ← MessageLogEntity, MessageLogRepository, enums
│   └── config/
│       ├── RabbitMQConfig.java
│       ├── CorsConfig.java
│       ├── RestClientConfig.java ← HTTP client beans for Meta API calls
│       └── OpenApiConfig.java   ← Swagger/OpenAPI metadata (title, description, servers)
├── src/main/resources/
│   ├── application.properties
│   └── db/changelog/
│       ├── db.changelog-master.xml
│       └── scripts/        ← V000__init_schema, V002__create_tenants,
│                              V003__create_message_logs, V004__drop_api_key
└── pom.xml
```

## Architecture

**Stack**: Spring Boot 3.5 · Java 21 · PostgreSQL · Liquibase · RabbitMQ · Spring Retry · Lombok · springdoc-openapi 2.8.6

Same **3-layer architecture** as connect-rural-api:

```
com.crdev.whatsapp_gateway/
  app/        ← Controllers + DTOs + GlobalExceptionHandler
  business/   ← UseCases + Services + Mappers + Specs
  data/       ← JPA Entities + Repositories + Enums
  config/     ← Security, RabbitMQ, CORS configuration
```

## Security

All endpoints are public. Authentication/authorization is delegated to an external API Gateway microservice. Spring Security is configured inline in `WhatsappGatewayApplication` (no separate `SecurityConfig.java`) — CSRF disabled, stateless sessions, `anyRequest().permitAll()`.

## Tenant appKey

`TenantResponse` returns `appKey` (UUID) which equals the tenant's `tenantKey`. This value identifies the tenant as connected and is used to scope message operations:

```
POST /api/messages/send?appKey={tenantKey}
GET  /api/messages?appKey={tenantKey}
```

The `appKey` is NOT stored as a separate column — it is derived from `tenantKey` at mapping time.

## Multi-tenant Webhook

El webhook de Meta es un único endpoint global: `GET/POST /api/webhook/whatsapp`

Meta envía todos los eventos de todas las cuentas a esta URL. El tenant se resuelve internamente por `phone_number_id` del payload (campo `metadata.phone_number_id`). La verificación usa el token global `WHATSAPP_WEBHOOK_VERIFY_TOKEN`.

El tenant NO tiene su propia URL de webhook — todos comparten el mismo endpoint.

## Message Flow

**Inbound** (Meta → Gateway → Tenant app):
1. Meta POSTs to `/api/webhook/whatsapp/{tenantKey}`
2. Gateway deduplicates by message ID, marks as read via Meta API
3. Logs to `message_logs` (INBOUND)
4. Publishes normalized `GatewayEventDto` to RabbitMQ
5. Consumer forwards to tenant's `callback_url` with retry (3 attempts, exponential backoff)

**Outbound** (Tenant app → Gateway → Meta):
1. Cliente POSTs to `/api/messages/send?appKey={tenantKey}`
2. Gateway resolves tenant by `appKey` and validates allowed message types
3. Sends to Meta API using tenant's `phone_number_id` + `access_token`
4. Logs to `message_logs` (OUTBOUND)

## Normalized Event Format

```json
{
  "tenantKey": "uuid",
  "event": "MESSAGE_RECEIVED | MESSAGE_STATUS_UPDATED",
  "timestamp": "ISO-8601",
  "message": { "id", "from", "type", "text", "mediaUrl", "caption", ... },
  "status":  { "messageId", "status", "recipient", "updatedAt" }
}
```

## Supported Message Types

`TEXT`, `IMAGE`, `DOCUMENT`, `AUDIO`, `VIDEO`, `TEMPLATE`, `INTERACTIVE`, `REACTION`

Per-tenant config via `allowedMessageTypes` list. Gateway validates before sending.

## Database

- **DB name**: `cr-development`
- **Schema**: `whatsapp_gateway` (all tables, Liquibase tracking tables, and JPA entities)
- **UUID generation**: `public.uuid_generate_v4()` — requires `uuid-ossp` extension (created by `V000__init_schema.sql`; Docker mounts `docker/init.sql` for first-run setup)
- All entities declare `schema = "whatsapp_gateway"` in `@Table` / `@CollectionTable`
- Liquibase properties: `default-schema=whatsapp_gateway`, `liquibase-schema=whatsapp_gateway`
- Hibernate property: `hibernate.default_schema=whatsapp_gateway`

## API Documentation (Swagger)

- Swagger UI: `http://localhost:8081/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8081/v3/api-docs`
- Dependency: `springdoc-openapi-starter-webmvc-ui:2.8.6`
- All controllers use `@Tag`, `@Operation`, `@ApiResponse`, `@Parameter`.
- All request/response DTOs use `@Schema` with `description` and `example`.
- `ApiErrorResponse` record in `app/exceptions/` is the shared schema for all error responses.

## Key Conventions (same as connect-rural-api)

- UUID primary keys on all entities.
- Soft deletes via `active` boolean on `tenants`.
- Use Cases: one `@Component` per operation with a single `execute(...)` method.
- Mappers (`*AppMapper.java`) in `business/<module>/mapper/` — never map inside controllers.
- Specs (`*Specs.java`) in `business/<module>/specs/` for dynamic filtering.
- DB migrations in `src/main/resources/db/changelog/scripts/` referenced in `db.changelog-master.xml`.
