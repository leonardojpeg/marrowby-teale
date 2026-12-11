# MVP-rest-and-validation — controllers, request records, Bean Validation and the error body

- **Feature task:** presentation slice tier 1, branch `feat/backend-core`, merged in `957f08e`; `tasks.md` P1-04, P3-02 (field and per-record rules), P7-05, P7-06, P7-07, and the player routes of P2-05, P2-06, P2-09, P4-08, P5-01, P5-07
- **Design sections:** §6.9, §7.1, §7.2, §7.3, §7.4, §19.2, §11.3, §23
- **Decisions:** D50, D86
- **Status:** walkthrough written

## 1. What the code does

**The path of one request with a body**, for example `POST /api/admin/chapters`:

1. The security chain lets the request in (see `MVP-security`).
2. Jackson reads the JSON into a Java record. `application.yml` sets `spring.jackson.deserialization.fail-on-unknown-properties: true`, so a field the record does not have is refused. `RegistrationRequest` is the one exception: `@JsonIgnoreProperties(ignoreUnknown = true)`. For challenges, `ChallengeRequest` is a `sealed interface` with `@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")` and one record per type in `@JsonSubTypes`, so the JSON field `type` picks the record.
3. Each record's compact constructor trims the prose fields (`ChapterRequest.strip`). Code, expected output and accepted answers keep their whitespace.
4. `@Valid @RequestBody` runs Bean Validation on the record: `@NotBlank`, `@NotNull`, `@Size`, `@Min`, `@Max`, `@Positive`, `@Pattern` (`SlugRules.PATTERN`), `@Email`, `@AssertTrue`, and the custom `@ValidUsername` and `@ValidPassword`. Lists are checked element by element, for example `List<@Valid @NotNull Option>`. Path and query parameters carry constraints directly, such as `@PathVariable @Positive long id`.
5. The controller calls one service method and builds the response. Controllers hold no rules.
6. The service runs the checks that need more than one field or the database:
   - `ContentValidator`: exactly one correct option, the buggy line inside the code, exactly one `{{blank}}`, accepted orders that are real permutations with a new text order, a scenario with difficulty 1 and exactly one `BEST` option, a known campus building. A failure is 400 `VALIDATION_FAILED` with the field names.
   - Uniqueness pre-checks that throw `ConflictException` (409): `SLUG_TAKEN`, `POSITION_TAKEN`, `BUILDING_TAKEN`, `EMAIL_TAKEN`, `USERNAME_TAKEN`. The unique indexes stay as the backstop.
   - Missing rows throw `NotFoundException` (404).
7. Any exception that reaches Spring MVC goes to `ProblemDetailsAdvice`, a `@RestControllerAdvice`. Security refusals happen in filters before Spring MVC, so they use `ProblemWriter` instead. Both build the body with `Problems.of`.

**The error body** (RFC 9457, `Content-Type: application/problem+json`): `type` (`https://marrowby-teale.example/problems/<code>`), `title`, `status`, `detail`, `instance` (the path), plus two extensions: `code` (a `ProblemCode` name) and, on a 400 or when a field is named, `errors` as a list of `{field, message}`. A 500 adds `requestId` and never the exception text (`ProblemDetailsAdvice.handleUnexpected`, and `server.error.include-message: never`).

**Which exception gives which answer** (`ProblemDetailsAdvice`):

| Exception | Status and code |
|---|---|
| `MethodArgumentNotValidException` (body fields) | 400 `VALIDATION_FAILED`, one `errors` entry per field |
| `HandlerMethodValidationException`, `MethodArgumentTypeMismatchException`, `MissingServletRequestParameterException` (path and query) | 400 `VALIDATION_FAILED` |
| `HttpMessageNotReadableException` (bad JSON, unknown field, unknown `type`) | 400 `VALIDATION_FAILED`; the field is named, with "Unknown field." or "Unknown or missing type." |
| `MarrowbyTealeException` and its subclasses | the status of its `ProblemCode`, for example 400 `TYPE_CHANGE_NOT_ALLOWED`, 404 `NOT_FOUND`, 409 `INSUFFICIENT_STORY_POINTS` |
| `NoResourceFoundException`, `NoHandlerFoundException` | 404 `NOT_FOUND` |
| `HttpRequestMethodNotSupportedException` | 405 `METHOD_NOT_ALLOWED` |
| `HttpMediaTypeNotSupportedException` | 415 `UNSUPPORTED_MEDIA_TYPE` |
| `DataIntegrityViolationException` (a constraint the pre-checks missed) | 409 `CONFLICT` |
| anything else | 500 `INTERNAL_ERROR` with `requestId` |

