# AGENTS.md

This file contains guidelines for agentic coding assistants working in this home finance codebase.

## Project Structure

This is a monorepo with two applications:
- `home-finance/`: Spring Boot 3.1.0 + Java 21 backend (DDD architecture)
- `home-finance-front/`: Angular 16 + TypeScript frontend

## Build, Lint, and Test Commands

### Backend (home-finance/)

```bash
cd home-finance

# Build the project
./mvnw clean install

# Run tests
./mvnw test

# Run a single test class
./mvnw test -Dtest=ClassName

# Run a single test method
./mvnw test -Dtest=ClassName#methodName

# Run the application
./mvnw spring-boot:run
```

### Frontend (home-finance-front/)

```bash
cd home-finance-front

# Start dev server
npm start
# or
ng serve

# Build for production
npm run build
# or
ng build

# Run tests (Karma/Jasmine)
npm run test
# or
ng test

# Run a single test spec
ng test --include='**/filename.spec.ts'
```

## Backend Code Style (Java)

### Architecture Pattern
Domain-Driven Design (DDD) with three layers per domain:
- `domain/`: Business logic, entities, value objects, events, repositories (interfaces)
- `application/`: Application services, use cases
- `infrastructure/`: Implementations (REST controllers, JDBC repositories, CSV, event listeners)

### Code Conventions
- Indentation: 2 spaces
- Line length: 100 characters
- Character encoding: UTF-8
- Line ending: LF (Unix)
- Use Lombok annotations to reduce boilerplate:
  - `@Getter` for read-only fields
  - `@Setter` only for mutable fields (prefer immutability)
  - `@RequiredArgsConstructor` for constructor injection
  - `@NoArgsConstructor` for JPA/JDBC entities
- Package naming: `com.igmun.homefinance.{boundedcontext}.{layer}`

### Domain Model Patterns
- Use static factory methods for entity creation: `Position.createPosition(...)`
- Domain events extend `DomainEvent` and are published via `ApplicationEventBus`
- Repository interfaces in domain layer, implementations in infrastructure
- Use `BigDecimal` for all monetary values (never double/float)
- Use `LocalDate` for dates (no java.util.Date)

### Service Layer
- Application services use constructor injection (no @Autowired on fields)
- Services are annotated with `@Service` and `@RequiredArgsConstructor`
- Use `Optional` for nullable return values from repositories
- Throw `NoSuchElementException` for not found cases

### REST Controllers
- Use `@RestController`, `@CrossOrigin("*")`, `@RequiredArgsConstructor`
- Request DTOs use records (e.g., `record CreateCategoryRequest(...)`)
- Response DTOs use classes with constructor and field access
- Use `@ResponseStatus` for success codes other than 200 OK
- Date params: `@DateTimeFormat(pattern = "yyyy-MM-dd")`

### Database
- Spring Data JDBC (not JPA)
- SQL queries in `@Query` annotations on repository interfaces
- Use parameter binding with `@Param`

## Frontend Code Style (TypeScript/Angular)

### Code Conventions
- Indentation: 2 spaces
- Quotes: Single quotes for strings
- Strict TypeScript mode enabled
- Character encoding: UTF-8
- Line ending: LF
- Insert final newline at end of file
- Trim trailing whitespace

### Component Organization
- File naming: `kebab-case.component.ts` / `.html` / `.scss`
- Decorator order: `@Component({ selector, templateUrl, styleUrls })`
- Use `standalone: false` (NgModule-based)
- Define `selector` in kebab-case: `app-feature-name`

### TypeScript Patterns
- Use interfaces for data contracts, classes for logic
- Model pattern: Interface for raw data + Class with constructor for typing
- Readonly properties on interfaces: `readonly field: type`
- Use `readonly` for all class properties (prefer immutability)
- Export interfaces and enums, import them explicitly

### RxJS Patterns
- Services expose Observables, not Subjects directly
- Use `shareReplay(1)` for caching HTTP responses
- Use `takeUntilDestroyed()` in components to auto-unsubscribe
- Use operators: `map`, `filter`, `tap`, `switchMap`, `scan`
- Use `BehaviorSubject` for state that needs initial value

### Services
- Use `@Injectable({ providedIn: 'root' })` for singleton services
- Private HTTP endpoint as readonly field: `private readonly url = '...'`
- Constructor injection with `private httpClient: HttpClient`
- Methods return Observables, not Promises

### Imports
- Angular imports first: `import { Component } from '@angular/core';`
- Third-party imports second
- Relative imports third (starting with `./` or `../`)
- Group RxJS imports: `import { map, filter } from 'rxjs';`

### General TypeScript
- Use explicit types for function parameters and return types
- Use union types for multiple options: `type?: PositionType`
- Default parameters in function signatures: `exclusions: string[] = []`

## General Conventions

### EditorConfig (applies to both projects)
- UTF-8 encoding
- 2-space indentation
- LF line endings
- Trim trailing whitespace
- Insert final newline
- Max line length: 100 (Java), unlimited (TypeScript)

### Import Ordering
1. Java: JDK/Standard library → Third-party → Application
2. TypeScript: Angular core → Angular modules → RxJS → Third-party → Relative

### Error Handling
- Backend: Return appropriate HTTP status codes, throw exceptions for validation errors
- Frontend: Use RxJS `catchError` operator, show user-friendly error messages

### Naming Conventions
- Java: PascalCase for classes, camelCase for methods/variables, UPPER_SNAKE_CASE for constants
- TypeScript: PascalCase for classes/interfaces, camelCase for methods/variables, kebab-case for files
- Database: UPPER_SNAKE_CASE for tables/columns (e.g., POSITION, CATEGORY_ID)
