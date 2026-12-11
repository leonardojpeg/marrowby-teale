# MVP-seed — how the 140 challenges, the catalogue and the demo accounts are loaded

- **Feature task:** presentation slice tier 1, branch `feat/backend-core`, merged in `957f08e`; `tasks.md` P2-14, P3-03 (chapters, lessons, challenges), P3-06, P4-07 (the catalogue)
- **Design sections:** §4.7, §4.8, §6.8, §7.3, §21.1, §21.2, §21.3
- **Decisions:** D53, D59, D85, D139, D140, D142, D209, D232
- **Status:** walkthrough written

## 1. What the code does

**Where the content comes from** (build time, test scope):

1. The approved content is Markdown: `docs/syllabus.md` (chapters and lessons, approved in D209) and `docs/challenges/chapter-1.md` to `chapter-3.md` (the challenges, drafted by agents and reviewed by the author, D140).
2. `SeedConverter` (`src/test/java/com/marrowbyteale/seedtool/`, so it never ships in the jar) parses them into the same request records the admin API takes: `ChapterRequest`, `LessonRequest` and the `ChallengeRequest` subtypes. Each challenge is wrapped as `{"seedId": "1.1-01", "challenge": {…}}`. It also:
   - cross-checks the counts per lesson and per type, and the difficulty spread, against the syllabus;
   - derives slugs (`hello-checkout`) and meta descriptions;
   - takes each lesson's topic from a fixed table;
   - runs `ContentValidator` on every challenge.
   Every format error is collected as `file:line: message`, and a run with errors writes nothing.
3. `SeedJsonUpToDateTest.committedSeedMatchesTheMarkdown` runs in every `mvn test`. It converts again and fails if the result differs from the committed `src/main/resources/seed/syllabus/chapter-N.json`. To regenerate after a content fix: `mvn test "-Dtest=SeedJsonUpToDateTest" "-Dseed.write=true"`, then commit the Markdown and the JSON together.
4. `src/main/resources/seed/catalog.json` is written by hand: 15 desk items (5 slots × 3 variants, D142, including `STARTER_KEYBOARD`), the 7 level titles as `Title` rows, and 18 shop offers (Coffee Bean 5, Lucky Commit 60 and Rubber Duck 600 Story Points, plus every desk item at 150).

**At every start** (every profile), inside `StartupTasks` and before the port opens (see `MVP-project-and-config`):

5. `SyllabusSeeder.run` (`@Order(2)`) does two things, each only if its tables are empty:
   - **The catalogue, if `rewards.count() == 0`.** It saves each `DeskItem` and `Title`, then each `ShopOffer`, looking up its desk item by code.
   - **The syllabus, if `chapters.count() == 0`.** It lists `classpath:seed/syllabus/chapter-*.json`, sorted by file name. For each file:
     1. read `chapter` into a `ChapterRequest` and call `ChapterAdminService.create`;
     2. for each lesson, add the new `chapterId`, read it into a `LessonRequest` and call `LessonAdminService.create`;
     3. for each challenge, add the new `lessonId`, read it into a `ChallengeRequest` and call `ChallengeAdminService.create`.
     Each read goes through `convert`: Jackson's `treeToValue`, then Bean Validation with the `Validator`. So seed records pass the same field rules, `ContentValidator` rules and uniqueness checks as an admin save.
6. Any broken record throws an `IllegalStateException` naming the file and the seed id, for example `chapter-2.json 2.3-04: …`. The `TransactionTemplate` of `StartupTasks` rolls back the whole task, the context refresh fails, and the application exits. A database with a half-loaded syllabus never serves a request.
7. The result: 3 chapters, 20 lessons (7, 7 and 6, each chapter ending with its Performance Review) and 140 challenges (50, 48 and 42). Of those, 120 are gradable and 20 are workplace scenarios, one per lesson. The log line is "Seeded the syllabus: 3 chapters, 20 lessons, 140 challenges".
8. Once the tables have rows, the seeder does nothing. From then on the database is the source of truth, and admin edits live there.

**Demo accounts** (local profile only):

