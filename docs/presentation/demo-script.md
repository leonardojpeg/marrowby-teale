# Demo script (2 minutes)

The talk is 3 minutes of slides, then this 2-minute demo on the "DEMO" slide. Plan A shows the game in the browser. The fallback shows the backend in Bruno and needs only the REST API. Both work on `main`; plan A is the default, and the fallback is there if a page misbehaves.

## Before the talk (10 minutes early)

1. From the repository root, start the database and the app:
   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File scripts\local-mysql.ps1
   mvn spring-boot:run
   ```
   Wait until `http://127.0.0.1:8080/health` answers with `"status":"UP"`.
2. Have the demo password at hand: it is `MARROWBYTEALE_DEMO_PASSWORD` in `.env` (never shown on screen). The demo accounts are `demo_admin`, `demo_player` and `demo_alchemist`, but **login is by email, not username** (D78): `admin@marrowby-teale.local`, `player@marrowby-teale.local` and `alchemist@marrowby-teale.local`.
3. Browser tabs (plan A). Log in inside each tab: the token lives in that tab's `sessionStorage`, so each tab keeps its own account. Do not duplicate a logged-in tab.
   - Tab 1: `http://127.0.0.1:8080/` (landing, logged out).
   - Tab 2: `http://127.0.0.1:8080/play/alchemy`, logged in as `demo_alchemist`.
   - Tab 3: `http://127.0.0.1:8080/leaderboards`, logged in as `demo_alchemist`.
4. Bruno (fallback, and a backup for plan A): open the collection `bruno/marrowby-teale`, select the `local` environment and set `demoPassword` as a runtime or secret variable. Never save it into `environments/local.bru`, which is committed. Do not run `00-setup` before the talk: its register requests use a per-session `runId`, so sending them twice in one Bruno session answers 409.
5. A terminal open at the repository root for `scripts\run-bruno.ps1`.
6. Zoom the browser to 125% so the back row can read it. Close notifications.
7. The run page has an **Ask Ruth** panel (the AI mentor). Without `MARROWBYTEALE_AI_PROVIDER=openai` and an `OPENAI_API_KEY` in `.env` she answers "Ruth is in a meeting. Gerald is available, if you want to talk it through with him." It is not part of the two minutes; use it only if someone asks about the mentor.

Rehearsing changes the demo data: `demo_player` passes lessons and the alchemist's +9 mug can be destroyed. To restore the seeded state, stop the app, drop the local app database (`& "$env:USERPROFILE\mysql\mysql-8.4.9-winx64\bin\mysql.exe" --host=127.0.0.1 --port=3307 --user=root -p -e "DROP DATABASE marrowbyteale"`, root password `MARROWBYTEALE_DB_ROOT_PASSWORD` from `.env`; this deletes only the local demo data), run `scripts\local-mysql.ps1` again and start the app: Flyway rebuilds the schema and the demo accounts are seeded again because no users exist.

## Plan A: the game in the browser

| Time | Do | Say |
|---|---|---|
| 0:00–0:20 | Tab 1: landing page `/`. Click **Log in** (`/login`) and sign in as `demo_player`. | "This is the public site. I log in as a new player." |
| 0:20–0:35 | `/play`: point at level, XP and wallet, then the roadmap list. Click **Play** next to the first lesson, **Hello, checkout** (starts a run: `POST /api/me/runs`, opens `/play/runs/{runId}`). | "The panel shows my level, XP and Story Points. The roadmap unlocks lessons in order." |
| 0:35–0:55 | Answer the first two challenges (`POST /api/me/runs/{runId}/answers`). Get one right; point at the XP gained. | "The browser never has the answer key. The server grades every answer and awards the XP." |
| 0:55–1:10 | Open `/play/shop`. Buy one Coffee Bean for 5 Story Points (`POST /api/me/purchases`); the wallet drops. | "Story Points buy materials and desk items. The server checks the price and the wallet." |
| 1:10–1:40 | Tab 2 (`demo_alchemist`, `/play/alchemy`). Select the **+9 mug**: read out the chance and the destruction risk (`GET /api/me/enhancement-quote`). Press **Fuse** (`POST /api/me/enhancements`). Let the full roll play. If the mug is gone, fuse the **+6 keyboard** only if time allows. | "This is the roll from my slides. The server already decided this result before the animation started." |
| 1:40–2:00 | Tab 3: `/leaderboards`, reload (`GET /api/leaderboards/alchemy`). Point at the alchemist's entry. Switch back to the slides. | "Enhanced items rank on the alchemy board. The code and the docs are on GitHub, linked on the slide." |

If a page fails during plan A, switch to Bruno and continue with the fallback beat that matches the remaining time.

## Fallback: the backend in Bruno

| Time | Do | Say |
|---|---|---|
| 0:00–0:30 | Terminal: `powershell -NoProfile -ExecutionPolicy Bypass -File scripts\run-bruno.ps1`. Point at the green summary. | "This collection calls every route of the API and checks the answers: success, validation, 401 and 403." |
| 0:30–0:50 | Bruno: run the `00-setup` folder (registers players with `POST /api/players`, logs in the admin with `POST /api/sessions`, stores the tokens). Open the register response: **201** and the `accessToken`. | "Registering returns a signed token. Every protected route needs it as a Bearer header." |
| 0:50–1:20 | Bruno, `40-admin-content`: send the create-chapter request as admin (`POST /api/admin/chapters`). Show **201** and the `Location` header. Then send its delete request (`DELETE /api/admin/chapters/{id}`). Show **204**. | "Admins have full create, read, update and delete on the content, with validation on every field." |
| 1:20–1:45 | Bruno, `90-anonymous`: send the request where a player token calls an admin route (`GET /api/admin/chapters`). Show **403** and the problem-details body. | "A player cannot reach admin routes. Errors come back in one standard format." |
| 1:45–2:00 | Send `GET /api/me` without a token. Show **401**. Switch back to the slides. | "And without a token, nothing protected answers. Everything is on GitHub." |
