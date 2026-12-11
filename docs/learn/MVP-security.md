# MVP-security — Bearer JWT, the filter chains, roles, passwords and secrets

- **Feature task:** presentation slice tier 1, branch `feat/backend-core`, merged in `957f08e`; `tasks.md` P2-04, P2-05, P2-06, P2-09 (`GET /api/me`), P5-07 (public profile route)
- **Design sections:** §6 (intro), §6.1, §6.2, §6.3, §6.5, §6.7, §6.8, §23, §24.3
- **Decisions:** D22, D25, D79, D232
- **Status:** walkthrough written

## 1. What the code does

**Getting a token.**

1. `POST /api/players` reaches `RegistrationController.register`. The body is a `RegistrationRequest` with no role field. `RegistrationService.register` hashes the password with the `PasswordEncoder` bean and creates the user with `User.registeredPlayer(...)`, which always sets `Role.PLAYER`. Then `AccountService.session` asks `AccessTokenService.issue` for a token and answers 201.
2. `POST /api/sessions` reaches `SessionController.login`, then `LoginService.login`:
   - a password longer than 72 bytes in UTF-8 is refused at once as `INVALID_CREDENTIALS`, because BCrypt only compares 72 bytes and no stored password is longer;
   - `AuthenticationManager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(email, password))` runs the framework's `DaoAuthenticationProvider` (built in `PasswordConfig`) with `UserDetailsLookup` and `BCryptPasswordEncoder`. Any failure, wrong password or unknown email, becomes the same 401 `INVALID_CREDENTIALS`;
   - only after the password is right, `LoginService` checks `user.isEnabled()`; a disabled account gets 401 `ACCOUNT_DISABLED`;
   - `AccountService.session` returns `SessionResponse` with `accessToken`, `tokenType` `Bearer`, `expiresAt` and `me`.
3. `AccessTokenService.issue` builds the claims `iss` = `marrowby-teale` (`JwtConfig.ISSUER`), `sub` = the user id, `iat` and `exp` (60 minutes, `marrowbyteale.auth.access-token-minutes`), with an `HS256` header. It signs them with the `JwtEncoder` bean, Spring Security's `NimbusJwtEncoder`. There is no role claim.

**Every request.**

4. `RequestIdFilter` runs first (`Ordered.HIGHEST_PRECEDENCE`). Then Spring Security picks the first filter chain in `SecurityConfig` whose matcher fits the path:
   - `staticChain` (`@Order(1)`): `/css/**`, `/js/**`, `/vendor/**`, `/images/**`, `/sounds/**`, `/favicon.ico`, all `permitAll`;
   - `apiChain` (`@Order(2)`): `/api/**`;
   - `pageChain` (`@Order(3)`): everything else, `permitAll` (no page needs a login yet; `/health` is here).
   All three are stateless (`SessionCreationPolicy.STATELESS`), with CSRF, form login, HTTP Basic and logout off, and the same headers: the Content Security Policy, `X-Frame-Options: DENY`, `Referrer-Policy: strict-origin-when-cross-origin` and a `Permissions-Policy`.
5. On the API chain the resource server reads `Authorization: Bearer <token>` through `bearerTokenResolver()`. For the three anonymous routes (`ANONYMOUS_API`: `POST /api/players`, `POST /api/sessions`, `GET /api/players/*`) the resolver returns `null`, so a stale header there is ignored instead of causing a 401.
6. `JwtConfig.jwtDecoder` is a `NimbusJwtDecoder` for `HS256` with two validators: `JwtTimestampValidator(Duration.ofSeconds(30))` (expiry, 30 s of clock skew) and `JwtIssuerValidator(ISSUER)`. A bad signature, a wrong issuer or an expired token fails here.
7. `MarrowbyTealeJwtAuthenticationConverter.convert` then loads the user by the `sub` id. It must exist and be enabled, or the converter throws `InvalidBearerTokenException` (a 401). The authority comes from the role in the database (`Role.authority()` gives `ROLE_PLAYER` or `ROLE_ADMIN`). The principal is a `MarrowbyTealePrincipal(userId)` record, so controllers write `@AuthenticationPrincipal MarrowbyTealePrincipal principal`.
8. The URL rules decide access, top to bottom: the anonymous routes `permitAll`; `GET /api/me` `authenticated()`; `/api/me/**` and `/api/shop/**` `hasRole("PLAYER")`; `/api/admin/**` `hasRole("ADMIN")`; anything else under `/api/**` `denyAll()`.
9. Refusals are RFC 9457 bodies written by `ProblemWriter`:
   - no or bad token: `apiEntryPoint()` first lets Spring's `BearerTokenAuthenticationEntryPoint` set the 401 and `WWW-Authenticate: Bearer ...`, then writes `UNAUTHENTICATED`;
   - wrong role: `writeForbidden` writes 403 `FORBIDDEN` and logs at `WARN` when a non-admin calls `/api/admin/`.
