# API de Workflows — Guía de uso y requests de prueba

Base URL: `http://localhost:8081`

---

## Endpoints disponibles

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/api/workflows?tenantKey={uuid}` | Crear workflow completo |
| `GET` | `/api/workflows?tenantKey={uuid}` | Listar workflows activos del tenant |
| `GET` | `/api/workflows/{workflowKey}` | Obtener workflow por key |
| `PATCH` | `/api/workflows/{workflowKey}/active?active=false` | Activar / desactivar |
| `DELETE` | `/api/workflows/{workflowKey}` | Eliminar workflow |

---

## Requests de prueba

> Reemplaza `TENANT_KEY` con el UUID real de un tenant existente.
> Puedes obtenerlo con `GET /api/tenants`.

---

### 1. Workflow mínimo — Respuesta automática a cualquier mensaje

El workflow siempre responde, sin importar el contenido del mensaje.

```http
POST /api/workflows?tenantKey=TENANT_KEY
Content-Type: application/json

{
  "name": "Respuesta automática siempre",
  "nodes": [
    {
      "ref": "t1",
      "type": "TRIGGER",
      "config": "{\"triggerType\": \"message_received\"}"
    },
    {
      "ref": "a1",
      "type": "ACTION",
      "config": "{\"actionType\": \"SEND_MESSAGE\", \"messageType\": \"TEXT\", \"text\": \"Gracias por tu mensaje, te responderemos pronto.\"}"
    }
  ],
  "edges": [
    { "from": "t1", "to": "a1", "conditionValue": null }
  ]
}
```

---

### 2. Workflow con condición — Solo responde si el mensaje contiene "hola"

```http
POST /api/workflows?tenantKey=TENANT_KEY
Content-Type: application/json

{
  "name": "Saludo automático",
  "nodes": [
    {
      "ref": "t1",
      "type": "TRIGGER",
      "config": "{\"triggerType\": \"message_received\"}"
    },
    {
      "ref": "c1",
      "type": "CONDITION",
      "config": "{\"operator\": \"contains\", \"keyword\": \"hola\"}"
    },
    {
      "ref": "a1",
      "type": "ACTION",
      "config": "{\"actionType\": \"SEND_MESSAGE\", \"messageType\": \"TEXT\", \"text\": \"¡Hola! ¿En qué te puedo ayudar?\"}"
    }
  ],
  "edges": [
    { "from": "t1", "to": "c1", "conditionValue": null },
    { "from": "c1", "to": "a1", "conditionValue": true }
  ]
}
```

> El mensaje se envía solo si el texto contiene "hola" (case-insensitive).
> Si no lo contiene, no pasa nada (no hay rama `false`).

---

### 3. Workflow con dos ramas — Respuesta diferente según la keyword

```http
POST /api/workflows?tenantKey=TENANT_KEY
Content-Type: application/json

{
  "name": "Menú precio vs horario",
  "nodes": [
    {
      "ref": "t1",
      "type": "TRIGGER",
      "config": "{\"triggerType\": \"message_received\"}"
    },
    {
      "ref": "c1",
      "type": "CONDITION",
      "config": "{\"operator\": \"contains\", \"keyword\": \"precio\"}"
    },
    {
      "ref": "a_precio",
      "type": "ACTION",
      "config": "{\"actionType\": \"SEND_MESSAGE\", \"messageType\": \"TEXT\", \"text\": \"Nuestros precios arrancan desde $100. Escríbenos para un presupuesto.\"}"
    },
    {
      "ref": "c2",
      "type": "CONDITION",
      "config": "{\"operator\": \"contains\", \"keyword\": \"horario\"}"
    },
    {
      "ref": "a_horario",
      "type": "ACTION",
      "config": "{\"actionType\": \"SEND_MESSAGE\", \"messageType\": \"TEXT\", \"text\": \"Abrimos de lunes a viernes de 9:00 a 18:00 hs.\"}"
    }
  ],
  "edges": [
    { "from": "t1",      "to": "c1",       "conditionValue": null  },
    { "from": "c1",      "to": "a_precio", "conditionValue": true  },
    { "from": "c1",      "to": "c2",       "conditionValue": false },
    { "from": "c2",      "to": "a_horario","conditionValue": true  }
  ]
}
```

---

### 4. Workflow con imagen

```http
POST /api/workflows?tenantKey=TENANT_KEY
Content-Type: application/json

