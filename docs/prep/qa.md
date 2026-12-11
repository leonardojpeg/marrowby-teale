# Likely questions and answers

Questions the instructors are likely to ask after the talk, with short answers to say out loud. Each section follows one row of the final-project rubric, plus the roll, the AI bonus and "what next".

**Check before you go in.** Two parts of tonight's build may or may not reach `main` by the morning: the gameplay pages with the alchemy page, and the AI mentor. Open `docs/presentation-slice-notes.md` on `main` and see whether "Tier 5" (gameplay pages) and "Tier 6" (CI and mentor) are marked done or Future Work. Where an answer below has two versions, say the one that matches the build.

What the MVP simplifies compared with the full design, so you can name it calmly as Future Work:

- **Login:** stateless Bearer JWT only, valid 60 minutes, no refresh and no logout route. The design adds a long-lived Spring Session login next to short 15-minute tokens.
- **Running it:** a local MySQL 8.4 started by `scripts/local-mysql.ps1`, no Docker. The design runs the app, MySQL, a local Ollama model and a mail catcher with one Docker Compose command.
- **Campus:** no Phaser campus scene yet. If the gameplay pages landed, the roadmap is a plain HTML list.
- **Also Future Work:** rate limiting, password reset by email, the audit log, badges and milestones, community challenges, the blog, the weekly XP board.

## REST API and CRUD

**1. Which routes cover the four CRUD actions?**
The admin content routes do: chapters, lessons, challenges and shop offers each have GET, POST, PUT and DELETE, and shop offers also have a PATCH to switch an offer on or off. So it is full CRUD on four resources, not one. Players have their own routes too, like buying from the shop and reading their inventory.

**2. Why does a create answer 201 with a `Location` header?**
201 means "a new resource was created", and `Location` tells the client where it lives, for example `/api/admin/chapters/7`. Login answers 201 as well, because it creates a new session for the client, which here is the access token.

**3. When do you use PUT and when PATCH?**
PUT replaces the whole resource, so the admin sends the full chapter or challenge. PATCH changes one field: the shop offer's `active` flag. That way a small change does not need the whole body.

**4. How do you validate input?**
Every request body is a Java record with Bean Validation annotations, checked with `@Valid` in the controller. Rules that need more than one field live in `ContentValidator`, for example "a multiple choice challenge has exactly one correct option". The database has `CHECK` and unique constraints as a last line, and admin requests with an unknown JSON field are refused.

**5. What does an error look like?**
Every API error uses one format, RFC 9457 problem details, with our own `code` such as `SLUG_TAKEN` or `INSUFFICIENT_STORY_POINTS`. A 400 also lists each bad field with a message. A 500 never shows the exception text, only a request id I can look up in the log.

**6. What happens when you delete something that players already used?**
A chapter or lesson with player progress is archived instead of deleted, so nobody loses progress. A shop offer that was already bought is deactivated, so purchase history still points at it. Otherwise DELETE really deletes and answers 204.

**7. How did you test the routes?**
With a Bruno collection that has a request for every route, run from the command line with `scripts/run-bruno.ps1`. Each request checks the status and the key fields, and it runs twice in a row without failing. A unit test, `BrunoCoverageTest`, fails the build if a route has no Bruno request.

## Models, relationships and JPA inheritance

**8. Where is inheritance, and which strategy did you pick?**
There are two families. `Challenge` has six subclasses, one per challenge type, and uses `SINGLE_TABLE`. `Reward` has `Badge`, `Title` and `DeskItem` and uses `JOINED`. They get different strategies because they are read in different ways.

**9. Why `SINGLE_TABLE` for challenges?**
Challenges are almost always read without caring about the type: "give me this lesson's challenges in order". With one table that is one query with no joins, and every foreign key points at one table. The price is nullable columns for the subclass fields, so `ContentValidator` and MySQL `CHECK` constraints per type make sure the right fields are filled.

**10. Why not `JOINED` or `TABLE_PER_CLASS` for challenges?**
`JOINED` would join seven tables just to load one lesson. `TABLE_PER_CLASS` is worse: a foreign key cannot point at six tables at once, and polymorphic queries become `UNION ALL`.

