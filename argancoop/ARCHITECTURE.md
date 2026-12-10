# ArganCoop Desktop — Architecture Overview

**ArganCoop** is a professional desktop ERP/management application for argan oil cooperatives in Morocco. Built with JavaFX 23 + Spring Boot 3.3 + clean architecture, it runs as a standalone offline desktop application using an embedded H2 database (dev) or PostgreSQL (production).

---

## Purpose

Manage the full lifecycle of a cooperative's operations:

- **Sales Orders** — Create, confirm, prepare, deliver, and cancel client orders with PDF invoices
- **Inventory** — Physical stock counts with validation that adjusts product quantities
- **CRM** — Client, supplier, worker, and employee management
- **Production** — Raw materials (argan nuts, herbs), packaging inventory, product manufacturing
- **Finance** — Purchase recording, worker payments, employee payroll
- **Attendance** — Daily worker presence tracking
- **Reporting** — PDF/Excel report generation, dashboard KPIs with charts
- **Administration** — User roles (SUPER_ADMIN / ADMIN / MANAGER / AGENT / LECTEUR), audit logs, database backups

---

## Technology Stack

| Layer | Technology |
|---|---|
| **Language** | Java 21 |
| **Desktop UI** | JavaFX 23.0.2 (ControlsFX, Ikonli/FontAwesome5) |
| **Framework** | Spring Boot 3.3.4 (DI, JPA, Security, AOP, Validation) |
| **Database** | H2 (dev), PostgreSQL (prod) |
| **Migrations** | Flyway (22 migration files) |
| **ORM** | Hibernate / Spring Data JPA |
| **Build** | Maven 3.9+, `javafx-maven-plugin` for `mvn javafx:run` |
| **Packaging** | `jpackage` → native Windows EXE/MSI installer |
| **Testing** | JUnit 5, Mockito, TestFX |

### Key Libraries

| Library | Purpose |
|---|---|
| **MapStruct** 1.6.3 | Entity-to-domain mapping |
| **Lombok** 1.18.38 | Boilerplate reduction |
| **Apache POI** 5.3.0 | Excel export |
| **iText7** 7.2.6 | PDF generation (invoices, reports) |
| **jjwt** 0.12.5 | JWT token auth for desktop sessions |
| **BouncyCastle** 1.78.1 | Password hashing (PBKDF2-HMAC-SHA512) |
| **Guava** 33.2.1 | EventBus for decoupled domain events |
| **ControlFX** 11.2.1 | Advanced JavaFX UI components |
| **Ikonli** 12.3.1 | FontAwesome5 icons in UI |
| **HikariCP** | Connection pooling |
| **JaCoCo** 0.8.11 | Code coverage |

---

## Architecture

### Hexagonal (Clean Architecture)

Each feature module follows a strict layered structure:

```
module/
  domain/
    entities/       -- Pure POJOs with business methods (no framework annotations)
    repositories/   -- Interface only
    usecases/       -- Input → execute → output (single-responsibility)
  data/
    entities/       -- JPA entities (Jakarta Persistence)
    repositories/   -- Spring Data JPA interfaces + Impl classes
    mappers/        -- MapStruct interfaces
  presentation/
    screens/        -- JavaFX VBox screens (Spring @Component)
    components/     -- Reusable UI parts (table, form, detail)
    viewmodels/     -- JavaFX observable properties + delegation to use cases
```

### Package Layout

