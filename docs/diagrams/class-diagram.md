# Class diagram

The UML class diagram of Marrowby & Teale, copied unchanged from [design §4.2](../../.kiro/specs/marrowby-teale/design.md#42-class-diagram), with the reading notes of §4.1, the inheritance justification of §4.3 and the relationship rule of §4.4. Section numbers (§) refer to [`design.md`](../../.kiro/specs/marrowby-teale/design.md). Rendered images of each view are in [`rendered/`](rendered/); [README](README.md) lists them and explains how they are regenerated.

## How to read the diagram (design §4.1)

The class diagram is split into five views by package so each one stays readable on GitHub. A class that belongs to another view appears with its name only. Together the five views contain every JPA entity and embeddable with its persistent attributes, and the enums that carry meaning in the diagram (`Role`, `DailyGoal`, `ContentStatus`, `LessonKind`, `RunMode`, `Mastery`, `DeskSlot`, `EnhancementOutcome`, `SubmissionStatus`); the other enums are plain value lists given in §4.5. Getters, setters and constructors are omitted, which is the usual simplification. The README will embed the same five blocks with the same wording; tasks.md will include a closing task that re-checks them against the final entities (the rubric rewards a diagram that matches the code).

Arrow direction is navigation direction in the Java code: `A --> B` means class `A` has a field of type `B` and `B` has no field pointing back. There are no bidirectional associations (§4.4). Enum-typed properties are drawn once, as the typed attribute in the class box (`-Role role`); the unlabelled dashed arrow from the class to the enum box (`User ..> Role`) is a UML dependency that only shows where the enum is used, not a second property, so no classifier has two properties with the same name.

## View A — accounts and player state

Packages `account`, `player`, `progression`, `notification`. Rendered: [SVG](rendered/class-diagram-1.svg), [PNG](rendered/class-diagram-1.png).

```mermaid
classDiagram
direction LR
class User {
  -Long id
  -String email
  -String username
  -String usernameKey
  -String passwordHash
  -Role role
  -boolean enabled
  -boolean mustChangePassword
  -Instant ageConfirmedAt
  -Instant termsAcceptedAt
  -Instant createdAt
}
class Role {
  <<enumeration>>
  PLAYER
  ADMIN
}
class PlayerProfile {
  -Long id
  -byte[] subjectKey
  -CharacterSprite sprite
  -long totalXp
  -int level
  -int currentStreak
  -int longestStreak
  -LocalDate lastActiveDay
  -DailyGoal dailyGoal
  -int failstacks
  -boolean leaderboardOptOut
  -Placement placement
  -OnboardingStep onboardingStep
  -boolean alchemyUnlocked
  -boolean alchemyTutorialDone
  -int recordEnhancementLevel
  -String recordItemName
  -Instant recordReachedAt
}
class Wallet {
  <<embeddable>>
  -long storyPoints
  -int coffeeBeans
  -int luckyCommits
  -int rubberDucks
}
class Reputation {
  <<embeddable>>
  -int security
  -int operations
  -int management
}
class DailyActivity {
  -Long id
  -byte[] subjectKey
  -LocalDate day
  -int xpEarned
  -Instant lastXpAt
  -int reducedRateXp
  -boolean goalRewarded
  -int replayStoryPoints
  -int replayCoffeeBeans
  -int mentorMessages
  -boolean reviewStarted
}
class Notification {
  -Long id
  -NotificationType type
  -String message
  -String dedupeKey
  -Instant createdAt
  -Instant readAt
}
class DailyGoal {
  <<enumeration>>
  CASUAL
  REGULAR
  SERIOUS
}
User ..> Role
PlayerProfile "0..1" --> "1" User : user, shared primary key
PlayerProfile *-- "1" Wallet : wallet
PlayerProfile *-- "1" Reputation : reputation
PlayerProfile ..> DailyGoal
PlayerProfile "0..*" --> "0..1" Title : equippedTitle
DailyActivity "0..*" --> "0..1" PlayerProfile : player
Notification "0..*" --> "1" PlayerProfile : player
```

Logins and password-reset tokens are not entities: they live in the framework-owned tables `SPRING_SESSION`, `SPRING_SESSION_ATTRIBUTES` (Spring Session JDBC) and `one_time_tokens` (Spring Security), created by a Flyway migration that copies the schema files shipped in those jars (§6.2, §4.7). They are left out of the class diagram because the application has no Java class for them.

## View B — syllabus content and the challenge hierarchy

Package `content`. Rendered: [SVG](rendered/class-diagram-2.svg), [PNG](rendered/class-diagram-2.png).

```mermaid
classDiagram
direction TB
class Chapter {
  -Long id
  -Integer position
  -String slug
  -String title
  -String summary
  -String buildingKey
  -ContentStatus status
}
class Lesson {
  -Long id
  -Integer position
  -String slug
  -String title
  -String conceptMarkdown
  -String metaDescription
  -LessonKind kind
  -ContentStatus status
  -Instant updatedAt
}
class Challenge {
  <<abstract>>
  -Long id
  -Integer position
  -int difficulty
  -Topic topic
  -String prompt
  -String explanation
  -String hint
  -boolean beyondNotes
  -String sourceRef
  -boolean archived
  -int contentVersion
  -Instant updatedAt
  +isGradable() boolean
}
class MultipleChoiceChallenge {
  -String code
}
class PredictOutputChallenge {
  -String code
  -String expectedOutput
}
class SpotTheBugChallenge {
  -String code
  -int buggyLine
}
class FillInTheBlankChallenge {
  -String codeTemplate
  -List~String~ acceptedAnswers
}
class OrderLinesChallenge {
  -List~String~ acceptedOrders
}
class WorkplaceScenarioChallenge {
  +isGradable() boolean
}
class ChoiceOption {
  <<embeddable>>
  -String text
  -boolean correct
}
class CodeLine {
  <<embeddable>>
  -String lineKey
  -String text
}
class ScenarioOption {
  <<embeddable>>
  -String text
  -ScenarioTier tier
  -int securityDelta
  -int operationsDelta
  -int managementDelta
}
class StoryBeat {
  -Long id
  -BeatTrigger trigger
  -Integer position
}
class DialogueLine {
  <<embeddable>>
  -List~Speaker~ speakers
  -String text
  -Department altDepartment
  -String trustedText
  -String waryText
  -String recapText
}
class ContentStatus {
  <<enumeration>>
  DRAFT
  PUBLISHED
  ARCHIVED
}
class LessonKind {
  <<enumeration>>
  REGULAR
  PERFORMANCE_REVIEW
}
Lesson "0..*" --> "1" Chapter : chapter
Challenge "0..*" --> "0..1" Lesson : lesson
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
StoryBeat "0..*" --> "0..1" Chapter : chapter
StoryBeat "0..*" --> "0..1" Lesson : afterLesson
StoryBeat *-- "1..*" DialogueLine : lines
Chapter ..> ContentStatus
Lesson ..> LessonKind
```

## View C — learning progress

Package `learning`. Rendered: [SVG](rendered/class-diagram-3.svg), [PNG](rendered/class-diagram-3.png).

```mermaid
classDiagram
direction LR
class Run {
  -Long id
  -byte[] subjectKey
  -RunMode mode
  -RunStatus status
  -long shuffleSeed
  -LocalDate day
  -Instant startedAt
  -Instant lastActivityAt
  -Integer scorePercent
  -Boolean passed
}
class RunItem {
  -Long id
  -int position
  -Boolean firstAnswerCorrect
  -boolean practiceDone
  -boolean hintRevealed
  -boolean mentorUsed
}
class Attempt {
  -Long id
  -byte[] subjectKey
  -AttemptContext context
  -String answerJson
  -int challengeContentVersion
  -Boolean correct
  -boolean scored
  -boolean firstTry
  -boolean hintUsed
  -int xpAwarded
  -Instant createdAt
}
class LessonProgress {
  -Long id
  -boolean passed
  -Instant passedAt
  -boolean passedByTestOut
  -int bestScorePercent
  -Mastery mastery
  -LocalDate firstProficientDay
}
class ChapterProgress {
  -Long id
  -boolean passed
  -Instant passedAt
  -boolean passedByTestOut
  -Instant lastTestOutStartedAt
}
class ReviewPoolEntry {
  -Long id
  -Instant addedAt
}
class ChallengeReport {
  -Long id
  -ReportReason reason
  -String details
  -ReportStatus status
  -Long resolvedByUserId
  -String resolutionNote
  -Instant createdAt
  -Instant resolvedAt
}
class SeenStoryBeat {
  -Long id
  -Instant seenAt
}
class RunMode {
  <<enumeration>>
  LESSON
  REPLAY
  TEST_OUT
  REVIEW
}
class Mastery {
  <<enumeration>>
  ATTEMPTED
  FAMILIAR
  PROFICIENT
  MASTERED
}
Run "0..*" --> "0..1" PlayerProfile : player
Run "0..*" --> "0..1" Lesson : lesson
Run ..> RunMode
RunItem "1..*" --> "1" Run : run
RunItem "0..*" --> "1" Challenge : challenge
Attempt "0..*" --> "0..1" PlayerProfile : player
Attempt "0..*" --> "1" Challenge : challenge
Attempt "0..*" --> "0..1" Run : run
LessonProgress "0..*" --> "1" PlayerProfile : player
LessonProgress "0..*" --> "1" Lesson : lesson
LessonProgress ..> Mastery
ChapterProgress "0..*" --> "1" PlayerProfile : player
ChapterProgress "0..*" --> "1" Chapter : chapter
ReviewPoolEntry "0..*" --> "1" PlayerProfile : player
ReviewPoolEntry "0..*" --> "1" Challenge : challenge
ChallengeReport "0..*" --> "1" Challenge : challenge
ChallengeReport "0..*" --> "0..1" PlayerProfile : reporter
SeenStoryBeat "0..*" --> "1" PlayerProfile : player
SeenStoryBeat "0..*" --> "1" StoryBeat : storyBeat
```

## View D — rewards, economy, alchemy and leaderboards

Packages `reward`, `economy`, `alchemy`, `leaderboard`. Rendered: [SVG](rendered/class-diagram-4.svg), [PNG](rendered/class-diagram-4.png).

```mermaid
classDiagram
direction TB
class Reward {
  <<abstract>>
  -Long id
  -String code
  -String name
  -String description
}
class Badge {
  -BadgeRarity rarity
  -String iconKey
}
class Title
class DeskItem {
  -DeskSlot slot
  -String spriteKey
}
class Milestone {
  -Long id
  -String code
  -String name
  -MilestoneType type
  -int threshold
  -Department department
  -int storyPoints
  -boolean active
}
class PlayerMilestone {
  -Long id
  -Instant achievedAt
}
class PlayerBadge {
  -Long id
  -int timesEarned
  -Instant firstEarnedAt
  -Instant lastEarnedAt
}
class PlayerTitle {
  -Long id
  -Instant earnedAt
}
class OwnedDeskItem {
  -Long id
  -int enhancementLevel
  -Instant levelReachedAt
  -DeskSlot equippedSlot
  -ItemSource source
  -Instant acquiredAt
  -Instant destroyedAt
}
class ShopOffer {
  -Long id
  -OfferKind kind
  -Material material
  -int quantity
  -long price
  -boolean active
  -int position
}
class Purchase {
  -Long id
  -int quantity
  -long totalPrice
  -Instant createdAt
}
class EnhancementAttempt {
  -Long id
  -String itemName
  -int startLevel
  -int targetLevel
  -int coffeeBeansUsed
  -boolean luckyCommitUsed
  -boolean rubberDuckUsed
  -int failstacksBefore
  -int chanceBasisPoints
  -EnhancementOutcome outcome
  -boolean forced
  -Instant createdAt
}
class Announcement {
  -Long id
  -AnnouncementKind kind
  -String itemName
  -int level
  -Instant createdAt
}
class WeeklyAward {
  -Long id
  -LocalDate weekStart
  -Instant processedAt
}
class DeskSlot {
  <<enumeration>>
  KEYBOARD
  MONITOR
  MUG
  CHAIR
  PLANT
}
class EnhancementOutcome {
  <<enumeration>>
  SUCCESS
  FAILED_KEPT
  FAILED_RESET
  DESTROYED
  SAVED_BY_DUCK
}
Reward <|-- Badge
Reward <|-- Title
Reward <|-- DeskItem
DeskItem ..> DeskSlot
Milestone "0..*" --> "0..1" Reward : reward
Milestone "0..*" --> "0..1" Chapter : chapter
PlayerMilestone "0..*" --> "1" PlayerProfile : player
PlayerMilestone "0..*" --> "1" Milestone : milestone
PlayerBadge "0..*" --> "1" PlayerProfile : player
PlayerBadge "0..*" --> "1" Badge : badge
PlayerTitle "0..*" --> "1" PlayerProfile : player
PlayerTitle "0..*" --> "1" Title : title
OwnedDeskItem "0..*" --> "1" PlayerProfile : owner
OwnedDeskItem "0..*" --> "1" DeskItem : deskItem
ShopOffer "0..*" --> "0..1" DeskItem : deskItem
Purchase "0..*" --> "1" PlayerProfile : player
Purchase "0..*" --> "1" ShopOffer : offer
EnhancementAttempt "0..*" --> "0..1" PlayerProfile : player
EnhancementAttempt "0..*" --> "0..1" OwnedDeskItem : item
EnhancementAttempt ..> EnhancementOutcome
Announcement "0..*" --> "0..1" PlayerProfile : player
```

## View E — community, blog, mentor and audit

Packages `community`, `blog`, `mentor`, `admin`. Rendered: [SVG](rendered/class-diagram-5.svg), [PNG](rendered/class-diagram-5.png).

```mermaid
classDiagram
direction LR
class CommunityChallenge {
  -Long id
  -CommunityStatus status
  -int upVotes
  -int downVotes
  -Instant createdAt
  -Instant firstApprovedAt
}
class CommunitySubmission {
  -Long id
  -int revision
  -int contentVersion
  -SubmissionStatus status
  -String reviewerNote
  -Long reviewedByUserId
  -Instant submittedAt
  -Instant reviewedAt
  -Instant licenseAcceptedAt
}
class AiPrecheck {
  <<embeddable>>
  -PrecheckStatus status
  -PrecheckVerdict verdict
  -String summary
  -Instant checkedAt
}
class CommunityVote {
  -Long id
  -boolean up
  -Instant createdAt
}
class CommunitySolve {
  -Long id
  -Instant solvedAt
  -LocalDate solvedDay
  -RoyaltyState royaltyState
}
class CommunityRoyaltyCounter {
  -Long id
  -LocalDate day
  -int royaltiesPaid
}
class BlogPost {
  -Long id
  -String slug
  -String title
  -String metaDescription
  -String markdownBody
  -String renderedHtml
  -Set~String~ tags
  -PostStatus status
  -Instant publishedAt
  -Instant createdAt
  -Instant updatedAt
}
class MentorConversation {
  -Long id
  -String conversationKey
  -Instant createdAt
  -Instant lastMessageAt
}
class MentorMessage {
  -Long id
  -MentorRole role
  -String content
  -int position
  -Instant createdAt
}
class AuditEntry {
  -Long id
  -Long actorUserId
  -String actorUsername
  -AuditAction action
  -String targetType
  -Long targetId
  -String details
  -Instant createdAt
}
class SubmissionStatus {
  <<enumeration>>
  PENDING
  CHANGES_REQUESTED
  APPROVED
  REJECTED
}
CommunityChallenge "0..*" --> "0..1" PlayerProfile : author
CommunityChallenge "0..1" --> "0..1" Challenge : liveVersion
Challenge "0..*" --> "0..1" CommunityChallenge : promotedFrom
CommunitySubmission "1..*" --> "1" CommunityChallenge : communityChallenge
CommunitySubmission "0..1" --> "1" Challenge : content
CommunitySubmission *-- "1" AiPrecheck : precheck
CommunitySubmission ..> SubmissionStatus
CommunityVote "0..*" --> "0..1" PlayerProfile : voter
CommunityVote "0..*" --> "1" CommunityChallenge : communityChallenge
CommunitySolve "0..*" --> "1" PlayerProfile : solver
CommunitySolve "0..*" --> "1" CommunityChallenge : communityChallenge
CommunityRoyaltyCounter "0..*" --> "1" CommunityChallenge : communityChallenge
MentorConversation "0..*" --> "1" PlayerProfile : player
MentorConversation "0..*" --> "1" Lesson : lesson
MentorMessage "0..*" --> "1" MentorConversation : conversation
```

Enums not drawn as boxes are plain value lists defined in §4.5 (for example `CharacterSprite` has eight values `SPRITE_1` … `SPRITE_8`, D142).

## JPA inheritance: where, which strategy, and why (design §4.3)

The brief asks for at least one parent with at least two children and a justified strategy. Marrowby & Teale has two inheritance families, each with a different strategy because their access patterns differ.

**Family 1: `Challenge` (abstract) → `MultipleChoiceChallenge`, `PredictOutputChallenge`, `SpotTheBugChallenge`, `FillInTheBlankChallenge`, `OrderLinesChallenge`, `WorkplaceScenarioChallenge`. Strategy: `SINGLE_TABLE`** (`@Inheritance(strategy = SINGLE_TABLE)`, `@DiscriminatorColumn(name = "type")`, discriminator values `MULTIPLE_CHOICE`, `PREDICT_OUTPUT`, `SPOT_THE_BUG`, `FILL_IN_THE_BLANK`, `ORDER_LINES`, `WORKPLACE_SCENARIO`).

Challenges are almost always read polymorphically: a lesson run loads "the lesson's challenges in position order", the review pool, the "10 lowest success rates" metric, attempts and reports all point at "a challenge" without caring about its type. With `SINGLE_TABLE` each of those is a single-table query with no joins, and every foreign key (`attempts.challenge_id`, `run_items.challenge_id`, `review_pool_entries.challenge_id`, `challenge_reports.challenge_id`) points at one table. The subclass-specific scalar columns are few (`code`, `expected_output`, `buggy_line`, `code_template`), and the list-shaped data (options, fix options, accepted answers, lines, accepted orders, scenario options) lives in `@ElementCollection` tables keyed by `challenge_id` whatever the strategy. The cost of `SINGLE_TABLE` is that subclass columns must be nullable. That cost is paid in two places: `ContentValidator` enforces per-type required fields on every save (the layer that already owns content rules), and the Flyway schema adds MySQL `CHECK` constraints per discriminator, for example `CHECK (type <> 'PREDICT_OUTPUT' OR (code IS NOT NULL AND expected_output IS NOT NULL))`, which MySQL 8.0.16+ enforces.

`JOINED` was rejected because loading one lesson's eight challenges would outer-join seven tables for a handful of columns. `TABLE_PER_CLASS` was rejected because the four foreign keys above cannot target a union of six tables, polymorphic queries become `UNION ALL`, and it cannot use MySQL `IDENTITY` keys.

Grading differs per type, but the logic is not put on the entities. Each type has an `AnswerGrader<T extends Challenge>` Spring bean in `learning.grading`, registered in a map by subclass, so the "logic in services" rubric row holds and graders are unit tested without JPA. Graders receive the challenge from `ChallengeRepository.findById`, which returns the concrete subclass instance. Where a challenge comes from a lazy association it is first passed through `Hibernate.unproxy`, because a lazy proxy of the abstract class would fail the `instanceof` dispatch. Entities are not `sealed`, because Hibernate needs to subclass them for proxies.

**Family 2: `Reward` (abstract) → `Badge`, `Title`, `DeskItem`. Strategy: `JOINED`** (`rewards` table with the shared columns, plus `badges`, `titles` and `desk_items` tables keyed by `reward_id`). D18 requires the shared parent.

Rewards are a small catalog (about 50 rows), so the join cost is irrelevant. They are mostly read by concrete type: the inventory reads badges, titles and desk items separately, and `player_badges.badge_id`, `player_titles.title_id`, `owned_desk_items.desk_item_id` and `shop_offers.desk_item_id` each reference **their own subclass table**. That is the main reason for `JOINED`: the database itself guarantees that a player's badge row can never point at a desk item, and that `badges.rarity` and `desk_items.slot` are `NOT NULL`. The one polymorphic reference is `milestones.reward_id → rewards.id` ("this milestone grants some reward"), which `JOINED` supports directly. `SINGLE_TABLE` would lose the typed foreign keys and the `NOT NULL` columns; `TABLE_PER_CLASS` would make the milestone reference impossible. `Title` has no columns of its own: its table holds only `reward_id`, which is still worth having because `player_titles` and `player_profiles.equipped_title_id` point at it.

**Considered and rejected: `User` → `Player` / `Admin`.** It looks natural but breaks Requirement 13.1: an admin can change a user's role, and JPA cannot change the class of a persisted entity. The design uses one `User` entity with a `role` field and a separate `PlayerProfile` (`@OneToOne` with `@MapsId`, so it shares the user's primary key) that holds game state. Promoting a player to admin keeps the profile (it is simply hidden from leaderboards and public pages, D82); demoting an admin who has no profile creates one as at registration.

