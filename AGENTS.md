# MealMind Development Instructions

## Project scope

MealMind is an AI-powered calorie tracking and meal planning application, initially focused on Indian diets and eating habits.

Build V1 only. Its scope is:

- User registration, login/authentication, and profile management
- Calorie tracking and meal history
- Natural-language meal input
- AI-assisted meal interpretation, structured meal storage, and deterministic nutrition calculation

Do not implement future features unless explicitly requested, including image analysis, family mode, meal planning, grocery planning or inventory, notifications, subscriptions, and AI-generated recipes.

The Python/FastAPI AI service is a future separate service. Do not add Python AI code to the Spring Boot backend or create the service unless explicitly requested. The backend owns authentication, persistence, authorization, API contracts, deterministic calculations, and business rules. AI output is not an authoritative nutrition source.

## Technology and architecture

- Java 21, Spring Boot, Spring Web, Spring Data JPA, Spring Security, MySQL, Flyway, and Maven
- Angular/TypeScript frontend will be developed later
- Use the conventional backend layers: `controller -> service -> repository -> entity`
- Use DTOs for request and response API contracts; do not expose JPA entities from controllers
- Use constructor injection
- Use Jakarta Bean Validation for API input
- Use centralized exception handling and meaningful HTTP status codes
- Prefer simple, maintainable code over clever abstractions or premature infrastructure

The intended runtime architecture is:

```text
Angular frontend -> Spring Boot REST API -> MySQL
                                      -> future Python/FastAPI AI service -> LLM APIs
```

## Domain and data rules

- `username` is the login identifier and may be an email address or mobile number. Do not assume it is always an email.
- Use the term `diet_preference`, never `diet`.
- Preserve the original meal input in `Meal.rawInput`.
- `MealItem` may refer to a `Food` or a `Recipe` and stores a nutrition snapshot. Historical meal nutrition must not change when nutrition knowledge-base data changes.
- Foods and recipes are internal nutrition knowledge-base records. The primary user experience should not require manual food selection.
- Keep deterministic nutrition mapping and calculation in the backend. AI should interpret unstructured input into structured candidate items and confidence, not provide authoritative nutrition values.
- Low-confidence or ambiguous AI interpretations should remain possible to clarify in a future flow; do not silently present uncertain values as certain.

## Database and migrations

- MySQL schema changes must be made through new Flyway migrations in `backend/src/main/resources/db/migration/`.
- Never edit an already-applied migration. Create the next versioned migration instead.
- Hibernate must not be used to modify the schema in normal development; use schema validation against Flyway-managed tables.
- Do not reset, drop, or otherwise destructively modify the database unless the user explicitly asks.

## Security and secrets

- Never store or return plain-text passwords. Hash passwords with BCrypt.
- Never expose `password_hash` or password data in API responses.
- Do not hardcode or commit passwords, API keys, tokens, or other secrets.
- Do not put credentials in this file, source code, README files, or Flyway migrations.
- Before the first meaningful Git commit containing database configuration, use environment variables for database credentials, update `.gitignore` for local secret files, and verify `git status` does not expose credentials.
- Authentication will ultimately use JWT. Do not add JWT or other broader authentication design without an explicit feature request.

## Development workflow

For each requested feature:

1. Inspect the relevant existing code before modifying it.
2. Briefly explain the proposed change, its file-level impact, and any meaningful architectural tradeoffs.
3. Implement the smallest clean solution that fits the existing structure.
4. Run relevant tests or Maven build commands when possible.
5. Report what changed and how to test it manually.

Do not rewrite working code or make large architectural changes without explaining the conflict/tradeoff and obtaining approval. If existing code conflicts materially with these instructions, surface the conflict instead of silently rewriting it.

## Frontend Implementation (Active)
- Frontend is Angular 22 standalone components in `frontend/src/app/` (already scaffolded; login, register, dashboard, meal-log, meal-history, profile exist).
- JWT authentication is already implemented on both backend and frontend (`auth.interceptor.ts`). Preserve it.
- Keep all HTTP calls inside `core/services/` (`api.service.ts`, `auth.service.ts`, `profile.service.ts`) and `features/meals/meal.service.ts`. Never inject `HttpClient` directly into components.
- Match exact backend DTO field names (`MealRequest`, `MealItemRequest`, `FoodResponse`, `DailyNutritionResponse`, `ProfileResponse`).
- Always set `isLoading = false` in BOTH `next` and `error` RxJS handlers so spinners never hang.
- UI theme: Clean SaaS light mode (`#f9fafb` background, `#ffffff` cards, `#e5e7eb` borders, `#10b981` emerald primary accent).s