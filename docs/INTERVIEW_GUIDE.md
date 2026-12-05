# Ashok IT Counsellors Portal — Concepts & Interview Guide

This document explains the key concepts, architecture decisions, and technologies used in this project — useful for interviews and onboarding.

---

## 1. Technology Stack

| Layer | Technology | Why |
|---|---|---|
| Backend | Java 17+, Spring Boot 3.x | Enterprise-grade, convention-over-configuration |
| Security | Spring Security 6 | Authentication, authorization, CSRF, method security |
| Auth token | JWT (JJWT) | Stateless auth, stored in HttpOnly cookie |
| Database | MySQL + Spring Data JPA / Hibernate | ORM, repository pattern |
| Frontend | Thymeleaf + Bootstrap 5 + vanilla JS | Server-rendered pages, no SPA framework |
| API docs | Springdoc OpenAPI / Swagger UI | Auto-generated REST docs |
| Build | Maven (`mvnw`) | Dependency management, wrapper for reproducible builds |
| Tests | JUnit 5 + Mockito + Spring Boot Test | 22 tests covering services & JWT |

---

## 2. Architecture — Layered Design

```
Controller  →  Service (interface + impl)  →  Repository (JPA)  →  MySQL
     ↑                ↑
   DTOs          Entities
```

- **Controller** (`controller/`): REST endpoints under `/api/v1/**`, page routes under `/`, `@PreAuthorize` for role checks.
- **Service** (`service/`): business logic. Interfaces (`UserService`, `AdminService`, `AuthService`) with `impl/` classes — enables mocking in tests.
- **Repository** (`repository/`): Spring Data JPA interfaces. Custom `@Query` for search; derived queries like `findByEmail`, `countByStatus`.
- **DTO** (`dto/`): `request/` (validated input) and `response/` (output) — entities never exposed directly.
- **Entity** (`entity/`): JPA-mapped `Counsellor` table.
- **Exception** (`exception/`): `GlobalExceptionHandler` with `@RestControllerAdvice` maps exceptions → consistent `ApiResponse` JSON.

**Interview point:** Why DTOs? Prevents exposing internal fields (e.g., `password` hash), decouples API contract from DB schema, enables validation annotations.

---

## 3. Authentication Flow (JWT + Cookie)

1. `POST /api/v1/auth/login` with `{email, password}`.
2. `AuthServiceImpl` loads `Counsellor` via `UserDetailsService`, verifies password with `BCryptPasswordEncoder`.
3. `JwtService` generates a signed JWT (HS256, secret from `JWT_SECRET` env var, expiry `JWT_EXPIRATION_MS`).
4. Token returned in response body **and** set as **HttpOnly cookie** `auth_token` (not readable by JS → XSS-safe).
5. `JwtAuthenticationFilter` (once per request) reads the cookie, validates signature/expiry, loads user, sets `SecurityContext`.
6. `CustomUserDetails` wraps `Counsellor` and exposes authorities.
7. Logout clears the cookie.

**Interview points:**
- *Why HttpOnly cookie vs localStorage?* Cookie can't be read by JavaScript → mitigates XSS token theft. CSRF is handled via `XSRF-TOKEN` cookie + `X-XSRF-TOKEN` header (Spring Security's CookieCsrfTokenRepository).
- *Stateless vs session?* JWT = no server-side session storage; scales horizontally.
- *BCrypt?* Adaptive hashing with salt — resistant to rainbow tables.

---

## 4. Role-Based Access Control (RBAC)

- `Counsellor.role` column: `UserRole` enum → `ADMIN`, `COUNSELLOR` (default).
- `CustomUserDetails.getAuthorities()` → `ROLE_ADMIN` / `ROLE_COUNSELLOR`.
- Enforcement at **three layers**:
  1. `SecurityConfig` URL rules: `/admin/**`, `/api/v1/admin/**` → `hasRole("ADMIN")`.
  2. `@EnableMethodSecurity` + `@PreAuthorize("hasRole('ADMIN')")` on `AdminController`.
  3. UI: `sec:authorize="hasRole('ADMIN')"` hides admin nav items (UX only — backend still enforces).
- Self-protection: admin cannot deactivate/demote **their own** account.

**Interview point:** Defense in depth — UI hiding is convenience; real security is server-side at filter + method levels.

---

## 5. Admin Module

- `AdminService`/`AdminServiceImpl`: paginated search (name/email/phone + status/role filters), create, update, reset password, dashboard stats.
- `AdminController` `/api/v1/admin/**`: all endpoints `@PreAuthorize` ADMIN.
- `PageResponse<T>`: generic pagination wrapper (content, page, size, totalElements, totalPages).
- `AdminDashboardResponse`: total/active users, counsellor count, new-this-month, recent registrations.
- `DataSeeder`: seeds admin from `SEED_ADMIN_*` env vars on startup.

---

## 6. Frontend Architecture

- **Thymeleaf fragments** (`fragments/layout.html`): `head(title)`, `topbar(title)`, `sidebar`, `footer`, `toasts`, `scripts` — reused by all pages.
- **App shell**: sticky 64px topbar + fixed sidebar (248px, collapsible to 68px icon rail, mobile drawer <992px). Content offset via `body:has(> .app-sidebar)`.
- **Theme system** (`theme.js` + `data-theme` on `<html>`): dark/light via CSS custom properties; persisted in `localStorage`; init script runs before CSS to prevent flash.
- **`app.js` helpers**: `Portal.apiFetch` (auto CSRF header + credentials), `toast`, `confirm`, `initPasswordToggles` (eye icon, ARIA, double-bind guard), sidebar logic.
- **No framework** — vanilla JS + Bootstrap 5. All pages fetch JSON APIs and render client-side.