9. `DemoDataSeeder.run` (`@Order(4)`) exists only when both gates are open: `@Profile("local")` and `@ConditionalOnBooleanProperty("marrowbyteale.demo.seed")`, which only `application-local.yml` sets to `true`.
   - It first requires `marrowbyteale.demo.password` (from `MARROWBYTEALE_DEMO_PASSWORD` in `.env`) to be at least 10 characters, or the start fails with a message.
   - Then, only if `users.count() == 0`, it creates:
     - `demo_admin` (`admin@marrowby-teale.local`) with `User.admin`;
     - `demo_player` (`player@marrowby-teale.local`) through `RegistrationService.register`, so it looks exactly like a fresh registration: 100 Story Points and the equipped `+0` starter keyboard (D53);
     - `demo_alchemist` (`alchemist@marrowby-teale.local`), also through registration. `equipAlchemist` then locks its profile and raises it to 2 000 Story Points, 60 Coffee Beans, 3 Lucky Commits and 2 Rubber Ducks, unlocks alchemy, and adds a `+6` `STARTER_KEYBOARD` and a `+9` `CHIPPED_MUG` (source `ADMIN_GRANT`) for the roll demo.
   - All three use the same demo password.

**Simplified in the MVP** (slice notes tier 1): no story beats, intro scene or blog seed (P3-04, P3-05), and no public text rule (D212) in the converter. The 15 desk item names and descriptions are placeholders written for the slice. No badges or milestones are seeded. The design's local demo has about 10 fake players with varied progress (D59); the MVP has these three accounts. The demo password comes from `.env` instead of a documented literal (§6.8), because nothing secret may be in the public repository (D232). Review finding: `demo_alchemist` owns two keyboards, the `+0` one from registration and the `+6` one from the seeder.

## 2. Why it is done this way