**The controllers and their routes** (30 mappings, all listed in `RouteCatalog`):

| Controller | Routes | Success |
|---|---|---|
| `RegistrationController` | `POST /api/players` | 201, `Location: /api/players/{username}` |
| `SessionController` | `POST /api/sessions` | 201, no `Location` |
| `AccountController` | `GET /api/me` | 200 |
| `PublicProfileController` | `GET /api/players/{username}` | 200 |
| `ShopController` | `GET /api/shop/offers`, `POST /api/me/purchases`, `GET /api/me/purchases`, `GET /api/me/purchases/{purchaseId}` | 200; the purchase is 201 with `Location: /api/me/purchases/{id}` |
| `InventoryController` | `GET /api/me/inventory` | 200 |
| `AdminChapterController` | `GET`, `POST /api/admin/chapters`; `GET`, `PUT`, `DELETE /api/admin/chapters/{id}` | 200, 201 with `Location`, 200, 200, 204 |
| `AdminLessonController` | the same on `/api/admin/lessons` (`?chapterId=` filter) | the same |
| `AdminChallengeController` | the same on `/api/admin/challenges` (`?lessonId=&type=` filters) | the same |
| `AdminShopOfferController` | the same on `/api/admin/shop-offers`, plus `PATCH /api/admin/shop-offers/{id}` with `{active}` | the same; the `PATCH` is 200 |

**The status codes of the brief, and where each comes from:**

- **200:** reads, `PUT` and `PATCH`; the controller returns the response record.
- **201:** creates. `ResponseEntity.created(URI)` sets the `Location` header; login uses `@ResponseStatus(HttpStatus.CREATED)` without one.
- **204:** `ResponseEntity.noContent()` after a `DELETE`. Deleting something already used still answers 204, but archives or deactivates instead of deleting (below).
- **400:** Bean Validation, `ContentValidator`, bad JSON, `TYPE_CHANGE_NOT_ALLOWED`, and a desk-item purchase with quantity other than 1.
- **401 and 403:** the security chain (`MVP-security`).
- **404:** `NotFoundException`: unknown id, an inactive offer, someone else's purchase, a hidden public profile.
- **409:** `ConflictException` for uniqueness and too few Story Points; `DataIntegrityViolationException` as the last resort.

**Delete or keep.** `ChapterAdminService.delete` and `LessonAdminService.delete` archive the row instead of deleting it when `LessonProgressRepository.existsByLessonIdIn` finds player progress: status `ARCHIVED`, position `NULL`. `ShopOfferAdminService.delete` deactivates an offer that `PurchaseRepository.existsByOfferId` says was bought. `ChallengeAdminService.delete` always deletes for now; tier 5 adds archiving for challenges with attempts.

**`contentVersion`.** `ChallengeAdminService.update` refuses a type change with `TYPE_CHANGE_NOT_ALLOWED`. It compares the admin view before and after the edit without the position, the hint and the bookkeeping fields (`gradedPart`), and calls `bumpContentVersion()` only when something a player sees or a grader reads has changed.

**Not in the MVP yet:** no request size limit (`ContentLengthFilter`, §6.9), no paging on the admin lists, no structural content rules on publish (part of P3-02), no audit log of admin actions (P2-13). The design answers `400 CONTENT_INVALID` when `ContentValidator` rules fail (§7.3, §7.4); the MVP answers `400 VALIDATION_FAILED` instead.

## 2. Why it is done this way

