# Requirements Document — Marrowby & Teale

> Status: **v1.8, ready for sign-off** (deep-dive rounds 1–5 and consistency pass applied; only Q116, the roll reference clip, is open). Every decision referenced as `Dn` is recorded in `DECISIONS.md` at the repo root. Design and tasks start only after this document is approved.

## Introduction

Marrowby & Teale is a gamified web platform for learning and practising Java, in the style of Duolingo and Khan Academy. Players work through a syllabus (chapters, lessons and challenges) on a Duolingo-style roadmap, earning experience points (XP), levels, mastery, an in-game currency and vanity rewards as they progress. Desk items can be enhanced through a risky, BDO / Silkroad Online style alchemy system with its own leaderboard.

The syllabus is wrapped in an original workplace story inspired by *The Phoenix Project*. The player is a new hire brought in to get a struggling department back on track. The site and the in-story company share one name: the site is Marrowby & Teale's own learning academy (D230). Most challenges are about code, but some reflect the non-code side of the job: office politics, deadlines and security reviews.

The first syllabus is based on the author's own Java Backend bootcamp study material, written in original wording (drafted by agents, reviewed by the author) with no course text copied (D6, D26, D140). Players can also contribute challenges to a community library (D153).

The project is the author's Ironhack final project. The constraints in "Project constraints" come from the course brief, which is kept outside this repository because it is the school's text (D233), and are not negotiable.

## Glossary

- **Visitor**: someone browsing the public site without logging in.
- **Player**: a registered user with the `PLAYER` role who learns on the platform.
- **Admin**: a registered user with the `ADMIN` role who manages users, content, the shop and the blog, and reads metrics.
- **Username**: a player's unique public name, also their display name.
- **Syllabus**: the full ordered learning content.
- **Chapter**: an ordered group of lessons on one topic, ending with a Performance Review. Each chapter is one arc of the story and one building on the campus.
- **Lesson**: an ordered group of challenges on one concept. One node on the roadmap.
- **Performance Review**: the final lesson of a chapter, mixing all of its topics. Passing it unlocks the next chapter.
- **Testing out**: passing a chapter's Performance Review without having done its lessons, to skip ahead.
- **Challenge**: a single exercise the player answers (types in Requirement 6).
- **Gradable challenge**: any challenge type except workplace scenario.
- **Hint**: an optional written clue attached to a challenge.
- **Attempt**: one submitted answer to one challenge.
- **Lesson run**: one play-through of a lesson from its first challenge to its last.
- **Run score**: the share of a run's gradable challenges answered correctly on the first answer.
- **Review session**: a daily practice run built from challenges the player previously got wrong.
- **Roadmap**: the campus scene (and its HTML list fallback) showing each lesson as locked, available, in progress or completed.
- **Story beat**: a short piece of narrative shown at a defined point in a chapter.
- **Mentor**: the AI-backed story character who gives hints.
- **XP**: experience points earned from correct answers.
- **Level**: a player rank, with a title, derived from total XP.
- **Mastery**: a per-lesson rating: Attempted, Familiar, Proficient or Mastered.
- **Streak**: the number of consecutive calendar days with at least one correct answer.
- **Reputation**: a per-department score (Security, Operations, Management) changed by workplace scenario choices.
- **Reward**: a cosmetic vanity item: a badge, a title or a desk item.
- **Milestone**: a condition that grants a reward when first met.
- **Desk slot**: a position on the player's desk (keyboard, monitor, mug, chair, plant, …) holding one equipped desk item.
- **Story Points**: the in-game currency, earned by learning and spent in the shop. Never bought with real money.
- **Material**: an alchemy consumable: Coffee Beans, Lucky Commit or Rubber Duck.
- **Enhancement level**: a desk item's level from +0 to +15, raised through alchemy.
- **Failstack**: a bonus to the player's next enhancement attempt's success chance, gained on each failure and reset on success.
- **Enhancement roll**: the animated sequence (build-up, then success, failure or destruction reveal) that presents an enhancement attempt's outcome.
- **Announcement**: a public feed entry for a notable enhancement (+13 or higher reached or lost).
- **Daily goal**: the XP target a player picks for each day.
- **Concept page**: the public, indexable page for one lesson's concept explanation.

## Requirements

### Requirement 1: Public landing page

**User Story:** As a visitor, I want a landing page that explains what Marrowby & Teale is, so that I can decide whether to sign up.

#### Acceptance Criteria

1. THE system SHALL serve a public landing page at `/` without authentication.
2. THE landing page SHALL describe the platform, state that it is free, and link to registration, login and the blog (D99).
3. THE landing page SHALL be rendered on the server so search engines can index it without running JavaScript.
4. THE landing page SHALL let a visitor answer one real sample challenge without an account, then invite them to sign up to keep going (D96).
5. Public pages SHALL carry Open Graph tags so shared links show a preview (D124).

### Requirement 2: Registration, login and passwords

**User Story:** As a visitor, I want to create an account and log in, so that my progress is saved.

#### Acceptance Criteria