**11. Why `JOINED` for rewards?**
Rewards are a small catalogue, so the join costs nothing, and they are mostly read by their real type. With `JOINED`, `owned_desk_items` and `shop_offers` point at the `desk_items` table itself, so the database guarantees an owned desk item is really a desk item. Columns like a desk item's slot can also be `NOT NULL`, which `SINGLE_TABLE` would not allow.

**12. Why is there no `User` → `Player` / `Admin` inheritance?**
An admin can change a user's role, and JPA cannot change the class of a stored entity. So there is one `User` with a `role` field, and the game state lives in a separate `PlayerProfile` that shares the user's id through `@MapsId`.

**13. Do you have bidirectional relationships?**
No. Every relationship is declared once, on the side that holds the foreign key, as a lazy `@ManyToOne` or `@OneToOne`. When I need the other direction I ask a repository, for example `findByChapterIdOrderByPosition`. That avoids unneeded two-way links and loading big collections by accident.

**14. Where do you use composition?**
The wallet and the reputation are `@Embedded` value objects inside `PlayerProfile`. Lists like a challenge's options or code lines are `@ElementCollection`s with an order column, owned and deleted with their parent.

## Authentication and role-based authorization

**15. Why Bearer JWT?**
The brief asks for Bearer authentication, and a JWT lets the API stay stateless: the server checks the signature and expiry, with nothing stored per login. I use Spring Security's resource server with an HMAC-SHA256 key, so I wrote no token parsing or signing code myself. Tonight's tokens last 60 minutes with no refresh or logout; the design's 7-day Spring Session login with 15-minute tokens and a refresh route is Future Work.

**16. What is inside the token?**
The issuer, the user id as the subject, and the issue and expiry times. There is no role in it on purpose: the role is read from the database on every request, so if an admin disables or demotes someone it applies at once.

**17. What does 401 mean here, and what does 403 mean?**
401 means "I don't know who you are": no token, a wrong signature, an expired token, or a user who was disabled. It comes with a `WWW-Authenticate: Bearer` header. 403 means "I know who you are, but your role may not do this", for example a player calling `/api/admin/chapters`.

**18. How are the roles enforced?**
There are two roles, `PLAYER` and `ADMIN`, and one URL rule table in `SecurityConfig`. Registration, login and the public profile `GET /api/players/{username}` are open to anyone. `GET /api/me` needs any logged-in user, admins included. The rest of `/api/me/**` and the shop need `PLAYER`, `/api/admin/**` needs `ADMIN`, and any other `/api/**` path is denied. Registration has no role field, so nobody can sign up as an admin. A test, `SecurityMatrixIT`, reads every route from Spring and checks each one with no token, a player token and an admin token.

**19. Can a player read another player's data?**
No. Routes under `/api/me` never take a user id; the player is always the one in the token. Nested ids, like a purchase id, are looked up together with that player's id, and a stranger's id answers 404, so it does not even confirm the row exists.

**20. How are passwords and secrets stored?**
Passwords are hashed with BCrypt, strength 12, and never logged. Secrets like the database password and the JWT key come from a git-ignored `.env` file; the repository only has an empty `.env.example`. If no JWT key is set, the app makes a random one at each start, so restarting logs everyone out.

## Clean code and services

**21. How is the code organised?**
By feature: `account`, `player`, `content`, `learning`, `economy`, `alchemy` and so on, each with the same layers inside. A controller only translates HTTP, a service holds the rules and the transaction, and a repository talks to the database. Shared pieces like the clock, the random source and the error handling live in `common`.

**22. Where is the business logic?**
In services, never in controllers or entities. The pure rules, like the level curve, the XP calculator, the alchemy odds and the answer graders, are plain classes with no Spring in them, so they have fast unit tests with tables of inputs and expected results.

**23. How do you keep the code clean?**
Comments only where they explain a "why", usually naming the design section. No commented-out code and no unused code. Naming follows one convention: singular entities, plural snake_case tables, plural kebab-case paths, camelCase JSON.

## Documentation and diagrams

**24. Where is the documentation?**
The README has every section the brief asks for, plus a licence (MIT) and badges. The class diagram and the use case diagram are in `docs/diagrams`, as Mermaid source with rendered images. Every decision is logged with a number in `DECISIONS.md`, and the full requirements, design and task plan are in `.kiro/specs`.

