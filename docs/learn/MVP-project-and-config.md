# MVP-project-and-config — Maven, Spring Boot, profiles, the local MySQL script and Flyway

- **Feature task:** presentation slice tier 1, branch `feat/backend-core`, merged in `957f08e`; `tasks.md` P1-01, P1-02 (local part), P1-03, and the V1–V5 migrations of P2-01, P3-01, P4-06 and P5-01
- **Design sections:** §2, §3.2, §3.3, §4.7, §6.1, §6.8, §21.1, §24.1, §24.2
- **Decisions:** D25, D36, D131, D232, D238
- **Status:** walkthrough written

## 1. What the code does

The order in which things happen, from building the project to the first request.

1. **Build.** `pom.xml` inherits `spring-boot-starter-parent` 4.2.0 and sets `java.version` to 25. The starters carry no versions: the Boot BOM picks them. The slice uses `webmvc`, `thymeleaf`, `data-jpa`, `validation`, `security`, `security-oauth2-resource-server`, `actuator`, `flyway` plus `flyway-mysql`, and `mysql-connector-j` at runtime. Lombok is `optional`, sits on the compiler's `annotationProcessorPaths`, and `spring-boot-maven-plugin` keeps it out of the jar. Surefire runs only `**/*Test.java` (`mvn test`); Failsafe runs `**/*IT.java` (`mvn verify`). The `unused-check` profile (`mvn -Punused-check verify`) runs PMD with `config/pmd-unused.xml`.
2. **Database.** `scripts/local-mysql.ps1` reads the git-ignored `.env`, starts a private MySQL 8.4 with `--bind-address=127.0.0.1 --port=3307` (data in `%LOCALAPPDATA%\marrowby-teale\mysql`, outside the repository), and creates the databases `marrowbyteale` and `marrowbyteale_test` and the user `marrowbyteale`, idempotently. Passwords go into a temporary option file that is deleted in `finally`, never onto a command line. `-Stop` shuts the server down. The Windows MySQL service on 3306 is not touched.
3. **Start.** `MarrowbyTealeApplication.main` starts Spring. `@SpringBootApplication` scans every feature package under `com.marrowbyteale`, and `@ConfigurationPropertiesScan` binds the typed settings records.
4. **Configuration.** `application.yml` is read first:
   - `spring.profiles.default: local`, so a plain run uses the `local` profile; `application-local.yml` only adds `marrowbyteale.demo.seed: true`.
   - `spring.config.import: optional:file:./.env[.properties]` reads the `.env` file as properties.
   - The datasource URL is `jdbc:mysql://${MARROWBYTEALE_DB_HOST:127.0.0.1}:${MARROWBYTEALE_DB_PORT:3307}/...` and the password is `${MARROWBYTEALE_DB_PASSWORD}` with no default.
   - `spring.jpa.open-in-view: false`, `ddl-auto: validate`, `hibernate.jdbc.time_zone: UTC`.
   - `server.address: ${MARROWBYTEALE_BIND_ADDRESS:127.0.0.1}` and port 8080; error pages never include the stack trace or message.
   - Actuator exposes only `health`, at `/health`, with no details.
   - `marrowbyteale.*` holds the app settings: `auth` (token minutes 60, BCrypt strength 12, `jwt-secret`), `economy.registration-story-points: 100`, `demo` and the 15-row `alchemy.levels` table.
   - Tests run with `@ActiveProfiles("test")`, which adds `src/test/resources/application-test.yml`: database `marrowbyteale_test`, BCrypt strength 4, demo seed off.
5. **Typed settings.** `AuthProperties`, `EconomyProperties` and `AlchemyProperties` are `@Validated` `@ConfigurationProperties` records. A value out of range stops the start. `AlchemyProperties` also checks in its constructor that the table has rows +1 to +15 in order, that chances never rise and bean costs never fall, and that each failure band matches `FailureBand.forTarget`.
6. **Schema.** Flyway applies `src/main/resources/db/migration/V1__accounts.sql` to `V5__economy.sql`. Hibernate then only compares the entities with the tables (`validate`); a mismatch stops the start.
7. **Foundation beans.** `GameClock` (one clock; `now()` as an `Instant`, `today()` in `Europe/Madrid`), `SecureRandomSource` (the only `RandomSource` bean, one `SecureRandom`) and `RequestIdFilter` (`@Order(Ordered.HIGHEST_PRECEDENCE)`, a fresh UUID in the log context and the `X-Request-Id` header).
8. **Startup tasks.** `StartupTasks.afterSingletonsInstantiated` runs every `StartupTask` bean in `@Order` order, each inside a `TransactionTemplate`: `SyllabusSeeder` (`@Order(2)`), then `DemoDataSeeder` (`@Order(4)`, local profile only). This happens while the context is still refreshing, before Tomcat opens port 8080 (see `MVP-seed`).
9. **Serve.** Tomcat listens on `127.0.0.1:8080`.