1. WHEN a visitor submits a valid username, email, password and character sprite choice, THE system SHALL create a Player account and return `201 Created` (D45).
2. A username SHALL be 3–20 characters of letters, digits and underscore, unique regardless of case (D78).
3. A password SHALL be at least 10 characters and SHALL NOT be on a common-passwords list. THE system SHALL NOT impose composition rules such as "must contain a symbol" (D79).
4. IF the username or email is already taken, THEN THE system SHALL reject the registration with `409 Conflict` and a clear message.
5. IF any registration field fails validation, THEN THE system SHALL return `400 Bad Request` listing each invalid field.
6. THE system SHALL store passwords only as a BCrypt hash, never in plain text or in logs.
7. WHEN a user logs in with a valid email and password, THE system SHALL return a signed Bearer token (JWT) with an expiry time (D78).
8. IF the credentials are invalid, THEN THE system SHALL return `401 Unauthorized` without revealing which field was wrong.
9. AFTER 5 failed logins for one account, THE system SHALL slow further login attempts for that account for 15 minutes (D80).
10. Public registration SHALL always create the `PLAYER` role. Admin accounts SHALL NOT be creatable through public registration.
11. IF an account is disabled, THEN THE system SHALL refuse its login with `401 Unauthorized` and reject its existing tokens.
12. WHEN a user requests a password reset, THE system SHALL email a single-use reset link that expires, and SHALL respond the same way whether or not the email is registered (D46).
13. THE system SHALL rate-limit password reset requests (D80).
14. Locally, password-reset emails SHALL be delivered to a mail catcher (Mailpit) started with the rest of the demo.
15. THE system SHALL NOT require email verification at sign-up, and SHALL NOT offer social login (D46, D47).
16. THE system SHALL offer 6–8 character sprites to choose from (D142).
17. AT registration, THE visitor SHALL confirm they are at least 14 years old and accept the terms of use; IF they do not, THEN THE system SHALL refuse the registration (D167, D168).
18. IF a username contains a word on the offensive-words blocklist, THEN THE system SHALL reject it with `400 Bad Request` (D146).
19. A user SHALL be able to stay logged in on several devices at once; a login SHALL last up to 7 days of inactivity (D148).

### Requirement 3: Roles and authorization

**User Story:** As the platform owner, I want each role to reach only its own features, so that players cannot change content or other users' data.

#### Acceptance Criteria

1. THE system SHALL have exactly two roles: `PLAYER` and `ADMIN` (D22).
2. WHEN a request to a protected API route arrives without a valid Bearer token, THE system SHALL return `401 Unauthorized`.
3. WHEN an authenticated user calls a route their role does not allow, THE system SHALL return `403 Forbidden`.
4. A Player SHALL only change their own profile, progress, attempts, inventory, rewards and community submissions. A Player SHALL see other players' data only through public profiles, leaderboards, the announcement feed and the Community library.
5. Public routes SHALL stay reachable without a token: landing page and its sample challenge, blog and its RSS feed, public concept pages, `sitemap.xml`, `robots.txt`, privacy page, terms-of-use page, public profiles, registration, login, password reset, error pages and the health check.
6. Leaderboards SHALL require login.

### Requirement 4: Syllabus structure

**User Story:** As a player, I want content organised into chapters and lessons, so that I learn in a sensible order.

#### Acceptance Criteria

1. THE syllabus SHALL be ordered as Chapter → Lesson → Challenge, each with a unique position within its parent.
2. EACH chapter SHALL have a title, a summary, its story beats, and a Performance Review as its last lesson (D67).
3. EACH lesson SHALL have a title, a short concept explanation and an ordered set of challenges, at least one of them gradable.
4. EACH challenge SHALL have a difficulty of 1, 2 or 3 and MAY have one hint.
5. THE first version SHALL ship 3 chapters (Java fundamentals; OOP; collections and streams), each with 4–6 lessons of 5–8 challenges plus the Performance Review (D42). The challenge count is not capped; the syllabus is expected to grow (D177).
6. THE v1 syllabus SHALL be stored as JSON files in the repository and loaded into the database on first start. Later admin edits SHALL live in the database (D85).
7. BEFORE any challenge is written, THE syllabus outline (every lesson of the 3 chapters) SHALL be drafted in `docs/syllabus.md` and approved by the author (D139).
8. Agents SHALL draft the v1 challenges in original wording; the author SHALL review them (D140).
9. THE java-dojo course material is the starting base, not a limit. Content MAY use standard Java knowledge beyond it; every such part SHALL be flagged so the author can check it during review (D178).
10. EACH lesson SHALL include one workplace scenario (D141).

### Requirement 5: Roadmap and unlocking

**User Story:** As a player, I want to see my path and unlock new content by passing what comes before it, so that I always know what to do next.

#### Acceptance Criteria

1. THE player panel SHALL show the roadmap as a Duolingo-style progression of lesson nodes grouped by chapter, drawn as an interactive isometric 2D scene in Kenney's clean style, with each node marked locked, available, in progress or completed (D12, D27, D29).
2. THE same roadmap SHALL also be available as a plain HTML list, usable by keyboard and screen readers and shown when the scene cannot load.
3. THE roadmap scene SHALL depict a company campus: each chapter is a building or department that visibly changes from run-down to restored as its lessons are completed (D44). EACH passed lesson SHALL add one visible repair, and passing the Performance Review SHALL complete the restored look (D199).
4. THE player's character sprite SHALL walk the campus to the selected or next available lesson.
5. THE roadmap scene SHALL scale to the screen and be usable in phone browsers (D58).
6. THE campus SHALL show locked "coming soon" buildings for chapters not yet published (D143).
7. WHEN a new player opens the roadmap, THE system SHALL show only the first lesson of the first chapter as available, plus the test-out option for every chapter (Requirement 26).
8. WHEN a player finishes a lesson run with a run score of at least 80%, THE system SHALL mark the lesson passed and unlock the next lesson (D13).
9. WHEN a player passes a chapter's Performance Review, THE system SHALL unlock the first lesson of the next chapter (D67).
10. IF a player requests a challenge in a locked lesson, THEN THE system SHALL refuse it with `403 Forbidden`. The one exception is a chapter's Performance Review taken as a test-out (Requirement 26).
11. Players SHALL be able to replay any lesson they have passed.

