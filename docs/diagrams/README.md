# Diagrams

Marrowby & Teale is a gamified web platform for learning Java: players work through short lessons and challenges set in a story at a fictional company, and earn XP, levels, Story Points and desk items they can enhance. It is one Spring Boot application with a MySQL database, a REST API, server-rendered Thymeleaf pages and two Phaser canvas scenes, built as an Ironhack final project.

This folder holds the UML class diagram and the use case diagram for the tutor's check (D229). The Mermaid code blocks in the two Markdown files are the only source; the images in [`rendered/`](rendered/) are generated from them. GitHub renders the Markdown files directly.

## Class diagram

[`class-diagram.md`](class-diagram.md): five views by package, with the reading notes, the inheritance justification and the relationship rule. Every JPA entity and embeddable is in one of the views with its persistent attributes; a class owned by another view appears with its name only.

| View | Packages | Images |
|---|---|---|
| A — accounts and player state | `account`, `player`, `progression`, `notification` | [SVG](rendered/class-diagram-1.svg), [PNG](rendered/class-diagram-1.png) |
| B — syllabus content and the challenge hierarchy | `content` | [SVG](rendered/class-diagram-2.svg), [PNG](rendered/class-diagram-2.png) |
| C — learning progress | `learning` | [SVG](rendered/class-diagram-3.svg), [PNG](rendered/class-diagram-3.png) |
| D — rewards, economy, alchemy and leaderboards | `reward`, `economy`, `alchemy`, `leaderboard` | [SVG](rendered/class-diagram-4.svg), [PNG](rendered/class-diagram-4.png) |
| E — community, blog, mentor and audit | `community`, `blog`, `mentor`, `admin` | [SVG](rendered/class-diagram-5.svg), [PNG](rendered/class-diagram-5.png) |

## Use case diagram

[`use-case-diagram.md`](use-case-diagram.md): the seven actors (Visitor, Registered user, Player, Admin, Scheduler, AI model, Mail server) and the use cases inside the system boundary, with a legend for the UML stereotypes. Images: [SVG](rendered/use-case-diagram-1.svg), [PNG](rendered/use-case-diagram-1.png).

## Inheritance in short

The full reasoning is in [class-diagram.md, "JPA inheritance"](class-diagram.md#jpa-inheritance-where-which-strategy-and-why-design-43).

- **`Challenge` (abstract) with six subclasses** (multiple choice, predict output, spot the bug, fill in the blank, order the lines, workplace scenario) uses **`SINGLE_TABLE`**. Challenges are nearly always read without caring about their type (a lesson's challenges, the review pool, attempts, reports), so one table means no joins, and four foreign keys point at one table. The nullable subclass columns are guarded by `ContentValidator` and by MySQL `CHECK` constraints per type. `JOINED` would join seven tables to load one lesson; `TABLE_PER_CLASS` cannot be the target of those foreign keys.
- **`Reward` (abstract) with `Badge`, `Title` and `DeskItem`** uses **`JOINED`**. Rewards are a small catalogue mostly read by concrete type, and each ownership table (`player_badges`, `player_titles`, `owned_desk_items`, `shop_offers`) references its own subclass table, so the database guarantees a badge row never points at a desk item. The one polymorphic reference, a milestone's reward, points at the parent table.
- **Rejected:** `User` → `Player` / `Admin`, because an admin can change a user's role and JPA cannot change the class of a stored entity (one `User` with a `role` plus a separate `PlayerProfile` instead); and `Run` → `LessonRun` / `ReviewSession`, because the two differ by one nullable field, which the `RunMode` enum covers.

All associations are unidirectional, declared on the side that holds the foreign key, so the diagram has no two-way arrows.

## Regenerating the images

After changing a Mermaid block, regenerate the images from this folder with [mermaid-cli](https://github.com/mermaid-js/mermaid-cli) (the images in this folder were made with Node.js 24; the first run downloads the tool and a headless Chrome):

```powershell
cd docs/diagrams
npx -y @mermaid-js/mermaid-cli@12.2.0 -i class-diagram.md -o rendered/class-diagram.svg
npx -y @mermaid-js/mermaid-cli@12.2.0 -i class-diagram.md -o rendered/class-diagram.png --size 4000
npx -y @mermaid-js/mermaid-cli@12.2.0 -i use-case-diagram.md -o rendered/use-case-diagram.svg
npx -y @mermaid-js/mermaid-cli@12.2.0 -i use-case-diagram.md -o rendered/use-case-diagram.png --size 4000
```

With a Markdown input, mermaid-cli writes one image per Mermaid block and numbers them in file order (`class-diagram-1.svg` … `class-diagram-5.svg`). `--size 4000` makes the longer side of each PNG 4000 pixels, so the class names stay readable when printed or zoomed. It fails with an error message if a block does not parse, so the same commands also check that every diagram renders. Commit the Markdown change and the regenerated images together.

The Mermaid blocks are copies of design §4.2 and §5 and must stay identical to them; change the design first, then copy the blocks here.
