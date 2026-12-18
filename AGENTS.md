# AGENTS.md

Personal home-finance app. The owner imports bank-statement Excel files, categorizes the
movements and looks at income/expense charts. Single user, runs locally, no auth.

## Repository layout

Monorepo (git root = this folder):

- `back/` — Spring Boot 3.1 + Java 21, Spring Data JDBC, H2 (file), Flyway. Package root
  `com.igmun.homefinance`.
- `front/` — Angular 16 (NgModule-based, not standalone), Angular Material + Tailwind,
  Chart.js.
- `Makefile` — entry point for running/building/checking both apps.

Communication: the front calls `http://localhost:8080/api/v0/...` (URL hardcoded in each
service, no environment files). Back runs on 8080, front on 4200.

## Commands

There is no Maven wrapper: use `mvn`. Prefer the `make` targets.

| Goal | Command |
|---|---|
| Verify everything compiles (run after every change) | `make check` |
| Backend tests | `cd back && mvn -q test` |
| Single backend test | `cd back && mvn -q test -Dtest=ClassName#method` |
| Frontend only: compile | `make check-front` (dev build) |
| Run both apps on sample data (**use this to try changes**) | `make start-dev` |
| Run both apps on the owner's real data | `make start` |

### Databases

- **Real data**: H2 file at `~/.home_finance/data` (default profile, `make start`). The
  owner's actual bank movements. Don't use it to try things out.
- **Dev profile** (`make start-dev` / `start-back-dev`): in-memory H2, rebuilt on every start
  from the migrations plus `db/devdata/R__dev_sample_data.sql` (categories, two accounts, 12
  months of movements relative to today). Extend that file when a feature needs more data.
- **Tests**: in-memory H2 with the same sample data, via
  `back/src/test/resources/config/application.properties`. Tests never touch the real DB.

### Known state (2026-12)

- `npm run build` (production) fails on the bundle size budget; use the dev build
  (`make check-front`) to verify compilation.
- The frontend has no unit tests and `make test` runs Karma (needs Chrome, watches): don't use
  it; run backend tests directly.

## Domain

| Bounded context | Responsibility |
|---|---|
| `position` | A bank movement (date, amount, description, category, account). `Type` is derived from the sign of the amount (`<= 0` → EXPENSE). Excel/CSV import lives here. |
| `category` | Two-level tree: a **group** (`parentId == null`) contains **subcategories**. Tags are stored upper-cased and are the identity (`equals` by tag). Category id `1` is the fallback "uncategorized" one. |
| `categoryindex` | Auto-categorization memory: maps an exact position description → category id. Filled by `CategoryAssignedEventListener` when the user assigns a category. |
| `account` | Bank account or card (`AccountType`: CHECKING, CREDIT_CARD, …). Created on import if missing. |
| `summary` | Income/expense and monthly summaries for the dashboard. |
| `graph` | Chart data: an *extractor* turns positions into raw data, a *converter* shapes it for Chart.js. |
| `shared` | `DomainEvent`, `ApplicationEventBus` (wraps Spring events), colors. |

### Import flow (`POST /api/v0/positions/import/{account|card}`)

1. `ExcelPositionRepository` reads sheet 0 of the bank's Excel export: header on row 7, data
   from row 9. Columns are found by Spanish header names (`fecha`, `concepto`, `fecha valor` /
   `fecha de operación`, `importe` / `importe de la operación`, `saldo`).
2. `ImportService`: card imports go to account `"<name> (Card)"`; movements containing
   `TARJ.CRDTO` (the card's monthly settlement in the checking account) are dropped to avoid
   double counting; each movement gets its category from `categoryindex` (exact description
   match) or category `1`.
3. Dedup is by date only: for an existing account, only movements strictly **after** the
   newest stored date are saved.

### Assigning a category

`PUT /api/v0/positions/category` assigns the category to **every** position with the same
description, then publishes `CategoryAssignedEvent` so future imports reuse it.

## Backend conventions

- Layers per context: `domain/` (entities, value objects, events, repository interfaces) →
  `application/` (one `@Service` per use case, e.g. `AssignCategoryService`) →
  `infrastructure/{rest,persistence,excel,csv,eventlisteners}`.
- Persistence: domain repository interface, implemented by a `*JdbcRepositoryAdapter` that
  wraps a Spring Data JDBC `*JdbcRepository` and maps `*Jdbc` rows with a `*JdbcMapper`. SQL in
  `@Query` with `@Param`.
- REST: `@RestController @CrossOrigin("*") @RequestMapping("/api/v0/<resource>")`; request DTOs
  are records; mappers convert domain ↔ DTO. Dates as `@DateTimeFormat(pattern =
  "yyyy-MM-dd")`.
- Money is `BigDecimal`, dates are `LocalDate`. Constructor injection via
  `@RequiredArgsConstructor`. Not found → `NoSuchElementException`.
- Schema changes: add a new `back/src/main/resources/db/migration/V<n>__<desc>.sql`. Never edit
  an applied migration (the owner's DB would fail checksum validation). Every migration must
  work both on an empty DB (dev/tests) and on the owner's existing DB; check it with
  `cd back && mvn -q test` plus `make start-back-dev`. `schema.sql` and `data.sql` are legacy
  and not executed (`spring.sql.init.mode=never`).
- Style: 2-space indent, 100-char lines, Lombok.

## Frontend conventions

- Feature folders under `front/src/app/<feature>/` with `pages/`, `components/`,
  `service(s)/`, `model/`. Every component must be declared in `app.module.ts`.
- Services are `@Injectable({ providedIn: 'root' })`, expose Observables and hold the API URL in
  `private readonly url`.
- UI is Angular Material components plus Tailwind utility classes (`important: true`, so
  Tailwind wins over Material styles).
- Prefer for new code: single quotes, explicit types, `readonly` fields,
  `takeUntilDestroyed()` for subscriptions. Existing code is not consistent about this; don't
  reformat unrelated code.

## Working agreements

- Keep changes scoped; a feature that touches the API changes back and front in the same
  commit.
- Run `make check` and `cd back && mvn -q test` before declaring a change done; report results
  honestly.
- Don't push, and don't delete or reset `~/.home_finance/`, without asking.