### Requirement 6: Challenges

**User Story:** As a player, I want several kinds of challenges, so that practice is varied and covers the non-code side of the job too.

#### Acceptance Criteria

1. THE system SHALL support these challenge types: multiple choice, predict the output, spot the bug, fill in the blank, order the lines, and workplace scenario (D103).
2. **Predict the output** SHALL take a typed answer; leading and trailing whitespace SHALL be trimmed and the rest SHALL match exactly (D100).
3. **Fill in the blank** SHALL take a typed answer, compared case-sensitively against the content's list of accepted answers (D101).
4. **Spot the bug** SHALL ask the player to select the faulty line, then choose the fix from options; both SHALL be right for the answer to count as correct (D102).
5. **Order the lines** SHALL present a method's lines shuffled; the player arranges them, and the answer is correct when the order matches one of the content's accepted orders (D103).
6. Code SHALL be shown with syntax highlighting, line numbers and a monospace font (D104).
7. THE explanation SHALL be shown after every answer, right or wrong (D105).
8. THE system SHALL grade every answer on the server. Correct answers and explanations SHALL NOT be sent to the client before the player has submitted.
9. WHEN a player submits an answer, THE system SHALL record the attempt and return whether it was correct, an explanation, the XP earned, and any level-up, mastery change, streak change, reward, Story Points or materials it caused.
10. WHEN a player chooses an option in a workplace scenario, THE system SHALL apply that option's reputation changes for Security, Operations and Management and award its XP. The best option SHALL award the most XP; no option SHALL count as simply wrong (D20). Workplace scenarios SHALL always be difficulty 1, so the best option earns 10 XP (D181).
11. Workplace scenarios SHALL NOT count toward the run score (D69).
12. Wrong answers SHALL NOT cost lives or block play; they only lose the first-try bonus (D21).
13. THE system SHALL NOT compile or run player-written code in the first version. Code execution is Future Work because it needs a container sandbox.

### Requirement 7: Experience points and levels

**User Story:** As a player, I want to earn XP and level up, so that I feel my progress.

#### Acceptance Criteria

1. WHEN a player answers a challenge correctly, THE system SHALL award 10, 20 or 30 XP for difficulty 1, 2 or 3 (D15).
2. WHEN the correct answer is the player's first attempt at that challenge and no hint was used, THE system SHALL add a 50% bonus (D65).
3. WHEN the player is replaying a lesson they have already passed, THE system SHALL award 25% of the normal XP.
4. THE system SHALL derive the level from total XP on a curve where each level costs more XP than the previous one (D16).
5. THERE SHALL be 35 levels. Every 5 levels carry one title, in order: Intern, Junior Developer, Developer, Senior Developer, Tech Lead, Staff Engineer, Principal Engineer (D55).
6. WHEN an attempt raises the player's level, THE submission response SHALL say so, so the UI can celebrate it.
7. EACH level reached SHALL award Story Points, and EACH new title band SHALL also award a desk item (D107).
8. THE XP curve SHALL be tuned so that finishing all v1 content once lands a player around level 12–15 (D135).

### Requirement 8: Mastery

**User Story:** As a player, I want to see how well I know each lesson, so that I know what to review.

#### Acceptance Criteria

1. THE system SHALL keep one mastery rating per player per lesson, derived from the best run score (D14).
2. THE rating SHALL be Attempted after any attempt, Familiar at 60% or more, Proficient at 80% or more, and Mastered at 100% or at 80% or more on two different calendar days.
3. Mastery SHALL never go down in the first version.

### Requirement 9: Streaks

**User Story:** As a player, I want a daily streak, so that I keep a practice habit.

#### Acceptance Criteria

1. WHEN a player earns XP on a calendar day, THE system SHALL count that day toward their streak. XP-earning actions are: correct answers in lessons, review sessions and community challenges, and every workplace scenario choice. Admin preview never counts (D17, D174).
2. IF a full calendar day passes without earning XP, THEN THE streak SHALL reset to zero.
3. THE system SHALL keep the player's longest streak as well as the current one.
4. Calendar days SHALL be computed in Central European Time (`Europe/Madrid`, observing summer time), ending at local midnight (D30).

### Requirement 10: Rewards (vanity items)

**User Story:** As a player, I want to earn cosmetic rewards and show them off, so that progress feels rewarding.

#### Acceptance Criteria

1. THE system SHALL support three reward types: badges, titles and desk items (D18).
2. WHEN a player first meets a milestone, THE system SHALL grant its reward once and report it in the response that caused it.
3. Badges and titles SHALL only be earned through play (milestones, reputation thresholds, the weekly leaderboard, community contributions), never bought. Desk items SHALL be earned through milestones and title bands, or bought in the shop (Requirement 19).
4. WHEREVER a player's name is shown, THE system SHALL show their level as a number (e.g. "Lv 18") and a title line: their equipped earned title, or their level title if none is equipped (D173).
5. A player SHALL be able to equip one title, and one desk item per desk slot (keyboard, monitor, mug, chair, plant, and others defined in the design) (D54).
6. A player MAY own several desk items of the same kind; only one per slot is equipped.
7. WHEN a player registers, THE system SHALL give them a +0 keyboard (D53).
8. Rewards SHALL NOT affect grading, unlocking or XP.
9. A desk item's enhancement level SHALL be shown on the player's desk, with a visual effect that steps up at +7, +10, +13 and +15 (D116).
10. Badges SHALL have a rarity (common, rare, epic, legendary), shown by colour; rarity is cosmetic only (D108).
11. ALL desk items SHALL follow the same enhancement rules in v1; rarer base items are Future Work (D115).
12. THE v1 catalog SHALL have about 15 desk items (5 slots × 3 variants) (D142).

