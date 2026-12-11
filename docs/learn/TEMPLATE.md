# &lt;task-id&gt; — &lt;task title&gt;

<!--
How to use this template (delete this comment in the learn file):
- Copy it to docs/learn/<task-id>.md, for example docs/learn/P2-04.md, and add a row to docs/learn/README.md.
- The building agent fills in sections 1 to 4 right after the feature task, from the code that was merged.
- Use real class, method and route names; every section must still be true of the merged code.
- The author fills in section 5 after the drill session. Only the author can sign off.
-->

- **Feature task:** &lt;task-id&gt; (`tasks.md`), merged in &lt;merge commit&gt;
- **Design sections:** §&lt;n&gt;, …
- **Decisions:** D&lt;n&gt;, …
- **Status:** walkthrough written

## 1. What the code does

The classes and routes in the order a request or job passes through them.

1. `<route or trigger>` reaches `<Controller or job>` (`{main}/…`), which …
2. `<Service>.<method>` …
3. `<Repository or entity>` …

## 2. Why it is done this way

| Choice | Design section and decisions | Alternative rejected, and why |
|---|---|---|
| &lt;choice&gt; | §&lt;n&gt;, D&lt;n&gt; | &lt;alternative&gt;: &lt;reason&gt; |

## 3. What breaks if it changes

| Fragile point | What breaks | Test that catches it |
|---|---|---|
| &lt;line, rule or order of calls&gt; | &lt;effect&gt; | `<TestClass>.<method>` |

## 4. Explain-it drills

Answer each drill from memory, out loud or in writing, before opening its model answer. Write 5 to 8 drills: at least one "explain this code out loud" drill on a real snippet, one "write it from memory" drill and one "what happens if …" drill, and cover the drill focus that `tasks.md` lists for this learn task.

### Drill 1 — explain this code out loud

```java
// a real snippet from the merged code, copied unchanged, with its file path
```

<details><summary>Model answer</summary>

&lt;What each line does and why, naming the design section.&gt;

</details>

### Drill 2 — write it from memory

&lt;What to write, for example "write the method that … with its transaction and lock order".&gt;

<details><summary>Model answer</summary>

```java
// the code as merged
```

&lt;The points that must be in the answer.&gt;

</details>

### Drill 3 — what happens if …

&lt;A change or a failure, for example "what happens if two requests for the same player arrive at once?"&gt;

<details><summary>Model answer</summary>

&lt;The effect, and the test that would fail.&gt;

</details>

### Drill 4 — &lt;question&gt;

&lt;Question from the drill focus.&gt;

<details><summary>Model answer</summary>

&lt;Answer.&gt;

</details>

### Drill 5 — &lt;question&gt;

&lt;Question from the drill focus.&gt;

<details><summary>Model answer</summary>

&lt;Answer.&gt;

</details>

## 5. Sign-off

Filled in by the author after the drill session.

- **Date:** &lt;YYYY-MM-DD&gt;
- **Right first time:** Drill &lt;n&gt;, …
- **Repeated:** Drill &lt;n&gt;, … (what was missing the first time)
- **Summary in my own words (two sentences):** &lt;…&gt;
