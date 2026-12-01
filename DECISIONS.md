# Decisions log — Destiny

One authoritative record of decisions. Implementation follows this file; nothing is re-decided from memory.

## Settled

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
| D9 | (Q15) The AI bonus is in scope. Provider (OpenAI key or a free local model) still to be chosen. The demo should run on a real website. | 2026-11 |
| D10 | (Q17) All player-facing content, code and docs in English. | 2026-11 |

## Open

Each open question gets an answer here before design starts. Proposed answers are in the chat and in the requirements draft.

| # | Question | Answer |
|---|---|---|
| Q1 | Pass threshold to unlock the next lesson | |
| Q2 | Mastery scale per lesson | |
| Q3 | XP amounts (per challenge, first try, replays) | |
| Q4 | Level curve and level titles | |
| Q5 | Streaks in v1, and how | |
| Q6 | Vanity item types | |
| Q7 | How vanity items are earned (milestones vs currency) | |
| Q8 | Scoring for workplace scenario challenges | |
| Q9 | Hearts / lives for wrong answers | |
| Q10 | Separate content-author role | |
| Q11 | Admin metrics list | |
| Q12 | Which AI features (bonus is in scope, see D9) | |
| Q15b | AI provider: OpenAI key or a free local model | |
| Q18 | "Real website" for the demo: publicly hosted on the internet, or the full site running on this laptop? | |