### Requirement 11: Story

**User Story:** As a player, I want a story around the lessons, so that learning feels like a career rather than a worksheet.

#### Acceptance Criteria

1. THE system SHALL show a chapter's story beats at defined points: chapter start, after a given lesson, and chapter end.
2. THE story, company and characters SHALL be original, inspired by but not copied from *The Phoenix Project*.
3. THE story SHALL be defined in `docs/story.md`: the company, the struggling department, one character each for Security, Operations and Management, and the mentor. The agent drafts it; the author approves it (D43, D71).
4. THE story SHALL be linear in the first version. Branching story paths are Future Work.
5. EACH chapter SHALL have 3–5 story beats (D141).
6. EACH lesson's workplace scenario SHALL be set in the story at that point and involve the same departments as the surrounding beats, so the reputation it moves changes the next beat's lines. Scenarios and the beats they feed SHALL get a dedicated continuity review (story fit, reputation effects, alternative lines) before the author reviews them (D184).
7. Dialogue SHALL show a Kenney-style portrait of the speaking character next to the text (D144).
8. THE tone SHALL be light, dry office humour: the stakes of *The Phoenix Project* with the awkwardness of *The Office* (D127).
9. THE company SHALL be a mid-size online retailer whose checkout keeps breaking (D128).
10. THE story SHALL address the player in the second person ("you"), with no name or gender beyond their username (D129).

### Requirement 12: Player panel and profile

**User Story:** As a player, I want a personal panel after logging in, so that I see my progress and pick up where I left off.

#### Acceptance Criteria

1. THE player panel SHALL show the roadmap, the current level and title, XP progress to the next level, the current and longest streak, reputation per department, mastery per lesson, earned rewards, the desk, the Story Points balance and material counts.
2. THE player panel SHALL offer a "continue" action that resumes an unfinished run or opens the next available lesson.
3. A player SHALL be able to edit their own profile: username (same rules as registration), character sprite, equipped title, equipped desk items, and leaderboard opt-out.
4. A player SHALL be able to delete their own account (Requirement 23).
5. A user SHALL be able to change their email (confirming with their password), change their password, and log out of all devices at once (D170).

### Requirement 13: Admin panel — users, metrics and audit

**User Story:** As an admin, I want to manage users and see platform metrics, so that I can run the platform.

#### Acceptance Criteria

1. An admin SHALL be able to list, search, view, update (including role and enabled status) and delete user accounts.
2. An admin SHALL NOT be able to delete, disable or demote their own account.
3. An admin SHALL be able to view a player's progress read-only, and SHALL NOT be able to reset it (D120).
4. THE admin panel SHALL show, over the last 12 weeks and without export (D121): total players, new sign-ups per week, active players per week, completion rate per lesson, the 10 challenges with the lowest success rate (D23), Story Points in circulation, enhancement attempts per day, items destroyed (D52), and community submissions pending, approved and rejected per week (D166).
5. An admin SHALL be able to grant Story Points or materials to a player (D50).
6. THE system SHALL record every admin action (who, what, on which record, when) in an audit log that admins can view and that cannot be edited or deleted through the application (D51).
7. Admin accounts SHALL NOT appear on leaderboards or have public profiles (D82).

### Requirement 14: Admin panel — content management

**User Story:** As an admin, I want to create and edit the syllabus, so that content can grow without code changes.

#### Acceptance Criteria

1. An admin SHALL be able to create, read, update and delete chapters, lessons, challenges, hints, story beats, milestones with their rewards, and shop items with their prices (D50).
2. THE alchemy success-rate table SHALL be set in configuration, not editable in the admin panel (D50).
3. THE system SHALL validate content on save: required fields, a valid correct answer for the challenge type, unique positions within a parent, at least one gradable challenge per lesson, and a Performance Review closing each chapter.
4. WHEN an admin edits a challenge, THE change SHALL apply to future attempts only; past attempts SHALL keep the result they had (D86).
5. IF content that players have attempts against is removed, THEN THE system SHALL keep existing player progress, XP and rewards intact.
6. An admin SHALL be able to play any lesson in preview mode; preview SHALL NOT affect stats, metrics or leaderboards (D87).
7. Chapters and lessons SHALL have a draft or published status; players SHALL only see published content (D119).
8. An admin SHALL be able to view and resolve challenge problem reports (D147).
9. An admin SHALL be able to force-rename a player; the rename SHALL be recorded in the audit log (D146).

### Requirement 15: Blog

**User Story:** As the platform owner, I want a public blog, so that the site attracts search traffic.

#### Acceptance Criteria

1. THE system SHALL serve a public blog index and one page per post, without authentication.
2. EACH post SHALL have a unique URL slug, a title, a meta description, a Markdown body, tags, a publication date and a published or draft status (D60).
3. THE system SHALL render post Markdown to HTML on the server and remove unsafe HTML before display.
4. Blog pages SHALL be rendered on the server, with a unique `<title>`, a meta description and a canonical URL per page.
5. THE system SHALL serve `sitemap.xml` listing the landing page, every published post and every concept page (Requirement 33), and a `robots.txt`.
6. Draft posts SHALL NOT be publicly reachable.
7. An admin SHALL be able to create, read, update and delete posts.
8. Blog posts SHALL NOT have comments.
9. THE system SHALL NOT accept file uploads in the first version; posts SHALL use images bundled with the application (D88).
10. THE system SHALL serve an RSS feed of published posts (D124).
11. THE local demo SHALL ship 3 seed posts drafted by the agent and approved by the author (D123).