**Interview points:**
- *Why Thymeleaf over React?* Server-rendered, minimal JS, simpler for CRUD apps; APIs still available for future SPA.
- *CSS custom properties* enable instant theme switching without duplicating styles.

---

## 7. Database & JPA

- `schema.sql` (idempotent `CREATE TABLE IF NOT EXISTS`) + `migration.sql` for existing DBs.
- `ddl-auto=validate` in prod config — Hibernate verifies schema matches entities, never alters it.
- `CounsellorRepository` custom query: `search()` with `LOWER()` LIKE across name/email/phone + optional status/role filters, `Pageable` pagination.
- Derived count queries: `countByStatus`, `countByRole`, `countByCreatedAtAfter` (monthly registrations).

---

## 8. Validation & Error Handling

- Bean Validation (`@NotBlank`, `@Email`, `@Pattern`, `@Size`) on request DTOs → `MethodArgumentNotValidException` → 400 with `fieldErrors` map.
- `GlobalExceptionHandler` (`@RestControllerAdvice`): `ResourceNotFoundException`→404, `DuplicateResourceException`→409, `BadCredentialsException`→401, `AccessDeniedException`→403, `IllegalArgumentException`→400, generic→500. All return `ApiResponse{success,message,data,timestamp}`.
- Frontend mirrors validation with `checkValidity()` + `is-invalid` classes; API errors rendered via `Portal.renderApiError`.

---

## 9. Security Configuration Highlights

- Public: `/login`, `/register`, `/css/**`, `/js/**`, `/images/**`, `/uploads/**`, `/swagger-ui/**`, `/v3/api-docs/**`.
- Authenticated: everything else.
- Admin-only: `/admin/**`, `/api/v1/admin/**`.
- CSRF: disabled for API? No — CookieCsrfTokenRepository; SPA reads `XSRF-TOKEN` cookie → sends `X-XSRF-TOKEN` header on unsafe methods.
- Password policy: min 8 chars, upper+lower+digit (regex in DTO + frontend).
- Secrets via env vars: `DB_PASSWORD`, `JWT_SECRET` — never committed.

---

## 10. Testing

- `JwtServiceTest` (6): token generation, validation, expiry, tampering.
- `AuthServiceImplTest` (7): login success/failure, disabled account, registration.
- `UserServiceImplTest` (8): profile get/update, password change, image upload.
- `UserManagementSystemApplicationTests` (1): context loads.
- Mockito mocks repositories; `@WebMvcTest`-style slice where applicable.

---

## 11. Common Interview Questions

**Q: How does auth work end-to-end?**
See §3. Login → BCrypt verify → JWT signed → HttpOnly cookie → JwtFilter validates per request → SecurityContext → `@AuthenticationPrincipal CustomUserDetails`.

**Q: How is authorization enforced?**
§4 — URL rules + `@PreAuthorize` + UI hiding. Roles derive from `Counsellor.role`.

**Q: Why cookie-based JWT instead of Bearer header?**
HttpOnly prevents JS access (XSS); automatic sending; CSRF mitigated via double-submit cookie pattern.

**Q: How do you handle file uploads?**
`POST /api/v1/users/me/photo` — multipart, validated type/size (2MB), stored under `app.upload.dir`, served at `/uploads/**`, URL saved on entity.

**Q: What happens on validation failure?**
`MethodArgumentNotValidException` → `GlobalExceptionHandler` → 400 + `fieldErrors` map; frontend shows per-field messages.

**Q: How is the theme implemented?**
CSS custom properties under `:root` and `[data-theme="dark"]`; `theme.js` toggles attribute + localStorage; inline init script in `<head>` prevents FOUC.

**Q: How does pagination/search work?**
`Pageable` + custom JPQL `search()`; `PageResponse<T>` DTO; frontend keeps `page/size/search/status/role` state and re-fetches.

**Q: What would you add next?**
Enquiries/leads module (entities + repos + UI), audit logging table, email notifications, WebSocket for real-time updates, refresh-token rotation, rate limiting.

---

## 12. Project Structure

```
src/main/java/com/ashokit/usermanagementsystem/
├── config/          SecurityConfig, DataSeeder, OpenAPI config
├── controller/      AuthController, UserController, AdminController,
│                    DashboardController, PageController
├── dto/request/     RegisterRequest, LoginRequest, ProfileUpdateRequest,
│                    ChangePasswordRequest, Admin*Request
├── dto/response/    ApiResponse, CounsellorResponse, PageResponse,
│                    AdminDashboardResponse, AuthResponse
├── entity/          Counsellor (UserRole, Gender, Status enums)
├── exception/       Custom exceptions + GlobalExceptionHandler
├── repository/      CounsellorRepository
├── security/        JwtService, JwtAuthenticationFilter, CustomUserDetails,
│                    CustomUserDetailsService
└── service/         AuthService, UserService, AdminService (+ impl/)

src/main/resources/
├── templates/       login, register, profile, changepassword, dashboard,
│                    admin/counsellors, fragments/layout
├── static/css|js/   style.css, app.js, theme.js
└── db/              schema.sql, migration.sql
```
