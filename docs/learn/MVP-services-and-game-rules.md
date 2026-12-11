# MVP-services-and-game-rules — where the logic lives, and the game rules on `main`

- **Feature task:** presentation slice tier 1 (`feat/backend-core`, merged in `957f08e`) and tier 2 (`feat/bruno-and-tests`, merged in `09cf7ae`); `tasks.md` P2-05, P3-08, P4-01, P4-08 (read part), P5-01, P5-02 (odds part), P5-07, P7-05 to P7-07
- **Design sections:** §3.2, §3.3, §4.6, §9.4, §10.1, §10.2, §10.7, §11.3, §12.1, §14.5, §22.2, §24.1
- **Decisions:** D15, D16, D20, D36, D38, D50, D53, D54, D57, D77, D82, D116, D134, D181
- **Status:** walkthrough written

## 1. What the code does

**Layers.** Each feature package (`account`, `player`, `content`, `learning`, `progression`, `reward`, `economy`, `alchemy`, `admin`) has the same inner layers. A controller only translates HTTP. A `*Service` holds the rules and the transaction (`@Transactional`, `readOnly = true` for reads). A `*Repository` is a Spring Data JPA interface. Pure rule classes hold plain logic that needs no Spring context to test: they take plain values and return plain values. `LevelCurve` and `XpCalculator` are static utility classes; `OddsCalculator` and the graders are `@Component` beans only so they can be injected. Shared pieces sit in `common`: `GameClock`, `RandomSource`, the error types and the validators.

**Services on `main`, and the rules each one owns:**

1. `RegistrationService.register`:
   - normalises the email (trimmed, lower case) and checks `existsByEmail` and `existsByUsernameKey`, giving 409 `EMAIL_TAKEN` or `USERNAME_TAKEN`. If a parallel request wins between the check and the insert, `saveAndFlush` hits the unique index and the `DataIntegrityViolationException` is mapped to the same two codes;
   - creates a `PLAYER` and a `PlayerProfile` with 16 random subject-key bytes, level 1, daily goal `REGULAR`, onboarding step `PLACEMENT` and `marrowbyteale.economy.registration-story-points` (100) Story Points;
   - gives the `STARTER_KEYBOARD` as an equipped `+0` `OwnedDeskItem` (D53).
2. `LoginService.login` and `AccountService.me` / `session`: see `MVP-security`. `GET /api/me` returns `player: null` for an admin, who has no profile.
3. `PublicProfileService.profile`: a name that does not match the username pattern, an unknown name, an admin (D82) or an opted-out player all give the same 404. Otherwise it returns the username, the sprite, `"Lv " + level`, the title line from `LevelCurve.titleFor(level)`, and the enhancement record (`null` before the first success).
4. `ShopService` (§11.3):
   - `activeOffers` lists the active offers by position;
   - `purchase` first locks the player's profile (`PlayerProfileRepository.findByIdForUpdate`, `PESSIMISTIC_WRITE`, so `SELECT … FOR UPDATE`). Then it loads the offer, which must be active or it is a 404, and refuses a desk-item quantity other than 1 (400). It computes `Math.multiplyExact(price, quantity)`, debits through `WalletService`, then either credits the material (`quantity × offer.quantity`) or saves a new `+0` `OwnedDeskItem` with source `SHOP`, and saves a `Purchase`. All of it is one transaction;
   - `history` and `findPurchase` read only the caller's rows (`findByIdAndPlayerId`).
5. `WalletService` is the only code that changes balances. `debitStoryPoints` checks the balance first and throws 409 `INSUFFICIENT_STORY_POINTS` with the price and the balance; nothing has changed at that point. `Wallet.addStoryPoints` and the other add methods refuse a negative result, and the `CHECK (... >= 0)` columns are the last line.
6. `InventoryService.inventory`: the wallet and every owned item that is not destroyed, each with its `GlowTier`.
7. Admin services: `ChapterAdminService`, `LessonAdminService`, `ChallengeAdminService` and `ShopOfferAdminService`. They run the uniqueness checks, the delete-or-archive rule and the `contentVersion` rule (see `MVP-rest-and-validation`).