### Requirement 16: AI mentor (bonus)

**User Story:** As a player, I want help from an AI mentor when I am stuck, so that I learn without being handed the answer.

#### Acceptance Criteria

1. THE mentor SHALL be a character from the story (a senior engineer at the company), not a generic assistant (D71).
2. THE specific AI features beyond hints SHALL be chosen in the design phase, after the core is designed (D24). Candidates: mentor hints from the player's wrong attempts; AI grading of "explain this code" answers; an AI pre-check that flags likely errors or duplicates in community submissions before admin review (D165).
3. AI features SHALL NOT reveal a challenge's correct answer before the player has submitted it. To guarantee this, THE mentor SHALL NOT receive the answer key: only the concept, the question and the player's wrong attempts (D149).
4. EACH player SHALL be limited to 20 mentor messages per calendar day (CET) (D83).
5. Mentor conversations SHALL be kept per lesson and deleted after 7 days or when the account is deleted (D84).
6. IF no AI model is reachable, THEN AI features SHALL report that they are unavailable and every other feature SHALL keep working (D25). THE mentor panel SHALL say so in character ("Ruth is in a meeting. Gerald is available, if you want to talk it through with him.") with a plain "AI tutor unavailable" note underneath (D196).

### Requirement 17: Local demo and deployment readiness

**User Story:** As a tester, I want to clone the repository and run the full platform locally with one command, so that I can try every feature, AI included, without asking for secrets.

#### Acceptance Criteria

1. THE repository SHALL start the application, MySQL, a free local AI model and the mail catcher with one documented Docker command (D11, D25, D46).
2. THE local demo SHALL work with no API key. Using OpenAI SHALL be an optional setting that takes the tester's own key.
3. THE repository SHALL NOT contain any secret. All secrets SHALL come from environment variables or a git-ignored `.env` file, documented in a committed `.env.example`.
4. THE local profile SHALL seed a documented demo admin account, the v1 content, about 10 fake players with varied progress (D59), and generate a random token signing key at startup if none is set.
5. THE production profile SHALL refuse to start while the demo admin password is in use or no token signing key is configured.
6. IN production, THE first admin SHALL be created on first start from environment variables, and SHALL be forced to change the password at first login (D118).
7. THE local profile SHALL offer a presenter switch to choose the next enhancement roll's outcome, for the live demo. THE production profile SHALL refuse to start with it enabled (D150).

### Requirement 18: API quality and testing

**User Story:** As a developer, I want a consistent, tested REST API, so that it is easy to use and safe to change.

#### Acceptance Criteria

1. THE API SHALL follow REST conventions: plural resource nouns, correct HTTP methods and status codes (`200`, `201` with `Location`, `204`, `400`, `401`, `403`, `404`, `409`, `429`).
2. THE API SHALL validate input on every route that accepts input and return one consistent error body format.
3. Web pages SHALL show friendly 404 and 500 error pages in the site's style, without stack traces or internal details (D171).
4. THE system SHALL expose one public health-check endpoint reporting only whether the application is up. No other internal monitoring endpoints SHALL be publicly reachable (D172).
5. EVERY API route SHALL be covered by a request in a Bruno collection committed to the repository.
6. THE game rules (XP, levels, mastery, streaks, unlocking, testing out, purchases, alchemy odds and penalties) SHALL be covered by automated JUnit tests (D57).
7. THE authorization rules SHALL be covered by automated tests that check each role against each protected route group.

### Requirement 19: Story Points and the shop

**User Story:** As a player, I want to earn currency by learning and spend it on alchemy materials, so that studying feeds my progress on the desk.

#### Acceptance Criteria

1. THE system SHALL award Story Points for: passing a lesson, reaching a new mastery level, streak milestones, workplace scenarios, review sessions (D32, D39, D66), each level reached (Requirement 7), reaching the daily goal (Requirement 30), and community contributions and solves (Requirement 34).
2. THE system SHALL award material drops: Coffee Beans commonly from lessons; Lucky Commits rarely, from mastery level-ups and streak milestones; Rubber Ducks most rarely. Drop rates SHALL be set in configuration (D39).
3. WHEN the player replays a lesson already passed, THE system SHALL award 25% of the normal Story Points and material drops, up to a daily cap reset at midnight CET.
4. THE shop SHALL sell Coffee Beans, Lucky Commits, Rubber Ducks (at a high price) and desk items at +0, for Story Points only, from a fixed catalog (D76).
5. IF a player lacks the Story Points for a purchase, THEN THE system SHALL refuse it with `409 Conflict` and change nothing.
6. A purchase SHALL deduct the Story Points and add the goods in one transaction; concurrent purchases SHALL NOT spend the same Story Points twice.
7. THE system SHALL NOT accept real money for anything, and SHALL NOT let Story Points, materials or items be cashed out.
8. Players SHALL NOT be able to trade or give Story Points, materials or items to each other (D40), nor sell items back to the shop (D77).
9. THE player's balance of Story Points and each material SHALL never go below zero.
10. A new player SHALL start with 100 Story Points (D112).
11. THE system SHALL NOT award anything for simply logging in (D111).
12. Prices and rewards SHALL be tuned so that one passed lesson pays for about 3 enhancement attempts at +5, and one Rubber Duck costs about a week of steady play (D136).

### Requirement 20: Alchemy (enhancement)

**User Story:** As a player, I want to risk materials to enhance my desk items, so that a high-level item is a real achievement.

#### Acceptance Criteria

