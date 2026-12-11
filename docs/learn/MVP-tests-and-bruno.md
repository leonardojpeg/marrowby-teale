# MVP-tests-and-bruno — unit and integration tests, the security matrix and the Bruno collection

- **Feature task:** presentation slice tier 2, branch `feat/bruno-and-tests`, merged in `09cf7ae`, plus the tests written with tier 1 (`957f08e`); `tasks.md` P10-02, P10-03, P10-05 (economy part), P10-07, P10-08 (`GET /api/me` part), and the rule tests of P3-08, P4-01 and P5-02
- **Design sections:** §24.1, §24.2, §24.3, §24.4, §6.5, §6.8
- **Decisions:** D57, D232
- **Status:** walkthrough written

## 1. What the code does

**Two kinds of test, two commands** (`pom.xml`, see `MVP-project-and-config`):

1. **Unit tests, `*Test`, run by Surefire in `mvn test`.** They have no Spring context and no database, so they run anywhere in seconds. There are 18 classes:
   - **game rules**, table-driven with `@ParameterizedTest` and `@CsvSource`: `LevelCurveTest`, `XpCalculatorTest`, `OddsCalculatorTest` (which loads the real alchemy table from `application.yml`), `GlowTierTest`;
   - **graders**: one test per grader (`MultipleChoiceGraderTest`, `PredictOutputGraderTest`, `FillInTheBlankGraderTest`, `SpotTheBugGraderTest`, `OrderLinesGraderTest`), with entities built by `GradingFixtures`, and `SeedContentTest`, which grades every one of the 120 gradable seed challenges with its own right answer and with wrong ones;
   - **validation**: `RegistrationRequestValidationTest` and `ChallengeRequestValidationTest` (Bean Validation on the records, the JSON `type` selection, unknown fields) and `ContentValidatorTest`;
   - **error body**: `ProblemDetailsAdviceTest`, a standalone MockMvc over a small test controller: the 400 shape, 404, 405, and a 500 that hides the exception text;
   - **files in the repository**: `ConfigFilesTest` (no literal password or secret in any `application*.yml`), `SeedJsonUpToDateTest` (the seed JSON equals the converted Markdown), `BrunoCoverageTest` (below);
   - **the main class**: `MarrowbyTealeApplicationTest`.
2. **Integration tests, `*IT`, run by Failsafe in `mvn verify`.** Each is `@SpringBootTest` with `@ActiveProfiles("test")`: the whole application against the `marrowbyteale_test` database of `scripts/local-mysql.ps1`, with the real Flyway schema, the real seed and the real security filters. Most use `@AutoConfigureMockMvc`, so requests go through every filter without opening a port. `TestApi` has the helpers: `uniqueName`, `registerPlayer`, `login`, and `adminToken`, which saves an admin straight into the database because no public route can create one. There are 6 classes:
   - `AccountMappingIT`: the context starts with `ddl-auto: validate`; a user and profile round-trip; the locking finder runs;
   - `AuthFlowIT`: register, log in with a differently cased email, `GET /api/me`, the inventory; 401 with `WWW-Authenticate`; a tampered token; 409 for a taken email or username; 400 with four field errors; a `role` field still creates a player; wrong passwords; 403 for a player on an admin route; an admin without a player block; the public profile; unlisted routes;
   - `AdminContentCrudIT`: chapter CRUD, `SLUG_TAKEN`, 400 bodies (bad fields, unknown field, bad building, `-4` and `abc` ids), all six challenge types, `contentVersion` and `TYPE_CHANGE_NOT_ALLOWED`, content rules, deleting a chapter with its lessons and challenges;
   - `SeedingIT`: 3 chapters, 20 lessons and 140 challenges, and a second run adds nothing;
   - `ShopIT`: buying Coffee Beans, a stranger's purchase is 404, too expensive is 409 with nothing changed, two parallel purchases give one 201 and one 409, a bought desk item, a bought offer is deactivated on delete, admin offer CRUD;
   - `SecurityMatrixIT`: the role matrix (below).

**What the security tests prove** (§24.3):

3. `RouteCatalog` lists all 30 `/api` routes, each with its access: `PUBLIC`, `USER` (any logged-in user), `PLAYER` or `ADMIN`.
4. `SecurityMatrixIT.theCatalogueListsExactlyTheApplicationsApiRoutes` reads every handler mapping from Spring's `RequestMappingHandlerMapping` and fails unless the set of `/api` routes equals the catalogue. A new controller cannot skip the matrix.
5. `SecurityMatrixIT.eachRoleGetsWhatTheCatalogueSays` is a `@ParameterizedTest` over every catalogued route. Path ids are `999999999`, rows that do not exist, so an allowed call ends in 400 or 404 and changes nothing. For each route it checks:
   - anonymous: 401 `UNAUTHENTICATED` on every non-public route, and never 401 or 403 on public ones;
   - three bad tokens, one expired, one signed with another key, and one of an account disabled with SQL: each gets 401 on every protected route;
   - a player gets 403 `FORBIDDEN` on admin routes, and an admin gets 403 on player-only routes;
   - every allowed combination gets a status that is neither 401 nor 403.
