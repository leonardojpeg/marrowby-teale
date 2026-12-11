# MVP-data-model — entities, the two inheritance families, relationships and the schema

- **Feature task:** presentation slice tier 1, branch `feat/backend-core`, merged in `957f08e`; `tasks.md` P2-01, P3-01, P4-06 (catalogue and owned items), P5-01 (shop tables)
- **Design sections:** §4.3, §4.4, §4.5, §4.6, §4.7, §3.3
- **Decisions:** D18, D22, D32, D54, D78
- **Status:** walkthrough written

## 1. What the code does

The schema is written by Flyway (`src/main/resources/db/migration`), and the entities map onto it. Hibernate only validates the mapping (`ddl-auto: validate`). The migrations, in the order they run:

1. **`V1__accounts.sql`: `users`, `player_profiles`.**
   - `account.User` is one entity with a `Role` field (`PLAYER` or `ADMIN`, `CHECK (role IN ('PLAYER', 'ADMIN'))`). It has unique `email` and unique `username_key`, the lower-cased username (D78). It is built only through `User.registeredPlayer(...)` or `User.admin(...)`.
   - `player.PlayerProfile` holds the game state. Its primary key is also its foreign key to `users`: `@Id @Column(name = "user_id")` plus `@MapsId @OneToOne(fetch = FetchType.LAZY, optional = false)`. Deleting a user cascades to the profile (`ON DELETE CASCADE`).
   - `Wallet` (Story Points and the three materials) and `Reputation` (three departments) are `@Embeddable` classes, `@Embedded` in the profile, so they are columns of `player_profiles`. Each balance has `CHECK (... >= 0)`.
2. **`V2__content.sql`: `chapters`, `lessons`, `challenges` and six list tables.**
   - `content.Chapter` (unique `slug`, unique nullable `position`) and `content.Lesson` (`@ManyToOne(fetch = FetchType.LAZY, optional = false)` to `Chapter`; unique `slug`; unique (`chapter_id`, `position`)).
   - `content.Challenge` is abstract with `@Inheritance(strategy = InheritanceType.SINGLE_TABLE)` and `@DiscriminatorColumn(name = "type")`. Its six subclasses each have a `@DiscriminatorValue`: `MultipleChoiceChallenge`, `PredictOutputChallenge`, `SpotTheBugChallenge`, `FillInTheBlankChallenge`, `OrderLinesChallenge`, `WorkplaceScenarioChallenge`. All six live in the one `challenges` table. The subclass columns `code`, `expected_output`, `buggy_line` and `code_template` are nullable. Per-type `CHECK` constraints stand in for the `NOT NULL`s a subclass table would have, for example `ck_challenges_predict_output CHECK (type <> 'PREDICT_OUTPUT' OR (code IS NOT NULL AND expected_output IS NOT NULL))` and `ck_challenges_scenario_difficulty CHECK (type <> 'WORKPLACE_SCENARIO' OR difficulty = 1)`.
   - The list-shaped content is `@ElementCollection` with `@CollectionTable` and `@OrderColumn(name = "position")`: options (`ChoiceOption`), fix options (`ChoiceOption`), accepted answers (`String`), lines (`CodeLine`), accepted orders (`String`) and scenario options (`ScenarioOption`). Each table is keyed (`challenge_id`, `position`) with `ON DELETE CASCADE`.
3. **`V3__learning.sql`: `lesson_progress`.** `learning.LessonProgress` points at `PlayerProfile` and `Lesson` and is unique per (`player_id`, `lesson_id`). It has a `Mastery` enum. No route writes it yet; it is the reason a chapter or lesson with player progress is archived instead of deleted.
4. **`V4__rewards.sql`: `rewards`, `badges`, `titles`, `desk_items`, `owned_desk_items`.**
   - `reward.Reward` is abstract with `@Inheritance(strategy = InheritanceType.JOINED)`. `Badge`, `Title` and `DeskItem` each have their own table keyed by `reward_id` (`@PrimaryKeyJoinColumn(name = "reward_id")`). `badges.rarity` and `desk_items.slot` are `NOT NULL`. `Title` has no columns of its own.
   - `reward.OwnedDeskItem` is one item a player owns, with its own `enhancementLevel` (0–15). It points at `PlayerProfile` (`owner`) and at `DeskItem`. Duplicates are allowed (D54). The unique key (`owner_id`, `equipped_slot`) allows one equipped item per slot, because MySQL allows many `NULL`s in a unique key.
   - The migration ends by adding the foreign key `player_profiles.equipped_title_id → titles(reward_id)`.
