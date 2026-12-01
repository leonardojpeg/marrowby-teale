# Requirements Document — Destiny

> Status: **DRAFT v0.1, exploration phase.** Items marked **[OPEN Qn]** are waiting on a decision logged in `DECISIONS.md` at the repo root. Design and tasks are not started until this document is approved.

## Introduction

Destiny is a gamified web platform for learning and practising Java, in the style of Duolingo and Khan Academy. Players work through a syllabus (chapters, lessons and challenges) on a roadmap, earning experience points (XP), levels and vanity items as they progress.

The syllabus is wrapped in an original workplace story inspired by *The Phoenix Project*. The player is a new hire brought in to get a struggling department back on track. Most challenges are about code, but some reflect the non-code side of the job: office politics, deadlines and security reviews.

The first syllabus is seeded from the author's own Ironhack Java Backend bootcamp study material (`C:\Users\leonacue\java-dojo`).

The project is the author's Ironhack final project. The constraints in the "Project constraints" section come from the course brief (`docs/ironhack-brief.md`) and are not negotiable.

## Glossary

- **Player**: a registered user who learns on the platform.
- **Admin**: a registered user who manages users, content and the blog, and reads metrics.
- **Visitor**: someone browsing the public site without logging in.
- **Syllabus**: the full ordered learning content.
- **Chapter**: a group of lessons, usually one course topic or week. Each chapter is one arc of the story.
- **Lesson**: a group of challenges on one concept.
- **Challenge**: a single exercise the player answers. It comes in several types (see Requirement 6).
- **Roadmap**: the visual path of chapters and lessons showing locked, unlocked and completed nodes.
- **Story beat**: a short piece of narrative shown before or after a lesson.
- **XP**: experience points earned by completing challenges.
- **Level**: a player rank derived from total XP.
- **Mastery**: a per-lesson rating of how well the player knows it **[OPEN Q2]**.
- **Vanity item**: a cosmetic reward with no gameplay effect, e.g. a badge, title or avatar item **[OPEN Q6]**.

## Requirements

### Requirement 1: Public landing page

**User Story:** As a visitor, I want a landing page that explains what Destiny is, so that I can decide whether to sign up.

#### Acceptance Criteria

1. THE system SHALL serve a public landing page at `/` without authentication.
2. THE landing page SHALL describe the platform and link to registration, login and the blog.
3. THE landing page SHALL be rendered on the server so search engines can index its content without running JavaScript.

### Requirement 2: Registration and login

**User Story:** As a visitor, I want to create an account and log in, so that my progress is saved.

#### Acceptance Criteria

1. WHEN a visitor submits a registration form with a valid username, email and password, THE system SHALL create a Player account and return `201 Created`.
2. IF the username or email is already taken, THEN THE system SHALL reject the registration with `409 Conflict` and a clear message.
3. IF any registration field fails validation, THEN THE system SHALL reject it with `400 Bad Request` and list each invalid field.
4. THE system SHALL store passwords only as a one-way hash (BCrypt), never in plain text or in logs.
5. WHEN a user logs in with valid credentials, THE system SHALL return a signed Bearer token (JWT) with an expiry time.
6. IF the credentials are invalid, THEN THE system SHALL return `401 Unauthorized` without revealing whether the username or the password was wrong.
7. New accounts SHALL always get the Player role. Admin accounts SHALL NOT be creatable through public registration.

### Requirement 3: Roles and authorization

**User Story:** As the platform owner, I want each role to reach only its own features, so that players cannot change content or other users' data.

#### Acceptance Criteria

1. THE system SHALL support at least two roles: `PLAYER` and `ADMIN` **[OPEN Q10: a separate content-author role]**.
2. WHEN a request to a protected API route arrives without a valid Bearer token, THE system SHALL return `401 Unauthorized`.
3. WHEN an authenticated user calls a route their role does not allow, THE system SHALL return `403 Forbidden`.
4. A Player SHALL only read and change their own profile, progress and attempts.
5. Public routes (landing page, blog, registration, login) SHALL stay reachable without a token.

### Requirement 4: Syllabus structure

**User Story:** As a player, I want content organised into chapters and lessons, so that I learn in a sensible order.

#### Acceptance Criteria

1. THE syllabus SHALL be ordered as Chapter → Lesson → Challenge, each with an explicit position in its parent.
2. EACH chapter SHALL have a title, a summary and story beats.
3. EACH lesson SHALL have a title, a short concept explanation and an ordered set of challenges.

### Requirement 5: Roadmap and unlocking

**User Story:** As a player, I want to see my path and unlock new content by passing what comes before it, so that I always know what to do next.

#### Acceptance Criteria

1. THE player panel SHALL show a roadmap of chapters and lessons, each marked locked, available, in progress or completed.
2. WHEN a new player opens the roadmap, THE system SHALL show only the first lesson of the first chapter as available.
3. WHEN a player passes a lesson **[OPEN Q1: pass threshold]**, THE system SHALL unlock the next lesson, and after the last lesson of a chapter, the first lesson of the next chapter.
4. IF a player requests a challenge in a locked lesson, THEN THE system SHALL refuse it with `403 Forbidden`.
5. Players SHALL be able to replay completed lessons **[OPEN Q3: XP for replays]**.

### Requirement 6: Challenges

**User Story:** As a player, I want several kinds of challenges, so that practice is varied and covers the non-code side of the job too.

#### Acceptance Criteria

1. THE system SHALL support at least these challenge types: multiple choice, predict the output, spot the bug, fill in the blank, and workplace scenario (office politics, deadlines, security reviews).
2. THE system SHALL grade every answer on the server. Correct answers SHALL NOT be sent to the client before the player has submitted.
3. WHEN a player submits an answer, THE system SHALL record the attempt and return whether it was correct, an explanation, and the XP earned.
4. Workplace scenario choices SHALL be scored **[OPEN Q8: scoring model]**.
5. THE system SHALL NOT compile or run player-written code in the first version. Code execution is listed under Future Work because it needs a container sandbox.

