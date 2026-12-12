# Marrowby & Teale

[![build](https://github.com/leonardojpeg/marrowby-teale/actions/workflows/build.yml/badge.svg)](https://github.com/leonardojpeg/marrowby-teale/actions/workflows/build.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Java 25](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/25/)
[![Spring Boot 4.2.0](https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![MySQL 8.4](https://img.shields.io/badge/MySQL-8.4-4479A1?logo=mysql&logoColor=white)](https://dev.mysql.com/doc/refman/8.4/en/)

A free story game for learning Java. You join Checkout Engineering, a struggling department of the fictional company Marrowby & Teale, and work through short lessons and challenges. Correct answers earn XP, levels and Story Points. Story Points buy desk items and materials, and in the alchemy room you can raise a desk item from +0 up to +15 with an enhancement roll that the server decides.

## Description

Marrowby & Teale teaches Java in 3 chapters (Java fundamentals, object-oriented programming, collections and streams) with 17 lessons, 3 performance reviews and 140 challenges written for the game. Each lesson is a short concept text followed by challenges of six types: multiple choice, predict the output, spot the bug, fill in the blank, order the lines, and a workplace scenario tied to the story.

This repository is my final project for the Ironhack Java Backend bootcamp. The brief asks for a REST API in Java and Spring Boot with full CRUD, at least three models in a JPA inheritance hierarchy, a MySQL database and Bearer authentication with Spring Security. The full design ([requirements](.kiro/specs/marrowby-teale/requirements.md), [design](.kiro/specs/marrowby-teale/design.md), [tasks](.kiro/specs/marrowby-teale/tasks.md)) goes well beyond that minimum on purpose: it is the plan for a product that keeps growing after the course.

What runs on `main` today is a vertical slice of that design, built first so that every point of the brief is covered:

- **REST API** under `/api` with full CRUD (GET, POST, PUT, PATCH, DELETE) on four admin resources: chapters, lessons, challenges and shop offers. Every request body, path variable and query parameter is validated on the server, and every error is an RFC 9457 problem detail with a stable `code`.
- **Two JPA inheritance hierarchies**: `Challenge` with six subclasses (`SINGLE_TABLE`) and `Reward` with `Badge`, `Title` and `DeskItem` (`JOINED`).
- **MySQL 8.4** with the schema owned by seven Flyway migrations (`V1` to `V7`); Hibernate only validates it.
- **Bearer authentication** with Spring Security: registration and login return a signed JWT, every protected route needs `Authorization: Bearer <token>`, and two roles (`PLAYER`, `ADMIN`) decide who may call what.
- **Game rules in services**: registration gives 100 Story Points and a starter keyboard; the shop spends Story Points in one locked transaction, so two parallel purchases can never overspend a wallet.
- **Lessons graded on the server**: a player starts a run of a lesson, answers its challenges one by one, and the server grades each answer and pays XP, levels and Story Points. The browser only ever gets a shuffled view without the answer key.
- **The enhancement roll**: in the alchemy room the server decides each roll with `SecureRandom` in the same transaction that spends the materials and stores the result; the page then plays the roll animation ported from the approved prototype. An alchemy leaderboard ranks the best items.
- **Game pages** in Thymeleaf: landing, registration and login, the player panel with the roadmap as a list, lesson play for all six challenge types, the shop, the alchemy room, the leaderboard and two admin pages.
- **AI mentor (optional)**: Ruth answers questions about the current lesson through Spring AI and OpenAI when `MARROWBYTEALE_AI_PROVIDER=openai` and an `OPENAI_API_KEY` are set; without one she answers with an in-character "in a meeting" message and the game works as before.
- **Seed data**: the approved syllabus (3 chapters, 20 lessons, 140 challenges) is converted from the Markdown in [`docs/syllabus.md`](docs/syllabus.md) and [`docs/challenges/`](docs/challenges/) and loaded at the first start, together with the reward catalogue, the shop offers and three local demo accounts.
- **Tests and CI**: JUnit unit and integration tests, a Bruno collection that calls every API route, and a GitHub Actions workflow that runs `mvn verify` against MySQL on every push.

What each tier of the slice delivered, and every simplification made against the design, is listed in [`docs/presentation-slice-notes.md`](docs/presentation-slice-notes.md) and summarised under [Future Work](#future-work).

## Class Diagram

The UML class diagram is in [`docs/diagrams/class-diagram.md`](docs/diagrams/class-diagram.md): five views by package, drawn before the code (task P0-01). The slice implements views A, B and D below (accounts, content, and rewards, economy and alchemy) and the `Run`, `RunItem`, `Attempt` and `LessonProgress` classes of view C (learning progress); the rest of view C and all of view E (community, blog, the stored mentor conversations, audit) belong to later phases. The use case diagram is in [`docs/diagrams/use-case-diagram.md`](docs/diagrams/use-case-diagram.md), and [`docs/diagrams/README.md`](docs/diagrams/README.md) explains how to regenerate the images.

**View A: accounts and player state**

![Class diagram, view A: accounts and player state](docs/diagrams/rendered/class-diagram-1.png)

**View B: syllabus content and the challenge hierarchy**

![Class diagram, view B: syllabus content and the challenge hierarchy](docs/diagrams/rendered/class-diagram-2.png)

**View D: rewards, economy, alchemy and leaderboards**

![Class diagram, view D: rewards, economy, alchemy and leaderboards](docs/diagrams/rendered/class-diagram-4.png)

Views C and E: [view C image](docs/diagrams/rendered/class-diagram-3.png), [view E image](docs/diagrams/rendered/class-diagram-5.png). Use case diagram: [image](docs/diagrams/rendered/use-case-diagram-1.png).

### The classes implemented on `main`

The two diagrams below show exactly the entities and embeddables in `src/main/java/com/marrowbyteale/` with their mapped attributes. A class drawn in the other diagram appears with its name only.

```mermaid
classDiagram
  direction LR
  class User {
    Long id
    String email
    String username
    String usernameKey
    String passwordHash
    Role role
    boolean enabled
    boolean mustChangePassword
    Instant ageConfirmedAt
    Instant termsAcceptedAt
    Instant createdAt
  }
  class PlayerProfile {
    Long id
    CharacterSprite sprite
    long totalXp
    int level
    int currentStreak
    int longestStreak
    LocalDate lastActiveDay
    DailyGoal dailyGoal
    int failstacks
    boolean leaderboardOptOut
    Placement placement
    OnboardingStep onboardingStep
    boolean alchemyUnlocked
    boolean alchemyTutorialDone
    int recordEnhancementLevel
    String recordItemName
    Instant recordReachedAt
  }
  class Wallet {
    <<embeddable>>
    long storyPoints
    int coffeeBeans
    int luckyCommits
    int rubberDucks
  }
  class Reputation {
    <<embeddable>>
    int security
    int operations
    int management
  }
  class Reward {
    <<abstract>>
    Long id
    String code
    String name
    String description
  }
  class Badge {
    BadgeRarity rarity
    String iconKey
  }
  class Title
  class DeskItem {
    DeskSlot slot
    String spriteKey
  }
  class OwnedDeskItem {
    Long id
    int enhancementLevel
    Instant levelReachedAt
    DeskSlot equippedSlot
    ItemSource source
    Instant acquiredAt
    Instant destroyedAt
  }
  class ShopOffer {
    Long id
    OfferKind kind
    Material material
    int quantity
    long price
    boolean active
    int position
  }
  class Purchase {
    Long id
    int quantity
    long totalPrice
    Instant createdAt
  }
  class EnhancementAttempt {
    Long id
    String itemName
    int startLevel
    int targetLevel
    int coffeeBeansUsed
    boolean luckyCommitUsed
    boolean rubberDuckUsed
    int failstacksBefore
    int chanceBasisPoints
    EnhancementOutcome outcome
    boolean forced
    Instant createdAt
  }
  PlayerProfile "0..1" --> "1" User : user (MapsId)
  PlayerProfile *-- "1" Wallet : wallet
  PlayerProfile *-- "1" Reputation : reputation
  PlayerProfile "*" --> "0..1" Title : equippedTitle
  Reward <|-- Badge
  Reward <|-- Title
  Reward <|-- DeskItem
  OwnedDeskItem "*" --> "1" PlayerProfile : owner
  OwnedDeskItem "*" --> "1" DeskItem : deskItem
  ShopOffer "*" --> "0..1" DeskItem : deskItem
  Purchase "*" --> "1" PlayerProfile : player
  Purchase "*" --> "1" ShopOffer : offer
  EnhancementAttempt "*" --> "0..1" PlayerProfile : player
  EnhancementAttempt "*" --> "0..1" OwnedDeskItem : item
```

```mermaid
classDiagram
  direction LR
  class Chapter {
    Long id
    Integer position
    String slug
    String title
    String summary
    String buildingKey
    ContentStatus status
  }
  class Lesson {
    Long id
    Integer position
    String slug
    String title
    String conceptMarkdown
    String metaDescription
    LessonKind kind
    ContentStatus status
    Instant updatedAt
  }
  class Challenge {
    <<abstract>>
    Long id
    Integer position
    int difficulty
    Topic topic
    String prompt
    String explanation
    String hint
    boolean beyondNotes
    String sourceRef
    boolean archived
    int contentVersion
    Instant updatedAt
  }
  class MultipleChoiceChallenge {
    String code
  }
  class PredictOutputChallenge {
    String code
    String expectedOutput
  }
  class SpotTheBugChallenge {
    String code
    Integer buggyLine
  }
  class FillInTheBlankChallenge {
    String codeTemplate
    List~String~ acceptedAnswers
  }
  class OrderLinesChallenge {
    List~String~ acceptedOrders
  }
  class WorkplaceScenarioChallenge
  class ChoiceOption {
    <<embeddable>>
    String text
    boolean correct
  }
  class CodeLine {
    <<embeddable>>
    String lineKey
    String text
  }
  class ScenarioOption {
    <<embeddable>>
    String text
    ScenarioTier tier
    int securityDelta
    int operationsDelta
    int managementDelta
  }
  class LessonProgress {
    Long id
    boolean passed
    Instant passedAt
    boolean passedByTestOut
    int bestScorePercent
    Mastery mastery
    LocalDate firstProficientDay
  }
  class Run {
    Long id
    byte[] subjectKey
    RunMode mode
    RunStatus status
    long shuffleSeed
    LocalDate day
    Instant startedAt
    Instant lastActivityAt
    Integer scorePercent
    Boolean passed
  }
  class RunItem {
    Long id
    int position
    Boolean firstAnswerCorrect
    boolean practiceDone
    boolean hintRevealed
    boolean mentorUsed
  }
  class Attempt {
    Long id
    byte[] subjectKey
    AttemptContext context
    String answerJson
    int challengeContentVersion
    Boolean correct
    boolean scored
    boolean firstTry
    boolean hintUsed
    int xpAwarded
    Instant createdAt
  }
  class PlayerProfile
  Lesson "*" --> "1" Chapter : chapter
  Challenge "*" --> "0..1" Lesson : lesson
  Challenge <|-- MultipleChoiceChallenge
  Challenge <|-- PredictOutputChallenge
  Challenge <|-- SpotTheBugChallenge
  Challenge <|-- FillInTheBlankChallenge
  Challenge <|-- OrderLinesChallenge
  Challenge <|-- WorkplaceScenarioChallenge
  MultipleChoiceChallenge *-- "2..6" ChoiceOption : options
  SpotTheBugChallenge *-- "2..5" ChoiceOption : fixOptions
  OrderLinesChallenge *-- "3..15" CodeLine : lines
  WorkplaceScenarioChallenge *-- "2..4" ScenarioOption : options
  LessonProgress "*" --> "1" PlayerProfile : player
  LessonProgress "*" --> "1" Lesson : lesson
  Run "*" --> "0..1" PlayerProfile : player
  Run "*" --> "1" Lesson : lesson
  RunItem "*" --> "1" Run : run
  RunItem "*" --> "1" Challenge : challenge
  Attempt "*" --> "0..1" PlayerProfile : player
  Attempt "*" --> "1" Challenge : challenge
  Attempt "*" --> "0..1" Run : run
```

### Why these inheritance strategies

- **`Challenge` uses `SINGLE_TABLE`.** Challenges are nearly always read without caring about their type (a lesson's challenges in order), so one table means no joins, and every later foreign key to "a challenge" points at one table. The nullable per-type columns are guarded twice: by `ContentValidator` in the service layer and by MySQL `CHECK` constraints per type in `V2__content.sql`. `JOINED` would join seven tables to load one lesson.
- **`Reward` uses `JOINED`.** Rewards are a small catalogue that is mostly read by concrete type, and each ownership table references its own subclass table (`owned_desk_items` and `shop_offers` point at `desk_items`, the equipped title at `titles`), so the database guarantees that a desk-item row never points at a badge.
- **Rejected: `User` → `Player` / `Admin`.** An admin can change a user's role, and JPA cannot change the class of a stored entity. Instead one `User` has a `role`, and a player's game state lives in a separate `PlayerProfile` that shares the user's primary key (`@MapsId`).
- **Relationships are unidirectional**, declared on the side that holds the foreign key, so there are no `@OneToMany` collections and no two-way arrows. Every `@ManyToOne` is lazy. Value objects without identity (the wallet, the reputation, challenge options and code lines) are `@Embeddable` compositions.

## Setup

The application runs on Windows with a private MySQL server that needs no admin rights and no Docker. It binds to `127.0.0.1` only (`server.address`), and MySQL listens on `127.0.0.1:3307` only.

### Prerequisites

- JDK 25 (for example Amazon Corretto 25 or Eclipse Temurin 25) on the `PATH`.
- Maven 3.9 (or the Maven wrapper `mvnw.cmd` in this repository).
- The MySQL 8.4 Community Server ZIP archive for Windows, extracted to `%USERPROFILE%\mysql\mysql-8.4.9-winx64`. Another folder works if `MARROWBYTEALE_MYSQL_BIN` in `.env` points at its `bin` folder. Nothing is installed as a Windows service, and an existing MySQL on port 3306 is left alone.
- Optional: Node.js 24 with `npx`, for the Bruno CLI, the slides and the diagrams.

### Steps

1. **Create `.env`** at the repository root from [`.env.example`](.env.example) and fill in the values. `.env` is git-ignored; secrets never go into the repository.

   ```powershell
   Copy-Item .env.example .env
   notepad .env
   ```

   | Variable | Needed | Meaning |
   |---|---|---|
   | `MARROWBYTEALE_DB_ROOT_PASSWORD` | yes | Root password of the private MySQL server; set on the script's first run |
   | `MARROWBYTEALE_DB_PASSWORD` | yes | Password of the database user `marrowbyteale` (application and integration tests) |
   | `MARROWBYTEALE_DEMO_PASSWORD` | yes | Password of the three demo accounts, at least 10 characters |
   | `MARROWBYTEALE_JWT_SECRET` | no | Base64 JWT signing key of at least 32 bytes; when empty, a random key is made at each start, so tokens stop working after a restart |
   | `MARROWBYTEALE_MYSQL_BIN` | no | MySQL `bin` folder, if not the default above |

2. **Start MySQL** with [`scripts/local-mysql.ps1`](scripts/local-mysql.ps1). The first run initialises a data folder outside the repository (`%LOCALAPPDATA%\marrowby-teale\mysql`). Every run starts the server if it is not running and creates, idempotently, the databases `marrowbyteale` and `marrowbyteale_test` and the user `marrowbyteale`. Passwords go through a temporary option file that is deleted afterwards, never through the command line.

   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File scripts\local-mysql.ps1
   ```

3. **Run the application** (the `local` profile is the default):

   ```powershell
   mvn spring-boot:run
   ```

   On the first start Flyway applies `V1` to `V7`, and the seeders load the reward catalogue, the shop offers, the syllabus (3 chapters, 20 lessons, 140 challenges) and the demo accounts. The game is at `http://127.0.0.1:8080/`, the API at `http://127.0.0.1:8080/api`, and `GET http://127.0.0.1:8080/health` answers `200` with `"status":"UP"`.

4. **Log in** with a demo account. The password of all three is `MARROWBYTEALE_DEMO_PASSWORD` from your `.env`.

   | Email | Username | Role | State |
   |---|---|---|---|
   | `admin@marrowby-teale.local` | `demo_admin` | ADMIN | Can use every `/api/admin/**` route |
   | `player@marrowby-teale.local` | `demo_player` | PLAYER | Fresh registration: 100 Story Points and a +0 starter keyboard |
   | `alchemist@marrowby-teale.local` | `demo_alchemist` | PLAYER | 2 000 Story Points, 60 Coffee Beans, 3 Lucky Commits, 2 Rubber Ducks, alchemy unlocked, a +6 keyboard and a +9 mug |

   `POST /api/sessions` with `{"email": "...", "password": "..."}` answers `201` with `{"accessToken": "...", "tokenType": "Bearer", "expiresAt": "...", "me": {...}}`. Send the token as `Authorization: Bearer <accessToken>`; it is valid for 60 minutes.

5. **Run the tests** (MySQL must be running, because the integration tests use the `marrowbyteale_test` database):

   ```powershell
   mvn verify
   ```

   Unit tests (`*Test`) run in Surefire without a Spring context; integration tests (`*IT`) run in Failsafe against MySQL with the full context, Flyway and the seeders. `mvn -Punused-check verify` adds a PMD check that fails on unused private members, locals, parameters and imports.

6. **Run the API tests** in Bruno. The collection is in `bruno/marrowby-teale/` and covers every route, with its own registration and login steps. With the application running:

   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File scripts\run-bruno.ps1
   ```

   The script reads the demo password from `.env`, passes it to the Bruno CLI as a variable (it is not stored in the collection) and exits with Bruno's exit code. In the Bruno app, open the `bruno/marrowby-teale` folder, select the `local` environment and set `demoPassword`.

   **Optional, the AI mentor:** add `MARROWBYTEALE_AI_PROVIDER=openai` and `OPENAI_API_KEY=<your key>` to `.env` and restart. Without them Ruth stays "in a meeting" (`503 AI_UNAVAILABLE`) and everything else works. The tests and the CI build never call a real model.

7. **Stop MySQL** when you are done:

   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File scripts\local-mysql.ps1 -Stop
   ```

## Technologies Used

| Technology | Version | Why |
|---|---|---|
| Java | 25 (LTS) | The current long-term-support release; records carry every DTO and a sealed interface models the six challenge request types. |
| Spring Boot | 4.2.0 | The current Spring Initializr default; it wires web, security, data, validation and Flyway with one consistent set of versions. |
| Spring Web MVC | managed by Boot | Plain blocking controllers fit a database-bound API; controllers only translate HTTP, and every rule and transaction lives in a service. |
| Spring Security with the OAuth2 resource server | managed by Boot | Bearer tokens are signed and checked by the framework (Nimbus, HS256, issuer and expiry validators) rather than by hand-written token code. The user's role is read from the database on every request, so a role change or a disabled account takes effect at once. |
| BCrypt | strength 12 | Password hashing with a work factor that slows brute force; tests use strength 4 to stay fast. |
| Spring Data JPA with Hibernate ORM | managed by Boot | Repositories for the entities; the two inheritance strategies above; lazy, unidirectional associations; pessimistic locks where money is spent. |
| MySQL | 8.4 LTS | Required by the brief; `CHECK` constraints back the per-type rules of the single challenge table and the non-negative wallet. |
| Flyway | managed by Boot | The schema is versioned SQL in `src/main/resources/db/migration`; Hibernate runs with `ddl-auto=validate`, so a mapping that disagrees with the schema stops the start. |
| Jakarta Bean Validation (Hibernate Validator) | managed by Boot | Field rules on every request record, path variable and query parameter; `ContentValidator` adds the rules across fields (exactly one correct option, one `{{blank}}`, valid line orders). |
| RFC 9457 problem details | Spring `ProblemDetail` | One error shape for every failure, with a stable `code` and, on `400`, an `errors[]` list of field messages a client can show next to each input. |
| Lombok | managed by Boot | Only `@Getter` and a protected no-argument constructor on entities, so entities expose no setters by default; DTOs are records and need no Lombok. |
| Spring AI with the OpenAI starter | 2.1.0 | The mentor talks to the model through Spring AI's `ChatModel` and keeps the last 20 messages per player and lesson in `MessageWindowChatMemory`; with the provider `none` no model bean exists, so the app starts and runs without a key. |
| Spring Boot Actuator | managed by Boot | Only `/health`, without details, for start-up checks. |
| Thymeleaf | managed by Boot | Server-rendered HTML shells for the game pages; each page's own script fetches its data from the API with the Bearer token, so the API stays the only authority. |
| Phaser | 3.90.0 (vendored) | The game framework the approved roll prototype was built and tested with, so the port keeps its scene and timing unchanged. |
| GitHub Actions | `build.yml` | Runs `./mvnw -B verify` on every push and pull request with Temurin 25 and a MySQL 8.4 service container; the build badge shows the result. |
| JUnit 5, AssertJ, MockMvc, Spring Security Test | managed by Boot | Unit tests for rules and validation, integration tests that call the real HTTP layer with real tokens against MySQL. |
| Bruno | CLI 4.4.0 | The API testing tool: the collection is plain text in the repository, reviewed and versioned with the code, and runs from the command line. |
| Marp | CLI 4.5.1 | Slides written in Markdown in the repository and exported to PDF. |
| Mermaid | mermaid-cli 12.2.0 | Diagrams as text next to the code; GitHub renders them and the CLI exports PNG and SVG. |

## Controllers and Routes structure

All API routes are under `/api` and speak JSON. Roles: **Public** needs no token (an `Authorization` header is ignored there); **User** needs any valid token; **Player** and **Admin** need a token of a user with that role. A missing, expired or wrongly signed token gives `401`; a valid token with the wrong role gives `403`. Any other `/api/**` path is denied (`401` without a token, `403` with one).

Every error is `application/problem+json` (RFC 9457) with `type`, `title`, `status`, `detail`, `instance` and a `code` such as `VALIDATION_FAILED`, `SLUG_TAKEN` or `INSUFFICIENT_STORY_POINTS`. A `400` also carries `errors[{field, message}]`. Besides the errors listed per route, any route can answer `400 VALIDATION_FAILED` for a malformed body, an unknown JSON field (registration ignores unknown fields) or a bad path or query value, `405`, `415`, and `500 INTERNAL_ERROR` (with a request id, never a stack trace). `/api/me/**` never takes a user id: it always means the caller, and someone else's purchase id is a `404`.

### `RegistrationController`, `SessionController`, `AccountController` (package `account`)

| Method | Path | Role | Request | Success | Errors |
|---|---|---|---|---|---|
| POST | `/api/players` | Public | `{username, email, password, characterSprite, ageConfirmed, termsAccepted}` | `201` `{accessToken, tokenType, expiresAt, me, passwordChangeRequired}`, `Location: /api/players/{username}` | `400`, `409 USERNAME_TAKEN` / `EMAIL_TAKEN` |
| POST | `/api/sessions` | Public | `{email, password}` | `201` `{accessToken, tokenType, expiresAt, me, passwordChangeRequired}` | `400`, `401 INVALID_CREDENTIALS` / `ACCOUNT_DISABLED` |
| GET | `/api/me` | User | none | `200` `{id, username, email, role, mustChangePassword, player}` (`player` is `null` for an admin) | `401` |

Registration always creates a `PLAYER`; a body that asks for `"role": "ADMIN"` still gets a player.

### `PublicProfileController` (package `player`)

| Method | Path | Role | Request | Success | Errors |
|---|---|---|---|---|---|
| GET | `/api/players/{username}` | Public | none | `200` `{username, sprite, levelLabel, titleLine, enhancementRecord}` | `404` (unknown name, an admin, or a player who opted out) |

### `ShopController` (package `economy`) and `InventoryController` (package `reward`)

| Method | Path | Role | Request | Success | Errors |
|---|---|---|---|---|---|
| GET | `/api/shop/offers` | Player | none | `200` `[{id, kind, name, material, quantity, price}]`, active offers by position | `401`, `403` |
| POST | `/api/me/purchases` | Player | `{offerId, quantity}` (1–99 for materials, exactly 1 for a desk item) | `201` `{id, offerId, name, quantity, totalPrice, wallet, items}`, `Location: /api/me/purchases/{id}` | `400`, `404` (missing or inactive offer), `409 INSUFFICIENT_STORY_POINTS` |
| GET | `/api/me/purchases` | Player | `?page=0&size=20` (size 1–50) | `200` `{items, page, size, totalItems}`, newest first | `400`, `401`, `403` |
| GET | `/api/me/purchases/{purchaseId}` | Player | none | `200` `{id, offerId, name, quantity, totalPrice, createdAt}` | `404` (unknown or someone else's) |
| GET | `/api/me/inventory` | Player | none | `200` `{wallet, items[{id, name, slot, level, glowTier, equipped}]}` | `401`, `403` |

### `AdminChapterController` (package `content`)

| Method | Path | Role | Request | Success | Errors |
|---|---|---|---|---|---|
| GET | `/api/admin/chapters` | Admin | none | `200` `[{id, position, slug, title, summary, buildingKey, status}]` | `401`, `403` |
| POST | `/api/admin/chapters` | Admin | `{title, slug, summary, buildingKey, position, status}` | `201` chapter, `Location: /api/admin/chapters/{id}` | `400`, `409 SLUG_TAKEN` / `POSITION_TAKEN` / `BUILDING_TAKEN` |
| GET | `/api/admin/chapters/{id}` | Admin | none | `200` chapter | `404` |
| PUT | `/api/admin/chapters/{id}` | Admin | same as POST | `200` chapter | `400`, `404`, `409` |
| DELETE | `/api/admin/chapters/{id}` | Admin | none | `204`; deletes the chapter with its lessons and challenges, or archives it if a player has progress in it | `404` |

### `AdminLessonController` (package `content`)

| Method | Path | Role | Request | Success | Errors |
|---|---|---|---|---|---|
| GET | `/api/admin/lessons` | Admin | `?chapterId=` (optional) | `200` `[{id, chapterId, position, slug, title, conceptMarkdown, metaDescription, kind, status, updatedAt}]` | `400`, `401`, `403` |
| POST | `/api/admin/lessons` | Admin | `{chapterId, title, slug, conceptMarkdown, metaDescription, position, kind, status}` | `201` lesson, `Location: /api/admin/lessons/{id}` | `400`, `404` (chapter), `409 SLUG_TAKEN` / `POSITION_TAKEN` |
| GET | `/api/admin/lessons/{id}` | Admin | none | `200` lesson | `404` |
| PUT | `/api/admin/lessons/{id}` | Admin | same as POST | `200` lesson | `400`, `404`, `409` |
| DELETE | `/api/admin/lessons/{id}` | Admin | none | `204`; deletes the lesson with its challenges, or archives it if a player has progress in it | `404` |

### `AdminChallengeController` (package `content`)

The body's `type` (`MULTIPLE_CHOICE`, `PREDICT_OUTPUT`, `SPOT_THE_BUG`, `FILL_IN_THE_BLANK`, `ORDER_LINES`, `WORKPLACE_SCENARIO`) picks the subclass. Every type carries `lessonId, position, difficulty, topic, prompt, explanation, hint, beyondNotes, sourceRef`, plus its own fields: `code` and `options` (multiple choice); `code` and `expectedOutput` (predict the output); `code`, `buggyLine` and `fixOptions` (spot the bug); `codeTemplate` and `acceptedAnswers` (fill in the blank); `lines` and `acceptedOrders` (order the lines); scenario `options` with a tier and reputation deltas (workplace scenario). The admin view includes the answer keys, which is why only admins may read it.

| Method | Path | Role | Request | Success | Errors |
|---|---|---|---|---|---|
| GET | `/api/admin/challenges` | Admin | `?lessonId=&type=` (both optional) | `200` `[challenge admin view]` | `400`, `401`, `403` |
| POST | `/api/admin/challenges` | Admin | challenge of one type | `201` challenge admin view, `Location: /api/admin/challenges/{id}` | `400`, `404` (lesson), `409 POSITION_TAKEN` |
| GET | `/api/admin/challenges/{id}` | Admin | none | `200` challenge admin view with the concrete type's fields | `404` |
| PUT | `/api/admin/challenges/{id}` | Admin | challenge of the same type | `200` challenge admin view | `400`, `400 TYPE_CHANGE_NOT_ALLOWED`, `404`, `409 POSITION_TAKEN` |
| DELETE | `/api/admin/challenges/{id}` | Admin | none | `204` | `404` |

### `AdminShopOfferController` (package `economy`)

| Method | Path | Role | Request | Success | Errors |
|---|---|---|---|---|---|
| GET | `/api/admin/shop-offers` | Admin | none | `200` `[{id, kind, material, deskItemId, name, quantity, price, active, position}]` | `401`, `403` |
| POST | `/api/admin/shop-offers` | Admin | `{kind, material, deskItemId, quantity, price, active, position}` (`material` for `MATERIAL`, `deskItemId` for `DESK_ITEM`; quantity 1–100, price 1–100 000) | `201` offer, `Location: /api/admin/shop-offers/{id}` | `400`, `404` (desk item) |
| GET | `/api/admin/shop-offers/{id}` | Admin | none | `200` offer | `404` |
| PUT | `/api/admin/shop-offers/{id}` | Admin | same as POST | `200` offer | `400`, `404` |
| PATCH | `/api/admin/shop-offers/{id}` | Admin | `{active}` | `200` offer | `400`, `404` |
| DELETE | `/api/admin/shop-offers/{id}` | Admin | none | `204`; an offer somebody bought is deactivated instead, so the purchase history keeps pointing at it | `404` |

### `RunController` (package `learning`)

Answers are graded on the server. Options, fix options and lines are sent in an order shuffled per run, and `optionId` is the position in that shown list, so a view never reveals which stored option is correct.

| Method | Path | Role | Request | Success | Errors |
|---|---|---|---|---|---|
| GET | `/api/me/roadmap` | Player | none | `200` `{chapters[{id, title, buildingKey, lessons[{id, slug, title, kind, state}]}]}`, `state` is `LOCKED`, `AVAILABLE`, `IN_PROGRESS` or `COMPLETED` | `401`, `403` |
| POST | `/api/me/runs` | Player | `{lessonId}` | `201` `{id, lessonId, lessonTitle, mode, status, answered, total, scorePercent, passed, current}`, `Location: /api/me/runs/{id}`; `200` with the open run when one exists; `mode` is `REPLAY` for a passed lesson | `400`, `403 LESSON_LOCKED`, `404` |
| GET | `/api/me/runs/{runId}` | Player | none | `200` run with its current challenge view (`null` when finished) | `404` (unknown or someone else's) |
| POST | `/api/me/runs/{runId}/answers` | Player | `{challengeId, contentVersion, answer}`; `answer` is `{optionId}`, `{text}`, `{lineNumber, fixOptionId}` or `{lineKeys}` by type | `200` `{correct, explanation, correctAnswer, xp, level, storyPoints, materials, reputation, run}` | `400 ANSWER_SHAPE_MISMATCH`, `404`, `409 NOT_CURRENT_CHALLENGE` / `ALREADY_ANSWERED` / `CHALLENGE_CHANGED` (with the fresh view in `current`) |

### `MentorController` (package `mentor`)

Ruth, the mentor, is an OpenAI model behind Spring AI. Her prompt holds the lesson's concept and the current challenge as the player sees it, never the answer key. Asking about a challenge gives up its first-try bonus. Without `MARROWBYTEALE_AI_PROVIDER=openai` and a key, or when the model does not answer, the route answers `503` with Ruth's in-character line.

| Method | Path | Role | Request | Success | Errors |
|---|---|---|---|---|---|
| POST | `/api/me/mentor/conversations/{lessonId}/messages` | Player | `{challengeId, text}`; `challengeId` (optional) is the current challenge of the open run of that lesson, `text` is 1–500 characters | `200` `{reply}` (plain text, at most 2 000 characters) | `400` (blank or long text, a challenge of another lesson), `403 LESSON_LOCKED`, `404` (unknown lesson, or not the current challenge of your open run), `503 AI_UNAVAILABLE` with `detail` "Ruth is in a meeting. Gerald is available, if you want to talk it through with him." and `note` "AI tutor unavailable" |

### `EnhancementController` (package `alchemy`)

The server decides the outcome with `SecureRandom` in the same transaction that spends the materials and stores the attempt; the page animates the stored result afterwards.

| Method | Path | Role | Request | Success | Errors |
|---|---|---|---|---|---|
| GET | `/api/me/enhancement-quote` | Player | `?ownedItemId=&useLuckyCommit=&useRubberDuck=` | `200` `{ownedItemId, itemName, currentLevel, targetLevel, chanceBasisPoints, breakdown, coffeeBeans, failureBand, failstacks, affordable, fullRollRequired}` | `400` / `400 DUCK_NOT_APPLICABLE`, `403 ALCHEMY_LOCKED`, `404` (unknown, someone else's or destroyed item), `409 MAX_LEVEL` |
| POST | `/api/me/enhancements` | Player | `{ownedItemId, useLuckyCommit, useRubberDuck, expectedChanceBasisPoints}` | `201` `{attemptId, item{levelBefore, levelAfter, glowTierBefore, glowTierAfter, destroyed, …}, outcome, chanceBasisPoints, failstacksAfter, materialsUsed, wallet, presentation{fullRollRequired}, …}`, `Location: /api/me/enhancements/{id}` | `400`, `403 ALCHEMY_LOCKED`, `404`, `409 INSUFFICIENT_MATERIALS` (with `missing`) / `MAX_LEVEL` / `CHANCE_CHANGED` (with `currentChanceBasisPoints`) |
| GET | `/api/me/enhancements` | Player | `?page=0&size=20` (size 1–50) | `200` `{items[{id, itemName, startLevel, targetLevel, coffeeBeansUsed, luckyCommitUsed, rubberDuckUsed, chanceBasisPoints, outcome, createdAt}], page, size, totalItems}`, newest first | `400` |
| GET | `/api/me/enhancements/{attemptId}` | Player | none | `200` the stored result, as returned by the attempt | `404` |

### `LeaderboardController` (package `leaderboard`)

| Method | Path | Role | Request | Success | Errors |
|---|---|---|---|---|---|
| GET | `/api/leaderboards/alchemy` | User | none | `200` `{entries[≤50]{rank, display{username, levelLabel}, itemName, level}, me{rank, level} or null}`: each player's best non-destroyed item, ties to whoever reached the level first | `401` |

### Pages (`PageController`, `AdminPageController`)

Thymeleaf HTML shells under the same security headers (strict CSP, no inline script or style). Each page's script calls the API with the Bearer token kept in `sessionStorage` and sends the visitor to `/login` without one; the API decides what a caller may see.

| Path | Page |
|---|---|
| `/` | Landing page |
| `/register`, `/login` | Registration and login |
| `/play` | Player panel: level, XP, wallet, the roadmap as a list, desk items |
| `/play/runs/{runId}` | Lesson play, all six challenge types |
| `/play/shop` | Shop |
| `/play/alchemy` | Alchemy: the enhancement roll ported from the approved prototype |
| `/leaderboards` | Alchemy leaderboard |
| `/admin`, `/admin/content` | Admin start page; chapters and lessons with create, rename and delete |

### Health (Spring Boot Actuator)

| Method | Path | Role | Request | Success | Errors |
|---|---|---|---|---|---|
| GET | `/health` | Public | none | `200` `{"status": "UP", ...}` without details | `503` when the database is down |

### Code layout

```text
src/main/java/com/marrowbyteale/
  account/      users, registration, login, GET /api/me
  admin/        local demo accounts, admin pages
  alchemy/      odds, the enhancement transaction, attempt history
  common/       clock, randomness, start-up tasks, problem details, validation annotations, config properties
  content/      chapters, lessons, the challenge hierarchy, admin CRUD, ContentValidator, player views, seeder
  economy/      wallet, shop, purchases, admin shop offers
  leaderboard/  the alchemy leaderboard
  learning/     runs, answers, unlock rules, roadmap, lesson progress, graders
  mentor/       AI provider settings, Ruth's prompt, the mentor route
  player/       player profile, wallet and reputation, public profile
  progression/  level curve, XP calculator, daily goal
  reward/       the reward hierarchy, owned desk items, inventory
  security/     filter chains, JWT encoder and decoder, password hashing
  web/          public and player pages
src/main/resources/
  db/migration/ Flyway V1__accounts … V7__alchemy
  prompts/      mentor-system.txt, Ruth's persona and hard limits
  seed/         catalog.json and syllabus/chapter-1..3.json
  templates/    Thymeleaf pages (layout, public, play, admin, error)
  static/       css, js (lib, pages, scenes: the ported roll), images, sounds, vendor/phaser-3.90.0
```

Each feature package holds its entities, repositories, services and controllers; DTOs are records in its `dto/` subpackage.

## Extra links

| What | Where |
|---|---|
| GitHub repository | https://github.com/leonardojpeg/marrowby-teale |
| Project management board (GitHub Projects) | https://github.com/users/leonardojpeg/projects/1 |
| Presentation slides (PDF) | [`docs/presentation/slides.pdf`](docs/presentation/slides.pdf) |
| Presentation source (Marp Markdown) | [`docs/presentation/slides.md`](docs/presentation/slides.md) |
| Two-minute demo script | [`docs/presentation/demo-script.md`](docs/presentation/demo-script.md) |
| Class and use case diagrams | [`docs/diagrams/`](docs/diagrams/) |
| Requirements, design and task plan | [`.kiro/specs/marrowby-teale/`](.kiro/specs/marrowby-teale/) |
| Decision log | [`DECISIONS.md`](DECISIONS.md) |
| What the presentation slice covers, and its simplifications | [`docs/presentation-slice-notes.md`](docs/presentation-slice-notes.md) |
| Approved content: syllabus, story, challenges, blog drafts | [`docs/syllabus.md`](docs/syllabus.md), [`docs/story.md`](docs/story.md), [`docs/challenges/`](docs/challenges/), [`docs/blog/`](docs/blog/) |
| The enhancement-roll prototype | [`prototypes/enhancement-roll/`](prototypes/enhancement-roll/) |

## Future Work

The task plan in [`tasks.md`](.kiro/specs/marrowby-teale/tasks.md) has about 134 tasks. The slice on `main` covers the brief; everything below is still to do. [`docs/presentation-slice-notes.md`](docs/presentation-slice-notes.md) maps each piece of the slice to its task ids.

### Simplifications made for the slice

These are deliberate shortcuts against the design, each to be replaced by the design's version:

- Stateless JWT Bearer tokens only: no session cookie, no refresh or logout routes, no session filter chain and no page guard (design §6.2). Access tokens therefore live 60 minutes and carry no session id, and the user is read from the database on every request instead of from a cache.
- No Docker or Compose demo stack (P1-05) and no Testcontainers: the integration tests use the local `marrowbyteale_test` database from `scripts/local-mysql.ps1`.
- One database user runs both the migrations and the application; the design wants a separate Flyway user.
- Seven slice migrations (`V1` to `V7`) instead of the design's full `V1` to `V9` set.
- The demo password comes from `.env` instead of a documented literal, because no secret may be in git.
- The 15 desk item names and descriptions in `seed/catalog.json` are placeholders until the content names them.
- Gameplay: no Phaser campus (the roadmap is an HTML list), no practice round, test-out, review sessions, hints, story beats, run expiry, mastery, streaks, daily goal or daily caps; a replay pays XP at ×0.25 and no Story Points; no rate limit on answers and rolls, no presenter switch, no announcements, and the leaderboard is ranked per request without the 10-second cache. The weekly XP board is not built.
- Pages are public HTML shells that send the visitor to `/login` in JavaScript when no token is stored, because there is no session cookie.
- The alchemy box draws mugs with Kenney's mug render and every other item as the code-drawn keyboard until the desk-item renders exist (P9-10); the prototype's tuning panel is not ported.
- Mentor: OpenAI only (no Ollama, no Docker); the chat memory is the last 20 messages per player and lesson in the JVM, lost on restart, with no 7-day retention job; no tool calling, no daily quota of 20 messages and no per-minute burst limit, so with a key set a logged-in player can make unlimited model calls (each capped at 400 output tokens).

### Started in the slice, still to finish

**Phase 1, foundation**

- **P1-02** Configuration files for every profile: only the `local` and `test` profiles exist.
- **P1-06** Flyway schema V1–V9 and the Testcontainers base: see the simplifications above.

**Phase 2, accounts and security**

- **P2-02** Username and password policies: the length, byte and reserved-name rules are in; the common-password and offensive-word lists are not.
- **P2-03** Security filter chains, URL rules and route catalogues: the URL rules are in; the session chain is not.
- **P2-04** Access tokens, sessions and their filters, and **P2-06** Login, refresh and logout: access tokens and login are in; sessions, refresh and logout are not.
- **P2-09** Account settings: me, email and password: `GET /api/me` is in; email and password changes are not.
- **P2-11** Site layout, theme and error pages: the layout, the stylesheet and the 404, 4xx and 5xx pages are in; `PageMeta` and the unread-notification badge are not.
- **P2-12** Auth pages and the API client: the register and login pages and `api.js`/`auth.js` with the `next` check are in; the password-reset pages and the refresh on `401` are not.

**Phase 3, content and seed**

- **P3-02** Content requests and ContentValidator: field and per-record rules are in; the structural rules checked on publish are not.

**Phase 4, learning engine and progression**

- **P4-04** Learning entities and repositories: runs, run items, attempts and lesson progress are in; chapter progress, the review pool, problem reports and seen story beats are not.
- **P4-06** Reward entities and milestones, and **P4-07** Catalog: the reward entities, the catalogue and the shop offers are in; milestones and granting badges and titles are not.
- **P4-08** Desk, inventory and the starter keyboard: reading the inventory and the starter keyboard are in; equipping items is not.
- **P4-09** Progression service and reputation: XP, levels, level-up Story Points and the scenario reputation (first answer only, clamped to ±100) are in; streaks, the daily goal and the title-band items are not.
- **P4-10** Roadmap: chapters and lessons with their states are in; test-out availability, building stages, the Review node, the `continue` target and pending beats are not.
- **P4-11** Run start, resume, expiry and hints: start and resume are in; expiry and hints are not.
- **P4-12** Answer submission: the locks, the current-item and version checks, grading and payouts are in; the rate limit, expiry on the answer route and the first rows of the day are not.
- **P4-13** Lesson results, pass rewards and test-out effects: the score, the pass mark and the first-pass rewards are in; mastery, replay rewards and test-out are not.
- **P4-17** Profile edits and the player part of `GET /api/me`: the player part is in; profile edits are not.

**Phase 5, economy, alchemy, leaderboards, profiles and the blog backend**

- **P5-02** Odds and outcome rules: the odds table, failstacks, the Lucky Commit, the Rubber Duck rule and the outcome bands are in; the 200 000-roll statistical test is not.
- **P5-03** Enhancement quote, attempt and history: quote, attempt, history and detail are in; announcements after a roll are not.
- **P5-05** Leaderboards and the announcement feed: the alchemy board is in; the weekly XP board and the feed are not.
- **P5-07** Public profiles (API): username, sprite, level, title line and enhancement record are in; badges and the equipped desk with levels and glow tiers are not.

**Phase 6, community challenges and AI**

- **P6-07** AI provider configuration and chat memory: the OpenAI provider, the `none` default, the timeout and the 20-message window are in; Ollama and the database-backed chat memory are not.
- **P6-08** Mentor context, tools and prompt: Ruth's persona, the lesson concept and the current challenge as the player sees it are in the prompt; tool calling and past attempts are not.
- **P6-09** Mentor service, routes and retention: the message route, the first-try bonus rule and the in-character `503` are in; the daily quota, the burst limit and the purge job are not.

**Phase 7, admin, privacy, deletion and export**

- **P7-06** Admin challenges and hints: challenge CRUD is in; hints are not.
- **P7-07** Admin story beats, rewards, milestones and shop offers: shop offers are in; the rest is not.

**Phase 8, web pages and the two Phaser scenes**

- **P8-01** Shared front-end modules and vendored libraries: `api.js`, `auth.js`, `nav.js`, `inline.js`, `format.js` and Phaser 3.90.0 are in; `sound.js`, `code.js`, `dialog.js` and highlight.js are not.
- **P8-02** Landing, privacy and terms pages: the landing page is in.
- **P8-04** Player panel and the roadmap list view: level, XP, wallet, the roadmap list and the desk items are in; story beats, the Review entry and notifications are not.
- **P8-06a**, **P8-06b**, **P8-06c** Lesson run page: all six challenge types are in; the practice round, keyboard shortcuts and the story panel are not.
- **P8-07** Run page: hint, report and the mentor panel: the "Ask Ruth" panel is in; the hint and the problem report are not.
- **P8-11** Roll port: the scene, its tuning and its art are ported with the approved defaults unchanged; the `/admin/alchemy/prototype` page, `tools/roll-check.mjs` and the side-by-side checklist are not.
- **P8-12a** Alchemy page, part 1: wired to the server, including the "Show result" replay; the desk view of glow tiers is not.
- **P8-13** Shop and desk pages: the shop is in; equipping desk items is not.
- **P8-14** Leaderboards page and public profile page: the alchemy board is in; the public profile page is not.
- **P8-17**, **P8-18a** Admin pages: a start page and a chapters-and-lessons page are in; users, metrics and the challenge editor are not.

**Phase 10, demo, quality gates and delivery**

- **P10-01a** Demo data seeder: the three demo accounts are in; their progress, streaks, reputation and story beats are not.
- **P10-04** Bruno folder 10-learning: a full lesson and the mentor message are in; the review, story beats and the problem report are not.
- **P10-05** Bruno folder 20-economy-alchemy: purchases, quotes and enhancements are in `20-economy`; admin grants and the presenter switch are not.
- **P10-08** Bruno folders 50-admin-users and 60-account-teardown: `60-account` checks `GET /api/me`; admin users and the teardown are not.
- **P10-11**, **P10-12**, **P10-13** Diagrams and README against the final code: this README describes the slice.
- **P10-14** Presentation, and **P10-15** Demo script and kit: the slides, the PDF and the two-minute script with a Bruno fallback are in; the campus and the presenter switch are not in the demo, and the author's timed rehearsals are still to do.

### Not started

**Phase 1, foundation:** P1-05 Dockerfile and Compose demo stack; P1-08 Balance script.

**Phase 2, accounts and security:** P2-07 Rate limiter; P2-08 Password reset; P2-10 Production safety checks and the first admin; P2-13 Audit log.

**Phase 3, content and seed:** P3-04 Seed converter: story beats and the continuity report; P3-05 Seed converter: blog posts, public text rule and the committed seed; P3-09 Balance table check; P3-10 Publish the approved blog posts.

**Phase 4, learning engine and progression:** P4-02 Mastery, streak and daily-goal rules; P4-03 Unlock, test-out and reputation-band rules; P4-05 Wallet and drops; P4-14 Review sessions; P4-15 Story beats; P4-16 Problem reports; P4-18 Notifications; P4-19 Anonymous sample challenge.

**Phase 5, economy, alchemy, leaderboards, profiles and the blog backend:** P5-04 Presenter switch; P5-06 Weekly close and feed pruning; P5-08 Blog backend.

**Phase 6, community challenges and AI:** P6-01 Community entities and the link detector; P6-02 Submitting and revising; P6-03 Admin review of submissions; P6-04 Library and solving; P6-05 Royalties; P6-06 Votes and admin powers over entries; P6-10 AI pre-check of submissions; P6-11 AI latency check on demo hardware.

**Phase 7, admin, privacy, deletion and export:** P7-01 Admin users: list, detail, update; P7-02 Admin grants and read-only progress; P7-03 Account deletion; P7-04 Data export; P7-08 Admin preview; P7-09 Admin problem-report queue; P7-10 Admin metrics.

**Phase 8, web pages and the two Phaser scenes:** P8-03 Blog, concept pages, sitemap, robots and RSS; P8-05 Onboarding page; P8-08 Campus spike; P8-09 Campus scene: buildings, nodes, states and the fallback; P8-10 Campus scene: walking, restoration, building animations and the signpost; P8-12b Alchemy page, part 2: the alchemy tutorial and the last onboarding step; P8-15 Account page and the sprite picker images; P8-16 Community pages; P8-18b Admin content pages, part 2: the challenge editor for six types and hints; P8-18c Admin content pages, part 3: the story-beat editor; P8-18d Admin content pages, part 4: preview, rewards, milestones and shop offers; P8-19 Admin pages: community queue, reports and blog editor; P8-20 Sound check and the Safari fallback; P8-21 Apply the author's roll tuning; P8-22 Accessibility and theme pass.

**Phase 9, art and sound pipeline:** P9-03a Rig pilot, part 2: the campus layout and the manifest builder; P9-03b Rig pilot, part 3: the Annex stages, restored look and neon; P9-04 Asset and credits checks; P9-05 Ground, roads and campus dressing; P9-06 The Depot; P9-07 Head Office; P9-08 Coming-soon buildings, signs and the Review node; P9-09 Walking characters; P9-10 Desk items and materials; P9-11 Badges, UI frames, destruction overlays, the duck squeak and the Open Graph image; P9-15 Art closing check.

**Phase 10, demo, quality gates and delivery:** P10-01b Demo data seeder, part 2: items, enhancement history, announcements, the community author and the blog posts; P10-06 Bruno folder 30-community; P10-09 Bruno repeatability and rate-limit check; P10-10 Exposure and secrets sweep; P10-16 Design-review conformance check; P10-17 Release check.

### Beyond the task plan

A sandbox that compiles and runs the player's own code, a branching story, more chapters, Phaser 4, Redis for running more than one instance, and an MCP server so AI clients can use the API.

## Resources

- **Art:** the campus tiles and the dialogue portraits are built from [Kenney](https://kenney.nl) packs under [CC0 1.0](https://creativecommons.org/publicdomain/zero/1.0/): [City Kit (Roads) 2.2](https://kenney.nl/assets/city-kit-roads) for the road tiles rendered through the Blender rig, and [Modular Characters](https://kenney.nl/assets/modular-characters) for the heads, hair, shirts, sleeves and face parts of the 12 portraits. The portraits' props are drawn for this project. The enhancement roll uses Kenney's Particle Pack, UI Pack, Game Icons, Furniture Kit, Food Kit, Sci-Fi Sounds, Digital Audio, Interface Sounds, Impact Sounds and Music Jingles (all CC0), drawn with [Phaser 3.90.0](https://phaser.io) (MIT). Full credits, the packs' licence files and the provenance of every file are in [`CREDITS.md`](CREDITS.md) and [`art/`](art/).
- **Documentation used:** [Spring Boot reference](https://docs.spring.io/spring-boot/reference/), [Spring Security: OAuth 2.0 resource server, JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html), [Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/), [Hibernate ORM user guide: inheritance](https://docs.jboss.org/hibernate/orm/current/userguide/html_single/Hibernate_User_Guide.html#entity-inheritance), [Flyway](https://documentation.red-gate.com/flyway), [MySQL 8.4 reference manual](https://dev.mysql.com/doc/refman/8.4/en/), [RFC 9457 Problem Details for HTTP APIs](https://www.rfc-editor.org/rfc/rfc9457), [Bruno](https://docs.usebruno.com/), [Marp](https://marp.app/), [Mermaid class diagrams](https://mermaid.js.org/syntax/classDiagram.html).
- **Project documents:** the [requirements](.kiro/specs/marrowby-teale/requirements.md), the [design](.kiro/specs/marrowby-teale/design.md), the [task plan](.kiro/specs/marrowby-teale/tasks.md) and the [decision log](DECISIONS.md).

## Team members

| Name | GitHub | Role |
|---|---|---|
| Leonardo Cuevas | [@leonardojpeg](https://github.com/leonardojpeg) | Everything: idea, design, content review, code |

This is an individual project, as the brief requires. AI coding agents drafted parts of the content (the syllabus, the challenges, the story and the blog posts) and of the code under my direction; I reviewed and approved them, and the decision log records each choice.

## License

The code and content are under the [MIT License](LICENSE). The Kenney art used is CC0 1.0, as listed in [`CREDITS.md`](CREDITS.md).