6. `SecurityMatrixIT.anUnlistedApiRouteIsDeniedToEveryone`: `GET /api/whatever` is 401 anonymously and 403 with a player or admin token.

**The Bruno collection** (§24.4):

7. `bruno/marrowby-teale/` has `bruno.json`, `collection.bru` (its docs block describes the run), `environments/local.bru` (`baseUrl` `http://127.0.0.1:8080`, the demo emails, `playerPassword`, and `demoPassword: {{process.env.MARROWBYTEALE_DEMO_PASSWORD}}`), and five folders that run in order. That is 73 requests with 143 tests:
   - `00-setup` (7 requests): registers players P and Q, logs in P, the demo admin and the demo alchemist, reads the admin's offer list, and creates this run's 20-point desk-item offer. Its first request sets `runId` once, from the time in seconds, so names stay unique across runs. Post-response scripts store `playerToken`, `playerQToken`, `adminToken`, `alchemistToken` and the ids later requests need, with `bru.setVar`.
   - `20-economy` (10): lists offers, buys Coffee Beans and the desk item, cannot afford a Rubber Duck (409), an invalid quantity (400), the history, one purchase, Q reading P's purchase (404), and the inventories of P and the alchemist.
   - `40-admin-content` (43): creates, reads, updates, lists and deletes a draft chapter, a lesson, one challenge of each type and shop offers, with the duplicate-slug, invalid-body and type-change answers; it ends by switching this run's desk-item offer off and deleting it, which deactivates it because P bought it.
   - `60-account` (2): `GET /api/me` as a player and as the admin.
   - `90-anonymous` (11): registration and login errors, the public profile, `GET /api/me` without a token (401), an admin route as a player (403), a player route as the admin (403), an unlisted route (401) and `GET /health`.
   Each request has `tests` blocks on the status and the key fields of the body.
8. **Running it:** start MySQL (`scripts/local-mysql.ps1`) and the app (`mvn spring-boot:run`, local profile, so the demo accounts exist), then run `powershell -NoProfile -ExecutionPolicy Bypass -File scripts\run-bruno.ps1`. The script reads `MARROWBYTEALE_DEMO_PASSWORD` from `.env`, puts it in the process environment only, and runs `npx -y @usebruno/cli@4.4.0 run --env local` with a JSON report in `%TEMP%`. The report skips bodies and headers, because they hold the password and the tokens. The exit code is Bruno's: 0 when every test passed.
9. `BrunoCoverageTest` parses the `.bru` files:
   - `everyCataloguedRouteHasARequest`: every route in `RouteCatalog` has at least one request;
   - `everyRequestCallsACataloguedRouteOrTheHealthCheck`: no request calls an unknown route, apart from `/health` and the deliberate `/api/whatever`;
   - `deletionsUseOnlyRuntimeIds`: every `DELETE` ends in a `{{runtimeVariable}}` that is not an environment variable, so a run can never delete seeded content.

**Simplified in the MVP** (slice notes tiers 1 and 2): no Testcontainers; the integration tests use the local `marrowbyteale_test` database. No Bruno folders for learning, alchemy, community, admin users or account teardown, because those routes do not exist on `main` yet. No teardown and no rate-limit check (P10-09): each run is repeatable because it creates its own players and content, but it leaves those rows in the local database. Each request sets its own `auth: bearer` token from a runtime variable instead of the design's collection-level role script. The demo password reaches Bruno through the process environment instead of `--env-var`, so it never appears on a command line.

## 2. Why it is done this way

