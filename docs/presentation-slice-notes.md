# Presentation slice notes

The presentation slice is a working vertical cut of the approved design (`.kiro/specs/marrowby-teale/`), built for the course presentation on 12 December 2026. It is the start of the real build, not a throwaway: every part follows the design, and the only deviations are the simplifications listed per tier below. Each tier maps its work to the `tasks.md` ids it starts or completes, so the full build can carry on from here.

Each tier edits only its own section.

## Tier 1 — backend core

Branch `feat/backend-core`.

### Slice → tasks.md

| Slice work | tasks.md |
|---|---|
| Maven build trimmed to the slice's starters; the always-failing Ollama probe removed | P1-01 |
| `scripts/local-mysql.ps1` (private MySQL 8.4 on 127.0.0.1:3307, data outside the repository) and `.env.example` | P1-02 (local part) |
| `GameClock`, `RandomSource`/`SecureRandomSource`, `StartupTask`/`StartupTasks` | P1-03 |
| RFC 9457 problem details (`ProblemDetailsAdvice`, `ProblemWriter`, `ProblemCode`), `RequestIdFilter` | P1-04 |
| `V1__accounts.sql`, `User`, `Role`, `PlayerProfile` (`@MapsId`), `Wallet`, `Reputation` and the account enums | P2-01 |
| Bearer JWT (Nimbus encoder and decoder, HS256), `MarrowbyTealeJwtAuthenticationConverter`, `SecurityConfig` URL rules, BCrypt | P2-04 |
| `POST /api/players` (registration, always PLAYER) and `GET /api/me` | P2-05, P2-09 (read part) |
| `POST /api/sessions` (login) | P2-06 |
| `GET /api/players/{username}` (public profile) | P5-07 |
| `V2__content.sql`, `V3__learning.sql`, `Chapter`, `Lesson`, the `Challenge` `SINGLE_TABLE` family, `LessonProgress` | P3-01 |
| `ChapterRequest`, `LessonRequest`, `ChallengeRequest`, `ContentValidator` | P3-02 (field and per-record rules) |
| `/api/admin/chapters`, `/api/admin/lessons` (GET, POST, PUT, DELETE) | P7-05 |
| `/api/admin/challenges` (GET, POST, PUT, DELETE) | P7-06 |
| `V4__rewards.sql`, the `Reward` `JOINED` family (`Badge`, `Title`, `DeskItem`), `OwnedDeskItem`, `GlowTier`, `GET /api/me/inventory` | P4-06, P4-08 (read part) |
| `V5__economy.sql`, `ShopOffer`, `Purchase`, `WalletService`, `ShopService`, `/api/shop/offers`, `/api/me/purchases` | P5-01 |
| `seed/catalog.json` and its loading; the starter keyboard at registration | P4-07 |
| `/api/admin/shop-offers` (GET, POST, PUT, PATCH, DELETE) | P7-07 |
| `SeedConverter`, `SeedJsonUpToDateTest`, `seed/syllabus/chapter-1..3.json` (3 chapters, 20 lessons, 140 challenges) | P3-03 (chapters, lessons, challenges) |
| `SyllabusSeeder` loading the syllabus through the admin services | P3-06 |
| `DemoDataSeeder` (demo_admin, demo_player, demo_alchemist) | P2-14 |

### Simplifications