**Simplified in the MVP** (`docs/presentation-slice-notes.md`, tier 1): no Docker Compose (P1-05) and no Testcontainers; MySQL 8.4 on the machine instead of the design's MySQL 9.7 in a container; one database user runs both the migrations and the app (the design wants a separate Flyway user, §4.7); V1–V5 instead of the full V1–V9 of D238; the Spring Session, mail, Spring AI, Bucket4j and Caffeine dependencies were removed until their features arrive.

## 2. Why it is done this way

| Choice | Design section and decisions | Alternative rejected, and why |
|---|---|---|
| The Boot BOM decides every Spring-managed version; only the PMD plugin is pinned | §2, D131 | Pinning each library: versions drift from the set Boot tested together |
| Lombok only on entities (`@Getter`, protected no-args constructor), on `annotationProcessorPaths` | §2 | `@Data`: its generated `equals`/`hashCode` touch lazy associations and break Hibernate. Boot 4 no longer adds Lombok to the processor path by itself |
| Surefire for `*Test`, Failsafe for `*IT` | §24.1, §24.2 | One test phase: `mvn test` would then need MySQL, and the fast rule tests could not run anywhere |
| `local` is the default profile; `test` is chosen by the tests | §21.1 | Asking for `--spring.profiles.active` on every run: easy to forget, and the demo seed would not run |
| Secrets come from `.env` through placeholders whose default is empty or absent | §6.8, D25, D232 | Literal passwords in `application.yml`: the repository is public on GitHub (D232) |
| One property, `server.address`, controls the bind, loopback by default | §6.1 | Binding `0.0.0.0`: anyone on the same network could reach a developer's app |
| A private MySQL on `127.0.0.1:3307`, started by a script, data outside the repository | §6.1, slice notes tier 1 | Docker Compose (§21.2): Docker is not installed on the build machine, so it is Future Work (P1-05) |
| Flyway owns the schema; Hibernate only validates | §4.7 | `ddl-auto: update`: Hibernate would change tables silently, cannot write the `CHECK` constraints, and leaves no history |
| `open-in-view: false`, every association lazy | §3.3 | Open session in view: lazy loads would run while JSON is written, as hidden queries outside the service's transaction |
| Instants stored in UTC; game days from `GameClock` in Madrid time | §3.3 | The server's default zone: streaks and daily limits would roll over at a different midnight on each machine |
| Startup work through `SmartInitializingSingleton` | §4.7, §21.3 | `ApplicationReadyEvent` or a `CommandLineRunner`: they run after the port is open, so a request could see a half-seeded database |
| Settings as validated records (`AlchemyProperties`) | §3.2, §21.1, D50 | Loose `@Value` strings: a broken table would start and give wrong odds |
| Randomness behind `RandomSource`, backed by `SecureRandom` | §3.3, D36 | `java.util.Random`: its next values can be predicted from earlier ones |

## 3. What breaks if it changes

| Fragile point | What breaks | Test that catches it |
|---|---|---|
| An entity field with no matching column in V1–V5 | `validate` stops the start, so every integration test fails | `AccountMappingIT.userAndProfileRoundTrip` and every other `*IT` |
| Editing a migration that has already run | Flyway's checksum check fails at start on an existing database | Every `*IT` against a `marrowbyteale_test` that has the old version |
| A literal password or secret in any `application*.yml` | The secret is published with the repository | `ConfigFilesTest.secretKeysHoldOnlyEnvironmentPlaceholders` |
| `fail-on-unknown-properties: true` removed | A misspelt field is silently ignored instead of a 400 | `AdminContentCrudIT.invalidBodiesAre400WithFieldErrors` (the `color` field) |
| The default of `server.address` | The app listens on every network interface | No automated test; check with `Get-NetTCPConnection -LocalPort 8080 -State Listen` |
| The alchemy table in `application.yml` | Wrong chances, or the start fails | `OddsCalculatorTest.theShippedTableIsTheDesignTable`, `OddsCalculatorTest.aBrokenTableStopsTheStart` |
| `DemoDataSeeder` ordered before `SyllabusSeeder` | Registration finds no `STARTER_KEYBOARD` in the catalogue and throws, so the local start fails | No automated test (the test profile has no demo seed); `mvn spring-boot:run` shows it |
| An integration test named `*Test` | `mvn test` needs MySQL and fails on a machine without it | None; the file name is the rule |

## 4. Explain-it drills

Answer each drill from memory, out loud or in writing, before opening its model answer.

### Drill 1 — explain this code out loud

```java
// src/main/java/com/marrowbyteale/common/startup/StartupTasks.java
    @Override
    public void afterSingletonsInstantiated() {
        tasks.orderedStream().forEach(task -> {
            log.info("Startup task {}", task.getClass().getSimpleName());
            transactionTemplate.executeWithoutResult(status -> task.run());
        });
    }
```

<details><summary>Model answer</summary>

`StartupTasks` implements `SmartInitializingSingleton`, so Spring calls `afterSingletonsInstantiated` once every singleton bean exists. That is still inside the context refresh, before the embedded Tomcat opens port 8080. `tasks` is an `ObjectProvider<StartupTask>`; `orderedStream()` returns every `StartupTask` bean sorted by `@Order`, so `SyllabusSeeder` (2) runs before `DemoDataSeeder` (4). Each task runs in its own transaction from a `TransactionTemplate`. If a task throws, its transaction rolls back, the exception leaves the refresh, and the application exits without ever accepting a request. So nobody sees a half-seeded database (§4.7, §21.3).

