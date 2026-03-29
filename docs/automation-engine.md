# Motor de Automatización (Workflow Engine)

Documentación técnica del motor de automatización tipo workflow integrado en `whatsapp-gateway`.

---

## Índice

1. [Visión general](#visión-general)
2. [Arquitectura](#arquitectura)
3. [Estructura de archivos](#estructura-de-archivos)
4. [Modelo de datos](#modelo-de-datos)
5. [Tipos de nodos](#tipos-de-nodos)
6. [Tipos de trigger](#tipos-de-trigger)
7. [Configuración de nodos (JSON)](#configuración-de-nodos-json)
8. [Variables entre nodos](#variables-entre-nodos)
9. [Estado de conversación (flujos multi-paso)](#estado-de-conversación-flujos-multi-paso)
10. [Flujo de ejecución](#flujo-de-ejecución)
11. [Integración con el sistema existente](#integración-con-el-sistema-existente)
12. [Cómo crear un workflow](#cómo-crear-un-workflow)
13. [Ejemplos de workflows](#ejemplos-de-workflows)
14. [Consideraciones y limitaciones](#consideraciones-y-limitaciones)

---

## Visión general

El motor de automatización permite ejecutar **workflows por tenant** en respuesta a eventos de WhatsApp. Cada workflow es un grafo dirigido compuesto por nodos conectados por aristas.

Características principales:
- Múltiples tipos de trigger (mensaje recibido, status actualizado, keyword exacta)
- Condiciones sobre el texto del mensaje o sobre variables del contexto
- Acciones: enviar mensajes WhatsApp (con persistencia en `message_logs`) y setear variables
- Estado de conversación persistido: flujos multi-paso que se retoman entre mensajes
- API REST completa para gestionar workflows sin tocar la DB

---

## Arquitectura

```
app/
  workflow/                  ← WorkflowController + DTOs
business/
  automation/
    context/                 ← ExecutionContext
    nodes/                   ← NodeType (enum), TriggerType (enum)
    mapper/                  ← WorkflowAppMapper
    usecases/                ← Create, Update, GetByKey, GetByTenant,
                                SetActive, Delete, ProcessIncomingMessage
    ConditionEvaluator.java
    ActionExecutor.java
    NodeExecutor.java
    WorkflowExecutor.java
    WorkflowService.java
data/
  automation/
    WorkflowEntity / WorkflowRepository
    NodeEntity     / NodeRepository
    EdgeEntity     / EdgeRepository
    ConversationStateEntity / ConversationStateRepository
```

---

## Estructura de archivos

### Capa `data/automation/`

| Archivo | Responsabilidad |
|---|---|
| `WorkflowEntity` | Workflow. PK: `workflow_key`. Campos: `tenant_key`, `name`, `active`, `created_at`. |
| `NodeEntity` | Nodo del workflow. PK: `node_key`. Campos: `workflow_key`, `type`, `config` (JSON). |
| `EdgeEntity` | Arista. PK: `edge_key`. Campos: `source_node_key`, `target_node_key`, `condition_value`. |
| `ConversationStateEntity` | Estado de conversación por usuario. PK: `state_key`. Única por `(tenant_key, user_id, workflow_key)`. |
| `WorkflowRepository` | `findByTenantKeyAndActiveTrue` |
| `NodeRepository` | `findByWorkflowKey`, `findByWorkflowKeyAndType` |
| `EdgeRepository` | `findBySourceNodeKey`, `findBySourceNodeKeyAndConditionValue` |
| `ConversationStateRepository` | `findByTenantKeyAndUserIdAndWorkflowKey`, `deleteBy...` |

### Capa `business/automation/`

| Archivo | Responsabilidad |
|---|---|
| `TriggerType` | Enum: `MESSAGE_RECEIVED`, `MESSAGE_STATUS_UPDATED`, `KEYWORD_EXACT` |
| `NodeType` | Enum: `TRIGGER`, `CONDITION`, `ACTION`, `WAIT_FOR_INPUT` |
| `ExecutionContext` | Estado de una ejecución: `tenantKey`, `triggerType`, `userId`, `message`, `messageStatus`, `variables` |
| `ConditionEvaluator` | Evalúa condiciones sobre mensaje o variables |
| `ActionExecutor` | Ejecuta `SEND_MESSAGE` (via `SendMessageUseCase`) y `SET_VARIABLE` |
| `NodeExecutor` | Ejecuta un nodo y devuelve el siguiente |
| `WorkflowExecutor` | Recorre el grafo; gestiona estado de conversación y pausa/reanuda en `WAIT_FOR_INPUT` |
| `WorkflowService` | Carga workflows activos del tenant y ejecuta cada uno |
| `ProcessIncomingMessageUseCase` | Entry point desde RabbitMQ; construye `ExecutionContext` para `MESSAGE_RECEIVED` y `MESSAGE_STATUS_UPDATED` |

---

## Modelo de datos

### `workflows`
```sql
workflow_key  UUID  PK
tenant_key    UUID  FK → tenants
name          VARCHAR(255)
active        BOOLEAN DEFAULT true
created_at    TIMESTAMP
```

### `workflow_nodes`
```sql
node_key      UUID  PK
workflow_key  UUID  FK → workflows (CASCADE)
type          VARCHAR(20)   -- TRIGGER | CONDITION | ACTION | WAIT_FOR_INPUT
config        TEXT          -- JSON
```

### `workflow_edges`
```sql
edge_key          UUID  PK
source_node_key   UUID  FK → workflow_nodes (CASCADE)
target_node_key   UUID  FK → workflow_nodes (CASCADE)
condition_value   BOOLEAN   -- NULL=incondicional, TRUE/FALSE=rama
```

### `conversation_states`
```sql
state_key         UUID  PK
tenant_key        UUID  FK → tenants
user_id           VARCHAR(50)   -- número de teléfono
workflow_key      UUID  FK → workflows (CASCADE)
current_node_key  UUID  FK → workflow_nodes (CASCADE)
variables         TEXT  DEFAULT '{}'  -- JSON snapshot
updated_at        TIMESTAMP
-- UNIQUE (tenant_key, user_id, workflow_key)
```

> Las tablas se crean con `V006__create_automation.sql` y `V007__create_conversation_state.sql`.

---

## Tipos de nodos

| Tipo | Descripción |
|---|---|
| `TRIGGER` | Entrada del workflow. Se evalúa según `triggerType` del config. |
| `CONDITION` | Evalúa una condición booleana y bifurca por `true`/`false`. |
| `ACTION` | Ejecuta una acción (`SEND_MESSAGE`, `SET_VARIABLE`). |
| `WAIT_FOR_INPUT` | Pausa el workflow y espera el siguiente mensaje del usuario. |

---

## Tipos de trigger

| `triggerType` | Cuándo dispara |
|---|---|
| `MESSAGE_RECEIVED` | Cualquier mensaje de texto o media entrante |
| `MESSAGE_STATUS_UPDATED` | Cambio de estado de entrega (DELIVERED, READ, FAILED) |
| `KEYWORD_EXACT` | Solo cuando el mensaje es exactamente igual a `keyword` (case-insensitive) |

---

## Configuración de nodos (JSON)

### TRIGGER

```json
{"triggerType": "MESSAGE_RECEIVED"}
{"triggerType": "MESSAGE_STATUS_UPDATED"}
{"triggerType": "KEYWORD_EXACT", "keyword": "menu"}
```

### CONDITION — operadores disponibles

| Operador | Evalúa sobre | Descripción |
|---|---|---|
| `contains` | mensaje | El mensaje contiene la keyword (default) |
| `equals` | mensaje | El mensaje es exactamente igual a la keyword |
| `starts_with` | mensaje | El mensaje empieza con la keyword |
| `ends_with` | mensaje | El mensaje termina con la keyword |
| `not_contains` | mensaje | El mensaje NO contiene la keyword |
| `is_empty` | mensaje | El mensaje es nulo o vacío |
| `variable_equals` | variable | Una variable del contexto es igual a la keyword |
| `variable_contains` | variable | Una variable del contexto contiene la keyword |

```json
{"operator": "contains",          "keyword": "hola"}
{"operator": "not_contains",      "keyword": "cancelar"}
{"operator": "is_empty"}
{"operator": "variable_equals",   "variable": "intentos", "keyword": "3"}
{"operator": "variable_contains", "variable": "respuesta", "keyword": "si"}
```

### ACTION — SEND_MESSAGE

```json
{"actionType": "SEND_MESSAGE", "messageType": "TEXT",     "text": "Hola!"}
{"actionType": "SEND_MESSAGE", "messageType": "IMAGE",    "mediaUrl": "https://...", "caption": "..."}
{"actionType": "SEND_MESSAGE", "messageType": "DOCUMENT", "mediaUrl": "https://...", "caption": "...", "filename": "doc.pdf"}
{"actionType": "SEND_MESSAGE", "messageType": "AUDIO",    "mediaUrl": "https://..."}
{"actionType": "SEND_MESSAGE", "messageType": "VIDEO",    "mediaUrl": "https://...", "caption": "..."}
```

> Los mensajes enviados desde workflows se persisten en `message_logs` igual que los del endpoint REST.

### ACTION — SET_VARIABLE

```json
{"actionType": "SET_VARIABLE", "key": "intentos", "value": "1"}
{"actionType": "SET_VARIABLE", "key": "producto",  "value": "plan-pro"}
```

### WAIT_FOR_INPUT

No requiere config. El motor guarda el estado y espera el siguiente mensaje del usuario.

```json
{}
```

---

## Variables entre nodos

`ExecutionContext.variables` es un mapa `Map<String, Object>` que persiste durante toda la ejecución del workflow (incluso entre mensajes, gracias al `ConversationStateEntity`).

**Patrón típico:**

```
[ACTION: SET_VARIABLE key=intentos value=0]
    ↓
[CONDITION: variable_equals variable=intentos keyword=3]
    ├─ true  → [ACTION: "Demasiados intentos, adiós"]
    └─ false → [WAIT_FOR_INPUT] → (próximo mensaje reanuda aquí)
```

---

## Estado de conversación (flujos multi-paso)

Cuando un workflow incluye un nodo `WAIT_FOR_INPUT`, el motor pausa la ejecución y persiste en `conversation_states`:
- El `node_key` del nodo siguiente al `WAIT_FOR_INPUT`
- El snapshot de `variables` en ese momento

Cuando el mismo usuario envía el siguiente mensaje, el motor detecta el estado guardado y **reanuda desde ese nodo** en lugar de empezar desde el TRIGGER.

Al completarse el workflow (sin más nodos), el estado se borra automáticamente.

**Ejemplo de flujo multi-paso:**

```
Usuario: "quiero info"
  → TRIGGER(MESSAGE_RECEIVED)
  → ACTION: "¿De qué producto quieres info?" (SEND_MESSAGE)
  → WAIT_FOR_INPUT  ← estado guardado, apunta al siguiente nodo

Usuario: "plan pro"
  → reanuda en CONDITION: variable_equals / contains "plan pro"
  → ACTION: "Aquí está la info del plan pro..."
  → workflow termina, estado borrado
```

---

## Flujo de ejecución

```
RabbitMQ (queue.forward)
  └─ WhatsappEventConsumer
        ├─ ProcessIncomingMessageUseCase.execute(event)
        │     ├─ MESSAGE_RECEIVED       → ctx(triggerType=MESSAGE_RECEIVED)
        │     │                         → ctx(triggerType=KEYWORD_EXACT)   (segundo pase)
        │     └─ MESSAGE_STATUS_UPDATED → ctx(triggerType=MESSAGE_STATUS_UPDATED)
        │
        │     └─ WorkflowService.processForTenant(tenantKey, ctx)
        │           └─ WorkflowExecutor.execute(workflow, ctx)
        │                 ├─ busca ConversationState → reanuda si existe
        │                 ├─ evalúa TRIGGER → descarta si no coincide
        │                 └─ loop: NodeExecutor.execute(nodo, ctx)
        │                       ├─ TRIGGER        → siguiente incondicional
        │                       ├─ CONDITION      → evalúa → rama true/false
        │                       ├─ ACTION         → SEND_MESSAGE / SET_VARIABLE
        │                       └─ WAIT_FOR_INPUT → guarda estado, detiene loop
        │
        └─ CallbackForwarderService.forward(callbackUrl, event)
```

---

## Integración con el sistema existente

Archivos modificados del código pre-existente:

| Archivo | Cambio |
|---|---|
| `WhatsappEventConsumer` | Llama a `ProcessIncomingMessageUseCase` antes del forward |
| `ActionExecutor` | Usa `SendMessageUseCase` en lugar de `WhatsappMessageSenderService` directamente |

---

## Cómo crear un workflow

Ver [workflows-api.md](workflows-api.md) para la referencia completa de la API y requests de prueba.

---

## Ejemplos de workflows

### Flujo multi-paso con WAIT_FOR_INPUT

```
TRIGGER(MESSAGE_RECEIVED)
  → ACTION: "¿Cuál es tu nombre?"
  → WAIT_FOR_INPUT
  → ACTION: SET_VARIABLE key=nombre value=... (*)
  → ACTION: "Hola {nombre}, ¿en qué te ayudo?"
```

> (*) El valor dinámico del mensaje aún no es soportado directamente; usar CONDITION para bifurcar.

### Respuesta según estado de entrega

```
TRIGGER(MESSAGE_STATUS_UPDATED)
  → CONDITION: variable_equals variable=messageStatus keyword=FAILED
      ├─ true  → ACTION: "Tu mensaje no pudo entregarse, intenta más tarde"
      └─ false → (fin)
```

---

## Consideraciones y limitaciones

| Aspecto | Detalle |
|---|---|
| **Condiciones** | Solo operan sobre el campo `text` del mensaje. Mensajes no-texto tienen `text = null`. |
| **Protección ante ciclos** | Límite de 50 pasos por ejecución. Si se supera, el estado se limpia. |
| **Aislamiento de errores** | Un fallo en un workflow no afecta a los demás ni al callback forward. |
| **Múltiples workflows** | Un tenant puede tener varios workflows activos; se ejecutan en orden de BD. |
| **KEYWORD_EXACT vs MESSAGE_RECEIVED** | Ambos se evalúan en el mismo mensaje; pueden coexistir workflows de ambos tipos. |
| **Variables persistidas** | El snapshot de variables se serializa a JSON; los tipos complejos se convierten a String. |
| **Desactivar workflow** | `PATCH /api/workflows/{key}/active?active=false` — sin reinicio de servicio. |
| **Actualizar workflow** | `PUT /api/workflows/{key}` — reemplaza el grafo completo; mantiene el `workflowKey`. |