| Choice | Design section and decisions | Alternative rejected, and why |
|---|---|---|
| Rule tests are plain JUnit with tables of cases | §24.1, D57 | Testing rules through the API only: slow, and a failure would not say which case broke |
| Integration tests use real MySQL, real Flyway and real filters | §24.2 | An in-memory database such as H2: no MySQL `CHECK`s, `SELECT … FOR UPDATE` or exact column types, so the tests would prove less |
| MockMvc with `@AutoConfigureMockMvc` | §24.3 | Mocked services in controller slices: the security chain and the real transactions would not be tested |
| One `RouteCatalog`, checked against Spring's own mappings | §24.3 | A hand-picked sample of routes: a new route could ship without a role test |
| Ids that do not exist in the matrix | §24.3 | Real ids: allowed calls would change seeded content |
| Expired, wrongly signed and disabled tokens on every route | §24.3 | Testing one route: a chain or rule mistake on another route would go unnoticed |
| A Bruno request for every route, run from the command line | §24.4 | Manual Postman clicks: not repeatable, and not part of the repository |
| `runId` set once and used in every name | §24.4 | `{{$timestamp}}`: Bruno evaluates it again on each use, so one run could get two names |
| Deletes only use ids stored by the same run | §24.4 | Literal or environment ids: a run could delete seeded content |
| The demo password only in the process environment; the report skips bodies and headers | §6.8, D232 | A password in `local.bru` or on the command line: it would be in git or in the shell history |
| `BrunoCoverageTest` ties the collection to `RouteCatalog` | §24.4 | Two separate lists: the collection would fall behind the routes without anyone noticing |

## 3. What breaks if it changes

| Fragile point | What breaks | Test that catches it |
|---|---|---|
| A new `/api` mapping that is not in `RouteCatalog` | It would have no role test | `SecurityMatrixIT.theCatalogueListsExactlyTheApplicationsApiRoutes` |
| A catalogued route with no Bruno request | The collection no longer covers every route | `BrunoCoverageTest.everyCataloguedRouteHasARequest` |
| A Bruno `DELETE` with a literal or environment id | A run could delete seeded content | `BrunoCoverageTest.deletionsUseOnlyRuntimeIds` |
| A role rule in `SecurityConfig` | A role reaches a route it should not, or is locked out | `SecurityMatrixIT.eachRoleGetsWhatTheCatalogueSays` |
| The `runId` pre-request script in `00-setup/01-register-player-p.bru` | A second run registers the same names and gets 409 | The second run of `scripts/run-bruno.ps1` |
| MySQL on 127.0.0.1:3307 not running | Every `*IT` fails at context start; the `*Test` classes still pass | `mvn verify` |
| A literal secret in `application*.yml` | The secret is published | `ConfigFilesTest.secretKeysHoldOnlyEnvironmentPlaceholders` |
| How `run-bruno.ps1` hands over the demo password (process environment, report without bodies and headers) | The password or the tokens end up on a command line or in the report file | None automated; read the script and the report |

## 4. Explain-it drills

Answer each drill from memory, out loud or in writing, before opening its model answer.

### Drill 1 — explain this code out loud

```java
// src/test/java/com/marrowbyteale/security/SecurityMatrixIT.java
        MockHttpServletResponse asPlayer = call(route, player);
        if (route.access() == Access.ADMIN) {
            assertStatus(route, "player", asPlayer, 403, "FORBIDDEN");
        } else {
            assertAllowed(route, "player", asPlayer);
        }
        MockHttpServletResponse asAdmin = call(route, admin);
        if (route.access() == Access.PLAYER) {
            assertStatus(route, "admin", asAdmin, 403, "FORBIDDEN");
        } else {
            assertAllowed(route, "admin", asAdmin);
        }
```

<details><summary>Model answer</summary>

This is the end of the parameterised test that runs once per route in `RouteCatalog`. `call` builds the request with MockMvc: the path ids replaced by an id that does not exist, an empty JSON body for `POST`, `PUT` and `PATCH`, and the Bearer token. The player token must get 403 with the code `FORBIDDEN` on admin routes, and anything except 401 or 403 elsewhere. The admin token must get 403 on player-only routes such as the shop and the inventory, but not on `USER` routes like `GET /api/me`. `assertAllowed` only says "not 401 and not 403": an allowed call may end in 400 or 404, because the ids do not exist, and that is fine for a role test. Earlier in the same method, anonymous calls and the expired, wrongly signed and disabled tokens are checked for 401 (§24.3).

</details>

### Drill 2 — explain this code out loud

```text
// bruno/marrowby-teale/00-setup/01-register-player-p.bru
script:pre-request {
  // One id per run, from the time in seconds: usernames, slugs and positions stay unique across runs.
  if (!bru.getVar("runId")) {
    bru.setVar("runId", String(Math.floor(Date.now() / 1000)));
  }
}

script:post-response {
  bru.setVar("playerToken", res.getBody().accessToken);
}
```

<details><summary>Model answer</summary>

This is the first request of the run, `POST /api/players` for player P. Before it is sent, the script sets the runtime variable `runId` once, to the current time in seconds. Every later request uses `{{runId}}` in usernames such as `b_{{runId}}`, slugs and positions, so two runs never clash on a unique column. After the response, the script stores P's access token as `playerToken`, and the later requests send it with `auth: bearer`. The `tests` block of the same file checks the 201, the Bearer token, the `PLAYER` role with 100 Story Points, and the `Location` header.

