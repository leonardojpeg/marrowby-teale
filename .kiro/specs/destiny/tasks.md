# Implementation Plan — Destiny

> Status: **v12, draft for the author's review.** Written from `design.md` v1.16 (with the manifest-shape fix of 7bacca9 and the "All answered" note on §27 of 5789551) as its only basis, checked against `requirements.md` v1.8, `DECISIONS.md` D1–D229, the approved content in `docs/`, the approved roll prototype in `prototypes/enhancement-roll/`, the art already on `main` (the Ruth pilot and its tooling, fd12392, approved by D221, and all 12 portraits, 7aa3631) and the Ironhack brief (`docs/ironhack-brief.md`). No application code exists yet. Every task names the requirement criteria (`Req`) and design sections (`Design`) it implements; the traceability check at the end maps all 268 acceptance criteria of Requirements 1–34 and every design section to task ids.

## How to read this plan

**Task ids.** `P<phase>-<nn>` is an agent task (a letter suffix, as in `P8-06a`, marks one part of a task split to fit a day); `P<phase>-<nn>-L` is its paired learn task (D203); `A-<nn>` is a task only the author can do; `C-<nn>` is work finished before this plan (listed so the traceability check can point at it). A task id is also the feature-branch name prefix and the commit scope.

**Path shorthands.** `{main}` = `src/main/java/com/destiny`, `{test}` = `src/test/java/com/destiny`, `{res}` = `src/main/resources`, `{static}` = `src/main/resources/static`, `{tpl}` = `src/main/resources/templates`. All paths are relative to the repository root.

**Build and test commands** (fixed in P1-01). `./mvnw verify` builds and runs everything; unit tests are `*Test` classes run by Surefire in `./mvnw test` (no Spring context, no Docker); integration tests are `*IT` classes run by Failsafe in `./mvnw verify` against Testcontainers MySQL 9.7 (Docker must be running). One test class: `./mvnw test -Dtest=XpCalculatorTest` or `./mvnw verify -Dit.test=RunStartIT -Dtest=none -Dsurefire.failIfNoSpecifiedTests=false`. On Windows use `.\mvnw.cmd` with the same arguments. The optional real-model test (tag `ollama`) runs only with the profile `-Pollama` (P1-01, P6-11). The local demo is `docker compose up --build`; the API collection runs with `bru run --env local` from `bruno/destiny/` (from P10-03 on). Frontend tasks are checked with the written checklists in `docs/checklists/` (§24.5) plus a Lighthouse scan.

**Done.** A task is done when its "Done when" line holds, `./mvnw verify` is green on its branch, and it is merged to `main`. A feature task counts as done on the board only when its learn task is done too (D203, design §24.6).

**Dependencies.** "Depends on X" means X **and** X-L are done: the learn task follows its feature task directly, before later tasks build on that code (§24.6). Questions for the author, entry 1, asks whether that may be relaxed for tasks that only call the code.

**Open-question tags.** `Qn` marks a task whose content follows the design's proposed answer to question Qn of design §27 (Q1–Q13, Q15–Q18, Q20–Q34). Every one of them has since been answered as proposed: Q2, Q3, Q4, Q5, Q10, Q11, Q16, Q21, Q22 and Q23 by D215–D225, Q24 by D226, and all the others by D228 (design §27, "All answered"); Q14, Q19 and Q35 by D201, D179 and D214. So every tagged task stands as written. The tags stay, so that if the author later reverses an answer, only the tasks tagged with that Q change.

**Parallelism maps.** Each phase ends with a map of slots, run in order. In a slot, **Runs alone** means no other task of this phase starts or merges while that task runs; **Can run together** means the listed tasks run at the same time as each other. A slot uses one of the two columns, never both. "A then B" inside a cell means one after the other. Tasks of other phases may run beside any slot when their files are disjoint (the `solo` label and the shared-file rules below say which files are not).

## Process rules (apply to every task)

- **Feature-branch workflow.** One branch per task, `feat/<task-id>-<short-slug>` (`art/…` for art tasks, `docs/…` for docs tasks), merged to `main` after `./mvnw verify` passes, always with `git merge --no-ff <branch> -m "Merge <branch>: <task title>"`, so every feature branch stays visible as a merge commit once the author pushes `main` (rubric: "feature-branch workflow"). Commits follow Conventional Commits with the task id as scope, for example `feat(P2-05): register players with a session`; at least two commits per working day (rubric). Never push from an agent; publishing is the author's (D8).
- **One day each.** Every task is sized to finish within a day; the tasks that would not fit (the run page, the alchemy page, the admin content pages, the demo seeder, the rig pilot) are already split into lettered parts, each with its own done-criterion and learn task.
- **Comments and no dead code** (rubric: clean code). Each public service method and each rule that is not obvious from the code carries a short comment or Javadoc naming the design section it implements (for example `// §9.5 step 4: run lock, then profile lock`). There is no commented-out code, no unused import, private member or class, and no `TODO` left at merge.
- **Shared files are written once.** To let agents work in parallel, the files every feature would otherwise touch are written in full by one early task and only read afterwards: `pom.xml` (P1-01), the `application*.yml` files (P1-02), the Flyway migrations V1–V9 (P1-06), the exception and problem-code catalogue (P1-04), the security URL rules and the route catalogues (P2-03), `layout.html`, `PageMeta` and `site.css` (P2-11), the shared JavaScript modules including the full sound table (P2-12, P8-01). A later task that must change one of them is marked `solo`: no other task that touches that file runs or merges at the same time (the label table's meaning; a map's "Runs alone" column is stricter and holds back every other task of the phase).
- **One page controller per page task.** Each Phase 8 task that adds pages writes its own `@Controller` (`*PageController`, §3.2) holding exactly the §8.1 mappings of its pages, so two page tasks never edit the same controller. P2-03's `PageRouteCatalog` already lists every §8.1 page, and its test checks only the pages whose mapping exists, so a new controller needs no catalogue change.
- **Schema fixes.** The whole schema is written before its entities (P1-06), so an entity task may find a mismatch with `ddl-auto=validate`. Until the repository goes public (A-14), the fix edits the V1–V9 file in place as a separate `solo` commit, re-runs `./mvnw verify -Dit.test=SchemaMigrationIT`, and its commit message says "run `docker compose down -v` before the next `docker compose up`" (Flyway's checksum check refuses an edited migration on an existing volume). After A-14, every schema change is a new migration with the next free number (`V10__…`), `solo`.
- **Provenance files are append-only.** `art/sources.json`, `art/outputs.json` and `CREDITS.md` gain entries from many art and asset tasks. Those tasks may build in parallel but merge one at a time: each rebases on `main`, re-adds its own entries (JSON keys kept in sorted order, one row per pack in `CREDITS.md`) and re-runs `./mvnw test -Dtest=CreditsTest` (from P9-04 on) before merging. The same rule holds for `art/scenes/campus.json` and the generated `{static}/maps/campus.json` (re-run `build_manifest.py` after the rebase).
- **Every admin mutation is audited** (§19.4, Req 13.6). Each admin route that changes data (user updates, deletions, grants, renames, content and shop CRUD, community decisions, unpublishing and promotions, report resolutions, blog CRUD, the presenter switch) calls P2-13's `AuditService.record` inside its own transaction, and the task's IT asserts one `audit_entries` row with the right `AuditAction` and target for each mutation the task adds.
- **Rate limits in ITs.** The per-route limits keep their §6.6 values in the `test` profile, and Spring caches one context for every IT class with the same configuration, so the buckets of P2-06's `LoginThrottle` and P2-07's `RateLimiter` are shared across IT classes; MockMvc sends every request from `127.0.0.1`, and Bucket4j refills by wall-clock time, not `GameClock`. So: `{test}/support/ClientIps.java` (P2-07) gives a MockMvc `RequestPostProcessor` that sets a fresh remote address for each test method (for example `10.<n>.<n>.<n>` from an `AtomicInteger`), and every IT request to a route with a per-IP rule (registration, login, reset request, sample answers) uses it. A test that checks a limit sends all its requests from one address of its own. `{test}/support/TestAccounts.java` (P2-05) creates users and profiles through `RegistrationService` and `UserRepository`, not over HTTP, and logs them in through `LoginService.establishSession` or a token from `AccessTokenService`. Only `RegistrationIT`, `SessionFlowIT` (and their repeat classes, P2-06) and the Bruno collection register and log in over HTTP. Per-player limits (answers, purchases, community writes, mentor) are met by using a fresh player for each test.
- **Request validation tests** (§24.1, §7.3). A task that adds a request record names the record and its test in Files and writes `{test}/<package>/dto/<Record>ValidationTest.java`: a table-driven `@ParameterizedTest` that runs the record through a Jakarta `Validator` (and, for rules checked in the service, through that check) with one valid and one invalid value at each §7.3 limit of the record's row. A task that adds a query- or path-parameter rule of §7.3 (paging, filters, the audit date range, path ids, `{slot}`, `{username}`) puts the same table in its controller IT, run by `./mvnw verify`: one valid and one invalid value at each limit, the invalid one answered `400 VALIDATION_FAILED` (a malformed `{username}` answers `404`, §7.3). Each such task's done-criterion names its `<Record>ValidationTest` classes, which pass under `./mvnw test`, and the controller IT that checks the query and path rules it adds, with those rules listed. A numeric path id counts as a rule on every handler that declares it, also when an earlier task tested the same name on another route. A record keeps its test in the task that created it (the content records in P3-02, `CommunitySubmissionRequest` in P6-01); a later task that only reuses the record says so. P10-02's `RequestValidationCoverageTest` fails when a `@RequestBody` record has no `*ValidationTest`.
- **Single-seat resources.** Two things exist once per machine, whatever the worktree: the **Compose demo** (§21.2 fixes the project name `destiny`, the published ports `127.0.0.1:8080` and `127.0.0.1:8025`, the named volumes, and the app's in-memory rate-limit buckets) and the **Blender MCP session** (A-06, D28: one interactive Blender instance on one localhost port). Tasks build and run `./mvnw verify` in parallel, but only one task at a time holds each resource. The demo holder runs `docker compose down` (or `docker compose down -v` after a schema fix or a seeder change) and then `docker compose up --build` from its own worktree, runs its checklist or Bruno check, and releases the demo; the board has one "demo in use" item whose assignee is the holder. Only one task at a time models through the MCP session; headless renders through `blender --background` may run in parallel. The tasks that need a resource carry the board label `demo` or `blender-mcp`, and every phase map with such tasks says that, inside one slot, they take the resource one at a time while their code work still runs in parallel.
- **No secrets in the repository** (17.3), loopback-only binds (§6.1), and no inline scripts or styles (CSP, §6.7) in every task.
- **Kenney downloads** (D205): only the one pack ZIP a task needs, from that pack's own download link, one at a time; never crawl, never use for training. A refused download is not worked around: the task stops and raises A-07.

## Learn tasks (D203)

Every task labelled `feature` (application code, and the art tasks that write tool code) has a learn task directly after it, `<id>-L`; so do the build, configuration and test tasks whose code the author must be able to explain in the presentation (P1-01, P1-02, P1-05, P1-07, P1-08, P3-09, P9-04). The building agent writes **`docs/learn/<task-id>.md`** (for example `docs/learn/P2-04.md`) from the template in `docs/learn/TEMPLATE.md` (P0-01):

1. **What the code does**: the classes and routes, in the order a request or job passes through them.
2. **Why it is done this way**: the design section and decisions behind each choice, and the alternative that was rejected.
3. **What breaks if it changes**: each fragile point, with the test that would catch the break.
4. **Explain-it drills**, java-dojo style (recall first): 5–8 questions, each with its model answer hidden in a `<details><summary>Model answer</summary>…</details>` block so the author answers from memory first. At least one "explain this code out loud" drill on a real snippet, one "write it from memory" drill, and one "what happens if …" drill. The drill focus listed in each learn task below is the minimum.
5. **Sign-off**: date, the drills the author got right first time, the ones repeated, and a two-sentence summary in the author's own words.

Walkthrough and drills live in the same file (Questions for the author, entry 4). `docs/learn/README.md` indexes every learn file with its status (`walkthrough written`, `drills done`, `signed off`). **Done when:** the author has answered the drills in a session with an agent, the agent has checked the answers against the model answers and walked through any wrong ones, and the author's sign-off is committed. Only the author can close a learn task.

## Board (GitHub Projects, created by the author in A-04; D8)

- **Milestones**: one per phase, P0 to P10.
- **Items**: one item per task id; the `Subtasks` checklists become sub-issues or task lists; learn tasks are their own items linked to their feature task.
- **Conditional tasks** (A-07, A-08, A-12, A-17) are added to the board only when raised. If they were added in A-04, they are closed as "not needed" once their condition is ruled out, so P10-17's "every board item closed" can hold.
- **Labels and colours**:

| Label | Colour | Meaning |
|---|---|---|
| `feature` | `#1f6feb` blue | application or tool code |
| `learn` | `#8250df` purple | D203 learn task |
| `author` | `#d4a72c` amber | only the author can do it |
| `art` | `#bf3989` pink | art and sound pipeline |
| `content` | `#0e8a16` green | seed content and its conversion |
| `test` | `#1a7f37` dark green | test-only work (Bruno, completeness checks) |
| `docs` | `#6e7781` grey | README, diagrams, presentation, checklists |
| `chore` | `#57606a` slate | build, CI, Docker |
| `solo` | `#cf222e` red | writes a shared file (build file, configuration, migrations, security rules, shared layout or modules): no other task that touches those files runs at the same time |
| `blocked` | `#000000` black | waiting on an author task |
| `Q1` … `Q34` | `#fbca04` yellow | follows the proposed answer of that open question |
| `demo` | `#c5def5` pale blue | its done-criterion uses the Compose demo, a single-seat resource (process rule "Single-seat resources") |
| `blender-mcp` | `#953800` brown | models through the Blender MCP session, a single-seat resource (process rule "Single-seat resources") |
| `name` | `#fb8500` orange | uses the product name "Destiny" in user-visible text or in a code name; changes if A-18 renames the product (Questions for the author, entry 13) |
| `area:foundation`, `area:security`, `area:content`, `area:learning`, `area:progression`, `area:economy`, `area:alchemy`, `area:leaderboard`, `area:community`, `area:ai`, `area:blog-seo`, `area:admin`, `area:privacy`, `area:frontend`, `area:art`, `area:delivery` | teal shades `#006b75` → `#0bd8b6` | feature area, matching the packages of design §3.2 |

## Done before this plan

These are finished and approved; they are listed so the traceability check can cite them.

- [x] **C-01** `docs/syllabus.md` outline (3 chapters, 17 lessons plus 3 Performance Reviews) approved by the author (D139, D209). Req: 4.7.
- [x] **C-02** The 140 v1 challenges drafted by agents in original wording, flagged where they go beyond the notes, with one workplace scenario per lesson tied to the story and given its continuity review, and reviewed by the author (D140, D177, D178, D184; `docs/challenges/chapter-1.md` … `chapter-3.md`). Req: 4.8, 4.9, 4.10, 11.6.
- [x] **C-03** `docs/story.md` (company, department, four characters, intro and 13 beats, tone, second person) approved (D43, D71, D127–D129, D186–D200, D209), and the three course references in concept texts reworded (D214). Req: 11.2, 11.3, 11.8, 11.9, 11.10.
- [x] **C-04** The enhancement-roll prototype built and approved by hand by the author (D95, D201, D213; `prototypes/enhancement-roll/`). Req: 28.10, 28.12.
- [x] **C-05** The three seed blog posts drafted (D123; `docs/blog/*.md`, still `status: draft` until A-11). Req: 15.11. `name` (the "meet Destiny" post and its slug `learn-java-free-meet-destiny`).

## Author tasks (index)

Only the author can do these. Each one appears again in full at the point where it blocks work; the board shows them with the `author` label and, while they hold something up, the `blocked` label on the waiting task.

| Task | What | Placed in | Blocks |
|---|---|---|---|
| A-01 | Confirm the instructor's policy on AI-generated code (D203) | Phase 0 | all of Phase 1 |
| A-02 | Submit the UML class diagram to the tutor as a repository attachment and get his check (D229) | Phase 0 | all of Phase 1 |
| A-03 | Answer the open questions Q1–Q13, Q15–Q18, Q20–Q34 — **done**: all answered as proposed (D215–D228) | Phase 0 | — |
| A-04 | Create the GitHub repository and the Projects board (D8) | Phase 0 | A-02, P1-01, P1-07 |
| A-05 | Install Blender 4.5 LTS | Phase 9 | P9-02 (the rig pilot) |
| A-06 | Install the MCP for Blender add-on (D28) | Phase 9 | P9-03b, P9-06 to P9-08, P9-10 |
| A-07 | Fetch a Kenney ZIP by hand when a download is refused (D205) | Phase 9 | the art task that raised it |
| A-08 | Decide on the walk cycle if Mini Characters has none (D206) | Phase 9 | P9-09 |
| A-09 | Judge the Ruth portrait pilot (D207) — **done**: approved with the glasses low on the nose (D221) | Phase 9 | P9-13, P9-14 |
| A-10 | Tune the roll and send the tuning JSON (D213) | any time from now, on `prototypes/enhancement-roll/`; listed after P8-11 | P8-21, and through it P8-12a, P8-12b and P8-13 (Req 28.10: tuned before the rest of the alchemy UI) |
| A-11 | Approve and date the three blog posts (D210) | Phase 3 | P3-10, then P10-01b |
| A-12 | Run the AI latency check on demo-class hardware, if this machine is not one | Phase 6 | P6-11 |
| A-13 | Trademark checks of the company and payment-provider names (D186, D198) | Phase 0 (before A-18, so a rename touches as little as possible) | A-18 (for answer (a) or (b)), A-14 |
| A-14 | Make the repository public and submit the deliverables | Phase 10 | A-16 |
| A-15 | Write the "About me" slides and rehearse | Phase 10 | A-16 |
| A-16 | Present and demo | Phase 10 | — |
| A-17 | (only if both `qwen3:4b` and `qwen3:1.7b` miss the latency criterion) Decide whether the 60 s read timeout or the 400-token budget changes (§17.4) | Phase 6 | the merge of P6-09, P6-10 and P6-11 |
| A-18 | Decide the scope of the "Marrowby & Teale" rename (`DECISIONS.md` "Open"; Questions for the author, entry 13) and, if there is one, revise requirements and design first | Phase 0 | A-04, P1-01 |

The learn tasks (`<id>-L`) are also the author's: only he can sign them off.

## Phase 0 — Before code

- [ ] **A-01** Confirm the instructor's policy on AI-generated code (D203, design §24.6). `author` · **Blocks:** every P1 task.
- [x] **A-03** Answer the open questions of design §27 one at a time (Q1–Q13, Q15–Q18, Q20–Q34). **Done:** every one answered as proposed: Q2 (D215), Q3 (D216), Q22 (D217), Q23 (D218), Q4 (D219), Q5 (D220), Q10 (D222), Q11 (D223), Q21 (D224), Q16 (D225), Q24 (D226), and Q1, Q6–Q9, Q12, Q13, Q15, Q17, Q18, Q20, Q25–Q34 (D228). If the author later reverses one: record the decision in `DECISIONS.md`, revise the design, then revise only the tasks with that Q tag before they start. `author`
- [ ] **A-13** Trademark checks of "Marrowby & Teale" and "TallyBird" (D186, D198), done in Phase 0, before A-18, so that a negative result changes the name before it becomes the product, package and repository name, and before the seed JSON and the blog posts are built on it; D186 and D198 require it before A-14 at the latest. `author` · **Blocks:** A-18 (when its answer is (a) or (b)), A-14 (the repository goes public only after it).
- [ ] **A-18** Decide the scope of the "Marrowby & Teale" rename (`DECISIONS.md` "Open" table; Questions for the author, entry 13): (a) user-visible text only, (b) user-visible text and code names, or (c) no rename. Record the answer in `DECISIONS.md`. For (a) or (b), requirements and design are revised before any task with the `name` label starts, and then only the `name`-labelled tasks are revised (for (b), every `{main}` and `{test}` path also follows the new package). A-13's trademark check then also covers the name as the product's name. `author` · **Depends on:** A-13 when the answer is (a) or (b), because the product would take the checked name · **Blocks:** A-04 (the repository name) and P1-01 (the package, the artifact and the configuration keys).

### P0-01 Diagrams for the tutor's check, learn-file template and checklist folder
`docs` `area:delivery`
- **Req:** —
- **Design:** §4.1, §4.2, §5, §24.6
- **Depends on:** —
- **Files:** `docs/diagrams/class-diagram.md` (the five Mermaid views of §4.2, verbatim, with the §4.3 inheritance justification and the §4.4 direction rule as text), `docs/diagrams/use-case-diagram.md` (§5 with its legend), `docs/learn/README.md`, `docs/learn/TEMPLATE.md`, `docs/checklists/README.md`
- **Subtasks:**
  - [ ] Copy the five class-diagram views and the use-case diagram unchanged; check they render in a Mermaid previewer.
  - [ ] Write the learn template (the five sections above) and the empty index.
  - [ ] Write the checklist index naming the per-page checklists of §24.5 that the frontend tasks will add.
- **Done when:** both diagram files render without a Mermaid error in VS Code's Markdown preview and on mermaid.live, and their code blocks are identical to design §4.2 and §5 (checked with `git diff --no-index` against blocks extracted from `design.md`).

- [ ] **A-04** Create the GitHub repository (private, name chosen then, not `destiny`, D8, and following A-18) and the GitHub Projects board from the "Board" section: milestones, labels with colours, one item per task, subtasks. Push `main` with the planning history. `author` `name` · **Depends on:** A-01, A-18 · **Blocks:** A-02 (the diagram is submitted in the repository, D229), P1-01 (the brief wants the tasks on the board before building starts) and P1-07 (the CI badge needs the repository). Timing: Questions for the author, entry 2.
- [ ] **A-02** Submit the UML class diagram (`docs/diagrams/class-diagram.md`, from P0-01) to the tutor as an attachment in the repository, and get his check (D229; brief, "Prerequisites"; project constraint 6; no separate presentation of the idea is needed). Before submitting, add the tutor to the private repository as a read-only collaborator (or share the file in another way he accepts). `author` · **Depends on:** P0-01, A-04 · **Blocks:** every P1 task (Questions for the author, entry 9).

### Phase 0 parallelism map

| Slot | Runs alone | Can run together |
|---|---|---|
| 1 | — | P0-01 (no dependency), with the author's A-01 and A-13 beside it |
| 2 | — | A-18 (after A-13 when the answer is (a) or (b)), then A-04 (needs A-01 and A-18) |
| 3 | — | A-02 (needs P0-01 and A-04); Phase 1 starts after it |

P0-01 is the only agent task of Phase 0. The author's roll tuning, A-10 (listed after P8-11), needs no task and may be done any time from now on `prototypes/enhancement-roll/`; it must be in before P8-21.

## Phase 1 — Foundation

### P1-01 Maven project skeleton
`chore` `area:foundation` `solo` `name`
- **Req:** 17.3
- **Design:** §1, §2, §3.2
- **Depends on:** A-01, A-02, A-04, A-18
- **Files:** `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/wrapper/*`, `{main}/DestinyApplication.java`, `{test}/DestinyApplicationTest.java`, `LICENSE` (MIT, D89), `.gitignore` (the file on `main` already ignores `target/`, `.env`, `.agents/`, `.worktrees/` and IDE files; add only what the build adds, such as `.mvn/wrapper/maven-wrapper.jar` if the wrapper downloads it; `art/vendor/` is already ignored by `art/.gitignore`), `CREDITS.md` (already on `main` since 7aa3631, with its "Kenney packs" table and "Drawn for Destiny" section; P1-01 adds an "Other sources" table header for the non-Kenney sources such as the word lists), `.editorconfig`, `.env.example` (every variable of §6.8, §17.4 and §21.3 with an empty value and a comment). P1-01 is the only task that adds `.gitignore` entries for the build and the "Other sources" table of `CREDITS.md`; every later task only appends rows.
- **Subtasks:**
  - [ ] `spring-boot-starter-parent` 4.2.0, Java 25; every starter of §2 (webmvc, thymeleaf, data-jpa, validation, security, security-oauth2-resource-server, session-jdbc, mail, actuator, flyway + `flyway-mysql`, MySQL Connector/J), test starters (webmvc-test, security-test, spring-boot-testcontainers, testcontainers-mysql, `org.testcontainers:testcontainers-ollama`, all with Boot-managed versions), Spring AI BOM 2.1.0 with the Ollama and OpenAI starters, Bucket4j `bucket4j_jdk17-core` 8.23.0, commonmark 0.33.0 with `commonmark-ext-gfm-tables`, OWASP Java HTML Sanitizer 20261110.1, Caffeine (Boot-managed), Awaitility (test scope). SnakeYAML is not declared: it is already on the classpath through `spring-boot-starter`.
  - [ ] Lombok on `maven-compiler-plugin` → `annotationProcessorPaths` with `${lombok.version}` (§2).
  - [ ] Surefire runs `*Test`, Failsafe runs `*IT` (`./mvnw verify`). The `ollama` tag of the optional real-model test of §24.2 (P6-11) is excluded through a property, because a parameter written literally in the POM's `<configuration>` is not overridden by a `-D` user property, and JUnit Platform lets an exclude beat an include on the same tag: `<properties>` holds `<it.excludedGroups>ollama</it.excludedGroups>`, Failsafe's configuration has `<excludedGroups>${it.excludedGroups}</excludedGroups>`, and a profile `<profile><id>ollama</id><properties><it.excludedGroups></it.excludedGroups><groups>ollama</groups></properties></profile>` clears the exclusion and runs only that tag (`-Pollama`).
  - [ ] Maven Wrapper 3.9.16.
  - [ ] A Maven profile `unused-check`, off by default, that runs `maven-pmd-plugin` (3.28.0, or a newer release whose PMD lists Java 25 as supported) `check` with `failOnViolation` and a committed ruleset `config/pmd-unused.xml` holding only `UnusedPrivateField`, `UnusedPrivateMethod`, `UnusedLocalVariable`, `UnusedFormalParameter` and `UnnecessaryImport`; any task can run it, and P10-17 requires it green. It stays out of the default build so a tool problem never blocks `./mvnw verify` (Questions for the author, entry 11).
- **Done when:** `./mvnw -Punused-check verify` passes, and a scratch unused private field added to `DestinyApplication` makes it fail (the field is removed again); `./mvnw -B verify` succeeds on a clean checkout with the single unit test `DestinyApplicationTest` (a plain test of the main class, no context) plus a placeholder `{test}/support/OllamaTagProbeIT.java` tagged `@Tag("ollama")` that always fails, and the Failsafe report shows that it did not run, while `./mvnw verify -Pollama -Dit.test=OllamaTagProbeIT -Dtest=none -Dsurefire.failIfNoSpecifiedTests=false` runs the probe and fails (the probe is deleted in the same task once both are checked); `./mvnw dependency:tree` lists every pinned version of §2 and `testcontainers-ollama`.
- [ ] **P1-01-L** (learn) Drill focus: what the Boot BOM decides and why four libraries are pinned; why Lombok needs `annotationProcessorPaths` in Boot 4; Surefire versus Failsafe; why the `ollama` exclusion is a property cleared by a profile and not a `-D` override.

### P1-02 Configuration files for every profile
`chore` `area:foundation` `solo` `Q4` `Q7` `Q18` `Q23` `Q26` `Q31` `Q32` `name`
- **Req:** 17.2, 17.3, 18.4, 32.1
- **Design:** §21.1, §6.1, §6.2, §6.3, §6.6, §6.8, §17.4, §22.2, §3.3, §7.2, §8.5, §11.2, §12.1
- **Depends on:** P1-01
- **Files:** `{res}/application.yml`, `{res}/application-local.yml`, `{res}/application-prod.yml`, `src/test/resources/application-test.yml`, `{test}/config/ConfigFilesTest.java`
- **Subtasks:**
  - [ ] `application.yml`: `server.address: ${DESTINY_BIND_ADDRESS:127.0.0.1}`, `spring.jpa.open-in-view: false`, `ddl-auto: validate`, `hibernate.jdbc.time_zone: UTC`, Spring Session (`timeout: 7d`, cookie `destiny_session`, `HttpOnly`, `SameSite=Lax`, `Max-Age` 30 days, cleanup cron hourly, `initialize-schema: never`), mail timeouts (`mail.smtp.*` and `mail.smtps.*`), actuator `health` only on `/health` with details and components `never`, `server.error.include-stacktrace/message: never`, whitelabel off, the Spring AI mapping of §17.4 (provider, timeouts, `max-attempts: 0`, `think: false`, `keep-alive: 30m`), and every `destiny.*` key of §21.1 with the values of §6.6 (rate limits), §10.1 (`scenario-tier-xp` 10 / 7 / 3), §10.6 (`trusted-at` 2, `wary-at` −2), §11.2 (economy, including the community solve's 3 Story Points, Q4), §12.1 and §22.2 (the 15-row alchemy table), §15.4 (royalty cap 10), §19.3 (`min-scored-attempts` 20), `destiny.auth.bcrypt-strength: 12` beside the other `destiny.auth.*` keys (§6.3; §21.1 names no key for it, so this plan names it, read by P2-04's `PasswordConfig`), `destiny.demo.*` both `false`.
  - [ ] `application-local.yml`: demo seed and presenter switch `true`, allowed origins, non-`Secure` cookie, Mailpit, `min-scored-attempts: 3`. `application-prod.yml`: `Secure` cookie, HSTS, `server.forward-headers-strategy: native` with the proxy allowlist. `application-test.yml`: `destiny.auth.bcrypt-strength: 4` (§21.1), AI provider `none`, and the generic "All other `/api/**`" ceiling of §6.6 (`destiny.rate-limits.api-default`) raised to 100 000 per minute, so ITs that send many requests from one address in one cached context (for example P10-02's matrix over every route and three roles) are not refused; P2-07's `ApiRateLimitFilterTest` sets its own value. The per-route limits keep their §6.6 values in `test`; ITs stay clear of each other's buckets by the process rule "Rate limits in ITs".
- **Done when:** `./mvnw test -Dtest=ConfigFilesTest` passes: it loads each YAML file with SnakeYAML and asserts that every key listed in §21.1 is present in `application.yml`, that each profile file sets only keys that `application.yml` defines (so a typo in a profile key fails), that `destiny.demo.seed` and `destiny.demo.presenter-switch.enabled` are `false` outside `application-local.yml`, that `server.address` defaults to `127.0.0.1`, that `destiny.auth.bcrypt-strength` is 12 in `application.yml` and 4 in `application-test.yml`, and that no value looks like a credential (no key ending in `password` or `secret` with a literal value).
- [ ] **P1-02-L** (learn) Drill focus: which profile changes what and why; why the bind address is one property; why a broken table must stop the start.

### P1-03 Clock, randomness, scheduling and startup tasks
`feature` `area:foundation`
- **Req:** 9.4, 20.11, 17.5
- **Design:** §3.3, §21.3
- **Depends on:** P1-01
- **Files:** `{main}/common/GameClock.java`, `{main}/common/RandomSource.java`, `{main}/common/SecureRandomSource.java`, `{main}/common/SchedulingConfig.java`, `{main}/common/startup/StartupTask.java`, `{main}/common/startup/StartupTasks.java`, `{test}/common/GameClockTest.java`, `{test}/common/SeededRandomSource.java`, `{test}/common/startup/StartupTasksTest.java`
- **Subtasks:**
  - [ ] `GameClock` with `now()` and `today()` in `Europe/Madrid`; a fixed-clock factory for tests.
  - [ ] `RandomSource` with one `SecureRandom`-backed implementation and a seeded test implementation. `SecureRandomSource` is a `@Component`. `EnhancementService` (P5-03) injects the concrete type `SecureRandomSource`, never the `RandomSource` interface; every other user (drops, shuffle seeds, tokens) injects `RandomSource`. A test replaces `RandomSource` only through a `@TestConfiguration` with a `@Primary RandomSource` bean returning `SeededRandomSource`, so the alchemy roll stays on `SecureRandom` in every profile (D36, §3.3).
  - [ ] `@EnableScheduling`; every cron in `Europe/Madrid`.
  - [ ] `StartupTasks` implements `SmartInitializingSingleton` and runs `StartupTask` beans in `@Order`, each through a `TransactionTemplate`; a failing task throws.
- **Done when:** `./mvnw test -Dtest='GameClockTest,StartupTasksTest'` passes: `today()` across both 2026 daylight-saving switch days and at 23:59/00:00 Madrid; tasks run in order and an exception propagates.
- [ ] **P1-03-L** (learn) Drill focus: why one clock; why `SmartInitializingSingleton` runs before the port opens; why alchemy must use `SecureRandom` in every profile.

### P1-04 Error catalogue, problem details and request filters
`feature` `area:foundation` `Q1` `name`
- **Req:** 18.1, 18.2
- **Design:** §7.1, §7.2, §6.9, §23, §3.3
- **Depends on:** P1-01
- **Files:** `{main}/common/error/ProblemCode.java` (every code of §23 with its status, plus `UNSUPPORTED_MEDIA_TYPE` → `415`, which §23 lacks; Questions for the author, entry 12), `{main}/common/error/DestinyException.java` and one subclass per family (`NotFoundException`, `ConflictException`, `RunExpiredException`, `InvalidResetTokenException`, `RateLimitedException`, `AiUnavailableException`, …), `{main}/common/error/ProblemDetailsAdvice.java`, `{main}/common/error/ProblemWriter.java` (writes an `application/problem+json` body with `code` and `requestId` straight to an `HttpServletResponse`, for refusals that happen in servlet filters before the `DispatcherServlet`, where `ProblemDetailsAdvice` never sees them), `{main}/common/RequestIdFilter.java`, `{main}/common/ContentLengthFilter.java`, `{main}/common/CommonFiltersConfig.java` (two `FilterRegistrationBean`s: `RequestIdFilter` at `Ordered.HIGHEST_PRECEDENCE`, `ContentLengthFilter` at `Ordered.HIGHEST_PRECEDENCE + 10`, so both run before Spring Session's `SessionRepositoryFilter.DEFAULT_ORDER` and before Spring Security, and every filter-level refusal already has a request id; neither class is a `@Component`, so it is not registered a second time at the lowest precedence), `{test}/common/error/ProblemDetailsAdviceTest.java`, `{test}/common/ContentLengthFilterTest.java`
- **Subtasks:**
  - [ ] RFC 9457 body with `code`, `errors[]` for `400`, `retryAfterSeconds` for `429`, `requestId` for `500` (no message, no stack trace).
  - [ ] Bean Validation and JSON parse failures map to `400 VALIDATION_FAILED`; unknown methods to `405`; a thrown `HttpMediaTypeNotSupportedException` to `415 UNSUPPORTED_MEDIA_TYPE` (Questions for the author, entry 12).
  - [ ] `ProblemWriter` builds the same body shape as `ProblemDetailsAdvice` (one shared builder, so the two cannot drift). Every filter-level refusal uses it: `ContentLengthFilter` here, and later `JsonContentTypeFilter` and `OriginCheckFilter` (P2-04) and the security entry point and access-denied handler (P2-03).
  - [ ] `ContentLengthFilter`: 64 KiB, or 1 MiB on `POST`/`PUT` under `/api/admin/**`, also for chunked bodies → `413 PAYLOAD_TOO_LARGE`, written through `ProblemWriter`.
  - [ ] `RequestIdFilter`: MDC and `X-Request-Id`.
- **Done when:** `./mvnw test -Dtest='ProblemDetailsAdviceTest,ContentLengthFilterTest'` passes (standalone MockMvc): one assertion per §23 code family on status and body shape; a 65 537-byte player body and a 1 048 577-byte admin body give `413`, and the `413` body has `code: PAYLOAD_TOO_LARGE`, a `requestId` and content type `application/problem+json`; a thrown `HttpMediaTypeNotSupportedException` gives a `415` body with `code: UNSUPPORTED_MEDIA_TYPE`; a `500` body has a `requestId` and no exception text.
- [ ] **P1-04-L** (learn) Drill focus: one error format for every failure; why a filter's refusal needs `ProblemWriter` and cannot rely on `@RestControllerAdvice`; which errors keep a write (`noRollbackFor`); why the size limit is measured in bytes; why the request-id filter must run before Spring Session and Spring Security.

### P1-05 Dockerfile and Compose demo stack
`chore` `area:foundation` `solo` `name` `demo`
- **Req:** 17.1, 17.2, 17.3, 2.14
- **Design:** §21.2, §6.1, §6.8, §3.1
- **Depends on:** P1-02
- **Files:** `Dockerfile`, `docker-compose.yml`, `.dockerignore`
- **Subtasks:**
  - [ ] Multi-stage `Dockerfile` (`maven:3.9-eclipse-temurin-25` → `eclipse-temurin:25-jre-noble`, non-root user, `-XX:MaxRAMPercentage=75`).
  - [ ] `docker-compose.yml` exactly as §21.2: `secrets-init`, `db` with `--log-bin-trust-function-creators=1`, `ollama`, `ollama-pull`, `mailpit`, `app`; only `127.0.0.1:8080` and `127.0.0.1:8025` published.
- **Done when:** `docker compose up --build -d` brings every service up (`docker compose ps` shows `db` healthy and `app` running), the app log shows the Spring Boot start line, `docker compose port db 3306` prints nothing, and `Test-NetConnection 127.0.0.1 -Port 8025` succeeds.
- [ ] **P1-05-L** (learn) Drill focus: why the database password lives in a volume; what each published port exposes and why only loopback; how `configtree` reads a secret.

### P1-06 Flyway schema V1–V9 and the Testcontainers base
`feature` `area:foundation` `solo` `Q9` `Q23` `Q28` `name` `demo`
- **Req:** 13.6, 19.9, 23.5, 6.10, 4.1
- **Design:** §4.5, §4.7, §4.3, §4.4, §4.6
- **Depends on:** P1-02, P1-05
- **Files:** `{res}/db/migration/V1__accounts.sql` (users, `SPRING_SESSION` and `SPRING_SESSION_ATTRIBUTES` copied from `spring-session-jdbc` 4.2.0 `schema-mysql.sql`, `one_time_tokens` from `spring-security-core` 7.2.0 with `VARCHAR` and the `username` index, player_profiles, daily_activities, notifications), `V2__content.sql` (chapters, lessons, challenges with per-type `CHECK`s including scenario difficulty 1, the six challenge collection tables, story_beats with `beat_trigger` and its `CHECK`s, story_beat_lines), `V3__learning.sql` (runs, run_items, attempts, lesson_progress, chapter_progress, review_pool_entries, challenge_reports, seen_story_beats), `V4__rewards.sql` (rewards, badges, titles, desk_items, milestones, player_milestones, player_badges, player_titles, owned_desk_items, the `equipped_title_id` FK), `V5__economy_alchemy.sql` (shop_offers, purchases, enhancement_attempts), `V6__leaderboards.sql` (announcements, weekly_awards), `V7__community.sql` (community_challenges, community_submissions, community_votes, community_solves, community_royalty_counters, the `promoted_from_community_challenge_id` FK), `V8__blog_mentor_audit.sql` (blog_posts, blog_post_tags, mentor_conversations, mentor_messages, audit_entries), `V9__audit_triggers.sql`; `{test}/support/MySqlContainerSupport.java` (`mysql:9.7`, `--log-bin-trust-function-creators=1`, Flyway as a non-root user), `{test}/schema/SchemaMigrationIT.java`
- **Subtasks:**
  - [ ] Every table, unique key, index, `CHECK` and `ON DELETE SET NULL` of §4.5; `DATETIME(6)` for instants, `DATE` for game days, `BINARY(16)` subject keys; `audit_entries` with the actor username snapshot column and player targets by id only (Q9); `daily_activities.reduced_rate_xp` (Q23); `promoted_from_community_challenge_id` and no attribution text column, the line being rendered when read (Q28).
  - [ ] Audit triggers rejecting `UPDATE` and `DELETE` on `audit_entries`.
  - [ ] Later mismatches found by entity tasks follow the "Schema fixes" process rule (Questions for the author, entry 8).
  - [ ] Testcontainers base with the same server flag and a non-root migration user, as in Compose.
- **Done when:** `./mvnw verify -Dit.test=SchemaMigrationIT` passes (all nine migrations apply as the non-root user; an `UPDATE` and a `DELETE` on `audit_entries` fail with the trigger's error; a negative wallet value and a scenario of difficulty 2 violate their `CHECK`s), and in Compose (`docker compose up --build`) the app log shows Flyway applying V1–V9 as user `destiny`, which is the done-criterion §4.7 sets for the first migration task.
- [ ] **P1-06-L** (learn) Drill focus: why triggers need `log_bin_trust_function_creators`; `SINGLE_TABLE` `CHECK`s per discriminator; why deleted players' rows are anonymised by `ON DELETE SET NULL`.

### P1-07 Continuous integration workflow
`chore` `area:foundation`
- **Req:** 18.6
- **Design:** §21.2 ("tests run in CI and locally")
- **Depends on:** P1-06, A-04
- **Files:** `.github/workflows/build.yml`
- **Subtasks:**
  - [ ] Ubuntu runner, Temurin 25, Maven cache, `./mvnw -B verify` on every push and pull request (Docker is available on GitHub-hosted runners for Testcontainers).
- **Done when:** the workflow runs green on the author's first push of a branch (A-04), and its status badge URL is noted for P10-13. (GitHub Actions and the repository timing follow Questions for the author, entries 6 and 2.)
- [ ] **P1-07-L** (learn) Drill focus: what CI proves that a local build does not; why the image build skips tests.

### P1-08 Balance script
`content` `area:economy` `Q18` `Q22` `Q23` `Q26` `Q30` `Q32`
- **Req:** 7.8, 19.12, 20.17
- **Design:** §22.1, §22.2, §22.3, §22.4
- **Depends on:** A-01, A-02, P1-01 (the repository and board exist; A-01 and A-02 block every P1 task)
- **Files:** `docs/balance/balance.py`, `docs/balance/README.md` (how to run it, the targets, the last output)
- **Subtasks:**
  - [ ] Copy the §22.4 script unchanged; record its output in `docs/balance/README.md`.
- **Done when:** `python docs/balance/balance.py` (Python 3.10+) prints the §22.3 results (mean 4 028 XP → level 14; 3.2 attempts at `+5` per lesson; 0.93 steady weeks per duck; 10.5% at `+10` after a month; 0 of 10 000 at `+15`).
- [ ] **P1-08-L** (learn) Drill focus: how the level curve `(n + 9)²` lands v1 at level 14; what the repeat rule and the 200 XP cap change; why `+15` stays near-mythical.

### Phase 1 parallelism map

| Slot | Runs alone | Can run together (disjoint files) |
|---|---|---|
| 1 | P1-01 (`pom.xml`, `.gitignore`, `CREDITS.md`) | — |
| 2 | — | P1-02 (the only task writing YAML), P1-03, P1-04, P1-08 |
| 3 | P1-05 (Compose) | — |
| 4 | P1-06 (migrations) | — |
| 5 | — | P1-07, and the first Phase 2 and Phase 9 tasks |

P1-05 and P1-06 carry the `demo` label; they already run alone, and no task of another phase may hold the Compose demo while they do (process rule "Single-seat resources").

## Phase 2 — Accounts and security

### P2-01 Account entities and repositories
`feature` `area:security` `Q23`
- **Req:** 3.1, 2.6, 2.16, 30.1
- **Design:** §4.2 (view A), §4.4, §4.5, §3.3
- **Depends on:** P1-06
- **Files:** `{main}/account/User.java`, `{main}/account/Role.java`, `{main}/account/UserRepository.java`, `{main}/player/PlayerProfile.java`, `{main}/player/Wallet.java`, `{main}/player/Reputation.java`, `{main}/player/CharacterSprite.java`, `{main}/player/Placement.java`, `{main}/player/OnboardingStep.java`, `{main}/progression/DailyGoal.java`, `{main}/progression/DailyActivity.java`, `{main}/progression/DailyActivityRepository.java`, `{main}/player/PlayerProfileRepository.java`, `{test}/account/AccountMappingIT.java`
- **Subtasks:**
  - [ ] Lombok `@Getter` and protected no-args constructor only; `@MapsId` shared key; every association `LAZY`.
  - [ ] Lock finders: `findByIdForUpdate` (`PESSIMISTIC_WRITE`) on profile and user; scalar id queries for "read before lock".
  - [ ] `usernameKey` lower-cased; email trimmed and lower-cased.
  - [ ] `DailyActivity` carries `reducedRateXp`, the day's reduced-rate XP counted against the 200 XP cap (Q23).
- **Done when:** `./mvnw verify -Dit.test=AccountMappingIT` passes: the context starts with `ddl-auto=validate`, a user and profile round-trip, and the locking finder issues `FOR UPDATE` (statement inspector).
- [ ] **P2-01-L** (learn) Drill focus: why `User` and `PlayerProfile` are split instead of `Player`/`Admin` subclasses; `@MapsId`; why every update starts from a row loaded under the lock.

### P2-02 Username and password policies
`feature` `area:security` `name`
- **Req:** 2.2, 2.3, 2.18
- **Design:** §6.3, §7.3
- **Depends on:** P1-01
- **Files:** `{main}/account/policy/UsernamePolicy.java`, `{main}/account/policy/PasswordPolicy.java`, `{main}/account/policy/ReservedNames.java`, `{res}/security/common-passwords.txt` (SecLists 10 000 most common, MIT), `{res}/security/offensive-words.txt` (the LDNOOBW English list, CC BY 4.0), `{test}/account/policy/UsernamePolicyTest.java`, `{test}/account/policy/PasswordPolicyTest.java`; one row appended to `CREDITS.md` per list (the word-list source follows Questions for the author, entry 5)
- **Subtasks:**
  - [ ] Username: `^[A-Za-z0-9_]{3,20}$`, substitutions `0→o 1→i 3→e 4→a 5→s 7→t`, `_` removed, blocklist contains-check, reserved names of §6.3.
  - [ ] Password: 10–64 characters, ≤ 72 UTF-8 bytes, common-list check case-insensitive, no composition rules.
- **Done when:** `./mvnw test -Dtest='UsernamePolicyTest,PasswordPolicyTest'` passes, table-driven over each boundary (2/3/20/21 characters, a substituted blocklisted word, `moderat0r`, `former_player`, a 73-byte password of 3-byte characters, `Password12` in the common list).
- [ ] **P2-02-L** (learn) Drill focus: why no composition rules; why 72 bytes; how the substitution map catches `adm1n`.

### P2-03 Security filter chains, URL rules and route catalogues
`feature` `area:security` `solo` `Q25`
- **Req:** 3.2, 3.3, 3.4, 3.5, 3.6, 18.4, 18.7, 23.6, 6.8
- **Design:** §6.1, §6.2 (four chains), §6.5, §6.7, §8.5, §24.3
- **Depends on:** P2-01, P1-04
- **Files:** `{main}/security/SecurityConfig.java` (static, session, API and page chains with the full URL matrix of §6.5, `denyAll` fallback), `{main}/security/ProblemAuthenticationEntryPoint.java` and `{main}/security/ProblemAccessDeniedHandler.java` (both write their `401`/`403` bodies through P1-04's `ProblemWriter`), `{main}/security/PageLoginEntryPoint.java` (page chain: an anonymous request to `/play/**`, `/account/**`, `/leaderboards` or `/admin/**` → `302 /login?next=<path and query>`, §6.5), `{main}/security/PageAccessDeniedHandler.java` (page chain: an authenticated non-admin on `/admin/**` → `response.sendError(404)`, so the error dispatch renders P2-11's `error/404.html`), `{test}/security/TestShellController.java` (test-only `@Controller` mapped at `/play/test-shell` and `/admin/test-shell`, listed in `PageRouteCatalog` as test-only entries; the page shells of Phase 8 do not exist yet, and P10-02 keeps these entries), `{main}/security/SecurityHeaders.java` (CSP, `nosniff`, `X-Frame-Options`, `Referrer-Policy`, `Permissions-Policy`, HSTS in prod, `Cache-Control: no-store` on `/api/**`, §6.7), `{test}/security/RouteCatalog.java` (every API route of §7.4 with its role and a `localOnly` flag, true for the three `/api/admin/presenter/**` routes), `{test}/security/PageRouteCatalog.java` (every page of §8.1 with its access and the same `localOnly` flag, true for `/admin/alchemy/prototype`), `{test}/security/AuthorizationMatrixIT.java`, `{test}/security/StaticChainIT.java`
- **Subtasks:**
  - [ ] Static chain with `RequestAttributeSecurityContextRepository` and no session access; same headers as pages.
  - [ ] `/health` mapped to the actuator health endpoint, public, `{"status":"UP"}` only.
  - [ ] The matrix test runs every `RouteCatalog` entry that already has a handler mapping (later tasks add handlers, not catalogue lines; P10-02 removes this filter), as anonymous, PLAYER and ADMIN; a second test fails if a handler mapping is missing from the catalogue; the page test does the same with `PageRouteCatalog`.
  - [ ] P2-03 does not configure Bearer authentication. The API chain's `oauth2ResourceServer` (with the decoder, the resolver and the converter) and the session-chain filters are added to `SecurityConfig` by P2-04, so this task's context starts without a `JwtDecoder` bean. P2-03's ITs authenticate with spring-security-test's `user("p").roles("PLAYER")` and `user("a").roles("ADMIN")` request post-processors; P2-04 keeps them working once Bearer is wired.
- **Done when:** `./mvnw verify -Dit.test='AuthorizationMatrixIT,StaticChainIT'` passes: anonymous `GET /api/me` → `401` with `WWW-Authenticate: Bearer` and a `code: UNAUTHENTICATED` problem body written by the entry point; an unknown `/api/x` → `401` anonymous and `403` authenticated; `/health` → `200 {"status":"UP"}`; `GET /api/me` anonymous (`401`) carries `Cache-Control: no-store`, and the same request as a PLAYER carries it too (only the header is asserted, because the handler comes in P2-09); `/css/site.css` with a valid session cookie leaves `LAST_ACCESS_TIME` unchanged and carries the CSP; an unknown page path → `404`; anonymous `GET /play/test-shell` → `302` with `Location: /login?next=/play/test-shell`, and anonymous `GET /admin/test-shell` the same with its own path; a PLAYER on `/admin/test-shell` → `404`, an ADMIN → `200`.
- [ ] **P2-03-L** (learn) Drill focus: why four chains and what each one may read; why unmatched pages are `permitAll` but unmatched API routes are `denyAll`; how the catalogue test stops an unprotected new route; why a non-admin on `/admin/**` sees a 404 page rather than a 403.

### P2-04 Access tokens, sessions and their filters
`feature` `area:security` `solo` `Q7` `Q20` `Q25` `name`
- **Req:** 2.7, 2.11, 2.19, 3.2, 17.4
- **Design:** §6.2, §6.3 (hashing), §6.5, §6.7, §6.8, §3.3
- **Depends on:** P2-03
- **Files:** `{main}/security/DestinyPrincipal.java`, `{main}/security/JwtConfig.java` (`NimbusJwtEncoder`/`NimbusJwtDecoder.withSecretKey`, HS256, `DESTINY_JWT_SECRET` or a random key in `local`), `{main}/security/AccessTokenService.java`, `{main}/security/DestinyJwtAuthenticationConverter.java`, `{main}/security/AuthSnapshotCache.java`, `{main}/security/SessionPrincipalRefreshFilter.java`, `{main}/security/PathAwareBearerTokenResolver.java`, `{main}/security/JsonContentTypeFilter.java`, `{main}/security/OriginCheckFilter.java`, `{main}/security/PasswordChangeRequiredFilter.java`, `{main}/security/SessionConfig.java`, `{main}/security/PasswordConfig.java` (the application's only `PasswordEncoder` bean, `new BCryptPasswordEncoder(strength)` with the strength from `destiny.auth.bcrypt-strength`, §6.3; in its own file so `SecurityConfig.java` is not touched for it, and in this task because P2-05, P2-06, P2-08, P2-09, P2-10 and P2-14 all use it and P2-04 comes before all of them; no other task defines a `PasswordEncoder`), `{main}/security/SecurityConfig.java` (P2-03's file; this task adds to the API chain the JWT resource server with `JwtConfig`'s decoder, `PathAwareBearerTokenResolver` and `DestinyJwtAuthenticationConverter`, then `PasswordChangeRequiredFilter` after the Bearer filter; adds to the session chain `JsonContentTypeFilter`, `OriginCheckFilter` and `SessionPrincipalRefreshFilter`, in that order; and adds `SessionPrincipalRefreshFilter` to the page chain too, right after the `SecurityContext` is loaded from the session, §6.2 and §6.5), `{test}/security/TokenAndSessionIT.java`, `{res}/application.yml` (only if the property-name check below finds a different name)
- **Subtasks:**
  - [ ] Check against the Spring Security 7.2 and Spring Session 4.2 jars: the builder names, `InvalidBearerTokenException`, `FindByIndexNameSessionRepository.findByPrincipalName`, and the `spring.session.jdbc.initialize-schema` property name (§4.7, §26.4); record what was read in the commit message, and correct `application.yml` if the name differs.
  - [ ] P2-03's ITs (`AuthorizationMatrixIT`, `StaticChainIT`) still pass with the Bearer wiring in place.
  - [ ] Claims `iss`, `sub`, `sid`, `iat`, `exp` (15 min), 30 s skew, no role claim; snapshot cache 10 000 entries / 30 s; eviction API used by every revocation.
  - [ ] 30-day absolute cap from `getCreationTime()` (Q7); origin allowlist from `destiny.allowed-origins`.
  - [ ] `JsonContentTypeFilter` on the session chain, before `OriginCheckFilter`: a session-chain `POST` without `Content-Type: application/json` is refused with `415 UNSUPPORTED_MEDIA_TYPE`, written through `ProblemWriter` (§6.7 CSRF; Questions for the author, entry 12). This also covers the bodyless refresh `POST /api/sessions/current/access-tokens`, so every client sends the header there too (P2-06, P2-12, P10-03). A filter is used so that one rule applies to every session-chain `POST`, before the origin check, whatever each handler declares. `OriginCheckFilter` writes its `403 ORIGIN_REJECTED` through `ProblemWriter` as well.
- **Done when:** `./mvnw verify -Dit.test=TokenAndSessionIT` passes: the context's `PasswordEncoder` is a `BCryptPasswordEncoder` whose `encode` output starts with `$2a$04$` under the `test` profile (§6.3, §21.1); a refresh `POST` with `Content-Type: text/plain`, or with no `Content-Type`, a valid cookie and a matching `Origin` is refused with `415` and `code: UNSUPPORTED_MEDIA_TYPE` and issues no token, while the same request with `Content-Type: application/json` and no body issues one; a Bearer request reaches a test controller with a non-null `@AuthenticationPrincipal DestinyPrincipal` and the current role as authority; a disabled user's token fails on the next request; an expired Bearer header on `/api/public/**` is ignored; a session-chain call with neither `Origin` nor `Referer`, or with a foreign `Origin`, → `403 ORIGIN_REJECTED`, a call with no `Origin` but a `Referer` on an allowed origin is accepted, and each origin of `destiny.allowed-origins` in `local` (`http://localhost:8080`, `http://127.0.0.1:8080`) is accepted (§6.7, §24.3); a session idle 7 days or created 30 days ago (fixed clock) is refused; a `mustChangePassword` user gets `403 PASSWORD_CHANGE_REQUIRED` except on `GET /api/me` and `PUT /api/me/password` (the two exempt routes have no handler yet, so the test asserts they are not refused with `PASSWORD_CHANGE_REQUIRED`; P2-09's `AccountSettingsIT` checks the forced-change admin reaching both); on the page chain, a session whose user was disabled after login gets `302 /login?next=/play/test-shell` on `/play/test-shell` (P2-03's test shell) and its `SPRING_SESSION` row is gone, and an admin demoted to PLAYER after login (snapshot evicted) gets `404` on `/admin/test-shell` with the same session.
- [ ] **P2-04-L** (learn) Drill focus: why a 15-minute JWT plus a Spring Session login; what `sid` carries and why not the session id; how a demotion applies on the next request without a role claim; the three CSRF layers of the session chain and why a cross-site form cannot pass the `Content-Type` one.

### P2-05 Registration
`feature` `area:security` `Q13` `name`
- **Req:** 2.1, 2.2, 2.4, 2.5, 2.6, 2.10, 2.15, 2.17, 3.5, 19.10, 19.11
- **Design:** §6.3, §7.3, §7.4 (RegistrationController), §6.2 (login step 4), §6.6, §10.7 (registration defaults)
- **Depends on:** P2-02, P2-04, P2-07
- **Files:** `{main}/account/RegistrationController.java`, `{main}/account/RegistrationService.java`, `{main}/account/dto/RegistrationRequest.java`, `{main}/account/dto/SessionResponse.java` (`{accessToken, expiresAt, me}`, §7.4), `{main}/account/dto/MeResponse.java` (created here with the account fields: id, username, email, role, `mustChangePassword`; P2-09 and P4-17 extend it), `{main}/account/LoginService.java` (`establishSession`: `ChangeSessionIdAuthenticationStrategy`, `HttpSessionSecurityContextRepository`, the `destiny.handle` attribute; it exposes the constant `HANDLE_ATTRIBUTE = "destiny.handle"` and one public method, `sessionAttributes(User user)`, which returns the three attributes `establishSession` puts on a session, the security context under `HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY`, the user id under `FindByIndexNameSessionRepository.PRINCIPAL_NAME_INDEX_NAME` and a new random UUID under `destiny.handle`; `establishSession` takes the handle and the index attribute from it and `TestAccounts` sets all three, so the two cannot drift. It is public rather than package-private because `TestAccounts` is in `com.destiny.support`), `{test}/account/RegistrationIT.java`, `{test}/support/TestAccounts.java` (process rule "Rate limits in ITs"; it lives here rather than in P2-07 because it calls `RegistrationService` and `LoginService`, which this task creates. A `MockHttpSession` bypasses `SessionRepositoryFilter` and creates no `SPRING_SESSION` row, so `TestAccounts` creates the session through `FindByIndexNameSessionRepository.createSession()`, sets on it the same three attributes that `LoginService.establishSession` sets (the security context, the principal-name index attribute and `destiny.handle`, a random UUID; §6.2 step 5), saves it, and sends it as the `destiny_session` cookie holding the Base64 of the session id, as `DefaultCookieSerializer` writes it; the access token is minted with `AccessTokenService` for that session's `destiny.handle` (`sid = destiny.handle`, §6.2), never for the session id), `{test}/account/dto/RegistrationRequestValidationTest.java`
- **Subtasks:**
  - [ ] Role always `PLAYER` (no role field); profile with 100 Story Points, `dailyGoal = REGULAR`, `onboardingStep = PLACEMENT`, random 16-byte `subjectKey`; age and terms timestamps; the starter keyboard is added by P4-08.
  - [ ] `409 USERNAME_TAKEN` / `EMAIL_TAKEN`, `400` with every invalid field, registration rate limit 10 per IP per hour.
- **Done when:** `./mvnw verify -Dit.test=RegistrationIT` passes, every case sending from its own `ClientIps` address: `201` with `Location: /api/players/{username}`, a session cookie and an access token; the new profile holds 100 Story Points and no materials (19.10); the password stored only as a BCrypt hash; `409` for a taken email and for a username differing only in case; `400` listing every bad field; `400` without age or terms; a pre-existing session cookie is replaced (session fixation); the 11th registration from one IP in an hour → `429` (all 11 from one address used by no other test); a user made by `TestAccounts` can call `GET /api/me` with its token and with its session, and that token's `sid` claim equals the session's `destiny.handle` attribute, not its id. `RegistrationRequestValidationTest` passes under `./mvnw test`; the task adds no query or path rule (process rule "Request validation tests").
- [ ] **P2-05-L** (learn) Drill focus: why the role cannot come from the request; session fixation and `changeSessionId`; why registration reveals a taken email (Q13).

### P2-06 Login, refresh and logout
`feature` `area:security` `Q1` `Q17` `Q25`
- **Req:** 2.7, 2.8, 2.9, 2.11, 2.19, 12.5, 19.11
- **Design:** §6.2, §6.4, §7.4 (SessionController)
- **Depends on:** P2-05
- **Files:** `{main}/account/SessionController.java`, `{main}/account/AccountUserDetailsService.java` (loads the `User` by normalised email through `UserRepository`; its `UserDetails` reports `isEnabled()`, `isAccountNonLocked()`, `isAccountNonExpired()` and `isCredentialsNonExpired()` as `true` whatever the user's state, so `DaoAuthenticationProvider`'s pre-checks never answer before the password, §6.2 step 3), `{main}/account/LoginConfig.java` (the `AuthenticationManager` bean: `new ProviderManager(provider)` with `provider = new DaoAuthenticationProvider(accountUserDetailsService)` and `provider.setPasswordEncoder(passwordEncoder)` from P2-04's `PasswordConfig`, signatures checked in `spring-security-core-7.2.0.jar`; outside `SecurityConfig.java`), `{main}/account/LoginService.java` (P2-05's file; this task adds `login(email, password, request, response)`: `authenticate`, then the `enabled` check, then `establishSession`, §6.2 steps 2–4), `{main}/account/LoginThrottle.java`, `{main}/account/dto/LoginRequest.java`, `{main}/account/dto/AccessTokenResponse.java`, `{test}/account/LoginThrottleTest.java`, `{test}/account/SessionFlowIT.java`, `{test}/account/RegistrationRepeatIT.java` and `{test}/account/SessionFlowRepeatIT.java` (empty subclasses of the two ITs, each with a comment naming the process rule "Rate limits in ITs"; Failsafe runs them in the same JVM and Spring context as the originals, so each flow runs twice against the same buckets on every build), `{test}/account/dto/LoginRequestValidationTest.java`
- **Subtasks:**
  - [ ] `POST /api/sessions` (`201`, no `Location`, Q1), refresh, `DELETE /api/sessions/current`, `DELETE /api/sessions` (all sessions, cache eviction).
  - [ ] Throttle: per email after 5 failures one attempt per 60 s for 15 min, Caffeine 100 000 entries; per IP 30 per 10 min; success clears it.
  - [ ] `SessionController` calls `LoginThrottle` first and then `LoginService.login`; no other class calls `AuthenticationManager`.
  - [ ] `ACCOUNT_DISABLED` only after a correct password; login awards nothing (19.11).
  - [ ] Every session-chain `POST` in `SessionFlowIT`, including the bodyless refresh, sends `Content-Type: application/json` and a matching `Origin` (P2-04's filters).
  - [ ] Every login in `SessionFlowIT` uses a fresh `ClientIps` address and a fresh email, except the throttle cases, which send from one address of their own.
- **Done when:** `./mvnw test -Dtest=LoginThrottleTest` and `./mvnw verify -Dit.test=SessionFlowIT` pass: wrong password and unknown email give the same `401 INVALID_CREDENTIALS`; a disabled account with the correct password → `401 ACCOUNT_DISABLED` and no session, and with a wrong password → `401 INVALID_CREDENTIALS` (2.11, §6.2); a refresh with a session idle 7 days or created 30 days ago (fixed clock), or after logout, → `401` with `code: SESSION_EXPIRED` and no token (the refresh handler is this task's, so the refusal code is checked here; P2-04 checks that the filters refuse those sessions); the sixth failure within the window → `429` with `Retry-After`; a `SPRING_SESSION` row has the user id as `PRINCIPAL_NAME`; an expired Bearer header plus a valid cookie on refresh → `200`; "log out everywhere" invalidates every session and their tokens; two sessions of one user are valid at once; a login sent with a pre-existing session cookie changes the session id, and the old id is refused afterwards (session fixation, §24.2). `RegistrationIT` and `SessionFlowIT` pass in either order and twice in one JVM run: `./mvnw verify -Dit.test='Registration*IT,SessionFlow*IT' -Dtest=none -Dsurefire.failIfNoSpecifiedTests=false` passes with `-Dfailsafe.runOrder=alphabetical` and again with `-Dfailsafe.runOrder=reversealphabetical` (each order runs every flow twice through the repeat classes). `LoginRequestValidationTest` passes under `./mvnw test`; the task adds no query or path rule (process rule "Request validation tests").
- [ ] **P2-06-L** (learn) Drill focus: throttle versus lockout (Q17); why the disabled message comes only after the password, and why the `UserDetails` therefore always reports itself enabled; why refresh is on the session chain.

### P2-07 Rate limiter
`feature` `area:security`
- **Req:** 24.8, 2.13
- **Design:** §6.6
- **Depends on:** P1-04, P2-03 (the security entry point whose `401` the full-context filter-order test checks)
- **Files:** `{main}/security/RateLimiter.java`, `{main}/security/RateLimitRule.java`, `{main}/security/RateLimitProperties.java`, `{main}/security/ClientIp.java`, `{main}/security/ApiRateLimitFilter.java` (registered with a `FilterRegistrationBean` on `/api/*`, so `SecurityConfig.java` is not touched), `{main}/security/ApiRateLimitConfig.java` (the registration bean), `{test}/security/RateLimiterTest.java`, `{test}/security/ApiRateLimitFilterTest.java`, `{test}/security/FilterOrderIT.java`, `{test}/support/ClientIps.java` (process rule "Rate limits in ITs"; its companion `TestAccounts` is written by P2-05, which creates the services it calls)
- **Subtasks:**
  - [ ] Bucket4j buckets in a Caffeine cache keyed `<rule>:<key>`, 1 h idle expiry, 100 000 entries; every rule of the §6.6 table as configuration; `RATE_LIMITED` with `Retry-After` and `retryAfterSeconds`.
  - [ ] `ApiRateLimitFilter` applies the "All other `/api/**`" rule (client IP, 300 per minute, `destiny.rate-limits.api-default`) to every `/api/**` request that no specific §6.6 rule covers; the covered-route patterns are a constant in `RateLimitProperties`, not configuration, because they follow the §6.6 table rather than an operator's choice, and their own limits are applied by the services that own them (P2-05, P2-06, P2-08, P4-12, P4-16, P4-19, P5-01, P5-03, P6-02, P6-04, P6-09, P7-04). A refusal is written through P1-04's `ProblemWriter`. `ApiRateLimitConfig` registers the filter with `setOrder(SecurityFilterProperties.DEFAULT_FILTER_ORDER - 1)` (`org.springframework.boot.security.autoconfigure.web.servlet.SecurityFilterProperties`, value `-100`; Boot 4.2's `SecurityProperties` has no such constant), so it runs after P1-04's `RequestIdFilter` and before Spring Security, and the ceiling also counts requests that security then refuses. The test profile raises the ceiling (P1-02).
  - [ ] Check the class name and value against `spring-boot-security-4.2.0.jar` (`javap`) and record what was read in the commit message.
- **Done when:** `./mvnw test -Dtest='RateLimiterTest,ApiRateLimitFilterTest'` passes: the 31st answer in a minute is refused with the right retry time, buckets of different keys are independent, an evicted key starts full; with the ceiling at 300, the 301st request in a minute from one IP to an uncovered route (for example `GET /api/me/roadmap`) gets `429` with `code: RATE_LIMITED`, `Retry-After` and content type `application/problem+json`, a request from another IP still passes, requests to a covered route (`POST /api/me/runs/{id}/answers`) are not counted against the ceiling, and anonymous requests that a later filter answers with `401` (a stub filter chain standing in for Spring Security) count toward it; and `./mvnw verify -Dit.test=FilterOrderIT` passes through the full context (`@SpringBootTest` with MockMvc built from the context's filters, a `@TestPropertySource` setting `destiny.rate-limits.api-default` to 300): an anonymous `GET /api/me` (`401`) and the 301st uncovered request from one `ClientIps` address (`429`) each carry an `X-Request-Id` header equal to the body's `requestId`, and an oversized player body (`413`) does too.
- [ ] **P2-07-L** (learn) Drill focus: token buckets; why the cache is bounded; why `getRemoteAddr()` and not `X-Forwarded-For` locally; why the generic ceiling is a servlet filter that skips the routes with their own rule, and why the test profile raises it.

### P2-08 Password reset
`feature` `area:security` `Q1` `Q8` `Q20` `name`
- **Req:** 2.12, 2.13, 2.14, 31.3, 17.6
- **Design:** §6.3 (reset flow), §6.6, §3.3 ("Errors that keep a write")
- **Depends on:** P2-05, P2-07
- **Files:** `{main}/account/PasswordResetController.java`, `{main}/account/PasswordResetService.java`, `{main}/account/MailConfig.java` (`mailExecutor`: 2 threads, queue 100, prefix `mail-`), `{main}/account/OneTimeTokenConfig.java` (`JdbcOneTimeTokenService`, cleanup `0 30 * * * *`), `{tpl}/mail/password-reset.txt`, `{test}/account/PasswordResetIT.java`, `{test}/support/StubSmtpServer.java`, `{main}/account/dto/ResetEmailRequest.java`, `{main}/account/dto/ResetPasswordRequest.java`, `{test}/account/dto/ResetEmailRequestValidationTest.java`, `{test}/account/dto/ResetPasswordRequestValidationTest.java`
- **Subtasks:**
  - [ ] Request thread: IP limit, validation, normalise, hand to `mailExecutor`, `202` (also on `TaskRejectedException`).
  - [ ] Mail task: per-email limit 3 per hour, lookup, 30-minute token, link `{destiny.public-base-url}/reset-password?token=…`; nothing logged with the email or token.
  - [ ] Reset: policy and hash outside the transaction; `READ_COMMITTED` transaction locking profile then user, `consume`, `noRollbackFor = InvalidResetTokenException`; sets `mustChangePassword = false`, deletes other tokens and every session (a completed reset ends all sessions, Q8).
- **Done when:** `./mvnw verify -Dit.test=PasswordResetIT` passes every reset case of §24.2, with accounts made by `TestAccounts`, each request from a fresh `ClientIps` address, and the new password checked with `PasswordEncoder.matches` rather than by logging in (process rule "Rate limits in ITs"): registered and unregistered emails answer `202` within 1 s with identical bodies while the stub SMTP server delays its greeting 5 s, and the registered one's email arrives; a never-answering stub frees both mail threads after the lowered timeout; a token works once; an expired one → `400 INVALID_RESET_TOKEN`; a weak password leaves the token usable; a reset for an account disabled after sending uses the token up; the rate limits of §6.6 (Req 2.13), each case on addresses of its own: the 11th reset request from one `ClientIps` address within an hour → `429 RATE_LIMITED`, and the 4th request for one registered email within an hour (each from a fresh address) answers `202` while the stub SMTP server receives exactly 3 emails. `ResetEmailRequestValidationTest` and `ResetPasswordRequestValidationTest` pass under `./mvnw test`; the task adds no query or path rule (process rule "Request validation tests").
- [ ] **P2-08-L** (learn) Drill focus: how the response hides whether an email exists, in body and timing; why consume after the locks; what `noRollbackFor` keeps.

### P2-09 Account settings: me, email and password
`feature` `area:security` `Q8`
- **Req:** 12.5, 2.11, 17.6
- **Design:** §6.3 ("Email and password changes"), §6.2 (revocation table), §7.4 (AccountController), §3.3
- **Depends on:** P2-06
- **Files:** `{main}/account/AccountController.java` (`GET /api/me` account fields, `PUT /api/me/email`, `PUT /api/me/password`), `{main}/account/AccountService.java`, `{main}/account/dto/MeResponse.java` (extends P2-05's record with what `GET /api/me` needs before the player fields of P4-17), `{test}/account/AccountSettingsIT.java`, `{main}/account/dto/EmailChangeRequest.java`, `{main}/account/dto/PasswordChangeRequest.java`, `{test}/account/dto/EmailChangeRequestValidationTest.java`, `{test}/account/dto/PasswordChangeRequestValidationTest.java`
- **Subtasks:**
  - [ ] BCrypt check and hashing outside the transaction; `READ_COMMITTED` transaction locking profile then user; stale-hash check (`400 CURRENT_PASSWORD_INCORRECT`), disabled check (`401`).
  - [ ] Password change ends every other session (Q8) and clears `mustChangePassword`.
- **Done when:** `./mvnw verify -Dit.test=AccountSettingsIT` passes: `GET /api/me` as a player → `200` with `Cache-Control: no-store`; wrong current password → `400`; taken email → `409`; after a password change the other session's refresh → `401` and the current one still works; a forced-change admin can change the password and then reach other routes. `EmailChangeRequestValidationTest` and `PasswordChangeRequestValidationTest` pass under `./mvnw test`; the task adds no query or path rule (process rule "Request validation tests").
- [ ] **P2-09-L** (learn) Drill focus: why the hash comparison happens again under the lock; `READ_COMMITTED` and gap locks on accounts without a profile.

### P2-10 Production safety checks and the first admin
`feature` `area:security` `name`
- **Req:** 17.5, 17.6, 17.7, 17.4
- **Design:** §21.3, §6.8
- **Depends on:** P2-02, P2-04, P1-03
- **Files:** `{main}/account/ProductionSafetyCheck.java` (`StartupTask` order 1, `@Profile("prod")`), `{main}/account/FirstAdminInitializer.java` (`@Profile("prod")`, called by check 5 of §21.3; the local profile's admin is the demo admin of P2-14), `{main}/account/DemoCredentials.java` (the documented demo password, used by this check and by P2-14), `{test}/account/ProductionProfileIT.java`
- **Subtasks:**
  - [ ] The five checks of §21.3; each failure logs the check name and the variable, never a value; the first admin gets `mustChangePassword = true`.
- **Done when:** `./mvnw verify -Dit.test=ProductionProfileIT` passes: for each unsafe setting of §24.2 (missing or short JWT key, `local` active, demo seed or presenter switch on, an admin with the demo password, a non-`https` base URL, missing first-admin variables, usernames `ab`, `a-b` and a blocklisted word, an email without `@`, a weak password) `SpringApplication.run` with `prod` and `server.port=0` throws and a registered `ServletWebServerInitializedEvent` listener was never called; a valid configuration with `DESTINY_ADMIN_USERNAME=admin` starts.
- [ ] **P2-10-L** (learn) Drill focus: why the checks run before the port opens; why the first admin may be called `admin` but a player may not.

### P2-11 Site layout, theme and error pages
`feature` `area:frontend` `solo` `name` `demo`
- **Req:** 18.3, 32.2, 32.3, 23.6, 1.5
- **Design:** §8.2, §8.5, §8.6, §6.7, §16.4 (`PageMeta`), §20 (the navigation's unread-count slot)
- **Depends on:** P2-03
- **Files:** `{tpl}/layout.html` (head, navigation, footer fragments, mute toggle slot, and in the logged-in navigation an empty unread-notification badge, `<span data-unread-count hidden>`, which P8-01's `nav.js` fills, §20, so no later task edits `layout.html`), `{main}/web/PageMeta.java`, `{tpl}/error/404.html`, `{tpl}/error/500.html`, `{main}/web/ErrorPageController.java`, `{main}/web/PageModelAdvice.java`, `{static}/css/site.css` (light and dark custom properties under `prefers-color-scheme`, focus styles, 4.5:1 contrast), `{test}/web/ErrorPagesIT.java`, `docs/checklists/layout.md`
- **Subtasks:**
  - [ ] No inline script or style; page data in `data-*` attributes; no cookie except the session cookie.
  - [ ] `PageMeta` record (`title`, `description`, `canonicalUrl`, `ogImage`, `noindex`; `ogImage` defaults to `/images/og/campus.png`) taken by the head fragment from the model, which renders `<title>`, the meta description, the canonical link, the Open Graph tags and `<meta name="robots" content="noindex">` from it, so every page's tags come from one place (§16.4). Page controllers only fill `PageMeta`; no later task edits the head fragment.
  - [ ] The 404 template is the page P2-03's `PageAccessDeniedHandler` reaches through the error dispatch for an authenticated non-admin on `/admin/**`; `/api/**` errors stay problem details.
- **Done when:** `./mvnw verify -Dit.test=ErrorPagesIT` passes (unknown page → `404` page with the site layout and no stack trace; a PLAYER on P2-03's `/admin/test-shell` → `404` with the same site layout; a thrown page exception → `500` page with the request id only; `/api/unknown` → problem JSON; the 404 page's head carries the `PageMeta` title, `noindex` and `og:image` `/images/og/campus.png`), and the layout checklist (keyboard focus visible, both themes, contrast measured with the browser's contrast tool) is ticked in `docs/checklists/layout.md`.
- [ ] **P2-11-L** (learn) Drill focus: why there is no 403 page; how the theme follows the device; why CSP forbids inline scripts and what replaces them.

### P2-12 Auth pages and the API client
`feature` `area:frontend` `solo` `Q25` `demo`
- **Req:** 2.1, 2.16, 2.17, 2.12, 3.5
- **Design:** §8.1, §8.2 (`api.js`, `auth.js`), §6.2 ("Page guard", "Stale tokens on public routes"), §3.4
- **Depends on:** P2-06, P2-08, P2-11
- **Files:** `{main}/web/LoginPageController.java` (`/register`, `/login` with the `next` allowlist, `/forgot-password`, `/reset-password`), `{tpl}/public/register.html`, `login.html`, `forgot-password.html`, `reset-password.html`, `{static}/js/lib/api.js`, `{static}/js/lib/auth.js`, `{static}/js/pages/register.js`, `login.js`, `forgot-password.js`, `reset-password.js`, `{test}/web/LoginNextParameterTest.java`, `docs/checklists/auth-pages.md`
- **Subtasks:**
  - [ ] `api.js` sends Bearer only on API-chain routes, never on the session-chain and anonymous routes of §6.2; one refresh on `401`; problem details to field messages.
  - [ ] `api.js` sends `Content-Type: application/json` on every session-chain `POST`, including the bodyless refresh (`fetch()` adds no `Content-Type` when there is no body, and P2-04 refuses that with `415`).
  - [ ] Register form with the eight sprite choices as labelled radio buttons (images added in P8-15), age and terms checkboxes linking `/terms`.
  - [ ] `next` checked on the server (regex of §6.2, ≤ 200 characters) and in `login.js` (`new URL`, same origin).
- **Done when:** `./mvnw test -Dtest=LoginNextParameterTest` passes with the §24.3 list (`/play/lessons/3` and `/admin/users?page=2` kept; `//evil.example`, `/%5Cevil.example`, `/\evil.example`, `https://evil.example`, `/%09/evil.example` and a 201-character path replaced by `/play`), and `docs/checklists/auth-pages.md` is ticked against the Compose demo: register, log in, reload keeps the login, log out, forgot-password shows the same message for any email, the reset email arrives in Mailpit at `127.0.0.1:8025` and the link resets the password.
- [ ] **P2-12-L** (learn) Drill focus: where the access token lives and why `sessionStorage`; why `api.js` must not send stale tokens to public routes; the open-redirect tricks the allowlist stops.

### P2-13 Audit log
`feature` `area:admin` `Q1` `Q9`
- **Req:** 13.6
- **Design:** §19.4, §4.6, §7.4 (AdminAuditController), §7.3 (date range rule)
- **Depends on:** P1-06, P2-03
- **Files:** `{main}/admin/AuditEntry.java` (`@Immutable`), `{main}/admin/AuditAction.java` (one value per admin mutation of §7.4), `{main}/admin/AuditEntryRepository.java` (extends `Repository`, no update or delete), `{main}/admin/AuditService.java`, `{main}/admin/AdminAuditController.java`, `{test}/admin/AuditIT.java`
- **Subtasks:**
  - [ ] `record(actor, action, targetType, targetId, details)` joins the caller's transaction; actor username snapshot, players by id only (Q9).
  - [ ] Filters `actorId`, `action`, `from`, `to` (Madrid days, ≤ 366 days).
- **Done when:** `./mvnw verify -Dit.test=AuditIT` passes: entries listed and filtered; `PUT`, `PATCH`, `DELETE` on an entry → `405`; a direct SQL `UPDATE` fails on the trigger; `from > to` and a 367-day range → `400`. The task adds no request record, and `AuditIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (`actorId`, `action`, `from`, `to`, `page`, `size` and `{id}`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P2-13-L** (learn) Drill focus: the three layers that make the log uneditable; why entries hold ids and not names.

### P2-14 Local demo admin (the first part of `DemoDataSeeder`)
`feature` `area:delivery` `name` `demo`
- **Req:** 17.4, 2.14
- **Design:** §21.2 (`DemoDataSeeder`), §21.3 (order 4), §6.8 ("First admin password")
- **Depends on:** P2-06, P2-08, P2-10, P1-05
- **Files:** `{main}/admin/DemoDataSeeder.java` (`StartupTask` order 4, `@Profile("local")` and `@ConditionalOnBooleanProperty("destiny.demo.seed")`; when no users exist it creates the demo admin `admin@destiny.local` with `DemoCredentials`; P10-01a and P10-01b add the players), `{test}/admin/DemoSeedIT.java`
- **Subtasks:**
  - [ ] The demo admin has role `ADMIN`, no player profile and `mustChangePassword = false` (the forced change belongs to the production first admin, §6.8); the password is hashed through the application's `PasswordEncoder`.
  - [ ] This seeder is the only admin source in the local profile. Every later task whose check needs an admin (the roll port and its `tools/roll-check.mjs`, the presenter switch, admin pages, adding a lesson through the admin API) logs in with these documented credentials.
- **Done when:** `./mvnw verify -Dit.test=DemoSeedIT` passes: with `local` and `destiny.demo.seed=true` the admin is created once and the seeder does nothing when users exist; without the property, or in `test`, the bean is absent. After `docker compose down -v && docker compose up --build`, `POST /api/sessions` with the demo credentials returns `201` and `GET /api/me` shows role `ADMIN`; a password-reset request for `admin@destiny.local` arrives in Mailpit at `127.0.0.1:8025` (2.14).
- [ ] **P2-14-L** (learn) Drill focus: the double gate (profile plus property) and why `prod` refuses to start with the seed on; why the demo admin is not forced to change the password but the production first admin is.

### Phase 2 parallelism map

| Slot | Runs alone | Can run together |
|---|---|---|
| 1 | — | P2-01, P2-02 |
| 2 | P2-03 (security config and catalogues) | — |
| 3 | — | P2-04 (security wiring: the only task changing `SecurityConfig.java` after P2-03, `solo` for the security files and `application.yml`), P2-07 (its filter is registered outside `SecurityConfig.java`), P2-11 (`solo` for the layout), P2-13 (disjoint files) |
| 4 | — | P2-05, P2-10 |
| 5 | — | P2-06, P2-08 |
| 6 | — | P2-09, P2-12, P2-14 |

Tasks labelled `demo` in the same slot (P2-12 and P2-14 in slot 6; P2-11 in slot 3) take the Compose demo one at a time; their code work still runs in parallel (process rule "Single-seat resources").

## Phase 3 — Content and seed

### P3-01 Content entities
`feature` `area:content`
- **Req:** 4.1, 4.2, 4.3, 4.4, 6.1, 14.7
- **Design:** §4.2 (view B), §4.3 (SINGLE_TABLE), §4.4, §4.5
- **Depends on:** P1-06
- **Files:** `{main}/content/Chapter.java`, `Lesson.java`, `Challenge.java` (abstract), `MultipleChoiceChallenge.java`, `PredictOutputChallenge.java`, `SpotTheBugChallenge.java`, `FillInTheBlankChallenge.java`, `OrderLinesChallenge.java`, `WorkplaceScenarioChallenge.java`, `ChoiceOption.java`, `CodeLine.java`, `ScenarioOption.java`, `StoryBeat.java` (`trigger` → column `beat_trigger`), `DialogueLine.java`, `SpeakerListConverter.java`, enums `ContentStatus`, `LessonKind`, `Topic`, `BeatTrigger`, `Speaker` (display names and portrait keys of D188), `ScenarioTier`, `Department`, `CampusBuildings.java` (the seven keys), repositories `ChapterRepository`, `LessonRepository`, `ChallengeRepository`, `StoryBeatRepository`; `{test}/content/ContentMappingIT.java`
- **Done when:** `./mvnw verify -Dit.test=ContentMappingIT` passes: one challenge of each type saved and re-read through `ChallengeRepository.findById` returns the concrete subclass; a lazy reference passed through `Hibernate.unproxy` dispatches correctly; a multi-speaker line round-trips.
- [ ] **P3-01-L** (learn) Drill focus: why `SINGLE_TABLE` for challenges and `JOINED` for rewards; why entities are not `sealed`; `@ElementCollection` with `@OrderColumn` as composition.

### P3-02 Content requests and ContentValidator
`feature` `area:content` `Q6` `Q12`
- **Req:** 4.2, 4.3, 4.4, 4.10, 6.10, 14.3, 18.2
- **Design:** §7.3 (admin chapter, lesson, challenge, story beat and blog rows), §4.6, §4.5 (`BUILDING_TAKEN`), §6.9 (unknown properties in admin content DTOs)
- **Depends on:** P3-01
- **Files:** `{main}/content/dto/ChapterRequest.java`, `LessonRequest.java`, `ChallengeRequest.java` (Jackson-polymorphic by `type`, one record per type), `StoryBeatRequest.java`, `{main}/blog/dto/BlogPostRequest.java`, `{main}/content/ContentValidator.java`, `{test}/content/ContentValidatorTest.java`, `{test}/content/dto/ChapterRequestValidationTest.java`, `LessonRequestValidationTest.java`, `ChallengeRequestValidationTest.java`, `StoryBeatRequestValidationTest.java`, `{test}/blog/dto/BlogPostRequestValidationTest.java` (process rule "Request validation tests")
- **Subtasks:**
  - [ ] Field rules always; structural rules on publish and on every save of something published (Q6): at least one gradable non-archived challenge, exactly one scenario, the Performance Review last; scenario difficulty 1 with exactly one `BEST`; a fill-in-the-blank with exactly one `{{blank}}` (Q12); one `INTRO` beat; slug uniqueness; `TRUSTED_BY_<DEPARTMENT>` milestone typing is added by P7-07.
  - [ ] The admin content DTOs reject unknown properties (§6.9: a typo in a field name is a `400`): `@JsonIgnoreProperties(ignoreUnknown = false)` on those records, which overrides Spring Boot's lenient default for them only; check the annotation's effect against the Jackson version Boot 4.2 ships, and record it in the commit message.
- **Done when:** `./mvnw test -Dtest='ContentValidatorTest,*RequestValidationTest'` passes with one valid and one invalid value at every limit of the §7.3 content rows, including a scenario with difficulty 2, a scenario with zero and with two `BEST` options, a fill-in-the-blank with two `{{blank}}` (`400`), an `INTRO` beat with a chapter, a second `INTRO`, a draft chapter on a taken building (accepted), and an unknown field in a `ChallengeRequest` (`400`).
- [ ] **P3-02-L** (learn) Drill focus: field rules versus structural rules and when each runs; Jackson polymorphic requests.

### P3-03 Seed converter: syllabus and challenges
`content` `feature` `area:content` `Q12`
- **Req:** 4.5, 4.6, 4.9, 6.3, 6.5, 33.1
- **Design:** §4.8 ("The converter", "Chapters and lessons", "Challenges")
- **Depends on:** P3-02
- **Files:** `{test}/seedtool/SeedConverter.java`, `{test}/seedtool/SyllabusParser.java`, `{test}/seedtool/ChallengeParser.java`, `{test}/seedtool/Slugs.java`, `{test}/seedtool/SeedConverterTest.java` (syllabus and challenge rules), fixtures under `src/test/resources/seedtool/`, `docs/challenges/FORMAT.md` (new: a byte-for-byte copy of `C:\Users\leonacue\java-dojo\destiny\.agents\tasks\challenges-v1\format.md` from the main checkout; that file is git-ignored, so no worktree, CI run or public clone has it, and the absolute path is the only way to reach it; Questions for the author, entry 15)
- **Subtasks:**
  - [ ] Chapters, buildings, lessons, slugs, concept text without decision references, `metaDescription` cut at 157 characters plus "…", topic table, cross-checks of counts, type mix, difficulty spread and totals.
  - [ ] Copy the format spec first (`Copy-Item` from the absolute path above, then `git diff --no-index` against the source shows no difference); `ChallengeParser`'s Javadoc and `SeedConverterTest` name `docs/challenges/FORMAT.md` as the format they follow.
  - [ ] Challenges: the format of `docs/challenges/FORMAT.md` (design §4.8 cites it at its git-ignored source path) and each file header; exactly one `___` → `{{blank}}`, a second one refused (one blank per challenge, Q12); buggy line 1-based; first accepted order canonical, alternatives as 0-based indexes; tiers and reputation deltas; `beyond-notes` and `source`.
- **Done when:** `./mvnw test -Dtest=SeedConverterTest` passes its syllabus and challenge fixtures (a field out of order, a second `___`, a buggy line past the code, a redundant order, a count mismatch), and a dry run over `docs/` converts all 140 challenges of the 20 lessons with no error (the converter reads only `docs/challenges/chapter-*.md`, so `FORMAT.md` beside them is not parsed as a chapter).
- [ ] **P3-03-L** (learn) Drill focus: why Markdown is converted to committed JSON instead of parsed at startup; how order-the-lines alternatives are stored.

### P3-04 Seed converter: story beats and the continuity report
`content` `feature` `area:content` `Q31`
- **Req:** 11.1, 11.5, 11.6, 11.7, 27.3, 29.1
- **Design:** §4.8 ("Story beats", "Continuity report"), §10.6
- **Depends on:** P3-03
- **Files:** `{test}/seedtool/StoryParser.java`, `{test}/seedtool/ContinuityReport.java`, `{test}/seedtool/SeedConverterTest.java` (story fixtures)
- **Subtasks:**
  - [ ] Intro beat, chapter beats with triggers from the Beat summary, speakers, multi-speaker lines, narrator lines, `[Alt: …]` and `[Recap: tested out]` lines on the line after their default, the Conditional-lines grammar, 3–5 beats per chapter.
  - [ ] Continuity ranges in syllabus order, thresholds from `application.yml` and `seed/catalog.json` (fallback `trusted-at` when absent or inactive), failure on an unreachable Trusted or Wary line; the report printed for the dedicated continuity review.
- **Done when:** `./mvnw test -Dtest=SeedConverterTest` passes the story fixtures of §24.1 (unknown speaker, alternative under another speaker, recap in a middle beat, a Conditional cell that does not match, `application.yml` without `wary-at`, an unreachable Wary line, one paragraph with a default plus Trusted and Wary lines, "the Lab" in a story line, and the three threshold cases), and the dry run prints the seven ranges of §4.8 (C1-B2 Security −3…+2 … C3-B4 Management −18…+19).
- [ ] **P3-04-L** (learn) Drill focus: how a beat line picks recap, Trusted, Wary or default text; why the report fails the build on an unreachable line.

### P3-05 Seed converter: blog posts, public text rule and the committed seed
`content` `feature` `area:content` `area:blog-seo` `name`
- **Req:** 4.6, 15.2, 15.9, 15.11, 1.2, 33.1
- **Design:** §4.8 ("Blog posts", "Public text rule", "Validation"), §16.1
- **Depends on:** P3-04
- **Files:** `{test}/seedtool/BlogParser.java`, `{test}/seedtool/PublicTextRule.java`, `{test}/seedtool/SeedJsonUpToDateTest.java`, `{res}/seed/syllabus/chapter-1.json`, `chapter-2.json`, `chapter-3.json`, `intro.json`, `{res}/seed/blog/learn-java-free-meet-destiny.json`, `java-compare-strings-equals-vs-double-equals.json`, `java-bigdecimal-money-0-1-plus-0-2.json`
- **Subtasks:**
  - [ ] `BlogParser` reads every `docs/blog/*.md` except `README.md` (§4.8 conversion table), as P3-03 skips `FORMAT.md` beside the chapter files.
  - [ ] Front matter keys exactly as D211, slug equals file name, links only to `/register`, seeded posts and seeded lessons, images only under `static/images/blog/`.
  - [ ] Public text rule (D212) over concepts, summaries, story lines, every visible challenge field and posts: `(?i)\b(ironhack|bootcamp)\b`, `(?i)\b(the course|course's|coursework)\b`, case-sensitive `\blabs?\b`.
  - [ ] `SeedJsonUpToDateTest`: compare, or write with `-Dseed.write=true` only when every input converted; Jackson pretty printer, `\n`, record order.
- **Done when:** `./mvnw test -Dtest='SeedConverterTest,SeedJsonUpToDateTest'` passes with the committed JSON (the D214 rewording means the public text rule finds nothing), the dry run over `docs/blog/` writes exactly the three post files (`README.md` is not read), the blog and public-text fixtures fail as expected ("bootcamp" in a concept, "the course labs" in a concept, "bootcamp" in an explanation, a post link to an unknown lesson, an image outside `static/images/blog/`), and changing one character in `docs/challenges/chapter-1.md` makes `SeedJsonUpToDateTest` fail naming the file and JSON path.
- [ ] **P3-05-L** (learn) Drill focus: the "edit Markdown, run the converter, commit both" loop; why the public text rule fails instead of warning.

### P3-06 Syllabus seeder and the content assembler
`feature` `area:content`
- **Req:** 4.6, 4.5, 17.4
- **Design:** §4.7, §21.3 (order 2), §4.8 ("Validation" step 2)
- **Depends on:** P3-05, P1-03
- **Files:** `{main}/content/SyllabusSeeder.java` (`StartupTask` order 2), `{main}/content/ContentAssembler.java` (request DTOs → entities, line keys generated on save, shared with the admin services of P7), `{test}/content/SeedingIT.java`
- **Subtasks:**
  - [ ] Empty `chapters` table → parse, validate (fatal with file, `seedId` and JSON path), save in one transaction; non-empty → nothing.
- **Done when:** `./mvnw verify -Dit.test=SeedingIT` passes: the real seed loads 3 chapters, 20 lessons, 140 challenges, 13 chapter beats and the intro and passes `ContentValidator`; a second start changes nothing; a broken file stops `SpringApplication.run` before the port opens.
- [ ] **P3-06-L** (learn) Drill focus: why a half-loaded syllabus must stop the start; why the database becomes the source of truth after the first start.

### P3-07 Challenge views and shuffling
`feature` `area:content`
- **Req:** 6.8, 24.5, 6.5
- **Design:** §9.3, §4.6
- **Depends on:** P3-06
- **Files:** `{main}/content/ShuffleService.java`, `{main}/content/ChallengeViewMapper.java`, `{main}/content/dto/ChallengeView.java` (with `contentVersion`), `{test}/content/ShuffleServiceTest.java`, `{test}/content/ChallengeViewMapperTest.java`
- **Done when:** `./mvnw test -Dtest='ShuffleServiceTest,ChallengeViewMapperTest'` passes: same seed, same permutation across JVM restarts, every n from 2 to 15 maps back; for every seed challenge the serialised view contains no correct flag, expected output, accepted answer, buggy line, order, explanation or stored index, and across 50 seeds the correct option's `optionId` varies.
- [ ] **P3-07-L** (learn) Drill focus: why `optionId` is the shuffled position; the four seed sources and why each; the one choke point for answer keys.

### P3-08 Graders
`feature` `area:learning` `Q12`
- **Req:** 6.1, 6.2, 6.3, 6.4, 6.5, 6.13, 18.6
- **Design:** §9.4, §4.3 (grader beans)
- **Depends on:** P3-07
- **Files:** `{main}/learning/grading/AnswerGrader.java`, one grader per type, `GraderRegistry.java`, `{main}/learning/dto/Answer.java` (shapes), `{test}/learning/grading/*GraderTest.java`, `{test}/learning/grading/SeedContentTest.java`
- **Subtasks:**
  - [ ] Predict output: line endings to `\n`, `strip()`, exact match; fill in the blank: `strip()`, case-sensitive (Q12); spot the bug: line and fix both; order the lines: key set validation (`400`), compare texts against accepted orders; scenario: no grading.
- **Done when:** `./mvnw test -Dtest='*GraderTest,SeedContentTest'` passes: every seed challenge accepts its own answer and refuses the wrong ones of §4.8 step 4; two identical `}` lines swapped are correct; a missing, extra or duplicated key → `400`.
- [ ] **P3-08-L** (learn) Drill focus: why graders are pure classes outside the entities; why order-the-lines compares texts, not keys.

### P3-09 Balance table check
`test` `area:economy`
- **Req:** 19.12, 7.8
- **Design:** §4.8 (`BalanceContentTableTest`), §22.4
- **Depends on:** P1-08, P3-05
- **Files:** `{test}/content/BalanceContentTableTest.java`
- **Done when:** `./mvnw test -Dtest=BalanceContentTableTest` passes on the committed seed, and fails when one difficulty in the script's `CONTENT` table is edited.
- [ ] **P3-09-L** (learn) Drill focus: why a content change forces a balance re-run.

- [ ] **A-11** Approve the three blog posts and give their publication dates, the Destiny post one day before the other two (D210). `author` `name` · **Blocks:** P3-10.

### P3-10 Publish the approved blog posts
`content` `area:blog-seo` `name`
- **Req:** 15.11, 15.2
- **Design:** §4.8 ("Blog posts"), §16.1
- **Depends on:** A-11, P3-05
- **Files:** the three post files `docs/blog/learn-java-free-meet-destiny.md`, `docs/blog/java-compare-strings-equals-vs-double-equals.md` and `docs/blog/java-bigdecimal-money-0-1-plus-0-2.md` (front matter `publishedAt` and `status` only), the status line of `docs/blog/README.md` and its sentence saying the posts are `status: draft` until approved (now: approved and dated, D210; nothing else in the README changes), `{res}/seed/blog/learn-java-free-meet-destiny.json`, `java-compare-strings-equals-vs-double-equals.json`, `java-bigdecimal-money-0-1-plus-0-2.json`
- **Subtasks:**
  - [ ] Set the dates the author gave (Destiny post one day earlier, D210) and `status: published`; check the post numbers still say 17 lessons and 140 challenges; regenerate with `-Dseed.write=true`.
- **Done when:** `./mvnw test -Dtest='SeedConverterTest,SeedJsonUpToDateTest'` passes and the three seed JSON files carry the approved dates.

### Phase 3 parallelism map

| Slot | Runs alone | Can run together |
|---|---|---|
| 1 | — | P3-01 (beside any Phase 2 task: disjoint packages) |
| 2 | — | P3-02 |
| 3 | — | P3-03 then P3-04 then P3-05 (one converter, same files) |
| 4 | — | P3-06, P3-09 |
| 5 | — | P3-07 then P3-08 (P3-08 needs the views) |
| any time after A-11 | — | P3-10 |

## Phase 4 — Learning engine and progression

### P4-01 Level curve and XP calculator
`feature` `area:progression` `Q2` `Q22` `Q23` `Q32`
- **Req:** 7.1, 7.2, 7.3, 7.4, 7.5, 6.10, 6.12, 18.6
- **Design:** §10.1, §10.2, §22.2
- **Depends on:** P1-01
- **Files:** `{main}/progression/LevelCurve.java`, `{main}/progression/XpCalculator.java`, `{main}/progression/XpProperties.java` (`scenario-tier-xp` validated: `BEST` = 10, `BEST` > `GOOD` ≥ `POOR` ≥ 1), `{main}/progression/LevelProperties.java`, `{test}/progression/LevelCurveTest.java`, `{test}/progression/XpCalculatorTest.java`
- **Subtasks:**
  - [ ] 35 levels, cost `(n + 9)²`, seven title bands of five levels, Story Points 10 × level.
  - [ ] Base 10/20/30; ×1.5 first try without hint or mentor (Q2); ×0.25 for replays and the repeat rule (Q22 b), half up, minimum 1, not stacked; `capReducedRate` at 200 per day (Q23); review answers base only; scenarios by tier, no bonus.
- **Done when:** `./mvnw test -Dtest='LevelCurveTest,XpCalculatorTest'` passes every case listed for them in §24.1 (thresholds at exact boundaries, the level 35 cap, every difficulty × first try × hint × mentor × repeat × mode combination, the cap remainder and zero, the replayed `POOR`/`GOOD`/`BEST` choices at 1/2/3 XP, the startup validation).
- [ ] **P4-01-L** (learn) Drill focus: compute the XP of five given answers by hand; why the repeat rule exists (Q22); why a capped answer still counts for the streak.

### P4-02 Mastery, streak and daily-goal rules
`feature` `area:progression`
- **Req:** 8.1, 8.2, 8.3, 9.1, 9.2, 9.3, 9.4, 30.2, 18.6
- **Design:** §10.3, §10.4, §10.5
- **Depends on:** P1-03
- **Files:** `{main}/progression/MasteryCalculator.java`, `{main}/progression/Mastery.java`, `{main}/progression/StreakService.java` and `{main}/progression/DailyGoalService.java` (the design's names, §3.2; this task writes their pure date rules as methods that take plain values, and P4-09 adds the profile-locked writes), `{test}/progression/MasteryCalculatorTest.java`, `{test}/progression/StreakServiceTest.java`, `{test}/progression/DailyGoalServiceTest.java`
- **Done when:** `./mvnw test -Dtest='MasteryCalculatorTest,StreakServiceTest,DailyGoalServiceTest'` passes the §24.1 cases (integer thresholds: 4 of 5 is 80%, 31 of 39 is not; Mastered on two different days; never decreasing; same day, next day, gap, longest, both DST switches; goal reached once per Madrid day).
- [ ] **P4-02-L** (learn) Drill focus: why percentages are compared as integers (`correct × 100 ≥ 80 × total`); what "a calendar day in CET" means on the DST switch days.

### P4-03 Unlock, test-out and reputation-band rules
`feature` `area:learning` `Q31`
- **Req:** 5.7, 5.8, 5.9, 5.11, 26.3, 26.4, 26.6, 26.7, 27.3, 27.4, 18.6
- **Design:** §9.1, §9.7, §10.6 ("Bands")
- **Depends on:** P1-01
- **Files:** `{main}/learning/UnlockRules.java` (the pure rule class §3.2 lists among the rule classes; the package tree of §3.2 calls the same logic `UnlockService`, so P10-11 records the name `UnlockRules` in the class diagram), `{main}/learning/TestOutRules.java`, `{main}/progression/ReputationBands.java`, `{main}/progression/ReputationProperties.java` (`wary-at` < 0 validated), `{test}/learning/UnlockRulesTest.java`, `{test}/learning/TestOutRulesTest.java`, `{test}/progression/ReputationBandsTest.java`
- **Done when:** `./mvnw test -Dtest='UnlockRulesTest,TestOutRulesTest,ReputationBandsTest'` passes the §24.1 cases (new player, sequential unlocks, the Performance Review unlocking the next chapter, test-out cascades, drafts skipped, inserted lessons; 90% mark, 24 h cooldown, `TEST_OUT_NOT_ALLOWED` cases; band boundaries).
- [ ] **P4-03-L** (learn) Drill focus: why lock state is derived and never stored; what a passed test-out marks.

### P4-04 Learning entities and repositories
`feature` `area:learning`
- **Req:** 24.1, 24.3, 25.1, 24.9, 11.1, 3.4
- **Design:** §4.2 (view C), §4.4, §4.5
- **Depends on:** P3-01, P2-01
- **Files:** `{main}/learning/Run.java`, `RunItem.java`, `RunMode.java`, `RunStatus.java`, `Attempt.java`, `AttemptContext.java`, `LessonProgress.java`, `ChapterProgress.java`, `ReviewPoolEntry.java`, `ChallengeReport.java`, `ReportReason.java`, `ReportStatus.java`, `SeenStoryBeat.java`, their repositories (owner-scoped finders `findByIdAndPlayerId…`, lock finders), `{test}/learning/LearningMappingIT.java`
- **Done when:** `./mvnw verify -Dit.test=LearningMappingIT` passes (every entity round-trips with `ddl-auto=validate`; owner-scoped finders return empty for another player's row).
- [ ] **P4-04-L** (learn) Drill focus: why runs and attempts keep a `subject_key`; why owner ids are in repository method names.

### P4-05 Wallet and drops
`feature` `area:economy` `Q3` `Q16` `Q22`
- **Req:** 19.2, 19.3, 19.7, 19.9, 19.11
- **Design:** §11.1, §11.2, §4.6
- **Depends on:** P2-01, P1-03
- **Files:** `{main}/economy/WalletService.java`, `{main}/economy/DropService.java`, `{main}/economy/EconomyProperties.java`, `{main}/economy/Material.java` (display names and D197 flavour text), `{test}/economy/PriceAndDropTest.java`, `{test}/economy/WalletServiceTest.java`
- **Subtasks:**
  - [ ] `credit`/`debit` on a profile the caller has locked; `debit` refuses below zero with `409`.
  - [ ] Drop rolls with `RandomSource`; the replay rule (25%, half up, scaled chances, 40 Story Points and 5 Coffee Beans daily caps) as pure functions.
- **Done when:** `./mvnw test -Dtest='PriceAndDropTest,WalletServiceTest'` passes the §24.1 `PriceAndDropTest` cases (replay rounding of 40 and 25, scaled chances, both caps, a failing replay paying nothing, scenario Story Points on the first answer only, mastery jumps paying every rating passed over, seeded drops) and a debit below zero changes nothing.
- [ ] **P4-05-L** (learn) Drill focus: why the wallet is an embeddable on the profile row; the replay rule in one sentence.

### P4-06 Reward entities and milestones
`feature` `area:progression` `Q21`
- **Req:** 10.1, 10.2, 10.3, 10.8, 10.10, 10.11, 27.2
- **Design:** §4.2 (view D), §4.3 (JOINED), §10.7, §4.6
- **Depends on:** P1-06, P2-01
- **Files:** `{main}/reward/Reward.java`, `Badge.java`, `Title.java`, `DeskItem.java`, `BadgeRarity.java`, `DeskSlot.java`, `Milestone.java`, `MilestoneType.java`, `PlayerMilestone.java`, `PlayerBadge.java`, `PlayerTitle.java`, `OwnedDeskItem.java`, `ItemSource.java`, repositories, `{main}/reward/MilestoneService.java`, `{test}/reward/MilestoneServiceIT.java`
- **Subtasks:**
  - [ ] `evaluate(profile, trigger)` checks only that trigger's type and only active milestones; grants once (unique key), Story Points, badge upsert with `timesEarned`, title, or a new `+0` desk item; returns the rewards for the response or notifies when there is none (notification hook filled by P4-18).
- **Done when:** `./mvnw verify -Dit.test=MilestoneServiceIT` passes: a met milestone grants once even when evaluated twice in parallel; an inactive milestone is never granted; a desk-item reward creates a new `+0` item each time it is granted by a different milestone.
- [ ] **P4-06-L** (learn) Drill focus: why `JOINED` gives typed foreign keys; how the unique key wins a race.

### P4-07 Catalog: rewards, milestones, shop offers (the economy task of §4.7)
`content` `feature` `area:economy` `Q16` `Q30` `Q31`
- **Req:** 10.3, 10.10, 10.12, 19.4, 27.2, 34.11, 21.6, 7.7
- **Design:** §4.7, §4.8 (continuity thresholds), §10.6, §10.7, §11.3, §22.2
- **Depends on:** P4-06, P3-06
- **Files:** `{res}/seed/catalog.json` (written by hand), `{main}/content/SyllabusSeeder.java` (loads the catalog), `{test}/content/CatalogSeedIT.java`
- **Subtasks:**
  - [ ] 15 desk items (5 slots × 3 variants: keyboard, monitor, mug, chair, plant) including the starter keyboard and the six title-band items; badges with rarity (streak, lessons, chapters, mastery, "Trusted by Security/Operations/Management", Contributor at 1/5/25, Employee of the Week), titles, milestones with Story Points; the three `TRUSTED_BY_<DEPARTMENT>` milestones active at threshold +2; shop offers Coffee Bean 5, Lucky Commit 60, Rubber Duck 600, each desk item 150.
- **Done when:** `./mvnw verify -Dit.test=CatalogSeedIT` passes (catalog loads in the same startup transaction; the three `TRUSTED_BY_*` milestones exist, active, type `REPUTATION`, threshold 2; every desk item has an offer; no badge or title has an offer), and `./mvnw test -Dtest=SeedConverterTest` still passes with the continuity report now reading `catalog.json`.
- [ ] **P4-07-L** (learn) Drill focus: why badges are never sold; how the Trusted band and the badge share one threshold.

### P4-08 Desk, inventory and the starter keyboard
`feature` `area:progression`
- **Req:** 10.5, 10.6, 10.7, 10.9, 12.1
- **Design:** §10.7 (`DeskService`), §3.3, §7.4 (InventoryController)
- **Depends on:** P4-07, P2-05
- **Files:** `{main}/reward/DeskService.java`, `{main}/reward/GlowTier.java`, `{main}/reward/InventoryController.java`, `{main}/reward/dto/DeskResponse.java`, `{main}/account/RegistrationService.java` (grants the starter keyboard), `{test}/reward/DeskSwapIT.java`, `{main}/reward/dto/EquipRequest.java`, `{test}/reward/dto/EquipRequestValidationTest.java`
- **Subtasks:**
  - [ ] `equip` and `unequip` at `READ_COMMITTED`: profile lock, target under lock with a destroyed re-check, clear and flush the old item before setting the new one.
  - [ ] Glow tiers at +7, +10, +13, +15.
- **Done when:** `./mvnw verify -Dit.test=DeskSwapIT` passes the §24.2 desk-swap cases (swap with either creation order and with `hibernate.order_updates=true`, no MySQL 1062; equipping the same item issues no `UPDATE`; unequipping an empty slot → `204`; 50 rounds of two players equipping into empty slots in parallel, no 1213), and a newly registered player owns one `+0` keyboard; equipping an owned item whose catalog slot differs from `{slot}` → `400 WRONG_SLOT` and the desk unchanged. `EquipRequestValidationTest` passes under `./mvnw test`, and `DeskSwapIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (`{slot}`: a value that is not a `DeskSlot`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P4-08-L** (learn) Drill focus: why the swap flushes before setting; why `READ_COMMITTED` avoids the gap-lock deadlock.

### P4-09 Progression service and reputation
`feature` `area:progression` `Q3` `Q16` `Q23` `Q31`
- **Req:** 7.6, 7.7, 9.1, 9.2, 9.3, 19.1, 30.2, 27.1, 27.2, 27.4, 6.10, 21.2
- **Design:** §10.1 (`lastXpAt`, `reducedRateXp`), §10.2, §10.4, §10.5, §10.6, §3.3 (find-or-insert `DailyActivity`)
- **Depends on:** P4-01, P4-02, P4-03, P4-05, P4-08
- **Files:** `{main}/progression/ProgressionService.java`, `{main}/progression/StreakService.java` and `{main}/progression/DailyGoalService.java` (adds the writes to the rules of P4-02, and the pure rule `isStreakMilestone(days)` of §10.4), `{main}/progression/ReputationService.java`, `{test}/progression/ReputationServiceTest.java`, `{test}/progression/StreakServiceTest.java` (P4-02's test, extended with the milestone days), `{test}/progression/ProgressionIT.java`
- **Subtasks:**
  - [ ] The only writer of `totalXp` and `level`; level-ups pay 10 × level and grant the title-band item; streak and its milestone Story Points plus Lucky Commit every time (Q16); daily goal Story Points once per day.
  - [ ] Reputation clamped to ±100, only on the first answer of a scenario (Q3); `band` reads the active `TRUSTED_BY_<DEPARTMENT>` threshold, falling back to `trusted-at`.
  - [ ] Today's `DailyActivity` found with a plain read after the profile lock, inserted if missing.
- **Done when:** `./mvnw test -Dtest='ReputationServiceTest,StreakServiceTest'` and `./mvnw verify -Dit.test=ProgressionIT` pass: `isStreakMilestone` is true for 3, 7, 14, 30, 60 and 90 and false for 4, 31 and 45 (Q16); 10 new players with consecutive ids (through `TestAccounts`), each in a test transaction that first locks their `PlayerProfile` and then calls `ProgressionService`, run in parallel for 50 Madrid days (fixed clock) and create one `DailyActivity` row each per day with no 1213 or 1062 (the API-level "first rows of the day" case of §24.2 is P4-12's); a level-up pays its Story Points and the band item; a capped answer moves the streak but not `lastXpAt`; with a fixed clock, reaching a 3-day streak pays its Story Points and one Lucky Commit, breaking the streak and reaching 3 days again pays both again, and the 3-day streak badge is granted only once (D225); a first-time scenario answer that moves Security from +1 to +2 grants the "Trusted by Security" badge of the `TRUSTED_BY_SECURITY` `REPUTATION` milestone once, and a later drop to +1 followed by a rise back to +2 does not grant it again (27.2, §10.6); with a fixed clock, a Regular-goal player whose answers cross 50 XP today is paid the goal's 15 Story Points once and `goalRewarded` is set, a further answer the same Madrid day pays no more goal Story Points, and crossing 50 XP again on the next Madrid day pays 15 again (30.2, §10.5).
- [ ] **P4-09-L** (learn) Drill focus: why the profile lock makes "find or insert" safe without an upsert; why reputation changes only once per scenario.

### P4-10 Roadmap
`feature` `area:learning` `Q5` `Q24`
- **Req:** 5.1, 5.3, 5.6, 5.7, 5.9, 5.11, 12.2, 14.7, 25.4, 26.2, 26.6, 26.7
- **Design:** §9.1, §7.4 (RoadmapController), §8.3 (`building.stage`, `restored`, `comingSoon`), §4.6 (`PlayerContentQueries`)
- **Depends on:** P4-03, P4-04, P4-09
- **Files:** `{main}/content/PlayerContentQueries.java`, `{main}/learning/RoadmapService.java`, `{main}/learning/RoadmapController.java`, `{main}/learning/dto/RoadmapResponse.java`, `{test}/learning/CampusStageTest.java`, `{test}/learning/RoadmapIT.java`
- **Subtasks:**
  - [ ] Chapters with building key, uncapped `stage`, `restored`, test-out availability and `availableAt`; lessons with state and mastery; `comingSoon` building keys not used by a published chapter; the Review node state; a `continue` target; a pending-beats flag.
- **Done when:** `./mvnw test -Dtest=CampusStageTest` and `./mvnw verify -Dit.test=RoadmapIT` pass: a new player sees only lesson 1.1 available plus every test-out; drafts are absent; `stage` counts passed regular lessons including test-out passes; coming-soon lists `greenhouse`, `archive`, `gatehouse`, `lab`; with a fixed clock and chapter 2's `ChapterProgress.lastTestOutStartedAt` set to T through its repository (the run route that writes it is P4-11's, which comes later), chapter 2's test-out entry is unavailable with `availableAt` = T + 24 h at T + 23 h 59 min and available again at T + 24 h 1 min (26.6, the same value P4-11's `409 TEST_OUT_COOLDOWN` carries).
- [ ] **P4-10-L** (learn) Drill focus: how one response drives both the campus and the HTML list; what `continue` picks.

### P4-11 Run start, resume, expiry and hints
`feature` `area:learning` `Q24`
- **Req:** 5.10, 24.3, 24.4, 24.5, 24.6, 24.7, 26.2, 26.6, 5.11
- **Design:** §9.2, §7.4 (RunController), §3.3, §4.6
- **Depends on:** P4-10, P3-07
- **Files:** `{main}/learning/RunService.java` (`start`, `get`), `{main}/learning/RunExpiryJob.java` (03:15 Madrid), `{main}/learning/RunController.java` (`POST /api/me/runs`, `GET /api/me/runs/{runId}`, `POST …/hint-reveals`), `{main}/learning/dto/RunResponse.java`, `{test}/learning/RunStartIT.java`, `{test}/learning/RunExpiryIT.java`, `{main}/learning/dto/StartRunRequest.java`, `{main}/learning/dto/HintRevealRequest.java`, `{test}/learning/dto/StartRunRequestValidationTest.java`, `{test}/learning/dto/HintRevealRequestValidationTest.java`
- **Subtasks:**
  - [ ] Profile lock before any read; resume an unexpired run (`200`); mode rules in order; test-out cooldown on `ChapterProgress`; item snapshot, `subjectKey`, random `shuffleSeed`.
  - [ ] Lazy expiry with `noRollbackFor = RunExpiredException.class`; nightly `UPDATE` at `READ_COMMITTED`.
  - [ ] Hint reveal on the current challenge sets `hintRevealed` (forfeits the bonus, 24.7).
- **Done when:** `./mvnw verify -Dit.test='RunStartIT,RunExpiryIT'` passes the §24.2 run-start cases (two parallel test-out starts → one run, one `201` and one `200`, `lastTestOutStartedAt` written once; two first starts in a new chapter → one `ChapterProgress`; in each of 50 rounds with a fixed clock, each round creates 10 new players with consecutive ids through `TestAccounts` (no `ChapterProgress` row for chapter 2), who start their first run of chapter 2 (a test-out of its Performance Review, so no unlock is needed) in parallel → every start `201`, one `ChapterProgress` row per player, no MySQL error 1213 or 1062 (the "first rows of the day" case of §24.2, §3.3); a locked regular lesson → `403 LESSON_LOCKED`; the test-out cooldown (26.6, §9.2 step 3): with a fixed clock, a test-out of chapter 2's Performance Review started at T and then abandoned (the run set to `EXPIRED` through `RunRepository`, because the answer route that finishes a run is P4-12's), a new `POST /api/me/runs {mode: TEST_OUT}` for it at T + 23 h 59 min → `409 TEST_OUT_COOLDOWN` with `availableAt` = T + 24 h in the problem body and no new run, and at T + 24 h 1 min → `201`; a hint reveal naming a challenge that is not the run's current item → `409 NOT_CURRENT_CHALLENGE` and `hintRevealed` unchanged) and the §24.2 run-expiry cases that use `GET` and the nightly job (with a fixed clock, a `GET` 25 hours after the run's `lastActivityAt` → `409 RUN_EXPIRED` and the row is `EXPIRED`; `RunExpiryJob` marks only runs older than 24 hours); the answer-route expiry cases and the latch case are P4-12's. `StartRunRequestValidationTest` and `HintRevealRequestValidationTest` pass under `./mvnw test`, and `RunStartIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (`{runId}`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P4-11-L** (learn) Drill focus: why the start locks the profile; why expiry is lazy plus nightly instead of a timer.

### P4-12 Answer submission
`feature` `area:learning` `Q2` `Q3` `Q22` `Q23` `Q24`
- **Req:** 6.7, 6.9, 6.11, 6.12, 24.1, 24.2, 24.8, 25.2, 14.4, 9.1, 7.6
- **Design:** §9.5, §9.6, §6.6, §9.2 (expiry on the answer route), §3.3 (first rows of the day)
- **Depends on:** P4-11, P3-08, P4-09
- **Files:** `{main}/learning/RunService.java` (`submitAnswer`), `{main}/learning/AnswerResultBuilder.java`, `{main}/learning/dto/AnswerResult.java`, `{main}/learning/RunController.java` (`POST …/answers`), `{test}/learning/AnswerFlowIT.java`, `{test}/learning/RunExpiryIT.java` (P4-11's, extended with the answer cases), `{test}/learning/AttemptAnswerMappingTest.java`, `{main}/learning/dto/RunAnswerRequest.java`, `{test}/learning/dto/RunAnswerRequestValidationTest.java`
- **Subtasks:**
  - [ ] Rate limit before the transaction; run lock then profile lock; current item and `challengeId` check (a `challengeId` of an item already answered in the current phase → `409 ALREADY_ANSWERED`, any other id that is not the current item's → `409 NOT_CURRENT_CHALLENGE`, §9.5 step 2; Questions for the author, entry 19); `contentVersion` check (`409 CHALLENGE_CHANGED` with the fresh view); first answer sets the item; wrong first answers of official gradable challenges join the review pool in every mode (Q24); correct review answers in either phase leave it; practice phase; integer run score excluding scenarios.
  - [ ] `answer_json` stores resolved option indexes and `challenge_content_version`.
  - [ ] `RunAnswerRequestValidationTest` also runs the §7.3 "Answer shape" row through P3-08's shape check: a shape of another challenge type → `400 ANSWER_SHAPE_MISMATCH`, a predict-output `text` of 2 001 characters and a fill-in-the-blank `text` of 201 → `400 VALIDATION_FAILED`.
- **Done when:** `./mvnw verify -Dit.test=AnswerFlowIT` passes: a full lesson run through the API (answers, practice, the run's score and `passed` in `AnswerResult.run`, the move to `PRACTICE` or `COMPLETED`; the unlock is checked by P4-13's `LessonResultIT`, because `LessonResultService` sets `LessonProgress.passed`); two parallel answers to one item → one accepted with `200` and the other `409 ALREADY_ANSWERED`, with one `Attempt`; a second answer to an item already answered → `409 ALREADY_ANSWERED` and no second `Attempt`; an answer naming the `challengeId` of a later, unanswered item → `409 NOT_CURRENT_CHALLENGE` and no `Attempt`; the §24.2 review-pool removal cases; the 31st answer in a minute → `429`; a replay answer at the Q23 cap is accepted, stored with `xpAwarded = 0` and answered with `reducedRateCapReached: true`, and after the fixed clock moves past Madrid midnight the next replay answer pays reduced-rate XP again (§24.2); and `./mvnw test -Dtest=AttemptAnswerMappingTest` passes. `./mvnw verify -Dit.test=RunExpiryIT` passes the answer cases of §24.2 "Run expiry" and "First rows of the day": with a fixed clock, an answer 25 hours after the run's `lastActivityAt` → `409 RUN_EXPIRED`, the run `EXPIRED` and no `Attempt` recorded; the latch case (an answer held at a latch after it has locked a run 1 second before its expiry commits with `200`, and a `GET` of the same run arriving 2 seconds later returns it as `IN_PROGRESS`, because it re-checks under the lock); and 10 new players with consecutive ids (through `TestAccounts`, no `DailyActivity` rows yet) answer their first challenge in parallel over 50 rounds with the fixed clock moved one Madrid day per round → every answer `200`, one `DailyActivity` row per player and day, no MySQL error 1213 or 1062. `RunAnswerRequestValidationTest` passes under `./mvnw test`, and `AnswerFlowIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (`{runId}` of `POST …/answers`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P4-12-L** (learn) Drill focus: walk one answer through every lock; why the version check prevents grading against edited content; why first answers alone make the score.

### P4-13 Lesson results, pass rewards and test-out effects
`feature` `area:learning` `Q11` `Q21` `Q22`
- **Req:** 5.8, 5.9, 8.1, 8.2, 19.1, 19.2, 19.3, 20.2, 26.1, 26.3, 26.4, 26.5, 26.6, 26.7, 29.1, 11.1
- **Design:** §9.7, §11.2 (replay rule), §10.3, §10.8 (test-out and beats, alchemy unlock, onboarding step), §9.2 (test-out cooldown counted from the start)
- **Depends on:** P4-12, P4-17 (the onboarding step in `GET /api/me`, which `LessonResultIT` reads)
- **Files:** `{main}/learning/LessonResultService.java`, `{main}/learning/RunService.java` (`submitAnswer` step 6 calls `LessonResultService`, §9.5), `{test}/learning/TestOutEffectsTest.java`, `{test}/learning/LessonResultIT.java`
- **Subtasks:**
  - [ ] At the end of the main phase: best score, mastery, `passed`; pass rewards decided from `LessonProgress.passed` under the lock; replay rule and caps; unlock; the first pass of any lesson sets `alchemyUnlocked = true` (§10.8, Req 20.2) and, in order or by test-out, moves `onboardingStep` to `ALCHEMY_TUTORIAL` if it is earlier (`PLACEMENT`, `INTRO_STORY` or `FIRST_LESSON`; the §9.7 row, and §10.8's "after passing it, the panel shows the alchemy tutorial"; Questions for the author, entry 18); milestones (Q21).
  - [ ] Passed test-out: the §9.7 table (skipped lessons Familiar with no rewards, the Performance Review's own rewards (Q11), beats marked seen except `CHAPTER_END`, `alchemyUnlocked`, onboarding step).
- **Done when:** `./mvnw test -Dtest=TestOutEffectsTest` passes every row of the §9.7 table and the three sequences listed for it in §24.1 (failed test-out pays per-answer effects only; two 85% test-outs leave the review unpassed; the open `LESSON` run finished after a test-out pays at the replay rate), and `./mvnw verify -Dit.test=LessonResultIT` passes a pass at exactly 80% and a fail at 79.49%, and after the pass `GET /api/me/roadmap` shows the next lesson available; the first pass pays the lesson's pass Story Points and rolls its drops (a `@TestConfiguration` with a `@Primary RandomSource` bean returning P1-03's `SeededRandomSource`, which the test profile allows for drops; the alchemy roll is unaffected because it injects `SecureRandomSource`), both visible in the wallet and in `AnswerResult`, and a second pass of the same lesson pays at the replay rate; a replay pass once the day's replay Story Points cap is reached pays no Story Points, and after the fixed clock moves past Madrid midnight the next replay pass pays again (§24.2, replay caps across a Madrid midnight); a new player's profile has `alchemyUnlocked = false`, still `false` after a failed run of lesson 1.1, and `true` after the first pass (read through `PlayerProfileRepository`, Req 20.2); a player at `FIRST_LESSON` reads `onboardingStep: ALCHEMY_TUTORIAL` through `GET /api/me` after the first pass of lesson 1.1 (still `FIRST_LESSON` after the failed run), and a player set to `DONE` through `PlayerProfileRepository` stays at `DONE` after a first pass (29.1); with a fixed clock, a test-out of chapter 2 started at T and failed at T + 1 h → a new test-out start at T + 23 h 59 min answers `409 TEST_OUT_COOLDOWN` with `availableAt` = T + 24 h, counted from the start and not from the failure (26.6, §9.2 step 3).
- [ ] **P4-13-L** (learn) Drill focus: why pass rewards depend on `LessonProgress.passed` and not the run mode; what a test-out pays and why.

### P4-14 Review sessions
`feature` `area:learning` `Q5` `Q24`
- **Req:** 25.1, 25.2, 25.3, 25.4, 9.1
- **Design:** §9.8, §11.2
- **Depends on:** P4-12
- **Files:** `{main}/learning/ReviewSessionService.java`, `{main}/learning/RunService.java` (at the end of a review run's main phase, `submitAnswer` calls `ReviewSessionService.finish` for the Story Points and the Coffee Bean, §9.8), `{main}/learning/RunController.java` (`POST /api/me/review-sessions`), `{test}/learning/ReviewSessionIT.java`
- **Subtasks:**
  - [ ] Up to 10 oldest entries through `PlayerContentQueries`; one per Madrid day (Q5), resume an unfinished one with `200`; `409 REVIEW_POOL_EMPTY` / `REVIEW_DONE_TODAY`; 15 Story Points and 1 Coffee Bean once per day; community challenges never enter.
- **Done when:** `./mvnw verify -Dit.test=ReviewSessionIT` passes: parallel starts → one run (`201` and `200`); a second call after leaving an unfinished review → `200`; a pool entry whose lesson went back to draft is not served or counted and returns after republishing; review answers earn base XP with no first-try bonus and extend the streak, and finishing the main phase pays 15 Story Points and 1 Coffee Bean (25.3); a new start the same Madrid day after that finished review → `409 REVIEW_DONE_TODAY` (D220), and the next Madrid day (fixed clock, with entries left in the pool) → `201`.
- [ ] **P4-14-L** (learn) Drill focus: why the review is a run mode and not its own entity.

### P4-15 Story beats
`feature` `area:content` `Q31`
- **Req:** 11.1, 11.4, 11.6, 11.7, 11.10, 27.3, 29.1
- **Design:** §10.8, §7.4 (StoryController), §10.6 ("Where bands are read")
- **Depends on:** P4-13
- **Files:** `{main}/content/StoryService.java`, `{main}/content/StoryController.java`, `{main}/content/dto/StoryBeatView.java`, `{test}/content/StoryServiceTest.java`, `{test}/content/StoryIT.java`
- **Subtasks:**
  - [ ] Pending beats in play order; `CHAPTER_START` pending once a lesson of the chapter is available; line resolution (recap after a test-out of the previous chapter, then band, then default) with the expression key (`pleased`, `worried`, `neutral`); `{username}` left for the client; `PUT …/seen` idempotent.
- **Done when:** `./mvnw test -Dtest=StoryServiceTest` passes the §24.1 cases (including the chapter 3 test-out on day one leaving the three `CHAPTER_END` beats in order) and `./mvnw verify -Dit.test=StoryIT` passes (`GET /api/me/story-beats?status=pending` for a new player returns the intro first; `PUT …/seen` twice → `204` both times). The task adds no request record, and `StoryIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (`status` other than `pending`, and `{beatId}`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P4-15-L** (learn) Drill focus: how reputation reaches the next beat's lines; what a test-out does to the story.

### P4-16 Problem reports
`feature` `area:learning` `Q1` `Q24`
- **Req:** 24.9, 34.18
- **Design:** §9.9, §6.6, §7.4 (ChallengeReportController)
- **Depends on:** P4-12
- **Files:** `{main}/learning/ChallengeReportController.java`, `{main}/learning/ChallengeReportService.java`, `{test}/learning/ChallengeReportIT.java`, `{main}/learning/dto/ProblemReportRequest.java`, `{test}/learning/dto/ProblemReportRequestValidationTest.java`
- **Done when:** `./mvnw verify -Dit.test=ChallengeReportIT` passes: `201` without `Location` (Q1) on an available lesson's challenge and on the last challenge of a completed failed test-out; `404` on a locked lesson's challenge, a draft and an unknown id; the 11th report in an hour → `429`. (The community cases are added in P6-04.) `ProblemReportRequestValidationTest` passes under `./mvnw test`, and `ChallengeReportIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (`{challengeId}`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P4-16-L** (learn) Drill focus: why the route answers `404` rather than `403` for challenges the player cannot see.

### P4-17 Profile edits and the player part of `GET /api/me`
`feature` `area:progression`
- **Req:** 12.1, 12.3, 10.4, 10.5, 21.5, 30.1, 30.3, 29.2
- **Design:** §7.4 (AccountController, `PATCH /api/me`, `MeResponse`), §7.3 (`PATCH /api/me` row), §10.7 (`PlayerDisplayService`), §20 (the unread count in `GET /api/me`), §3.3
- **Depends on:** P4-09, P2-09, P4-18 (`NotificationRepository` for the unread count)
- **Files:** `{main}/player/ProfileService.java`, `{main}/player/PlayerDisplayService.java`, `{main}/account/AccountController.java` (`PATCH /api/me`), `{main}/account/dto/MeResponse.java` (adds the player fields of §7.4, including `unreadNotificationCount` from `NotificationRepository.countByPlayerIdAndReadAtIsNull`, plus `alchemyUnlocked` and `alchemyTutorialDone`, which the alchemy tutorial reads (P8-12b; Questions for the author, entry 17); the panel's tutorial banner reads the onboarding step that §7.4 already lists (P8-04), `{test}/player/ProfileUpdateIT.java`, `{test}/player/PlayerDisplayServiceTest.java`, `{main}/account/dto/ProfileUpdateRequest.java`, `{test}/account/dto/ProfileUpdateRequestValidationTest.java`
- **Subtasks:**
  - [ ] Profile lock first, user lock only when the username changes; title must be owned (`409 TITLE_NOT_OWNED`); onboarding only forward; `alchemyTutorialDone` only `true`.
  - [ ] Display "username · Lv 18 · title line" (D173).
- **Done when:** `./mvnw verify -Dit.test=ProfileUpdateIT` passes (username change with the registration rules and `409`; a title not owned → `409`; onboarding backwards → `400`, while a `PATCH` naming the current step is accepted and changes nothing (it is not a move backwards, so a re-sent tutorial `PATCH` of P8-12b cannot fail); `PATCH /api/me {alchemyTutorialDone: true, onboardingStep: "DONE"}` from `ALCHEMY_TUTORIAL` sets both; `GET /api/me` for a player shows level, title line, XP to next level, streaks, reputation, wallet, today's goal progress, onboarding step, `alchemyUnlocked`, `alchemyTutorialDone` (`true` after `PATCH /api/me {alchemyTutorialDone: true}`) and `unreadNotificationCount`, which is 2 for a player with two unread and one read notification and 1 after one of them is marked read with `PATCH /api/me/notifications/{id}`), and `PlayerDisplayServiceTest` passes. `ProfileUpdateRequestValidationTest` passes under `./mvnw test`; the task adds no query or path rule (process rule "Request validation tests").
- [ ] **P4-17-L** (learn) Drill focus: why a sprite change must take the profile lock even though it touches no money.

### P4-18 Notifications
`feature` `area:progression`
- **Req:** 31.1, 31.2, 31.3
- **Design:** §20, §7.4 (NotificationController)
- **Depends on:** P2-01, P4-06
- **Files:** `{main}/notification/Notification.java` (mapped onto the V1 table), `NotificationType.java`, `NotificationRepository.java`, `NotificationService.java` (dedupe upsert), `NotificationController.java`, `NotificationPurgeJob.java` (the nightly purge of §20: read notifications older than 90 days), `{main}/reward/MilestoneService.java` (uses the service when there is no response), `{test}/notification/NotificationIT.java`, `{main}/notification/dto/NotificationUpdateRequest.java`, `{test}/notification/dto/NotificationUpdateRequestValidationTest.java`
- **Done when:** `./mvnw verify -Dit.test=NotificationIT` passes: two notifications with the same `dedupeKey` leave one row with the newer text; `PATCH {read: true}` sets `readAt` with the single-column `UPDATE` of §20; `{read: false}` → `400`; another player's id → `404`; `GET ?unread=true` filters; with a fixed clock the purge deletes a notification read 91 days ago and keeps an unread one of the same age. `NotificationUpdateRequestValidationTest` passes under `./mvnw test`, and `NotificationIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (`unread`, `page`, `size` and `{id}`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P4-18-L** (learn) Drill focus: why rewards outside a response become notifications; how the dedupe key aggregates royalties.

### P4-19 Anonymous sample challenge
`feature` `area:learning` `name`
- **Req:** 1.4, 3.5
- **Design:** §7.4 (SampleChallengeController), §9.3 (sample seed), §6.6, §21.3 (order 3)
- **Depends on:** P3-08, P3-06, P2-07
- **Files:** `{main}/learning/SampleChallengeController.java`, `{main}/learning/SampleChallengeCheck.java` (`StartupTask` order 3, not fatal), `{test}/learning/SampleChallengeIT.java`, `{main}/learning/dto/SampleAnswerRequest.java`, `{test}/learning/dto/SampleAnswerRequestValidationTest.java`
- **Done when:** `./mvnw verify -Dit.test=SampleChallengeIT` passes: anonymous `GET /api/public/sample-challenge` returns 1.1-01's view without answer data; a correct and a wrong answer return `{correct, explanation, correctAnswer}` and store nothing; the 21st answer in a minute from one IP → `429` (all 21 from one `ClientIps` address of their own, the other cases each from a fresh one); a misconfigured `destiny.sample-challenge` logs `ERROR` and both routes answer `404`. `SampleAnswerRequestValidationTest` passes under `./mvnw test`; the task adds no query or path rule (process rule "Request validation tests").
- [ ] **P4-19-L** (learn) Drill focus: why the sample can use a fixed shuffle seed.

### Phase 4 parallelism map

| Slot | Runs alone | Can run together |
|---|---|---|
| 1 | — | P4-01, P4-02, P4-03, P4-04, P4-05, P4-06 (pure classes and separate packages; may start during Phase 3) |
| 2 | — | P4-07 (catalog and seeder), P4-18 |
| 3 | — | P4-08 |
| 4 | — | P4-09 |
| 5 | — | P4-10, then P4-11 |
| 6 | — | P4-12 (the answer path), P4-17, P4-19 |
| 7 | — | P4-13 then P4-14 (both change `RunService`), P4-16 |
| 8 | — | P4-15 |

`RunService` is shared by P4-11, P4-12, P4-13 and P4-14, and `RunController` by P4-11, P4-12 and P4-14; they merge in that order; `AccountController` is shared by P2-09 and P4-17 (and later P7-03 and P7-04), which merge one after another.

## Phase 5 — Economy, alchemy, leaderboards, profiles and the blog backend

### P5-01 Shop
`feature` `area:economy`
- **Req:** 19.4, 19.5, 19.6, 19.7, 19.8, 19.9, 20.10, 10.3
- **Design:** §11.3, §11.1, §3.3, §6.6, §7.4 (ShopController)
- **Depends on:** P4-07, P4-05, P4-17 (the `PATCH /api/me` side of the §24.2 lost-update case)
- **Files:** `{main}/economy/ShopOffer.java`, `OfferKind.java`, `Purchase.java`, repositories, `ShopService.java`, `ShopController.java`, `dto/PurchaseResponse.java`, `{test}/economy/ShopIT.java`, `{main}/economy/dto/PurchaseRequest.java`, `{test}/economy/dto/PurchaseRequestValidationTest.java`
- **Subtasks:**
  - [ ] Purchase limit of §6.6 (30 per minute per player) checked before the transaction.
  - [ ] Profile lock, active offer (`404`), `Math.multiplyExact`, `409 INSUFFICIENT_STORY_POINTS`, debit and credit or new `OwnedDeskItem` (`SHOP`) in one transaction; quantity 1–99 for materials, 1 for items; no sell-back, trade or gift route exists.
- **Done when:** `./mvnw verify -Dit.test=ShopIT` passes: two parallel purchases with funds for one → exactly one `201`; `PATCH /api/me` racing a purchase keeps both writes (§24.2 lost-update case); a destroyed item's kind can be bought again at `+0`; `GET /api/me/purchases/{id}` of another player → `404`; the 31st purchase by one player in a minute → `429 RATE_LIMITED` and the wallet is unchanged by it. `PurchaseRequestValidationTest` passes under `./mvnw test`, and `ShopIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (`page` and `size` of `GET /api/me/purchases`, and `{purchaseId}`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P5-01-L** (learn) Drill focus: how the profile lock stops double spending; why there is no sell route.

### P5-02 Odds and outcome rules
`feature` `area:alchemy` `Q29` `Q30`
- **Req:** 20.4, 20.5, 20.6, 20.7, 20.8, 20.9, 20.11, 20.15, 20.17, 14.2, 18.6
- **Design:** §12.1, §12.2 (step 9), §22.2
- **Depends on:** P1-03, P8-11 (the roll port is the first alchemy task, §13.6, so it comes before the alchemy backend)
- **Files:** `{main}/alchemy/OddsCalculator.java`, `{main}/alchemy/AlchemyProperties.java` (15 rows, base 1–9 900 non-increasing, costs non-decreasing), `{main}/alchemy/EnhancementOutcome.java`, `{main}/alchemy/OutcomeRules.java`, `{test}/alchemy/OddsCalculatorTest.java`, `{test}/alchemy/EnhancementOutcomeTest.java`
- **Done when:** `./mvnw test -Dtest='OddsCalculatorTest,EnhancementOutcomeTest'` passes: every table row, the 20-stack cap, the Lucky Commit, the 99% ceiling, the integer expression against the §22.4 table; 200 000 rolls at 20% and 3% within 4 standard deviations using the real `SecureRandom`; every band × duck × outcome with failstack changes; a duck on `+1`–`+3` → `DUCK_NOT_APPLICABLE` (Q29).
- [ ] **P5-02-L** (learn) Drill focus: compute a chance in basis points by hand; why integer arithmetic.

### P5-03 Enhancement quote, attempt and history
`feature` `area:alchemy` `Q29` `Q30`
- **Req:** 20.1, 20.3, 20.5, 20.6, 20.9, 20.11, 20.12, 20.13, 20.14, 20.16, 21.8, 28.9, 10.9
- **Design:** §12.2, §12.3, §12.4, §7.4 (EnhancementController), §3.3
- **Depends on:** P5-02, P4-08, P5-01, P4-17 (the sprite `PATCH /api/me` of the §24.2 lost-update case)
- **Files:** `{main}/alchemy/EnhancementAttempt.java`, `EnhancementAttemptRepository.java`, `EnhancementService.java`, `EnhancementController.java`, `dto/QuoteResponse.java`, `dto/EnhancementResult.java`, `{main}/alchemy/AnnouncementRule.java` (pure: which `AnnouncementKind`, if any, an outcome posts, §12.2 step 11), `{main}/leaderboard/Announcement.java`, `AnnouncementKind.java`, `AnnouncementRepository.java`, `{test}/alchemy/AnnouncementRuleTest.java`, `{test}/alchemy/EnhancementIT.java`, `{main}/alchemy/dto/EnhancementRequest.java`, `{test}/alchemy/dto/EnhancementRequestValidationTest.java`
- **Subtasks:**
  - [ ] Steps 1–7 and 9–12 of §12.2, and step 8's random branch (the presenter branch of step 8 is P5-04's): rate limit, `ALCHEMY_LOCKED`, item lock, `MAX_LEVEL`, `DUCK_NOT_APPLICABLE`, `INSUFFICIENT_MATERIALS`, `CHANCE_CHANGED`, every placed material spent (Q30), `SecureRandom` roll, apply, record, announcement through `AnnouncementRule`, milestones; the all-time record on the profile.
  - [ ] `QuoteResponse.failureBand` is `KEPT`, `RESET` or `DESTROYED` (the §22.2 "Failure without a Rubber Duck" column), the strings the ported scene already reads (P8-11). `QuoteResponse` also carries `baseChanceBasisPoints`, the §22.2 base chance of the target read from `destiny.alchemy.levels`, so the alchemy box can show the "base" part of its breakdown (§13.1; Questions for the author, entry 21); the total the player confirms stays `chanceBasisPoints`, and no client computes anything from the base.
  - [ ] The roll itself is never seeded in a test (D36, §3.3); the announcement branches are covered by the pure `AnnouncementRuleTest`, and the IT checks the wiring against whatever outcome each real roll produced.
- **Done when:** `./mvnw test -Dtest=AnnouncementRuleTest` passes (a success to `+13` or higher → `REACHED`; a destruction of an item that was at `+13` or higher → `LOST`; a success to `+12`, a failure that keeps the item and a destruction at `+12` → none, 21.8), and `./mvnw verify -Dit.test=EnhancementIT` passes: two parallel enhancements on one item → materials debited once per accepted attempt and no attempt on a destroyed item; an equipped item destroyed leaves its slot empty; an equip racing a destroying enhancement → item stays destroyed and unequipped, equip `404`; a sprite `PATCH` racing an enhancement keeps both writes; `GET /api/me/enhancements` lists newest first; the 61st enhancement attempt by one player within a minute (quick-roll targets with materials granted directly, §6.6) → `429 RATE_LIMITED`, checked before the transaction, with no attempt row added and the wallet and item unchanged; a `+15` item → `409 MAX_LEVEL` and an attempt short of Coffee Beans → `409 INSUFFICIENT_MATERIALS`, each with the wallet, the failstacks and the item unchanged and no attempt row (20.13); over a series of attempts on `+12` and `+13` items (materials set up directly), each recorded attempt adds exactly the announcement `AnnouncementRule` gives for its outcome and the others add none; the quote for a `+0`, a `+3` and a `+9` item (targets `+1`, `+4` and `+10`, no failstacks, no Lucky Commit) answers `failureBand` `KEPT`, `RESET` and `DESTROYED` and `baseChanceBasisPoints` 9500, 6500 and 2000 (§22.2); a player who has not passed a lesson (`alchemyUnlocked = false`) gets `403 ALCHEMY_LOCKED` on `POST /api/me/enhancements` and on the quote, with no attempt row and the wallet, failstacks and item unchanged (Req 20.2); `EnhancementIT` runs with the same `@Primary` seeded `RandomSource` bean as `LessonResultIT` and asserts that `EnhancementService`'s random source is a `SecureRandomSource` (its constructor parameter type, read by reflection), so seeding drops never seeds the roll (D36). `EnhancementRequestValidationTest` passes under `./mvnw test`, and `EnhancementIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (the quote's `ownedItemId`, `useLuckyCommit` and `useRubberDuck`, `page` and `size` of `GET /api/me/enhancements`, and `{attemptId}`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P5-03-L** (learn) Drill focus: why the outcome is saved before any animation; trace a destruction through every row it changes.

### P5-04 Presenter switch
`feature` `area:alchemy` `name`
- **Req:** 17.7, 13.6
- **Design:** §12.5, §12.2 (step 8, presenter branch), §7.4 (PresenterController), §19.4
- **Depends on:** P5-03, P2-13
- **Files:** `{main}/alchemy/PresenterOverride.java`, `{main}/alchemy/PresenterController.java` (both `@Profile("local")` and `@ConditionalOnProperty("destiny.demo.presenter-switch.enabled")`; setting an outcome records an audit entry), `{main}/alchemy/EnhancementService.java` (injects `Optional<PresenterOverride>`, empty outside `local`; step 8 uses and removes a held outcome with `forced = true` before falling back to the random roll), `{test}/alchemy/PresenterIT.java`, `{main}/alchemy/dto/PresenterOutcomeRequest.java`, `{test}/alchemy/dto/PresenterOutcomeRequestValidationTest.java`
- **Done when:** `./mvnw verify -Dit.test=PresenterIT` passes: in `local` a set outcome is used once with `forced = true` and removed, and setting it leaves one audit entry with its `AuditAction` and the target player's id; unknown username → `404`; in `test` and `prod` the routes are `404`; P2-10's check refuses `prod` with the switch on. `PresenterOutcomeRequestValidationTest` passes under `./mvnw test`, and `PresenterIT` checks the path rule it adds: a malformed `{username}` (for example `a-b`) answers `404` (§7.3) (process rule "Request validation tests").
- [ ] **P5-04-L** (learn) Drill focus: the double gate and why `prod` refuses to start with it.

### P5-05 Leaderboards and the announcement feed
`feature` `area:leaderboard` `Q23`
- **Req:** 21.1, 21.2, 21.3, 21.4, 21.5, 21.7, 21.8, 13.7, 3.6, 22.2
- **Design:** §14.1, §14.2, §14.3, §7.4 (LeaderboardController)
- **Depends on:** P5-03, P4-09, P4-12 (capped answers for the tie-break case)
- **Files:** `{main}/leaderboard/LeaderboardService.java` (native SQL with window functions), `{main}/leaderboard/LeaderboardCache.java`, `{main}/leaderboard/LeaderboardController.java`, `{main}/leaderboard/dto/*`, `{test}/leaderboard/LeaderboardIT.java`
- **Subtasks:**
  - [ ] Cache each board's ranked list for 10 seconds (§14.1, §14.2) in `LeaderboardCache`, a component that wraps a Caffeine `Cache` (`expireAfterWrite` 10 s, one entry per board and week) with `get(key, loader)` and `invalidateAll()`, the same direct use of Caffeine as P2-06 and P2-07, so `pom.xml` gains no cache starter; the viewer's own rank is computed per request. `LeaderboardIT` calls `invalidateAll()` on the injected bean in `@BeforeEach`, so its cases never read a board cached by an earlier case.
- **Done when:** `./mvnw verify -Dit.test=LeaderboardIT` passes the §24.2 weekly-board cases (admin, disabled and opted-out players not ranked; the opted-out player still gets their own rank; tie-break by the earlier `MAX(lastXpAt)` with capped answers not moving it; zero-XP players absent and `me` `null`), the alchemy board ranks owned non-destroyed items with the earlier `levelReachedAt` winning ties, a player whose best item is `+0` is absent from the Alchemy board and gets `me: null`, both boards cap at 50, a second read within 10 seconds of a change returns the cached board and a read after the cache is cleared shows the change, and announcements show "Someone" for opted-out and promoted players and "Former player" for deleted ones.
- [ ] **P5-05-L** (learn) Drill focus: read the window-function query aloud; why boards query live data.

### P5-06 Weekly close and feed pruning
`feature` `area:leaderboard` `Q10`
- **Req:** 21.6, 31.1, 21.4
- **Design:** §14.4, §14.3, §3.3 ("Scheduling")
- **Depends on:** P5-05, P4-18
- **Files:** `{main}/leaderboard/WeeklyAward.java`, `WeeklyAwardRepository.java`, `WeeklyCloseJob.java` (Monday 00:05 Madrid, catch-up on `ApplicationReadyEvent`), `AnnouncementPruneJob.java` (nightly, keeps the newest 50, §14.3), `{test}/leaderboard/WeeklyCloseIT.java`
- **Done when:** `./mvnw verify -Dit.test=WeeklyCloseIT` passes: a second run does nothing; the top 3 of the published board get "Employee of the Week" (`timesEarned` rises on a repeat win) and a notification; a week with no XP gets a `WeeklyAward` and no badge; with activity starting 20 weeks ago the startup run processes exactly the 12 most recent closed weeks, oldest first; with 51 announcements the prune deletes exactly the oldest one.
- [ ] **P5-06-L** (learn) Drill focus: what makes the job idempotent; why catch-up is bounded.

### P5-07 Public profiles (API)
`feature` `area:leaderboard`
- **Req:** 22.1, 22.4, 13.7, 3.4, 3.5
- **Design:** §14.5, §7.4 (PublicProfileController)
- **Depends on:** P5-03, P4-17
- **Files:** `{main}/player/PublicProfileController.java`, `{main}/player/PublicProfileService.java`, `{main}/player/dto/PublicProfileResponse.java`, `{test}/player/PublicProfileIT.java`
- **Done when:** `./mvnw verify -Dit.test=PublicProfileIT` passes: anonymous `GET /api/players/{username}` shows username, sprite, level label, title line, badges, equipped desk with levels and glow tiers, and the all-time record, never an email; an opted-out player, an admin and a malformed username → `404`.
- [ ] **P5-07-L** (learn) Drill focus: why an opted-out profile is `404` rather than `403`.

### P5-08 Blog backend
`feature` `area:blog-seo`
- **Req:** 15.2, 15.3, 15.6, 15.7, 15.8, 15.9
- **Design:** §16.1, §16.2, §7.4 (AdminBlogPostController), §4.2 (view E)
- **Depends on:** P3-02, P2-13
- **Files:** `{main}/blog/BlogPost.java`, `PostStatus.java`, `BlogPostRepository.java`, `MarkdownRenderer.java` (commonmark + GFM tables + OWASP policy of §16.2), `BlogService.java`, `AdminBlogPostController.java`, `{test}/blog/MarkdownRendererTest.java`, `{test}/blog/AdminBlogIT.java`
- **Done when:** `./mvnw test -Dtest=MarkdownRendererTest` passes (known XSS payloads stripped; headings, lists, code, tables and relative links kept, links get `rel="nofollow noopener"`) and `./mvnw verify -Dit.test=AdminBlogIT` passes (full CRUD with `201` and `Location`, `409 SLUG_TAKEN`, a 100 000-character body of 3-byte characters accepted both as raw UTF-8 and with every character sent as a `\uXXXX` escape (about 602 KB, under the 1 MiB admin limit, §24.3), every write audited). The task adds no request record (`BlogPostRequest` and its `BlogPostRequestValidationTest` are P3-02's), and `AdminBlogIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (`status`, `page`, `size` and `{id}`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P5-08-L** (learn) Drill focus: render and sanitise on the server, at save for posts and at serve time for concepts; why `th:utext` is safe only for output of `MarkdownRenderer`.

### Phase 5 parallelism map

| Slot | Runs alone | Can run together |
|---|---|---|
| 0 | — | P8-01 then P8-11 (both listed in Phase 8; the roll port is the first alchemy task, §13.6, and needs only P2-11, P2-12, P2-14 and P9-01, so it may run as early as Phase 3) |
| 1 | — | P5-02 (pure; after P8-11), P5-08 (blog package only), P5-01 |
| 2 | — | P5-03 |
| 3 | — | P5-04, P5-05, P5-07 |
| 4 | — | P5-06 |

Slot 1 starts once P8-11 is merged. P8-21 (listed in Phase 8) runs whenever the author's A-10 is in and P8-11 is merged, beside any slot of this phase, because its only code file is `roll-tuning.js`; A-10 needs no task and can be done any time on the prototype, so no slot waits for it. P8-11 and P8-21 carry the `demo` label: they take the Compose demo one at a time with any other `demo` task running then; their code work still runs in parallel (process rule "Single-seat resources").

## Phase 6 — Community challenges and AI

### P6-01 Community entities and the link detector
`feature` `area:community`
- **Req:** 34.2, 34.17, 34.16
- **Design:** §15.1, §4.2 (view E), §4.5 (read-only vote columns), §7.3 (community submission row)
- **Depends on:** P3-02, P4-04
- **Files:** `{main}/community/CommunityChallenge.java`, `CommunityStatus.java`, `CommunitySubmission.java`, `SubmissionStatus.java`, `AiPrecheck.java`, `PrecheckStatus.java`, `PrecheckVerdict.java`, `CommunityVote.java`, `CommunitySolve.java`, `RoyaltyState.java`, `CommunityRoyaltyCounter.java`, repositories with lock finders, `CommunityLinkDetector.java`, `dto/CommunitySubmissionRequest.java`, `{test}/community/CommunityLinkDetectorTest.java`, `{test}/community/CommunityMappingIT.java`, `{test}/community/dto/CommunitySubmissionRequestValidationTest.java`
- **Done when:** `./mvnw test -Dtest=CommunityLinkDetectorTest` passes the §24.1 table (generics and comparisons accepted; HTML tags, URLs, `www.example.com`, Markdown links and images refused with `LINKS_NOT_ALLOWED` naming the field; `www.` alone accepted) and `./mvnw verify -Dit.test=CommunityMappingIT` passes (an entity status change after a concurrent vote leaves `up_votes` at 1). `CommunitySubmissionRequestValidationTest` passes under `./mvnw test`; the task adds no query or path rule (process rule "Request validation tests").
- [ ] **P6-01-L** (learn) Drill focus: why vote counters are not writable through the entity; why links are refused in code too.

### P6-02 Submitting and revising
`feature` `area:community`
- **Req:** 34.1, 34.2, 34.3, 34.7, 34.13, 34.16, 3.4
- **Design:** §15.2, §3.3, §6.6, §7.4 (CommunityAuthoringController)
- **Depends on:** P6-01, P4-17
- **Files:** `{main}/community/CommunitySubmissionService.java`, `CommunityAuthoringController.java`, `SubmissionContentChangedEvent.java`, `dto/MyCommunityChallenge.java`, `{test}/community/SubmissionIT.java`
- **Subtasks:**
  - [ ] Level 10 (`403 COMMUNITY_LOCKED`); profile lock, then entry and latest submission, then count pending (≤ 3, `409 TOO_MANY_PENDING`); both confirmations with `licenseAcceptedAt`; `PUT` on a pending submission replaces its content (also a type change) and increments `contentVersion`; `PUT` on an approved entry creates a new revision while the live one stays; shared 10-per-hour bucket; the event after commit.
- **Done when:** `./mvnw verify -Dit.test=SubmissionIT` passes: 5 parallel `POST`s by a player with 2 pending → one `201`, four `409`; a level-9 player → `403`; a type change on a pending submission points at a new `Challenge` row and the old one is gone; a `POST` and a `PUT` with `type: WORKPLACE_SCENARIO` → `400 VALIDATION_FAILED` naming `type`, and nothing stored (34.2); the 11th create or edit in an hour → `429`; a submission with every field at its maximum length in 3-byte characters is accepted both sent raw and sent `\uXXXX`-escaped, and stays under the 64 KiB body limit (§24.3); a `PUT` on an entry whose latest submission was rejected → `409 REJECTED_FINAL` and nothing changes. The task adds no request record (`CommunitySubmissionRequest` and its `CommunitySubmissionRequestValidationTest` are P6-01's), and `SubmissionIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (`{id}`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P6-02-L** (learn) Drill focus: why the pending count is safe only under the profile lock; what stays live during a re-review.

### P6-03 Admin review of submissions
`feature` `area:community` `Q4`
- **Req:** 34.6, 34.8, 34.11, 34.1, 31.1, 13.6
- **Design:** §15.3, §3.3, §7.4 (AdminCommunityController, submissions routes)
- **Depends on:** P6-02, P2-13, P4-18
- **Files:** `{main}/community/CommunityReviewService.java`, `{main}/community/AdminCommunityController.java` (queue, detail, decisions), `{test}/community/ReviewDecisionIT.java`, `{main}/community/dto/DecisionRequest.java`, `{test}/community/dto/DecisionRequestValidationTest.java`
- **Subtasks:**
  - [ ] `READ_COMMITTED`; scalar author id, author profile lock, submission lock, `contentVersion` check (`409 SUBMISSION_CHANGED`), `NOT_PENDING`; approve (first approval publishes, 200 Story Points once (Q4 a), Contributor milestones), reject with reason, request changes; notification and audit entry each.
- **Done when:** `./mvnw verify -Dit.test=ReviewDecisionIT` passes the §24.2 review-race cases (approval with the old version → `409` and nothing changed; the new version succeeds) and the 50-round `PUT`-versus-approval run without MySQL 1213; the first approval of a new entry sets it `PUBLISHED`, pays its author exactly 200 Story Points (34.8, Q4 a), grants the Contributor badge of the 1-approved-challenge milestone (34.11) and creates one notification for the author (31.1); a second approval of a revision swaps the live content and pays nothing, grants nothing more and still notifies; rejecting a first submission with a reason sets the submission `REJECTED` with the reason in `reviewerNote` and the entry `REJECTED`, rejecting a revision of a published entry sets only that submission `REJECTED` and leaves the live version as it was, and requesting changes sets the submission `CHANGES_REQUESTED` with the reason in `reviewerNote` (34.6, §15.3), each creating one notification for the author and changing no wallet; each approval, rejection and change request leaves one audit entry with its `AuditAction` and target (13.6). `DecisionRequestValidationTest` passes under `./mvnw test`, and `ReviewDecisionIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (`status`, `page`, `size` and `{id}`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P6-03-L** (learn) Drill focus: why the decision carries the reviewed version; the lock order across author, submission and entry.

### P6-04 Library and solving
`feature` `area:community` `Q4` `Q23`
- **Req:** 34.4, 34.9, 34.10, 34.12, 34.15, 34.18, 9.1, 25.1, 21.2, 6.8
- **Design:** §15.4 (library, answer transaction), §9.3 (per-player seed), §9.9, §6.6, §7.4 (CommunityLibraryController)
- **Depends on:** P6-03, P3-08, P4-09, P4-16
- **Files:** `{main}/community/CommunityLibraryService.java`, `CommunitySolveService.java`, `CommunityLibraryController.java` (list, detail, answers), `CommunitySolvedEvent.java`, `dto/CommunityChallengeView.java`, `{test}/community/SolveIT.java`, `{main}/learning/ChallengeReportService.java` (community challenges: the live content `201`, a superseded revision `404`, §9.9), `{test}/learning/ChallengeReportIT.java` (the community cases), `{main}/community/dto/CommunityAnswerRequest.java`, `{test}/community/dto/CommunityAnswerRequestValidationTest.java`
- **Subtasks:**
  - [ ] Filters by topic and difficulty, `promptPreview`, author display or "Former player", `% liked`, `solvedByMe`.
  - [ ] Profile lock, entry, `CHALLENGE_CHANGED`, grading with the per-player seed, `Attempt` context `COMMUNITY`, first correct solve of someone else's challenge: XP with bonus, 3 Story Points, no drops, streak; own challenge earns nothing; never enters the review pool; royalty eligibility decided at the solve (account at least 7 days old, level 5 or higher, role `PLAYER`, not the author, §15.4).
  - [ ] Community answers take a token from the same per-player answer bucket of §6.6 as run and review answers (30 per minute), checked before the transaction.
- **Done when:** `./mvnw verify -Dit.test=SolveIT` passes: an answer naming the previous live version → `409` with the new view and nothing recorded; two parallel correct first answers → one solve, XP and 3 Story Points once; solving one's own challenge pays nothing and does not extend the streak; with a fixed clock, a first correct solve by a 6-day-old account and one by a level-4 player are stored `NOT_DUE` and publish no `CommunitySolvedEvent`, while a 7-day-old level-5 solver's is stored `DUE` (34.9); no community solve changes the solver's materials (no drops, 34.12); the 31st answer in a minute by one player, counting run answers and community answers together, → `429 RATE_LIMITED`; and `./mvnw verify -Dit.test=ChallengeReportIT` passes with its community cases (a problem report on the live content → `201`, on a superseded revision → `404`). `CommunityAnswerRequestValidationTest` passes under `./mvnw test`, and `SolveIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (`topic`, `difficulty`, `page`, `size` and `{id}`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P6-04-L** (learn) Drill focus: why the solve transaction never touches the author's row.

### P6-05 Royalties
`feature` `area:community` `Q26`
- **Req:** 34.9, 34.10, 31.1
- **Design:** §15.4 (royalty steps 1–3), §3.3, §23
- **Depends on:** P6-04
- **Files:** `{main}/community/RoyaltyListener.java`, `{main}/community/RoyaltyExecutorConfig.java` (2 threads, queue 1 000, prefix `royalty-`), `{main}/community/RoyaltyService.java` (`pay` at `READ_COMMITTED`), `{main}/community/RoyaltyRetryJob.java` (03:45 Madrid and at startup; retry window: `solvedDay` from today minus 2 days to today, three game days, §15.4 step 3), `{test}/community/RoyaltyIT.java`
- **Done when:** `./mvnw verify -Dit.test=RoyaltyIT` passes every royalty case of §24.2 (A and B solving each other's 50 challenges in parallel, 50 royalties each, no 1213; 12 solvers on one day → 10 paid and 2 `CAP_REACHED`; a thrown `pay` leaves `DUE` and the retry pays with the solve day's counter after midnight; the latch double-pay case pays once; two same-day solves → one notification counting 2; `@@transaction_isolation` reads `READ-COMMITTED`; a solve answered while the author's profile is locked returns within 1 s).
- [ ] **P6-05-L** (learn) Drill focus: why the royalty runs after commit on its own thread; why `pay` re-reads the solve under the lock.

### P6-06 Votes and admin powers over entries
`feature` `area:community` `Q28`
- **Req:** 34.5, 34.14, 34.15, 13.6
- **Design:** §15.4 (votes), §15.5, §4.4 (`promotedFrom`), §7.4 (vote route, admin community-challenges routes), §19.4
- **Depends on:** P6-04, P7-06
- **Files:** `{main}/community/CommunityVoteService.java`, `{main}/community/CommunityLibraryController.java` (`PUT …/votes/me`), `{main}/community/CommunityAdminService.java` (list, detail, status, promotion), `{main}/community/AdminCommunityController.java` (entry routes), `{test}/community/VoteAndAdminIT.java`, `{main}/community/dto/VoteRequest.java`, `{main}/community/dto/EntryStatusRequest.java`, `{main}/community/dto/PromotionRequest.java`, `{test}/community/dto/VoteRequestValidationTest.java`, `{test}/community/dto/EntryStatusRequestValidationTest.java`, `{test}/community/dto/PromotionRequestValidationTest.java`
- **Subtasks:**
  - [ ] Vote: profile lock, entry `FOR UPDATE`, `OWN_CHALLENGE` / `NOT_SOLVED` / `ALREADY_VOTED`, insert, atomic counter `UPDATE`.
  - [ ] Unpublish and republish (`NOT_PUBLISHED` for never-approved entries; a no-op for the same value), notification `CHALLENGE_UNPUBLISHED`; promotion copies the live content into an official lesson with `promotedFrom` and renders "Contributed by {username}, CC BY-SA 4.0" from the entry's current author (Q28).
- **Done when:** `./mvnw verify -Dit.test=VoteAndAdminIT` passes: 20 parallel up-votes → `up_votes = 20`, no 1213; a vote during an approval's entry lock is counted; unpublish racing a revision approval keeps both; a promotion → `201` with `Location: /api/admin/challenges/{newId}` and the attribution line; each unpublish, republish and promotion leaves one audit entry with its `AuditAction` and the entry's id. `VoteRequestValidationTest`, `EntryStatusRequestValidationTest` and `PromotionRequestValidationTest` pass under `./mvnw test`, and `VoteAndAdminIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (`status`, `topic`, `query`, `page` and `size` of `GET /api/admin/community-challenges`, and `{id}`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P6-06-L** (learn) Drill focus: why the vote takes the exclusive entry lock before inserting; how attribution follows a rename or deletion.

### P6-07 AI provider configuration and chat memory
`feature` `area:ai` `Q27` `name` `solo` (only when the property-name check edits `application.yml`)
- **Req:** 16.2, 16.5, 16.6, 17.1, 17.2
- **Design:** §17.1, §17.2 ("The memory repository writes a diff"), §17.4
- **Depends on:** P1-02, P4-04
- **Files:** `{main}/mentor/AiConfig.java` (provider `ollama` / `openai` / `none`, timeout on both clients, no retries, `think: false`, `keep-alive`), `{main}/mentor/AiAvailability.java`, `{main}/mentor/MentorConversation.java`, `{main}/mentor/MentorMessage.java`, `{main}/mentor/MentorRole.java`, repositories, `{main}/mentor/JpaChatMemoryRepository.java` (`Propagation.MANDATORY`, diff write by metadata id), `{main}/mentor/ChatMemoryConfig.java` (`MessageWindowChatMemory`, 20 messages, `@SuppressWarnings("removal")`), `{test}/mentor/JpaChatMemoryRepositoryIT.java`, `{res}/application.yml` (only if the property-name check below finds a different name; `solo`)
- **Subtasks:**
  - [ ] Read against the Spring AI 2.1.0 jars: `ChatClient`, `ChatMemory`, `MessageWindowChatMemory`, `ChatMemoryRepository.saveAll`, message metadata, `@Tool`, `ToolContext`, the `spring.ai.model.chat` property name; record what was read in the commit message, and correct `application.yml` (as a separate `solo` commit) if the name differs.
  - [ ] `openai` without a key stops the start with a clear message; an unreachable model is "unavailable" for 30 s.
- **Done when:** `./mvnw verify -Dit.test=JpaChatMemoryRepositoryIT` passes the memory-diff cases of §24.2 (an 8-day-old message keeps its `createdAt` and `position`; the 20-message window evicts exactly the oldest turn; the same question twice is stored twice; two parallel replies both stored; purge versus eviction on one row with no exception and no re-insert), and `./mvnw verify` passes with `DESTINY_AI_PROVIDER=none`.
- [ ] **P6-07-L** (learn) Drill focus: what `MessageWindowChatMemory` does; why `saveAll` writes a diff; why the API is deprecated and what we chose (Q27).

### P6-08 Mentor context, tools and prompt
`feature` `area:ai` `Q2` `Q24`
- **Req:** 16.1, 16.3, 6.8
- **Design:** §17.2 ("What the mentor sees", tools, "Past attempts are rendered by content", output handling), §9.3
- **Depends on:** P6-07, P3-07, P4-12
- **Files:** `{main}/mentor/MentorContextAssembler.java`, `{main}/mentor/AttemptRenderer.java`, `{main}/mentor/MentorTools.java` (`getConceptExplanation(lessonSlug)`, `getMyRecentAttempts()`), `{res}/prompts/mentor-system.st` (Ruth's persona and hard limits from `docs/story.md`, "The mentor's AI persona"; no username sent), `{test}/mentor/MentorContextAssemblerTest.java`, `{test}/mentor/MentorPromptTest.java`
- **Done when:** `./mvnw test -Dtest='MentorContextAssemblerTest,MentorPromptTest'` passes every §24.1 case for them (no answer data or `optionId`/`fixOptionId`/`lineKey` in the prompt or any tool result, for every seed challenge; past attempts by content across seeds; the "earlier version (not shown)" rendering after an admin edit; options labelled `A.`, `B.` in displayed order; the template contains the hard limits).
- [ ] **P6-08-L** (learn) Drill focus: how the mentor can help without ever seeing the key; why attempts are rendered by content and version.

### P6-09 Mentor service, routes and retention
`feature` `area:ai` `Q1` `Q2` `Q24`
- **Req:** 16.3, 16.4, 16.5, 16.6, 6.12
- **Design:** §17.2 (`MentorService.reply` steps 1–4, access table, retention), §6.6, §7.4 (MentorController), §3.3
- **Depends on:** P6-08
- **Files:** `{main}/mentor/MentorService.java`, `{main}/mentor/MentorController.java`, `{main}/mentor/MentorPurgeJob.java` (03:30 Madrid), `{test}/mentor/MentorAccessTest.java`, `{test}/mentor/MentorServiceIT.java`, `{main}/mentor/dto/MentorMessageRequest.java`, `{test}/mentor/dto/MentorMessageRequestValidationTest.java`
- **Subtasks:**
  - [ ] Access table (lesson, replay and review runs and unlocked lessons; `409 MENTOR_NOT_AVAILABLE` in test-outs; `403` on a locked lesson); quota reservation under run, profile and `DailyActivity` locks with refund on failure; `mentorUsed` forfeits the bonus (Q2); model call outside any transaction; `recordExchange` at `READ_COMMITTED`.
- **Done when:** `./mvnw test -Dtest=MentorAccessTest` and `./mvnw verify -Dit.test=MentorServiceIT` pass (stubbed `ChatModel`): a throwing model refunds the quota and restores `mentorUsed`; the 21st message of the day → `429 MENTOR_DAILY_LIMIT`; the 6th message within a minute → `429 RATE_LIMITED` (the per-minute limit of §6.6, checked before the quota is reserved, so it costs no daily message); a mentor message and an answer on one item in parallel complete without deadlock; in each of 50 rounds, each round creates 10 new players with consecutive ids, who send their first mentor message on one lesson in parallel, with no MySQL 1213 or 1062 (the first `MentorConversation` rows of §24.2); the nightly purge deletes messages older than 7 days, then deletes a conversation whose last message was purged (one conversation per transaction, its row locked first, §17.2) and keeps one that still has a newer message; the 2 s timeout against a silent socket → `503 AI_UNAVAILABLE` (Q1) within 5 s with exactly one request. **Merge gate:** this branch merges to `main` only after P6-11 passes on a branch that contains it (§17.4: the latency criterion holds before the AI feature is merged). `MentorMessageRequestValidationTest` passes under `./mvnw test`, and `MentorServiceIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (`{lessonId}`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P6-09-L** (learn) Drill focus: why the model call happens outside the transaction; trace a refund; why the purge removes empty conversations one at a time under the conversation's lock.

### P6-10 AI pre-check of submissions
`feature` `area:ai` `Q1`
- **Req:** 16.2, 16.6, 34.6
- **Design:** §17.3, §15.2 (event), §7.4 (`POST …/prechecks`), §23
- **Depends on:** P6-07, P6-03
- **Files:** `{main}/mentor/PrecheckQueue.java`, `{main}/mentor/PrecheckService.java` (`request`, check with structured output into a record, `store`, `markUnavailableCurrent`), `{main}/mentor/PrecheckListener.java`, `{main}/community/AdminCommunityController.java` (`POST …/prechecks`, `202`), `{test}/mentor/PrecheckQueueTest.java`, `{test}/mentor/PrecheckIT.java`
- **Done when:** `./mvnw test -Dtest=PrecheckQueueTest` passes every row of the §17.3 table and the §24.1 cases, and `./mvnw verify -Dit.test=PrecheckIT` passes: 5 rapid `PUT`s cause at most 2 model calls and the stored result is for the last version; a result for an older version is discarded; a pending pre-check is run after a restart; a silent provider → `UNAVAILABLE` within 5 s. **Merge gate:** as for P6-09, this branch merges to `main` only after P6-11 passes on a branch that contains it. The task adds no request record, and `PrecheckIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (`{id}`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P6-10-L** (learn) Drill focus: the queue's four states; why a burst of edits costs two calls.

- [ ] **A-12** (only if the build machine is not demo-class hardware; Questions for the author, entry 10) Run the AI latency measurement of P6-11 on a machine matching design §17.4 (4 cores, 16 GB, no GPU) and report the times. `author` · **Blocks:** P6-11.

### P6-11 AI latency check on demo hardware (merge gate for P6-09 and P6-10)
`test` `area:ai` `solo` (only when the model change edits `docker-compose.yml` and `application.yml`)
- **Req:** 17.1, 17.2, 16.6
- **Design:** §17.4 ("Demo hardware and the latency criterion"), §24.2 (optional `ollama` test)
- **Depends on:** P6-09 and P6-10 green on their own branches (not yet merged), P1-05; A-12 if this machine is not demo-class (Questions for the author, entry 10)
- **Files:** `{test}/mentor/OllamaLatencyIT.java` (tagged `@Tag("ollama")`, so the default build skips it, P1-01), `docs/checklists/ai-latency.md`; only if the default model changes: `docker-compose.yml` and `{res}/application.yml` (`solo`)
- **Subtasks:**
  - [ ] Make `feat/P6-11-ai-latency` from `main`, merge the P6-09 and P6-10 branches into it with `--no-ff`, and measure there.
  - [ ] If `qwen3:4b` misses either target, make `qwen3:1.7b` the default in `docker-compose.yml` and `application.yml` and measure again; P10-12's README then names `qwen3:1.7b` as the default model.
  - [ ] If `qwen3:1.7b` also misses, stop: record both measurements in `docs/checklists/ai-latency.md` and raise A-17; P6-09, P6-10 and P6-11 do not merge until the author has decided.
- **Done when:** with the model loaded and thinking off on a 4-core, 16 GB, GPU-less machine, a mentor reply that makes one tool call finishes within 30 s and a pre-check within 60 s (`./mvnw verify -Pollama -Dit.test=OllamaLatencyIT -Dtest=none -Dsurefire.failIfNoSpecifiedTests=false`, the profile of P1-01), recorded in `docs/checklists/ai-latency.md` with the model used; then P6-09, P6-10 and P6-11 merge to `main` in that order, and `./mvnw verify` (which runs no `ollama` test) is green after each merge.

- [ ] **A-17** (only if P6-11 raises it) Both `qwen3:4b` and `qwen3:1.7b` miss the latency criterion: decide whether the 60-second read timeout or the 400-token budget changes (§17.4), record it in `DECISIONS.md`, and the design is revised before P6-11 repeats the measurement. `author` · **Blocks:** the merge of P6-09, P6-10 and P6-11.

### Phase 6 parallelism map

| Slot | Runs alone | Can run together |
|---|---|---|
| 1 | — | P6-01, P6-07 (different packages) |
| 2 | — | P6-02, P6-08 |
| 3 | — | P6-03, P6-09 |
| 4 | — | P6-04, P6-10 (P6-10 stays on its branch until P6-11) |
| 5 | — | P6-05, P6-06 (P6-06 also needs P7-06), P6-11 (on its merge branch; then P6-09, P6-10 and P6-11 merge) |

`AdminCommunityController` is shared by P6-03, P6-06 and P6-10, which merge one after another. Tasks that depend on P6-09 or P6-10 (P7-03, P7-04, P8-07, P8-19) wait for the P6-11 merge.

## Phase 7 — Admin, privacy, deletion and export

### P7-01 Admin users: list, detail, update
`feature` `area:admin` `Q9` `Q15`
- **Req:** 13.1, 13.2, 13.6, 13.7, 14.9, 2.11, 3.3
- **Design:** §19.1, §6.2 (revocation table), §3.3, §7.4 (AdminUserController), §19.4
- **Depends on:** P2-13, P4-17
- **Files:** `{main}/admin/AdminUserService.java` (`update` at `READ_COMMITTED`), `{main}/admin/AdminUserController.java` (`GET` list and detail, `PATCH`), `{test}/admin/AdminUserIT.java`, `{main}/admin/dto/AdminUserUpdateRequest.java`, `{test}/admin/dto/AdminUserUpdateRequestValidationTest.java`
- **Subtasks:**
  - [ ] Search by username or email substring, filters, paging; `PATCH` role, enabled, username (force-rename with notification `FORCED_RENAME` and audit by id only, Q9); self-protection `409 ADMIN_SELF_PROTECTION`; disable deletes sessions; role change evicts snapshots; demotion creates a profile as at registration (Q15) and needs a new username when the current one is reserved (`400 USERNAME_RESERVED`).
- **Done when:** `./mvnw verify -Dit.test=AdminUserIT` passes the §24.2 demotion cases, the self-protection cases, a disabled user's token → `401` on the next request, a `PUT /api/me/password` racing a disable (both orders) ends disabled, and a `PUT /api/me/email` racing an admin's forced rename of the same user stores both the new email and the new username (§24.2 lost updates); each role change, enabled change and forced rename leaves one audit entry with its `AuditAction` and the user's id. `AdminUserUpdateRequestValidationTest` passes under `./mvnw test`, and `AdminUserIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (`query`, `role`, `enabled`, `page`, `size` and `{id}`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P7-01-L** (learn) Drill focus: why an admin cannot demote themselves; what a demotion creates.

### P7-02 Admin grants and read-only progress
`feature` `area:admin` `Q1`
- **Req:** 13.3, 13.5, 31.1, 13.6
- **Design:** §19.1 (`grant`, progress), §7.4
- **Depends on:** P7-01, P4-05
- **Files:** `{main}/admin/AdminUserService.java` (`grant`, `progress`), `{main}/admin/AdminUserController.java` (`GET …/progress`, `POST …/grants`), `{test}/admin/AdminGrantIT.java`, `{main}/admin/dto/GrantRequest.java`, `{test}/admin/dto/GrantRequestValidationTest.java`
- **Done when:** `./mvnw verify -Dit.test=AdminGrantIT` passes: a grant → `201` with `Location: /api/admin/audit-entries/{id}`, the new wallet, an `ADMIN_GRANT` notification; a grant to an admin → `409 NOT_A_PLAYER`; progress is read-only and there is no reset route (`405`/`404`). `GrantRequestValidationTest` passes under `./mvnw test`, and `AdminGrantIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (`{id}` of `GET …/progress` and `POST …/grants`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P7-02-L** (learn) Drill focus: why a grant locks the player's profile like a purchase.

### P7-03 Account deletion
`feature` `area:privacy` `Q9` `Q28`
- **Req:** 23.4, 23.5, 12.4, 13.1, 13.6, 16.5, 21.5, 22.4
- **Design:** §18.2, §3.3 (lock order and its one exception), §4.6, §7.4 (`POST /api/me/deletion-requests`, `DELETE /api/admin/users/{id}`), §19.4
- **Depends on:** P7-01, P6-05 (the deletion-versus-`pay` race), P6-06, P6-09, P5-07
- **Files:** `{main}/account/AccountDeletionService.java`, `{main}/account/AccountController.java` (deletion request), `{main}/admin/AdminUserController.java` (`DELETE`), `{test}/account/AccountDeletionIT.java`, `{main}/account/dto/AccountDeletionRequest.java`, `{test}/account/dto/AccountDeletionRequestValidationTest.java`
- **Done when:** `./mvnw verify -Dit.test=AccountDeletionIT` passes the §24.2 deletion case (runs, attempts and daily activities anonymised; lesson metrics identical before and after; announcements and community entries show "Former player"; the promoted challenge reads "Contributed by a former player, CC BY-SA 4.0"; the username appears in no `VARCHAR` or `TEXT` column; sessions and tokens gone) and the 50-round deletion-versus-`decide`-versus-`pay` run without 1213; a wrong password → `400`; an admin's `DELETE /api/admin/users/{id}` leaves one audit entry with its `AuditAction` and the deleted user's id (§19.4 keeps player targets by id only, Q9). `AccountDeletionRequestValidationTest` passes under `./mvnw test`, and `AccountDeletionIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (`{id}` of `DELETE /api/admin/users/{id}`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P7-03-L** (learn) Drill focus: what is deleted, what is anonymised, and why the subject key keeps metrics stable.

### P7-04 Data export
`feature` `area:privacy` `name`
- **Req:** 23.3
- **Design:** §18.3, §6.6
- **Depends on:** P5-03, P6-04, P6-09
- **Files:** `{main}/account/DataExportService.java`, `{main}/account/AccountController.java` (`GET /api/me/export`), `{test}/account/ExportIT.java`
- **Done when:** `./mvnw verify -Dit.test=ExportIT` passes: a JSON attachment `destiny-export.json` with account, progress, inventory, attempts, purchases, enhancements, community work and mentor messages of that player only; the 6th export in an hour → `429`.
- [ ] **P7-04-L** (learn) Drill focus: why the export streams; why it is rate-limited.

### P7-05 Admin chapters and lessons, delete or archive
`feature` `area:admin` `Q6`
- **Req:** 14.1, 14.3, 14.5, 14.7, 4.6, 13.6
- **Design:** §19.2, §7.4 (AdminChapterController, AdminLessonController), §19.4
- **Depends on:** P3-06, P2-13
- **Files:** `{main}/content/ChapterAdminService.java`, `LessonAdminService.java`, `ContentReferenceCheck.java`, `AdminChapterController.java`, `AdminLessonController.java`, `{test}/content/AdminChapterLessonIT.java`
- **Done when:** `./mvnw verify -Dit.test=AdminChapterLessonIT` passes: full CRUD with `201` and `Location`; `SLUG_TAKEN`, `POSITION_TAKEN`, `BUILDING_TAKEN` when publishing; publishing a lesson with no gradable, non-archived challenge → `400 CONTENT_INVALID` naming that structural rule, and the lesson stays a draft (§7.3, `ContentValidator`); a lesson referenced only by a mentor conversation, or only by a problem report, is archived by `DELETE` with `204`; a chapter referenced only by a milestone is archived; an unreferenced draft lesson is deleted with its challenges; the `information_schema` completeness test finds every foreign key into content tables covered by `ContentReferenceCheck`; each create, update, publish, delete and archive leaves one audit entry with its `AuditAction` and target. The task adds no request record (`ChapterRequest`, `LessonRequest` and their `*ValidationTest` classes are P3-02's), and `AdminChapterLessonIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (`chapterId` and `{id}`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P7-05-L** (learn) Drill focus: delete versus archive and why player progress survives.

### P7-06 Admin challenges and hints
`feature` `area:admin` `Q6`
- **Req:** 14.1, 14.3, 14.4, 14.5, 4.4, 13.6
- **Design:** §19.2 (`ChallengeAdminService`, `contentVersion`), §4.5, §7.4 (AdminChallengeController), §19.4
- **Depends on:** P7-05, P4-12
- **Files:** `{main}/content/ChallengeAdminService.java`, `AdminChallengeController.java` (CRUD, `PUT`/`DELETE …/hint`), `{test}/content/AdminChallengeIT.java`, `{main}/content/dto/HintRequest.java`, `{test}/content/dto/HintRequestValidationTest.java`
- **Done when:** `./mvnw verify -Dit.test=AdminChallengeIT` passes the §24.2 "official challenge edited during a run" cases (option swap → version 1 and the old answer gets `409 CHALLENGE_CHANGED`; hint or position edits keep version 0; an order-the-lines text edit keeps the other line keys; the attempt records version 1), `TYPE_CHANGE_NOT_ALLOWED`, and the admin list shows answer keys; each challenge create, update and delete and each hint `PUT` and `DELETE` leaves one audit entry with its `AuditAction` and target. `HintRequestValidationTest` passes under `./mvnw test` (`ChallengeRequest` and its `ChallengeRequestValidationTest` are P3-02's), and `AdminChallengeIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (`lessonId`, `type` and `{id}`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P7-06-L** (learn) Drill focus: which edits bump `contentVersion` and why a hint edit does not.

### P7-07 Admin story beats, rewards, milestones and shop offers
`feature` `area:admin` `Q31`
- **Req:** 14.1, 14.2, 14.3, 27.2, 13.6
- **Design:** §19.2, §7.3 (reward, milestone and shop rows, the `TRUSTED_BY_*` rule), §7.4 (the four controllers), §19.4
- **Depends on:** P7-05, P4-07, P5-01
- **Files:** `{main}/content/AdminStoryBeatController.java`, `StoryBeatAdminService.java`, `{main}/reward/AdminRewardController.java`, `AdminMilestoneController.java`, `RewardAdminService.java`, `{main}/economy/AdminShopOfferController.java`, `ShopOfferAdminService.java`, `{main}/content/ContentValidator.java` (the `TRUSTED_BY_*` typing rule), `{test}/content/AdminCatalogIT.java`, `{main}/reward/dto/RewardRequest.java`, `{main}/reward/dto/MilestoneRequest.java`, `{main}/economy/dto/ShopOfferRequest.java`, `{main}/economy/dto/OfferActivationRequest.java`, `{test}/reward/dto/RewardRequestValidationTest.java`, `{test}/reward/dto/MilestoneRequestValidationTest.java`, `{test}/economy/dto/ShopOfferRequestValidationTest.java`, `{test}/economy/dto/OfferActivationRequestValidationTest.java`
- **Done when:** `./mvnw verify -Dit.test=AdminCatalogIT` passes: CRUD on each with `201` and `Location`; `INTRO_EXISTS`; a second reward with a taken `code` → `409 CODE_TAKEN` naming the field; `REWARD_IN_USE`, `MILESTONE_IN_USE`; an offer with purchases is deactivated, not deleted; `PATCH {active}`; a `TRUSTED_BY_SECURITY` milestone of another type or department → `400`; there is no route that edits the alchemy table (14.2); each write on story beats, rewards, milestones and shop offers leaves one audit entry with its `AuditAction` and target. `RewardRequestValidationTest`, `MilestoneRequestValidationTest`, `ShopOfferRequestValidationTest` and `OfferActivationRequestValidationTest` pass under `./mvnw test` (`StoryBeatRequest` and its `StoryBeatRequestValidationTest` are P3-02's), and `AdminCatalogIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (`chapterId` of `GET /api/admin/story-beats`, `type` of `GET /api/admin/rewards`, and `{id}`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P7-07-L** (learn) Drill focus: why a reached milestone is retired instead of deleted.

### P7-08 Admin preview
`feature` `area:admin`
- **Req:** 14.6, 21.7, 9.1
- **Design:** §19.2 (`PreviewService`), §4.6, §7.4 (AdminPreviewController)
- **Depends on:** P7-05, P3-08
- **Files:** `{main}/content/PreviewService.java` (`@Transactional(readOnly = true)`), `AdminPreviewController.java`, `{test}/content/PreviewIT.java`, `{main}/content/dto/PreviewAnswerRequest.java`, `{test}/content/dto/PreviewAnswerRequestValidationTest.java`
- **Done when:** `./mvnw verify -Dit.test=PreviewIT` passes: preview of a draft lesson returns its views; a preview answer returns `xpThatWouldBeAwarded` and writes no row in any table (row counts of every table unchanged); a preview answer whose shape does not fit the challenge's type → `400 ANSWER_SHAPE_MISMATCH`, also with no row written. `PreviewAnswerRequestValidationTest` passes under `./mvnw test`, and `PreviewIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (`{id}`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P7-08-L** (learn) Drill focus: why preview never calls `RunService`.

### P7-09 Admin problem-report queue
`feature` `area:admin`
- **Req:** 14.8, 24.9, 34.18
- **Design:** §19.2, §7.4 (AdminReportController), §7.3 (report resolution row)
- **Depends on:** P4-16, P2-13
- **Files:** `{main}/learning/AdminReportController.java`, `{main}/learning/ReportAdminService.java`, `{test}/learning/AdminReportIT.java`, `{main}/learning/dto/ReportResolutionRequest.java`, `{test}/learning/dto/ReportResolutionRequestValidationTest.java`
- **Done when:** `./mvnw verify -Dit.test=AdminReportIT` passes: list `?status=OPEN` with challenge summaries; resolve with a note; a second resolve → `409 ALREADY_RESOLVED`; audit entry written. `ReportResolutionRequestValidationTest` passes under `./mvnw test`, and `AdminReportIT` checks one valid and one invalid value at each §7.3 limit of the query and path rules it adds (`status`, `page`, `size` and `{id}`), the invalid one answered `400 VALIDATION_FAILED` (process rule "Request validation tests").
- [ ] **P7-09-L** (learn) Drill focus: the report lifecycle.

### P7-10 Admin metrics
`feature` `area:admin`
- **Req:** 13.4, 23.5
- **Design:** §19.3, §12.5 (forced attempts left out of the attempts metric), §7.4 (AdminMetricsController)
- **Depends on:** P5-03, P6-02, P4-12 (the data set inserts its forced `EnhancementAttempt` row directly, so P5-04 is not needed)
- **Files:** `{main}/admin/MetricsService.java`, `{main}/admin/MetricsRepository.java` (native SQL, window functions, Madrid week buckets), `{main}/admin/AdminMetricsController.java`, `{test}/admin/MetricsIT.java`
- **Done when:** `./mvnw verify -Dit.test=MetricsIT` passes: each of the nine metrics over a fixed-clock data set; a forced `EnhancementAttempt` (`forced = true`) on a day is not counted in that day's enhancement attempts (§12.5); the 10 lowest success rates respect `min-scored-attempts`; community pending-per-week counts only weeks waiting for review (§24.2 case); 12 weeks with the current one marked partial.
- [ ] **P7-10-L** (learn) Drill focus: read one metrics query aloud; why `COUNT(DISTINCT subject_key)`.

### Phase 7 parallelism map

| Slot | Runs alone | Can run together |
|---|---|---|
| 1 | — | P7-01, P7-05, P7-09, P7-10 (separate controllers) |
| 2 | — | P7-02, P7-06, P7-08 |
| 3 | — | P7-03, P7-07 |
| 4 | — | P7-04 |

`AdminUserController` is shared by P7-01, P7-02 and P7-03, and `AccountController` by P7-03 and P7-04: each set merges one after another, which is why P7-04 has its own slot.

Phases 5, 6 and 7 overlap: their packages are disjoint, so a P7 task may run beside a P6 task once its own dependencies are done.

## Phase 8 — Web pages and the two Phaser scenes

Every page task adds its checklist to `docs/checklists/<page>.md` (keyboard-only pass, light and dark theme, phone width, the page's own cases) and ticks it against the Compose demo; page-specific CSS goes in `{static}/css/pages/<page>.css`, never in `site.css`. The entry module of every logged-in page (`{static}/js/pages/*.js`, player and admin pages alike) imports P8-01's `nav.js` and calls `initNav()` first, so the navigation badge (§20) works on every page without a later edit to `layout.html`.

### P8-01 Shared front-end modules and vendored libraries
`feature` `area:frontend` `solo` `Q33` `name` `demo`
- **Req:** 6.6, 11.7, 11.10, 10.4, 32.1
- **Design:** §2 (vendored Phaser 3.90.0 and highlight.js 11.12.0), §8.2 (`sound.js`, `code.js`, `inline.js`, `dialog.js`, `format.js`), §8.6, §20 (the navigation shows the unread count from `GET /api/me`)
- **Depends on:** P2-12
- **Placement:** runs before P8-11, which runs before the alchemy backend (Phase 5 map, slot 0).
- **Files:** `{static}/vendor/phaser-3.90.0/phaser.min.js` and its licence (copied from `prototypes/enhancement-roll/vendor/phaser/`, SHA-256 `E92DDEF1…EBA7A7` checked), `{static}/vendor/highlightjs-11.12.0/` (ES module build, Java grammar only, licence), `{static}/js/lib/sound.js` (mute key `destiny.muted`; the full sound table of §8.6 keyed by moment: correct `confirmation_004`, wrong `error_004`, level-up `jingles_PIZZI07`, new title band `jingles_SAX07`, each as `/sounds/<name>.ogg`; the files themselves arrive with P8-11), `code.js`, `inline.js`, `dialog.js`, `format.js`, `{static}/js/lib/nav.js` (`initNav()`: reads `GET /api/me` once per page load through the API client and, when `unreadNotificationCount` is above 0, writes it into P2-11's `data-unread-count` badge as text and shows it; otherwise the badge stays hidden, which is also the case for admins, whose `MeResponse` has no count, §7.4, §20), `docs/checklists/shared-modules.md`
- **Done when:** the shared-modules checklist is ticked on a test page served by the app with the production headers: the navigation badge shows the count `GET /api/me` returns when it is above 0 and stays hidden when it is 0 or absent (the end-to-end count is checked in P8-04); highlighted Java with line numbers in a monospace font; a string with `` `code` `` and `*em*` rendered through `inline.js` as elements, and `<script>` in it shown as text; a dialog with two speakers, `{username}` replaced, focus trapped, `Esc` closes; the browser console shows no CSP violation.
- [ ] **P8-01-L** (learn) Drill focus: why no content string is parsed as HTML; why Phaser loads as a classic script.

### P8-02 Landing, privacy and terms pages
`feature` `area:frontend` `area:privacy` `Q9` `Q28` `name` `demo`
- **Req:** 1.1, 1.2, 1.3, 1.4, 1.5, 3.5, 23.1, 23.2, 23.6, 16.5
- **Design:** §8.1, §18.1, §16.4 (`PageMeta`, Open Graph), §4.8 ("Public text rule", D212)
- **Depends on:** P8-01, P4-19
- **Files:** `{main}/web/PublicPageController.java` (fills `PageMeta` for each page), `{tpl}/public/landing.html`, `privacy.html`, `terms.html`, `{static}/js/pages/landing.js` (sample challenge widget), `{test}/web/PublicPagesIT.java`, `docs/checklists/landing.md`
- **Subtasks:**
  - [ ] Landing: what Destiny is, "free, no paid tier", links to register, log in and blog, the sample challenge with a sign-up invitation after answering, Open Graph tags through `PageMeta` (P2-11), no mention of the bootcamp or the school (D212).
  - [ ] Privacy (what is stored and why, mentor messages deleted after 7 days, admin actions logged permanently by id (Q9), the AI-processing sentence, no tracking cookies); terms (acceptable use, minimum age 14, the CC BY-SA 4.0 licence for submissions and the promoted-challenge attribution rule (Q28)).
- **Done when:** `./mvnw verify -Dit.test=PublicPagesIT` passes (each page `200` anonymously, fully rendered without JavaScript, unique `<title>`, Open Graph tags on the landing page, no `Set-Cookie`, no "Ironhack" or "bootcamp" in the HTML), and `docs/checklists/landing.md` is ticked (the sample can be answered without an account and then invites sign-up).
- [ ] **P8-02-L** (learn) Drill focus: server rendering for search engines; why the public site never mentions the course.

### P8-03 Blog, concept pages, sitemap, robots and RSS
`feature` `area:blog-seo` `name` `demo`
- **Req:** 15.1, 15.4, 15.5, 15.6, 15.10, 33.1, 33.2, 33.3, 22.3, 1.5
- **Design:** §16.1, §16.2 (the same renderer and policy for concept explanations), §16.3, §16.4, §8.1, §6.7 (`th:utext` only for server-sanitised HTML)
- **Depends on:** P5-08, P8-01, P3-06
- **Files:** `{main}/blog/BlogPageController.java`, `{main}/content/ConceptPageController.java` (both fill `PageMeta`; `ConceptPageController` renders the lesson's `conceptMarkdown` through P5-08's `MarkdownRenderer`, with the same OWASP policy, when the page is served, because a lesson stores no rendered HTML; `lesson.html` inserts that result with `th:utext`, and no other template of this task uses `th:utext` except `post.html` for the stored, already-sanitised post HTML), `{main}/seo/SitemapController.java`, `RobotsController.java`, `RssController.java`, `{tpl}/blog/index.html`, `post.html`, `{tpl}/learn/index.html`, `lesson.html`, `{test}/seo/SeoIT.java`
- **Done when:** `./mvnw verify -Dit.test=SeoIT` passes: `/blog` and `/blog/{slug}` render published posts with title, meta description and canonical URL; a draft post → `404`; `/learn/{lessonSlug}` renders the concept with a "Practise this lesson" link to `/register` and no challenge; a concept stored with a `<script>` tag and a `javascript:` link renders without either, and a GFM table in a concept renders as a `<table>`; `/sitemap.xml` lists the landing page, `/blog`, every published post, `/learn`, every concept page, `/privacy` and `/terms`, with `lastmod` for posts, concept pages, `/blog` and `/learn` only, and no profile; `/robots.txt` disallows `/play`, `/admin`, `/account`, `/leaderboards` and `/api`, allows everything else and points at the sitemap; `/blog/rss.xml` is valid RSS 2.0 of published posts; post and concept pages carry Open Graph tags with the bundled campus image (D210).
- [ ] **P8-03-L** (learn) Drill focus: canonical URLs and why profiles are `noindex`.

### P8-04 Player panel and the roadmap list view
`feature` `area:frontend` `Q5` `demo`
- **Req:** 12.1, 12.2, 5.2, 5.7, 25.1, 25.4, 30.3, 31.2, 11.1, 11.7, 10.4, 32.3, 20.2, 29.1
- **Design:** §8.1 (`/play`), §8.3 (HTML list fallback), §10.8 (when beats play, including `CHAPTER_START` on Start; "after passing it, the panel shows the alchemy tutorial"), §9.8 (review start), §7.4 (roadmap, `GET /api/me`, story beats, review sessions, notifications), §20 (unread count in the navigation), §3.4
- **Depends on:** P4-10, P4-14, P4-15, P4-17, P4-18, P8-01, P8-06a (Start and the Review entry open the run page), P8-06b (lesson 1.1 and the chapter 1 Performance Review contain fill-in-the-blank and spot-the-bug challenges, which the checklist answers on the run page), P8-11 (the panel shows the desk, and the roll port comes before the inventory UI, §13.6)
- **Files:** `{main}/web/PlayPageController.java` (`/play` only), `{tpl}/play/panel.html`, `{static}/js/pages/panel.js`, `{static}/js/lib/roadmap-list.js`, `{static}/js/lib/story-player.js`, `{static}/js/lib/lesson-start.js`, `docs/checklists/panel.md`.
- **Subtasks:**
  - [ ] `lesson-start.js` exports `startLesson(lesson)` and `startReview()`, the only code that starts play, reused by the onboarding page (P8-05) and the campus lesson panel (P8-09). `startLesson` first plays, through `story-player.js`, any pending `CHAPTER_START` beat of the lesson's chapter (`GET /api/me/story-beats?status=pending`, matched on `trigger` and `chapterId`) and marks it seen with `PUT /api/me/story-beats/{id}/seen` when the player closes it (§10.8), then starts or resumes the run with `POST /api/me/runs` and opens `/play/runs/{runId}`. `startReview` calls `POST /api/me/review-sessions` (`201` new, `200` resumed, §9.8) and opens the run page; `409 REVIEW_DONE_TODAY` and `409 REVIEW_POOL_EMPTY` are shown as text next to the Review entry.
  - [ ] Each lesson row's "Start" (or "Continue" for an unfinished run) and the Review entry of the list view call these functions. The panel shows each equipped desk item as text (slot, item name, `+n` level and glow tier as a text label) with no item image; §8.1 does not ask for images there, and the item images (P9-10) appear only on `/play/desk`, `/play/shop` and `/play/alchemy`, so this task does not wait for the art. This follows the proposed answer of Questions for the author, entry 14: the glow tier is a styled text badge whose colour steps up at `+7`, `+10`, `+13` and `+15`; if the author picks the alternative, this task also depends on P9-10 and shows the item images.
  - [ ] `panel.js` shows a banner linking to `/play/alchemy` ("Your first alchemy lesson is waiting") while `GET /api/me` has `onboardingStep: ALCHEMY_TUTORIAL`, the step P4-13 sets on the first pass of any lesson; it appears after any pending `AFTER_LESSON` or `CHAPTER_END` beat has played, and disappears once the tutorial's last `PATCH` sets `DONE` (P8-12b; Questions for the author, entries 17 and 18).
- **Done when:** `docs/checklists/panel.md` is ticked against the demo: a player at `FIRST_LESSON` sees no alchemy-tutorial banner; after that player passes lesson 1.1 (through the run page) and opens `/play`, the banner linking to `/play/alchemy` shows (lesson 1.1 has no `AFTER_LESSON` beat, `docs/story.md`); for a new player whose first pass is a test-out of chapter 1, the pending C1-B4 `CHAPTER_END` beat plays first and the banner shows after it; after `PATCH /api/me {alchemyTutorialDone: true, onboardingStep: "DONE"}` sent with the player's token (the tutorial that sends it is P8-12b's, checked there), a reload of `/play` shows no banner; the HTML list shows every lesson by chapter with its state as text and icon, usable by keyboard and a screen reader; level, title line, XP bar, both streaks, reputation, mastery, rewards, the desk as text (slot, item, `+n`, glow tier), wallet, today's goal and unread notifications shown; the navigation shows the unread count, and it drops by one after a notification is marked read and the page is reloaded; "Continue" opens the unfinished run or the next lesson; opening lesson 2.1 for the first time (after a test-out of chapter 1) plays C2-B1 before the run starts, with its recap lines, and a second Start of a chapter 2 lesson does not play it again; an available Review entry starts a review on the run page, and a reload of `/play` followed by the Review entry resumes the same review run; the Review entry shows "come back tomorrow" after today's review (Q5) and unavailable with an empty pool; pending `AFTER_LESSON` and `CHAPTER_END` beats play over the page, each line with its speaker's portrait in the expression the line asks for (`pleased`, `worried` or `neutral`) and each character's signature items from `docs/story.md` visible (author's look, closing P9-13 and P9-14); notifications can be marked read. `./mvnw verify` stays green.
- [ ] **P8-04-L** (learn) Drill focus: how the page shell gets its data without inline scripts.

### P8-05 Onboarding page
`feature` `area:frontend` `demo`
- **Req:** 29.1, 29.2, 30.1, 11.1
- **Design:** §10.8 (onboarding from the placement question to the first lesson; the alchemy-tutorial step that follows is on the panel, P8-04), §8.1 (`/play/onboarding`)
- **Depends on:** P8-04
- **Files:** `{main}/web/OnboardingPageController.java` (`/play/onboarding`), `{tpl}/play/onboarding.html`, `{static}/js/pages/onboarding.js` (starts lesson 1.1 through P8-04's `startLesson`, which plays C1-B1 as its `CHAPTER_START` beat; when `GET /api/me` shows `onboardingStep` `ALCHEMY_TUTORIAL` or `DONE`, the steps of this page are over, so it opens `/play`, where the tutorial banner is, P8-04), `docs/checklists/onboarding.md`
- **Done when:** `docs/checklists/onboarding.md` is ticked: a new registration lands on the placement question ("New to Java, or know some?"), then the daily goal, then the intro scene with Gavin, then lesson 1.1 with C1-B1 first; "know some" points to the test-outs; `onboardingStep` advances only forward; a reload resumes at the current step; once lesson 1.1 is passed, opening `/play/onboarding` leads to `/play`, which shows the alchemy-tutorial banner (checked in P8-04; the tutorial behind it in P8-12b).
- [ ] **P8-05-L** (learn) Drill focus: why onboarding state lives on the server.

### P8-06a Lesson run page, part 1: the run shell and the multiple-choice, scenario and predict-output renderers
`feature` `area:frontend` `demo`
- **Req:** 6.2, 6.6, 24.3, 24.6, 26.1, 32.3
- **Design:** §8.4, §9.6
- **Depends on:** P4-12, P4-13, P8-01
- **Files:** `{main}/web/RunPageController.java`, `{tpl}/play/run.html`, `{static}/js/pages/run.js` (start or resume, current item, submit, next), `{static}/js/lib/renderers/multiple-choice.js` (radio buttons labelled `A.`, `B.`…), `{static}/js/lib/renderers/scenario.js`, `{static}/js/lib/renderers/predict-output.js` (text area under highlighted code), `docs/checklists/run.md` (part 1)
- **Done when:** `docs/checklists/run.md` part 1 is ticked against the demo: a lesson opens on `/play/runs/{runId}` and the three types can be answered with the keyboard alone; the predict-output code is highlighted with line numbers; a reload resumes the run at its current item; a test-out run started with `POST /api/me/runs {mode: TEST_OUT}` (with the player's token) opens at `/play/runs/{runId}` (starting it from its sign is checked in P8-09); there is no timer anywhere; `409 CHALLENGE_CHANGED` reloads the item with a message.
- [ ] **P8-06a-L** (learn) Drill focus: how the page maps displayed options back to ids; how the shell resumes a run after a reload.

### P8-06b Lesson run page, part 2: the fill-in-the-blank, spot-the-bug and order-the-lines renderers
`feature` `area:frontend` `Q12` `demo`
- **Req:** 6.3, 6.4, 6.5, 32.3
- **Design:** §8.4, §8.6 (keyboard operation of order the lines)
- **Depends on:** P8-06a
- **Files:** `{static}/js/lib/renderers/fill-in-the-blank.js` (the one inline blank of the challenge in highlighted code, Q12), `spot-the-bug.js` (clickable lines plus fix options), `order-lines.js` (drag handles plus move-up and move-down buttons), `{static}/js/pages/run.js` (registers the three renderers), `docs/checklists/run.md` (part 2)
- **Done when:** `docs/checklists/run.md` part 2 is ticked: each of the three types can be answered with the mouse and with the keyboard alone (order the lines through its buttons), the answer request carries line keys for order the lines and the line plus fix for spot the bug, and a screen reader announces each line's position while reordering.
- [ ] **P8-06b-L** (learn) Drill focus: why order the lines needs buttons as well as drag; what the spot-the-bug request carries.

### P8-06c Lesson run page, part 3: feedback, toasts, practice round, result screen and sounds
`feature` `area:frontend` `Q23` `demo`
- **Req:** 6.7, 6.9, 7.6, 24.1, 24.2, 32.1, 32.3, 29.1
- **Design:** §8.4, §9.6, §8.6 (live region, sounds), §10.8 (beats and the alchemy-tutorial banner appear on the campus after the result screen)
- **Depends on:** P8-06b, P8-04 (the panel the result screen returns to)
- **Files:** `{static}/js/lib/answer-feedback.js`, `{static}/js/lib/toasts.js`, `{static}/js/lib/run-result.js` (the result screen ends with a "Back to the campus" link to `/play`), `{static}/js/pages/run.js` (practice phase and result wiring), `docs/checklists/run.md` (part 3)
- **Done when:** `docs/checklists/run.md` part 3 is ticked: feedback, explanation and correct answer appear after every answer and are announced in the live region; XP count-up and the toast stack for level-up, mastery, streak, rewards, Story Points and materials; a replay answer past the 200 XP cap shows the daily-limit line (`xp.reducedRateCapReached`, Q23) and a replay past the Story Points cap shows its line (`storyPoints.replayCapReached`), one line each (§9.6); the practice round of wrong answers and then the result screen with the first-answer score; the result screen's "Back to the campus" link opens `/play`, and for a new player who has just passed lesson 1.1 that page shows the alchemy-tutorial banner (P8-04), while after a pass of lesson 1.3 it plays the pending C1-B2 `AFTER_LESSON` beat; correct and wrong sounds and the level-up and title-band jingles play through `sound.js`, and mute works; the screen-reader pass of the whole run page (§24.5) is recorded.
- [ ] **P8-06c-L** (learn) Drill focus: what the result screen reads from `AnswerResult`; why practice answers do not change the score.

### P8-07 Run page: hint, report and the mentor panel
`feature` `area:frontend` `area:ai` `Q2` `name` `demo`
- **Req:** 24.7, 24.9, 16.4, 16.6, 34.18
- **Design:** §8.4, §17.2 ("When no model is reachable", "Where the mentor is offered")
- **Depends on:** P8-06c, P4-16, P6-09
- **Files:** `{static}/js/lib/hint-panel.js`, `report-form.js`, `mentor-panel.js`, `{tpl}/play/run.html` (panel slots), `docs/checklists/run-helpers.md`
- **Done when:** `docs/checklists/run-helpers.md` is ticked: "Hint" asks for confirmation that it costs the first-try bonus; "Report a problem" posts a reason and details; the mentor panel shows remaining messages and the bonus note (Q2), is absent in test-out runs; with `DESTINY_AI_PROVIDER=none` it shows "Ruth is in a meeting. Gerald is available, if you want to talk it through with him." with "AI tutor unavailable" under it; replies are inserted as text.
- [ ] **P8-07-L** (learn) Drill focus: why the mentor button is hidden in test-outs and refused by the API too.

### P8-08 Campus spike (the first campus task)
`feature` `area:frontend` `area:art` `Q33` `demo`
- **Req:** 5.1, 5.5, 32.3
- **Design:** §8.3 (last paragraph, "the first campus task is a spike"), §6.7, §8.7
- **Depends on:** P9-03b (the full layout and the Annex), P9-04, P9-09 (the character atlases), P8-01, P8-11 (puts the prototype's sounds under `{static}/sounds/` with their provenance entries), P2-03
- **Files:** `{static}/js/scenes/campus-scene.js` (spike version), `{main}/web/CampusSpikePageController.java` (`@Profile("local")`, `/play/campus-spike`, removed in P8-09), `{tpl}/play/campus-spike.html`, `docs/checklists/campus-spike.md`; reads `{static}/maps/campus.json` as P9-03b left it
- **Done when:** with the production security headers, the spike page loads `campus.json`, a few ground tiles, the Annex at two stages, one character atlas cycling its four walk directions and one sound (`confirmation_004.ogg`), places them by the grid rule (x = (i − j) × 64, y = (i + j) × 32, origin at 0.5 / 310⁄512, depth i + j), the console shows no CSP violation, and a screenshot shows the rendered Annex and a City Kit tile on the same diamond (checked in `docs/checklists/campus-spike.md`); `./mvnw test -Dtest='AssetManifestTest,CreditsTest'` passes.
- [ ] **P8-08-L** (learn) Drill focus: the isometric grid formula; why a spike comes before the scene.

### P8-09 Campus scene: buildings, nodes, states and the fallback
`feature` `area:frontend` `Q5` `Q33` `demo`
- **Req:** 5.1, 5.2, 5.3, 5.5, 5.6, 5.7, 25.1, 11.1, 32.2, 32.3
- **Design:** §8.3 ("Buildings and their repairs", "Coming soon", "Nodes and walking" including the lesson panel, "Which lesson stands on which node", fallback and themes), §10.8 (`CHAPTER_START` on the lesson panel's Start)
- **Depends on:** P8-08, P8-04 (`lesson-start.js`), P8-06a (the run page a test-out sign opens), P9-08 (the coming-soon `locked.png` renders, the test-out sign and the Review node props this checklist looks at)
- **Files:** `{static}/js/scenes/campus-scene.js`, `{static}/js/lib/lesson-panel.js` (the HTML lesson panel over the canvas: the lesson's title, mastery and a Start button, or Continue for an unfinished run, calling P8-04's `startLesson`; keyboard-operable, closes with `Esc`), `{tpl}/play/panel.html` (canvas with `aria-hidden`, list toggle, the lesson-panel slot), `docs/checklists/campus.md`; removes `CampusSpikePageController.java` and `campus-spike.html`
- **Done when:** the campus checklist items of §24.5 for this task are ticked: an available node opens the lesson panel with the lesson's title, mastery and Start (Continue for an unfinished run); Start plays a pending `CHAPTER_START` beat of the chapter first and then opens the run page; an available Review node starts a review on the run page through P8-04's `startReview`, and after today's review it shows "come back tomorrow" (Q5); every stage of the Annex after passing lessons one by one; a coming-soon building; a building with no stage drawn as an empty plot without switching to the list; a stage capped at the highest listed stage; the Review node at the entrance greyed when unavailable; test-out signs, and a test-out run starts from its sign on the campus and in P8-04's list view and opens on the run page; node colour plus icon per state; resize, pan and zoom on a phone width; WebGL disabled or a missing texture → the list view with an error in the console; both themes.
- [ ] **P8-09-L** (learn) Drill focus: why the server sends the stage uncapped and the scene caps it.

### P8-10 Campus scene: walking, restoration, building animations and the signpost
`feature` `area:frontend` `Q33` `demo` `name`
- **Req:** 5.3, 5.4, 26.4
- **Design:** §8.3 (walking along the waypoint graph, restoration change and its `localStorage` key, the looping building animations, "More in the list view" signpost)
- **Depends on:** P8-09, P9-09, P9-06 and P9-07 (the Depot's and Head Office's stages, `restored.png` and animation sheets, without which chapters 2 and 3 show no restoration), P7-05, P7-06, P2-14 (the signpost case adds a lesson through the admin API as the demo admin)
- **Files:** `{static}/js/scenes/campus-scene.js`, `{static}/js/scenes/campus-walk.js`, `docs/checklists/campus.md`
- **Subtasks:**
  - [ ] Keep the last drawn stage and `restored` flag per building in `localStorage` key `destiny.campus.<buildingKey>` (§8.3), and play the change only when the roadmap's value rises above it.
  - [ ] Place each animation sheet the manifest lists at its offset and play it on loop once the building's drawn stage reaches the sheet's first stage, and on the restored look (§8.3); under `prefers-reduced-motion` the sheet shows its first frame and does not loop (Questions for the author, entry 16).
- **Done when:** the remaining campus checklist items of §24.5 are ticked: clicking an available node walks the player's sprite along the shortest waypoint route facing the right direction, with each of the eight character atlases checked walking in all four directions, then opens P8-09's lesson panel; a rise in stage or `restored` plays the dust puff and cross-fade once (a plain cross-fade with reduced motion), and a reload afterwards does not play it again (the `destiny.campus.<buildingKey>` value); the Annex neon, the Depot conveyors and fan, and the Head Office fountain and revolving door each appear and loop from their first stage on, are absent below it, and stand still on their first frame with reduced motion; every stage of the Depot and of Head Office after passing their lessons one by one (§24.5; P8-09 did the Annex); a test-out of chapter 3 shows the three end beats in order with each building's restoration; a chapter with one regular lesson more than its plot's `nodes` (the extra lesson and its challenge added and published with the demo admin's token through `POST /api/admin/lessons` and the admin challenge route, §24.5) shows the signpost and the console warning, and that lesson starts from the list view.
- [ ] **P8-10-L** (learn) Drill focus: breadth-first search on the waypoint graph; how the `destiny.campus.<buildingKey>` value keeps the dust puff from replaying; how a loop's first stage decides when it shows.

### P8-11 Roll port: the prototype scene on the production stack (the first alchemy task)
`feature` `area:alchemy` `area:frontend` `Q29` `Q30` `Q33` `Q34` `name` `demo`
- **Req:** 28.1, 28.3, 28.4, 28.5, 28.6, 28.7, 28.8, 28.10, 28.12, 32.1, 10.9
- **Design:** §13.6, §13.2 (step 3: no client-side rule), §13.1 (the breakdown line), §13.3, §13.4, §13.5, §12.1 and §22.2 (the prototype page's display-only table), §12.2 (step 7: placed materials are spent on every attempt), §8.1 (`/admin/alchemy/prototype`), §8.7 (asset moves and credits)
- **Depends on:** P8-01, P2-11, P9-01, P2-14 (the page is under `/admin/**`, so every check logs in as the demo admin)
- **Files:** `{static}/js/scenes/alchemy-scene.js` (from `scene.js`), `roll-tuning.js` (from `tuning.js`, `ROLL_TUNING_DEFAULTS` unchanged), `roll-art.js` (from `art.js`), `{static}/js/pages/alchemy-prototype.js` (from `main.js`: the prototype controls, `PROTOTYPE_DISPLAY_TABLE` and the tuning panel, no server calls), `{main}/web/AlchemyPrototypePageController.java` (`@Profile("local")`), `{tpl}/admin/alchemy-prototype.html`, `{static}/css/pages/alchemy.css` (from the prototype's `css/style.css`, with the prototype's `#page-dark` overlay renamed to the design's full-page `<div class="roll-dim">`, whose opacity and transition the page script sets through the CSSOM on the scene's `alchemy:dark` event, §13.5), `{static}/images/fx/`, `{static}/images/ui/`, `{static}/sounds/` (every file of the prototype's `assets/sfx/`, unchanged), `art/licenses/kenney-<pack>.txt` (copied byte for byte from the prototype's `assets/licenses/<pack>-License.txt`, following the `art/licenses/kenney-modular-characters.txt` convention on `main`, for the eight packs whose files are ported: `particle-pack`, `ui-pack`, `game-icons`, `sci-fi-sounds`, `digital-audio`, `interface-sounds`, `impact-sounds` and `music-jingles`; not `furniture-kit` or `food-kit`, whose only files are the stand-ins that are not copied), each pack a `kenney-<pack>` source in `art/sources.json` whose `licenseFile` names that file, entries in `art/outputs.json`, and `CREDITS.md` rows for the same eight packs (from the prototype's `CREDITS.md`, following the provenance rule), `tools/roll-check.mjs` (from `tools/check-in-browser.mjs`), `docs/checklists/roll.md`
- **Placement:** runs right after P8-01 and before P5-02 and P5-03 (Phase 5 map, slot 0), because the design makes the port the first alchemy task (§13.6); it needs no alchemy backend, only the demo admin login (P2-14).
- **Not copied:** the prototype's `assets/items/` stand-ins (`kenney_keyboard.png`, `kenney_mug.png`): §13.6 takes item art from the rendered desk items (P9-10) with `roll-art.js`'s drawn keyboard as the fallback, so the stand-ins have no place in production. With the stand-ins go their references: the two `load.image('item_kenney_*')` calls and the two `item_kenney_*` entries of `ITEM_ART` in `scene.js`, and the "Item art" select of `index.html` with its two `main.js` handlers; the scene always starts on the drawn `item_keyboard`. `js/rules.js` is dropped as §13.6 and §13.2 step 3 say; the next subtask says what replaces its six uses in `scene.js` (Questions for the author, entry 20).
- **Subtasks:**
  - [ ] Copy from the prototype's latest state on `main` (the enhancement-roll leftovers run may have changed it); mute key renamed to `destiny.muted`.
  - [ ] **The scene computes no rule** (§13.2 step 3). Its page gives it one input per roll for the box, `setQuote({currentLevel, targetLevel, baseChanceBasisPoints, chanceBasisPoints, coffeeBeans, failureBand, failstacks, useLuckyCommit, useRubberDuck})` (the field names of §7.4's `QuoteResponse`, with P5-03's added `baseChanceBasisPoints`, plus the two material flags of the enhancement body; `failureBand` is `KEPT`, `RESET` or `DESTROYED`, the §22.2 "Failure without a Rubber Duck" column, and P5-03's `QuoteResponse` uses the same three strings), and after Fuse or Quick roll one outcome, `play({outcome, levelAfter, failstacksAfter}, {quick})`, where `outcome` is a §4.2 `EnhancementOutcome` name (`SUCCESS`, `FAILED_KEPT`, `FAILED_RESET`, `DESTROYED`, `SAVED_BY_DUCK`), `levelAfter` is the item's level afterwards (`item.levelAfter` of §12.3's `EnhancementResult`) and `failstacksAfter` is the player's failstack count afterwards (`failstacksAfter` of the same result). Every `window.RollRules` use in `scene.js` (`zone` and `chance` in `snapshot()`, `zone`, `chance` and `BEAN_COST` in `refresh()`, and `chance`, `zone` and `resolve` in `fuse()`) becomes a read of that input: the zone message and colour follow `failureBand`, the shown chance is `chanceBasisPoints / 100` with two decimals, the bean label is `coffeeBeans`, and the duck slot is inactive when `failureBand` is `KEPT`. The breakdown line keeps all three parts of §13.1 and of the approved prototype: "base n%" from `baseChanceBasisPoints / 100`, the failstack count as "k failstacks" and the Lucky Commit as "Lucky Commit", without the prototype's `+x%` and `+y%` contributions, which only the §12.1 rule could give; the total is `chanceBasisPoints` (Questions for the author, entry 21). A `+15` item uses the max form, `setQuote({currentLevel: 15, targetLevel: null, failstacks})`: the scene shows the item at `+15` with its tier-4 glow, the target "max", "+15 is the highest level" in place of the chance, no bean cost or failure band, and disables Fuse, Quick roll and both material slots, as the prototype's `maxed` state does (`scene.js` lines 215, 227, 241, 252). `failstacks` is optional in the max form; when it is missing, the breakdown line is empty (Questions for the author, entry 22). `fuse()` becomes `play()`: it stores the given outcome as `pending` and plays it, and the `alchemy:fuse`, `alchemy:roll-start`, `alchemy:roll-end` and `alchemy:state` events keep their shape, with the new outcome names. `finishRoll()` applies no rule either: its outcome switch only picks the reveal and the result text, and after the reveal it sets the shown level to `levelAfter` and the failstack count to `failstacksAfter`, clears the Lucky Commit and Rubber Duck slots after every attempt, success included (Q30, §12.2 step 7; the prototype kept the duck after a success, the rule §13.6 says the design changes), and after `DESTROYED` shows the empty slot ("No item in the slot") until the next `setQuote`; every `setQuote` clears the empty state and shows the item it describes. The page then calls `setQuote` for the next attempt. The scene's `setCurrent`, `setFailstacks`, `setMaterial` and `restoreItem` give way to `setQuote`: each page control, including the in-canvas slot clicks and the Fuse button the scene reports by event, changes the page's own state, and the page then calls `setQuote` or `play`.
  - [ ] **The prototype page feeds the scene** (`alchemy-prototype.js`, from `main.js`, no server calls). It builds the input from the target, failstack and material pickers and a display-only constant `PROTOTYPE_DISPLAY_TABLE` (base chance in basis points and Coffee Beans per target from the §22.2 table, the band from its last column), with `baseChanceBasisPoints` taken from the table's base and the chance computed by the §12.1 expression `min(9900, base × (100 + 5 × min(failstacks, 20) + 50 × luckyCommit) / 100)` in integer arithmetic; a comment above the constant states that it is for the local prototype page only and that the server's `destiny.alchemy.levels` table (P1-02, P5-02) is the one that counts. The outcome picker keeps only "Force success" and "Force failure"; "Random by the shown chance" is removed, because §13.2 step 3 leaves no client-side roll. A forced success plays `SUCCESS` at the target; a forced failure plays `FAILED_KEPT` (band `KEPT`, level unchanged), `SAVED_BY_DUCK` (a duck placed outside `KEPT`, level unchanged), `FAILED_RESET` (level 0) or `DESTROYED`, so every preset of `main.js` keeps its outcome. The page passes `failstacksAfter` with each outcome: 0 after a success and one more than before after any failure, a duck save and a destruction included (§12.1, Req 20.6). After each forced roll it applies the result to its own state: the level becomes `levelAfter`, the failstacks become `failstacksAfter`, both material toggles are cleared (Q30), and after a `DESTROYED` it keeps the empty slot until "Restore item", which now calls `setQuote` with an item at `+0` (the prototype's `restoreItem()` is gone). After a success at target `+15`, the page calls the max form with its own failstacks and shows "+15 (max)" in the target picker (the prototype's disabled `max` option, `main.js` lines 69–79). Picking any target `+n` then calls `setQuote` for an item at `+(n−1)`. `PROTOTYPE_DISPLAY_TABLE` has rows for targets `+1` to `+15` only. P8-12a later fills the same input from the quote and plays the `EnhancementResult`.
  - [ ] Load every file by URL from `/images/` and `/sounds/`, never as `data:`; keep the `imageLoadType` fallback if Phaser's texture loader trips `img-src`.
  - [ ] `tools/roll-check.mjs` logs in through `/login` as the demo admin (email and password from `ROLL_CHECK_EMAIL` and `ROLL_CHECK_PASSWORD`, defaulting to the documented demo credentials of P2-14) before it opens the page. Its expected outcomes use the `EnhancementOutcome` names (`success` → `SUCCESS`, `keep` → `FAILED_KEPT`, `reset` → `FAILED_RESET`, `destroy` → `DESTROYED`, `duck` → `SAVED_BY_DUCK`). It drops the prototype's random-at-`+5` check (`check-in-browser.mjs` lines 198–205, and `randomMode` in its final pass condition), because the page no longer rolls. The `retryAtMax` check (lines 182–188) stays, with its place in the final pass condition: after "Success at +15" the target shows `max` and Fuse is disabled; picking "+14 → +15" sets the item to `+14` and enables Fuse. After every preset, `runPreset` asserts on the scene's `alchemy:state` (read through `window.rollPrototype.state()`, as the prototype's line 176 does) that `current` equals the `levelAfter` the page sent, `failstacks` equals the `failstacksAfter` it sent, and `lucky` and `duck` are both false; a failed assertion fails the run.
- **Done when:** on `/admin/alchemy/prototype` under the production policy every texture, particle sheet and sound loads with no CSP violation (the port's first done-criterion, §13.6) and the page darkens through `.roll-dim` at the dark phase; `node tools/roll-check.mjs` plays every preset in full and reduced motion with no console error and no request to another origin, its per-preset state assertions (level, failstacks, both slots empty) and its `retryAtMax` check pass; the side-by-side check against the prototype page (timings and sound picks match) in `docs/checklists/roll.md` is ticked, and that file lists the intended differences from the prototype so the check does not count them as mismatches: no "Random" outcome, the duck cleared after a success (Q30), the chance shown with two decimals, the breakdown without the `+x%` and `+y%` contributions, and no "Item art" select; and `./mvnw verify` is green (`CreditsTest` joins it once P9-04 lands and then covers these files).
- [ ] **P8-11-L** (learn) Drill focus: what changed in the port and what must not; how the stakes curve scales the build-up; why the scene is given its chance and outcome instead of computing them, and why the prototype page's table does not count.

- [ ] **A-10** Tune the roll on the prototype (`prototypes/enhancement-roll/`, served with its `serve.py`; any time from now) or, once P8-11 is merged, on the ported page `/admin/alchemy/prototype`, and send the "Copy tuning as JSON" output, or say the defaults stand (D213, Req 28.10). Both pages read the same `ROLL_TUNING_DEFAULTS`, so a JSON copied from either applies to the port. `author` · **Depends on:** — · **Blocks:** P8-21, and through it P8-12a, P8-12b and P8-13 (Req 28.10: the roll is tuned before the rest of the alchemy UI is finished).

### P8-12a Alchemy page, part 1: wired to the server
`feature` `area:alchemy` `area:frontend` `Q29` `Q30` `Q33` `Q34` `demo`
- **Req:** 28.2, 28.9, 28.11, 20.1, 20.3, 20.5, 20.13, 20.16, 10.9
- **Design:** §13.1, §13.2, §12.3, §8.1 (`/play/alchemy`)
- **Depends on:** P8-11, P8-21 (the roll is tuned before the rest of the alchemy UI is finished, Req 28.10), P5-03, P4-17, P5-04 (the checklist forces outcomes with the presenter switch), P7-02 (admin grants give the test player the items and Coffee Beans each attempt needs), P2-14
- **Files:** `{main}/web/AlchemyPageController.java`, `{tpl}/play/alchemy.html`, `{static}/js/pages/alchemy.js` (from the prototype's `main.js`), `{static}/js/scenes/alchemy-scene.js` (item art from `/images/items/<code>.png` and materials from `/images/materials/` when the file exists, the code-drawn keyboard and icons of `roll-art.js` otherwise, §13.6), `docs/checklists/roll.md`
- **Subtasks:**
  - [ ] `alchemy.js` gives the scene the input P8-11 defined: `setQuote(…)` from each `QuoteResponse` (`baseChanceBasisPoints` included, for the breakdown's "base n%") with the chosen material flags, and after `201` `play({outcome, levelAfter: item.levelAfter, failstacksAfter}, {quick})` from the `EnhancementResult`; the page keeps no chance table and computes no level, failstack or material change. After the reveal the page re-quotes the same item and calls `setQuote` with the material flags cleared (both placed materials are spent on every attempt, Q30). The page never requests a quote for an item whose level is 15 (the quote route answers `409 MAX_LEVEL` for it, §7.4): after a result with `levelAfter` 15, or when the picker selects a `+15` item, it calls P8-11's max form, with `failstacks` from the latest `EnhancementResult` or `QuoteResponse` it has (left out when it has none). A `409 MAX_LEVEL` from the quote or the attempt (the item reached `+15` in another tab) also shows the max form. After `DESTROYED` (`item.destroyed` true) the scene keeps the empty slot until the player picks another item and the page calls `setQuote` for it; if the player has no item left, the slot stays empty.
  - [ ] Item picker from the inventory, quote on every change, exact chance with its breakdown (base, failstacks, Lucky Commit; §13.1), cost and failure band; Fuse and Quick roll (`+1`–`+3` only) disabled while waiting; animation only after `201`; `409 CHANCE_CHANGED` re-quotes; network error re-reads the state; reload shows the stored result, and if the newest attempt is under a minute old and its reveal was not seen (tracked in `sessionStorage`), the page offers "Show result", which replays only the reveal (§13.2 step 4); Esc and "Skip animation".
  - [ ] Duck slot disabled at `+1`–`+3` (Q29) and labelled "used up on this attempt, whatever happens" (Q30); the quick roll's failure keeps the prototype's small puff with no darkening (Q34).
- **Done when:** the roll checklist of §24.5 is ticked in `docs/checklists/roll.md` against the server: every outcome at `+2`, `+5`, `+7`, `+10`, `+13`, `+15` (set with the presenter switch), duck saves at `+6` and `+12`, a success to `+15` showing "+15 is the highest level" with Fuse disabled and no quote request (and picking that item again does the same), quick-roll success and failure, reload during the build-up, a reload within a minute of an unseen reveal offering "Show result" (which replays only the reveal), network error, Esc skip, reduced motion, mute with the jingle; the history tab lists attempts; an item with no image under `/images/items/` is drawn by `roll-art.js` (the rendered images are checked on this page by P9-10); the result text is announced at once through the `aria-live` region and listed in the HTML panel (outcome, new level, materials used) in full and in reduced motion; with WebGL disabled the roll plays every phase without the glow, and with no renderer the HTML panel still shows the result (§13.5). The tutorial is P8-12b's; once it lands, re-runs of this checklist use a player whose `alchemyTutorialDone` is true (set with `PATCH /api/me`), so the tutorial does not start.
- [ ] **P8-12a-L** (learn) Drill focus: "outcome first, animation second" and why reload cannot change a roll.

### P8-12b Alchemy page, part 2: the alchemy tutorial and the last onboarding step
`feature` `area:alchemy` `area:frontend` `demo`
- **Req:** 20.2, 29.1
- **Design:** §10.8 (the alchemy tutorial; the onboarding step), §7.3 (`PATCH /api/me` row: `onboardingStep` forward only, `alchemyTutorialDone` `true` only), §11.3 (buying beans)
- **Depends on:** P8-12a, P5-01 (the tutorial's bean purchase), P4-13 (the first pass sets `ALCHEMY_TUTORIAL`), P4-17 (`MeResponse` flags and the `PATCH`), P8-04 (the banner that leads here)
- **Files:** `{static}/js/lib/alchemy-tutorial.js`, `{static}/js/pages/alchemy.js` (P8-12a's, now starting the tutorial when its condition holds), `docs/checklists/alchemy-tutorial.md`
- **Subtasks:**
  - [ ] Guided first visit in `alchemy-tutorial.js`, shown while `GET /api/me` has `alchemyUnlocked` true and `alchemyTutorialDone` false (§10.8): explain Coffee Beans, Lucky Commits, Rubber Ducks and the three failure bands; if the player has no Coffee Bean, have them buy one through `POST /api/me/purchases`; walk them through a `+0 → +1` attempt on the starter keyboard (95%) through the normal quote and `POST /api/me/enhancements`, with the normal roll; then end with `PATCH /api/me {alchemyTutorialDone: true, onboardingStep: "DONE"}`, which closes onboarding (Questions for the author, entry 18). The steps follow the server state (wallet and the keyboard's level), so a reload resumes at the right step, and a failed roll (5%, the keyboard stays `+0`) leads back to the attempt step, through the purchase step if no bean is left.
- **Done when:** `docs/checklists/alchemy-tutorial.md` is ticked against the demo: a new player who has just passed lesson 1.1 and has no Coffee Bean follows the panel's banner (P8-04) to `/play/alchemy` and is guided through the explanation, buying one bean and a `+0 → +1` roll on the starter keyboard; a reload in the middle resumes the tutorial at its step; a roll forced to fail with the presenter switch leads back to the attempt step; after the tutorial, `GET /api/me` shows `alchemyTutorialDone: true` and `onboardingStep: DONE`, a reload of `/play/alchemy` no longer shows the tutorial and `/play` no longer shows the banner; a player with beans skips the purchase step; a player who has not passed a lesson yet (`alchemyUnlocked` false) sees no tutorial. `./mvnw verify` stays green.
- [ ] **P8-12b-L** (learn) Drill focus: why the tutorial's steps are read from the server state instead of a client-side counter; why the last `PATCH` sets both `alchemyTutorialDone` and `DONE`.

### P8-13 Shop and desk pages
`feature` `area:frontend` `area:economy` `demo`
- **Req:** 19.4, 19.5, 10.5, 10.6, 10.9, 10.10, 12.3, 20.10
- **Design:** §8.1 (`/play/shop`, `/play/desk`), §11.3, §10.7, §8.6 (rarity labels)
- **Depends on:** P8-12a, P5-01, P4-08, P5-04, P7-02 (items at the glow tiers are made with grants and presenter-forced rolls), P9-10 (the item images the desk shows; the design gives a drawn fallback only to the alchemy scene, §13.6, so the desk and shop pages wait for the real images instead of inventing a fallback; the panel, P8-04, and the public profile, P8-14, show the desk as text and do not wait, as Questions for the author, entry 14, proposes), P8-21 (the alchemy UI is finished on the tuned roll, Req 28.10)
- **Files:** `{main}/web/ShopDeskPageController.java` (`/play/shop`, `/play/desk`), `{tpl}/play/shop.html`, `desk.html`, `{static}/js/pages/shop.js`, `desk.js`, `docs/checklists/shop-desk.md`
- **Done when:** `docs/checklists/shop-desk.md` is ticked: offers with prices; buying updates the wallet; too little Story Points shows the `409` message and changes nothing; the desk shows five slots with item images, levels and glow tiers at +7/+10/+13/+15; equip, swap and unequip; owned duplicates listed; title equip; badges with rarity shown by colour and text.
- [ ] **P8-13-L** (learn) Drill focus: why the shop and desk pages come after the roll port (§13.6).

### P8-14 Leaderboards page and public profile page
`feature` `area:frontend` `area:leaderboard` `demo`
- **Req:** 21.1, 21.2, 21.3, 21.4, 21.5, 21.8, 22.1, 22.2, 22.3, 22.4, 10.4
- **Design:** §8.1 (`/leaderboards`, `/players/{username}`), §14
- **Depends on:** P5-05, P5-07, P8-01, P5-04 and P7-02 (a `+13` announcement for the feed), P7-03 ("Former player" needs a deletion), P9-09 (the sprite image the profile shows)
- **Files:** `{main}/web/LeaderboardPageController.java`, `{main}/player/PublicProfilePageController.java`, `{tpl}/play/leaderboards.html`, `{tpl}/public/profile.html` (its controller fills `PageMeta` with `noindex = true` and sets the `X-Robots-Tag: noindex` header; the page shows each equipped desk item as text, with slot, item name, `+n` level and the glow tier as a styled text badge whose colour steps up at `+7`, `+10`, `+13` and `+15`, and no item image, so this task does not wait for P9-10; this follows the proposed answer of Questions for the author, entry 14, and with the alternative this task also depends on P9-10 and shows the images), `{static}/js/pages/leaderboards.js`, `{test}/web/ProfilePageIT.java`, `docs/checklists/leaderboards.md`
- **Done when:** `./mvnw verify -Dit.test=ProfilePageIT` passes: anonymous `GET /players/{username}` for a seeded player renders, without JavaScript, the username, the sprite image, "Lv n", the title line, each badge with its rarity as text, each equipped desk item with its `+n` level and glow tier, and the all-time enhancement record; the page has no email anywhere in the HTML, carries `<meta name="robots" content="noindex">` and the `X-Robots-Tag: noindex` response header (§14.5), and is absent from `/sitemap.xml`; an unknown username, an opted-out player and an admin each get the `404` page; and `docs/checklists/leaderboards.md` is ticked (both boards with top 50 and own rank, entries link to profiles, names shown as "username · Lv n · title", the feed of the last 50 with "Someone" and "Former player").
- [ ] **P8-14-L** (learn) Drill focus: what a visitor can and cannot see on a profile.

### P8-15 Account page and the sprite picker images
`feature` `area:frontend` `area:privacy` `Q8` `name` `demo`
- **Req:** 12.3, 12.4, 12.5, 23.3, 21.5, 30.1, 2.16
- **Design:** §8.1 (`/account`, `/register`), §18.2, §18.3, §8.7 (character atlases)
- **Depends on:** P7-03, P7-04, P9-09, P2-12
- **Files:** `{main}/web/AccountPageController.java`, `{tpl}/play/account.html`, `{static}/js/pages/account.js`, `{static}/js/lib/sprite-picker.js` (idle frames from `images/characters/sprite-<n>.png`), `{tpl}/public/register.html` (uses the picker), `docs/checklists/account.md`
- **Done when:** `docs/checklists/account.md` is ticked: email change asks for the password; password change keeps this tab logged in and logs out another browser (Q8); "log out everywhere"; export downloads `destiny-export.json`; leaderboard opt-out; daily goal; username and sprite change; delete asks for the password, logs out and the old login fails; the register and account pickers show all eight character images with text labels.
- [ ] **P8-15-L** (learn) Drill focus: which account actions revoke which sessions.

### P8-16 Community pages
`feature` `area:frontend` `area:community` `Q12` `demo`
- **Req:** 34.1, 34.3, 34.4, 34.6, 34.7, 34.12, 34.13, 34.14, 34.15, 34.16, 34.17
- **Design:** §8.1 (`/play/community/**`), §15, §15.2 (`PUT` on pending, changes-requested and published entries)
- **Depends on:** P6-06, P8-06c, P7-03 ("Former player" needs a deletion), P2-14 (an admin approves the entry the library shows)
- **Files:** `{main}/web/CommunityPageController.java`, `{tpl}/play/community/library.html`, `solve.html`, `mine.html`, `new.html`, `{static}/js/pages/community-*.js`, `docs/checklists/community.md`
- **Done when:** `docs/checklists/community.md` is ticked: filters by topic and difficulty; solving with the run renderers and no mentor button; vote after a correct solve with `% liked`; "Former player" shown for a deleted author; my submissions with statuses and reviewer notes; the submission form for the five gradable types with the two confirmations and the CC BY-SA 4.0 notice; a link in a field shows `LINKS_NOT_ALLOWED` on that field; below level 10 the form explains the lock; from "My submissions" the author opens a pending, a changes-requested and a published entry in the submission form (loaded with `GET /api/me/community-challenges/{id}`) and saves an edit (`PUT`), the changes-requested one showing the reviewer's note next to the form; after the edit of the published entry the library still shows its live version until an admin approves the revision (the approval done with the demo admin's token); a rejected entry offers no edit and shows that it is final (`409 REJECTED_FINAL` if the edit is forced through the API).
- [ ] **P8-16-L** (learn) Drill focus: how content written by players is kept from becoming HTML.

### P8-17 Admin pages: dashboard, users and audit
`feature` `area:frontend` `area:admin` `demo`
- **Req:** 13.1, 13.2, 13.3, 13.4, 13.5, 13.6, 14.9
- **Design:** §8.1 (`/admin`, `/admin/users`, `/admin/users/{id}`, `/admin/audit`)
- **Depends on:** P7-01, P7-02, P7-03 (the checklist deletes a user), P7-10, P2-13, P8-01, P2-14
- **Files:** `{main}/web/AdminPageController.java` (`/admin`, `/admin/users`, `/admin/users/{id}`, `/admin/audit`), `{tpl}/admin/dashboard.html`, `users.html`, `user.html`, `audit.html`, `{static}/js/pages/admin-*.js`, `docs/checklists/admin-users.md`
- **Done when:** `docs/checklists/admin-users.md` is ticked: the metrics dashboard shows the nine metrics for 12 weeks; user search, detail with read-only progress, role and enabled changes, force-rename, grants, delete; the admin's own row cannot be demoted, disabled or deleted; the audit log filters by actor, action and dates. A player opening `/admin` gets the 404 page.
- [ ] **P8-17-L** (learn) Drill focus: why the admin shell carries no data and the API is the authority.

### P8-18a Admin content pages, part 1: the content tree, chapter and lesson forms, publish and delete
`feature` `area:frontend` `area:admin` `Q6` `demo`
- **Req:** 14.1, 14.3, 14.7
- **Design:** §8.1 (`/admin/content`), §19.2
- **Depends on:** P7-05, P8-17, P2-14
- **Files:** `{main}/web/AdminContentPageController.java` (`/admin/content`), `{tpl}/admin/content.html`, `{static}/js/pages/admin-content.js` (tree of chapters and lessons with status, chapter and lesson forms, publish, delete or archive), `docs/checklists/admin-content.md` (part 1)
- **Done when:** `docs/checklists/admin-content.md` part 1 is ticked against the demo: create, edit, publish, unpublish and delete a chapter and a lesson; field messages appear next to their inputs; publishing a lesson without a gradable challenge or a chapter without a closing Performance Review shows the structural message (Q6); deleting a lesson with player attempts reports "archived".
- [ ] **P8-18a-L** (learn) Drill focus: how field and structural problem details reach the form; delete versus archive as the page shows it.

### P8-18b Admin content pages, part 2: the challenge editor for six types and hints
`feature` `area:frontend` `area:admin` `Q6` `Q12` `demo`
- **Req:** 14.1, 14.3, 14.4
- **Design:** §8.1 (`/admin/content`), §19.2 (`ChallengeAdminService`, `contentVersion`), §7.3 (challenge rows)
- **Depends on:** P8-18a, P7-06, P2-14
- **Files:** `{tpl}/admin/fragments/challenge-editor.html`, `{tpl}/admin/content.html` (includes the fragment), `{static}/js/pages/admin-challenge-editor.js` (one form section per type, built from the polymorphic `ChallengeRequest`), `docs/checklists/admin-content.md` (part 2)
- **Done when:** `docs/checklists/admin-content.md` part 2 is ticked: a challenge of each of the six types is created, edited and deleted; a scenario with difficulty 2 or with two `BEST` options shows the field messages; order the lines accepts alternative orders; a hint is added, edited and removed; the answer keys show in the admin list; editing a live challenge's options warns that running answers will get `409 CHALLENGE_CHANGED`.
- [ ] **P8-18b-L** (learn) Drill focus: the polymorphic challenge form and its request shape.

### P8-18c Admin content pages, part 3: the story-beat editor
`feature` `area:frontend` `area:admin` `demo`
- **Req:** 14.1
- **Design:** §8.1 (`/admin/content`), §19.2, §4.2 view B (`StoryBeat`, `DialogueLine`), §10.6 (Trusted, Wary and recap lines)
- **Depends on:** P8-18a, P7-07, P2-14
- **Files:** `{tpl}/admin/fragments/story-beat-editor.html`, `{tpl}/admin/content.html` (includes the fragment), `{static}/js/pages/admin-story-beats.js`, `docs/checklists/admin-content.md` (part 3)
- **Done when:** `docs/checklists/admin-content.md` part 3 is ticked: a beat is created, edited and deleted with its trigger; a line can have several speakers, a narrator line, and Trusted, Wary and recap alternatives; a second `INTRO` beat shows `INTRO_EXISTS`; lines are shown as text, never HTML.
- [ ] **P8-18c-L** (learn) Drill focus: how one beat line stores its alternatives; why the editor never renders lines as HTML.

### P8-18d Admin content pages, part 4: preview, rewards, milestones and shop offers
`feature` `area:frontend` `area:admin` `demo`
- **Req:** 14.1, 14.6
- **Design:** §8.1 (`/admin/content/lessons/{id}/preview`, `/admin/rewards`, `/admin/shop`), §19.2 (`PreviewService`)
- **Depends on:** P8-18a, P7-07, P7-08, P8-06c, P2-14
- **Files:** `{main}/web/AdminCatalogPageController.java` (`/admin/content/lessons/{id}/preview`, `/admin/rewards`, `/admin/shop`), `{tpl}/admin/preview.html`, `rewards.html`, `shop.html`, `{static}/js/pages/admin-preview.js` (reuses the run renderers), `admin-rewards.js`, `admin-shop.js`, `docs/checklists/admin-content.md` (part 4)
- **Done when:** `docs/checklists/admin-content.md` part 4 is ticked: a draft lesson is previewed and answered with "XP that would be awarded" shown and the weekly board unchanged; rewards and milestones are created, edited and retired (`REWARD_IN_USE`, `MILESTONE_IN_USE` messages); shop offers are created, priced, deactivated and reactivated.
- [ ] **P8-18d-L** (learn) Drill focus: why preview answers write nothing; retire versus delete for milestones and offers.

### P8-19 Admin pages: community queue, reports and blog editor
`feature` `area:frontend` `area:admin` `demo`
- **Req:** 34.5, 34.6, 34.14, 14.8, 15.7
- **Design:** §8.1 (`/admin/community`, `/admin/reports`, `/admin/blog`), §15.3, §15.5, §17.3
- **Depends on:** P6-06, P6-10, P7-09, P5-08, P8-17, P2-14
- **Files:** `{main}/web/AdminCommunityPageController.java` (`/admin/community`, `/admin/reports`, `/admin/blog`), `{tpl}/admin/community.html`, `reports.html`, `blog.html`, `{static}/js/pages/admin-community.js`, `admin-reports.js`, `admin-blog.js`, `docs/checklists/admin-community-blog.md`
- **Done when:** `docs/checklists/admin-community-blog.md` is ticked: the queue shows the AI pre-check verdict and the diff against the live version; approve, reject with reason, request changes, re-run the pre-check; unpublish, republish and promote an entry; resolve a report with a note; create, edit, preview and delete a blog post.
- [ ] **P8-19-L** (learn) Drill focus: how the decision form carries `contentVersion`.

### P8-20 Sound check and the Safari fallback
`feature` `area:frontend` `art` `solo` `demo`
- **Req:** 32.1
- **Design:** §8.6 (sound table, D208 jingles, the Safari check), §13.5
- **Depends on:** P8-06c, P8-12a, P9-04
- **Files:** `docs/checklists/sound.md`; only if Safari does not play Ogg Vorbis: `{static}/js/lib/sound.js` (`solo`: the shared module of P8-01 gains a second URL per sound), the `.m4a` copies under `{static}/sounds/` made with ffmpeg in the art toolchain, `art/outputs.json`. The sound files themselves came with P8-11, and `sound.js`'s table with P8-01.
- **Done when:** `docs/checklists/sound.md` is ticked: correct, wrong, level-up (jingle) and new title band (the other jingle instead) play; every roll phase plays its sound; one mute toggle silences all of it and is remembered; no background or looping music; Safari plays the OGG files, or (if it does not) an `.m4a` copy of each, listed next to it, plays; `./mvnw test -Dtest=CreditsTest` passes.
- [ ] **P8-20-L** (learn) Drill focus: why jingles only at the D208 moments.

### P8-21 Apply the author's roll tuning
`chore` `area:alchemy` `demo`
- **Req:** 28.10, 28.12
- **Design:** §13.6 (tuning pasted back into `roll-tuning.js`)
- **Depends on:** A-10, P8-11
- **Placement:** runs whenever A-10 is in and P8-11 is merged, beside any Phase 5 slot (see the note under the Phase 5 map); P8-12a and P8-13 depend on it (P8-12b through P8-12a), so the rest of the alchemy UI is built on the tuned roll (Req 28.10).
- **Files:** `{static}/js/scenes/roll-tuning.js`, `docs/checklists/roll.md`
- **Done when:** `roll-tuning.js` holds the values of the author's JSON (or is unchanged if he kept the defaults), `node tools/roll-check.mjs` passes against `/admin/alchemy/prototype` (every preset, full and reduced motion, no console error), and the author ticks "feels right" in `docs/checklists/roll.md` after playing the presets on that page.

### P8-22 Accessibility and theme pass
`test` `area:frontend` `demo`
- **Req:** 32.2, 32.3, 5.2, 5.5, 10.10
- **Design:** §8.6, §24.5
- **Depends on:** every page task, P8-02 to P8-19 (including P8-06a–c and P8-18a–d)
- **Files:** `docs/checklists/accessibility.md`, fixes in the page files the pass names
- **Done when:** every page passes a Lighthouse accessibility audit with no failed item, the keyboard-only pass and the light and dark checks are recorded per page in `docs/checklists/accessibility.md`, the screen-reader pass of the run page is recorded, and the campus fallback works with WebGL disabled.

### Phase 8 parallelism map

P8-01 and P8-11 run earlier, in slot 0 of the Phase 5 map, and P8-21 runs beside any Phase 5 slot once A-10 is in and P8-11 is merged (note under the Phase 5 map), so they are not repeated here.

| Slot | Runs alone | Can run together |
|---|---|---|
| 1 | — | P8-02, P8-03, P8-06a, P8-17 |
| 2 | — | P8-06b then P8-04 (Start and the Review entry open the run page; the checklist passes lesson 1.1 on it), P8-08 (once P9-03b, P9-04 and P9-09 are done), P8-12a, P8-18a |
| 3 | — | P8-05, P8-06c (after P8-04: the result screen returns to the panel), P8-09, P8-12b (after P8-04 and P8-12a), P8-13, P8-14, P8-15, P8-18b, P8-18c |
| 4 | — | P8-07, P8-10, P8-16, P8-18d, P8-19 |
| 5 | P8-20 (`solo`: may change `sound.js`) | — |
| 6 | P8-22 (fixes across every page) | — |

**The Compose demo.** Every Phase 8 task carries the `demo` label, because each ticks its checklist against the Compose demo. Inside a slot, the tasks write and test their code in parallel and take the demo one at a time for the checklist pass (process rule "Single-seat resources").

**Waits on other phases.** A Phase 8 task starts only when its dependencies in other phases are merged, whatever its slot: P8-09 needs P9-08; P8-10 needs P9-06 and P9-07; P8-13 needs P9-10 (which itself follows P8-12a, so P8-13 starts after slot 2's P8-12a and the P9-10 render); P8-12a and P8-13 need P8-21 (after A-10 and P8-11, beside any Phase 5 slot), P5-04 and P7-02, and P8-12b waits for them through P8-12a; P8-12b also needs P4-13 and P5-01; P8-14 needs P5-04, P7-02, P7-03 and P9-09; P8-15 and P8-16 need P7-03; P8-17 needs P7-03, and P8-18a and P8-19, which follow P8-17, wait with it; P8-10 needs P7-05 and P7-06; P8-07 and P8-19 wait for the P6-11 merge; every admin-page task and P8-11 need P2-14.

**Shared files.** Each page task writes its own page controller (process rule "One page controller per page task") and otherwise its own templates, scripts and CSS. P8-01's `nav.js` and P8-04's `lesson-start.js` are only imported by later tasks, never edited. The exceptions are files that a task extends after an earlier task created them: `panel.html` is shared by P8-04 and P8-09; `campus-scene.js` by P8-08, P8-09 and P8-10; `run.js` by P8-06a, P8-06b and P8-06c; `alchemy-scene.js` by P8-11, P8-12a and P9-11; `alchemy.js` by P8-12a and P8-12b; `content.html` by P8-18a, P8-18b and P8-18c, which merge in that order (P8-18d has its own pages and controller). Each of these sets merges one after another.

## Phase 9 — Art and sound pipeline (parallel track)

Art tasks run beside the backend phases from the start of Phase 2: their files (`art/`, `{static}/images/`, `{static}/maps/`, `CREDITS.md`) are disjoint from the code. Every art task downloads only the packs it names (D205), records each source in `art/sources.json` and each output in `art/outputs.json` (the object schema already on `main`: `{"sources": {"<source id>": {…}}}` and `{"outputs": {"<path>": {…}}}`), adds a `CREDITS.md` row per new pack, follows the "Provenance files are append-only" rule, and reports the total size of `{static}/images/` (target under about 40 MB, §8.7).

**Already on `main`.** The Ruth pilot (P9-12) merged with fd12392 and was approved by D221; it brought `art/tools/requirements.txt` (`pillow==13.0.0`), `art/.gitignore` (`vendor/`, `__pycache__/`), `art/.gitattributes`, `art/sources.json` and `art/outputs.json` with their entries, `art/licenses/kenney-modular-characters.txt`, `art/parts/kenney-modular-characters/`, `art/portraits/` and `art/tools/assemble_portraits.py`. A separate run then merged all 12 portraits with 7aa3631 (P9-13, P9-14): the four recipes in `art/portraits/`, Ruth in the D221 glasses-low form (also rewriting the pilot file), the twelve `{static}/images/portraits/<character>-<expression>.png` files at 320 × 320, their provenance entries, and `CREDITS.md`, which therefore already exists on `main`.

### P9-01 Art toolchain and provenance files (setup only, no render; the rig pilot P9-02 is the first art task, §8.7)
`chore` `area:art`
- **Req:** 15.9
- **Design:** §8.7 ("Repository layout", "Versions"), §2 (art toolchain)
- **Depends on:** P1-01
- **Files:** `art/README.md` (new: how to run each tool, the schema of `art/sources.json` and `art/outputs.json` as committed, the source kinds `kenney-pack`, `other-cc0`, `drawn` and `blender-job`), `art/tools/requirements.txt` (extended only if a later tool needs another package; Pillow stays at 13.0.0), `art/sources.json`, `art/outputs.json` and `art/.gitignore` (kept as they are on `main`; only appended to), `CREDITS.md` (appends the rows P2-02 has not added yet, if any)
- **Done when:** `python -m venv <dir>\venv` then `<dir>\venv\Scripts\python -m pip install -r art/tools/requirements.txt` installs Pillow 13.0.0 (the command in the file's own header), `git check-ignore art/vendor/x` prints the path, and in that environment `python art/tools/assemble_portraits.py ruth` regenerates Ruth's three portraits and the pilot with SHA-256 values equal to their `art/outputs.json` entries (`git diff --stat` lists no PNG; the script writes the local Python version into the `python` field of each entry it touches, so a change limited to those fields is reverted with `git checkout art/outputs.json`).

- [ ] **A-05** Install Blender 4.5 LTS (4.5.9, from download.blender.org; Blender is not installed on this machine). `author` · **Blocks:** P9-02.
- [ ] **A-06** Install the MCP for Blender add-on from its official repository only, telemetry off, listening on localhost only (D28). `author` · **Depends on:** A-05 · **Blocks:** P9-03b (custom repair props), P9-06, P9-07, P9-08, P9-10.
- [ ] **A-07** (when needed) Download by hand any Kenney pack ZIP whose download link refused an agent (D205, design §8.7) and put it in `art/vendor/kenney/<pack>-<version>/`. `author` · **Blocks:** the art task that raised it.

### P9-02 Rig pilot, part 1: the render rig and its measurements
`art` `feature` `area:art`
- **Req:** 5.1
- **Design:** §8.7 ("Rendering", `rig.py`, `measurements.md`, `render.py`), D204
- **Depends on:** A-05, P9-01
- **Files:** `art/rig/rig.py`, `art/rig/measurements.md`, `art/tools/render.py`, `art/sources.json` (City Kit Roads), `art/outputs.json`, `{static}/images/campus/tiles/` (the pilot tile)
- **Subtasks:**
  - [ ] Download Kenney City Kit (Roads) only; measure the tile diamond, unit size, orthographic scale, tile-centre anchor, face brightness and palette on its real files and write them to `measurements.md`.
  - [ ] Orthographic camera X 60°, Y 0°, Z 45°, 512 × 512 transparent canvas, 128 × 64 px per tile, Standard view transform, flat shading, no outlines.
- **Done when:** `blender --background --python art/tools/render.py -- pilot-tile` renders one Roads tile whose diamond matches 128 × 64 px with the tile centre about 310 px from the top (checked with a Pillow script that finds the diamond's corners, its output pasted into `measurements.md`).
- [ ] **P9-02-L** (learn) Drill focus: why one rig for every render; what the 2:1 camera angles do.

### P9-03a Rig pilot, part 2: the campus layout and the manifest builder
`art` `feature` `area:art`
- **Req:** 5.1, 5.6
- **Design:** §8.7 ("Repository layout", "Checks", `build_manifest.py`, `art/scenes/campus.json`), §8.3 (plots, nodes, the Review node, animation entries)
- **Depends on:** P9-02, P3-05 (the seed chapter files give each building's regular-lesson count)
- **Files:** `art/scenes/campus.json` (the whole campus layout, written here once by hand: all seven plots, `annex`, `depot`, `head-office`, `greenhouse`, `archive`, `gatehouse` and `lab`, each with its `nodes` (at least one per regular lesson of its seeded chapter, at least 6 for a coming-soon plot), `performanceReviewNode` and `testOutSign`; the Review node; the waypoint graph joining every one of those positions; later art tasks add only tiles, props, animation sheets and stage collections), `art/tools/build_manifest.py`, `{static}/maps/campus.json`
- **Subtasks:**
  - [ ] Write the full layout first, so the manifest lists every plot, node and waypoint from the start (§8.7: "plots, node positions and the waypoint graph are always written").
  - [ ] `build_manifest.py`: writes plots, nodes and waypoints always; tiles, props, animation sheets (each with its offset and the first stage that shows it, §8.3) and stages only when their rendered file exists, printing the layout entries it skipped; `complete` per building; never clears a `complete` flag and exits with an error naming the building and the missing stage instead.
- **Done when:** `python art/tools/build_manifest.py` writes `{static}/maps/campus.json` with all seven plots, their nodes, `performanceReviewNode` and `testOutSign`, the `reviewNode` and the `waypoints` graph, no building `complete` (no stage is rendered yet), and prints every skipped tile, prop, animation and stage entry of the layout.
- [ ] **P9-03a-L** (learn) Drill focus: how a stage render and the manifest stay in step; why `complete` is never cleared; why the layout is written before any render.

### P9-03b Rig pilot, part 3: the Annex stages, restored look and neon
`art` `area:art` `blender-mcp`
- **Req:** 5.3, 5.1
- **Design:** §8.7 ("Rendering", "Checks": the hand check), §8.3 ("Buildings and their repairs", the Annex neon), D199
- **Depends on:** P9-03a, A-06
- **Files:** `art/scenes/campus.json` (the Annex's repair collections per stage and its neon sheet entry only), `art/models/*.blend` (the Annex repair props), `{static}/images/campus/buildings/annex/stage-0.png` … `stage-6.png`, `restored.png`, the Annex neon sprite sheet with its atlas JSON under `{static}/images/campus/buildings/annex/`, `{static}/maps/campus.json`, `art/outputs.json`, `CREDITS.md`
- **Subtasks:**
  - [ ] Render the Annex `stage-0` (run-down) to `stage-6` and `restored.png` from one scene with the "Restoration stages" of `docs/story.md`; each stage adds one repair.
  - [ ] Render the Annex neon loop as a sprite sheet with its atlas JSON, and list it in `art/scenes/campus.json` with its offset and first stage 5 (`docs/story.md`, "Restoration stages": lesson 5 passed, "Neon sign flickering").
  - [ ] Hand check (recorded in this task's commit message, §8.7): with the Annex complete, move one Annex stage away, run `build_manifest.py`, expect the error naming `annex` and that stage and an unchanged manifest, put the file back.
- **Done when:** `python art/tools/build_manifest.py` writes the Annex `complete: true` with `stages: [0,1,2,3,4,5,6]` and `restored: true`, and lists the neon sheet with its offset and first stage 5; the hand check is recorded; this ends the rig pilot (§8.7). (P9-04 then runs `AssetManifestTest` on these files.)

### P9-04 Asset and credits checks
`test` `area:art`
- **Req:** 5.1, 5.3, 11.7
- **Design:** §8.7 ("Checks": `AssetManifestTest`, `CreditsTest`), §24.1
- **Depends on:** P9-03b (the full layout and the complete Annex, so the real files pass), P3-05
- **Files:** `{test}/assets/AssetManifestTest.java`, `{test}/assets/CreditsTest.java`, fixtures under `src/test/resources/assets/`
- **Done when:** `./mvnw test -Dtest='AssetManifestTest,CreditsTest'` passes on the real files as they are on `main` at merge time (the P9-03a layout, the P9-03b Annex and its neon sheet, the 12 portraits of 7aa3631 and the P8-11 sounds if merged) and every fixture case listed for them in §24.1 fails or passes as described (a complete building missing a stage fails; a seeded chapter's plot with one node too few fails; a coming-soon plot with 5 nodes fails; a node off the waypoint graph fails; only `ruth-neutral.png` under `static/images/portraits/` fails; an image without an `outputs.json` entry fails).
- [ ] **P9-04-L** (learn) Drill focus: why art checks are gated per building and per character.

### P9-05 Ground, roads and campus dressing
`art` `area:art` `demo`
- **Req:** 5.1, 5.5
- **Design:** §8.3, §8.7, D204
- **Depends on:** P8-08, P9-04
- **Files:** `art/scenes/campus.json` (tile and prop entries only), `{static}/images/campus/tiles/`, `props/`, `{static}/maps/campus.json`, `art/sources.json`, `art/outputs.json`, `CREDITS.md`
- **Done when:** every ground, road and prop entry of `art/scenes/campus.json` is rendered, `build_manifest.py` prints no skipped tile or prop, `./mvnw test -Dtest='AssetManifestTest,CreditsTest'` passes, and a screenshot of the P8-08 spike page (`/play/campus-spike`, or the campus page once P8-09 has replaced it) with all tiles is attached to the task.

### P9-06 The Depot: stages, restored look and animations
`art` `area:art` `blender-mcp`
- **Req:** 5.3
- **Design:** §8.3, §8.7
- **Depends on:** P9-03b, P9-04, A-06
- **Files:** `art/scenes/campus.json`, `art/models/*.blend`, `{static}/images/campus/buildings/depot/stage-0.png` … `stage-6.png`, `restored.png`, the conveyor and fan sheets with atlas JSON, `{static}/maps/campus.json`, provenance files
- **Done when:** the manifest lists the Depot `complete: true` and each animation sheet with its offset and first stage (`docs/story.md`, "Restoration stages": the first conveyor from stage 3, the server-room fan from stage 4, the second conveyor from stage 5), and `./mvnw test -Dtest='AssetManifestTest,CreditsTest'` passes.

### P9-07 Head Office: stages, restored look and animations
`art` `area:art` `blender-mcp`
- **Req:** 5.3
- **Design:** §8.3, §8.7
- **Depends on:** P9-03b, P9-04, A-06
- **Files:** `art/models/*.blend` (the Head Office repair props), `{static}/images/campus/buildings/head-office/stage-0.png` … `stage-5.png`, `restored.png`, the fountain and revolving-door sheets with atlas JSON, `art/scenes/campus.json`, `{static}/maps/campus.json`, provenance files
- **Done when:** the manifest lists Head Office `complete: true` and each animation sheet with its offset and first stage (`docs/story.md`, "Restoration stages": the fountain from stage 4, the revolving door from stage 5), and `./mvnw test -Dtest='AssetManifestTest,CreditsTest'` passes.

### P9-08 Coming-soon buildings, signs and the Review node
`art` `area:art` `blender-mcp`
- **Req:** 5.6, 25.1, 26.2
- **Design:** §8.3 ("Coming soon"), §8.7 ("Gaps the packs do not fill": the Greenhouse and possibly the Gatehouse in Blender)
- **Depends on:** P9-03b, P9-04, A-06
- **Files:** `{static}/images/campus/buildings/greenhouse/locked.png`, `archive/locked.png`, `gatehouse/locked.png`, `lab/locked.png`, the test-out sign and Review node props, `art/models/greenhouse.blend` (and `gatehouse.blend` if no kit model fits), provenance files
- **Done when:** the four `locked.png` renders (desaturated, "Coming soon" sign, traffic cones) and the two props are in the manifest and `./mvnw test -Dtest='AssetManifestTest,CreditsTest'` passes.

- [ ] **A-08** (only if raised by P9-09) Decide what to do if Kenney Mini Characters has no walk cycle (D206): build one, or change the character source. `author` · **Blocks:** P9-09.

### P9-09 Walking characters
`art` `feature` `area:art`
- **Req:** 2.16, 5.4
- **Design:** §8.7 (characters, `pack_sheets.py`), D206
- **Depends on:** P9-02, P9-04
- **Files:** `art/tools/pack_sheets.py`, `{static}/images/characters/sprite-1.png` … `sprite-8.png` with their JSON-hash atlases, provenance files
- **Subtasks:**
  - [ ] Download Kenney Mini Characters and check its animation list first; with no walk cycle, stop and raise A-08.
  - [ ] Eight characters × four directions × (8 walk + 1 idle) = 288 frames of 128 × 128 with the feet as pivot.
- **Done when:** `python art/tools/pack_sheets.py --check` reports, for each of the eight atlases, 36 frames named by direction and step, each 128 × 128 with its pivot at the feet, and `./mvnw test -Dtest='AssetManifestTest,CreditsTest'` passes. The atlases are seen moving in P8-08 (one atlas, four walk directions on the spike page) and P8-10 (all eight walking on the campus).
- [ ] **P9-09-L** (learn) Drill focus: how an atlas maps frames; why the pivot is at the feet.

### P9-10 Desk items and materials
`art` `area:art` `blender-mcp` `demo`
- **Req:** 10.9, 10.12, 28.2
- **Design:** §8.7 (desk items at 256 px and 64 px icons, materials, the Coffee Bean and Rubber Duck models, the drawn Lucky Commit icon)
- **Depends on:** P9-02, P9-04, A-06, P4-07, P8-12a (the alchemy page that shows the images)
- **Files:** `{static}/images/items/<desk-item-code>.png` and `-icon.png` for the 15 catalog items, `{static}/images/materials/coffee-bean.png`, `lucky-commit.png`, `rubber-duck.png`, `art/models/coffee-bean.blend`, `rubber-duck.blend`, provenance files
- **Done when:** every desk item of `catalog.json` has both images, `./mvnw test -Dtest=CreditsTest` passes, and on `/play/alchemy` (P8-12a) the rendered item and material images replace `roll-art.js`'s drawn keyboard and icons.

### P9-11 Badges, UI frames, destruction overlays, the duck squeak and the Open Graph image
`art` `feature` `area:art` `demo`
- **Req:** 10.10, 28.6, 28.7, 1.5
- **Design:** §8.7 ("Gaps the packs do not fill"), §16.4, D210
- **Depends on:** P9-03b, P9-04, P4-07, P8-12a (the alchemy page whose scene loads the overlays and the squeak), P8-02, P8-03 (the pages whose `PageMeta` default names the image)
- **Files:** `{static}/images/badges/`, `ui/`, `fx/` (crack overlays and shards, drawn), `{static}/images/og/campus.png` (one campus render), `{static}/favicon.ico`, `{static}/sounds/duck-squeak.ogg` (an `other-cc0` source), `{static}/js/scenes/alchemy-scene.js` (loads the `fx/` crack overlays and shards for the destruction and plays `duck-squeak.ogg` on a duck save, keeping the prototype's code-drawn effects when a file is missing), provenance files, `CREDITS.md`
- **Done when:** every badge in `catalog.json` has an emblem with its rarity frame; on `/play/alchemy` a presenter-forced destruction shows the drawn cracks and shards and a forced duck save plays the squeak (added to `docs/checklists/roll.md`); `GET /images/og/campus.png` answers `200` and the landing, post and concept pages' `og:image` names it; `./mvnw test -Dtest=CreditsTest` passes.
- [ ] **P9-11-L** (learn) Drill focus: how the scene picks a drawn overlay or the code-drawn fallback; where the Open Graph image is named once.

### P9-12 Ruth portrait pilot — done
`art` `feature` `area:art`
- [x] **Done** on `main` with fd12392 (the tool and the pilot) and approved by D221 (6bae900).
- **Req:** 11.7
- **Design:** §8.7 ("Portraits"), D207
- **Depends on:** —
- **Files:** `art/tools/assemble_portraits.py`, `art/tools/requirements.txt`, `art/portraits/ruth.json`, `art/portraits/props/`, `art/parts/kenney-modular-characters/`, `art/licenses/kenney-modular-characters.txt`, `art/portraits/pilot/ruth-neutral.png`, `art/sources.json`, `art/outputs.json`
- **Done when (checked):** `python art/tools/assemble_portraits.py ruth neutral` writes `art/portraits/pilot/ruth-neutral.png` from Modular Characters parts plus Ruth's drawn props (reading glasses, teal cardigan, Gerald), recorded in `art/outputs.json`; nothing was under `{static}/images/portraits/` at the time. A-09 followed.
- [ ] **P9-12-L** (learn) Drill focus: how a portrait is assembled from parts (layers, slots, props drawn at 4× and reduced); how `art/outputs.json` ties a PNG to its sources.

- [x] **A-09** Judge the Ruth portrait pilot `art/portraits/pilot/ruth-neutral.png` (D207). **Done:** approved in its alternative form, reading glasses low on the nose; the Modular Characters route holds for all 12 portraits (D221). `author`

### P9-13 Ruth's three portraits — done
`art` `area:art`
- [x] **Done** on `main` with 7aa3631 (made outside this plan, in Ruth's D221 glasses-low form).
- **Req:** 11.7
- **Design:** §8.7 ("Portraits", "Checks")
- **Depends on:** A-09 (done)
- **Files:** `{static}/images/portraits/ruth-neutral.png`, `ruth-pleased.png`, `ruth-worried.png`, `art/portraits/ruth.json`, `art/portraits/pilot/ruth-neutral.png`, provenance files
- **Done when (checked at merge):** the three files exist together in the glasses-low form, each recorded in `art/outputs.json`. **Still to confirm, by later tasks:** `./mvnw test -Dtest='AssetManifestTest,CreditsTest'` passes on them (P9-04's real-files run), and a dialogue line by Ruth shows the expression its beat asks for (P8-04's checklist, where beats first play).

### P9-14 Sunniva's, Barty's and Gavin's portraits — done
`art` `area:art`
- [x] **Done** on `main` with 7aa3631 (made outside this plan).
- **Req:** 11.7
- **Design:** §8.7 ("Portraits")
- **Depends on:** P9-13
- **Files:** `{static}/images/portraits/sunniva-*.png`, `barty-*.png`, `gavin-*.png` (three expressions each), `art/portraits/<character>.json`, `art/portraits/props/`, `art/parts/kenney-modular-characters/` (the extra parts), provenance files, `CREDITS.md`
- **Done when (checked at merge):** all 12 portrait files exist (the portrait task's end, §8.7) and every file has its `art/outputs.json` entry. **Still to confirm, by later tasks:** `./mvnw test -Dtest='AssetManifestTest,CreditsTest'` passes (P9-04), and each character's signature items from `docs/story.md` are visible, which the author checks in P8-04's beat playback.

### P9-15 Art closing check
`art` `area:art`
- **Req:** 15.9
- **Design:** §8.7 ("Versions", size target), project constraint 8 (credits)
- **Depends on:** P9-04 to P9-14, P8-11, P8-20
- **Files:** `art/README.md` (final size report), `CREDITS.md`
- **Done when:** `./mvnw test -Dtest='AssetManifestTest,CreditsTest'` passes with every building complete and all 12 portraits; the size of `{static}/images/` and `{static}/sounds/` is reported and under about 40 MB; every Kenney pack used has its licence in `art/licenses/`.

### Phase 9 parallelism map

P9-12, A-09, P9-13 and P9-14 are done (fd12392, D221, 7aa3631).

| Slot | Runs alone | Can run together |
|---|---|---|
| 1 | — | P9-01 |
| 2 | — | P9-02, then P9-03a, then P9-03b (the rig pilot: one rig, one layout, one manifest builder) |
| 3 | — | P9-04, then P9-09 |
| 4 | — | P9-06, P9-07, P9-08; P9-05 once P8-08 is merged; P9-10 once P8-12a is merged; P9-11 once P8-12a, P8-02 and P8-03 are merged |
| 5 | — | P9-15 |

Slot 4's tasks build in parallel but merge one at a time under the "Provenance files are append-only" rule, because each adds entries to `art/sources.json`, `art/outputs.json` and `CREDITS.md`, and P9-05 to P9-08 also change `art/scenes/campus.json` and the generated `{static}/maps/campus.json` (re-run `build_manifest.py` after each rebase). P9-11 also merges after P8-12a because both change `alchemy-scene.js`.

Tasks labelled `blender-mcp` (P9-03b in slot 2; P9-06, P9-07, P9-08 and P9-10 in slot 4) take the Blender MCP session one at a time; their headless `blender --background` renders and their tool code still run in parallel (process rule "Single-seat resources"). P9-05, P9-10 and P9-11 (slot 4) also carry `demo`: their done-criteria check pages of the running app, so they take the Compose demo one at a time with any other `demo` task running then.

## Phase 10 — Demo, quality gates and delivery

### P10-01a Demo data seeder, part 1: the players' progress, streaks, reputation and beats
`feature` `area:delivery`
- **Req:** 17.4, 13.4
- **Design:** §21.2 (`DemoDataSeeder`), §21.3 (order 4), §4.7
- **Depends on:** P2-14 (the seeder and its demo admin), P4-15, P5-06, P7-10
- **Files:** `{main}/admin/DemoDataSeeder.java` (extends P2-14's seeder with the players, in the same "no users exist" run), `{main}/admin/demo/DemoPlayers.java` (the player list), `{main}/admin/demo/DemoProgressScript.java`, `{test}/admin/DemoSeedIT.java`
- **Subtasks:**
  - [ ] About 10 players: a new player, mid-chapter-2 players with streaks, a test-out player, two level-15+ players, an opted-out player and a level-10 player who becomes the community author in part 2.
  - [ ] The merge commit message says "run `docker compose down -v` before the next `docker compose up`": a volume seeded by P2-14 already has a user, so the "no users" check would skip the players (P10-01b's Compose check starts that way).
  - [ ] Runs, attempts, lesson progress, weekly XP, streaks, reputation and seen beats written so they agree with the lessons each player has passed; levels from `LevelCurve` and wallets through `WalletService`, as §21.2 says; every player's `dailyGoal` and `placement` set explicitly; every player who has passed a lesson has `alchemyUnlocked = true`, `alchemyTutorialDone = true` and `onboardingStep = DONE`, so the 2-minute demo (P10-15) meets neither the tutorial banner nor the tutorial overlay; the new player keeps the registration values (`onboardingStep = PLACEMENT`, both alchemy flags false); enough scored attempts on chapter 1 and 2 challenges that the lowest-success-rate metric is not empty with `min-scored-attempts=3`.
- **Done when:** `./mvnw verify -Dit.test=DemoSeedIT` passes: seeding into an empty database creates the admin and the players once and is skipped when users exist; every seeded player's level matches `LevelCurve` for their XP; the metrics response lists at least one low-success challenge; the Weekly XP board ranks the seeded players and not the opted-out one; every seeded player with a passed lesson reads `onboardingStep: DONE`, `alchemyUnlocked: true` and `alchemyTutorialDone: true` (read through `PlayerProfileRepository`), and the new player reads `onboardingStep: PLACEMENT` with both flags false.
- [ ] **P10-01a-L** (learn) Drill focus: why the seeder writes through services; which rows must agree for a seeded player's level, streak and beats to look right.

### P10-01b Demo data seeder, part 2: items, enhancement history, announcements, the community author and the blog posts
`feature` `area:delivery` `demo`
- **Req:** 17.4, 15.11
- **Design:** §21.2 (`DemoDataSeeder`), §4.7, §14.3, §15
- **Depends on:** P10-01a, P5-03, P5-05, P6-03, P5-08, P3-10
- **Files:** `{main}/admin/demo/DemoInventoryScript.java`, `{main}/admin/demo/DemoCommunityScript.java`, `{main}/admin/DemoDataSeeder.java` (calls both), `{test}/admin/DemoSeedIT.java`
- **Subtasks:**
  - [ ] The two level-15+ players own `+9` to `+13` items with `levelReachedAt` set, an enhancement history of `EnhancementAttempt` rows that ends at each item's level (written as records, no roll is made, so `SecureRandom` stays the only source of real outcomes), and the matching announcements; materials through `WalletService`.
  - [ ] The level-10 author has approved, pending and rejected community challenges (the approved one published in the library); the three blog posts with their front-matter status and dates (A-11, P3-10).
- **Done when:** `./mvnw verify -Dit.test=DemoSeedIT` passes (the seeded author has exactly 1 pending submission; the alchemy board lists both level-15+ players; the feed holds a `+13` announcement; the three posts are published with the approved dates), and `docker compose down -v && docker compose up --build` shows the seeded players on both leaderboards.
- [ ] **P10-01b-L** (learn) Drill focus: why the seeder writes a history instead of rolling; which rows must agree for the alchemy board and the feed to look right.

### P10-02 Route catalogue completeness
`test` `area:security`
- **Req:** 18.7, 3.2, 3.3, 3.4, 3.5, 3.6, 18.1
- **Design:** §24.3, §24.1 (the validation table for every §7.3 row), §7.3
- **Depends on:** every task that adds a route (P2 to P8)
- **Files:** `{test}/security/AuthorizationMatrixIT.java` (the "only mapped routes" filter removed; a new test fails if a `RouteCatalog` or `PageRouteCatalog` entry without the `localOnly` flag has no handler, and the matrix checks the `localOnly` entries, which have no handler in the `test` profile, separately: ADMIN gets `404` (§24.3: the presenter routes are `404` in `test` and `prod`), and the other roles get the chain's usual refusal before routing, `401` anonymous and `403` PLAYER on the API routes, `302 /login?next=…` anonymous and `404` PLAYER on the page), `{test}/common/RequestValidationCoverageTest.java` (scans `com.destiny` with `ClassPathScanningCandidateComponentProvider` for `@RestController` classes, collects the type of every `@RequestBody` parameter, and fails for each record with no `<Record>ValidationTest` class on the test classpath; process rule "Request validation tests")
- **Done when:** `./mvnw verify -Dit.test=AuthorizationMatrixIT` passes with every route of §7.4 run as anonymous, PLAYER and ADMIN (session routes with and without a cookie), every page of §8.1 requested as anonymous, player and admin, and the presenter routes and `/admin/alchemy/prototype` answering `404` to an ADMIN; `./mvnw test -Dtest=RequestValidationCoverageTest` passes, and fails when one `*ValidationTest` class is moved away for the check (and moved back). `BrunoCollectionTest` (P10-03) still requires a Bruno request for the `localOnly` routes, because the collection runs against `local`.

### P10-03 Bruno collection skeleton, setup, anonymous folder and its checks
`test` `feature` `area:delivery` `Q25` `name` `demo`
- **Req:** 18.5, 18.1, 3.5, 3.2, 3.3
- **Design:** §24.4 ("Logins and tokens", "Checks on the collection", "Limits per run")
- **Depends on:** P10-01b, P10-02
- **Files:** `src/test/resources/bruno/pending-folders.txt` (the folders not written yet: `10-learning`, `20-economy-alchemy`, `30-community`, `40-admin-content`, `50-admin-users`, `60-account-teardown`), `bruno/destiny/bruno.json`, `collection.bru` (pre-request script: role token, renewal through the refresh route, fallback logins), `environments/local.bru` (`baseUrl`, `adminEmail`, `authorEmail`, `lessonAnswers`, `communityPromptPreview`, `communityAnswer`), `00-setup/*.bru` (`runId`, register P and Q, log in admin and author, find user ids), `90-anonymous/*.bru` (public routes and wrong-role checks), `{test}/bruno/BrunoCollectionTest.java`
- **Subtasks:**
  - [ ] Check `bru.setVar`, `bru.getVar`, `bru.runRequest`, `req.setHeader` against Bruno CLI 4.4.0 (`npm i -g @usebruno/cli@4.4.0`); record what was checked.
  - [ ] Session-chain requests send `Origin`, an explicit `Cookie` header and `Content-Type: application/json`; this includes the bodyless renewal request in `collection.bru`, which P2-04 would otherwise refuse with `415 UNSUPPORTED_MEDIA_TYPE`.
  - [ ] `BrunoCollectionTest` maps each `RouteCatalog` route to the folder that must hold its request; a route whose folder is listed in `pending-folders.txt` is reported in the test output, not failed. Each of P10-04 to P10-07 removes its folder from the file, and P10-08 deletes the file, after which every route must be covered.
- **Done when:** `bru run --env local 00-setup 90-anonymous` passes against the demo, and `./mvnw test -Dtest=BrunoCollectionTest` passes its three checks (every `RouteCatalog` route outside the pending folders has a request, destructive requests use only runtime ids, and the answer tables grade as correct with the real graders over the seed JSON); deleting a request from `90-anonymous` makes it fail naming the route.
- [ ] **P10-03-L** (learn) Drill focus: how the collection logs in three roles without the cookie jar; why ids must come from runtime variables.

### P10-04 Bruno folder 10-learning
`test` `area:delivery` `Q1` `name` `demo`
- **Req:** 18.5
- **Design:** §24.4 ("Fixtures": lessons 1 and 2, review, mentor, beats, report)
- **Depends on:** P10-03
- **Files:** `bruno/destiny/10-learning/*.bru`, `src/test/resources/bruno/pending-folders.txt` (removes `10-learning`)
- **Done when:** `bru run --env local 00-setup 10-learning` passes: P passes `hello-checkout`, answers `making-decisions` with one deliberate wrong first answer, finishes a review that empties the pool, sends one mentor message (`200` or `503 AI_UNAVAILABLE`), marks beats seen and reports a problem; `./mvnw test -Dtest=BrunoCollectionTest` passes with `10-learning` no longer pending.

### P10-05 Bruno folder 20-economy-alchemy
`test` `area:delivery` `Q29` `name` `demo`
- **Req:** 18.5
- **Design:** §24.4 (grant, purchase, desk, quote, duck refusal, presenter, enhancement)
- **Depends on:** P10-04
- **Files:** `bruno/destiny/20-economy-alchemy/*.bru`, `src/test/resources/bruno/pending-folders.txt` (removes `20-economy-alchemy`)
- **Done when:** `bru run --env local 00-setup 10-learning 20-economy-alchemy` passes, including the `+1` quote with `useRubberDuck=true` → `400 DUCK_NOT_APPLICABLE` and a presenter-forced `SUCCESS`; `./mvnw test -Dtest=BrunoCollectionTest` passes with the folder no longer pending.

### P10-06 Bruno folder 30-community
`test` `area:delivery` `name` `demo`
- **Req:** 18.5
- **Design:** §24.4 (the seeded author's submission, re-queued pre-check, reject; P's solve and vote)
- **Depends on:** P10-03
- **Files:** `bruno/destiny/30-community/*.bru`, `src/test/resources/bruno/pending-folders.txt` (removes `30-community`)
- **Done when:** `bru run --env local 00-setup 30-community` passes, the author's pending count returns to 1, and `./mvnw test -Dtest=BrunoCollectionTest` passes with the folder no longer pending.

### P10-07 Bruno folder 40-admin-content
`test` `area:delivery` `name` `demo`
- **Req:** 18.5
- **Design:** §24.4 (draft chapter `bruno-{{runId}}` on `lab`, lesson, challenge, beat, reward, milestone, offer, post, preview, promotion, delete order)
- **Depends on:** P10-03
- **Files:** `bruno/destiny/40-admin-content/*.bru`, `src/test/resources/bruno/pending-folders.txt` (removes `40-admin-content`)
- **Done when:** `bru run --env local 00-setup 40-admin-content` passes, every `DELETE` really deletes (`404` afterwards), and the seeded community entry ends `PUBLISHED`; `./mvnw test -Dtest=BrunoCollectionTest` passes with the folder no longer pending.

### P10-08 Bruno folders 50-admin-users and 60-account-teardown
`test` `area:delivery` `name` `demo`
- **Req:** 18.5
- **Design:** §24.4 (`50-admin-users`, `60-account-teardown`)
- **Depends on:** P10-05, P10-06, P10-07
- **Files:** `bruno/destiny/50-admin-users/*.bru`, `bruno/destiny/60-account-teardown/*.bru`; deletes `src/test/resources/bruno/pending-folders.txt`
- **Done when:** the full `bru run --env local` passes and `./mvnw test -Dtest=BrunoCollectionTest` passes with no pending file, so every `RouteCatalog` route has a request.

### P10-09 Bruno repeatability and rate-limit check
`test` `area:delivery` `name` `demo`
- **Req:** 18.5
- **Design:** §24.4 ("repeatable", "Writes to seeded records", "Limits per run")
- **Depends on:** P10-08
- **Files:** `bruno/destiny/README.md` (how to run, the reset command, the five-runs-per-hour limit)
- **Done when:** after `docker compose restart app` (the rate-limit buckets are in memory, so the partial runs of P10-03 to P10-08 no longer count), two full runs straight after each other pass, three more full runs pass, and a sixth full run within the same hour fails at registration with `429 RATE_LIMITED`, and `docker compose down -v && docker compose up` restores the seeded state.

### P10-10 Exposure and secrets sweep
`test` `area:security` `demo`
- **Req:** 17.3, 18.4, 23.6
- **Design:** §6.1 (verification sweep), §6.8
- **Depends on:** P10-08
- **Files:** `docs/checklists/exposure-sweep.md`
- **Done when:** a repository search for `0.0.0.0`, `[::]`, `bind-address`, `ports:`, `--host`, `permitAll`, `csrf().disable` and credential-looking literals is recorded with each hit explained as loopback, inside an unpublished container or covered by §6.1; `docker compose ps` publishes only `127.0.0.1:8080` and `127.0.0.1:8025`; `/actuator` and every path other than `/health` give `404`.

### P10-11 Class and use-case diagrams against the final code
`docs` `area:delivery` `name`
- **Req:** —
- **Design:** §4.1 (closing re-check task), §4.2, §5
- **Depends on:** P10-08
- **Files:** `docs/diagrams/class-diagram.md`, `docs/diagrams/use-case-diagram.md`, `{test}/docs/ClassDiagramCoverageTest.java` (lists every `@Entity` and `@Embeddable` under `com.destiny` with its persistent fields and associations by reflection and fails on any that the Mermaid views of `class-diagram.md` lack, so the diagram cannot drift after release); `design.md` is not changed (differences are listed in the task for the author, starting with the one known naming difference: the pure rule class `UnlockRules`, which §3.2's package tree calls `UnlockService`)
- **Done when:** `./mvnw test -Dtest=ClassDiagramCoverageTest` passes, so every JPA entity and embeddable under `{main}` appears in the class diagram with its persistent attributes and associations, every route group of the use-case diagram exists, and the author has accepted any difference.

### P10-12 README, part 1: description, diagrams, setup and technologies
`docs` `area:delivery` `Q33` `name`
- **Req:** 17.1, 17.2, 17.3, 17.4, 16.6
- **Design:** §4.1, §5, §2, §6.1 (SSH forward), §17.4 (demo hardware), §21.2, §21.3, §8.1 (bootcamp context belongs in the README, D212)
- **Depends on:** P10-11, P10-09
- **Files:** `README.md`
- **Subtasks:**
  - [ ] **Description**: what Destiny is and why each major feature is in it, that it is the author's Ironhack Java Backend final project (the one place this is said, D212), the AI bonus features.
  - [ ] **Class Diagram**: the five views; the use case diagram with its legend.
  - [ ] **Setup**: one command, minimum demo hardware, first-start model download and the default model P6-11 settled on (`qwen3:4b`, or `qwen3:1.7b` if it had to change, §17.4), demo admin credentials, OpenAI with `.env`, SSH port forward, Mailpit, the Bruno section (how to run, rate limits, reset), production notes (TLS proxy, two database users, `log_bin_trust_function_creators`, backups before migrations, first-admin variables and `admin` allowed).
  - [ ] **Technologies Used** with the reason for each choice (§2, Phaser 3.90.0 and Q33).
- **Done when:** a fresh clone followed step by step from the README on a clean machine reaches a working demo, and every Mermaid block renders on GitHub (author checks on the pushed branch).

### P10-13 README, part 2: routes, links, future work, resources, team, licence and badges
`docs` `area:delivery` `Q1` `Q25` `Q27` `name`
- **Req:** 18.1
- **Design:** §7.4, §6.5 ("User (cookie)"), §25 (rubric alignment), §8.7 (`CREDITS.md`)
- **Depends on:** P10-12, P1-07
- **Files:** `README.md`, `CREDITS.md`, `{test}/docs/ReadmeRoutesTest.java`
- **Subtasks:**
  - [ ] **Controllers and Routes structure**: one table per controller from §7.4 with method, path, role (Public, User, User (cookie), Player, Admin, Admin (local)), request, response and status codes, including `202`, `405`, `413`, `503` (Q1) and the session chain's `415 UNSUPPORTED_MEDIA_TYPE` (Questions for the author, entry 12).
  - [ ] **Extra links**: slides, project board, Bruno collection. **Future Work**: code execution sandbox, branching story, Phaser 4, `spring-ai-session` migration (Q27), Redis for multi-instance, MCP server, more chapters. **Resources**: `CREDITS.md` (Kenney CC0, word lists, sound sources), libraries. **Team members**. **License**: MIT for code and content, Kenney CC0, community submissions CC BY-SA 4.0. Badges: CI build, licence, Java 25, Spring Boot 4.2.
- **Done when:** `./mvnw test -Dtest=ReadmeRoutesTest` passes (`{test}/docs/ReadmeRoutesTest.java`, added to this task's files, parses the README's route tables and fails on any `RouteCatalog` route missing from them, so the README cannot drift after release), the README has the nine brief sections in order plus licence and badges, and the CI badge shows the latest `main` build.

### P10-14 Presentation
`docs` `area:delivery` `name`
- **Req:** —
- **Design:** project constraint 9
- **Depends on:** P10-12
- **Files:** `docs/presentation/destiny-slides.md` (Marp source), `docs/presentation/destiny-slides.pdf` (exported); the format follows Questions for the author, entry 7
- **Subtasks:**
  - [ ] 7–11 slides in the brief's order: title; about me (placeholders for A-15); elevator pitch (what, how, why); technical challenge and how it was overcome; biggest mistake and the lesson; "DEMO" with the local link; closing. No code, no technology-only slide, no GitHub graphs; campus and roll screenshots.
- **Done when:** the PDF exports with 7–11 slides, a timed read-through of the slide part takes about 3 minutes, and the author approves the draft.

### P10-15 Demo script and kit
`docs` `area:delivery` `name` `demo`
- **Req:** 17.7, 17.1
- **Design:** §12.5 (presenter switch), §21.2, §24.4 (reset before a demo)
- **Depends on:** P10-01b, P8-21, P8-22 (every page task, including the landing, campus, run, mentor, alchemy and leaderboard pages the script walks through)
- **Files:** `docs/presentation/demo-script.md`
- **Subtasks:**
  - [ ] A 2-minute path (landing and sample → log in as a seeded player → campus → one challenge with the mentor → alchemy with a presenter-forced `+10` success and a forced destruction → leaderboard announcement), the reset command, pre-pulled model, the fallback if the model is slow (the in-character unavailable message), and a checklist to run 30 minutes before.
- **Done when:** the author runs the script end to end twice within 2 minutes on the demo machine.

### P10-16 Design-review conformance check
`test` `area:delivery`
- **Req:** —
- **Design:** §26.1, §26.2, §26.3, §26.4, §26.5, §26.6, §26.7, §26.8, §26.9, §26.10, §26.11, §26.12, §26.13, §26.14, §26.15, §26.16
- **Depends on:** P10-08, P8-22, P9-15
- **Files:** `docs/checklists/design-review-conformance.md`
- **Subtasks:**
  - [ ] For every finding marked "Addressed" in the sixteen review-response tables of design §26, and every row of the §26.12 decision table, name the class, test or page that carries it and tick it; list anything missing as a new task on the board.
- **Done when:** `docs/checklists/design-review-conformance.md` lists every §26 finding with its evidence (a test name, a file or a checklist line) and no row is left without one, or each missing one has a board task.

### P10-17 Release check
`test` `area:delivery` `demo`
- **Req:** 17.1, 18.5, 18.6, 18.7
- **Design:** §24 (all), §21.2
- **Depends on:** every earlier task
- **Files:** `docs/checklists/release.md`
- **Done when:** on a fresh clone: `./mvnw verify` green; `./mvnw -Punused-check verify` green (no unused imports, private members or local variables; recorded in `docs/checklists/release.md`; Questions for the author, entry 11), and a search for commented-out code and `TODO` finds none; `docker compose up --build` works with no `.env`; a full Bruno run passes twice; every checklist under `docs/checklists/` is ticked; every learn task is signed off; every board item except P10-17 itself, A-14, A-15 and A-16 is closed (those four close afterwards, so "all tracked tasks are completed" holds on the board when A-16 closes).

- [ ] **A-14** Make the repository public and submit the deliverables (repository URL, board URL, presentation file in the repository). `author` · **Depends on:** A-13 (Phase 0), P10-16, P10-17.
- [ ] **A-15** Fill in the "About me" slides, rehearse the 5-minute presentation (3 minutes of slides, 2 of demo) with the demo kit, at least twice against a timer. `author` · **Depends on:** P10-14, P10-15.
- [ ] **A-16** Give the final presentation and demo. `author` · **Depends on:** A-14, A-15.

### Phase 10 parallelism map

| Slot | Runs alone | Can run together |
|---|---|---|
| 1 | — | P10-01a, P10-02 |
| 2 | — | P10-01b |
| 3 | P10-03 (collection-level script, environment and the pending list) | — |
| 4 | — | P10-04, P10-06, P10-07 (separate folders) |
| 5 | — | P10-05 |
| 6 | — | P10-08, then P10-09, P10-10 and P10-11 together |
| 7 | — | P10-12 then P10-13 (`README.md` is shared); P10-14 once P10-12 is merged; P10-15 and P10-16 beside them |
| 8 | P10-17 | — |

P10-04 to P10-08 each edit `src/test/resources/bruno/pending-folders.txt`, so they merge one after another.

Tasks labelled `demo` in the same slot (P10-04, P10-06 and P10-07 in slot 4; P10-09 and P10-10 in slot 6; P10-15 in slot 7) take the Compose demo one at a time, each starting from `docker compose down -v` so its Bruno run meets the seeded state and fresh rate-limit buckets; their code work still runs in parallel (process rule "Single-seat resources").

## Cross-phase order at a glance

```
A-01 ─► A-04 ─► A-02 ─► P1 ─► P2 ─► P3 ─► P4 ─► P5 ─┬─► P6 ─► P7 ─► P10
                                                   └─► P8 (pages follow their APIs; most also wait for P7-02 or P7-03)
P2-11, P2-12 ─► P8-01 ─┐
P2-14 demo admin ──────┴─► P8-11 roll port ─► P5-02, P5-03 (alchemy backend) ─► P8-12a ─► P8-12b, P8-13
A-10 roll tuning (any time, on the prototype) ─┐
P8-11 roll port ───────────────────────────────┴─► P8-21 tuned roll ─► P8-12a, P8-12b, P8-13
A-13 (Phase 0) ─► A-18 rename scope (for (a) or (b)) ─► A-04, P1-01;  A-13 ─► A-14
P9-08 ─► P8-09;  P9-06, P9-07 ─► P8-10;  P8-12a ─► P9-10 ─► P8-13
P8-22 (every page) ─► P10-15 demo script
A-05 ─► A-06 ─► P9 (rig pilot P9-02/P9-03a/P9-03b first, with the whole layout; runs beside P2–P8) ─► P9-04 ─► P9-09 ─► P8-08 campus spike
P6-09, P6-10 (branches) ─► P6-11 latency gate ─► merge of all three
P7-05 ─► P7-06 ─► P6-06 ─► P7-03   (P6 and P7 interleave: P6-06 needs P7-06, P7-03 needs P6-06)
P9-12, A-09, P9-13, P9-14 done (fd12392, D221, 7aa3631);  A-11 ─► P3-10 ─► P10-01b
P10-17 ─► A-14 ─► A-16
```

The binding order notes of the design are kept: the first migration task proves V9 as the non-root user (P1-06, §4.7); the catalog is written in the economy task with the three `TRUSTED_BY_*` milestones at +2 (P4-07, §4.7); the first art task is the rig pilot, ending with the Annex complete (P9-02, P9-03a, P9-03b, §8.7); the first campus task is the spike on the pilot's output (P8-08, §8.3); the roll port is the first alchemy task, before the alchemy backend and the shop and inventory UI (P8-11 before P5-02, P5-03, P8-04, P8-12a, P8-12b and P8-13, §13.6); the roll is tuned with the author's feedback before the rest of the alchemy UI is finished (A-10 and P8-21 before P8-12a, P8-12b and P8-13, Req 28.10); the AI latency criterion holds before the AI features merge (P6-11 gates P6-09 and P6-10, §17.4); Ruth's pilot portrait came before the other 11 (P9-12, A-09, §8.7); the Bruno, security, AI and sound tasks check the library names the design left to them (P10-03, P2-04, P6-07, P8-20); the closing diagram re-check (P10-11, §4.1) and the exposure sweep (P10-10, §6.1) close the build.

## Traceability check

**Method.** A script (kept outside the repository, at `.agents/tasks/destiny-tasks-plan-wf5b11/trace2.py`) reads `requirements.md` and counts the numbered acceptance criteria of Requirements 1–34; reads the `##`/`###` headings of `design.md` and lists its leaf sections; then reads this plan's `Req:` and `Design:` lines (and the `Req:`/`§` references of the C- and A- entries) and maps each criterion and each section to the tasks that cite it. §24.1 (unit-test cases) and §24.2 (integration-test cases) are also mapped to every task whose done-criterion cites them, because most of their cases live in the done-criteria. A citation of a whole `##` section (P8-14 §14, P8-16 and P10-01b §15, P10-17 §24) is not expanded into its leaf rows. The script also reports unknown criterion and section numbers, duplicate task ids, Q tags outside Q1–Q13, Q15–Q18, Q20–Q34, and `feature` tasks without a learn task.

**Result.** 268 of 268 acceptance criteria are mapped to at least one task id; 124 of 124 leaf design sections (§1 to §27, counting each `###` subsection and each `##` section without subsections) are mapped; no unknown criterion or section numbers; no duplicate ids; every open question from Q1–Q13, Q15–Q18 and Q20–Q34 tags at least one task and no other Q is used; every `feature` task has its learn task. The plan has 166 entries: 5 finished prerequisites (C-01 to C-05), 18 author tasks (A-01 to A-18, of which A-03 and A-09 are done and A-07, A-08, A-12 and A-17 are conditional) and 143 agent tasks (P9-12, P9-13 and P9-14 done), 113 of them with a learn task.

### Requirement criteria → tasks

| Req | Criterion → task ids |
|---|---|
| 1 | 1.1 P8-02 · 1.2 P3-05, P8-02 · 1.3 P8-02 · 1.4 P4-19, P8-02 · 1.5 P2-11, P8-02, P8-03, P9-11 |
| 2 | 2.1 P2-05, P2-12 · 2.2 P2-02, P2-05 · 2.3 P2-02 · 2.4 P2-05 · 2.5 P2-05 · 2.6 P2-01, P2-05 · 2.7 P2-04, P2-06 · 2.8 P2-06 · 2.9 P2-06 · 2.10 P2-05 · 2.11 P2-04, P2-06, P2-09, P7-01 · 2.12 P2-08, P2-12 · 2.13 P2-07, P2-08 · 2.14 P1-05, P2-08, P2-14 · 2.15 P2-05 · 2.16 P2-01, P2-12, P8-15, P9-09 · 2.17 P2-05, P2-12 · 2.18 P2-02 · 2.19 P2-04, P2-06 |
| 3 | 3.1 P2-01 · 3.2 P2-03, P2-04, P10-02, P10-03 · 3.3 P2-03, P7-01, P10-02, P10-03 · 3.4 P2-03, P4-04, P5-07, P6-02, P10-02 · 3.5 P2-03, P2-05, P2-12, P4-19, P5-07, P8-02, P10-02, P10-03 · 3.6 P2-03, P5-05, P10-02 |
| 4 | 4.1 P1-06, P3-01 · 4.2 P3-01, P3-02 · 4.3 P3-01, P3-02 · 4.4 P3-01, P3-02, P7-06 · 4.5 P3-03, P3-06 · 4.6 P3-03, P3-05, P3-06, P7-05 · 4.7 C-01 · 4.8 C-02 · 4.9 C-02, P3-03 · 4.10 C-02, P3-02 |
| 5 | 5.1 P4-10, P8-08, P8-09, P9-02, P9-03a, P9-03b, P9-04, P9-05 · 5.2 P8-04, P8-09, P8-22 · 5.3 P4-10, P8-09, P8-10, P9-03b, P9-04, P9-06, P9-07 · 5.4 P8-10, P9-09 · 5.5 P8-08, P8-09, P8-22, P9-05 · 5.6 P4-10, P8-09, P9-03a, P9-08 · 5.7 P4-03, P4-10, P8-04, P8-09 · 5.8 P4-03, P4-13 · 5.9 P4-03, P4-10, P4-13 · 5.10 P4-11 · 5.11 P4-03, P4-10, P4-11 |
| 6 | 6.1 P3-01, P3-08 · 6.2 P3-08, P8-06a · 6.3 P3-03, P3-08, P8-06b · 6.4 P3-08, P8-06b · 6.5 P3-03, P3-07, P3-08, P8-06b · 6.6 P8-01, P8-06a · 6.7 P4-12, P8-06c · 6.8 P2-03, P3-07, P6-04, P6-08 · 6.9 P4-12, P8-06c · 6.10 P1-06, P3-02, P4-01, P4-09 · 6.11 P4-12 · 6.12 P4-01, P4-12, P6-09 · 6.13 P3-08 |
| 7 | 7.1 P4-01 · 7.2 P4-01 · 7.3 P4-01 · 7.4 P4-01 · 7.5 P4-01 · 7.6 P4-09, P4-12, P8-06c · 7.7 P4-07, P4-09 · 7.8 P1-08, P3-09 |
| 8 | 8.1 P4-02, P4-13 · 8.2 P4-02, P4-13 · 8.3 P4-02 |
| 9 | 9.1 P4-02, P4-09, P4-12, P4-14, P6-04, P7-08 · 9.2 P4-02, P4-09 · 9.3 P4-02, P4-09 · 9.4 P1-03, P4-02 |
| 10 | 10.1 P4-06 · 10.2 P4-06 · 10.3 P4-06, P4-07, P5-01 · 10.4 P4-17, P8-01, P8-04, P8-14 · 10.5 P4-08, P4-17, P8-13 · 10.6 P4-08, P8-13 · 10.7 P4-08 · 10.8 P4-06 · 10.9 P4-08, P5-03, P8-11, P8-12a, P8-13, P9-10 · 10.10 P4-06, P4-07, P8-13, P8-22, P9-11 · 10.11 P4-06 · 10.12 P4-07, P9-10 |
| 11 | 11.1 P3-04, P4-04, P4-13, P4-15, P8-04, P8-05, P8-09 · 11.2 C-03 · 11.3 C-03 · 11.4 P4-15 · 11.5 P3-04 · 11.6 C-02, P3-04, P4-15 · 11.7 P3-04, P4-15, P8-01, P8-04, P9-04, P9-12, P9-13, P9-14 · 11.8 C-03 · 11.9 C-03 · 11.10 C-03, P4-15, P8-01 |
| 12 | 12.1 P4-08, P4-17, P8-04 · 12.2 P4-10, P8-04 · 12.3 P4-17, P8-13, P8-15 · 12.4 P7-03, P8-15 · 12.5 P2-06, P2-09, P8-15 |
| 13 | 13.1 P7-01, P7-03, P8-17 · 13.2 P7-01, P8-17 · 13.3 P7-02, P8-17 · 13.4 P7-10, P8-17, P10-01a · 13.5 P7-02, P8-17 · 13.6 P1-06, P2-13, P5-04, P6-03, P6-06, P7-01, P7-02, P7-03, P7-05, P7-06, P7-07, P8-17 · 13.7 P5-05, P5-07, P7-01 |
| 14 | 14.1 P7-05, P7-06, P7-07, P8-18a, P8-18b, P8-18c, P8-18d · 14.2 P5-02, P7-07 · 14.3 P3-02, P7-05, P7-06, P7-07, P8-18a, P8-18b · 14.4 P4-12, P7-06, P8-18b · 14.5 P7-05, P7-06 · 14.6 P7-08, P8-18d · 14.7 P3-01, P4-10, P7-05, P8-18a · 14.8 P7-09, P8-19 · 14.9 P7-01, P8-17 |
| 15 | 15.1 P8-03 · 15.2 P3-05, P3-10, P5-08 · 15.3 P5-08 · 15.4 P8-03 · 15.5 P8-03 · 15.6 P5-08, P8-03 · 15.7 P5-08, P8-19 · 15.8 P5-08 · 15.9 P3-05, P5-08, P9-01, P9-15 · 15.10 P8-03 · 15.11 C-05, P3-05, P3-10, P10-01b |
| 16 | 16.1 P6-08 · 16.2 P6-07, P6-10 · 16.3 P6-08, P6-09 · 16.4 P6-09, P8-07 · 16.5 P6-07, P6-09, P7-03, P8-02 · 16.6 P6-07, P6-09, P6-10, P6-11, P8-07, P10-12 |
| 17 | 17.1 P1-05, P6-07, P6-11, P10-12, P10-15, P10-17 · 17.2 P1-02, P1-05, P6-07, P6-11, P10-12 · 17.3 P1-01, P1-02, P1-05, P10-10, P10-12 · 17.4 P2-04, P2-10, P2-14, P3-06, P10-01a, P10-01b, P10-12 · 17.5 P1-03, P2-10 · 17.6 P2-08, P2-09, P2-10 · 17.7 P2-10, P5-04, P10-15 |
| 18 | 18.1 P1-04, P10-02, P10-03, P10-13 · 18.2 P1-04, P3-02 · 18.3 P2-11 · 18.4 P1-02, P2-03, P10-10 · 18.5 P10-03, P10-04, P10-05, P10-06, P10-07, P10-08, P10-09, P10-17 · 18.6 P1-07, P3-08, P4-01, P4-02, P4-03, P5-02, P10-17 · 18.7 P2-03, P10-02, P10-17 |
| 19 | 19.1 P4-09, P4-13 · 19.2 P4-05, P4-13 · 19.3 P4-05, P4-13 · 19.4 P4-07, P5-01, P8-13 · 19.5 P5-01, P8-13 · 19.6 P5-01 · 19.7 P4-05, P5-01 · 19.8 P5-01 · 19.9 P1-06, P4-05, P5-01 · 19.10 P2-05 · 19.11 P2-05, P2-06, P4-05 · 19.12 P1-08, P3-09 |
| 20 | 20.1 P5-03, P8-12a · 20.2 P4-13, P8-04, P8-12b · 20.3 P5-03, P8-12a · 20.4 P5-02 · 20.5 P5-02, P5-03, P8-12a · 20.6 P5-02, P5-03 · 20.7 P5-02 · 20.8 P5-02 · 20.9 P5-02, P5-03 · 20.10 P5-01, P8-13 · 20.11 P1-03, P5-02, P5-03 · 20.12 P5-03 · 20.13 P5-03, P8-12a · 20.14 P5-03 · 20.15 P5-02 · 20.16 P5-03, P8-12a · 20.17 P1-08, P5-02 |
| 21 | 21.1 P5-05, P8-14 · 21.2 P4-09, P5-05, P6-04, P8-14 · 21.3 P5-05, P8-14 · 21.4 P5-05, P5-06, P8-14 · 21.5 P4-17, P5-05, P7-03, P8-14, P8-15 · 21.6 P4-07, P5-06 · 21.7 P5-05, P7-08 · 21.8 P5-03, P5-05, P8-14 |
| 22 | 22.1 P5-07, P8-14 · 22.2 P5-05, P8-14 · 22.3 P8-03, P8-14 · 22.4 P5-07, P7-03, P8-14 |
| 23 | 23.1 P8-02 · 23.2 P8-02 · 23.3 P7-04, P8-15 · 23.4 P7-03 · 23.5 P1-06, P7-03, P7-10 · 23.6 P2-03, P2-11, P8-02, P10-10 |
| 24 | 24.1 P4-04, P4-12, P8-06c · 24.2 P4-12, P8-06c · 24.3 P4-04, P4-11, P8-06a · 24.4 P4-11 · 24.5 P3-07, P4-11 · 24.6 P4-11, P8-06a · 24.7 P4-11, P8-07 · 24.8 P2-07, P4-12 · 24.9 P4-04, P4-16, P7-09, P8-07 |
| 25 | 25.1 P4-04, P4-14, P6-04, P8-04, P8-09, P9-08 · 25.2 P4-12, P4-14 · 25.3 P4-14 · 25.4 P4-10, P4-14, P8-04 |
| 26 | 26.1 P4-13, P8-06a · 26.2 P4-10, P4-11, P9-08 · 26.3 P4-03, P4-13 · 26.4 P4-03, P4-13, P8-10 · 26.5 P4-13 · 26.6 P4-03, P4-10, P4-11, P4-13 · 26.7 P4-03, P4-10, P4-13 |
| 27 | 27.1 P4-09 · 27.2 P4-06, P4-07, P4-09, P7-07 · 27.3 P3-04, P4-03, P4-15 · 27.4 P4-03, P4-09 |
| 28 | 28.1 P8-11 · 28.2 P8-12a, P9-10 · 28.3 P8-11 · 28.4 P8-11 · 28.5 P8-11 · 28.6 P8-11, P9-11 · 28.7 P8-11, P9-11 · 28.8 P8-11 · 28.9 P5-03, P8-12a · 28.10 C-04, P8-11, P8-21 · 28.11 P8-12a · 28.12 C-04, P8-11, P8-21 |
| 29 | 29.1 P3-04, P4-13, P4-15, P8-04, P8-05, P8-06c, P8-12b · 29.2 P4-17, P8-05 |
| 30 | 30.1 P2-01, P4-17, P8-05, P8-15 · 30.2 P4-02, P4-09 · 30.3 P4-17, P8-04 |
| 31 | 31.1 P4-18, P5-06, P6-03, P6-05, P7-02 · 31.2 P4-18, P8-04 · 31.3 P2-08, P4-18 |
| 32 | 32.1 P1-02, P8-01, P8-06c, P8-11, P8-20 · 32.2 P2-11, P8-09, P8-22 · 32.3 P2-11, P8-04, P8-06a, P8-06b, P8-06c, P8-08, P8-09, P8-22 |
| 33 | 33.1 P3-03, P3-05, P8-03 · 33.2 P8-03 · 33.3 P8-03 |
| 34 | 34.1 P6-02, P6-03, P8-16 · 34.2 P6-01, P6-02 · 34.3 P6-02, P8-16 · 34.4 P6-04, P8-16 · 34.5 P6-06, P8-19 · 34.6 P6-03, P6-10, P8-16, P8-19 · 34.7 P6-02, P8-16 · 34.8 P6-03 · 34.9 P6-04, P6-05 · 34.10 P6-04, P6-05 · 34.11 P4-07, P6-03 · 34.12 P6-04, P8-16 · 34.13 P6-02, P8-16 · 34.14 P6-06, P8-16, P8-19 · 34.15 P6-04, P6-06, P8-16 · 34.16 P6-01, P6-02, P8-16 · 34.17 P6-01, P8-16 · 34.18 P4-16, P6-04, P7-09, P8-07 |

### Design sections → tasks

§25 is the requirements-to-design table that this check extends; §26 holds the review responses, which P10-16 checks one by one; §27 holds the open questions, carried as Q tags and answered through A-03.

| Section | Task ids |
|---|---|
| §1 | P1-01 |
| §2 | P1-01, P8-01, P9-01, P10-12 |
| §3.1 | P1-05 |
| §3.2 | P1-01 |
| §3.3 | P1-02, P1-03, P1-04, P2-01, P2-04, P2-08, P2-09, P4-08, P4-09, P4-11, P4-12, P4-17, P5-01, P5-03, P5-06, P6-02, P6-03, P6-05, P6-09, P7-01, P7-03 |
| §3.4 | P2-12, P8-04 |
| §4.1 | P0-01, P10-11, P10-12 |
| §4.2 | P0-01, P2-01, P3-01, P4-04, P4-06, P5-08, P6-01, P8-18c, P10-11 |
| §4.3 | P1-06, P3-01, P3-08, P4-06 |
| §4.4 | P1-06, P2-01, P3-01, P4-04, P6-06 |
| §4.5 | P1-06, P2-01, P3-01, P3-02, P4-04, P6-01, P7-06 |
| §4.6 | P1-06, P2-13, P3-02, P3-07, P4-05, P4-06, P4-10, P4-11, P7-03, P7-08 |
| §4.7 | P1-06, P3-06, P4-07, P10-01a, P10-01b |
| §4.8 | P3-03, P3-04, P3-05, P3-06, P3-09, P3-10, P4-07, P8-02 |
| §5 | P0-01, P10-11, P10-12 |
| §6.1 | P1-02, P1-05, P2-03, P10-10, P10-12 |
| §6.2 | P1-02, P2-03, P2-04, P2-05, P2-06, P2-09, P2-12, P7-01 |
| §6.3 | P1-02, P2-02, P2-04, P2-05, P2-08, P2-09 |
| §6.4 | P2-06 |
| §6.5 | P2-03, P2-04, P10-13 |
| §6.6 | P1-02, P2-05, P2-07, P2-08, P4-12, P4-16, P4-19, P5-01, P6-02, P6-04, P6-09, P7-04 |
| §6.7 | P2-03, P2-04, P2-11, P8-03, P8-08 |
| §6.8 | P1-02, P1-05, P2-04, P2-10, P2-14, P10-10 |
| §6.9 | P1-04, P3-02 |
| §7.1 | P1-04 |
| §7.2 | P1-02, P1-04 |
| §7.3 | P2-02, P2-05, P2-13, P3-02, P4-17, P6-01, P7-07, P7-09, P8-12b, P8-18b, P10-02 |
| §7.4 | P2-05, P2-06, P2-09, P2-13, P4-08, P4-10, P4-11, P4-15, P4-16, P4-17, P4-18, P4-19, P5-01, P5-03, P5-04, P5-05, P5-07, P5-08, P6-02, P6-03, P6-04, P6-06, P6-09, P6-10, P7-01, P7-02, P7-03, P7-05, P7-06, P7-07, P7-08, P7-09, P7-10, P8-04, P10-13 |
| §8.1 | P2-12, P8-02, P8-03, P8-04, P8-05, P8-11, P8-12a, P8-13, P8-14, P8-15, P8-16, P8-17, P8-18a, P8-18b, P8-18c, P8-18d, P8-19, P10-12 |
| §8.2 | P2-11, P2-12, P8-01 |
| §8.3 | P4-10, P8-04, P8-08, P8-09, P8-10, P9-03a, P9-03b, P9-05, P9-06, P9-07, P9-08 |
| §8.4 | P8-06a, P8-06b, P8-06c, P8-07 |
| §8.5 | P1-02, P2-03, P2-11 |
| §8.6 | P2-11, P8-01, P8-06b, P8-06c, P8-13, P8-20, P8-22 |
| §8.7 | A-07, P8-08, P8-11, P8-15, P9-01, P9-02, P9-03a, P9-03b, P9-04, P9-05, P9-06, P9-07, P9-08, P9-09, P9-10, P9-11, P9-12, P9-13, P9-14, P9-15, P10-13 |
| §9.1 | P4-03, P4-10 |
| §9.2 | P4-11, P4-12, P4-13 |
| §9.3 | P3-07, P4-19, P6-04, P6-08 |
| §9.4 | P3-08 |
| §9.5 | P4-12 |
| §9.6 | P4-12, P8-06a, P8-06c |
| §9.7 | P4-03, P4-13 |
| §9.8 | P4-14, P8-04 |
| §9.9 | P4-16, P6-04 |
| §10.1 | P4-01, P4-09 |
| §10.2 | P4-01, P4-09 |
| §10.3 | P4-02, P4-13 |
| §10.4 | P4-02, P4-09 |
| §10.5 | P4-02, P4-09 |
| §10.6 | P3-04, P4-03, P4-07, P4-09, P4-15, P8-18c |
| §10.7 | P2-05, P4-06, P4-07, P4-08, P4-17, P8-13 |
| §10.8 | P4-13, P4-15, P8-04, P8-05, P8-06c, P8-09, P8-12b |
| §11.1 | P4-05, P5-01 |
| §11.2 | P1-02, P4-05, P4-13, P4-14 |
| §11.3 | P4-07, P5-01, P8-12b, P8-13 |
| §12.1 | P1-02, P5-02, P8-11 |
| §12.2 | P5-02, P5-03, P5-04, P8-11 |
| §12.3 | P5-03, P8-12a |
| §12.4 | P5-03 |
| §12.5 | P5-04, P7-10, P10-15 |
| §13.1 | P8-11, P8-12a |
| §13.2 | P8-11, P8-12a |
| §13.3 | P8-11 |
| §13.4 | P8-11 |
| §13.5 | P8-11, P8-20 |
| §13.6 | P8-11, P8-21 |
| §14.1 | P5-05 |
| §14.2 | P5-05 |
| §14.3 | P5-05, P5-06, P10-01b |
| §14.4 | P5-06 |
| §14.5 | P5-07 |
| §15.1 | P6-01 |
| §15.2 | P6-02, P6-10, P8-16 |
| §15.3 | P6-03, P8-19 |
| §15.4 | P6-04, P6-05, P6-06 |
| §15.5 | P6-06, P8-19 |
| §16.1 | P3-05, P3-10, P5-08, P8-03 |
| §16.2 | P5-08, P8-03 |
| §16.3 | P8-03 |
| §16.4 | P2-11, P8-02, P8-03, P9-11 |
| §17.1 | P6-07 |
| §17.2 | P6-07, P6-08, P6-09, P8-07 |
| §17.3 | P6-10, P8-19 |
| §17.4 | A-12, A-17, P1-02, P6-07, P6-11, P10-12 |
| §18.1 | P8-02 |
| §18.2 | P7-03, P8-15 |
| §18.3 | P7-04, P8-15 |
| §19.1 | P7-01, P7-02 |
| §19.2 | P7-05, P7-06, P7-07, P7-08, P7-09, P8-18a, P8-18b, P8-18c, P8-18d |
| §19.3 | P7-10 |
| §19.4 | P2-13, P5-04, P6-06, P7-01, P7-03, P7-05, P7-06, P7-07 |
| §20 | P2-11, P4-17, P4-18, P8-01, P8-04 |
| §21.1 | P1-02 |
| §21.2 | P1-05, P1-07, P2-14, P10-01a, P10-01b, P10-12, P10-15, P10-17 |
| §21.3 | P1-03, P2-10, P2-14, P3-06, P4-19, P10-01a, P10-12 |
| §22.1 | P1-08 |
| §22.2 | P1-02, P1-08, P4-01, P4-07, P5-02, P8-11 |
| §22.3 | P1-08 |
| §22.4 | P1-08, P3-09 |
| §23 | P1-04, P6-05, P6-10 |
| §24.1 | P3-04, P4-01, P4-02, P4-03, P4-05, P4-13, P4-15, P6-01, P6-08, P6-10, P9-04, P10-02 |
| §24.2 | P1-01, P2-06, P2-08, P2-10, P4-08, P4-09, P4-11, P4-12, P4-13, P5-01, P5-03, P5-05, P6-03, P6-05, P6-07, P6-09, P6-11, P7-01, P7-03, P7-06, P7-10 |
| §24.3 | P2-03, P10-02 |
| §24.4 | P10-03, P10-04, P10-05, P10-06, P10-07, P10-08, P10-09, P10-15 |
| §24.5 | P8-22 |
| §24.6 | A-01, P0-01 |
| §25 | P10-13 |
| §26.1 | P10-16 |
| §26.2 | P10-16 |
| §26.3 | P10-16 |
| §26.4 | P10-16 |
| §26.5 | P10-16 |
| §26.6 | P10-16 |
| §26.7 | P10-16 |
| §26.8 | P10-16 |
| §26.9 | P10-16 |
| §26.10 | P10-16 |
| §26.11 | P10-16 |
| §26.12 | P10-16 |
| §26.13 | P10-16 |
| §26.14 | P10-16 |
| §26.15 | P10-16 |
| §26.16 | P10-16 |
| §27 | A-03 |

## Questions for the author

Each entry is an ambiguity found while planning, with its background and a proposed answer. The plan follows the proposed answer (or, for entry 1, the design's literal wording) until the author says otherwise.

1. **Must every dependent task wait for the author's learn sign-off?** Design §24.6 says a feature's learn task "follows it directly, before later tasks build on that code", and this plan reads "Depends on X" as X and X-L. With several agents working in parallel and 113 learn tasks, the author's sign-offs become the pace of the whole build. *Proposed:* a task that changes X's code waits for X-L as written; a task that only calls X may start once X's walkthrough and drills are written, and every learn task of a phase is signed off before that phase's last task merges.
2. **When are the GitHub repository and the board created?** D8 says "later"; the brief wants the tasks in the management tool "before starting" and the rubric counts commits per day and feature branches, which only GitHub shows. *Proposed:* A-04 creates both, private, right after A-01 and before A-02 and P1-01 (the plan's graph does this; D229 puts the diagram for the tutor in the repository, so the repository has to come first); the repository goes public only after the trademark checks (A-13).
3. **Q35 in design §27.** *Settled:* the §27 note added on `main` (5789551) records Q35 as answered by D214, as this entry proposed. Kept here so the earlier review references still resolve; nothing is left to decide.
4. **Where do the drills live?** §24.6 places the walkthrough in `docs/learn/<task-id>.md` and does not say where the drills go. *Proposed:* in the same file, with model answers hidden in `<details>` blocks (java-dojo's recall-first style), so walkthrough and drills stay together and public with the repository. The alternative is to log them in java-dojo's `coursework.html` as cards.
5. **Source of the offensive-words list.** §6.3 names `security/offensive-words.txt` but no source. *Proposed:* the English list of "List of Dirty, Naughty, Obscene, and Otherwise Bad Words" (LDNOOBW, CC BY 4.0), credited in `CREDITS.md`; the common-passwords list is SecLists' 10 000 most common (MIT), as §6.3 says.
6. **Which CI?** §21.2 says tests run "in CI and locally" without naming a CI, and the README needs a build badge. *Proposed:* GitHub Actions running `./mvnw -B verify` (P1-07); only the workflow file is written by an agent, nothing is created on GitHub.
7. **Presentation format.** The brief allows any tool as long as the file is in the repository. *Proposed:* a Marp Markdown source plus its exported PDF in `docs/presentation/` (P10-14), so the slides diff like code; the alternative is a PowerPoint file.
8. **The whole schema in the first migration task.** The design names `V1__accounts.sql`, `V2__content.sql`, …, `V9__audit_triggers.sql` and sets "V9 applies as the non-root user in Compose" as the first migration task's done-criterion (§4.7). This plan writes all nine files in that one task (P1-06), split by area as listed there, so parallel agents never compete for migration numbers and every later entity task validates against an existing schema. *Proposed:* agree. Mismatches that entity tasks find before the repository goes public (A-14) are fixed in the V1–V9 files themselves, as separate `solo` commits followed by `SchemaMigrationIT` and a "run `docker compose down -v`" note, because the schema has never been released and a stack of fix-up migrations would only clutter it; after A-14, every change is a new `V10+` migration marked `solo` (process rule "Schema fixes").
9. **Must the tutor's check of the class diagram finish before Phase 1?** D229 settles the form (the diagram is a repository attachment, no separate idea presentation) but not whether building may start before the tutor answers. The brief lists the approval as a prerequisite. *Proposed:* yes, A-02 blocks P1-01 until the tutor has checked the diagram (the plan does this); a tutor's change request revises P0-01's diagram and design §4.2 before P1-06 writes the schema. A private repository needs the tutor added as a reader, which only the author can do; A-02 includes that step.
10. **Is this build machine demo-class hardware?** The AI latency criterion of §17.4 must be measured on a 4-core, 16 GB machine with no GPU. *Proposed:* if this machine matches, P6-11 runs here and A-12 is dropped; if it is stronger, A-12 runs the measurement on a matching machine.
11. **How is "no unused code" checked?** The rubric's clean-code row asks for no unused code, and the design's toolchain (§2) names no static-analysis tool. *Proposed:* P1-01 adds an opt-in Maven profile `unused-check` running PMD with only five unused-code rules (`config/pmd-unused.xml`), kept out of the default build so a PMD problem with Java 25 can never block `./mvnw verify`; P10-17 requires `./mvnw -Punused-check verify` green. The alternative is an IntelliJ "Unused declaration" inspection run by the author before release.
12. **Status code for a session-chain `POST` without `Content-Type: application/json`.** §6.7 makes that header one of the three CSRF layers of the session chain but gives no status for a refusal, and D228 (Q1) allowed only `202`, `405`, `413` and `503` beyond 18.1's list. *Proposed:* `415 Unsupported Media Type` with the new problem code `UNSUPPORTED_MEDIA_TYPE` (§23 has no row for it), the status Spring MVC itself gives when a route's `consumes` does not match, applying Q1's principle ("allowed where it is the correct code"). P1-04 adds the code to `ProblemCode` and the `ProblemWriter` that filters use; P2-04's `JsonContentTypeFilter` sends it, also for the bodyless refresh route, so `api.js` (P2-12), `SessionFlowIT` (P2-06) and the Bruno renewal request (P10-03) send `Content-Type: application/json` on every session-chain `POST`; the README table (P10-13) lists it. A design revision would add the row to §23. The alternative is `403 ORIGIN_REJECTED`, which stays inside 18.1's list but names the wrong cause.
13. **Renaming "Destiny" to "Marrowby & Teale".** `DECISIONS.md` (603d0dd, "Open" table) records that the author likes the in-story company name and suggests it replace all references to "Destiny", with the scope still being asked. Requirements and design both name the product "Destiny", so any rename starts with a revision of both. *Proposed:* decide the scope in author task A-18, which blocks A-04 (the repository name) and P1-01 (the package, the artifact and the configuration keys); until A-18 says otherwise, the plan uses "Destiny". Every task that uses the name carries the board label `name`, so a rename touches only those tasks: (a) **user-visible text only** changes P2-02 (the reserved username `destiny`, §6.3), P2-08 (the reset mail text), P2-11 (the site name in the layout and titles), P2-14 (the demo admin `admin@destiny.local`), C-05, A-11, P3-05 and P3-10 (the "meet Destiny" post and its public slug `learn-java-free-meet-destiny`), P7-04 and P8-15 (the export file `destiny-export.json`), P8-02 (the landing page), P8-03 (the blog and RSS titles), P10-12 and P10-13 (the README), P10-14 (the slides), P10-15 (the demo script) and A-04 (the repository name); (b) **also code names** adds P1-01 (the package `com.destiny` and the artifact), P1-02 (the `destiny.*` keys and the `destiny_session` cookie), P1-05 (the `DESTINY_*` variables and Compose), P1-06 (the database user `destiny`), P2-04, P2-05, P2-10, P4-19, P5-04, P6-07 and P8-07 (the `destiny.*` keys and `DESTINY_*` variables they use), P8-01 and P8-11 (the mute key `destiny.muted`), P8-10 (the campus key `destiny.campus.*`), P10-03 to P10-09 (the collection folder `bruno/destiny/`), P1-04 (`DestinyException`) and P10-11 (the scanned package `com.destiny`), and every `{main}` and `{test}` path follows the new package; (c) **no rename** changes nothing. A-13's trademark check then also covers "Marrowby & Teale" as the product's name.
14. **Desk items on the player panel and the public profile.** Design §14.5 shows "the equipped desk with enhancement levels and glow tiers" on the profile, §10.7 defines glow tiers as an effect drawn on the desk, Req 10.9 asks for a visual effect that steps up at +7, +10, +13 and +15, and Req 22's user story is "I want others to see my desk". The item images exist only after P9-10, which needs Blender and the MCP add-on (A-05, A-06), and the design gives a drawn fallback only to the alchemy scene (§13.6). *Proposed:* the panel (P8-04) and the public profile (P8-14) show each equipped item as text (slot, item name, `+n`, and the glow tier as a styled text badge whose colour steps up at `+7`, `+10`, `+13` and `+15`), so neither waits for the art; the item images appear on `/play/desk`, `/play/shop` and `/play/alchemy` (P8-12a, P8-13, P9-10). *Alternative:* both pages wait for P9-10 and show the item images with their glow; P8-04 and P8-14 then depend on P9-10, and P8-04 moves after P9-10 in the Phase 8 map.
15. **The challenge format spec is outside version control.** Design §4.8 ("Challenges, from `docs/challenges/chapter-N.md`") says the format is fixed by each file's header and `.agents/tasks/challenges-v1/format.md`. `.gitignore` ignores `.agents/`, so that file (196 lines: the file header, headings, per-type templates and common rules) exists only in the main checkout; agent worktrees, the GitHub Actions run (P1-07) and the public repository (A-14) would not have the converter's documented input format. *Proposed:* P3-03 commits a byte-for-byte copy as `docs/challenges/FORMAT.md`, and the converter's Javadoc and `SeedConverterTest` point at it; the design's wording is updated to that path in its next revision. The alternative is to un-ignore that one file, which would put an agent working folder into the public repository.
16. **Do the campus building loops move under reduced motion?** Design §8.3 makes the Annex neon, the Depot conveyors and fan, and the Head Office fountain and revolving door looping sprite sheets, and gives reduced motion a rule only for the restoration change (a plain cross-fade); §8.6 and §13.5 remove motion under `prefers-reduced-motion` for the roll. The design says nothing about the loops. *Proposed:* under `prefers-reduced-motion` each loop shows its first frame and does not play, in line with the roll's "the motion goes" (P8-10 does this and checks it). The alternative is to let the loops play in every mode, since the "List view" toggle already hides the canvas.
17. **Where does the page read the alchemy flags?** Design §10.8 has the first visit to `/play/alchemy` run the tutorial until `alchemyTutorialDone` is set, and "the panel" (`/play`, §8.1) point to it after lesson 1.1 is passed (which sets `alchemyUnlocked`). §7.3 lets `PATCH /api/me` set `alchemyTutorialDone`, but §7.4's `MeResponse` list for players (display name, level, title line, XP progress, streaks, reputation, wallet, daily goal progress, onboarding step, unread notification count) names neither flag, and no other route returns them. The onboarding step is already in that list, and it is what the panel's banner reads (P8-04: shown while the step is `ALCHEMY_TUTORIAL`, entry 18). *Proposed:* `MeResponse` also carries `alchemyUnlocked` and `alchemyTutorialDone` for players (P4-17), which the alchemy page reads to decide whether to run the tutorial (P8-12b); a design revision would add them to the §7.4 row. The alternative is to infer the tutorial state on the page (for example, "no enhancement attempt yet"), which ignores the flag §10.8 names and would end the tutorial at the roll, before its last screen.
18. **Who moves `onboardingStep` after the first lesson, and who sets `DONE`?** The `OnboardingStep` enum (§4.5) ends `FIRST_LESSON`, `ALCHEMY_TUTORIAL`, `DONE`. The §9.7 table moves the step to `ALCHEMY_TUTORIAL` on a passed test-out, and §10.8 says that after the first lesson is passed "the panel shows the alchemy tutorial", but neither names who moves the step after a normal pass, and nothing in the design ever sets `DONE`. *Proposed:* (a) `LessonResultService` moves the step to `ALCHEMY_TUTORIAL`, if it is earlier, on the first pass of any lesson, in order or by test-out, as the §9.7 row already does for a test-out (P4-13); (b) the tutorial's last `PATCH /api/me` sets `onboardingStep: DONE` together with `alchemyTutorialDone: true` (P8-12b), which §7.3's forward-only rule allows; (c) a `PATCH` naming the current step is accepted as a no-op, since it does not move backwards, so a re-sent `PATCH` cannot fail (P4-17). A design revision would say (a) and (b) in §10.8. The alternative for (a) is a `PATCH` from the page after the result screen, which a closed tab would skip, leaving the player without the banner.
19. **Which code does an answer to an already-answered item get?** §9.5 step 2 says the `challengeId` must match the current item (`409 NOT_CURRENT_CHALLENGE`) and that "an item already answered in this phase gives `409 ALREADY_ANSWERED`". An answered item is never the current one, so if the current-item match ran first, `ALREADY_ANSWERED` could never be sent. *Proposed:* the service first checks whether the `challengeId` names an item already answered in the current phase (`ALREADY_ANSWERED`, which is also what the losing request of two parallel answers gets), and only then whether it is the current item (`NOT_CURRENT_CHALLENGE` for any other id) (P4-12). This is the only reading under which both codes of the §7.4 row can occur; a design revision would state the order.
20. **The prototype page's chance, cost and "Random" outcome after `rules.js` is removed.** §13.6 and §8.1 keep the prototype's controls, including the outcome picker whose default is "Random by the shown chance", on `/admin/alchemy/prototype`, a page that calls no server. §13.2 step 3 removes `rules.js`, and with it the only client-side chance table, bean costs and roll, which the prototype's `scene.js` uses in six places. The design also names no values for the quote's `failureBand`. *Proposed:* the ported scene computes no rule and is given one input per roll (the `QuoteResponse` fields plus the two material flags) and one outcome (an `EnhancementOutcome` with the level and the failstacks afterwards), and it applies no level, failstack or material rule of its own, so the Q30 duck rule of §12.2 step 7 holds on both pages; on the prototype page, `alchemy-prototype.js` builds the input from the pickers and a display-only `PROTOTYPE_DISPLAY_TABLE` holding the §22.2 numbers and the §12.1 expression, and offers only "Force success" and "Force failure"; `failureBand` is `KEPT`, `RESET` or `DESTROYED` (P8-11, P5-03, P8-12a). A design revision would add the band values to §7.4 and say in §13.6 that "Random" goes. *Alternative:* keep "Random" with a browser roll on the local-only prototype page alone, keeping `rules.js` there with the §22.2 numbers in place of its placeholders; production pages still never load it.
21. **Does the chance breakdown show the base chance?** §13.1 lists the alchemy box's breakdown as "base, failstacks, Lucky Commit", and the approved prototype shows "base n%" (`scene.js` line 236). §7.4's `QuoteResponse` has `chanceBasisPoints` but no base chance, so a page that only reads the quote cannot show it, and §13.2 step 3 forbids a client-side table. *Proposed:* add `baseChanceBasisPoints` (the §22.2 base of the target) to `QuoteResponse` (P5-03, whose `EnhancementIT` checks it) and to the scene's `setQuote` input (P8-11, P8-12a); the breakdown shows `base n%`, the failstack count and the Lucky Commit mark as the prototype does, the total stays `chanceBasisPoints`, and the client computes nothing from the base. A design revision would add the field to the §7.4 row. *Alternative:* drop the base from the breakdown and revise §13.1 to "failstacks and Lucky Commit"; P5-03 then adds no field and P8-11's breakdown line loses its first part.
22. **What does the alchemy box show for an item at `+15`?** The approved prototype has a max-level state ("+15 (max)" in the target picker, "+15 is the highest level", Fuse disabled), drawn from the scene's own model, which entry 20 removes. §7.4's quote route answers `409 MAX_LEVEL` for a `+15` item, so there is no `QuoteResponse` to give the scene, and the design does not say what `/play/alchemy` shows instead. *Proposed:* the scene's input gets a max form, `setQuote({currentLevel: 15, targetLevel: null, failstacks})`, which shows the item at `+15` with its glow, the target "max" and "+15 is the highest level", and disables Fuse, Quick roll and the material slots, as the prototype does (P8-11); the prototype page uses it after a success at `+15`, and `/play/alchemy` uses it after a result at `+15`, on picking a `+15` item and on a `409 MAX_LEVEL`, and never requests a quote for a `+15` item (P8-12a). A design revision would say this in §13.1. *Alternative:* hide `+15` items from the alchemy picker, so the page never shows the state; a success at `+15` would then end on the result text with an empty box.
