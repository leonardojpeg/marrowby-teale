# Decisions log — Destiny

One authoritative record of decisions. Implementation follows this file; nothing is re-decided from memory.

## Project and scope

| # | Decision | Date |
|---|---|---|
| D1 | Project: gamified Java learning platform (Duolingo / Khan Academy style), wrapped in an original workplace story inspired by *The Phoenix Project*. A learning platform, not a videogame. | 2026-11 |
| D2 | Name and folder: `destiny`, at `C:\Users\leonacue\java-dojo\destiny`. Spec-driven: requirements.md → design.md → tasks.md under `.kiro/specs/destiny/`. | 2026-11 |
| D3 | Users: people who want to learn and practise Java, registering on the website. | 2026-11 |
| D4 | Web pages: landing page, registration, player panel, admin panel (users + metrics), public blog for SEO. | 2026-11 |
| D5 | Progression: players work through the syllabus; passing content unlocks the next. Roadmap like Duolingo, combined with Khan Academy style levels. | 2026-11 |
| D6 | Seed content comes from the java-dojo study material. | 2026-11 |
| D7 | (Q13) No fixed project length: it ships when the author says it ships. | 2026-11 |
| D8 | (Q14, Q16) Local git repo for now. The GitHub repo (and GitHub Projects board) comes later; it will not be called `destiny`, name to be chosen then. | 2026-11 |
| D9 | (Q15) The AI bonus is in scope. | 2026-11 |
| D10 | (Q17) All player-facing content, code and docs in English. | 2026-11 |
| D11 | (Q18) Built ready for real deployment, demoed locally. Testers must be able to clone the repo and run a fully working local demo, AI features included. | 2026-11 |
| D12 | The player-facing UI is visually modelled on the Duolingo roadmap: a winding path of lesson nodes grouped into units, each node locked / available / completed. Ironhack's learning platform (module grid of Day 1 / Day 2 / Async columns with item cards) is what Destiny moves AWAY from, not a model. (Corrects an earlier entry that wrongly took the Ironhack layout as the model.) | 2026-11 |

## Game mechanics ("yes to all" on the proposals, 2026-11)