1. A player SHALL be able to attempt to raise any owned desk item one enhancement level, from +0 up to +15, including an equipped item in place (D37, D75).
2. Alchemy SHALL unlock when the player passes their first lesson, and its first use SHALL be guided as a tutorial (D53).
3. EACH attempt SHALL consume Coffee Beans. The player MAY add one Lucky Commit to raise that attempt's success chance and one Rubber Duck to cancel that attempt's failure penalty (D33).
4. THE success chance SHALL fall as the level rises, from about 95% for +1 to about 3% for +15, from a rate table defined in configuration (D38, D50).
5. BEFORE the player confirms an attempt, THE system SHALL show the exact success chance, including failstacks and any Lucky Commit (D74).
6. Failstacks SHALL belong to the player and apply to whichever item they enhance next (D73). WHEN an attempt fails, THE system SHALL add one failstack; WHEN an attempt succeeds, THE system SHALL reset the failstacks to zero.
7. WHEN an attempt toward +1, +2 or +3 fails, THE item SHALL keep its level; only the materials are lost.
8. WHEN an attempt toward +4 through +9 fails without a Rubber Duck, THE item SHALL reset to +0.
9. WHEN an attempt toward +10 through +15 fails without a Rubber Duck, THE item SHALL be destroyed. IF it was equipped, THEN its desk slot SHALL become empty (D75).
10. A destroyed item SHALL be re-obtainable at +0 from the shop or a milestone.
11. THE system SHALL roll every attempt on the server with a cryptographically secure random generator. The client SHALL only display the result (D36).
12. Consuming the materials, rolling and applying the result SHALL happen in one transaction; concurrent attempts SHALL NOT spend the same materials twice or act on a destroyed item.
13. IF the player lacks the required materials, or the item is already +15, THEN THE system SHALL refuse the attempt with `409 Conflict` and change nothing.
14. THE system SHALL keep a record of every attempt: item, starting level, materials used, success chance, outcome, time.
15. THE number of Coffee Beans per attempt SHALL rise with the target level, from a cost table in configuration (D114).
16. A player SHALL be able to view the history of their own enhancement attempts (D117).
17. THE success-rate and cost tables SHALL be tuned so that +10 is reached by roughly the top 10% of active players after a month, and +15 is near-mythical (D137).

### Requirement 21: Leaderboards

**User Story:** As a player, I want to compare myself with others, so that progress has bragging rights.

#### Acceptance Criteria

1. THE system SHALL show an Alchemy leaderboard ranking players by the highest enhancement level among the desk items they **currently own**, ties going to whoever reached that level first. A destroyed item no longer counts (D72, revises D34).
2. THE system SHALL show a Weekly XP leaderboard ranking players by XP earned since Monday 00:00 CET, resetting every week; ties go to whoever reached that XP first.
3. Leaderboards SHALL show usernames only, never emails or other personal data.
4. EACH leaderboard SHALL show the top 50 plus the viewing player's own rank; the announcement feed SHALL keep the last 50 entries (D138).
5. A player SHALL be able to opt out of appearing on leaderboards; an opted-out player SHALL still see their own rank.
6. WHEN a week closes, THE system SHALL give each of the weekly top 3 a one-off "Employee of the Week" badge (D56).
7. Admin preview activity SHALL NOT count toward leaderboards (D87).
8. WHEN any player enhances an item to +13 or higher, or loses an item of +13 or higher, THE system SHALL post an announcement to a feed on the leaderboard page (e.g. "rubberduck_dev just enhanced Mechanical Keyboard to +14!"). Opted-out players SHALL appear as "Someone" (D113).

### Requirement 22: Public profiles

**User Story:** As a player, I want others to see my desk and achievements, so that my progress has an audience.

#### Acceptance Criteria

1. EACH player who has not opted out SHALL have a read-only public profile page showing username, character, level and title, badges, the equipped desk with enhancement levels, and their all-time highest enhancement record (D48, D72).
2. Leaderboard entries SHALL link to these profiles.
3. Profile pages SHALL be marked `noindex` and SHALL NOT appear in `sitemap.xml`.
4. IF a player has opted out, THEN THE system SHALL respond to their profile URL with `404 Not Found`.

### Requirement 23: Privacy and account deletion

**User Story:** As a player, I want to know what data is kept and to be able to remove it, so that I can trust the platform.

#### Acceptance Criteria

1. THE system SHALL serve a public privacy page describing what personal data is stored and why (D49).
2. THE system SHALL serve a public terms-of-use page covering acceptable use, the community content license and submission rules (D168).
3. A player SHALL be able to download all of their own data as a JSON file (D169).
4. WHEN a player deletes their account, or an admin deletes it, THE system SHALL erase their email, username and profile, remove them from leaderboards and public profiles, show them as "Former player" in past announcements and on their community challenges, and delete their mentor conversations (D81, D162).
5. THE player's attempts SHALL be kept as anonymous records, so lesson metrics do not change retroactively (D81).
6. THE system SHALL NOT set tracking or advertising cookies, and SHALL NOT use third-party analytics (D151).

### Requirement 24: Lesson runs

**User Story:** As a player, I want lessons to flow like Duolingo, so that I can practise without losing progress or being rushed.

#### Acceptance Criteria