**Pure rule classes** (unit tested with tables of inputs, §24.1, D57):

- **`LevelCurve`** (§10.2, D16): 35 levels. Going from level n to n + 1 costs `(n + 9)²` XP, so level 2 is at 100 XP, level 3 at 221 and level 35 at 27 149. `levelFor(totalXp)` is a binary search over the thresholds. `titleFor(level)` gives a title per band of five levels: Intern, Junior Developer, Developer, Senior Developer, Tech Lead, Staff Engineer, Principal Engineer.
- **`XpCalculator`** (§10.1, D15, D20, D181):
  - `forCorrectAnswer` gives a base of 10, 20 or 30 by difficulty, ×1.5 on the first try when neither the hint nor the mentor was used, and ×0.25 at the reduced rate (a replay, or the repeat rule);
  - `forScenario` pays a workplace scenario choice by its tier: `BEST` 10, `GOOD` 7, `POOR` 3;
  - `quarter(xp)` is `Math.max(1, (xp + 2) / 4)`: rounded half up, at least 1, never stacked.
- **`OddsCalculator`** (§12.1, D36, D38): `chanceBasisPoints(target, failstacks, luckyCommit)` is `min(9900, base × (100 + 5 × min(failstacks, 20) + 50 × lucky) / 100)` in `long` arithmetic, in basis points (1/100 of a percent). The base chances come from the 15-row table in `application.yml`, bound to `AlchemyProperties` and checked at start (D50: configuration, not admin-editable): 9500 at +1 down to 300 at +15. `FailureBand.forTarget` fixes what a failure does: `KEPT` for +1 to +3, `RESET` to +0 for +4 to +9, `DESTROYED` for +10 to +15.
- **`GlowTier.forLevel`** (§10.7, D116): `NONE` below +7, then `TIER_1` from +7, `TIER_2` from +10, `TIER_3` from +13 and `TIER_4` at +15.
- **The graders** (§9.4, P3-08). `AnswerGrader<T extends Challenge>` has one Spring bean per gradable type, and `GraderRegistry` finds the right one by the challenge's class after `Hibernate.unproxy`. No grader compiles or runs code:
  - `MultipleChoiceGrader`: the chosen option is the one marked correct;
  - `PredictOutputGrader`: exact text after line endings become `\n` and `strip()`;
  - `FillInTheBlankGrader`: the stripped text equals an accepted answer, case-sensitively;
  - `SpotTheBugGrader`: both the line and the fix must be right (D134);
  - `OrderLinesGrader`: the keys must be exactly the challenge's keys, then their texts must equal the canonical order or an accepted alternative.
  A workplace scenario has no grader (`isGradable()` is `false`). An answer of the wrong shape is 400 `ANSWER_SHAPE_MISMATCH`.
- **`ContentValidator`**: the content rules (see `MVP-rest-and-validation`).

**What is not on `main` yet.** No route calls the graders, `XpCalculator` or `OddsCalculator` yet. Lesson runs, server-side grading of answers, XP and level updates, streaks, mastery, drops and the enhancement roll itself (`EnhancementService` in the design, §12.2) are tier 5 on branch `feat/gameplay-pages`, or Future Work. Before the talk, check the tier 5 section of `docs/presentation-slice-notes.md` and answer `docs/prep/qa.md` Q30 to Q33 in the version that matches the build.

## 2. Why it is done this way