10. **Ownership** is the second layer. Routes under `/api/me` never take a user id; the id comes from the principal. A nested id is looked up together with the caller's id (`PurchaseRepository.findByIdAndPlayerId`), so someone else's purchase is a 404, not a 403.

**Keys, passwords and exposure.**

11. `JwtConfig.jwtSigningKey` Base64-decodes `marrowbyteale.auth.jwt-secret` (`${MARROWBYTEALE_JWT_SECRET:}`) and refuses less than 32 bytes. If it is empty, it makes 32 random bytes with `RandomSource` for this run, so a restart invalidates every token.
12. `PasswordConfig.passwordEncoder` is `new BCryptPasswordEncoder(properties.bcryptStrength())`: 12 normally, 4 in the test profile. `@ValidPassword` allows 10 to 64 characters and at most 72 UTF-8 bytes. Passwords and tokens are never logged; `LoginService` logs "Login failed" without the email.
13. `server.address` defaults to `127.0.0.1` and the local MySQL listens on `127.0.0.1:3307` (see `MVP-project-and-config`). The database password, the demo password and the JWT key come from the git-ignored `.env`; `.env.example` has empty values only.

**Simplified in the MVP** (slice notes tier 1): stateless Bearer only, with no Spring Session login, no refresh or logout routes, no session chain, no `OriginCheckFilter` and no page guard (§6.2). Tokens last 60 minutes instead of 15 because there is no refresh. They carry no `sid`, and the converter reads the user on every request instead of through a Caffeine cache. Future Work: the login throttle and rate limits (P2-07), the common-password and offensive-word lists (P2-02), password reset (P2-08) and the production checks (P2-10).

## 2. Why it is done this way

| Choice | Design section and decisions | Alternative rejected, and why |
|---|---|---|
| Bearer JWT, stateless API | §6.2 (the brief asks for Bearer) | A server session cookie for everything: easy to revoke, but not Bearer authentication |
| Spring Security's `NimbusJwtEncoder` and `NimbusJwtDecoder`; no token code by hand | §6 intro, §6.2 | Parsing or signing tokens ourselves: credential code with nobody maintaining it, which the security policy rules out |
| No role in the token; the role is read from the database on every request | §6.2 | A role claim: a demotion or a disable would only apply when the token expires |
| A custom converter whose principal is `MarrowbyTealePrincipal` | §6.2 | Spring's `JwtAuthenticationConverter`: its principal is the `Jwt`, so `@AuthenticationPrincipal MarrowbyTealePrincipal` would be `null` |
| Two roles, `PLAYER` and `ADMIN`, in one URL rule table that ends in `denyAll()` | §6.5, §4.6, D22 | `@PreAuthorize` on each method: rules spread over many files, and a new controller would be open until someone remembered |
| 401 for "who are you?", 403 for "your role may not" | §6.5, §23 | One status for both: the client could not tell "log in again" from "not allowed" |
| Someone else's row is 404 | §6.5, §4.6 | 403: it would confirm that the id exists |
| Registration has no role field and ignores unknown fields | §6.3, slice notes tier 1 | Reading a role from the body: anyone could sign up as admin. Refusing unknown fields here: a body with `"role":"ADMIN"` would get a 400 instead of simply creating a player |
| `ACCOUNT_DISABLED` only after a correct password; `UserDetailsLookup` always reports "enabled" | §6.2 step 3 | Letting `DaoAuthenticationProvider` check `isEnabled()`: it does that before the password, so any password would reveal that the account is disabled |
| BCrypt strength 12, passwords 10–64 characters and at most 72 bytes | §6.3, D79 | Composition rules: NIST advice is length, not symbols. Allowing more than 72 bytes: BCrypt ignores the rest |
| The resolver ignores the header on anonymous routes | §6.2 "Stale tokens on public routes" | Reading it everywhere: an expired header would turn a login or a public profile into a 401 |
| CSRF off | §6.7 | CSRF tokens: the API is authenticated only by the `Authorization` header, which a browser never adds to a cross-site request |
| JWT key from the environment, random per start if unset | §6.8, D25 | A key in the repository: the repository is public (D232), so anyone could forge tokens |
| Loopback bind for the app and the database | §6.1 | Listening on all interfaces: the app and MySQL would be reachable from the network |

## 3. What breaks if it changes

