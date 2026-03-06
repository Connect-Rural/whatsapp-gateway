# CLAUDE.md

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

Environment variables required locally (see `.env.example`): `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD`.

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
│   │   └── exceptions/     ← GlobalExceptionHandler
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
│       ├── SecurityConfig.java   ← todos los endpoints públicos (sin JWT)
│       ├── RabbitMQConfig.java
│       └── CorsConfig.java
├── src/main/resources/
│   ├── application.properties
│   └── db/changelog/
│       ├── db.changelog-master.xml
│       └── scripts/        ← V000__init_schema, V002__create_tenants,
│                              V003__create_message_logs, V004__drop_api_key
└── pom.xml
```

## Architecture

**Stack**: Spring Boot 3.5 · Java 21 · PostgreSQL · Liquibase · RabbitMQ · Spring Retry · Lombok

Same **3-layer architecture** as connect-rural-api:

```
com.crdev.whatsapp_gateway/
  app/        ← Controllers + DTOs + GlobalExceptionHandler
  business/   ← UseCases + Services + Mappers + Specs
  data/       ← JPA Entities + Repositories + Enums
  config/     ← Security, RabbitMQ, CORS configuration
```

## Security

Todos los endpoints son **públicos** por ahora. La autenticación/autorización será responsabilidad de un microservicio externo (API Gateway).

`SecurityConfig` solo deshabilita CSRF y configura sesiones stateless con `anyRequest().permitAll()`.

## Tenant appKey

`TenantResponse` returns `appKey` (UUID) which equals the tenant's `tenantKey`. This value identifies the tenant as connected and is used to scope message operations:

```
POST /api/messages/send?appKey={tenantKey}
GET  /api/messages?appKey={tenantKey}
```

The `appKey` is NOT stored as a separate column — it is derived from `tenantKey` at mapping time.

## Multi-tenant Webhook

Each tenant gets its own webhook URL: `GET/POST /api/webhook/whatsapp/{tenantKey}`

The tenant registers this URL in their Meta Developer Console (once). The gateway validates using the tenant's own `verify_token` stored in DB.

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

## Key Conventions (same as connect-rural-api)

- UUID primary keys on all entities.
- Soft deletes via `active` boolean on `tenants`.
- Use Cases: one `@Component` per operation with a single `execute(...)` method.
- Mappers (`*AppMapper.java`) in `business/<module>/mapper/` — never map inside controllers.
- Specs (`*Specs.java`) in `business/<module>/specs/` for dynamic filtering.
- DB migrations in `src/main/resources/db/changelog/scripts/` referenced in `db.changelog-master.xml`.
