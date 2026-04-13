# Project Status

> Last updated: 2026-04-13 | By: Codex | Session: #2
>
> AI: update this file at the end of every session when asked.
> Follow this exact format. Keep it concise — under 80 lines.

---

## Completed
- ✅ Project skeleton (Spring Boot 4, Maven, application.yml)
- ✅ Documentation setup (PROJECT-RULES, ARCHITECTURE, DATABASE, API_SPEC)
- ✅ ADR-001: Refresh token strategy decided (Cookie + Body)
- ✅ ADR-002: File upload strategy decided (Local Storage + Static Resource Serving)
- ✅ Permission CRUD module (`/api/v1/permissions`) with:
- ✅ Entity + Repository + DTO records + Service interface/impl + Controller
- ✅ Unit test: `PermissionServiceImplTest` (11 test cases, pass)
- ✅ Integration test scaffold: `PermissionControllerTest` (+ `@ActiveProfiles("test")`)
- ✅ Module context doc: `feature/permission/CONTEXT.md`
- ✅ Company CRUD module (`/api/v1/companies`) with:
- ✅ Entity + Repository + DTO records + Service interface/impl + Controller
- ✅ Unit test: `CompanyServiceImplTest` (11 test cases)
- ✅ Integration test: `CompanyControllerTest` (+ `@ActiveProfiles("test")`)
- ✅ Module context doc: `feature/company/CONTEXT.md`

## In Progress
- Role CRUD + Permission mapping

## Deferred Issues
_None._

## Warnings
- Integration test requires running MySQL test database (`hr_management`) according to `application-test.yml`.

## Next Tasks
1. **[P1]** Role CRUD + Permission mapping
2. **[P2]** User CRUD theo dependency Role + Company
3. **[P3]** Hoàn thiện auth flow (register, me, refresh, logout)

## Milestones

### Phase 0 — Foundation
- [x] Base exception classes
- [x] GlobalExceptionHandler
- [x] ApiResponse wrapper
- [x] SecurityConfig cơ bản
- [x] JwtConfig cơ bản

### Phase 1 — Independent Entities
- [x] Permission CRUD + unit test + integration test + CONTEXT.md
- [x] Company CRUD + unit test + integration test + CONTEXT.md

### Phase 2 — Role (depends on Permission)
- [ ] Role CRUD + ManyToMany Permission + test + CONTEXT.md

### Phase 3 — User (depends on Role + Company)
- [ ] User CRUD + ManyToOne Company + ManyToMany Role + test + CONTEXT.md

### Phase 4 — Authentication
- [ ] CustomUserDetailsService
- [ ] POST /auth/login + POST /auth/register + test
- [ ] Enable JWT enforce in SecurityConfig
- [ ] GET /auth/me + test

### Phase 5 — Refresh Token (ADR-001)
- [ ] RefreshToken entity + repository
- [ ] POST /auth/refresh (cookie SPA + body mobile)
- [ ] POST /auth/logout (revoke + clear cookie)

### Phase 6 — File Upload (ADR-002)
- [ ] StorageService + upload endpoint + validation + test

### Phase 7 — RBAC (Permission-based Authorization)
- [ ] Match request (path + method) → Permission → Role
- [ ] Integrate into SecurityFilterChain + 401/403 tests

### Phase 8 — Polish
- [ ] Pagination/sorting/search review + final docs update