</details>

### Drill 2 — write it from memory

Write the part of `application.yml` that sets the bind address and port, the datasource and the JPA behaviour.

<details><summary>Model answer</summary>

```yaml
spring:
  datasource:
    url: jdbc:mysql://${MARROWBYTEALE_DB_HOST:127.0.0.1}:${MARROWBYTEALE_DB_PORT:3307}/${MARROWBYTEALE_DB_NAME:marrowbyteale}?connectionTimeZone=UTC&forceConnectionTimeZoneToSession=true
    username: ${MARROWBYTEALE_DB_USER:marrowbyteale}
    password: ${MARROWBYTEALE_DB_PASSWORD}
  jpa:
    open-in-view: false
    hibernate:
      ddl-auto: validate
    properties:
      hibernate:
        jdbc:
          time_zone: UTC
server:
  address: ${MARROWBYTEALE_BIND_ADDRESS:127.0.0.1}
  port: 8080
```

Other keys of the file are left out. The points that must be in it: the password placeholder has no default, so no secret is in git (§6.8); the bind address defaults to loopback (§6.1); `validate`, not `update` (§4.7); open session in view off (§3.3); UTC for stored times.

</details>

### Drill 3 — what happens if …

What happens if someone adds a field `nickname` to `PlayerProfile` and forgets to write a migration?

<details><summary>Model answer</summary>

Flyway runs V1–V5 as before, then Hibernate validates the mapping and finds no `nickname` column in `player_profiles`. With `ddl-auto: validate` that is a schema validation error, so the context refresh fails and the app does not start. Every integration test fails for the same reason, starting with `AccountMappingIT`. The fix is a new migration, never `update`. Until the first release D238 allows fixing V1–V5 in place, but then the local database must be recreated, because Flyway's checksums no longer match.

</details>

### Drill 4 — `mvn test` against `mvn verify`

Why does `mvn test` pass on a laptop with no MySQL, while `mvn verify` fails there?

<details><summary>Model answer</summary>

Surefire runs in the `test` phase and only picks up `*Test` classes. They are unit tests with no Spring context and no database: the rule classes, the graders, the validators, `ProblemDetailsAdviceTest`, `ConfigFilesTest`, `BrunoCoverageTest`, `SeedJsonUpToDateTest`. Failsafe runs in the `integration-test` and `verify` phases and picks up `*IT` classes. They start the whole application with `@SpringBootTest` against the `marrowbyteale_test` database of `scripts/local-mysql.ps1` on 127.0.0.1:3307. Without that server Flyway cannot connect, the context does not start, and every `*IT` fails.

</details>

### Drill 5 — which profile changes what?

Name the profiles, how each one is chosen, and what each one changes.

<details><summary>Model answer</summary>

`local` is the default (`spring.profiles.default: local`), so `mvn spring-boot:run` uses it. Its file only sets `marrowbyteale.demo.seed: true`, which together with `@Profile("local")` lets `DemoDataSeeder` create the three demo accounts. `test` is chosen by `@ActiveProfiles("test")` on the integration tests. Its file points the datasource at `marrowbyteale_test`, lowers BCrypt to strength 4 so tests are fast, and turns the demo seed off. Everything else, including the loopback bind and the syllabus seed, is the same in both (§21.1). The design's `prod` profile with its safety checks is Future Work (P2-10).

</details>

### Drill 6 — what happens if …

What happens if you start the app with `MARROWBYTEALE_BIND_ADDRESS=0.0.0.0`?

<details><summary>Model answer</summary>

`server.address` resolves to `0.0.0.0`, so Tomcat listens on every network interface and other machines on the network can reach the app. The design keeps this to one property so there is exactly one place to check (§6.1). The override exists for the design's Docker container, which must accept connections from the Compose network while the host publishes the port on loopback only. For a developer run you leave it unset; a tester on another machine uses an SSH port forward instead.

</details>

### Drill 7 — why one clock and one random source?

Why do services ask `GameClock` and `RandomSource` instead of calling `Instant.now()` and `new Random()`?

<details><summary>Model answer</summary>

`GameClock` is the one source of "now" (§3.3). Game days are Madrid days, so every streak or daily rule rolls over at the same local midnight, and a test can pass `GameClock.fixed(...)` to check a day boundary. `RandomSource` hides the randomness behind an interface. The only bean is `SecureRandomSource`, one `SecureRandom`, so line keys, subject keys, the random JWT key and later the alchemy roll cannot be predicted from earlier values. D36 requires the roll to use the secure generator in every profile. The interface also lets a rule be tested with a fixed sequence instead of real randomness.

</details>

## 5. Sign-off

Filled in by the author after the drill session.

- **Date:** &lt;YYYY-MM-DD&gt;
- **Right first time:** Drill &lt;n&gt;, …
- **Repeated:** Drill &lt;n&gt;, … (what was missing the first time)
- **Summary in my own words (two sentences):** &lt;…&gt;