| Choice | Design section and decisions | Alternative rejected, and why |
|---|---|---|
| Rules and transactions in services; controllers only translate HTTP | §3.2 | Logic in controllers or entities: the rubric's "logic in services" row would fail, and rules could not be reused by the seeder |
| Pure rule classes whose logic needs no Spring context (`LevelCurve`, `XpCalculator`, `OddsCalculator`, the graders) | §3.2, §24.1, D57 | Rules inside services with repositories: every test would need a Spring context and a database |
| Graders as beans in `learning.grading`, not methods on the entities | §4.3 | `challenge.isCorrect(answer)`: grading logic inside JPA entities, against the rubric's "logic in services", and graders could not be unit tested without JPA |
| Order-the-lines compares texts, not keys | §9.4 | Comparing keys: two identical `}` lines swapped would count as wrong |
| Lock the player's profile row first in every money-moving transaction | §3.3, §4.6 | No lock: two parallel purchases could both pass the balance check and spend the same Story Points twice |
| `WalletService` is the only writer of balances, check then debit | §4.6 | Debiting in each service: one forgotten check and a balance goes negative |
| Too few Story Points is a 409 that changes nothing | §11.3, §23 | Relying on the `Wallet` guard alone: it throws an `IllegalStateException`, so the player would get a 500 instead of a clear 409 |
| Chances in integer basis points | §12.1, §22.2 | `double` percentages: rounding could make the chance shown differ from the chance used |
| The alchemy table is configuration, validated at start | §21.1, D50 | Admin-editable, or not validated: a typo could start the app with wrong odds |
| XP base 10/20/30, ×1.5 first try, ×0.25 reduced rate with a minimum of 1 | §10.1, D15 | Plain multiplication: a replayed `POOR` choice would earn 0 and stop counting for the streak |
| Every scenario choice pays by tier and scenarios are difficulty 1 | §10.1, D20, D181 | One right answer: scenarios are workplace judgement, where no choice is simply wrong |
| A public profile hides admins and opted-out players behind the same 404 | §14.5, D82 | A 403 for hidden players: it would confirm the account exists |
| A bought offer is deactivated, never deleted; there is no sell route | §11.3, D77 | Deleting it: purchase history would point at nothing |
| Many copies of one desk item, each with its own level | D54 | One row per catalogue item: a player could not risk one keyboard while keeping another |

## 3. What breaks if it changes

| Fragile point | What breaks | Test that catches it |
|---|---|---|
| `findByIdForUpdate` in `ShopService.purchase`, taken first | Two parallel purchases both succeed and spend the same Story Points | `ShopIT.parallelPurchasesNeverSpendTheSameStoryPointsTwice` (expects one 201 and one 409) |
| The balance check in `WalletService.debitStoryPoints` | The `Wallet` refuses the negative balance with an `IllegalStateException`: a 500 instead of a 409 | `ShopIT.tooExpensiveIs409AndChangesNothing` |
| The desk-item quantity rule in `ShopService` | One purchase could create several items at the price of one each | `ShopIT.aBoughtDeskItemAppearsInTheInventory` (quantity 2 gives 400) |
| `(n + 9) * (n + 9)` in `LevelCurve.costToNext` | Every threshold and title moves | `LevelCurveTest.thresholdsFollowTheCurve`, `LevelCurveTest.everyLevelCostsMoreThanTheOneBefore` |
| `Math.max(1, (xp + 2) / 4)` in `XpCalculator.quarter` | Replays pay 0 or round the wrong way | `XpCalculatorTest.quarterRoundsHalfUpWithAMinimumOfOne` |
| The expression in `OddsCalculator.chanceBasisPoints` | Every chance changes, or rises above 99% | `OddsCalculatorTest.chanceFollowsTheIntegerExpression`, `OddsCalculatorTest.theChanceNeverExceedsNinetyNinePercent` |
| The checks in the `AlchemyProperties` constructor | A broken table starts | `OddsCalculatorTest.aBrokenTableStopsTheStart` |
| Text comparison in `OrderLinesGrader` | Identical lines swapped count as wrong | `OrderLinesGraderTest.identicalLinesAreInterchangeable` |
| "Both parts" in `SpotTheBugGrader` | The right line with the wrong fix counts as right | `SpotTheBugGraderTest.bothTheLineAndTheFixMustBeRight` |
| Any grader, against the real content | A seed challenge could no longer be answered correctly | `SeedContentTest.everySeedChallengeAcceptsItsAnswerAndRefusesAWrongOne` (all 120 gradable challenges) |
| The level steps in `GlowTier.forLevel` | Items glow at the wrong level | `GlowTierTest.tiersStartAtSevenTenThirteenAndFifteen` |
| The role filter in `PublicProfileService` | Admin profiles become public | No test yet; `AuthFlowIT.publicProfileIsOpenAndUnknownNamesAre404` only covers unknown names |

