# Motor de Automatización (Workflow Engine)

Documentación técnica del motor de automatización tipo workflow integrado en `whatsapp-gateway`.

---

## Índice

1. [Visión general](#visión-general)
2. [Arquitectura](#arquitectura)
3. [Estructura de archivos](#estructura-de-archivos)
4. [Modelo de datos](#modelo-de-datos)
5. [Tipos de nodos](#tipos-de-nodos)
6. [Configuración de nodos (JSON)](#configuración-de-nodos-json)
7. [Flujo de ejecución](#flujo-de-ejecución)
8. [Integración con el sistema existente](#integración-con-el-sistema-existente)
9. [Cómo crear un workflow](#cómo-crear-un-workflow)
10. [Ejemplos de workflows](#ejemplos-de-workflows)
11. [Consideraciones y limitaciones](#consideraciones-y-limitaciones)

---

## Visión general

El motor de automatización permite ejecutar **workflows por tenant** en respuesta a mensajes entrantes de WhatsApp. Cada workflow es un grafo dirigido compuesto por nodos (TRIGGER, CONDITION, ACTION) conectados por aristas (edges).

El motor se activa automáticamente al recibir un mensaje a través de RabbitMQ, sin modificar el flujo de callback existente.

---

## Arquitectura

El motor sigue la misma arquitectura de 3 capas del proyecto:

```
app/          ← (sin cambios; los workflows se configuran vía DB)
business/
  automation/
    context/          ← ExecutionContext
    nodes/            ← NodeType (enum)
    usecases/         ← ProcessIncomingMessageUseCase
    ConditionEvaluator.java
    ActionExecutor.java
    NodeExecutor.java
    WorkflowExecutor.java
    WorkflowService.java
data/
  automation/
    WorkflowEntity.java
    NodeEntity.java
    EdgeEntity.java
    WorkflowRepository.java
    NodeRepository.java
    EdgeRepository.java
```

---

## Estructura de archivos

### Capa `data/automation/`

| Archivo | Responsabilidad |
|---|---|
| `WorkflowEntity` | Entidad JPA que representa un workflow. Campos: `workflow_key`, `tenant_key`, `name`, `active`, `created_at`. |
| `NodeEntity` | Entidad JPA que representa un nodo del workflow. Campos: `node_key`, `workflow_key`, `type` (enum), `config` (JSON). |
| `EdgeEntity` | Entidad JPA que representa una arista entre nodos. Campos: `edge_key`, `source_node_key`, `target_node_key`, `condition_value` (Boolean nullable). |
| `WorkflowRepository` | `findByTenantKeyAndActiveTrue(UUID)` — carga los workflows activos de un tenant. |
| `NodeRepository` | `findByWorkflowKey(UUID)` y `findByWorkflowKeyAndType(UUID, NodeType)`. |
| `EdgeRepository` | `findBySourceNodeKey(UUID)` y `findBySourceNodeKeyAndConditionValue(UUID, Boolean)`. |

### Capa `business/automation/`

| Archivo | Responsabilidad |
|---|---|
| `NodeType` | Enum con los tres tipos de nodo: `TRIGGER`, `CONDITION`, `ACTION`. |
| `ExecutionContext` | Objeto que transporta el estado de una ejecución: `tenantKey`, `userId` (número de teléfono del remitente), `message` (texto del mensaje), `variables` (mapa de datos extra). |
| `ConditionEvaluator` | Lee el config JSON de un nodo CONDITION y evalúa la condición contra el mensaje del contexto. |
| `ActionExecutor` | Lee el config JSON de un nodo ACTION y ejecuta la acción (ej. enviar mensaje) usando servicios ya existentes. |
| `NodeExecutor` | Ejecuta un nodo y devuelve el siguiente nodo a ejecutar. Aplica la lógica de navegación de aristas. |
| `WorkflowExecutor` | Recorre el grafo desde el TRIGGER hasta el final. Protege contra ciclos con un límite de 50 pasos. |
| `WorkflowService` | Carga todos los workflows activos de un tenant y los ejecuta uno a uno. Aísla errores por workflow. |
| `ProcessIncomingMessageUseCase` | Punto de entrada del motor. Filtra solo eventos `MESSAGE_RECEIVED` y construye el `ExecutionContext`. |

---

## Modelo de datos

### Tabla `workflows`

```sql
CREATE TABLE whatsapp_gateway.workflows (
    workflow_key  UUID         PRIMARY KEY DEFAULT public.uuid_generate_v4(),
    tenant_key    UUID         NOT NULL REFERENCES tenants (tenant_key),
    name          VARCHAR(255) NOT NULL,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP    NOT NULL DEFAULT NOW()
);
```

### Tabla `workflow_nodes`

```sql
CREATE TABLE whatsapp_gateway.workflow_nodes (
    node_key      UUID        PRIMARY KEY DEFAULT public.uuid_generate_v4(),
    workflow_key  UUID        NOT NULL REFERENCES workflows (workflow_key) ON DELETE CASCADE,
    type          VARCHAR(20) NOT NULL,   -- TRIGGER | CONDITION | ACTION
    config        TEXT                    -- JSON específico del tipo de nodo
);
```

### Tabla `workflow_edges`

```sql
CREATE TABLE whatsapp_gateway.workflow_edges (
    edge_key          UUID    PRIMARY KEY DEFAULT public.uuid_generate_v4(),
    source_node_key   UUID    NOT NULL REFERENCES workflow_nodes (node_key) ON DELETE CASCADE,
    target_node_key   UUID    NOT NULL REFERENCES workflow_nodes (node_key) ON DELETE CASCADE,
    condition_value   BOOLEAN             -- NULL = incondicional, TRUE/FALSE = rama de condición
);
```

> Las tres tablas se crean con la migración Liquibase `V006__create_automation.sql`.

---

## Tipos de nodos

### TRIGGER

Nodo de entrada del workflow. Se activa cuando llega un mensaje de WhatsApp (`MESSAGE_RECEIVED`). Cada workflow debe tener exactamente un nodo TRIGGER.

El motor lo busca automáticamente al iniciar la ejecución; no requiere lógica especial en el config.

### CONDITION

Evalúa una condición booleana sobre el texto del mensaje. Si se cumple, sigue la arista con `condition_value = true`; si no, sigue la arista con `condition_value = false`.

Operadores soportados:

| Operador | Descripción |
|---|---|
| `contains` | El mensaje contiene la keyword (default) |
| `equals` | El mensaje es exactamente igual a la keyword |
| `starts_with` | El mensaje empieza con la keyword |
| `ends_with` | El mensaje termina con la keyword |

> La comparación es **case-insensitive**.

### ACTION

Ejecuta una acción. Actualmente soporta `SEND_MESSAGE`, que usa `WhatsappMessageSenderService` para enviar un mensaje de WhatsApp al remitente original.

Tipos de mensaje soportados en automatización: `TEXT`, `IMAGE`, `VIDEO`, `AUDIO`, `DOCUMENT`.

---

## Configuración de nodos (JSON)

### TRIGGER

```json
{
  "triggerType": "message_received"
}
```

### CONDITION

```json
{
  "operator": "contains",
  "keyword": "hola"
}
```

### ACTION — Texto

```json
{
  "actionType": "SEND_MESSAGE",
  "messageType": "TEXT",
  "text": "¡Hola! ¿En qué te puedo ayudar?"
}
```

### ACTION — Imagen

```json
{
  "actionType": "SEND_MESSAGE",
  "messageType": "IMAGE",
  "mediaUrl": "https://example.com/imagen.jpg",
  "caption": "Mira esto"
}
```

### ACTION — Documento

```json
{
  "actionType": "SEND_MESSAGE",
  "messageType": "DOCUMENT",
  "mediaUrl": "https://example.com/catalogo.pdf",
  "caption": "Nuestro catálogo",
  "filename": "catalogo-2025.pdf"
}
```

---

## Flujo de ejecución

```
RabbitMQ (queue.forward)
  └─ WhatsappEventConsumer.consume(event)
        │
        ├─ ProcessIncomingMessageUseCase.execute(event)
        │     │  filtra: solo EVENT = "MESSAGE_RECEIVED"
        │     │  construye ExecutionContext { tenantKey, userId, message }
        │     │
        │     └─ WorkflowService.processForTenant(tenantKey, ctx)
        │           │  carga workflows activos del tenant
        │           │
        │           └─ WorkflowExecutor.execute(workflow, ctx)
        │                 │  busca nodo TRIGGER
        │                 │
        │                 └─ loop: NodeExecutor.execute(nodo, ctx)
        │                       ├─ TRIGGER   → siguiente nodo incondicional
        │                       ├─ CONDITION → evalúa → rama true/false
        │                       └─ ACTION    → ejecuta → siguiente incondicional
        │
        └─ CallbackForwarderService.forward(callbackUrl, event)
              (comportamiento existente, sin cambios)
```

### Navegación de aristas

| Tipo de nodo | Arista seguida |
|---|---|
| TRIGGER | La arista con `condition_value = NULL` |
| CONDITION (true) | La arista con `condition_value = TRUE` |
| CONDITION (false) | La arista con `condition_value = FALSE` |
| ACTION | La arista con `condition_value = NULL` (si existe) |

---

## Integración con el sistema existente

El único archivo modificado del código existente fue `WhatsappEventConsumer`:

```java
// ANTES
public void consume(GatewayEventDto event) {
    forwarderService.forward(event.getCallbackUrl(), event);
}

// DESPUÉS
public void consume(GatewayEventDto event) {
    processIncomingMessageUseCase.execute(event);   // ← nueva línea
    forwarderService.forward(event.getCallbackUrl(), event);
}
```

El motor de automatización se ejecuta **antes** del forward al callback, de forma transparente. Si no hay workflows activos para el tenant, el comportamiento es idéntico al original.

---

## Cómo crear un workflow

Los workflows se configuran directamente en base de datos. A continuación un script SQL de ejemplo completo:

```sql
-- Variables (reemplazar con UUIDs reales)
-- TENANT_KEY   = UUID del tenant existente en la tabla tenants
-- WF_KEY       = nuevo UUID para el workflow
-- TRIGGER_KEY  = nuevo UUID para el nodo TRIGGER
-- COND_KEY     = nuevo UUID para el nodo CONDITION
-- ACTION_KEY   = nuevo UUID para el nodo ACTION

-- 1. Crear workflow
INSERT INTO whatsapp_gateway.workflows (workflow_key, tenant_key, name)
VALUES ('<WF_KEY>', '<TENANT_KEY>', 'Saludo automático');

-- 2. Nodo TRIGGER
INSERT INTO whatsapp_gateway.workflow_nodes (node_key, workflow_key, type, config)
VALUES ('<TRIGGER_KEY>', '<WF_KEY>', 'TRIGGER',
        '{"triggerType": "message_received"}');

-- 3. Nodo CONDITION
INSERT INTO whatsapp_gateway.workflow_nodes (node_key, workflow_key, type, config)
VALUES ('<COND_KEY>', '<WF_KEY>', 'CONDITION',
        '{"operator": "contains", "keyword": "hola"}');

-- 4. Nodo ACTION
INSERT INTO whatsapp_gateway.workflow_nodes (node_key, workflow_key, type, config)
VALUES ('<ACTION_KEY>', '<WF_KEY>', 'ACTION',
        '{"actionType": "SEND_MESSAGE", "messageType": "TEXT", "text": "¡Hola! ¿Cómo te puedo ayudar?"}');

-- 5. Aristas
INSERT INTO whatsapp_gateway.workflow_edges (source_node_key, target_node_key, condition_value)
VALUES ('<TRIGGER_KEY>', '<COND_KEY>',   NULL);   -- TRIGGER → CONDITION (incondicional)

INSERT INTO whatsapp_gateway.workflow_edges (source_node_key, target_node_key, condition_value)
VALUES ('<COND_KEY>',    '<ACTION_KEY>', TRUE);   -- CONDITION → ACTION (cuando se cumple)
```

---

## Ejemplos de workflows

### Ejemplo 1 — Respuesta simple a "hola"

```
[TRIGGER] → [CONDITION: contains "hola"] → (true)  → [ACTION: "¡Hola! ¿En qué te puedo ayudar?"]
                                          → (false) → (fin)
```

### Ejemplo 2 — Menú de opciones con dos ramas

```
[TRIGGER]
    └─ [CONDITION: contains "precio"]
          ├─ (true)  → [ACTION: "Nuestros precios están en ..."]
          └─ (false) → [CONDITION: contains "horario"]
                            ├─ (true)  → [ACTION: "Abrimos de lunes a viernes 9-18h"]
                            └─ (false) → (fin)
```

### Ejemplo 3 — Acción incondicional (siempre responde)

```
[TRIGGER] → [ACTION: "Gracias por tu mensaje, te responderemos pronto."]
```

En este caso el TRIGGER se conecta directamente a un ACTION con una arista incondicional (`condition_value = NULL`).

---

## Consideraciones y limitaciones

| Aspecto | Detalle |
|---|---|
| **Evaluación de condiciones** | Solo opera sobre el campo `text` del mensaje. Mensajes de tipo imagen, audio, etc. tienen `text = null`; las condiciones evaluarán contra cadena vacía. |
| **Protección ante ciclos** | El `WorkflowExecutor` tiene un límite de **50 pasos** por ejecución. Si se supera, se registra un error y se detiene el workflow. |
| **Aislamiento de errores** | Un fallo en un workflow no interrumpe los demás workflows del mismo tenant ni el callback forward. |
| **Múltiples workflows** | Un tenant puede tener varios workflows activos. Se ejecutan en el orden que devuelve la base de datos. |
| **Desactivar un workflow** | Basta con setear `active = false` en la tabla `workflows`. No requiere reinicio del servicio. |
| **Soporte de acciones futuras** | `ActionExecutor` puede extenderse con nuevos `actionType` sin modificar el motor central. |
| **Variables entre nodos** | `ExecutionContext.variables` está disponible para extensiones futuras (paso de datos entre nodos). Actualmente no se utiliza. |
