# Architecture d'ArganCoop

## Feature-Driven Clean Architecture

```
┌──────────────────────────────────────────────┐
│           PRESENTATION (JavaFX)               │
│  Screens · Controllers · Components · FXML   │
│  ViewModel → ObservableValue<T> / Bindings   │
└─────────────────────┬────────────────────────┘
                      │ dépend de
┌─────────────────────▼────────────────────────┐
│           APPLICATION (Use Cases)             │
│  Interfaces + Impls (orchestration métier)   │
│  @RequiresPermission pour sécurité           │
└─────────────────────┬────────────────────────┘
                      │ dépend de (via interfaces)
┌─────────────────────▼────────────────────────┐
│           DOMAINE (Entités Pures)             │
│  Entity · ValueObject · Repository (interface)│
│  Aucune dépendance framework                  │
└─────────────────────┬────────────────────────┘
                      │ implémenté par
┌─────────────────────▼────────────────────────┐
│           DONNÉES (Spring Boot)               │
│  JPA Entities · RepositoryImpl · Mappers     │
│  Datasources · DTOs · Flyway Migrations      │
└──────────────────────────────────────────────┘
```

## Règles de Dépendance

- Domaine → rien (pur Java)
- Application → Domaine uniquement
- Données → implémente les interfaces du Domaine
- Présentation → Application uniquement (via Use Cases)
- Pas d'import Spring dans le Domaine
- Pas de JavaFX dans les Use Cases ou le Domaine

## Flux de Navigation

```
Login → Dashboard → [Modules] → Admin / Paramètres
```

Chaque écran possède un `ViewModel` qui expose des propriétés JavaFX observables.
Les controllers FXML lient leur UI au ViewModel via `Bindings`.
Les Use Cases sont exécutés dans des `FxTask<T>` pour ne pas bloquer le thread UI.