</details>

### Drill 3 — write it from memory

Write the integration test that proves a player token gets 403 on an admin route.

<details><summary>Model answer</summary>

```java
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthFlowIT {

    @Autowired
    private MockMvc mvc;

    @Test
    void aPlayerTokenOnAnAdminRouteIs403() throws Exception {
        String token = TestApi.registerPlayer(mvc, TestApi.uniqueName("ply"));

        mvc.perform(get("/api/admin/chapters").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }
}
```

The other fields and tests of the class are left out; `bearer` is `TestApi.bearer`, imported statically. The points that must be in it: the whole application with the `test` profile; MockMvc, so the request passes through the real security filters; a real player registered through the API, which returns a real token; the check on both the status and the problem `code`.

</details>

### Drill 4 — what happens if …

What happens if someone adds `GET /api/me/streak` to a controller and changes nothing else?

<details><summary>Model answer</summary>

The route works for players at once, because `/api/me/**` already needs `PLAYER`. But the build fails twice. `SecurityMatrixIT.theCatalogueListsExactlyTheApplicationsApiRoutes` finds a mapping that `RouteCatalog` does not list. Once it is added there, `BrunoCoverageTest.everyCataloguedRouteHasARequest` fails until the collection has a request for it. That is on purpose: a new route is added in three places, the controller, the catalogue and Bruno, so it always gets a role test and a Bruno request.

</details>

### Drill 5 — what do the security tests prove?

An instructor asks how you know the roles really work.

<details><summary>Model answer</summary>

`SecurityMatrixIT` reads every route from Spring itself and fails if one is missing from `RouteCatalog`. Then, for each of the 30 routes, it checks the request with no token, with an expired token, with a token signed by another key, with the token of a disabled account, with a player token and with an admin token. Anonymous and bad tokens get 401 on every protected route, a player gets 403 on admin routes, an admin gets 403 on player-only routes, and every allowed call is neither 401 nor 403. An unlisted path gets 401 or 403 for everyone. `AuthFlowIT` adds the details: the `WWW-Authenticate` header, a tampered token, a `role` field in registration that still makes a player. This matches `docs/prep/qa.md` Q18.

</details>

### Drill 6 — how did you test the routes?

How is the API tested by hand, and how do you know the collection is complete?

<details><summary>Model answer</summary>

With the Bruno collection in `bruno/marrowby-teale`: 73 requests in five folders that run in order, with tests on the status and the key fields of each answer. It runs from the command line with `scripts/run-bruno.ps1`, against the app running locally. It is repeatable: every run registers its own players and creates its own content, named after the run's time, and deletes only what it created, so it passes twice in a row. `BrunoCoverageTest` fails the normal build if any route has no Bruno request, if a request calls a route that does not exist, or if a `DELETE` uses an id the run did not create. This matches `docs/prep/qa.md` Q7.

</details>

### Drill 7 — unit test or integration test?

What is the difference between the two kinds of test here, and why is MySQL used instead of an in-memory database?

<details><summary>Model answer</summary>

A unit test (`*Test`) checks one class with no Spring context and no database, such as the XP rules or a grader, with a table of inputs and expected results. It runs in `mvn test`, anywhere, in seconds. An integration test (`*IT`) starts the whole application with the `test` profile and talks to it through MockMvc, against a real MySQL with the real Flyway schema. It runs in `mvn verify` and needs the local MySQL. MySQL rather than H2, because the tests must prove things that depend on MySQL: the `CHECK` constraints, the unique indexes, `SELECT … FOR UPDATE` in the parallel-purchase test, and `ddl-auto: validate` against the real column types (§24.2). The design uses Testcontainers for this; the MVP uses the local test database instead.

</details>

### Drill 8 — what happens if …

What happens if you run the Bruno collection twice in a row against the same database?

<details><summary>Model answer</summary>

Both runs pass. The second run gets a new `runId`, so it registers players with new names, creates a chapter with a new slug and position, and stores its own ids. It never depends on rows from the first run. It also never deletes seeded content, because every `DELETE` uses an id stored by the same run. The cost is that each run leaves its two players, their purchases and one inactive desk-item offer in the local database. The design's teardown folder, which deletes the run's accounts, is Future Work (slice notes, tier 2).

</details>

## 5. Sign-off

Filled in by the author after the drill session.

- **Date:** &lt;YYYY-MM-DD&gt;
- **Right first time:** Drill &lt;n&gt;, …
- **Repeated:** Drill &lt;n&gt;, … (what was missing the first time)
- **Summary in my own words (two sentences):** &lt;…&gt;
