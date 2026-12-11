# Learn files

Agents write the code of Marrowby & Teale; the author learns it (D203, design §24.6). Every feature task, and the build, configuration and test tasks the author must explain in the presentation, has a learn task `<task-id>-L` directly after it. The building agent writes `docs/learn/<task-id>.md` from [`TEMPLATE.md`](TEMPLATE.md): what the code does, why it is done this way, what breaks if it changes, explain-it drills with hidden model answers, and the author's sign-off.

A learn task is done when the author has answered the drills in a session with an agent, the agent has checked the answers against the model answers and walked through any wrong ones, and the author's sign-off is committed. Only the author can close a learn task, and a feature task counts as done on the board only when its learn task is done too.

## Status values

- `walkthrough written`: sections 1–4 are filled in; the drills have not been answered yet.
- `drills done`: the author has answered every drill in a session and the wrong ones have been walked through.
- `signed off`: the author's sign-off (section 5) is committed.

## Index

Add one row per learn file, in task order, when the file is first committed, and update its status as it moves on.

The `MVP-*` files walk through the backend of the presentation slice by area instead of by task, because one area spans several tasks. Their Task column lists the `tasks.md` ids each file covers, and they are ordered by the first of those ids.

| Task | Learn file | Status |
|---|---|---|
| P1-01, P1-02 (local part), P1-03 | [`MVP-project-and-config.md`](MVP-project-and-config.md) | walkthrough written |
| P1-04, P3-02, P7-05, P7-06, P7-07 | [`MVP-rest-and-validation.md`](MVP-rest-and-validation.md) | walkthrough written |
| P2-01, P3-01, P4-06, P5-01 (entities and schema) | [`MVP-data-model.md`](MVP-data-model.md) | walkthrough written |
| P2-04, P2-05, P2-06, P2-09 (`GET /api/me`) | [`MVP-security.md`](MVP-security.md) | walkthrough written |
| P2-14, P3-03, P3-06, P4-07 (catalogue) | [`MVP-seed.md`](MVP-seed.md) | walkthrough written |
| P3-08, P4-01, P5-01, P5-02 (odds), P5-07 | [`MVP-services-and-game-rules.md`](MVP-services-and-game-rules.md) | walkthrough written |
| P10-02, P10-03, P10-05 (economy), P10-07, P10-08 (`GET /api/me`) | [`MVP-tests-and-bruno.md`](MVP-tests-and-bruno.md) | walkthrough written |
