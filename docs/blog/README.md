# Seed blog posts

> Status: **draft for the author's approval** (D123, Req 15.11). Drafted by the agent; the author approves, edits or replaces each post before it ships with the local demo.

Each post is one Markdown file with YAML front matter holding the fields Requirement 15.2 asks for: `slug`, `title`, `metaDescription`, `tags`, `publishedAt` and `status`. The body is the post's Markdown. All three are `status: draft` and `publishedAt: null` until the author approves them (see the open questions). No post references an image, so nothing needs bundling yet (Req 15.9, D88).

## The posts

| File | Title | Ends with a link to |
|---|---|---|
| [learn-java-free-meet-marrowby-teale.md](learn-java-free-meet-marrowby-teale.md) | Learn Java for Free by Fixing a Broken Checkout: Meet Marrowby & Teale | Registration, and the two other posts |
| [java-compare-strings-equals-vs-double-equals.md](java-compare-strings-equals-vs-double-equals.md) | How to Compare Strings in Java: Why == Fails and equals() Works | Lesson 1.3 concept page, and registration |
| [java-bigdecimal-money-0-1-plus-0-2.md](java-bigdecimal-money-0-1-plus-0-2.md) | Why 0.1 + 0.2 Isn't 0.3 in Java: Handling Money with BigDecimal | Lesson 2.6 concept page, and registration |

## Why these topics

- **Meet Marrowby & Teale.** The brief asks for one post that introduces the platform. It doubles as the landing page's longer explanation: the story, the challenge types, the game layer and the "free, no paid tier" promise (D99), all taken from the decisions, the syllabus and the story. It targets searches such as "learn Java free" and "Java course with challenges".
- **Comparing strings with `==` and `equals()`.** One of the most searched beginner Java questions, and taught in v1 lesson 1.3 (Working with text), whose concept page the post links to. It is also the bug behind story beat C1-B2 (the "WELCOME" discount code), so the post can end on Ruth and Gerald without inventing anything.
- **`0.1 + 0.2` and `BigDecimal`.** Another heavily searched question, from a different chapter, so the three posts between them cover chapters 1 and 2 and the platform. It is taught in lesson 2.6 (Exceptions and money, D182) and matches the £24.990000000000002 line in beat C2-B4.

Chapter 3 (collections and streams) has no post. A fourth post on `equals()` and `hashCode()` in a `HashSet`, or on records, would be the natural next one.

## What the drafter checked

- Every code sample was compiled and run on OpenJDK 25.0.4 (Corretto), and every output comment in the posts is the printed result. The compact `void main()` sample was run with `java Discount.java` and piped input.
- Java 25 forms follow D183: classic form first, modern form alongside (compact source file with `IO.readln` / `IO.println` and an arrow `switch` in the strings post; a record with a compact constructor in the money post).
- Originality (D26): no 7-word run of a post's text appears in `coursework.html`, `precourse.html`, `precourse-git.html`, `precourse-sql.html` or `udemy.html`, apart from boilerplate code (`public static void main(String[] args)`, a `for (int i = 0; ...)` header) and the JDK's own `ArithmeticException` message. The money post avoids the course's example amounts.
- Names follow `docs/story.md`: Marrowby & Teale, Checkout Engineering, the Annex, the Depot, Head Office, Ruth Adeyemi, Gerald, Sunniva, Barty, Gavin, Story Points, Coffee Beans, Rubber Ducks.
- Meta descriptions are 142 to 149 characters; titles are 61 to 63 characters and unique.

## Open questions for the author

1. **Link targets.** The posts link to `/register`, `/learn/working-with-text`, `/learn/exceptions-and-money` and `/blog/<slug>`, but the design does not fix these routes yet. *Proposed:* adopt `/register`, `/blog/<slug>` and `/learn/<lesson-slug>` (lesson title in lower-case hyphenated form) in the design, and update the posts if the design picks something else.
2. **Publication dates.** Req 15.2 needs a date per post; the drafts carry `publishedAt: null`. *Proposed:* set the dates when you approve the posts, with the "Meet Marrowby & Teale" post one day before the other two, so it is the oldest entry in the RSS feed (D124) and the technical posts show first.
3. **Front matter keys.** The drafts use camelCase keys so they map straight onto a Java record. *Proposed:* the seed loader reads this front matter as-is; tags stay lower-case and hyphenated.
4. **Mention the bootcamp?** The "Meet Marrowby & Teale" post does not mention that this is a bootcamp final project, or name the school, in line with D26's "no Ironhack name". *Proposed:* leave it out of the blog and say it in the repository README instead.
5. **Numbers that may change.** The "Meet Marrowby & Teale" post says 17 lessons and 140 challenges, from the current syllabus, which is not capped (D177). *Proposed:* keep the numbers, and update the post whenever the syllabus totals change, as part of that change.
6. **The AI mentor is a bonus (Req 16).** The "Meet Marrowby & Teale" post describes Ruth as an AI tutor. *Proposed:* keep the paragraph if the mentor ships in v1; otherwise cut it down to the "Ruth is in a meeting" line, or remove it.
7. **Open Graph image (D124).** Posts have no image. *Proposed:* one bundled share image for all blog posts in v1 (a render of the campus), set by the page template rather than per post.
8. **Story details in public posts.** The posts mention the discount-code bug, the free lamps and the £24.990000000000002 charge from the story. *Proposed:* fine; they are small hooks, and none gives away a chapter's ending.
9. **Currency.** The money post uses pounds and VAT to match Marrowby & Teale's British setting. *Proposed:* keep pounds, since the story already uses them.