| # | Decision |
|---|---|
| D13 | (Q1) A lesson is passed at **80% correct**. Passing unlocks the next lesson. |
| D14 | (Q2) Khan Academy style **mastery per lesson**, from the player's best score: **Attempted** (any attempt), **Familiar** (60%+), **Proficient** (80%+, which is also the pass mark), **Mastered** (100%, or 80%+ on two different days). No decay in v1. |
| D15 | (Q3) **XP per correct answer by difficulty: 10 / 20 / 30.** **+50%** when correct on the first try. Replaying a lesson already passed earns **25%** of normal XP. |
| D16 | (Q4) Level comes from total XP on an **increasing curve** (each level costs more than the last; exact numbers fixed in design). Level titles follow the story: **Intern → Junior Developer → Developer → Senior Developer → Tech Lead → Staff Engineer → Principal Engineer.** |
| D17 | (Q5) **Daily streak** in v1: any correct answer on a calendar day keeps it alive. No streak-freeze items. |
| D18 | (Q6) Vanity items are **badges**, **titles** and **desk items** (cosmetics on the player's profile "office desk"). They share a `Reward` parent class. No gameplay effect. |
| D19 | (Q7) Rewards are earned **only through milestones** (e.g. finishing a chapter, mastering 5 lessons, a 7-day streak). **No currency or shop** in v1. |
| D20 | (Q8) Workplace scenario choices change **reputation with three departments: Security, Operations, Management**, and earn XP. The best choice earns the most; no choice is simply "wrong". |
| D21 | (Q9) **No hearts or lives.** A wrong answer only loses the first-try bonus. |

## Roles, admin and AI

| # | Decision |
|---|---|
| D22 | (Q10) Two roles: **`PLAYER`** and **`ADMIN`**. Admins also manage content. No separate author role. |
| D23 | (Q11) Admin metrics: total players, new sign-ups per week, active players per week, completion rate per lesson, the 10 challenges with the lowest success rate. |
| D24 | (Q12) Which AI features is decided **after the core design**. Leading candidate: an AI mentor that gives hints by reading the player's failed attempts (tool calling), without revealing the answer. |
| D25 | (Q15b, Q19) **Secrets and clone-and-run demo:** (1) the default AI provider is a **free local model (Ollama)**, started with the app and MySQL by one Docker command, so no key is needed; OpenAI is an optional switch for anyone with their own key. (2) All secrets (AI key, DB password, token signing key) live in a git-ignored `.env`; the repo ships `.env.example`. (3) Locally the app seeds a documented demo admin and generates a random signing key at startup; in production mode it **refuses to start** with the demo password or without a real signing key. (4) If no AI model is reachable, AI features report "unavailable" and the rest of the app keeps working. A key shared with testers is an OpenAI project key with a spending limit, sent privately, never through the repo. |
| D26 | (Q21) Seed lessons are **rewritten in the author's own words**; no Ironhack text pasted in (the repo will be public). Layout ideas may be borrowed, but no Ironhack name or logo. |

## Graphics

| # | Decision |
|---|---|
| D27 | (Q22) The roadmap is an **isometric 2D scene built with Phaser** (a 2D game framework, loads Tiled maps). three.js and Babylon.js are not used: they are 3D engines and the target look is 2D isometric. Story and scenario dialogue are HTML panels over the game canvas; a plain HTML lesson list stays as a fallback. |
| D28 | **Art sources:** Kenney isometric packs (CC0, credited in the README anyway) as the base, plus custom props, rewards and tiles produced in Blender through MCP for Blender, rendered with a fixed isometric camera rig into sprite sheets. Characters and portraits come from a pack or hand-drawing, not 3D. MCP for Blender is installed from the official repo only, with telemetry off and the add-on listening on localhost only. |

| D29 | (Q23) **Kenney's clean, flat-shaded isometric style throughout.** No pixel-art filter. Custom Blender renders are matched to Kenney's camera angle, lighting and palette. |

## Requirements review (2026-11)

| # | Decision |
|---|---|
| D30 | Streak calendar days use **Central European Time**, implemented as the `Europe/Madrid` time zone (CET in winter, CEST in summer), so a day always ends at local midnight. |
| D31 | **A leaderboard is in v1** (reverses the earlier "Future Work" placement). What it ranks is tied to the alchemy system, see Q24. |

## Alchemy and economy (2026-11)

| # | Decision |
|---|---|
| D32 | **Revises D19.** There is an **in-game shop that sells alchemy materials for an in-game currency**. The currency is earned in the game only. **Real money is never involved**: nothing is bought with money, and nothing can be cashed out. |
| D33 | Alchemy materials are office-themed: **Coffee Beans** (basic enhancement material), **Lucky Commit** (raises one attempt's success chance, like Silkroad's lucky powder), **Rubber Duck** (protects the item from the failure penalty on one attempt, like BDO's Cron stones). |
| D34 | **Two leaderboards:** *Alchemy* (highest enhancement level reached, ties to whoever reached it first) and *Weekly XP* (resets Monday 00:00 CET). Display names only, never emails; players can opt out of appearing. |
| D35 | Alchemy **failure rules must be harsh, BDO / Silkroad style.** The lenient first proposal (never destroy, mild drops) was rejected. Exact rules: Q24b. |
| D36 | Every enhancement roll happens on the server with a secure random generator; spending materials and applying the result happen in one transaction that cannot double-spend. The client only displays the result. (Required for a fair leaderboard; not optional.) |

## Alchemy details ("yes to all" on the proposals, 2026-11)

| # | Decision |
|---|---|
| D37 | (Q24a) **Every desk item** can be enhanced, from **+0 to +15**. |
| D38 | (Q24b) Failure rules: **+1 to +3** safe (a failure costs only the materials); **+4 to +9** a failure **resets the item to +0**; **+10 to +15** a failure **destroys the item**. A **Rubber Duck** cancels the reset or destruction on one attempt (expensive, rare). Success chance falls from **~95% at +1 to ~3% at +15**; the exact table lives in the design and is tunable. **Failstacks** (BDO): each failure adds to the next attempt's chance, reset on success. A destroyed item can be re-obtained at +0 from the shop or a milestone; only the enhancement progress is lost. |
| D39 | (Q24c) **Story Points** are earned from passing lessons, mastery level-ups, streak milestones and workplace scenarios. Material drops: Coffee Beans common (lessons), Lucky Commit rare (mastery, streaks), Rubber Duck rarest (or expensive in the shop). Replays of passed lessons earn **25%**, with a **daily cap**. |
| D40 | (Q24d) The currency is called **Story Points**. **No trading** between players (prevents farming with second accounts). |
| D41 | (Q25, covered by the same "yes to all") Approved: a disabled account cannot log in and its tokens stop working; players can delete their own account; an admin cannot delete, disable or demote themselves; removing content keeps player progress, XP and rewards. |

## Requirements deep-dive, round 1 ("agree to all", 2026-11)

| # | Decision |
|---|---|
| D42 | (Q26) **v1 content:** 3 chapters (Java fundamentals, OOP, collections and streams), 4–6 lessons each, 5–8 challenges per lesson (about 100 challenges). Spring/JPA chapters later. |
| D43 | (Q27) The agent drafts `docs/story.md` (company, the struggling department, one character per department: Security, Operations, Management); the author rewrites or approves it. |
| D44 | (Q28) The map is a **company campus** built from Kenney's city builder pack. Each chapter is a building/department that visibly "comes back to life" as it is completed. |
| D45 | (Q29) The player picks a **character sprite** at registration; it walks the campus to the next lesson. Cosmetic only. |
| D46 | (Q30) **Password reset by email** is in v1. Locally, a mail catcher (Mailpit) runs in the Docker setup so testers see the emails. **No email verification** at sign-up. |
| D47 | (Q31) **No social login** (Google/GitHub). One auth mechanism. |
| D48 | (Q32) Each player has a **read-only public profile** (desk, level, badges), linked from the leaderboards. Opted-out players are hidden. Profile pages are `noindex`. |
| D49 | (Q33) A **privacy page**. Account deletion erases personal data and removes the player from leaderboards. **No tracking cookies**, so no cookie banner. |
| D50 | (Q34) Admins manage **shop items and prices**, and can **grant** Story Points or materials to a player. The alchemy success-rate table lives in **config**, not the admin panel. |
| D51 | (Q35) An **audit log** records every admin action (who, what, when); admins can view it. |
| D52 | (Q36) Extra admin metrics: Story Points in circulation, enhancement attempts per day, items destroyed. |
| D53 | (Q37) New players get a **+0 keyboard**. **Alchemy unlocks after passing the first lesson** and doubles as its tutorial. |
| D54 | (Q38) The desk has **fixed slots** (keyboard, monitor, mug, chair, plant, …), one equipped item per slot. Players can own duplicates. |
| D55 | (Q39) **35 levels**, a new title every 5 levels; "Principal Engineer" is the last band. |
| D56 | (Q40) The weekly top 3 each get a one-off **"Employee of the Week"** badge. |
| D57 | (Q41) **Automated tests:** JUnit tests for the game rules (XP, mastery, streaks, alchemy odds, purchases) and security tests per role, in addition to the Bruno collection for every route. (Overrides the labs' no-test-framework habit for this project.) |
| D58 | (Q42) **Desktop-first, usable on phone browsers**; the campus scene scales to the screen. |
| D59 | (Q43) The local demo seeds **about 10 fake players** with varied progress. |
| D60 | (Q44) Blog posts are **Markdown**, sanitized before display, with **tags**. **No comments.** |

## Requirements deep-dive, round 2 ("yes to all", except Q52 changed, 2026-11)

Numbering: Dn = Qn + 16.

| # | Decision |
|---|---|
| D61 | (Q45) The first answer to each challenge counts toward the run score. Wrong ones come back at the end of the run for practice, without changing the score. |
| D62 | (Q46) Run progress saves after every answer; players resume where they left off. An unfinished run expires after 24 hours. |
| D63 | (Q47) Answer options are shuffled per run; challenge order stays fixed. |
| D64 | (Q48) No timers. |
| D65 | (Q49) Each challenge can have a written hint; using it forfeits the first-try bonus. The AI mentor gives deeper help on top. |
| D66 | (Q50) A daily **Review** node built from previously wrong challenges; earns XP and Story Points. |
| D67 | (Q51) Each chapter ends with a **Performance Review** lesson mixing all its topics; passing it unlocks the next building. |
| D68 | (Q52, **changed by the author**) **Testing out is available from the start** in v1: a player can take any chapter's Performance Review to skip ahead. Details in Q74–Q77. |
| D69 | (Q53) Workplace scenarios do not count toward the 80% pass mark. |
| D70 | (Q54) Reputation thresholds unlock badges and change some story-beat lines; reputation never locks content. |
| D71 | (Q55) The AI mentor is a story character (a senior engineer at the company). |
| D72 | (Q56, **revises D34**) The Alchemy leaderboard ranks the highest item a player **currently owns**; a destroyed item drops them. The all-time record shows on the profile. |
| D73 | (Q57) Failstacks belong to the player and are shared across items (BDO style). |
| D74 | (Q58) The exact success chance, including failstacks and Lucky Commit, is shown before rolling. |
| D75 | (Q59) Equipped items can be enhanced in place; if destroyed, the slot becomes empty. |
| D76 | (Q60) Fixed shop catalog in v1; no rotating or limited-time stock. |
| D77 | (Q61) No selling items back; the shop is the only Story Points sink. |
| D78 | (Q62) Login is by email. The username is the public display name: 3–20 letters, digits and underscore, unique regardless of case. |
| D79 | (Q63) Passwords: at least 10 characters, rejected if on a common-passwords list, no composition rules (NIST). |
| D80 | (Q64) After 5 failed logins, that account is slowed for 15 minutes; password reset requests are rate-limited. |
| D81 | (Q65) Account deletion erases email, username and profile; attempts stay as anonymous records so metrics do not change. |
| D82 | (Q66) Admin accounts never appear on leaderboards or public profiles. |
| D83 | (Q67) 20 mentor messages per player per day. |
| D84 | (Q68) Mentor chats are kept per lesson and deleted after 7 days or on account deletion. |
| D85 | (Q69) The v1 syllabus lives as JSON files in the repo and loads into MySQL on first start; later admin edits live in the database. |
| D86 | (Q70) Content edits apply going forward; past attempts keep their result. |
| D87 | (Q71) Admins can preview any lesson without affecting stats or leaderboards. |
| D88 | (Q72) No file uploads in v1; blog images are bundled with the app. |
| D89 | (Q73) MIT license for the author's code and content; Kenney assets keep CC0, credited in the README. |

## Testing out follow-ups (accepted with "ok", 2026-11)

| # | Decision |
|---|---|
| D90 | (Q74) A test-out passes at a run score of **90%**. |
| D91 | (Q75) Lessons skipped by testing out are marked passed with mastery **Familiar** and award no XP or Story Points of their own; the Performance Review run awards its normal XP. |
| D92 | (Q76) One test-out attempt per chapter every **24 hours**. |
| D93 | (Q77) A challenge leaves the player's review pool once answered correctly in a review session. |
| D94 | (Q78) Leaderboards require login; public profiles stay public. |

## Enhancement roll presentation (2026-11)

| # | Decision |
|---|---|
| D95 | (Q93, **replaced by the author**) **The enhancement roll is the single most important moment in the product.** It must feel satisfying on success and depressing on failure. Reference: Silkroad Online's fusing glow sweeping left to right, and BDO's enhancement window. A short 2-second build-up was rejected as too thin. Details in Requirement 28; it gets an early prototype the author tests by hand. |

## Requirements deep-dive, round 3 ("yes to all", 2026-11)

| # | Decision |
|---|---|
| D96 | (Q79) The landing page offers one real sample challenge without an account, then invites sign-up. |
| D97 | (Q80) First session: register → character → placement question → intro story scene → first lesson → alchemy tutorial after passing. |
| D98 | (Q81) Placement question at sign-up: "New to Java, or know some?"; "know some" points to the test-outs. |
| D99 | (Q82) Free, no paid tier; the landing page says so. |
| D100 | (Q83) Predict the output: typed; leading/trailing whitespace trimmed, otherwise exact match. |
| D101 | (Q84) Fill in the blank: typed, case-sensitive, content may list accepted alternatives. |
| D102 | (Q85) Spot the bug: select the faulty line, then pick the fix from options. |
| D103 | (Q86) New challenge type **order the lines** (Parsons problems). |
| D104 | (Q87) Code shown with syntax highlighting, line numbers, monospace font. |
| D105 | (Q88) Explanation shown after every answer, right or wrong. |
| D106 | (Q89) Daily goal: Casual 30 / Regular 50 / Serious 100 XP; reaching it awards bonus Story Points. |
| D107 | (Q90) Every level gives Story Points; every new title band also gives a desk item. |
| D108 | (Q91) Badge rarity: common, rare, epic, legendary, colour-coded, cosmetic only. |
| D109 | (Q92) Sound effects (Kenney audio packs) for answers, level-ups and the roll, with a mute toggle. No music. |
| D110 | (Q94) In-app notification list for rewards not shown in an answer. No emails besides password reset. |
| D111 | (Q95) No daily login bonus. |
| D112 | (Q96) New players start with 100 Story Points. |
| D113 | (Q97) Server-wide announcement feed on the leaderboard page when anyone reaches or loses +13 or higher. |
| D114 | (Q98) Coffee Beans per attempt rise with the target level (cost table in config). |
| D115 | (Q99) One item tier in v1; rarer base items are Future Work. |
| D116 | (Q100) Glow tiers step up at +7, +10, +13 and +15. |
| D117 | (Q101) Players can view their own enhancement history. |
| D118 | (Q102) The first production admin is created from environment variables on first start and must change the password at first login. |
| D119 | (Q103) Chapters and lessons have draft and published states. |
| D120 | (Q104) Admins view a player's progress read-only; no progress reset. |
| D121 | (Q105) Metrics cover the last 12 weeks; no CSV export. |
| D122 | (Q106) Each lesson's concept explanation gets a public, indexable page; challenges stay behind login. |
| D123 | (Q107) The agent drafts 3 seed blog posts for the author to approve. |
| D124 | (Q108) Open Graph tags on public pages, and an RSS feed for the blog. |
| D125 | (Q109) Theme follows the system light/dark setting. |
| D126 | (Q110) HTML pages target WCAG 2.1 AA; the campus scene keeps its list fallback. |
| D127 | (Q111) Tone: light, dry office humour (Phoenix Project stakes, The Office awkwardness). |
| D128 | (Q112) The company is a mid-size online retailer whose checkout keeps breaking. |
| D129 | (Q113) Second-person narration; no player name or gender beyond the username. |
| D130 | (Q114) Frontend: Thymeleaf server-rendered pages with plain JavaScript, Phaser for the campus and the alchemy window. No SPA framework. |
| D131 | (Q115) Java 25 and the latest Spring Boot 4.x. |
| D132 | (Q117) The full roll always plays from +4 up; +1 to +3 offer an optional quick roll. |

## Requirements deep-dive, round 4 ("yes to all", 2026-11)

| # | Decision |
|---|---|
| D133 | (Q118) In the announcement feed, opted-out players appear as "Someone". |
| D134 | (Q119) Spot the bug counts as correct only when both the line and the fix are right. |
| D135 | (Q120) **Level pacing target:** finishing all v1 content once lands around level 12–15 (Senior Developer); higher levels come from reviews, replays and future chapters. |
| D136 | (Q121) **Economy pacing target:** one passed lesson pays for about 3 attempts at +5; one Rubber Duck costs about a week of steady play. |
| D137 | (Q122) **Rarity targets:** +10 reached by roughly the top 10% of active players after a month; +15 near-mythical. The success-rate table is tuned to hit these. |
| D138 | (Q123) Leaderboards show the top 50 plus the player's own rank; the announcement feed keeps the last 50 entries. |
| D139 | (Q124) The agent drafts `docs/syllabus.md` (every lesson of the 3 chapters, from the java-dojo notes) for approval before any challenge is written. |
| D140 | (Q125) Agents draft all v1 challenges in original wording; the author reviews them. |
| D141 | (Q126) One workplace scenario per lesson; 3–5 story beats per chapter. |
| D142 | (Q127) 6–8 character sprites; about 15 desk items (5 slots × 3 variants). |
| D143 | (Q128) The campus shows locked "coming soon" buildings for future chapters. |
| D144 | (Q129) Dialogue shows Kenney-style character portraits next to the text. |
| D145 | (Q130) Answer submissions are rate-limited to about 30 per minute per player. |
| D146 | (Q131) Small blocklist of offensive words for usernames; admins can force-rename a player, recorded in the audit log. |
| D147 | (Q132) Every challenge has a "report a problem" button; reports go to an admin queue. |
| D148 | (Q133) Several devices at once are allowed; a login lasts up to 7 days of inactivity. |
| D149 | (Q134) The AI mentor never receives the answer key: only the concept, the question and the player's wrong attempts. |
| D150 | (Q135) Local-demo-only switch letting the presenter choose the next roll's outcome; the production profile refuses to start with it enabled. |
| D151 | (Q136) No third-party analytics. |
| D152 | (Q137) English only; no translation system in v1. |
| D153 | (Author's new feature request) **Community challenges, LeetCode style:** players can add code challenges and are rewarded with points. Details: Q138+. |

## Community challenges and accounts/legal, round 5 ("yes to all", 2026-11)

| # | Decision |
|---|---|
| D154 | (Q138) Community challenges are gradable types only; workplace scenarios stay official. |
| D155 | (Q139) Submitting unlocks at level 10. |
| D156 | (Q140) A separate Community library (filters by topic and difficulty), outside the roadmap and story; no effect on unlocking or mastery. Admins can promote one into the syllabus. |
| D157 | (Q141) Admin review queue: approve, reject with reason, or request changes. Edits to approved challenges are re-reviewed; the old version stays live meanwhile. |
| D158 | (Q142) Author rewards: 200 Story Points on approval; ~2 Story Points royalty per unique solver, capped per challenge per day; Contributor badges at 1 / 5 / 25 approved. Nothing for solving your own. |
| D159 | (Q143) Solvers earn normal XP (counts toward Weekly XP) and 50% Story Points. |
| D160 | (Q144) Max 3 pending submissions per player. Royalties only from solvers with accounts at least 7 days old and level 5+. |
| D161 | (Q145) Thumbs up/down after solving, with a "% liked" score; admins can unpublish. |
| D162 | (Q146) Author username shown; "Former player" after account deletion. |
| D163 | (Q147) Authors confirm original work and license it under CC BY-SA 4.0. |
| D164 | (Q148) Plain text and code only; no links or images; sanitized. |
| D165 | (Q149) AI pre-check of community submissions added to the AI-bonus candidate list (final pick in design). |
| D166 | (Q150) Admin metrics add community submissions pending / approved / rejected per week. |
| D167 | (Q151) Minimum age 14 (Spain's age of digital consent), confirmed at registration. |
| D168 | (Q152) A terms-of-use page next to the privacy page. |
| D169 | (Q153) Players can download their own data as JSON. |
| D170 | (Q154) Account settings: change email (with password), change password, log out everywhere. |
| D171 | (Q155) Friendly 404 / 500 pages in the site's style. |
| D172 | (Q156) One public health-check endpoint; nothing else internal exposed. |

## Consistency-pass follow-ups (2026-11)

| # | Decision |
|---|---|
| D173 | (Q157) Wherever a name shows, the level shows as a number ("Lv 18"), and the title line shows the equipped earned title, falling back to the level title. |
| D174 | (Q158) Any XP-earning action outside admin preview counts toward the streak: correct answers in lessons, reviews and community challenges, and every scenario choice. The daily goal follows from XP. |
| D175 | (Q159) Community challenges do not enter the review pool; reviews use official syllabus challenges only. |
| D176 | (Q160) Community challenges give no material drops. |

## Story and syllabus review (one question at a time, 2026-11)

| # | Decision |
|---|---|
| D177 | (Syllabus Y2) **Each Performance Review gets its own 8 challenges** written for it, not reused from the lessons (24 new, ~131 in v1). The "about 100" in D42 is **not a cap**: the syllabus will grow. The challenges are generated from the course material in `coursework.html`, in original wording (D26). Req 26.1 reworded to match. |

| D178 | (Syllabus Y5) Lessons **may go beyond the course notes** using standard Java knowledge (e.g. lambdas 3.4, streams 3.5, parts of sets 3.3); anything not traceable to the notes is flagged for the author's review. The coursework is the starting base; the author plans to add more material over time. |

| D179 | (Design finding, **corrects D135**) Finishing all v1 content once lands at **level 12–15, which is the Developer band (levels 11–15)**, not Senior Developer. D135's title was the agent's error; the numeric range stands. |

| D180 | (Syllabus Y1) **Keep the 17-lesson split** (6 / 6 / 5) as drafted, **subject to a coverage audit** of the coursework: every topic the coursework teaches must be either in a v1 lesson, in a coming-soon chapter, or explicitly listed as not in v1. Audit report: `.agents/tasks/coverage-check/report.md`. |

| D181 | (Syllabus Y3) **Workplace scenarios are always difficulty 1**: the best option earns 10 XP, the others less. Big XP comes from code questions. |

| D182 | (Syllabus Y4) **`BigDecimal` is in v1**: a short money-maths part in lesson 2.6 (Exceptions), where the coursework places it, with `double` rounding bugs used for spot-the-bug challenges and the checkout story. |

| D183 | (Syllabus Y6) **Classic forms first, modern Java 25 forms alongside**: lessons teach the course's classic form and show the modern one (compact `void main()`, arrow `switch`, `instanceof` patterns, records) where it fits; challenges use both. Challenges never mark valid Java 25 code as a bug (e.g. statements before `super(...)` that do not touch the object). |

| D184 | (Syllabus Y7) **Workplace scenarios are tied to the story**: each follows the story at that point and keeps its departments, so reputation feeds the next beat. The author asked for **special attention** here: scenarios and their beats get a dedicated continuity review before the author's own review. |

| D185 | (Syllabus Y8) Within a lesson, challenges run **easy to hard, with the workplace scenario placed in the middle** of the run. |

| D186 | (Story S1) The company is **Marrowby & Teale**, a 1979 mail-order catalogue business turned online homewares retailer. Replaces the drafter's "Hollowell & Finch", which is too close to the real store hollowayfinch.com (found by the author). No `.com` site found for the name or its "and" spelling; a proper trademark check is still due before the repo goes public. |

| D187 | (Story S2) The player's department is **Checkout Engineering**, working out of **the Annex**. |

| D188 | (Story S3) Characters: **Ruth Adeyemi** (mentor, the AI tutor's persona), **Sunniva Brekke** (Security), **Barty Nwosu** (Operations), **Gavin Thorne-Ellery** (Management). |

| D189 | (Story S4) **Ruth is a woman in her late fifties** who has been at Marrowby & Teale since the catalogue days; calm, dry voice. Only the player is genderless (D129). |

| D190 | (Story S5) Buildings: chapter 1 → **the Annex** (your team), chapter 2 → **the Depot** (Operations), chapter 3 → **Head Office** (Management). Security's **Gatehouse** is a coming-soon building; Sunniva appears in every chapter. |

| D191 | (Story S6) Coming-soon buildings: **the Greenhouse** (Spring), **the Archive** (databases and JPA), **the Gatehouse** (security), and **the Lab** (Spring AI and MCP, the coursework's Week 10, which the coverage audit found unaccounted for). |

| D192 | (Story S7) **The intro scene and chapter 1's opening beat stay separate**, played back to back as one first morning: the intro (Head Office lobby, Gavin) once during onboarding; C1-B1 (the Annex, Ruth) when lesson 1.1 is first opened. |

| D193 | (Story S8) **Testing out:** the player skips a chapter's start and mid-chapter beats but sees its end beat; the next chapter's start beat plays its recap line. When one test-out passes several chapters, every passed chapter's end beat plays in order, back to back, each with its building's restoration. |

| D194 | (Story S9) Reputation has **three bands per department: Wary, Neutral, Trusted** (Trusted = the badge threshold, D70). Neutral uses default lines; Wary and Trusted get alternative lines on **7 of the 13** chapter beats. Band thresholds are set in the design. |

| D195 | (Story S10) Running joke: **the job advert said "Checkout Lead", HR's system says "Intern"**, explaining why the player starts at Intern. Referenced lightly (intro, C3-B5); never played as mistreatment. |

| D196 | (Story S11) When no AI model is reachable, the mentor panel shows **"Ruth is in a meeting. Gerald is available, if you want to talk it through with him."** (Gerald is the Annex rubber duck, a nod to rubber duck debugging), with a small plain "AI tutor unavailable" note underneath so testers know the AI is down. |

| D197 | (Story S12) Material flavour text: **Rubber Ducks are "Gerald's cousins"**, **Coffee Beans come from the Annex coffee machine**. Item descriptions only; no story beat depends on alchemy. |

| D198 | (Story S13) The fictional payment provider is **TallyBird**. Replaces the drafter's "PayPlume" (payplume.com is a live site). `tallybirdpay.com` does not resolve and `tallybird.com` is a parked domain for sale; a proper trademark check is still due before the repo goes public. |

| D199 | (Story S14) **One visible repair per lesson passed**, full restored look at the Performance Review. Repairs are prop layers added or removed on the same building (Kenney pieces plus Blender props), not separate full drawings. |

| D200 | (Story S15) **Performance Review scenarios ask for the player's recommendation**, not a decision, because the story is linear (Req 11.4). The advice moves reputation; the end beat shows the decision the characters actually made. C2-B4's alternative lines follow Operations reputation only and never refer to the specific advice given. |

| D201 | (Q116, closed by description instead of a clip) **The roll's reference, in the author's words (Silkroad Online):** an alchemy box where you place the item and materials and press **Fuse**; a glow animation starts on top of the item. **Success:** the glow sweeps again from left to right, then a bright visual effect "seals in" the new level. **Failure:** a puff of purple dust degrades the item, and instead of the bright effect the screen goes dark. Captured in Req 28.2–28.6. |

| D202 | (Q201) **Apply all three priorities** of the coursework coverage audit (`.agents/tasks/coverage-check/report.md`) to `docs/syllabus.md`: decision fixes, the ~25 missing core-Java topics, and housekeeping (wrong pointers, stale open questions, challenge-writer cautions). No new lessons; minor topics in full lessons may be a concept-summary mention, with a challenge where they make a good spot-the-bug. |

## How the project is built (2026-11)

| # | Decision |
|---|---|
| D203 | **Code is generated by agents; the author learns it.** Every feature task in `tasks.md` gets a paired **learn** task: the building agent writes a short walkthrough (what the code does, why it is done this way, what breaks if it changes), the author gets explain-it drills on it in the java-dojo style, and the feature only counts as done when the author can explain it. The author will confirm the instructor's policy on AI-generated code before building. |

## Art pipeline (asset plan review, 2026-11)

Source: `.agents/tasks/asset-plan/report.md`.

| # | Decision |
|---|---|
| D204 | (Art 1) **The campus is built from Kenney's 3D kits** (City Kits Commercial / Suburban / Industrial / Roads, plus Factory, Car and Furniture Kits), **all rendered through one Blender rig** together with the custom props: orthographic camera X 60° / Z 45° (2:1), 512×512 transparent canvas, 128×64 px per tile, Standard view transform, flat shading, no outlines (exact values measured from real Kenney files first). The 2014 2D Isometric Tiles family is not used, so the two families never mix. Repair stages (D199) are separate renders of the same scene. **Refines D28 and D44:** "Kenney isometric packs" means these 3D kits rendered to isometric sprites, and "Kenney's city builder pack" means the City Kits (the City Builder starter kit is built on them). |
| D205 | (Author, revises the download note in D204) **Agents download Kenney packs as needed.** Kept polite and narrow because Kenney's pages reserve text-and-data-mining (`noai`, `tdm-reservation`): fetch only the specific pack ZIPs a task needs, one at a time from each pack's own download link, never crawl or bulk-scrape the site, and never use the material for model training. The assets themselves are CC0. Record each pack in the credits list. |
| D206 | (Art 2, **revises D28's "characters … not 3D"**) **Walking characters are Kenney's 3D Mini Characters rendered through the Blender rig**: walk and idle in 4 isometric directions (about 288 frames for 8 characters, automated). Requires the pack to include a walk cycle; check on download, and if it does not, raise it before building one. Portraits stay 2D (Art 3). |
| D207 | (Art 3) **Portraits are assembled by an agent from Kenney's 2D Modular Characters parts** (heads, hair, shirts, face parts) plus simple drawn props for each character's signature items from `docs/story.md`, with expressions (neutral, pleased, worried) modelled on Kenney's Shape Characters sets. 12 portraits in total. **Ruth is made first as a pilot** for the author to judge; if it reads as clip art, switch to 3D close-ups or hand-drawing before making the other 11. |
| D208 | (Art 4, **refines D109**) **Short jingles (under 3 seconds) are allowed for big moments only**: level-up, a new title band, and enhancement successes at +10 and above (Kenney Music Jingles, CC0). Never looping, no background music, silenced by the same mute toggle. |

## Content approval

| # | Decision |
|---|---|
| D209 | **The author approved `docs/syllabus.md` and `docs/story.md`** as revised (main at 6fe88b1). This satisfies Req 4.7: challenge writing may start. |

## Seed blog posts (docs/blog/README.md open questions)

Resolved by the agent from earlier decisions (author may veto any):

| # | Decision |
|---|---|
| D210 | (Blog 2, 5, 6, 7, 8, 9) Publication dates are set when the author approves the posts, with the Destiny post dated one day earlier; post numbers (17 lessons, 140 challenges) are updated whenever syllabus totals change; the AI mentor paragraph stays because the AI bonus is in scope (D9); one bundled campus render is the Open Graph image for all posts in v1, set by the template; small story hooks in public posts are fine; the money post keeps pounds and VAT to match the British setting. |
| D211 | (Blog 1, 3) Blog and concept-page URLs (`/register`, `/blog/<slug>`, `/learn/<lesson-slug>`) and the camelCase front matter loaded as-is are **handed to the design alignment pass**; posts are updated if the design picks otherwise. |

| D212 | (Blog 4) **The public website does not mention the bootcamp or the school**; it reads as a real product. The bootcamp final-project context goes in the repository README. |

| D213 | The author tested the enhancement-roll prototype (`prototypes/enhancement-roll/`, main 009d854) by hand: "works very well", and he likes the tuning panel and **Copy tuning as JSON**. Final tuning values are pending his feedback (Req 28.10); until then the prototype's defaults stand. |

## Design open questions (design.md §27)

| # | Decision |
|---|---|
| D214 | (Design Q35, agent-applied under D212) The three public concept texts that referred to the course (lessons 2.3, 2.5, 3.1 in `docs/syllabus.md`) are reworded to stand alone, using the design's proposed wording. No allowlist. |

| D215 | (Design Q2) **Asking the AI mentor about the current challenge before the first answer forfeits that challenge's first-try bonus**, like the written hint; the mentor panel says so before the player asks. |

| D216 | (Design Q3) **A workplace scenario's reputation changes and Story Points count only the first time a player answers it**; replays still award its XP at the 25% replay rate. |

| D217 | (Design Q22) **No farming by failing on purpose:** in lesson and test-out runs, a correct answer to a challenge the player already answered correctly in an earlier run, and a scenario already answered in an earlier run, earn 25% of their XP (same factor as a replay, not stacked). The first correct answer to a challenge always earns full XP. Scenario Story Points are paid only on the first answer (D216). Review runs are exempt. The level curve stays flattened so v1 still lands at level 12–15 (D179). |

| D218 | (Design Q23) **Reduced-rate XP (×0.25: replays and D217 repeats, including practice answers and scenarios) is capped at 200 XP per player per Madrid day.** Answers past the cap are graded and recorded with 0 XP, the response says the cap was reached, they still count toward the streak, and they do not move the Weekly XP tie-break time. Full-rate XP (first correct answers, reviews, community solves) is uncapped. The cap is configuration. |

| D219 | (Design Q4) Community rewards: (a) the author's 200 Story Points are paid only for a challenge's **first** approval, not for approved revisions; (b) solvers earn XP and Story Points only on their **first** correct solve of each community challenge; (c) the normal per-challenge rate is 6 Story Points (a 40-point lesson pass over about 6 gradable challenges), so community solves pay **3**. |

| D220 | (Design Q5) **One review session per Madrid day, of up to 10 challenges, oldest wrong answers first**; afterwards the Review node shows "come back tomorrow". |

| D221 | (D207 pilot judged) **The pilot passes, in its alternative form: Ruth with her reading glasses low on her nose** ("a level look over the glasses"), not pushed up on her head. The author: "it's clear she's a woman in her late fifties". The Modular Characters approach is confirmed for all 12 portraits; the committed pilot and Ruth's recipe switch to the glasses-low version. |

| D222 | (Design Q10) **"Employee of the Week" goes to the top 3 of the Weekly XP board as published**, so opted-out players cannot win it; a repeat winner keeps one badge with a count ("×3"). |

| D223 | (Design Q11) **A Performance Review passed by test-out pays exactly what it pays in order**: its XP, its pass Story Points and its Coffee Bean drop. Only the skipped lessons pay nothing (26.5). |

| D224 | (Design Q21) **Milestones are evaluated normally after a test-out** and grant their badges, titles and Story Points; they reward the state reached, not the skipped lessons themselves. |

| D225 | (Design Q16) **Streak milestone Story Points and the Lucky Commit pay every time a streak reaches 3, 7, 14 or 30 days**, including after a broken streak; streak badges are milestones granted once. |

| D226 | (Design Q24) **Wrong answers in a failed test-out stay in the review pool** (a deliberate second exception to 5.10); the memorising risk is accepted for v1. |
| D227 | (Portraits) **Corrects the first version of this entry**, which misread the author's "yes to all" as a request to change the portraits; he meant the remaining design questions (D228). The 12 portraits on `main` (7aa3631) are **kept as they are**. The reviewer's taste notes (Ruth's textured hair vs the D221 pilot, Sunniva's female read and fleece shade, shared sweat-drop "worried", Barty's busy portrait and mouth, blob hands, little visible age difference) remain available if the author wants changes later. |

## Design questions accepted in bulk ("yes to all" for the rest, 2026-12)

| # | Decision |
|---|---|
| D228 | The author accepted the design's proposed answer for **every remaining open question in design.md §27**: **Q1** extra status codes `202`, `405`, `413`, `503` allowed where correct, `201` without `Location` for login sessions and problem reports; **Q6** field rules on every save, structural rules on publish and on saves of published content; **Q7** sessions also end 30 days after login; **Q8** a password change ends all other sessions, a completed reset ends all; **Q9** audit entries refer to players by id only, acting admin's username kept, privacy page says admin actions are logged permanently; **Q12** fill-in-the-blank trims leading/trailing whitespace, case-sensitive, one blank per challenge; **Q13** registration keeps `409` for a taken email, limited by the registration rate limit; **Q15** demoting an admin creates a fresh player profile (and a non-reserved username), promotion keeps the profile hidden; **Q17** after 5 failed logins, one attempt per minute for 15 minutes; **Q18** the balance's player-behaviour assumptions accepted for v1, re-run with real data after launch; **Q20** accept Spring Session and one-time-token storage trade-offs instead of custom credential code; **Q25** the three session routes (refresh, logout, log out everywhere) are cookie-authenticated, the documented exception to 3.2; **Q26** keep the royalty cap of 10 per challenge per day, no per-author cap; **Q27** keep `MessageWindowChatMemory` with the deprecation confined, migration noted in Future Work; **Q28** promoted challenges render attribution from the live community entry, so deletion shows "a former player"; **Q29** a Rubber Duck is refused for `+1`–`+3` targets (`400 DUCK_NOT_APPLICABLE`); **Q30** a placed Rubber Duck is spent on every attempt, success or failure; **Q31** one global pair of reputation thresholds (Trusted +2, Wary −2); **Q32** scenario option XP: best 10, good 7, poor 3; **Q33** Phaser 3.90.0 for both scenes (matches the approved prototype); **Q34** the quick roll's failure keeps the prototype's small puff with no darkened screen. Together with D215–D226 this closes every §27 question. |

## Teaching staff and naming (2026-12)

| # | Decision |
|---|---|
| D229 | **Brief prerequisite settled by the author with his tutor:** the UML class diagram is submitted as an **attachment in the repository** for the tutor to check; no separate presentation of the idea is needed. |

| D230 | (tasks.md entry 13 / author task A-18, Option A) **The product is renamed from "Destiny" to "Marrowby & Teale"** everywhere it appears: user-visible text, specs, docs, blog posts, prototype, art and credits. The in-story company and the product now share the name: the site is Marrowby & Teale's own learning academy, where the player is the new hire. Machine names use **`marrowby-teale`** (repository, project folder `java-dojo\marrowby-teale`, spec folder, slugs, Bruno folder) and **`marrowbyteale`** where a hyphen is not allowed (Java package `com.marrowbyteale`, `marrowbyteale.*` config keys, `MARROWBYTEALE_*` environment variables, cookie, database user). `DECISIONS.md` keeps its history as written: entries before D230 still say "Destiny". The trademark check (A-13) now covers Marrowby & Teale as the product name. |

## Build-plan questions (tasks.md "Questions for the author")

| # | Decision |
|---|---|
| D231 | (Plan 1) **Learn sign-off gating:** a task that changes X's code waits for X's learn sign-off (X-L); a task that only calls X may start once X's walkthrough and drills are written; every learn task of a phase is signed off before that phase's last task merges. |

| D232 | (Plan 2, author chose Option B) **The GitHub repository is public from the start** (`leonardojpeg/marrowby-teale`), created together with the GitHub Projects board before building starts. Refines D8. The trademark check (A-13) no longer gates going public; it remains advisable. |

| D233 | (Publish, Option A) **Ironhack's verbatim brief is removed from the whole git history before the first push** and kept outside the repository (author's copy: `C:\Users\leonacue\java-dojo\ironhack-final-project-brief.md`). Older entries that cite `docs/ironhack-brief.md` refer to that copy. Rewriting the history gives every commit a new id, so commit ids quoted before D233 (in chat and in this log) no longer resolve; a full backup of the pre-rewrite history is at `C:\Users\leonacue\java-dojo\destiny-before-history-rewrite.bundle`. This answer is also the author's go-ahead to create the public repository and push `main` (D232). |

| D234 | (Plan 4) **Drills live in the same file as their walkthrough**, `docs/learn/<task-id>.md`, with model answers hidden in `<details>` blocks (java-dojo's recall-first style), public with the repository. |

| D235 | (Plan 5) **The offensive-words list is the English list of LDNOOBW** ("List of Dirty, Naughty, Obscene, and Otherwise Bad Words", CC BY 4.0), credited in `CREDITS.md`; admins can force-rename a player caught by mistake (D146). The common-passwords list is SecLists' 10 000 most common (MIT), as design §6.3 says. |

| D236 | (Plan 6) **CI is GitHub Actions**, running `./mvnw -B verify` on every push and pull request (P1-07); its status badge goes in the README. Only the workflow file is written by an agent. |

| D237 | (Plan 7) **The presentation is a Marp Markdown source plus its exported PDF** in `docs/presentation/` (P10-14), 7–11 slides; visuals may be polished at the end if Marp's look is too plain. |

| D238 | (Plan 8) **All nine migrations (V1–V9) are written in the first migration task (P1-06).** Until the first release, schema mistakes are fixed inside V1–V9 as separate `solo` commits followed by `SchemaMigrationIT` and a "run `docker compose down -v`" note; after the first release every change is a new `V10+` migration marked `solo`. Note: the repository is already public (D232), so the trigger that tasks.md named (A-14, "repository goes public") is read as "the first release". |

| D239 | (Plan 9, Option B; author: "no feedback from tutor just make it happen") **Building starts now; nothing waits for the tutor.** The class diagram is still published in the repository for the tutor (D229, P0-01), and any feedback is folded in when it arrives. Also unblocking Phase 1: A-01 (instructor's AI-code policy) is waived by the author ("ignore the instructor message"); A-13 (trademark checks) no longer gates anything (D232); A-04's repository exists, public (D232), and only the board remains. |

## Presentation (2026-12, presenting the next day)

| # | Decision |
|---|---|
| D240 | The presentation's **"Big Mistake" slide is the name clash**: the first company name, "Hollowell & Finch", was almost identical to a real online store (the author caught it himself), and the payment provider's first name, "PayPlume", was a live website. Lesson: check names against the real world before building on them. The author rejected "designing too much" as a mistake: the brief only needs an MVP and the full design was intended to go beyond it. |
| D241 | **About Me slide facts (from the author):** from Venezuela, living in Spain for 10 years; favourite programming language is C; loves Korean grind-heavy MMORPGs (the root of the alchemy system: Silkroad Online / BDO); likes driving to the Costa Brava beaches in summer. Presentation deadline about 09:00 on Saturday 12 Dec 2026. |
| D242 | (Art toolchain, revises design §2 and tasks.md A-05) **The art pipeline renders with Blender 5.3**, the version installed on this machine (`C:\Program Files\Blender Foundation\Blender 5.3\blender.exe`), instead of 4.5 LTS. Every render records the exact Blender version in `art/outputs.json`, so a later change of version stays traceable. A-05 is done. |
| D243 | (AI bonus, presentation night) **The AI mentor uses OpenAI with a key the author's tutor gave him**, stored only as `OPENAI_API_KEY` in the git-ignored `.env` at the repository root (which `application.yml` imports as properties). Never in code, logs, slides, README or chat. GitHub CI has no key and tests the "AI unavailable" path (D196). Local Ollama stays the design's default for the future Docker demo (D25). |

## Open

| # | Question | Notes |
|---|---|---|
| Plan | tasks.md "Questions for the author" entries 10–12, 14–22 | Asked one at a time in chat; the plan follows each proposed answer meanwhile |
| Docker | Docker is not installed on this machine; P1-05, P1-06 and every Testcontainers IT need it | Author action |
| Board | Creating the GitHub Projects board needs the `project` scope on the `gh` login | Author action: `gh auth refresh -s project` |

| Q25 | The other points added during the requirements draft (disabled accounts, self-delete, admin self-protection, content removal keeps progress): approve? | |
