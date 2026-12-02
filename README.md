# UNIAJC Logistics Core

Prototipo del motor de procesamiento de pedidos de UNIAJC Logistics.
Curso Ingeniería de Software II (6.º semestre), aplicando patrones de diseño de comportamiento (GoF) y principios SOLID.

## Patrones aplicados

| Patrón | Responsabilidad | Paquete |
|---|---|---|
| Chain of Responsibility | Pipeline de validación (stock → fraude → cobertura) | `validation` |
| State | Ciclo de vida del pedido | `state` |
| Strategy | Cálculo dinámico del envío | `shipping` |
| Observer | Notificaciones y auditoría | `events` |
| Command | Operaciones administrativas reversibles (undo) | `command` |

**Regla de oro:** sin `if/else` ni `switch` para decidir comportamiento por estado o tipo de envío.

## Requisitos

- Java 21
- Maven 3.9+

## Uso

```bash
mvn test                 # ejecutar pruebas unitarias
mvn compile exec:java    # ejecutar la demo (Main)
```

## Estructura

```
src/main/java/co/edu/uniajc/logistics/
├── domain/       entidades y excepciones de dominio
├── validation/   Chain of Responsibility
├── state/        State
├── shipping/     Strategy
├── events/       Observer
├── command/      Command
└── service/      ProcesadorPedidos (orquestador)
docs/uml/         diagramas de clases y de secuencia
```

## Estado del proyecto

- [x] Fase 0: estructura inicial
- [x] Fase 1: dominio base
- [x] Fase 2: State
- [x] Fase 3: Strategy
- [ ] Fase 4: Chain of Responsibility
- [ ] Fase 5: Observer
- [ ] Fase 6: Command
- [ ] Fase 7: integración
- [ ] Fase 8: documentación y UML