| Fragile point | What breaks | Test that catches it |
|---|---|---|
| The order of the rules: `GET /api/me` must come before `/api/me/**` | `/api/me/**` also matches `/api/me`, so an admin would get 403 on `GET /api/me` | `SecurityMatrixIT.eachRoleGetsWhatTheCatalogueSays`, `AuthFlowIT.anAdminSeesMeWithoutAPlayerBlock` |
| `.anyRequest().denyAll()` | An unlisted `/api/**` route would be open | `SecurityMatrixIT.anUnlistedApiRouteIsDeniedToEveryone`, `AuthFlowIT.unlistedApiRoutesAreDenied` |
| `.filter(User::isEnabled)` in the converter | A disabled player's token keeps working until it expires | `SecurityMatrixIT.eachRoleGetsWhatTheCatalogueSays` (the "disabled account" token) |
| `JwtTimestampValidator` | Expired tokens are accepted | `SecurityMatrixIT.eachRoleGetsWhatTheCatalogueSays` (the "expired" token) |
| The signing key or the decoder's algorithm | Tokens signed with another key are accepted, or valid ones refused | `SecurityMatrixIT` ("wrongly signed"), `AuthFlowIT.aTamperedTokenIs401` |
| `ANONYMOUS_API` in `bearerTokenResolver()` | A stale header on login or a public profile gives 401 | `AuthFlowIT.publicProfileIsOpenAndUnknownNamesAre404` (sends `Bearer stale`), `SecurityMatrixIT` (expired token on public routes) |
| `bearer.commence(...)` in `apiEntryPoint()` | The 401 loses its `WWW-Authenticate: Bearer` header | `AuthFlowIT.meWithoutATokenIs401WithWwwAuthenticate` |
| `@JsonIgnoreProperties(ignoreUnknown = true)` on `RegistrationRequest` | A body with `"role"` gets 400 instead of creating a player | `AuthFlowIT.aRoleFieldInTheBodyStillCreatesAPlayer` |
| `findByIdAndPlayerId` for a purchase | A player could read another player's purchase | `ShopIT.buyingCoffeeBeansDebitsStoryPointsAndCreditsBeans` (the stranger gets 404) |
| A literal `jwt-secret` or password in `application*.yml` | The secret is published | `ConfigFilesTest.secretKeysHoldOnlyEnvironmentPlaceholders` |
| The `enabled` check in `LoginService` | A disabled account can log in | No test logs in as a disabled user yet; `SecurityMatrixIT` only covers its tokens |

## 4. Explain-it drills

Answer each drill from memory, out loud or in writing, before opening its model answer.

### Drill 1 — explain this code out loud

```java
// src/main/java/com/marrowbyteale/security/SecurityConfig.java
        http.securityMatcher("/api/**")
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(ANONYMOUS_API).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/me").authenticated()
                        .requestMatchers("/api/me/**", "/api/shop/**").hasRole("PLAYER")
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .anyRequest().denyAll())
```

<details><summary>Model answer</summary>

This chain only handles paths under `/api/`. The rules are checked top to bottom and the first match wins. Registration, login and the public profile are open to anyone. `GET /api/me` needs any logged-in user, so an admin can read their own account too. The rest of `/api/me/**` and the shop need the `PLAYER` role: `hasRole("PLAYER")` looks for the authority `ROLE_PLAYER`, which the converter gives from the user's current role. `/api/admin/**` needs `ADMIN`. Everything else is denied, so a new controller is closed until someone adds a rule on purpose. This is the one matrix of role-based access (§6.5). `SecurityMatrixIT` reads every route from Spring and checks each one as anonymous, player and admin, and with expired, wrongly signed and disabled tokens.

</details>

### Drill 2 — explain this code out loud

```java
// src/main/java/com/marrowbyteale/security/MarrowbyTealeJwtAuthenticationConverter.java
        User user = users.findById(userId)
                .filter(User::isEnabled)
                .orElseThrow(() -> new InvalidBearerTokenException("Unknown or disabled user."));
        return UsernamePasswordAuthenticationToken.authenticated(new MarrowbyTealePrincipal(userId), jwt,
                List.of(new SimpleGrantedAuthority(user.getRole().authority())));
```

<details><summary>Model answer</summary>

This runs after the decoder has checked the signature, the issuer and the expiry. The token's subject is the user id. The converter loads that user from the database; if the user no longer exists or is disabled, it throws `InvalidBearerTokenException`, which the resource server turns into a 401 with `WWW-Authenticate: Bearer`. Otherwise it builds an authenticated token. The principal is our `MarrowbyTealePrincipal` with only the user id, the credentials are the `Jwt`, and the one authority is the role from the database. Because the role is read on every request and not from the token, a demotion or a disable applies on the next request (§6.2).

</details>

### Drill 3 — write it from memory

Write `AccessTokenService.issue(long userId)`: the claims, the header, and what it returns.

<details><summary>Model answer</summary>

