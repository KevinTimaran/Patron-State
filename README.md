# smart-support-state-pattern

Proyecto base en Java 21, Maven y Spring Boot que demuestra el patrón de diseño State con un sistema simple de tickets de soporte. Incluye backend REST y una interfaz web básica servida desde `src/main/resources/static`.

## Qué hace el proyecto

Permite crear tickets de soporte y ejecutar acciones sobre ellos: asignar técnico, iniciar atención, pausar, reanudar, resolver, cerrar, reabrir, cancelar y enviar tickets terminales a la papelera. Cada acción de negocio depende del estado actual del ticket.

## Por qué se aplica el patrón State

Un ticket cambia su comportamiento según su estado. Por ejemplo, un ticket abierto puede asignarse o cancelarse, pero no puede cerrarse directamente. En vez de concentrar estas reglas en grandes bloques `if/else`, el contexto `SupportTicket` delega cada acción al objeto `TicketState` actual.

## Cómo se demuestra SRP

Cada clase tiene una responsabilidad clara:

- `SupportTicket` representa el contexto y delega comportamiento.
- Cada clase de estado define las transiciones válidas para un estado específico.
- `TicketService` administra los tickets en memoria.
- `TicketController` expone la API REST.
- Los DTOs separan los datos de entrada y salida.

## Cómo se demuestra OCP

La lógica de transición está encapsulada por estado. Para agregar un nuevo estado o modificar una regla, se trabaja sobre una clase concreta de estado sin cambiar grandes estructuras condicionales dentro del contexto o del servicio.

## Cómo se evitan condicionales complejos

Las operaciones como `assignTechnician`, `pause` o `close` no preguntan por el estado con `if/else` o `switch`. El ticket llama al método correspondiente de su estado actual, y ese estado decide si permite la transición o lanza una excepción con un mensaje claro en español.

## Cómo se representan las transiciones explícitas

Cada transición válida aparece en la clase del estado que la permite. Por ejemplo, `OpenState` permite pasar a `AssignedState` al asignar técnico y a `CancelledState` al cancelar. Las transiciones inválidas lanzan `IllegalStateException`.

## Papelera

La papelera se implementa como borrado lógico con el campo `deleted`, no como un estado de negocio. Por eso `TicketStatus` conserva únicamente los estados del flujo principal: `OPEN`, `ASSIGNED`, `IN_PROGRESS`, `ON_HOLD`, `RESOLVED`, `CLOSED` y `CANCELLED`.

Solo los tickets `CLOSED` o `CANCELLED` pueden enviarse a la papelera. Desde allí se pueden restaurar o eliminar definitivamente del repositorio en memoria.

## Ejecutar el proyecto

Requisitos:

- Java 21
- Maven

Comando:

```bash
mvn spring-boot:run
```

Luego abre:

```text
http://localhost:8080
```

## Endpoints principales

- `GET /api/tickets`
- `GET /api/tickets/{id}`
- `POST /api/tickets`
- `POST /api/tickets/{id}/assign`
- `POST /api/tickets/{id}/start`
- `POST /api/tickets/{id}/pause`
- `POST /api/tickets/{id}/resume`
- `POST /api/tickets/{id}/resolve`
- `POST /api/tickets/{id}/close`
- `POST /api/tickets/{id}/reopen`
- `POST /api/tickets/{id}/cancel`
- `POST /api/tickets/{id}/trash`
- `POST /api/tickets/{id}/restore`
- `DELETE /api/tickets/{id}`
- `GET /api/tickets/trash`

## Ejemplo de creación

```json
{
  "title": "No puedo iniciar sesión",
  "description": "El sistema muestra credenciales inválidas aunque la contraseña es correcta.",
  "requesterName": "María Gómez"
}
```