| Choice | Design section and decisions | Alternative rejected, and why |
|---|---|---|
| `/api` with no version segment | §7.1 | `/api/v1`: there is one client, shipped with the server, so a version adds only noise; a breaking change can add `/api/v2` later |
| Every route is a noun plus a method; login is `POST /api/sessions` | §7.1 | Verbs in paths like `/api/login`: the brief asks for RESTful routes |
| 201 with `Location` on creates; 201 without `Location` on login | §7.1 (Q1) | 200 for creates: the client would not learn where the new resource lives. A session has no URL here to point at |
| `PUT` replaces the whole resource; `PATCH` only flips `active` | §7.1, §7.3, D50 | `PUT` for the switch: the admin would have to send the whole offer to turn it off |
| Request bodies are records with Bean Validation, checked by `@Valid` | §6.9, §7.3 | `if` checks in controllers: rules spread out, and the 400 bodies would differ from route to route |
| Cross-field rules in `ContentValidator`, run on admin saves and on seeding | §7.3 | Custom class-level annotations: harder to read, and the seed would need a second copy |
| A service pre-check gives a clean 409; the unique index is the backstop | §4.5, §4.6 | Only the index: the answer would be a bare `CONFLICT` without the field name |
| One error format, RFC 9457, with a stable `code` and `errors` | §7.2, §23 | Spring's default error JSON: no stable code for the client and a different shape per error |
| A 500 shows only `requestId` | §7.2, §3.3 | The exception message: it can leak internals, such as SQL or a password in a message |
| Unknown JSON fields are refused, except on registration | §6.9, slice notes tier 1 | Ignoring them: a typo in a field name would be silently lost |
| `ProblemWriter` next to `ProblemDetailsAdvice` | §7.2 | Relying on the advice alone: filter refusals happen before Spring MVC, so the advice never sees them |
| Archive or deactivate instead of delete when something points at the row | §19.2, §11.3 | Deleting anyway: players would lose progress and purchase history would point at nothing |
| `contentVersion` rises only when what a player sees or a grader reads changes | §4.5, §9.5, D86 | JPA `@Version`: a hint edit or a reorder would also make open views stale (§4.5) |
| `/api/me/...` never takes a user id | §7.1, §6.5 | `/api/players/{id}/purchases`: every route would need an ownership check, and one forgotten check leaks data |
| Collections paged as `{items, page, size, totalItems}` (`PageResponse`) | §7.1 | Returning everything: the purchase history grows without limit |

## 3. What breaks if it changes

| Fragile point | What breaks | Test that catches it |
|---|---|---|
| `@Valid` removed from a `@RequestBody` | Invalid bodies reach the service, giving 500s or bad rows | `AuthFlowIT.invalidRegistrationIs400WithFieldErrors`, `AdminContentCrudIT.invalidBodiesAre400WithFieldErrors` |
| `handleInvalidBody` in `ProblemDetailsAdvice` | The 400 loses its list of fields | `ProblemDetailsAdviceTest.invalidBodyListsEveryField` |
| `handleUnexpected` returning the exception message | Internal details leak in 500 bodies | `ProblemDetailsAdviceTest.unexpectedErrorsHideTheExceptionText` |
| `ResponseEntity.created(...)` on a create | No 201 or no `Location` | `AdminContentCrudIT.chapterCreateReadUpdateDelete`, `ShopIT.buyingCoffeeBeansDebitsStoryPointsAndCreditsBeans` |
| `gradedPart` in `ChallengeAdminService` | A hint edit would bump `contentVersion`, or a real edit would not | `AdminContentCrudIT.updateRaisesTheContentVersionUnlessOnlyTheHintChanges` |
| The type check in `ChallengeAdminService.update` | A challenge could change type in place | `AdminContentCrudIT.updateRaisesTheContentVersionUnlessOnlyTheHintChanges` (`TYPE_CHANGE_NOT_ALLOWED`) |
| `existsByOfferId` in `ShopOfferAdminService.delete` | Deleting a bought offer fails, or history loses its offer | `ShopIT.aBoughtDeskItemAppearsInTheInventory` |
| `existsByLessonIdIn` in the chapter and lesson deletes | Content with player progress is deleted | No test yet: no route writes `lesson_progress` until tier 5 |
| The `@JsonTypeInfo` on `ChallengeRequest` | The `type` field no longer picks the record | `ChallengeRequestValidationTest.theTypeFieldPicksTheRecord`, `AdminContentCrudIT.everyChallengeTypeRoundTrips` |
| `@Positive` on `@PathVariable` ids | `-4` reaches the repository instead of a 400 | `AdminContentCrudIT.invalidBodiesAre400WithFieldErrors` |