{
  "name": "Enviar catálogo",
  "nodes": [
    {
      "ref": "t1",
      "type": "TRIGGER",
      "config": "{\"triggerType\": \"message_received\"}"
    },
    {
      "ref": "c1",
      "type": "CONDITION",
      "config": "{\"operator\": \"contains\", \"keyword\": \"catálogo\"}"
    },
    {
      "ref": "a1",
      "type": "ACTION",
      "config": "{\"actionType\": \"SEND_MESSAGE\", \"messageType\": \"IMAGE\", \"mediaUrl\": \"https://example.com/catalogo.jpg\", \"caption\": \"Aquí está nuestro catálogo 2026\"}"
    }
  ],
  "edges": [
    { "from": "t1", "to": "c1", "conditionValue": null },
    { "from": "c1", "to": "a1", "conditionValue": true }
  ]
}
```

---

### 5. Listar workflows del tenant

```http
GET /api/workflows?tenantKey=TENANT_KEY
```

---

### 6. Obtener workflow por key

```http
GET /api/workflows/WORKFLOW_KEY
```

---

### 7. Desactivar workflow (pausar sin eliminar)

```http
PATCH /api/workflows/WORKFLOW_KEY/active?active=false
```

### 8. Reactivar workflow

```http
PATCH /api/workflows/WORKFLOW_KEY/active?active=true
```

---

### 9. Eliminar workflow

```http
DELETE /api/workflows/WORKFLOW_KEY
```

> Elimina el workflow y todos sus nodos y aristas. Acción irreversible.

---

## Referencia de configs por tipo de nodo

### TRIGGER
```json
{"triggerType": "message_received"}
```

### CONDITION — operadores disponibles

| Operador | Ejemplo |
|---|---|
| `contains` | `{"operator": "contains", "keyword": "hola"}` |
| `equals` | `{"operator": "equals", "keyword": "menu"}` |
| `starts_with` | `{"operator": "starts_with", "keyword": "quiero"}` |
| `ends_with` | `{"operator": "ends_with", "keyword": "gracias"}` |

### ACTION — SEND_MESSAGE

**TEXT**
```json
{"actionType": "SEND_MESSAGE", "messageType": "TEXT", "text": "Tu mensaje aquí"}
```

**IMAGE**
```json
{"actionType": "SEND_MESSAGE", "messageType": "IMAGE", "mediaUrl": "https://...", "caption": "Descripción opcional"}
```

**DOCUMENT**
```json
{"actionType": "SEND_MESSAGE", "messageType": "DOCUMENT", "mediaUrl": "https://...", "caption": "Ver adjunto", "filename": "archivo.pdf"}
```

**AUDIO**
```json
{"actionType": "SEND_MESSAGE", "messageType": "AUDIO", "mediaUrl": "https://..."}
```

**VIDEO**
```json
{"actionType": "SEND_MESSAGE", "messageType": "VIDEO", "mediaUrl": "https://...", "caption": "Descripción opcional"}
```

---

## Reglas del grafo

- El workflow debe tener **exactamente un nodo TRIGGER**.
- Los `ref` en `edges[].from` y `edges[].to` deben coincidir con los `ref` de `nodes[]`.
- Aristas de CONDITION: una con `conditionValue: true`, otra con `conditionValue: false` (la rama false es opcional).
- Aristas de TRIGGER y ACTION: `conditionValue: null`.
- Un nodo sin arista saliente termina la ejecución en ese punto.