5. **`V5__economy.sql`: `shop_offers`, `purchases`.** `economy.ShopOffer` sells either a `Material` or one `DeskItem` (`CHECK ((kind = 'MATERIAL') = (material IS NOT NULL))`, `CHECK price > 0`). `economy.Purchase` points at `PlayerProfile` and `ShopOffer` and is kept as history (D32).

That makes 19 tables plus Flyway's `flyway_schema_history`.

**Every relationship on `main`.** Each is declared once, on the side that holds the foreign key, and is lazy. No entity has a `@OneToMany` collection.

| From → To | Mapping | How the other direction is read |
|---|---|---|
| `PlayerProfile → User` | `@MapsId @OneToOne(LAZY)`, shared key | `PlayerProfileRepository.findById(userId)` |
| `PlayerProfile → Title` (`equippedTitle`) | `@ManyToOne(LAZY)`, nullable | not needed |
| `Lesson → Chapter` | `@ManyToOne(LAZY)`, required | `LessonRepository.findByChapterIdOrderByPosition` |
| `Challenge → Lesson` | `@ManyToOne(LAZY)`, nullable | `ChallengeRepository.findByLessonIdOrderByPosition` |
| `LessonProgress → PlayerProfile`, `→ Lesson` | `@ManyToOne(LAZY)` | `LessonProgressRepository.existsByLessonIdIn` |
| `OwnedDeskItem → PlayerProfile`, `→ DeskItem` | `@ManyToOne(LAZY)` | `OwnedDeskItemRepository.findByOwnerIdAndDestroyedAtIsNullOrderById` |
| `ShopOffer → DeskItem` | `@ManyToOne(LAZY)`, nullable | not needed |
| `Purchase → PlayerProfile`, `→ ShopOffer` | `@ManyToOne(LAZY)` | `PurchaseRepository.findByPlayerIdOrderByCreatedAtDescIdDesc` |

**Entity style.** Lombok `@Getter` and `@NoArgsConstructor(access = AccessLevel.PROTECTED)`, never `@Data`. Keys are `GenerationType.IDENTITY` (`BIGINT AUTO_INCREMENT`). Enums are stored by name (`@Enumerated(EnumType.STRING)`). There are no general setters: state changes go through methods that say what they do, such as `Chapter.archive()`, `OwnedDeskItem.equip()`, `ShopOffer.setActive(...)` and `Challenge.bumpContentVersion()`.

**Simplified in the MVP:** the schema covers only the tables of view A to D that the slice needs. Runs, attempts, milestones, player badges and titles, story beats, the audit log and the community tables are Future Work (slice notes tier 1; tier 5 adds runs in `V6`).

## 2. Why it is done this way

| Choice | Design section and decisions | Alternative rejected, and why |
|---|---|---|
| `Challenge` uses `SINGLE_TABLE` | §4.3 | `JOINED`: loading one lesson's challenges would join seven tables for a few columns. `TABLE_PER_CLASS`: a foreign key cannot point at six tables, polymorphic queries become `UNION ALL`, and it cannot use `IDENTITY` keys |
| Per-type `CHECK` constraints and `ContentValidator` pay for the nullable subclass columns | §4.3, §4.6 | Leaving the columns unchecked: a predict-the-output row without an expected output could be stored |
| `Reward` uses `JOINED` | §4.3, D18 | `SINGLE_TABLE`: `owned_desk_items` and `shop_offers` could only point at `rewards`, so the database could not stop a badge being owned as a desk item, and `slot` could not be `NOT NULL` |
| One `User` with a `role`, plus a separate `PlayerProfile` | §4.3, D22 | `User → Player / Admin` subclasses: an admin can change a user's role, and JPA cannot change the class of a stored row |
| `PlayerProfile` shares the user's key with `@MapsId` | §4.4 | Its own id plus a `user_id` column: two keys for one player, and a profile could exist twice |
| Every association one-way, on the foreign-key side, lazy | §4.4, §3.3 | `@OneToMany` lists: two places to keep in sync, and a player's history could be loaded by accident |
| Wallet and reputation embedded in the profile row | §4.4, §4.6 | Separate tables: one row lock on `player_profiles` would no longer guard every balance |
| Options and lines as `@ElementCollection` with `@OrderColumn` | §4.4 | Entities with their own ids: they have no life outside their challenge, and their order is part of the content |
| Entities are not `sealed` (the request records are) | §4.3 | `sealed` entity classes: Hibernate subclasses entities to make lazy proxies |
| `username_key` column for "unique regardless of case" | §4.5, D78 | Relying on the column collation: an invisible rule that changes with the database settings |
| `position` set to `NULL` when a chapter or lesson is archived | §4.5 | Keeping the position: the unique index would block a new chapter or lesson from taking the place |
| Many owned copies of one desk item, one equipped per slot | §4.5, D54 | One row per catalogue item: a player could not own two keyboards at different levels |