## 4. Explain-it drills

Answer each drill from memory, out loud or in writing, before opening its model answer.

### Drill 1 — explain this code out loud

```java
// src/main/java/com/marrowbyteale/content/AdminChapterController.java
    @PostMapping
    public ResponseEntity<ChapterResponse> create(@Valid @RequestBody ChapterRequest request) {
        ChapterResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/admin/chapters/" + created.id())).body(created);
    }
```

<details><summary>Model answer</summary>

`@PostMapping` on a class mapped to `/api/admin/chapters` makes this `POST /api/admin/chapters`; the security chain has already required the `ADMIN` role. `@RequestBody` lets Jackson read the JSON into a `ChapterRequest` record and refuse unknown fields. `@Valid` runs its Bean Validation annotations; a failure throws `MethodArgumentNotValidException`, and `ProblemDetailsAdvice` turns it into a 400 that lists every bad field. The controller does no rules itself: `ChapterAdminService.create` runs `ContentValidator.validateChapter` and the slug, position and building checks (409), then saves. `ResponseEntity.created` answers 201 with `Location: /api/admin/chapters/{id}`, the URL of the matching `GET`, and the new chapter as the body (§7.1).

</details>

### Drill 2 — explain this code out loud

```java
// src/main/java/com/marrowbyteale/common/error/Problems.java
    public static ProblemDetail of(ProblemCode code, String detail, String instance, List<FieldProblem> errors) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(code.status(), detail);
        problem.setType(URI.create(code.typeUri()));
        problem.setTitle(code.title());
        if (instance != null) {
            problem.setInstance(URI.create(instance));
        }
        problem.setProperty("code", code.name());
        if (code == ProblemCode.VALIDATION_FAILED || !errors.isEmpty()) {
            problem.setProperty("errors", errors);
        }
        if (code == ProblemCode.INTERNAL_ERROR) {
            problem.setProperty("requestId", MDC.get(RequestIdFilter.MDC_KEY));
        }
        return problem;
    }
```

<details><summary>Model answer</summary>

This is the one place that builds an error body, used by the controller advice and by the security handlers through `ProblemWriter`. `ProblemDetail` is Spring's RFC 9457 type. The `ProblemCode` enum fixes the HTTP status and the title for each code, so a code can never come with the wrong status. `type` is a stable URI made from the code, and `instance` is the request path. Two extensions are added: `code`, which the client switches on, and `errors`, the field list, always present on a 400 and also when a 409 names its field. A 500 gets the `requestId` from the log context that `RequestIdFilter` set, so a tester can report it and I can find the log lines; the exception text is never included (§7.2).

</details>

### Drill 3 — write it from memory

Write `PurchaseRequest` and the controller method for `POST /api/me/purchases`.

<details><summary>Model answer</summary>

```java
public record PurchaseRequest(
        @NotNull(message = "Required.") @Positive(message = "Must be a positive id.") Long offerId,
        @NotNull(message = "Required.") @Min(value = 1, message = "1-99.") @Max(value = 99, message = "1-99.")
        Integer quantity) {
}

@PostMapping("/api/me/purchases")
public ResponseEntity<PurchaseResponse> purchase(@AuthenticationPrincipal MarrowbyTealePrincipal principal,
        @Valid @RequestBody PurchaseRequest request) {
    PurchaseResponse created = shopService.purchase(principal.userId(), request);
    return ResponseEntity.created(URI.create("/api/me/purchases/" + created.id())).body(created);
}
```

The points that must be in it: boxed types with `@NotNull`, so a missing field is a 400 and not a silent 0; the player comes from the token, never from the body or the path; `@Valid`; 201 with the `Location` of the matching `GET /api/me/purchases/{purchaseId}`. The rule "a desk item is bought one at a time" needs the offer, so it is checked in `ShopService`, not in the record.

</details>

### Drill 4 — what happens if …