**25. Does the class diagram match the code?**
There are two. The full design diagram shows the whole planned system in five views and was committed before any code. The README shows a smaller slice diagram drawn from the entities that exist on `main` today, so that one matches the code.

## Project management

**26. How did you plan the work?**
I wrote it spec-first: requirements, then the design, then a task plan split into phases P0 to P10, with every task sized to one day. The tasks are on a GitHub Projects board with milestones per phase and coloured labels by kind and by area. Commit messages carry the task id, so a commit links back to its task.

**27. Is everything on the board done?**
The MVP tasks for tonight are done. The full plan is much bigger than an MVP on purpose, so the rest is clearly marked as Future Work and is also listed in the README. *(Check the board before the talk so its state matches this answer.)*

**28. Did you use AI to write the code?**
Yes, the code was generated by AI agents from my design and task plan. The design decisions, the game rules and the content review are mine. In the full plan every feature is paired with a learn task, a walkthrough and drills in `docs/learn`, so I can explain each one. For tonight's MVP backend, `docs/learn` already has seven walkthroughs with drills: project and config, the data model, security, REST and validation, services and game rules, the seed, and tests and Bruno. Walkthroughs for the gameplay pages and the remaining features are Future Work.

## Git workflow

**29. How did you use Git?**
Feature-branch workflow: one branch per piece of work, like `feat/backend-core` or `docs/readme`, merged into `main` with `--no-ff` so each branch stays visible as a merge commit. Commits follow Conventional Commits, like `feat(P2-05): add registration`. I used separate worktrees so several branches could be built at the same time. The early history is mostly planning: specs, decisions and the lesson content, all written before the first line of code.

## The enhancement roll

*If the alchemy page is not in the build, say: "The roll you see is my approved prototype, which decides in the browser. In the product the server decides it, and that server code is on my Future Work list." Then give the answers below as the design.*

**30. How do you make the roll fair?**
The server decides, never the browser. `EnhancementService` rolls with a `SecureRandom`-backed source: a number from 0 to 9 999 is compared with the chance in basis points. `java.util.Random` is not used for the roll, because its next numbers can be predicted from earlier ones. I only use a seeded `java.util.Random` for shuffling answer options, where I want the same order every time and nothing is at stake.

**31. Why is the outcome decided before the animation?**
If the browser decided, a player could reload or edit the page until they win. So the browser sends the request, the server saves the result, and only after the 201 does the animation play the stored result. Reloading, closing or skipping the animation cannot change it.

**32. What happens in that one transaction?**
It locks the player's profile row with `SELECT … FOR UPDATE`, locks the item, checks the materials and that the chance the player saw is still right, spends the materials, rolls, applies the result and saves an `EnhancementAttempt`. If anything fails, everything rolls back, so materials are never spent without a result. The lock also means two tabs cannot spend the same Coffee Beans twice.

**33. What are the rules of a roll?**
From +1 to +3 a failure only costs the materials, from +4 to +9 it resets the item to +0, and from +10 to +15 it destroys it. A Rubber Duck saves the item once, a Lucky Commit adds half the base chance, and each failure adds a failstack that raises the next chance until a success. The chance falls from 95% at +1 to 3% at +15, never above 99%, and it is computed in integers so there are no rounding surprises.

## The AI bonus

**34. Did you do the AI bonus?**
*If the mentor is in the build:* Yes, a mentor in the lesson page, played by Ruth from the story, using Spring AI with OpenAI. She gets the question and the player's message but never the answer key, so she cannot give it away. Without a key it answers in character, "Ruth is in a meeting", and the rest of the app keeps working.
*If it is not:* Not in tonight's build. It is fully designed: a mentor with chat memory and tool calling, and an AI pre-check for community challenges. It is on my Future Work list.

## What would you do next

**35. What would you build next?**
First the parts of the design I simplified: the Spring Session login with refresh and logout, and the one-command Docker demo with a local Ollama model, so anyone can clone and run it. Then anything from tonight's plan that did not land, like the server-side roll or the mentor. Then the Phaser campus map, the full AI mentor with tool calling, and rate limiting.

