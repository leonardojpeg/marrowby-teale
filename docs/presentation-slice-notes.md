# Presentation slice notes

The presentation slice is a working vertical cut of the approved design (`.kiro/specs/marrowby-teale/`), built for the course presentation on 12 December 2026. It is the start of the real build, not a throwaway: every part follows the design, and the only deviations are the simplifications listed per tier below. Each tier maps its work to the `tasks.md` ids it starts or completes, so the full build can carry on from here.

Each tier edits only its own section.

## State of the slice

Every tier of the brief's priority order is done and merged into `main` with `--no-ff`.

| Tier | State | Branch | Merge on `main` |
|---|---|---|---|
| 1. Backend on MySQL: entities, Flyway, Bearer JWT, roles, CRUD, problem details, seed | Done | `feat/backend-core` | `957f08e` |
| 2. Bruno collection and JUnit tests | Done | `feat/bruno-and-tests` | `09cf7ae` |
| 3. README | Done | `docs/readme` | `1a17ce8` |
| 4. Presentation and demo script | Done | `docs/presentation` | `2b722ba` |
| 5. Player gameplay pages and the roll port | Done | `feat/gameplay-pages` | `bf83748` |
| 6. GitHub Actions CI | Done | `feat/P1-07-ci-workflow` | `bfc029d` |
| 6. AI mentor (OpenAI, or the in-character "unavailable" answer) | Done | `feat/ci-mentor` | `76d2052` |

Done before the slice and not repeated here: P0-01 (diagrams), P9-01 and P9-02 (art toolchain and rig pilot), P9-12 to P9-14 (the twelve portraits). Everything else in `tasks.md` is listed in the README's [Future Work](../README.md#future-work), either as started (with what is in and what is not) or as not started.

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

Branch `docs/presentation`, merged in `2b722ba`.

### Slice → tasks.md

| Slice work | tasks.md |
|---|---|
| `docs/presentation/slides.md` (Marp): 8 slides in the brief's order (title, about me with the author's facts of D241, what it is, why I chose it, technical challenge: the server-decided roll, big mistake: the name clash of D240, DEMO with the repository link, closing), speaker notes in HTML comments, no code and no technology slide | P10-14 |
| `docs/presentation/slides.pdf`, exported with Marp CLI 4.5.1; `docs/presentation/README.md` with the export commands | P10-14 |
| `docs/presentation/demo-script.md`: preparation, plan A in the browser, the Bruno fallback, and how to reset the demo data | P10-15 |

### Simplifications

- The files are `slides.md` and `slides.pdf`, not the plan's `marrowby-teale-slides.md` and `.pdf`.
- No campus or roll screenshots on the slides: the campus is Future Work, and the roll is shown live in the demo.
- The demo script follows the slice: no sample challenge, campus, presenter-forced `+10` success or forced destruction, and no pre-pulled model (P10-15 asks for them; they need P5-04, P8-08 … P8-10 and Ollama). The mentor is not part of the two minutes: on a machine without an OpenAI key Ruth only answers "in a meeting".
- The author still has to approve the draft and run the script twice within 2 minutes (the done-criteria of P10-14 and P10-15).

### Review findings (non-blocking)

- T4-N1: `docs/presentation/demo-script.md` uses artefacts from other tiers: the Bruno collection and `scripts/run-bruno.ps1` (tier 2), the demo seeder (tier 1) and the gameplay pages (tier 5). Re-check the names during rehearsal after those tiers merge, and cut plan A if tier 5 does not land.

## Tier 5 — Player gameplay pages and the roll port

Built on `feat/gameplay-pages`.

### Slice → tasks.md