1. THE first answer to each challenge in a run SHALL count toward the run score (D61).
2. WHEN a run reaches its end, THE system SHALL present the challenges answered wrongly once more for practice; these answers SHALL NOT change the run score.
3. THE system SHALL save run progress after every answer, and a player SHALL be able to resume an unfinished run (D62).
4. AN unfinished run SHALL expire 24 hours after its last answer.
5. THE system SHALL shuffle answer options for each run, and keep the challenge order fixed (D63).
6. Challenges SHALL NOT be timed (D64).
7. A player SHALL be able to reveal a challenge's hint before answering; doing so forfeits that challenge's first-try bonus (D65).
8. IF a player submits more than about 30 answers in a minute, THEN THE system SHALL refuse further answers with `429 Too Many Requests` until the rate drops (D145).
9. EACH challenge SHALL have a "report a problem" action; reports SHALL go to an admin queue (D147).

### Requirement 25: Review sessions

**User Story:** As a player, I want a daily review of what I got wrong, so that weak spots stick.

#### Acceptance Criteria

1. THE roadmap SHALL offer a daily Review node built from official syllabus challenges (gradable) the player previously answered wrongly. Community challenges SHALL NOT enter the review pool (D66, D175).
2. WHEN a player answers a challenge correctly in a review session, THE system SHALL remove it from that player's review pool.
3. Review sessions SHALL award XP and Story Points and count toward the streak.
4. IF the player's review pool is empty, THEN THE Review node SHALL show as unavailable.

### Requirement 26: Performance Reviews and testing out

**User Story:** As an experienced player, I want to prove what I already know and skip ahead, so that I do not repeat basics.

#### Acceptance Criteria

1. EACH chapter's Performance Review SHALL have its own 8 challenges, written for it (not reused from the lessons) and covering every lesson of the chapter, and SHALL use the 80% pass mark when taken in order (D67, D177).
2. FROM the first login, a player SHALL be able to take any chapter's Performance Review as a test-out, even when the chapter is locked (D68).
3. A test-out SHALL pass at a run score of **90%**, stricter than the normal 80%.
4. WHEN a player passes a test-out, THE system SHALL mark that chapter and every earlier chapter as passed, and unlock the first lesson of the next chapter.
5. Lessons passed by testing out SHALL get mastery Familiar, and SHALL NOT award XP or Story Points of their own; only the Performance Review run itself awards its normal XP. Lessons the player had already passed SHALL keep their existing mastery.
6. A player SHALL be able to attempt each chapter's test-out at most once every 24 hours, so it cannot be brute-forced.
7. Skipped lessons SHALL stay replayable like any passed lesson.

### Requirement 27: Reputation

**User Story:** As a player, I want my workplace choices to matter, so that the non-code side of the job feels real.

#### Acceptance Criteria

1. THE system SHALL keep a reputation score per player for Security, Operations and Management.
2. WHEN a reputation score crosses a threshold defined in the content, THE system SHALL grant the matching badge (e.g. "Trusted by Security") (D70).
3. Story beats MAY have alternative lines chosen by reputation thresholds (D70).
4. Reputation SHALL NOT lock or unlock any content.

### Requirement 28: The enhancement roll

**User Story:** As a player, I want every enhancement roll to be a moment, so that success feels earned and failure stings, like fusing in Silkroad Online or enhancing in BDO.

#### Acceptance Criteria

1. THE enhancement roll SHALL be the most polished interaction in the product (D95).
2. THE alchemy window SHALL be a box, like Silkroad Online's, with a slot for the item and slots for the materials (Coffee Beans, and any Lucky Commit and Rubber Duck), showing the current level, the target level and the exact success chance, and a **Fuse** button that starts the roll (D201).
3. WHEN the player presses Fuse, THE system SHALL play a build-up phase: a glow animation that starts on top of the item, intensifying, with a rising sound.
4. WHEN the roll succeeds, THE glow SHALL sweep across the item again from left to right, followed by a bright visual effect that converges onto the item and "seals in" the new level and its new glow tier, with a triumphant sound (D201).
5. WHEN the roll fails, THE item SHALL release a puff of purple dust and visibly degrade to its new level; instead of a bright effect, THE screen SHALL darken, with a low, heavy sound (D201).
6. WHEN the roll destroys the item, THE system SHALL play a distinct destruction reveal that builds on the failure reveal (purple dust, darkened screen) and ends with the item cracking and shattering, with its own sound.
7. WHEN a Rubber Duck saves the item, THE failure reveal SHALL show the save (the duck absorbing the hit) so the player sees what it cost them.
8. THE intensity of the build-up and both reveals SHALL scale with the stakes: the higher the target level, the longer the build-up and the bigger the reveal.
9. THE outcome SHALL be decided and saved on the server before the animation starts. Reloading, closing the page or cancelling the animation SHALL NOT change the outcome.
10. THE roll SHALL be built as an early prototype, and its timing, visuals and sounds SHALL be tuned with the author's hands-on feedback before the rest of the alchemy UI is finished.
11. Attempts toward +4 and above SHALL always play the full roll. Attempts toward +1, +2 and +3 SHALL offer an optional quick roll (D132).
12. THE reference for the feel is the author's description of Silkroad Online's fusing (D201), captured in criteria 2–6; the author judges the prototype against his memory of it.

### Requirement 29: Onboarding

**User Story:** As a new player, I want a guided first session, so that I understand the game and reach my first win quickly.

#### Acceptance Criteria

1. THE first session SHALL run: registration → character choice → placement question → intro story scene (your first day at the company) → first lesson → alchemy tutorial after passing it (D97).
2. THE placement question SHALL ask "New to Java, or know some?"; "know some" SHALL point the player to the test-outs (D98).

### Requirement 30: Daily goal

**User Story:** As a player, I want a daily target, so that I know how much practice is enough today.

#### Acceptance Criteria

1. A player SHALL pick a daily goal: Casual (30 XP), Regular (50 XP) or Serious (100 XP), and be able to change it (D106).
2. WHEN a player reaches their daily goal, THE system SHALL award bonus Story Points once per day (CET).
3. THE player panel SHALL show progress toward today's goal.

