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

Branch `feat/bruno-and-tests`.

### Slice → tasks.md

| Slice work | tasks.md |
|---|---|
| `LevelCurve` (35 levels, `(n + 9)²`, titles by band, now the source of the public profile's title line) and `XpCalculator` with table-driven tests | P4-01 |
| `AnswerGrader` per gradable type, `GraderRegistry`, `ANSWER_SHAPE_MISMATCH`; `SeedContentTest` grades all 120 gradable seed challenges right and wrong | P3-08 |
| `OddsCalculator` and the validated `marrowbyteale.alchemy.levels` table (`AlchemyProperties`, `AlchemyLevel`, `FailureBand`) | P5-02 (odds part) |
| `RouteCatalog` and `SecurityMatrixIT` (every mapping catalogued; 401, 403, expired, wrongly signed and disabled-account tokens per route; `denyAll` for unlisted routes) and `ConfigFilesTest` (no literal password or secret in `application*.yml`) | P10-02, design §24.3 |
| `bruno/marrowby-teale` (73 requests, 143 tests: `00-setup`, `20-economy`, `40-admin-content`, `60-account`, `90-anonymous`), `scripts/run-bruno.ps1`, `BrunoCoverageTest` | P10-03, P10-05 (economy part), P10-07, P10-08 (`GET /api/me` part) |

### Simplifications

- No Bruno folders for learning (`10-learning`, P10-04), alchemy (P10-05 alchemy part), community (P10-06), admin users (P10-08) or account teardown (P10-08): those routes do not exist in the slice. No session, refresh or logout requests, because the slice is stateless Bearer only.
- No repeatability teardown and no rate-limit check (P10-09). Each run is repeatable because it registers fresh players named after the run's time and creates its own content, but it leaves those two players, their purchases and one inactive desk-item offer in the local database.
- The demo password reaches Bruno through the process environment (`{{process.env.MARROWBYTEALE_DEMO_PASSWORD}}`, set by `scripts/run-bruno.ps1` from `.env`) instead of the plan's `--env-var`, so it never appears on a command line. The JSON report omits bodies and headers because they hold the password and the tokens.
- A new player has 100 Story Points and the catalogue's desk items cost 150, so `00-setup` has the admin create a 20-point offer for a seeded desk item that player P buys; `40-admin-content` then switches it off and deletes it, which deactivates it because it has a purchase. The plan put the desk-item offer in `40-admin-content` only.
- `XpCalculator` takes `mentorUsed` for the design's signature, but there is no mentor yet; the daily cap on reduced-rate XP (Q23) is Future Work. The level thresholds are code constants, not `marrowbyteale.levels.*` configuration.
- Graders take stored indexes. Mapping a shuffled view's positions back to stored indexes (design §9.3) arrives with the runs of tier 5.

### Review findings (non-blocking)

- `mvn -Punused-check verify` reports two unused parameters in tier 1 code: `SecurityConfig.writeForbidden(..., e)` (the `AccessDeniedHandler` signature) and `SeedConverter` line 182 (`reviewHeading`). The default `mvn verify` does not run this profile.

## Tier 3 — README

Branch `docs/readme`.

### Slice → tasks.md

| Slice work | tasks.md |
|---|---|
| `README.md` with the brief's nine sections in its order (Description, Class Diagram, Setup, Technologies Used, Controllers and Routes structure, Extra links, Future Work, Resources, Team members) plus License; badges for the MIT licence, Java 25, Spring Boot 4.2.0 and MySQL 8.4 | P10-12, P10-13 (slice part) |
| Class Diagram section: design views A, B and D embedded from `docs/diagrams/rendered/`, views C and E and the use case diagram linked, two Mermaid diagrams of exactly the entities and embeddables on `main`, and the inheritance justification | P10-11 (slice part) |
| Routes tables: one per controller, 31 rows (the 30 `@*Mapping` methods on `main` plus Actuator's `GET /health`) with method, path, role, request, success and errors | P10-13 (slice part) |
| Technologies table with a one-line reason per choice; Future Work with every simplification and every `tasks.md` task not done on `main`, grouped by phase; Kenney CC0 credits from `CREDITS.md` | P10-12, P10-13 (slice part) |
| `LICENSE`: the MIT licence from tier 1's skeleton commit, checked and kept unchanged | P10-13 (licence) |

### Simplifications

- The plan's separate slice diagram (`docs/diagrams/slice-class-diagram.md` and its renders) is not a file of its own: this branch may only touch `README.md`, `LICENSE` and this notes file, so the slice's class diagram is two Mermaid blocks inside the README (GitHub renders them; both were checked with mermaid-cli 12.2.0). `docs/diagrams/README.md` is unchanged. The final docs sync can move the blocks into `docs/diagrams/` and render them.
- No CI badge: the GitHub Actions workflow does not exist yet. Tier 6 adds the workflow and the badge together (P1-07); if tier 6 does not land, the CI badge stays Future Work.
- The README describes `main` after the merge of tiers 2–4: the routes tables list only the routes on `main` now, while Setup names `scripts/run-bruno.ps1` and `bruno/marrowby-teale/` (tier 2), and Extra links point at `docs/presentation/slides.pdf`, `slides.md` and `demo-script.md` (tier 4, present on branch `docs/presentation`). Future Work leaves out tier 2's and tier 4's task ids for the same reason, and lists tiers 5 and 6 under "Planned for the slice, not on `main` yet" so the final docs sync can drop what lands.
- The project board link is `https://github.com/users/leonardojpeg/projects/1`, taken from `docs/prep/rubric-map.md`; it was not opened from here (the board may be private to the author's login).

### Review findings (non-blocking)

- T3-N1: Setup names `scripts/run-bruno.ps1`, `bruno/marrowby-teale/`, the `local` environment and `demoPassword`, which tier 2 creates. `docs/readme` merges after `feat/bruno-and-tests` for this reason; the final docs sync re-checks the names.
- T3-N2: the slice class diagram is two Mermaid blocks in the README instead of `docs/diagrams/slice-class-diagram.md` with renders (see Simplifications). The final docs sync moves the blocks into `docs/diagrams/` and renders them.
- T3-N3: there is no build/CI badge because no GitHub Actions workflow exists yet. Tier 6 adds `build.yml` and the badge together (P1-07); otherwise the badge stays Future Work.
- T3-N4: the board URL `https://github.com/users/leonardojpeg/projects/1` has not been checked. The author opens it before the presentation and confirms the board exists and is public.

## Tier 4 — Presentation

Planned (`docs/presentation`). This section is filled in when tiers 2–4 are merged.

### Slice → tasks.md

| Slice work | tasks.md |
|---|---|
| Marp slides, PDF export and the two-minute demo script | P10-14, P10-15 (planned) |

### Simplifications

- none yet

### Review findings (non-blocking)

- T4-N1: `docs/presentation/demo-script.md` uses artefacts from other tiers: the Bruno collection and `scripts/run-bruno.ps1` (tier 2), the demo seeder (tier 1) and the gameplay pages (tier 5). Re-check the names during rehearsal after those tiers merge, and cut plan A if tier 5 does not land.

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