### Requirement 7: Experience points and levels

**User Story:** As a player, I want to earn XP and level up, so that I feel my progress.

#### Acceptance Criteria

1. WHEN a player answers a challenge correctly, THE system SHALL award XP **[OPEN Q3: XP amounts]**.
2. THE system SHALL derive the player's level from total XP **[OPEN Q4: level curve and titles]**.
3. WHEN an attempt raises the player's level, THE system SHALL say so in the submission response so the UI can celebrate it.

### Requirement 8: Mastery

**User Story:** As a player, I want to see how well I know each lesson, so that I know what to review.

#### Acceptance Criteria

1. THE system SHALL keep a mastery rating per player per lesson **[OPEN Q2: mastery scale]**.

### Requirement 9: Streaks

**User Story:** As a player, I want a daily streak, so that I keep a practice habit.

#### Acceptance Criteria

1. **[OPEN Q5: whether streaks are in the first version and how they work]**

### Requirement 10: Vanity items

**User Story:** As a player, I want to earn cosmetic rewards and show them off, so that progress feels rewarding.

#### Acceptance Criteria

1. **[OPEN Q6: item types; Q7: how they are earned]**
2. Vanity items SHALL NOT affect grading, unlocking or XP.

### Requirement 11: Story

**User Story:** As a player, I want a story around the lessons, so that learning feels like a career rather than a worksheet.

#### Acceptance Criteria

1. THE system SHALL show a chapter's story beats at defined points (chapter start, lesson end, chapter end).
2. THE story, company and characters SHALL be original works, inspired by but not copied from *The Phoenix Project*.
3. The first version SHALL be linear. Branching story paths are Future Work.

### Requirement 12: Player panel

**User Story:** As a player, I want a personal panel after logging in, so that I see my progress and pick up where I left off.

#### Acceptance Criteria

1. THE player panel SHALL show the roadmap, current level and XP progress to the next level, mastery per lesson, and earned vanity items.
2. THE player panel SHALL offer a "continue" action that opens the next available lesson.
3. A player SHALL be able to view and edit their own profile (display name, avatar, equipped title).

### Requirement 13: Admin panel — users and metrics

**User Story:** As an admin, I want to manage users and see platform metrics, so that I can run the platform.

#### Acceptance Criteria

1. An admin SHALL be able to list, search, view, update (including role and enabled status) and delete user accounts.
2. An admin SHALL NOT be able to delete or demote their own account.
3. THE admin panel SHALL show at least: total players, new registrations over time, active players over time, lesson completion rates, and the challenges with the lowest success rate **[OPEN Q11: final metric list]**.

### Requirement 14: Admin panel — content management

**User Story:** As an admin, I want to create and edit the syllabus, so that content can grow without code changes.

#### Acceptance Criteria

1. An admin SHALL be able to create, read, update and delete chapters, lessons, challenges and story beats.
2. THE system SHALL validate content on save (required fields, a valid correct answer for the challenge type, unique positions within a parent).
3. IF content that players have attempts against is deleted, THEN THE system SHALL handle it without corrupting player progress **[design decision]**.

### Requirement 15: Blog

**User Story:** As the platform owner, I want a public blog, so that the site attracts search traffic.

#### Acceptance Criteria

1. THE system SHALL serve a public blog index and one page per post, without authentication.
2. EACH post SHALL have a unique URL slug, a title, a meta description, a body, a publication date and a published/draft status.
3. Blog pages SHALL be rendered on the server, with a unique `<title>`, a meta description and a canonical URL per page.
4. THE system SHALL serve `sitemap.xml` listing the landing page and every published post, and a `robots.txt`.
5. Draft posts SHALL NOT be publicly reachable.
6. An admin SHALL be able to create, read, update and delete posts.

### Requirement 16: API quality

**User Story:** As a developer, I want a consistent REST API, so that it is easy to use and test.

#### Acceptance Criteria

1. THE API SHALL follow REST conventions: plural resource nouns, correct HTTP methods and status codes (`200`, `201` with `Location`, `204`, `400`, `401`, `403`, `404`, `409`).
2. THE API SHALL validate input on every route that accepts input and return a consistent error body.
3. Every API route SHALL be covered by a request in a Bruno collection committed to the repository.

## Project constraints (from the Ironhack brief)

1. Java and Spring Boot backend with full CRUD, including at least one GET, POST, PUT/PATCH and DELETE route.
2. At least three models in a parent/child relationship using a JPA inheritance strategy, with the choice justified in the design.
3. MySQL database managed through JPA.
4. Bearer authentication with Spring Security, plus role-based authorization.
5. Public GitHub repository, multiple commits per day, feature-branch workflow.
6. UML class diagram made before building, included in the README and approved by the teaching staff.
7. Tasks created up front in a project management tool.
8. README sections: Description, Class Diagram, Setup, Technologies Used, Controllers and Routes structure, Extra links, Future Work, Resources, Team members, plus license and badges.
9. A 5-minute presentation (7–11 slides) committed to the repository.

## AI features (bonus, in scope)

The AI bonus is in scope (DECISIONS D9). The provider is not chosen yet **[OPEN Q15b]**. Candidate features, to be decided after the core is planned **[OPEN Q12]**: a mentor character with chat memory, hints produced by tool calling over the player's own attempts, and AI grading of "explain this code" answers.

## Out of scope for the first version (Future Work)

- Compiling and running player-written code (needs a container sandbox).
- Branching story paths.
- Payments, subscriptions, social features (friends, comments).
- Native mobile apps.