## 4. Explain-it drills

Answer each drill from memory, out loud or in writing, before opening its model answer.

### Drill 1 — explain this code out loud

```java
// src/main/java/com/marrowbyteale/economy/ShopService.java
    @Transactional
    public PurchaseResponse purchase(long playerId, PurchaseRequest request) {
        PlayerProfile profile = profiles.findByIdForUpdate(playerId)
                .orElseThrow(() -> new NotFoundException("No player profile."));
        ShopOffer offer = offers.findById(request.offerId())
                .filter(ShopOffer::isActive)
                .orElseThrow(() -> new NotFoundException("No such offer."));
        int quantity = request.quantity();
        if (offer.getKind() == OfferKind.DESK_ITEM && quantity != 1) {
            throw new MarrowbyTealeException(ProblemCode.VALIDATION_FAILED, "1 field is invalid.",
                    List.of(new FieldProblem("quantity", "A desk item is bought one at a time.")));
        }
        long total = Math.multiplyExact(offer.getPrice(), quantity);
        walletService.debitStoryPoints(profile, total);
```

<details><summary>Model answer</summary>

The whole purchase is one transaction. Its first statement locks the caller's profile row with `SELECT … FOR UPDATE`, before any other read. A second purchase by the same player, from another tab, waits at that line until the first one commits, and then sees the reduced balance (§3.3, §4.6). The player id comes from the token, so nobody can buy for someone else. An unknown or inactive offer is a 404. A desk item can only be bought one at a time; that rule needs the offer, so it lives here and not in the request record. `Math.multiplyExact` throws instead of overflowing. `debitStoryPoints` checks the balance and throws 409 `INSUFFICIENT_STORY_POINTS` before anything has changed; otherwise it debits. The rest of the method credits the material or creates the item and saves the `Purchase`.

</details>

### Drill 2 — explain this code out loud

```java
// src/main/java/com/marrowbyteale/alchemy/OddsCalculator.java
        long base = table.forTarget(targetLevel).baseChanceBasisPoints();
        long percent = 100L + 5L * Math.min(failstacks, MAX_COUNTED_FAILSTACKS) + (luckyCommit ? 50L : 0L);
        return (int) Math.min(MAX_CHANCE_BASIS_POINTS, base * percent / 100);
```

<details><summary>Model answer</summary>

`base` is the chance of reaching the target level from the configured table, in basis points: 10 000 is 100%, so 2000 is 20%. `percent` is how much of the base you get. You always get 100%, each failstack adds 5% of the base up to 20 stacks, and a Lucky Commit adds 50% of the base. The result is `base × percent / 100`, capped at 9900, which is 99%, so nothing is ever certain. Everything is `long` integer arithmetic with truncating division, so the chance the page shows is exactly the chance the server uses, with no floating-point rounding (§12.1). Example from the test: +12 with 3 failstacks is 1100 × 115 / 100 = 1265, so 12.65%.

</details>

### Drill 3 — write it from memory

Write `XpCalculator.forCorrectAnswer` and `XpCalculator.quarter`.

<details><summary>Model answer</summary>

```java
public static int forCorrectAnswer(int difficulty, boolean firstTry, boolean hintUsed, boolean mentorUsed,
        boolean reducedRate) {
    int base = base(difficulty);
    int xp = firstTry && !hintUsed && !mentorUsed ? base * 3 / 2 : base;
    return reducedRate ? quarter(xp) : xp;
}

public static int quarter(int xp) {
    return Math.max(1, (xp + 2) / 4);
}
```

`base(difficulty)` is `10 * difficulty` and refuses anything outside 1–3. The points that must be in it: the first-try bonus is lost when the hint or the mentor was used; the reduced rate is applied once, after the bonus, and never stacked; `(xp + 2) / 4` is the integer form of "× 0.25, rounded half up"; the minimum of 1 keeps every correct answer worth something (§10.1).

</details>

### Drill 4 — compute it by hand

Give the XP of these five answers, then one enhancement chance:

1. difficulty 2, first try, no hint;
2. difficulty 3, first try, hint used;
3. difficulty 1, second try;
4. difficulty 3, first try, no hint, in a replay;
5. a workplace scenario, `GOOD` option, then the same choice in a replay.

