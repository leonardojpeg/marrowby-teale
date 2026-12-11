# Learn files

Agents write the code of Marrowby & Teale; the author learns it (D203, design §24.6). Every feature task, and the build, configuration and test tasks the author must explain in the presentation, has a learn task `<task-id>-L` directly after it. The building agent writes `docs/learn/<task-id>.md` from [`TEMPLATE.md`](TEMPLATE.md): what the code does, why it is done this way, what breaks if it changes, explain-it drills with hidden model answers, and the author's sign-off.

A learn task is done when the author has answered the drills in a session with an agent, the agent has checked the answers against the model answers and walked through any wrong ones, and the author's sign-off is committed. Only the author can close a learn task, and a feature task counts as done on the board only when its learn task is done too.

## Status values

- `walkthrough written`: sections 1–4 are filled in; the drills have not been answered yet.
- `drills done`: the author has answered every drill in a session and the wrong ones have been walked through.
- `signed off`: the author's sign-off (section 5) is committed.

## Index

Add one row per learn file, in task order, when the file is first committed, and update its status as it moves on.

| Task | Learn file | Status |
|---|---|---|