```java
public AccessToken issue(long userId) {
    Instant now = clock.now();
    Instant expiresAt = now.plus(lifetime);
    JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer(JwtConfig.ISSUER)
            .subject(Long.toString(userId))
            .issuedAt(now)
            .expiresAt(expiresAt)
            .build();
    JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
    String value = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    return new AccessToken(value, expiresAt);
}
```

The points that must be in it: the time comes from `GameClock`; `lifetime` is `Duration.ofMinutes(properties.accessTokenMinutes())`, 60 in the slice; the subject is the user id as a string; there is no role claim; `HS256` matches the decoder; the framework's `JwtEncoder` signs, nothing is signed by hand.

</details>

### Drill 4 — what happens if …

What happens if an admin disables a player while the player still holds a token that is valid for 40 more minutes?

<details><summary>Model answer</summary>

On the player's next request the decoder still accepts the token, because its signature and expiry are fine. Then `MarrowbyTealeJwtAuthenticationConverter` loads the user, `filter(User::isEnabled)` drops it, and the converter throws `InvalidBearerTokenException`. The answer is 401 `UNAUTHENTICATED` with `WWW-Authenticate: Bearer`. So the disable applies at once, without waiting 40 minutes. If the player tries to log in again, the correct password gives 401 `ACCOUNT_DISABLED` and a wrong one gives `INVALID_CREDENTIALS`. `SecurityMatrixIT` disables an account with SQL and checks that its token gets 401 on every protected route. The slice has no admin route to disable users yet; that is Future Work.

</details>

### Drill 5 — 401 against 403

What does 401 mean here and what does 403 mean? Give one request for each.

<details><summary>Model answer</summary>

401 means "I don't know who you are": no token, a wrong signature, an expired token, or a user who no longer exists or was disabled. It always comes with `WWW-Authenticate: Bearer` and the code `UNAUTHENTICATED`; a failed login is also 401, with `INVALID_CREDENTIALS`. Example: `GET /api/me` without a header. 403 means "I know who you are, but your role may not do this", code `FORBIDDEN`. Example: a player token on `GET /api/admin/chapters`, or an admin token on `POST /api/me/purchases`. On an unlisted path like `GET /api/whatever` both happen: anonymous gets 401, a logged-in user gets 403, because `denyAll()` refuses everyone. This matches `docs/prep/qa.md` Q17.

</details>

### Drill 6 — what happens if …

What happens if someone moves `.requestMatchers("/api/me/**", "/api/shop/**").hasRole("PLAYER")` above the `GET /api/me` rule?

<details><summary>Model answer</summary>

Rules are checked in order, and the pattern `/api/me/**` also matches `/api/me` itself, because `**` matches zero or more path segments. So `GET /api/me` would need the `PLAYER` role, and an admin reading their own account would get 403. Players would see no change. `SecurityMatrixIT.eachRoleGetsWhatTheCatalogueSays` fails, because `RouteCatalog` lists `GET /api/me` as `USER`, open to admins, and so does `AuthFlowIT.anAdminSeesMeWithoutAPlayerBlock`.

</details>

### Drill 7 — how passwords and secrets are stored

How are passwords stored, and where do the database password and the JWT key come from?

<details><summary>Model answer</summary>

Passwords are hashed with BCrypt, strength 12 (4 in tests), through `BCryptPasswordEncoder`, and never logged or returned. The policy is 10 to 64 characters and at most 72 bytes, because BCrypt ignores anything after byte 72 (§6.3, D79). The database password, the demo password and the JWT key come from a git-ignored `.env` that `spring.config.import` reads; `application.yml` only has placeholders such as `${MARROWBYTEALE_DB_PASSWORD}`, and `ConfigFilesTest` fails the build if a literal secret appears. The JWT key must be Base64 of at least 32 bytes. If it is unset, `JwtConfig` makes a random key at each start, so a restart logs everyone out. This matches `docs/prep/qa.md` Q20.

</details>

### Drill 8 — why no role in the token?

What is inside the access token, and why is the role not in it?

<details><summary>Model answer</summary>

The issuer `marrowby-teale`, the user id as the subject, and the issue and expiry times, signed with HMAC-SHA256. There is no role on purpose. The converter reads the role from the database on every request, so when an admin demotes or disables someone it applies on that user's next request. A role inside a signed token would stay valid until the token expired, up to 60 minutes. The price is one user lookup per request, which the design later puts behind a short cache (§6.2). This matches `docs/prep/qa.md` Q16.

</details>

## 5. Sign-off

Filled in by the author after the drill session.

- **Date:** &lt;YYYY-MM-DD&gt;
- **Right first time:** Drill &lt;n&gt;, …
- **Repeated:** Drill &lt;n&gt;, … (what was missing the first time)
- **Summary in my own words (two sentences):** &lt;…&gt;