Then: the chance of +10 with 4 failstacks and a Lucky Commit.

<details><summary>Model answer</summary>

1. 20 × 1.5 = **30**.
2. The hint removes the bonus: **30**.
3. No bonus: **10**.
4. 30 × 1.5 = 45, then a quarter: (45 + 2) / 4 = **11**.
5. `GOOD` pays **7**; in a replay (7 + 2) / 4 = **2**.

The +10 base is 2000. Percent = 100 + 5 × 4 + 50 = 170. 2000 × 170 / 100 = **3400** basis points, so 34%. All of these rows are in `XpCalculatorTest` and `OddsCalculatorTest` or follow from them.

</details>

### Drill 5 — what happens if …

What happens if a player with 100 Story Points clicks "buy" on a 60-point Lucky Commit in two tabs at the same moment?

<details><summary>Model answer</summary>

Both requests enter `ShopService.purchase`, and both ask for the profile row with `SELECT … FOR UPDATE`. MySQL gives the lock to one of them; the other waits. The first sees 100, debits 60, credits one Lucky Commit, saves the purchase and commits: 201. Then the second gets the lock and reads the row again, now with 40 Story Points. `debitStoryPoints` throws 409 `INSUFFICIENT_STORY_POINTS`, and its transaction rolls back with nothing written. The end state is 40 Story Points and 1 Lucky Commit. `ShopIT.parallelPurchasesNeverSpendTheSameStoryPointsTwice` runs exactly this with two threads and expects one 201 and one 409.

</details>

### Drill 6 — where is the business logic?

An instructor asks: where is the business logic, and how do you test it?

<details><summary>Model answer</summary>

In services, never in controllers or entities. A service method is one player action and one transaction, for example `ShopService.purchase`. The pure rules, the level curve, the XP calculator, the alchemy odds and the answer graders, are plain logic that needs no Spring context (`OddsCalculator` and the graders are `@Component` beans only so they can be injected, and their tests build them with `new`), so they have fast unit tests with tables of inputs and expected results (`@ParameterizedTest` with `@CsvSource`). The services are tested through the real API against MySQL in the `*IT` tests. This matches `docs/prep/qa.md` Q21 and Q22.

</details>

### Drill 7 — why compare texts in order-the-lines?

Why does `OrderLinesGrader` turn the keys into texts before comparing, instead of comparing keys?

<details><summary>Model answer</summary>

A Java snippet often has identical lines, such as two closing braces. Each line has its own random key, so two orders that read exactly the same could differ in keys. Comparing texts makes identical lines interchangeable: if the player swaps the two `}` lines, the program reads the same, and the answer is right (§9.4). The keys are still checked first: the answer must contain exactly the challenge's keys, each once, or it is 400 `ANSWER_SHAPE_MISMATCH`. The client orders keys, never indexes, so the right order cannot be read from the request. `OrderLinesGraderTest.identicalLinesAreInterchangeable` checks it.

</details>

### Drill 8 — can I see the roll?

An instructor asks to see the server decide an enhancement roll. What is on `main`, and what do you say?

<details><summary>Model answer</summary>

On `main` the odds are real and tested: `OddsCalculator`, the validated table in `AlchemyProperties` and `FailureBand`, plus the demo alchemist's materials and enhanced items. The roll itself, which locks the profile, spends the materials, rolls with `SecureRandom` and saves the result in one transaction, is tier 5 on `feat/gameplay-pages`. If tier 5 has not merged, say that the roll you can see is the approved prototype, which decides in the browser, and that in the product the server decides it, which is on the Future Work list (`docs/prep/qa.md`, the note before Q30). Then explain the design: the outcome is decided and stored before the animation plays (§13.2), so reloading cannot change it.

</details>

## 5. Sign-off

Filled in by the author after the drill session.

- **Date:** &lt;YYYY-MM-DD&gt;
- **Right first time:** Drill &lt;n&gt;, …
- **Repeated:** Drill &lt;n&gt;, … (what was missing the first time)
- **Summary in my own words (two sentences):** &lt;…&gt;