## 3. What breaks if it changes

| Fragile point | What breaks | Test that catches it |
|---|---|---|
| A mapped column that a migration does not create (or the other way round, a `NOT NULL` column the entity never writes) | `validate` stops the start, or the first insert fails | Every `*IT`, for example `AccountMappingIT.userAndProfileRoundTrip` |
| `@OrderColumn(name = "position")` removed from a list | Hibernate stops writing `position`, which is `NOT NULL`, so saving a challenge with options fails, starting with the seed at start-up | `SeedingIT.allApprovedContentIsSeeded` and every other `*IT` |
| A `CHECK` constraint in V2 | The database no longer stops a broken row written outside the services | `ContentValidatorTest` still covers the service rule; nothing covers a direct SQL write |
| The balance check in `WalletService.debitStoryPoints` | `Wallet.addStoryPoints` refuses the negative balance with an `IllegalStateException`, so a 500 instead of a 409 | `ShopIT.tooExpensiveIs409AndChangesNothing` |
| `@MapsId` on `PlayerProfile.user` | The profile no longer shares the user's id, so `findById(userId)` finds nothing | `AccountMappingIT.userAndProfileRoundTrip`, `AuthFlowIT.registerLoginAndReadMe` |
| `Hibernate.unproxy` in `GraderRegistry` or `ContentAssembler.toAdminView` | A lazy proxy of the abstract `Challenge` matches no subclass, so grading or the admin view fails | No test loads a challenge through a lazy association yet (tier 5 does) |
| Deleting lessons before their chapter in `ChapterAdminService.delete` | `lessons.chapter_id` has no `ON DELETE CASCADE`, so the database refuses to delete a chapter that still has lessons | `AdminContentCrudIT.deletingAChapterRemovesItsLessonsAndChallenges` |

## 4. Explain-it drills

Answer each drill from memory, out loud or in writing, before opening its model answer.

### Drill 1 — explain this code out loud

```java
// src/main/java/com/marrowbyteale/content/Challenge.java
@Entity
@Table(name = "challenges")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type", discriminatorType = DiscriminatorType.STRING, length = 24)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class Challenge {
```

```sql
-- src/main/resources/db/migration/V2__content.sql
    CONSTRAINT ck_challenges_predict_output CHECK (type <> 'PREDICT_OUTPUT'
                                                   OR (code IS NOT NULL AND expected_output IS NOT NULL)),
```

<details><summary>Model answer</summary>

`Challenge` is an abstract entity: there is no "plain" challenge, only the six types. `SINGLE_TABLE` puts every type in the one `challenges` table. The `type` column tells Hibernate which subclass a row is; each subclass names its value with `@DiscriminatorValue("PREDICT_OUTPUT")` and so on. When the code asks for "this lesson's challenges in order" it is one query on one table, and Hibernate returns the right subclass for each row. The cost is that columns only one type uses, like `expected_output`, must be nullable. The `CHECK` in V2 gives that rule back in the database: if the row is a predict-the-output challenge, `code` and `expected_output` must be filled. MySQL enforces `CHECK` from 8.0.16. `@Getter` and the protected no-args constructor are the Lombok style for entities: JPA needs the constructor, but other code must use the real constructors. §4.3.

</details>

### Drill 2 — explain this code out loud

```java
// src/main/java/com/marrowbyteale/player/PlayerProfile.java
    @Id
    @Column(name = "user_id")
    private Long id;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;
```

<details><summary>Model answer</summary>

The profile has no id of its own. `@MapsId` says "take my primary key from the `user` association", so the `user_id` column is both the primary key of `player_profiles` and the foreign key to `users`. A profile cannot exist without its user, and there can be at most one per user. To find a player's profile you call `findById(userId)`. The association is lazy and points from the profile to the user only, so the login and token code, which loads `User`, never loads game state. An admin who never played simply has no profile row, which is why `GET /api/me` returns `player: null` for admins. §4.3, §4.4.

</details>

### Drill 3 — write it from memory

Write the mapping of `Reward` and `DeskItem`: the parent's inheritance annotations, its shared fields, and the subclass's table and key.

<details><summary>Model answer</summary>