What happens if an admin posts a chapter with an extra field, `{"color":"red", …}`?

<details><summary>Model answer</summary>

Jackson refuses it because `fail-on-unknown-properties` is on, and throws an `UnrecognizedPropertyException` wrapped in `HttpMessageNotReadableException`. `ProblemDetailsAdvice.handleUnreadableBody` turns it into 400 `VALIDATION_FAILED` with `errors: [{"field": "color", "message": "Unknown field."}]`. The controller never runs. This is on purpose: a misspelt field such as `"positon"` would otherwise be dropped silently (§6.9). `AdminContentCrudIT.invalidBodiesAre400WithFieldErrors` sends exactly this body. Registration is the exception: there an unknown field is ignored, so `"role":"ADMIN"` simply creates a player.

</details>

### Drill 5 — which routes are CRUD?

Which routes cover the four CRUD actions, and when do you use `PUT` and when `PATCH`?

<details><summary>Model answer</summary>

The admin content routes: chapters, lessons, challenges and shop offers each have `GET` (list and one), `POST`, `PUT` and `DELETE`, so it is full CRUD on four resources. `PUT` replaces the whole resource, so the admin sends the full chapter or challenge. `PATCH /api/admin/shop-offers/{id}` changes one field, `active`, so switching an offer off does not need the whole body. Players have their own routes too: buying, the purchase history and the inventory. This matches `docs/prep/qa.md` Q1 and Q3.

</details>

### Drill 6 — what happens if …

What happens if an admin `PUT`s a predict-the-output challenge back as a multiple-choice challenge?

<details><summary>Model answer</summary>

The JSON `type` is `MULTIPLE_CHOICE`, so Jackson builds a `ChallengeRequest.MultipleChoice` and Bean Validation passes. `ChallengeAdminService.update` unproxies the stored challenge and compares `challenge.type()` with `request.challengeType()`. They differ, so it throws `MarrowbyTealeException(ProblemCode.TYPE_CHANGE_NOT_ALLOWED, ...)`: 400, nothing changed. With `SINGLE_TABLE` the row's class is fixed by its discriminator, and old answers were graded against the old type, so the admin creates a new challenge instead. `AdminContentCrudIT.updateRaisesTheContentVersionUnlessOnlyTheHintChanges` checks this.

</details>

### Drill 7 — what happens when you delete something players used?

What does `DELETE` do to a chapter with player progress, and to a shop offer that was bought?

<details><summary>Model answer</summary>

A chapter or lesson that any player has progress in is archived instead of deleted: status `ARCHIVED`, position `NULL` so the place can be reused, and the slug kept. Nobody loses progress (§19.2). A bought shop offer is deactivated (`active = false`), so the purchase history still points at it and nobody can buy it again (§11.3). Otherwise `DELETE` really deletes. Both cases answer 204, because from the admin's view the resource is gone from use. `ShopIT.aBoughtDeskItemAppearsInTheInventory` checks the offer case; the chapter case has no test yet, because nothing writes `lesson_progress` before tier 5. This matches `docs/prep/qa.md` Q6.

</details>

### Drill 8 — what does an error look like?

Describe the body of a 400 and of a 500.

<details><summary>Model answer</summary>

Both are RFC 9457 problem details with `Content-Type: application/problem+json`: `type`, `title`, `status`, `detail`, `instance` and our own `code`. A 400 has `code: VALIDATION_FAILED`, a `detail` like "2 fields are invalid." and `errors`, one `{field, message}` per bad field, for example `{"field": "slug", "message": "Use lower-case letters and digits separated by single hyphens."}`. A 500 has `code: INTERNAL_ERROR`, the detail "Something went wrong." and a `requestId`, never the exception message or a stack trace. The same `requestId` is in the `X-Request-Id` header and in the log. This matches `docs/prep/qa.md` Q5.

</details>

## 5. Sign-off

Filled in by the author after the drill session.

- **Date:** &lt;YYYY-MM-DD&gt;
- **Right first time:** Drill &lt;n&gt;, …
- **Repeated:** Drill &lt;n&gt;, … (what was missing the first time)
- **Summary in my own words (two sentences):** &lt;…&gt;