| Slice work | tasks.md |
|---|---|
| `V6__learning_runs.sql`: runs, run items, attempts (player FKs `ON DELETE SET NULL`, `subject_key` copied) | P4-04 |
| `ShuffleService` and `ChallengeViewMapper`: shuffled `optionId`/`lineKey` views without answer data | P3-07 |
| `UnlockRules`, `RoadmapService`, `GET /api/me/roadmap` | P4-10 (without test-out and building stages) |
| `POST /api/me/runs`, `GET /api/me/runs/{runId}`: start, resume (200), replay mode, `403 LESSON_LOCKED` | P4-11 (partial) |
| `POST /api/me/runs/{runId}/answers`: run then profile lock, version check, grading, XP, levels, level Story Points, scenario reputation and first-answer Story Points, 80% pass in integers, first-pass rewards (40 SP, 3 + 50% × 2 beans), alchemy unlock | P4-12, P4-13 (partial) |
| `V7__alchemy.sql`, `EnhancementService`: quote, attempt (§12.2 steps 1–10 with `SecureRandomSource`), history, detail | P5-03 |
| `GET /api/leaderboards/alchemy` (window-function query, top 50 plus own rank) and its URL rule | P5-05 (alchemy board only) |
| Admin challenge delete archives a challenge with runs or attempts | P7-06 (part) |
| `templates/layout.html`, error pages (404, 4xx, 5xx), `site.css`, `js/lib/{auth,nav,api,inline,format}.js` | P2-11, P2-12, P8-01 |
| Landing, register, login, player panel with the roadmap list, lesson run page (six types), shop, leaderboard, admin start and content pages | P8-02 (landing), P8-04, P8-06a–c (partial), P8-13 (shop), P8-14 (board), P8-17, P8-18a (partial) |
| The roll ported from `prototypes/enhancement-roll/`: `alchemy-scene.js`, `roll-tuning.js` (approved defaults unchanged), `roll-art.js`, Phaser 3.90.0, assets under `/images/` and `/sounds/`, `alchemy.js` wired to quote and enhance | P8-11, P8-12a |
| Bruno `10-learning` (a full lesson played with answers built from the admin keys) and the alchemy requests in `20-economy`; `RouteCatalog` rows | P10-04 |
| `tools/page-check.mjs`: every page in headless Chrome, console errors, CSP violations, off-origin requests, one fuse with F | P8-11 done-criterion |

### Simplifications

- No Phaser campus: the roadmap is an HTML list (P8-08 … P8-10).
- No practice round, test-out, review sessions, hints, mentor, story beats, run expiry, mastery ratings, streaks, daily goal or daily caps. `RunStatus` has only `IN_PROGRESS` and `COMPLETED`, `RunMode` only `LESSON` and `REPLAY`, and the start request has no `mode`.
- A replay pays XP at ×0.25 and no Story Points or drops (the 25% replay rule of §11.2 is Future Work).
- No rate limit on answers or rolls (P2-07), no presenter switch (P5-04), no announcements or milestones after a roll; `announcementPosted` is always `false` and `rewards` empty.
- The leaderboard ranks every visible player in memory on each request instead of caching for 10 seconds; the weekly XP board is Future Work.
- `GET /api/me/runs/{runId}` after each answer gives the next challenge; `AnswerResult` follows §9.6 and carries no next view.
- A `LessonProgress` row (Attempted) is created when a lesson's first run starts, so the admin delete rule archives played content instead of breaking on the runs that point at it.
- Pages are public HTML shells that redirect to `/login` in JavaScript when no token is stored (no session cookie). A non-API 404 or 500 renders `templates/error/`; an API one stays a problem body.
- Item art in the alchemy box: mugs use Kenney's mug render and every other item the code-drawn keyboard, the design's fallback until the 256 px desk-item renders exist (§8.7). Material icons are the prototype's code-drawn ones.
- The quote adds a `breakdown` (base, failstack and Lucky Commit basis points) and the item name to the design's `QuoteResponse`, because the alchemy box shows the breakdown (§13.1).
- The prototype's tuning panel, presets and the `/admin/alchemy/prototype` page are not ported; the prototype in `prototypes/enhancement-roll/` stays the retuning tool.

### Checks run

- `mvn -B verify`: exit 0, Surefire 198 tests and Failsafe 76 tests (incl. `RunFlowIT`, `EnhancementIT`, `SecurityMatrixIT` with the 9 new routes, `BrunoCoverageTest`).
- `scripts/run-bruno.ps1` against the app: 104 of 104 requests, 178 of 178 tests passed. One earlier run stopped with a Node crash (exit `0xC0000409`) after 60 requests that had all passed; the next run was green.
- `node tools/page-check.mjs`: 11 page checks, no console error, no CSP violation, no off-origin request; the F key fused a fresh player's keyboard and the roll played to its end.
- After the review fixes: `mvn -B verify` exit 0 (Surefire 200, Failsafe 76), `scripts/run-bruno.ps1` 104 of 104 requests and 178 of 178 tests, `node tools/page-check.mjs` 11 of 11 pages OK.