### Requirement 31: Notifications

**User Story:** As a player, I want to know about rewards I got outside a lesson, so that nothing goes unnoticed.

#### Acceptance Criteria

1. THE system SHALL keep an in-app notification list for events not shown in an answer response: weekly badges, admin grants, and similar (D110).
2. Players SHALL be able to mark notifications as read.
3. THE system SHALL NOT send emails other than password reset.

### Requirement 32: Sound, theme and accessibility

**User Story:** As a player, I want the site to feel alive and still be comfortable to use, so that I enjoy coming back.

#### Acceptance Criteria

1. THE system SHALL play sound effects for correct and wrong answers, level-ups, and enhancement build-up, success, failure and destruction, with a mute toggle that is remembered. There SHALL be no background or looping music (D109); short jingles under 3 seconds MAY play on a level-up, a new title band and enhancement successes at +10 and above, and the mute toggle SHALL silence them too (D208).
2. THE site SHALL follow the device's light or dark setting (D125).
3. THE HTML pages SHALL meet WCAG 2.1 AA; the campus scene SHALL have its HTML list fallback (D126).

### Requirement 33: Public concept pages

**User Story:** As the platform owner, I want each lesson's explanation to be findable on search engines, so that people looking up Java topics discover Marrowby & Teale.

#### Acceptance Criteria

1. EACH published lesson's concept explanation SHALL have a public, server-rendered page with its own title, meta description and canonical URL (D122).
2. Concept pages SHALL link to registration to practise the lesson; the challenges SHALL stay behind login.
3. `sitemap.xml` SHALL list every concept page.

### Requirement 34: Community challenges

**User Story:** As a player, I want to add my own code challenges and be rewarded when others solve them, so that the challenge library keeps growing, like LeetCode's (D153).

#### Acceptance Criteria

1. Players SHALL be able to submit challenges, and SHALL be rewarded with points for contributing (D153).
2. Community challenges SHALL be of the gradable types only: multiple choice, predict the output, spot the bug, fill in the blank, order the lines (D154).
3. Submitting SHALL unlock at level 10 (D155).
4. Approved community challenges SHALL live in a separate Community library, filterable by topic and difficulty, outside the roadmap and story. They SHALL NOT affect unlocking or mastery (D156).
5. An admin SHALL be able to promote a community challenge into the official syllabus (D156).
6. EVERY submission SHALL go to an admin review queue, where an admin approves it, rejects it with a reason, or requests changes. Only approved challenges SHALL be visible to other players (D157).
7. WHEN an author edits an approved challenge, THE new version SHALL go to review, and the approved version SHALL stay live until the new one is approved (D157).
8. WHEN a submission is approved, THE author SHALL receive 200 Story Points (D158).
9. WHEN an eligible player solves a community challenge for the first time, THE author SHALL receive a royalty of about 2 Story Points, capped per challenge per day (D158). A solver is eligible when their account is at least 7 days old and level 5 or higher (D160).
10. Authors SHALL earn nothing from solving their own challenges (D158).
11. Authors SHALL earn "Contributor" badges at 1, 5 and 25 approved challenges (D158).
12. Solvers SHALL earn normal XP, counted toward the Weekly XP leaderboard, and Story Points at 50% of the normal rate (D159). Community challenges SHALL NOT drop materials (D176).
13. A player SHALL have at most 3 submissions pending review at a time (D160).
14. AFTER solving a community challenge, a player SHALL be able to vote it up or down once; THE challenge SHALL show its "% liked" score. An admin SHALL be able to unpublish a community challenge (D161).
15. EACH community challenge SHALL show its author's username, or "Former player" if the author's account was deleted (D162).
16. WHEN submitting, THE author SHALL confirm the challenge is their own work and license it to Marrowby & Teale under CC BY-SA 4.0 (D163).
17. Community challenges SHALL contain only plain text and code: no links, no images. All content SHALL be sanitized before display (D164).
18. Problem reports (Requirement 24) SHALL work on community challenges too.

## Project constraints (from the Ironhack brief)

1. Java and Spring Boot backend with full CRUD, including at least one GET, POST, PUT/PATCH and DELETE route.
2. At least three models in a parent/child relationship using a JPA inheritance strategy, with the choice justified in the design.
3. MySQL database managed through JPA.
4. Bearer authentication with Spring Security, plus role-based authorization.
5. GitHub repository (created later, D8), multiple commits per day, feature-branch workflow.
6. UML class diagram made before building, included in the README and approved by the teaching staff.
7. Tasks created up front in a project management tool.
8. README sections: Description, Class Diagram, Setup, Technologies Used, Controllers and Routes structure, Extra links, Future Work, Resources, Team members, plus license and badges. The license is MIT for the author's code and content; Kenney assets keep CC0 and are credited (D89); community submissions are CC BY-SA 4.0 (D163).
9. A 5-minute presentation (7–11 slides) committed to the repository.

## Chosen stack (author decisions)

1. Java 25 and the latest Spring Boot 4.x (D131).
2. Server-rendered pages with Thymeleaf and plain JavaScript; Phaser for the campus scene and the alchemy window. No SPA framework (D130).

## Out of scope for the first version (Future Work)

- Compiling and running player-written code (needs a container sandbox).
- Branching story paths.
- Streak freezes, mastery decay, player-to-player trading, selling items back, rotating shop stock.
- File uploads (blog images, avatars).
- Payments, subscriptions, social features (friends, comments).
- Native mobile apps.
- Translations; the site is English only (D152).