| Choice | Design section and decisions | Alternative rejected, and why |
|---|---|---|
| The author edits Markdown; a converter writes committed JSON; a test checks they agree | §4.8, D85 | Parsing Markdown at start: a second format and a parser in the running app, and a typo becomes a failed start instead of a failed build. Converting once and freezing the Markdown: the reviewed text and the shipped seed would drift apart |
| The converter is in test scope | §3.2, §4.8 | In `src/main`: build tooling would ship in the jar |
| Seed records go through the admin services and Bean Validation | §4.7 | Inserting rows directly: the seed could break rules an admin save enforces |
| Seed only when the tables are empty; afterwards the database is the truth | §4.7, D85 | Re-seeding at every start: admin edits would be overwritten, or slugs would clash |
| A broken record stops the start, in one transaction | §4.7, §21.3 | Logging and carrying on: a half-loaded syllabus is worse than no start |
| Seeding runs before the port opens | §4.7, §21.3 | After start-up: the site could serve an empty or partial syllabus for a moment |
| Demo data behind two gates: the `local` profile and `marrowbyteale.demo.seed` | §21.1, §21.2 | One gate: a single wrong property in another profile would create known accounts |
| The demo password from the environment | §6.8, D232 | A documented literal (the design's choice for the Docker demo): the slice may not put any password in git |
| Demo players created through `RegistrationService` | §21.2 | Building them by hand: they could miss what a real registration gives, such as the starter keyboard |
| The outline was approved before any challenge was written | §4.7, D139, D209 | Writing challenges first: the counts and topics per lesson would have nothing to be checked against |

## 3. What breaks if it changes

| Fragile point | What breaks | Test that catches it |
|---|---|---|
| A challenge Markdown file edited without re-running the converter | The shipped seed no longer matches the reviewed text | `SeedJsonUpToDateTest.committedSeedMatchesTheMarkdown` |
| A seed answer key the graders read differently | A seed challenge cannot be answered correctly | `SeedContentTest.everySeedChallengeAcceptsItsAnswerAndRefusesAWrongOne` |
| A seed record that breaks a field or content rule | `SyllabusSeeder` throws and the start fails in every profile | `SeedingIT.allApprovedContentIsSeeded` and every other `*IT` |
| The `chapters.count() == 0` check | The second start creates every chapter again and fails on `SLUG_TAKEN` | `SeedingIT.aSecondRunAddsNothing` |
| The code `STARTER_KEYBOARD` in `catalog.json` | Every registration throws "The catalog has no STARTER_KEYBOARD" | `AuthFlowIT.registerLoginAndReadMe` and every test that registers a player |
| `@Order(4)` on `DemoDataSeeder` (after the catalogue) | The local start fails because registration finds no starter keyboard | No automated test (the test profile has no demo seed) |
| The `marrowbyteale.demo.seed` gate | Demo accounts with a shared password appear where they should not | No automated test; the `prod` profile checks of §21.3 are Future Work (P2-10) |
| Removing the `MARROWBYTEALE_DEMO_PASSWORD` value from `.env` | The local start fails with "The demo seed needs MARROWBYTEALE_DEMO_PASSWORD" | None; seen at `mvn spring-boot:run` |

## 4. Explain-it drills

Answer each drill from memory, out loud or in writing, before opening its model answer.

### Drill 1 — explain this code out loud

```java
// src/main/java/com/marrowbyteale/content/SyllabusSeeder.java
                for (JsonNode challengeEntry : lessonEntry.get("challenges")) {
                    String seedId = challengeEntry.get("seedId").asString();
                    ObjectNode challengeNode = (ObjectNode) challengeEntry.get("challenge");
                    challengeNode.put("lessonId", lessonId);
                    ChallengeRequest request = convert(challengeNode, ChallengeRequest.class, name, seedId);
                    try {
                        challengeService.create(request);
                    } catch (RuntimeException e) {
                        throw new IllegalStateException(name + " " + seedId + ": " + e.getMessage(), e);
                    }
                    challengeCount++;
                }
```

<details><summary>Model answer</summary>

This is the inner loop for one lesson of one seed file. Each entry has a `seedId`, the Markdown id such as `1.1-01`, and a `challenge` object. The seed JSON has no database ids, so the loop adds the `lessonId` of the lesson it has just created. `convert` turns the JSON into a `ChallengeRequest`; the `type` field picks the record, and Bean Validation runs on it. Then the challenge goes through `ChallengeAdminService.create`, the same method the admin route uses, so `ContentValidator` and the position check apply too. Any failure is rethrown with the file name and the seed id, so the error points straight at the Markdown challenge to fix. The exception rolls back the whole seed transaction and stops the start (§4.7).

</details>

### Drill 2 — explain this code out loud

```java
// src/main/java/com/marrowbyteale/admin/DemoDataSeeder.java
@Component
@Order(4)
@Profile("local")
@ConditionalOnBooleanProperty("marrowbyteale.demo.seed")
public class DemoDataSeeder implements StartupTask {
```

<details><summary>Model answer</summary>

`DemoDataSeeder` is a `StartupTask`, so `StartupTasks` runs it before the port opens, in its own transaction. `@Order(4)` puts it after `SyllabusSeeder` (`@Order(2)`), which matters because the demo players are created through registration, and registration needs the `STARTER_KEYBOARD` from the catalogue. The bean exists only when both gates are open: the `local` profile is active, and `marrowbyteale.demo.seed` is `true`. `application.yml` sets that property to `false` and only `application-local.yml` sets it to `true`; the test profile sets it to `false` again. So the tests never get demo accounts, and a future production profile would need two mistakes to get them.

</details>

### Drill 3 — write it from memory

Write `SyllabusSeeder.convert`: turn a JSON node into a request record and refuse it if Bean Validation fails.

<details><summary>Model answer</summary>

```java
private <T> T convert(JsonNode node, Class<T> type, String file, String seedId) {
    T value = objectMapper.treeToValue(node, type);
    Set<ConstraintViolation<T>> violations = validator.validate(value);
    if (!violations.isEmpty()) {
        String problems = violations.stream()
                .map(v -> v.getPropertyPath() + " " + v.getMessage())
                .sorted()
                .collect(Collectors.joining("; "));
        throw new IllegalStateException(file + " " + seedId + ": " + problems);
    }
    return value;
}
```

The points that must be in it: the same Jackson `ObjectMapper` as the API, so unknown fields and an unknown `type` are refused the same way; the Jakarta `Validator`, because there is no `@Valid` controller parameter here; the message names the file, the seed id and every broken field.

</details>

### Drill 4 — what happens if …

What happens if `chapter-2.json` contains a multiple-choice challenge with two options marked correct?

<details><summary>Model answer</summary>

`SeedJsonUpToDateTest` would fail first, in the build. If the Markdown has the mistake, the converter's own `ContentValidator` check reports it; if only the JSON was edited, it no longer matches the conversion. Suppose the file reached a start anyway. Bean Validation passes, because each field is fine on its own. Then `ChallengeAdminService.create` calls `ContentValidator.validateChallenge`, which finds two correct options and throws `VALIDATION_FAILED` for the field `options`. The seeder rethrows it as `IllegalStateException("chapter-2.json <seedId>: 1 field is invalid.")`. The startup transaction rolls back, so everything this start had saved, the catalogue and chapter 1, is gone again. The application stops before the port opens, and the next start tries again from an empty database.

</details>

### Drill 5 — what happens if …

An admin rewords a challenge through `PUT /api/admin/challenges/{id}` and then restarts the app. What does the seeder do?

<details><summary>Model answer</summary>

Nothing. `chapters.count()` is not 0, so `seedSyllabus` is skipped, and `rewards.count()` is not 0, so the catalogue is skipped. The admin's wording stays. After the first start the database is the source of truth (§4.7, D85). The seed files only matter for a new, empty database. That is also why `SeedingIT.aSecondRunAddsNothing` runs the seeder a second time and expects the same counts.

</details>

### Drill 6 — why committed JSON and not the Markdown?

Why is the Markdown converted to committed JSON instead of being read at start?

<details><summary>Model answer</summary>

The author reviews and edits Markdown, and the requirement asks for JSON files in the repository that the application loads (§4.8, D85). Reading Markdown at start would put a second format and a Markdown parser in the running app, and a typo would become a failed start. Converting once and then freezing the Markdown would let the two drift apart the first time someone fixes a typo in one of them. So the converter regenerates the JSON, and `SeedJsonUpToDateTest` fails the normal build when the committed JSON differs from what the Markdown converts to. A content fix is always: edit the Markdown, run the converter with `-Dseed.write=true`, commit both.

</details>

### Drill 7 — why must a half-loaded syllabus stop the start?

Why does one bad challenge stop the whole application instead of being skipped?

<details><summary>Model answer</summary>

Content depends on itself. A lesson needs its challenges, a chapter's last lesson is its Performance Review, and unlocking (§9.1, tier 5) walks the lessons in order. A syllabus with a hole would give players a broken path and give admins rows to clean up by hand. The seeder runs inside one transaction in `StartupTasks`, before the web server opens its port, so a failure leaves nothing behind and no request ever sees the partial state (§4.7, §21.3). The error names the file and the seed id, so the fix is quick.

</details>

### Drill 8 — how is the content loaded?

An instructor asks: "Where do your 140 challenges come from, and how do they get into MySQL?"

<details><summary>Model answer</summary>

The outline was approved first (D139, D209), then agents drafted the challenges in Markdown and I reviewed them (D140). A converter in the test code turns the Markdown into three JSON files in `src/main/resources/seed/syllabus`, and a test checks that the JSON still matches the Markdown. At the first start, `SyllabusSeeder` reads the files and saves each chapter, lesson and challenge through the same admin services as the admin API, so every rule applies. It runs before the server opens its port and in one transaction, so it loads all 3 chapters, 20 lessons and 140 challenges, or nothing. After that the database is the source of truth. In the local profile, `DemoDataSeeder` adds three demo accounts whose password comes from `.env`.

</details>

## 5. Sign-off

Filled in by the author after the drill session.

- **Date:** &lt;YYYY-MM-DD&gt;
- **Right first time:** Drill &lt;n&gt;, …
- **Repeated:** Drill &lt;n&gt;, … (what was missing the first time)
- **Summary in my own words (two sentences):** &lt;…&gt;