```
ma.argancoop/
├── ArganCoopApplication.java       -- Spring Boot entry point
├── ArganCoopJavaFXApp.java         -- JavaFX Application.launch()
├── application/                     -- App layer
│   ├── controllers/                 -- 16 FXML controllers (Spring @Component)
│   ├── navigation/                  -- NavigationManager, Route (29 routes), RouteGuard
│   ├── providers/                   -- AuthProvider, LocaleProvider, ThemeProvider
│   └── session/                     -- SessionManager, UserSession
├── core/                            -- Infrastructure
│   ├── i18n/                        -- I18nService (French + Arabic, RTL support)
│   ├── pdf/                         -- PdfTemplateEngine (iText7)
│   ├── excel/                       -- ExcelExporter (POI)
│   ├── security/                    -- JwtService, PasswordHasher, EncryptionService
│   ├── backup/                      -- AutoBackupService (daily cron at 2 AM)
│   └── utils/                       -- Debounce, PaginationHelper
├── shared/                          -- Cross-cutting
│   ├── events/                      -- AppEventBus (Guava), domain events
│   ├── authorization/               -- PermissionChecker, RoleGuard, @RequiresPermission
│   ├── presentation/components/     -- Sidebar, navbar, search bar, pagination, toast, etc.
│   └── constants/                   -- Roles, Permissions (49), Routes
└── modules/                         -- 15 feature modules
    ├── auth/                        -- Login, user management
    ├── admin/                       -- System administration
    ├── dashboard/                   -- KPIs, charts, quick actions
    ├── commandes/                   -- Sales orders (central module)
    ├── clients/                     -- Customer management
    ├── produits/                    -- Product catalog + stock movements
    ├── matieres/                    -- Raw materials
    ├── emballages/                  -- Packaging inventory
    ├── fournisseurs/                -- Supplier management
    ├── travailleurs/                -- Daily workers + attendance
    ├── employes/                    -- Employees + payroll
    ├── inventaire/                  -- Physical stock inventory
    ├── rapports/                    -- Reports & analytics
    ├── notifications/               -- In-app notification center
    └── parametres/                  -- Application settings
```

---

## Desktop UI (JavaFX)

- **26 FXML views** loaded dynamically by NavigationManager using `FXMLLoader` + Spring `controllerFactory`
- **MainLayout** — persistent sidebar (module navigation) + content area
- **Routing** — `Route` enum maps each module to its FXML path; `RouteGuard` enforces permissions
- **i18n** — All labels use `%key` references resolved from `messages_fr.properties` (~800 keys) or `messages_ar.properties` (~710 keys). RTL auto-toggled in Arabic.
- **Styling** — 4 CSS files (962+33+22+297 lines): earth-tone palette (argan gold #C9953C, dark wood #2C1810, cream #F5F0E8) with full dark mode and RTL support
- **Window** — 1280×820 default, 1100×768 minimum, custom `.ico` icon, native EXE installer via jpackage

---

## Security

| Feature | Implementation |
|---|---|
| **Password hashing** | PBKDF2WithHmacSHA512 (600K iterations) + legacy BCrypt compat |
| **Constant-time comparison** | `slowEquals()` to prevent timing attacks |
| **Session tokens** | JWT (HMAC-SHA, 8-hour expiry, auto-refresh at 4h) |
| **Token revocation** | In-memory blacklist + persistent `RevokedTokenJpaEntity` |
| **Account locking** | Exponential backoff after 5 failed attempts |
| **Role hierarchy** | SUPER_ADMIN > ADMIN > MANAGER > AGENT > LECTEUR |
| **49 granular permissions** | Per-module CRUD + actions (export, confirm, validate, adjust stock) |
| **Secure credential store** | Encrypted storage for sensitive config |
| **Audit logging** | `@Auditable` annotation + JPA interceptor |

---

## Database

- **Dev:** H2 file-based at `~/.argancoop/data/cooperative` (AUTO_SERVER for multi-process)
- **Prod:** PostgreSQL with Flyway migrations
- **22 migration files** covering all 15+ tables, indexes, seed data, and security hardening
- **Timezone:** Africa/Casablanca
- **Connection pool:** HikariCP (max 5)

---

## Events (Guava EventBus)

Decoupled cross-module communication:

| Event | Handler |
|---|---|
| `CommandeCreatedEvent` | Notification creation, stock reservation |
| `InventaireCreatedEvent` | Notification creation |
| `StockLowEvent` → `StockLowEventListener` | Creates stock alert notification + DB record |

---

## Key Flows

### Login → Dashboard
1. User enters credentials → `LoginController`
2. `SessionManager.authenticate()` → `LoginUseCase`
3. Password verified (PBKDF2), JWT generated, `UserSession` populated
4. `NavigationManager.navigateTo(DASHBOARD)` → loads `MainLayout` + `DashboardView`

### Order Lifecycle
`EN_ATTENTE` → `CONFIRMEE` → `EN_PREPARATION` → `PRETE` → `LIVREE`
(Any state → `ANNULEE` with required motif)

### Inventory Count
`EN_COURS` → (stock count) → `TERMINE` → `VALIDE` (adjusts product stock)

---

## Build & Run

```bash
# Development (embedded H2)
mvn javafx:run

# Package native installer (Windows)
mvn clean package jpackage:jpackage

# Run tests
mvn test
```