**Considered and rejected: `Run` → `LessonRun` / `ReviewSession`.** The two differ by one nullable field (`lesson`) and one rule (where the challenges come from). An enum `RunMode` with four values is simpler and keeps every run in one table that `RunItem` and `Attempt` reference.

## Relationships and their directions (design §4.4)

Rule: every association is unidirectional, declared on the side that holds the foreign key (`@ManyToOne(fetch = LAZY)` or `@OneToOne(fetch = LAZY)`). The "one" side never has a `@OneToMany` collection; when a service needs the many side it asks a repository (`lessonRepository.findByChapterIdOrderByPosition(chapterId)`). This avoids the rubric's "unneeded bidirectional relationships", avoids loading large collections by accident (a player's attempts), and keeps ownership of each foreign key in one place. Composition of value objects uses `@Embedded` (wallet, reputation, AI pre-check) and `@ElementCollection` with `@OrderColumn` on `List` fields (options, fix options, lines, accepted answers, accepted orders, scenario options, dialogue lines), whose rows are owned and deleted with their parent. Blog post tags are a `Set<String>` `@ElementCollection` without an order column (unique (`blog_post_id`, `tag`)), shown in alphabetical order, because a tag's position means nothing.

| From → To | Cardinality | Why this direction | How the reverse is read |
|---|---|---|---|
| `PlayerProfile → User` | 0..1 to 1, shared key (`@MapsId`) | The profile cannot exist without its user; auth code never needs game state | `playerProfileRepository.findById(userId)` |
| `Lesson → Chapter` | many to 1 | A lesson is placed in a chapter; chapters never iterate lessons in memory | `findByChapterIdOrderByPosition` |
| `Challenge → Lesson` | many to 0..1 | Official challenges sit in a lesson; community content has no lesson | `findByLessonIdAndArchivedFalseOrderByPosition` |
| `StoryBeat → Chapter`, `StoryBeat → Lesson` | many to 0..1, many to 0..1 | A beat is placed at a point in a chapter; the one `INTRO` beat belongs to onboarding and has no chapter (D192, §10.8) | `findByChapterIdOrderByPosition`, `findByTrigger(INTRO)` |
| `Run → PlayerProfile` (nullable), `Run → Lesson` | many to 0..1, many to 0..1 (review runs have no lesson) | A run belongs to one player and one lesson; after account deletion it stays as an anonymous row so lesson metrics do not change (23.5) | `findFirstByPlayerIdAndLessonIdAndStatusIn` |
| `RunItem → Run`, `RunItem → Challenge` | many to 1 | Items are the run's snapshot of challenge ids at start | `findByRunIdOrderByPosition` |
| `Attempt → PlayerProfile` (nullable), `Attempt → Challenge`, `Attempt → Run` (nullable) | many to 0..1 / 1 | Attempts outlive deleted accounts as anonymous rows (D81) | metric queries; `existsByPlayerIdAndChallengeId` for the first-try rule |
| `LessonProgress`, `ChapterProgress`, `ReviewPoolEntry`, `SeenStoryBeat`, `Notification` → `PlayerProfile` (+ content) | many to 1 | Per-player state rows; unique per (player, target) | `findByPlayerId…` |
| `DailyActivity → PlayerProfile` (nullable) | many to 0..1 | One row per player per Madrid day; anonymised, not deleted, on account deletion so "active players per week" does not change | `findByPlayerIdAndDay` |
| `OwnedDeskItem → PlayerProfile`, `→ DeskItem` | many to 1 | A player owns item instances; duplicates allowed (D54) | `findByOwnerIdAndDestroyedAtIsNull` |
| `PlayerProfile → Title` (`equippedTitle`) | many to 0..1 | The profile names one equipped title | — |
| `PlayerBadge → Badge`, `PlayerTitle → Title`, `PlayerMilestone → Milestone` (+ player) | many to 1 | Ownership rows referencing typed catalog tables | `findByPlayerId` |
| `Milestone → Reward`, `Milestone → Chapter` | many to 0..1 | A milestone grants at most one reward; chapter only for chapter milestones | — |
| `ShopOffer → DeskItem` | many to 0..1 | Only desk-item offers reference the catalog | — |
| `Purchase → PlayerProfile`, `→ ShopOffer` | many to 1 | History rows | `findByPlayerIdOrderByCreatedAtDesc` |
| `EnhancementAttempt → PlayerProfile`, `→ OwnedDeskItem` (both nullable) | many to 0..1 | History survives item destruction and, anonymised, account deletion | `findByPlayerIdOrderByCreatedAtDesc` |
| `Announcement → PlayerProfile` (nullable) | many to 0..1 | Shown as "Former player" after deletion | latest 50 by `createdAt` |
| `CommunityChallenge → PlayerProfile` (`author`, nullable), `→ Challenge` (`liveVersion`, nullable until first approval) | many to 0..1, 0..1 to 0..1 | The library entry points at its live content | `findByAuthorId` |
| `Challenge → CommunityChallenge` (`promotedFrom`, nullable) | many to 0..1 | Set only on an official challenge copied from a community entry (§15.5); the attribution line is rendered from that entry's current author, so it follows account deletion without being rewritten. It is a second unidirectional association, not the reverse of `liveVersion`: the two point at different rows (the entry's live community content, and an official copy) | — (never needed) |
| `CommunitySubmission → CommunityChallenge`, `→ Challenge` (`content`) | many to 1, 0..1 to 1 | Each review round has its own content row, so the live version stays untouched (D157) | `findByCommunityChallengeIdOrderByRevisionDesc` |
| `CommunityVote`, `CommunitySolve`, `CommunityRoyaltyCounter` → `CommunityChallenge` (+ player; the voter is nullable) | many to 1 | Unique per (player, challenge) or (challenge, day); a vote outlives a deleted account as an anonymous row, so the entry's counters keep matching its vote rows (§18.2) | `existsBy…` |
| `MentorConversation → PlayerProfile`, `→ Lesson`; `MentorMessage → MentorConversation` | many to 1 | One conversation per player per lesson (D84) | `findByConversationIdOrderByPosition` |
| `AuditEntry` | no associations | Stores `actorUserId` and `targetId` as plain values so entries survive any deletion and stay immutable | queries by actor, action, date |
