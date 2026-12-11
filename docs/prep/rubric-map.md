# Rubric map

Where the evidence for each part of the final-project brief lives, so you can point at it when asked. The brief itself is kept outside the repository; the row names below are short labels, not its wording.

- Repository: https://github.com/leonardojpeg/marrowby-teale
- Project board: https://github.com/users/leonardojpeg/projects/1
- Java paths below are under `src/main/java/com/marrowbyteale/`, test paths under `src/test/java/com/marrowbyteale/`.
- The paths come from tonight's build plan. Items marked *(if landed)* belong to the gameplay pages or the CI and mentor work, which may not reach `main` by 09:00; `docs/presentation-slice-notes.md` on `main` says which did.

## Rubric rows

| Rubric row | Level we target | Evidence in the repository | Watch out for |
|---|---|---|---|
| REST API with full CRUD | 3, Excellent | README "Controllers and Routes structure"; `content/AdminChapterController.java`, `AdminLessonController.java`, `AdminChallengeController.java` (GET, POST, PUT, DELETE); `economy/AdminShopOfferController.java` (adds PATCH); `economy/ShopController.java`; validation in each `*/dto/*Request.java`, `content/ContentValidator.java`, `common/error/ProblemDetailsAdvice.java`; schema with `CHECK` and unique constraints in `src/main/resources/db/migration/V1__accounts.sql` … `V5__economy.sql`; Bruno collection `bruno/marrowby-teale/`, `scripts/run-bruno.ps1`, test `bruno/BrunoCoverageTest.java` | Run the Bruno collection once before the talk so you can say "it passed this morning" |
| Models, relationships, inheritance | 3, Excellent | `content/Challenge.java` and its six subclasses (`SINGLE_TABLE`); `reward/Reward.java`, `Badge.java`, `Title.java`, `DeskItem.java` (`JOINED`); `player/PlayerProfile.java` (`@MapsId`, embedded `Wallet` and `Reputation`); `docs/diagrams/README.md` "Inheritance in short"; `docs/diagrams/class-diagram.md` (JPA inheritance and relationship rule); no `@OneToMany` anywhere | Know both "why" answers (qa.md questions 9 to 11) by heart |
| Authentication and authorization | 3, Excellent (role-based) | `security/SecurityConfig.java` (the URL rule table), `security/JwtConfig.java`, `security/AccessTokenService.java`, `security/MarrowbyTealeJwtAuthenticationConverter.java`; `account/RegistrationService.java` (role always `PLAYER`), `account/LoginService.java`; tests `account/AuthFlowIT.java`, `security/SecurityMatrixIT.java`, `security/RouteCatalog.java`; Bruno folder `90-anonymous` (401 and 403 checks) | Simplified on purpose: Bearer JWT only, no refresh or logout. Say so (qa.md question 15) |
| Clean, modular code | 3, Excellent | One package per feature with controller, service, repository, entities and `dto/`; pure rule classes `progression/LevelCurve.java`, `progression/XpCalculator.java`, `alchemy/OddsCalculator.java`, `learning/grading/`; shared helpers in `common/` (`GameClock`, `RandomSource`, `error/`, `validation/`); `.editorconfig`; the `unused-check` profile in `pom.xml`; unit tests `*Test`, integration tests `*IT` | Be ready to open one service and one controller and explain the split |
| Documentation and diagrams | 3, Excellent | `README.md` (all sections below, MIT licence, badges); `LICENSE`; `CREDITS.md`; `docs/diagrams/class-diagram.md` (full design, five views), `docs/diagrams/slice-class-diagram.md` (matches today's entities), `docs/diagrams/use-case-diagram.md`, rendered images in `docs/diagrams/rendered/`; `DECISIONS.md`; `.kiro/specs/marrowby-teale/` (requirements, design, tasks) | The per-feature walkthroughs in `docs/learn/` are Future Work; the folder only has its README and template (qa.md question 28). The full diagram shows more than the MVP; point at the slice diagram for "does it match the code" |
| Project management tool | 3, Excellent | Board https://github.com/users/leonardojpeg/projects/1; its planned organisation is the "Board" section of `.kiro/specs/marrowby-teale/tasks.md` (one milestone per phase P0 to P10, coloured labels by kind and area); task ids in commit scopes such as `feat(P2-05)` | Level 3 needs every tracked task closed. Before 09:00, close the MVP items and move the rest to a clearly named Future Work column or milestone |
| Git and GitHub | 3, Excellent | `git log --merges --oneline` shows one `--no-ff` merge per feature branch (`feat/backend-core`, `feat/bruno-and-tests`, `docs/readme`, `docs/presentation`, …); Conventional Commit messages with task ids; `tasks.md` "Process rules" (feature-branch workflow) | Days with work have 10 to 40 commits on `main`, but 4 Dec has one and some days have none. If asked, say early work was planning, done in larger blocks |
| Presentation and demo | 3, Excellent | `docs/presentation/slides.md` (Marp source, 8 slides), `docs/presentation/slides.pdf`, `docs/presentation/demo-script.md` (2-minute script with a backend-only fallback) | Rehearse with a timer: 3 minutes of slides, 2 of demo |
| Bonus: extra features | 2, Good if the mentor landed; otherwise 1, Fair | *(if landed)* `mentor/MentorService.java`, `mentor/MentorController.java`, test `MentorIT` (stub model, no answer key in the prompt), `.env.example` (`MARROWBYTEALE_AI_PROVIDER`, `OPENAI_API_KEY`); in any case the enhancement system: `alchemy/OddsCalculator.java`, `alchemy/EnhancementService.java` *(if landed)*, tests `alchemy/OddsCalculatorTest.java`, `alchemy/EnhancementIT.java` *(if landed)*, and the approved roll prototype `prototypes/enhancement-roll/` | Without the mentor, present the alchemy system and its secure randomness as the extra feature, and the AI design as Future Work |

## README sections the brief asks for

The README is written by tonight's build with exactly these headings, in this order.

| Section the brief asks for | README heading | What it holds |
|---|---|---|
| Description of the project | `## Description` | What the product is, the final-project context, what this MVP covers |
| Class Diagram | `## Class Diagram` | The slice class diagram images, links to the full five-view diagram and the use case diagram, the inheritance reasons |
| Setup | `## Setup` | JDK 25, Maven, the MySQL 8.4 zip, `.env` from `.env.example`, `scripts/local-mysql.ps1`, `mvn spring-boot:run`, `mvn verify`, demo accounts, running Bruno |
| Technologies Used | `## Technologies Used` | Table of technology, version and a one-line reason |
| Controllers and Routes structure | `## Controllers and Routes structure` | One table per controller: method, path, role, request, success, errors |
| Extra links | `## Extra links` | Slides, project board, diagrams, specs, `DECISIONS.md` |
| Future Work | `## Future Work` | Every simplification of tonight's build, then every planned task not in the MVP, by phase |
| Resources | `## Resources` | Kenney asset credits, Spring, Hibernate, Bruno and Marp docs, the design documents |
| Team members | `## Team members` | Leonardo Cuevas, GitHub `leonardojpeg` |
| (extra, for documentation level 3) | `## License` | MIT, link to `LICENSE` |

Check on the morning: the board line in Extra links must be the real URL above, not a placeholder. If the mentor landed, README "Setup" must also say how to turn on the AI with `MARROWBYTEALE_AI_PROVIDER` and `OPENAI_API_KEY`, because the brief wants AI setup and keys in the README. If it does not, do not claim README AI setup as evidence.

## Deliverables and technical requirements

| What the brief asks for | Where it is met |
|---|---|
| A working REST API that runs on a local server | `mvn spring-boot:run` serves `http://127.0.0.1:8080`; README "Setup" |
| The GitHub repository URL | https://github.com/leonardojpeg/marrowby-teale |
| The task management URL | https://github.com/users/leonardojpeg/projects/1 |
| The presentation file in the repository | `docs/presentation/slides.pdf` and `slides.md` |
| Complete documentation in the README | `README.md`, sections above |
| A simplified class diagram in the repository | `docs/diagrams/slice-class-diagram.md`, `docs/diagrams/class-diagram.md` |
| Present on the last day | Saturday 12 Dec 2026, about 09:00 |
| Class diagram made before starting, checked by the teaching staff | `docs/diagrams/` was merged before any application code; the tutor agreed to check it in the repository (D229) |
| Java and Spring Boot, at least one GET, POST, PUT/PATCH and DELETE | Spring Boot 4.2 on Java 25; the admin and shop controllers above |
| At least 3 models with parent and child, a fitting inheritance strategy | `Challenge` with six subclasses (`SINGLE_TABLE`), `Reward` with three (`JOINED`) |
| MySQL managed by JPA | MySQL 8.4 on `127.0.0.1:3307`, Hibernate with `ddl-auto=validate`, Flyway migrations |
| Bearer authentication with Spring Security | `security/SecurityConfig.java`, `security/JwtConfig.java` |
| A GitHub repository | Public, `leonardojpeg/marrowby-teale` |
| Multiple commits per day, feature-branch workflow | `git log --merges`; see the Git row above for the quiet days |
| Tasks created before starting, in the task tool | `.kiro/specs/marrowby-teale/tasks.md`, the board |
| Good folder structure, naming and clean code; comments only where needed | The clean-code row above |
| Optional AI services, documented in the README and shown in the demo | The bonus row above |