### Review findings

- T5-1 (blocking, fixed): a workplace scenario moved reputation on every answer, replays included, without bounds. Reputation now changes, and the answer returns `reputation`, only on the player's first answer to that scenario, and each department is clamped to −100…+100 (design §10.6). `ReputationTest` covers the clamp, and `RunFlowIT` replays lesson 1.1 and checks that the stored reputation is still the first run's.
- T5-2 (non-blocking, fixed): `safeNext` on the login page accepted `/<tab>/evil.example`, which the URL parser turns into another host. It now resolves the value with `new URL(value, location.origin)` and keeps it only when the origin is the app's own.
- Found while re-running the suite: `AuthFlowIT.aTamperedTokenIs401` changed the token's last character, whose two low bits are unused in Base64url, so about one run in sixteen sent a still-valid token and failed. The test now changes the signature's first character.

## Tier 6 — CI and mentor

Done on `feat/ci-mentor`.

### Slice → tasks.md

| Slice work | tasks.md |
|---|---|
| GitHub Actions CI workflow `.github/workflows/build.yml` (merged earlier as `ci(P1-07)`): Temurin 25, a MySQL 8.4 service container on the runner's loopback, `./mvnw -B verify`; the build badge is on the README | P1-07 (done; recent runs on `main` are green in `gh run list --workflow build.yml`) |
| Spring AI 2.1.0 BOM and the OpenAI starter; `MARROWBYTEALE_AI_PROVIDER` (`none` default, or `openai`) also drives `spring.ai.model.chat`, so with `none` no OpenAI bean exists and no key is needed; `openai` without `OPENAI_API_KEY` stops the start with a clear message; 60 s timeout, no retries, 400 output tokens | P6-07 partial (done) |
| `POST /api/me/mentor/conversations/{lessonId}/messages` (`MentorController`, `MentorService`, `MentorPrompt`, `prompts/mentor-system.txt`): 200 `{reply}` or 503 `AI_UNAVAILABLE` with Ruth's line and the note "AI tutor unavailable" (D196); the prompt holds the persona, the lesson concept and the current challenge rendered from `ChallengeViewMapper` output only; asking about a challenge gives up its first-try bonus, and a failed call gives it back | P6-09 partial (done) |
| The "Ask Ruth" panel on the run page | P8-07 partial (done) |
| Tests: `MentorPromptTest` (all 140 seed challenges: no hidden value in the rendered prompt, persona keeps its hard limits), `MentorIT` (stub `ChatModel`: prompt contents, memory, bonus forfeited, 503 on a model failure, refusals never reach the model), `MentorUnavailableIT` (provider `none`: 503 with the in-character line); Bruno `10-learning/21-mentor-message` (200 or 503) and `22-mentor-empty-text` (400); `RouteCatalog` row | P10-04 (done for the mentor) |

### Simplifications