- Stateless JWT Bearer only: no Spring Session, no session cookie, no refresh or logout routes, no session chain and no page guard (design §6.2). Access tokens live 60 minutes (`marrowbyteale.auth.access-token-minutes`) because there is no refresh, carry no `sid`, and the converter reads the user on every request instead of a Caffeine cache.
- No Docker or Compose (P1-05) and no Testcontainers: integration tests (`*IT`) run against the local `marrowbyteale_test` database of `scripts/local-mysql.ps1`.
- One database user runs both the migrations and the application (the design wants a separate Flyway user).
- The slice's migrations are V1–V5 as named in the plan, not the full V1–V9 set of D238.
- The demo password comes from `MARROWBYTEALE_DEMO_PASSWORD` in `.env`, not a documented literal (design §6.8), because no secret may be in git.
- Not in this tier, Future Work: rate limiting and the login throttle (P2-07), password reset and mail (P2-08), email and password change (P2-09), the common-password and offensive-word lists (P2-02; the length, byte and reserved-name rules are in), the audit log (P2-13), production profile checks (P2-10), story beats and the blog seed (P3-04, P3-05), structural content rules on publish (part of P3-02), granting badges, milestones and titles (P4-06, P4-07 beyond the catalog).
- `SeedConverter` covers chapters, lessons and challenges. Story beats, blog posts and the public text rule of design §4.8 (D212) are Future Work. The rule's second pattern would match three concept texts in `docs/syllabus.md` (2.3, 2.5 and 3.1 mention "the course"), which Q35 asks the author to reword; concept texts are not public pages in the slice yet.
- The 15 desk item names and descriptions in `seed/catalog.json` are placeholders written for the slice; the approved content does not name them yet.
- Unknown JSON fields are refused on every request body (`fail-on-unknown-properties`), except registration, which ignores them so that a body asking for `"role":"ADMIN"` still creates a player.

### Review findings (non-blocking)

- `GET /health` answers `{"groups":["liveness","readiness"],"status":"UP"}`: the probe group names are listed, though no details or components are.
- The 401 `WWW-Authenticate` header carries Spring Security 7's `resource_metadata` link to `/.well-known/oauth-protected-resource`, which the slice does not serve.
- `demo_alchemist` owns three desk items: the equipped +0 starter keyboard from registration plus the seeded +6 keyboard and +9 mug, so its inventory shows two keyboards. Raising the starter keyboard to +6 instead of adding a second one would tidy this.
- A login password longer than 128 characters gets a 400 length error instead of 401 `INVALID_CREDENTIALS`, which contradicts the `LoginRequest` class comment. The response reveals nothing about any account.

## Tier 2 — Bruno collection and tests

Planned (`feat/bruno-and-tests`).

### Slice → tasks.md

| Slice work | tasks.md |
|---|---|
| Level curve and XP calculator | P4-01 (planned) |
| Graders per challenge type | P3-08 (planned) |
| Odds calculator and the alchemy table | P5-02 (planned) |
| Per-role security matrix and route catalogue | design §24.3 (planned) |
| Bruno collection covering every route | P10-02 … P10-08, slice part (planned) |

### Simplifications

- none yet

### Review findings (non-blocking)

- none yet

## Tier 3 — README

Planned (`docs/readme`).

### Slice → tasks.md

| Slice work | tasks.md |
|---|---|
| README with every section of the course brief, licence and badges | P10-11 (slice part), P10-12, P10-13 (planned) |

### Simplifications

- none yet

### Review findings (non-blocking)

- none yet

## Tier 4 — Presentation

Planned (`docs/presentation`). This section is filled in when tiers 2–4 are merged.

### Slice → tasks.md

| Slice work | tasks.md |
|---|---|
| Marp slides, PDF export and the two-minute demo script | P10-14, P10-15 (planned) |

### Simplifications

- none yet

### Review findings (non-blocking)

- none yet

## Tier 5 — Player gameplay pages and the roll port

Planned (`feat/gameplay-pages`).

### Slice → tasks.md

| Slice work | tasks.md |
|---|---|
| Runs, run items, attempts, challenge views, server-side grading and XP | P4-04, P3-07, P4-12 (planned) |
| Enhancement quote, attempt, history and the alchemy leaderboard | P5-03, P5-05 (planned) |
| Thymeleaf pages, the roadmap list and the roll ported from the prototype | P2-11, P2-12, P8-04, P8-06a and the roll tasks (planned) |

### Simplifications

- none yet

### Review findings (non-blocking)

- none yet

## Tier 6 — CI and mentor

Planned (`feat/ci-mentor`), only if time remains.

### Slice → tasks.md

| Slice work | tasks.md |
|---|---|
| GitHub Actions CI workflow | P1-07 (planned) |
| AI mentor through OpenAI, or "unavailable" without a key | P6-07, P6-09 partial (planned) |

### Simplifications

- none yet

### Review findings (non-blocking)

- none yet
