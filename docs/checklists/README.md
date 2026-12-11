# Checklists

The frontend has no JavaScript build, so its behaviour is checked by hand with a written checklist per page, plus an automated accessibility scan with the browser's Lighthouse (design §24.5). Each page task adds its own `docs/checklists/<page>.md` and ticks it against the Compose demo (`docker compose up --build`, a single-seat resource: one task at a time holds it). A page checklist covers at least:

- a keyboard-only pass (every control reachable and usable, focus visible);
- light and dark theme;
- phone width;
- the page's own cases, as listed in its task's "Done when" line.

The run page adds a screen reader pass, and the campus checklist adds the fallback with WebGL disabled. The release check (P10-17) needs every checklist in this folder ticked.

## Page checklists

Added by the frontend tasks in `tasks.md`; a file named by more than one task is extended by each of them.

| Checklist | Written by | What it checks |
|---|---|---|
| `layout.md` | P2-11 | Site layout, theme and error pages |
| `auth-pages.md` | P2-12 | Auth pages and the API client |
| `shared-modules.md` | P8-01 | Shared front-end modules and vendored libraries |
| `landing.md` | P8-02 | Landing, privacy and terms pages |
| `panel.md` | P8-04 | Player panel and the roadmap list view |
| `onboarding.md` | P8-05 | Onboarding page |
| `run.md` | P8-06a, P8-06b, P8-06c | Lesson run page: renderers, feedback, practice round, result screen and sounds |
| `run-helpers.md` | P8-07 | Run page: hint, report and the mentor panel |
| `campus-spike.md` | P8-08 | Campus spike |
| `campus.md` | P8-09, P8-10 | Campus scene: buildings, nodes, states, the fallback, walking, restoration and the signpost |
| `roll.md` | P8-11, P8-12a, P8-21, P9-11 | The enhancement roll against the approved prototype |
| `alchemy-tutorial.md` | P8-12b | The alchemy tutorial and the last onboarding step |
| `shop-desk.md` | P8-13 | Shop and desk pages |
| `leaderboards.md` | P8-14 | Leaderboards page and public profile page |
| `account.md` | P8-15 | Account page and the sprite picker images |
| `community.md` | P8-16 | Community pages |
| `admin-users.md` | P8-17 | Admin pages: dashboard, users and audit |
| `admin-content.md` | P8-18a, P8-18b, P8-18c, P8-18d | Admin content pages |
| `admin-community-blog.md` | P8-19 | Admin pages: community queue, reports and blog editor |
| `sound.md` | P8-20 | Sound check and the Safari fallback |
| `accessibility.md` | P8-22 | Accessibility and theme pass |

## Other checklists

Written by tasks that are not page tasks, kept here so the release check finds them in one place.

| Checklist | Written by | What it checks |
|---|---|---|
| `ai-latency.md` | P6-11 | AI latency on demo-class hardware |
| `exposure-sweep.md` | P10-10 | Exposure and secrets sweep |
| `design-review-conformance.md` | P10-16 | Every design §26 finding and its evidence |
| `release.md` | P10-17 | Release check |