```java
@Entity
@Table(name = "rewards")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "type", discriminatorType = DiscriminatorType.STRING, length = 16)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class Reward {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 40)
    private String code;
    @Column(nullable = false, length = 60)
    private String name;
    @Column(length = 300)
    private String description;
}

@Entity
@Table(name = "desk_items")
@DiscriminatorValue("DESK_ITEM")
@PrimaryKeyJoinColumn(name = "reward_id")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DeskItem extends Reward {
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 16)
    private DeskSlot slot;
    @Column(name = "sprite_key", nullable = false, length = 60)
    private String spriteKey;
}
```

The constructors are left out. The points that must be in it: `JOINED` on the abstract parent; the subclass has its own table whose key `reward_id` is also the foreign key to `rewards`; `slot` can be `NOT NULL` because only desk items have that table. Loading a `DeskItem` joins `rewards` and `desk_items` on the key.

</details>

### Drill 4 — why `JOINED` for rewards but `SINGLE_TABLE` for challenges?

An instructor asks why the two families use different strategies.

<details><summary>Model answer</summary>

They are read differently (§4.3). Challenges are nearly always read without caring about the type ("this lesson's challenges in order"), so one table without joins is fastest, and every foreign key to "a challenge" points at one table. Rewards are a small catalogue that is mostly read by its real type. With `JOINED`, `owned_desk_items.desk_item_id` and `shop_offers.desk_item_id` point at `desk_items` itself, so the database guarantees an owned desk item really is a desk item, and `badges.rarity` and `desk_items.slot` can be `NOT NULL`. The join costs nothing for a catalogue this small. This matches `docs/prep/qa.md` Q8 to Q11.

</details>

### Drill 5 — what happens if …

What happens if someone inserts a row into `challenges` with SQL, with `type = 'PREDICT_OUTPUT'` and no `expected_output`?

<details><summary>Model answer</summary>

MySQL refuses the insert, because `ck_challenges_predict_output` fails. Through the API the request would not get that far: Bean Validation on `ChallengeRequest.PredictOutput` requires `expectedOutput` (`@NotEmpty`), and the record type is chosen by the JSON `type`, so a 400 comes first. The constraint is the backstop for any code path or script that skips the services (§4.6). The same holds for a workplace scenario with difficulty 2: `ContentValidator` answers 400, and `ck_challenges_scenario_difficulty` stops a direct write.

</details>

### Drill 6 — why no `Player` and `Admin` subclasses?

Why is there one `User` entity with a role instead of an inheritance tree?

<details><summary>Model answer</summary>

Requirement 13.1 lets an admin change a user's role, and JPA cannot change the class of a stored entity. With subclasses, promoting a player would mean deleting and recreating the row under a new id. So there is one `User` with `role` (§4.3, D22), and the game state lives in a separate `PlayerProfile` that shares the user's id through `@MapsId`. A promoted player keeps the profile; it is hidden from public pages (D82). This matches `docs/prep/qa.md` Q12.

</details>

### Drill 7 — bidirectional relationships

Do you have any bidirectional relationships? How do you get a chapter's lessons?

<details><summary>Model answer</summary>

No. Every association is declared once, on the side that holds the foreign key, as a lazy `@ManyToOne` or `@OneToOne` (§4.4). `Chapter` has no list of lessons. To get them, the service asks the repository: `LessonRepository.findByChapterIdOrderByPosition(chapterId)`, a derived query that Spring Data writes from the method name. That keeps each foreign key owned in one place, avoids the rubric's "unneeded bidirectional relationships", and avoids loading big collections by accident. Compositions are the exception that is meant to be loaded with its parent: the embedded wallet and reputation, and the element collections of a challenge (`docs/prep/qa.md` Q13 and Q14).

</details>

### Drill 8 — what happens if …

What happens if an admin deletes a chapter that still has lessons and challenges, and no player has progress in it?

<details><summary>Model answer</summary>

`ChapterAdminService.delete` first checks `progress.existsByLessonIdIn(lessonIds)`. With no progress it deletes each lesson's challenges (their option and line rows go with them through `ON DELETE CASCADE`), then the lessons, then the chapter, in one transaction, and the controller answers 204. The order matters because `lessons.chapter_id` and `challenges.lesson_id` have no cascade: the database would refuse to delete a parent that still has children. If a player had progress, the chapter would be archived instead (status `ARCHIVED`, position `NULL`), so nobody loses progress. `AdminContentCrudIT.deletingAChapterRemovesItsLessonsAndChallenges` checks the delete path.

</details>

## 5. Sign-off

Filled in by the author after the drill session.

- **Date:** &lt;YYYY-MM-DD&gt;
- **Right first time:** Drill &lt;n&gt;, …
- **Repeated:** Drill &lt;n&gt;, … (what was missing the first time)
- **Summary in my own words (two sentences):** &lt;…&gt;