- OpenAI only: no Ollama, no Docker (Ollama stays the design's default for the future Docker demo, D25, D243).
- Chat memory is Spring AI's `MessageWindowChatMemory` (last 20 messages per player and lesson) in the JVM: it is lost on restart, and there is no `JpaChatMemoryRepository`, no 7-day retention job and no account-deletion purge.
- No tool calling (`MentorTools`), no daily quota of 20 messages, no burst limit, no `GET /api/me/mentor/conversations/{lessonId}` availability check and no 30-second "unavailable" cache; the panel learns that Ruth is away from the first `503`.
- The model is called through `ChatModel` with a plain `Prompt` (system, history, user) instead of `ChatClient`, so no text is run through a template engine, and the persona is plain text in `prompts/mentor-system.txt` rather than an `.st` template.
- No wrong attempts are sent: in the slice a run item takes exactly one answer, so the current challenge never has a wrong attempt in the run yet (review runs, which would have them, are Future Work).
- On this development machine `api.openai.com` does not resolve (DNS), so a run with `MARROWBYTEALE_AI_PROVIDER=openai` and the key answered `503 AI_UNAVAILABLE` in 0.8 s with one `WARN` line, as designed; a real reply was not observed here. On a network that reaches OpenAI the same build answers `200`.

### Review findings (non-blocking)

- Fixed (blocking, T6-1): the mentor's transaction read the open run with a plain read before taking the run lock, so under MySQL's REPEATABLE READ it kept a snapshot from before a concurrent answer and could write the answered item back as unanswered (a second payout). It now reads only the run id outside the transaction and starts the transaction with the run's `FOR UPDATE` lock by primary key, as the answer path does; `MentorIT` holds an answer open while a message waits and checks that `first_answer_correct` survives.
- T6-2: there is no per-player burst limit on model calls (design §17.2 step 1, 5 per minute). It matters only with `MARROWBYTEALE_AI_PROVIDER=openai`: a logged-in player can send unlimited calls at the author's cost, each capped at 400 output tokens. Future Work with the daily quota (P6-09).
- T6-3: when two messages about the same challenge run in parallel and the first one's model call fails after the second one's succeeds, the first-try bonus comes back although the player got help. This needs parallel requests plus a model failure, and the impact is one ×1.5 bonus.
- Found while building: when a route has both a constrained path variable and a validated body (for example `POST /api/me/runs/{runId}/answers`), Spring reports body errors through `HandlerMethodValidationException`, and `ProblemDetailsAdvice` named the field `request` instead of the body field. It now uses the field name of a `FieldError`.

## Final docs sync

Branch `docs/final-sync`, on top of `main` at `76d2052`. Documentation only.

### What changed

- README Description: seven migrations; the server-graded lesson runs, the enhancement roll, the game pages, the optional mentor, and the tests and CI.
- README Class Diagram: the two Mermaid diagrams of the classes on `main` now include `Run`, `RunItem`, `Attempt` and `EnhancementAttempt` (tier 5); the views note says which classes of view C exist.
- README Setup and Technologies: Flyway applies `V1` to `V7`; rows for Thymeleaf, Phaser and GitHub Actions; the code layout lists `mentor/` and `prompts/`.
- README Future Work: the CI and mentor tasks moved out of "Planned for the slice" (that list is gone, because tier 6 landed); the mentor and alchemy-art simplifications added; every task that tiers 5 and 6 started is listed with what is in and what is not (P2-11, P2-12, P4-04, P4-09, P4-10, P4-12, P5-02, P5-03, P6-07, P6-08, P6-09, P8-01, P8-04, P8-07, P8-11, P10-04, P10-05, P10-08, P10-14, P10-15).
- Tier 4 section above filled in; a "State of the slice" table at the top.
- Demo script: plan A no longer depends on a missing tier; the button the presenter clicks is named as on the page (**Play**); the reset command uses the full path of `mysql.exe`; a note on the Ask Ruth panel without a key.

### Earlier non-blocking findings, closed or still open

- T3-N1, T4-N1: re-checked against `main`: `scripts/run-bruno.ps1`, `bruno/marrowby-teale/` with its `local` environment and `demoPassword`, the demo accounts, the pages and the buttons the demo script names all exist.
- T3-N3: closed. `.github/workflows/build.yml` exists and the build badge is on the README; the latest run on `main` (`76d2052`) is green.
- T3-N4: closed. `gh project list --owner leonardojpeg` shows project 1, "Marrowby & Teale", public, 28 items, at `https://github.com/users/leonardojpeg/projects/1`.
- T3-N2: still open. The slice's class diagram stays as two Mermaid blocks in the README; moving them into `docs/diagrams/` with renders is part of P10-11.
- The slides did not change in this sync, so `slides.pdf` was not re-exported.

### Final review findings (non-blocking, still open)

The final review of `docs/final-sync` approved it with two non-blocking findings, recorded here and not fixed because of the deadline.

- FS-1: P5-07 (public profiles API) is mapped as done in the tier 1 table, but its tasks.md done criterion also asks for badges and the equipped desk with levels and glow tiers. `PublicProfileResponse` on `main` has only `username`, `sprite`, `levelLabel`, `titleLine` and `enhancementRecord`, and README Future Work does not list P5-07. Fix: add to README Future Work, Started in the slice, Phase 5: "**P5-07** Public profiles (API): username, sprite, level label, title line and the enhancement record are in; badges and the equipped desk are not."
- FS-2: the README Description bullet "AI mentor (optional)" says Ruth answers when an `OPENAI_API_KEY` is set, but the model bean also needs `MARROWBYTEALE_AI_PROVIDER=openai` (`application.yml` defaults it to `none`). README Setup step 6 and the demo script state both correctly. Fix: reword to "when `MARROWBYTEALE_AI_PROVIDER=openai` and an `OPENAI_API_KEY` are set".