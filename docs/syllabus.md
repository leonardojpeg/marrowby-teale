# Destiny: v1 syllabus outline

> Status: **draft for the author's review.** Drafted by the agent under D139, then revised with the author's decisions D177–D185, D191, D193, D198–D200 and D202, the last of which applies the coursework coverage audit in full. The author approves it before any challenge is written (Req 4.7). Challenges themselves are drafted later (D140). The decisions taken during the author's review are recorded in "Decisions taken" at the end.

This outline lists every v1 lesson: 3 chapters of 5–6 lessons each, plus a closing Performance Review per chapter (D42, D67, D180, Req 4.5). Story beats and buildings referenced here are defined in `docs/story.md`.

## Conventions

**Challenge types** (Req 6, D103), with the abbreviations used in the mix lines:

| Abbr. | Type | How it is answered |
|---|---|---|
| MC | Multiple choice | Pick one option |
| PO | Predict the output | Type the exact output; surrounding whitespace is trimmed (D100) |
| SB | Spot the bug | Select the faulty line, then pick the fix; both must be right (D102, D134) |
| FB | Fill in the blank | Type the missing code; case-sensitive, with listed alternatives (D101) |
| OL | Order the lines | Arrange a method's shuffled lines (D103) |
| WS | Workplace scenario | Choose an option; moves reputation with Security, Operations and Management and earns XP; always difficulty 1; not graded and not part of the run score (D20, D69, D181) |

**Each lesson** has a title, a concept summary (the seed for the public concept page, D122), learning objectives, a challenge mix of 5–8 challenges with **exactly one workplace scenario** (D141, Req 4.10), a difficulty spread and a pointer to the source material. Two optional lines follow where they apply:

- **Beyond the notes** flags anything the lesson teaches from standard Java knowledge rather than from the course notes, so the author can check it (D178, Req 4.9).
- **Writer's notes** warn the challenge writer about a trap in the topic, or an error in the source, that could produce a wrong answer key.

**Minor topics.** Not every topic gets its own challenge. In a full lesson a minor topic may be a one-line mention in the concept summary; it gets a challenge where it makes a good spot-the-bug (D202). Where a mix line names the spot-the-bugs, those are the ones the lesson needs.

**Classic forms first** (D183). Each lesson teaches the form the course uses and shows the modern Java 25 form alongside: the classic `main` and the compact `void main()` (1.1), the colon `switch` and the arrow `switch` (1.2), `super(...)` as the first statement and statements before it (2.3), `instanceof` with a cast and the `instanceof` pattern (2.4), and a class with hand-written `equals()` / `hashCode()` and a record (3.3). Challenges use both forms and never mark valid Java 25 code as a bug.

**Difficulty** is 1, 2 or 3 per challenge (Req 4.4), worth 10 / 20 / 30 XP (D15). The spread line counts every challenge in the lesson, the workplace scenario included. A workplace scenario is always difficulty 1: its best option earns 10 XP and the other options less (D181, Req 6.10). Big XP comes from the code questions.

**Order inside a lesson.** Challenges run from easy to hard, and the workplace scenario sits in the middle of the run (D185).

**Source pointers** name a file in `C:\Users\leonacue\java-dojo` and the section anchor inside it, for example `coursework.html#w1d2` (Week 1, Day 2). Pointers show where the topic appears; no wording is taken from those files (D26). Where the source covers a topic only lightly, the pointer says so. The pointers were checked card by card in the coverage audit (`.agents/tasks/coverage-check/report.md`).

**Buildings** gain one visible repair for each lesson passed and reach their restored look when the Performance Review is passed (Req 5.3, D199); the stages are listed in `docs/story.md` under "Restoration stages".

**Scenario premises** are one-line situations for the challenge writer, set in the story at that point and involving the departments of the surrounding beats (D184, Req 11.6). Departments in brackets are the ones whose reputation the options are expected to move. **Feeds** names the next beat whose alternative lines follow one of those departments, so the reputation earned in the lesson shows up there. The challenge writer may rephrase a premise but keeps its departments. Scenarios and the beats they feed get a dedicated continuity review before the author's own review (D184).

**Performance Reviews** have 8 challenges of their own, written for the review and not reused from the lessons, with at least one gradable challenge per lesson of the chapter (D177, Req 26.1). Their workplace scenario asks for the player's recommendation, not a decision, because the story is linear; the end beat that follows shows what the characters actually decided (D200, Req 11.4). A test-out is the Performance Review (Req 26.2), so a test-out player meets the review's scenario without having seen the chapter's start and mid-chapter beats (D193). Review scenarios must therefore make sense on their own: introduce people and things in a clause ("Barty, who runs the Depot", "TallyBird, the new payment provider") instead of pointing back to a beat.

## Totals

| Chapter | Building | Lessons | Lesson challenges | Performance Review | Total |
|---|---|---|---|---|---|
| 1. Java fundamentals | The Annex | 6 | 42 | 8 | 50 |
| 2. Object-oriented programming | The Depot | 6 | 40 | 8 | 48 |
| 3. Collections and streams | Head Office | 5 | 34 | 8 | 42 |
| **All** | | **17** | **116** | **24** | **140** |

The "about 100" in D42 is not a cap (D177, Req 4.5). The coverage audit's additions (D202) took the lesson challenges from 107 to 116; each Performance Review adds 8 challenges written for it.

Per lesson: 1.1 7, 1.2 7, 1.3 8, 1.4 6, 1.5 8, 1.6 6 (42); 2.1 6, 2.2 6, 2.3 7, 2.4 6, 2.5 7, 2.6 8 (40); 3.1 6, 3.2 7, 3.3 7, 3.4 7, 3.5 7 (34).

## Chapter 1: Java fundamentals (the Annex)

**Summary.** How a Java program is put together and how it runs: values and types, decisions, text, repetition, arrays and methods. By the end the player can read a short program and say exactly what it prints. Story arc: "Days Since" (story.md).

### 1.1 Hello, checkout

- **Concept.** Java source lives in a `.java` file. The `javac` compiler turns it into bytecode in a `.class` file, and the Java Virtual Machine runs that; `java Hello.java` does both steps for a single file. The classic program is a class with a `public static void main(String[] args)` method where execution starts. Java 25 also accepts a compact source file that holds just a `void main()` method, shown alongside. Each statement ends with a semicolon and runs top to bottom. Values live in variables, and every variable has a type fixed when it is declared: whole numbers (`int`, `long`), decimals (`double`), `true`/`false` (`boolean`), single characters (`char`), and text (`String`, which is an object rather than a primitive). A variable name cannot start with a digit, contain a space or be a keyword, and by convention is written in camelCase (`basketTotal`). Java widens an `int` to a `double` by itself, but going the other way needs a cast: `(int) 9.99` is `9`, because a cast drops the decimals instead of rounding.
- **Objectives.**
  - Describe how source becomes a running program: `javac`, the `.class` file and the JVM.
  - Identify the parts of a minimal program in both forms: class, `main`, statements, comments.
  - Choose the right primitive type for a value, and tell primitives from `String`.
  - Declare, assign and print variables, including joining text and numbers with `+`.
  - Predict the result of a cast between `double` and `int`.
  - Recognise compile errors from a missing semicolon, a wrong type, an invalid name or an undeclared variable.
- **Challenge mix (7).** MC 2, PO 2, SB 1, FB 1, WS 1. The spot-the-bug: a `double` value stored in an `int` variable without a cast.
- **Workplace scenario.** On your first morning Gavin asks you to "just push a quick fix" to the live checkout before you have been given access. [Security, Management, Operations] Feeds C1-B2 (Security lines).
- **Difficulty.** 1: 4, 2: 2, 3: 1.
- **Writer's notes.** `precourse.html#lesson-2` says Java 21 added the simplified `void main()`. In Java 21 it was a preview feature that had to be switched on; it became a standard feature in Java 25 (JEP 512). Do not repeat the source's claim.
- **Source.** `coursework.html#w1d1` (data types, program structure, compact source quiz item), `coursework.html#w1d1-cfu`; `coursework.html#w1d2` and `coursework.html#w1d2-advanced` (casts); `precourse.html#setup` and `precourse.html#lesson-1` (compiling and running), `precourse.html#lesson-2` (types, naming rules).

### 1.2 Making decisions

- **Concept.** Arithmetic follows the usual precedence, with two traps. Dividing two `int` values gives an `int` (`7 / 2` is `3`), so one side is cast first, `(double) total / count`, to keep the decimals; `%` gives the remainder. `++` and `--` add or take away one, and `+=` and its relatives update a variable in place. Comparisons give a `boolean`. `&&` binds tighter than `||`, and both stop evaluating as soon as the result is known. `if` / `else if` / `else` runs the first branch whose condition is true and skips the rest. A semicolon straight after `if (...)` ends the `if` there, so the block below it runs every time. The classic `switch` jumps to the matching `case` label, works on a `String` as well as on numbers, and carries on into the next case unless a `break` stops it; `default` catches every other value. Java 25 code often uses the arrow form instead (`case "UK" -> ...`), which never falls through and can produce a value. The ternary `? :` is shorthand for an `if` / `else` that picks one of two values.
- **Objectives.**
  - Evaluate arithmetic expressions, including integer division, `%`, a cast before dividing, `++` and `+=`.
  - Work out the result of mixed `&&` / `||` conditions.
  - Trace an `if` / `else if` chain, say which single branch runs, and spot the stray semicolon that empties an `if`.
  - Write a classic `switch` with `break` and `default`, predict what fall-through prints, and rewrite the `switch` in the arrow form.
  - Use a ternary for a simple two-way choice.
- **Challenge mix (7).** MC 1, PO 2, SB 2, FB 1, WS 1. The spot-the-bugs: the semicolon after `if (...)`, and a `case` missing its `break`.
- **Workplace scenario.** Marketing wants "free shipping over 50" live within the hour, and nobody can say whether an order of exactly 50 qualifies. [Management, Operations] Feeds C1-B3 (Operations lines).
- **Difficulty.** 1: 2, 2: 3, 3: 2.
- **Beyond the notes.** Short-circuit evaluation of `&&` and `||`: no source card teaches it.
- **Source.** `coursework.html#w1d1` (operators, conditionals, precedence quiz item; the ternary in the worked example, with a note that it is shorthand for `if` / `else`), `coursework.html#w1d1-cfu` (the empty-statement debug exercise), `coursework.html#w1d1-exercises` and `coursework.html#w1d1-advanced` (the ternary in use); `coursework.html#w1d2` (a `(double)` cast in a worked example, `++` and `+=`); `coursework.html#w1d2-advanced` (classic `switch` with `break` and `default`), `coursework.html#w2d1-advanced` (a `switch` in a menu loop); `coursework.html#w8d1-advanced` (arrow `switch`); `precourse.html#lesson-3`, `precourse.html#challenges` (the fall-through gotcha and the modern-Java note).

### 1.3 Working with text

- **Concept.** A `String` is an immutable object: methods such as `toUpperCase()`, `trim()`, `replace()` or `substring()` return a new string and leave the original unchanged, so code that ignores the result changes nothing. Positions start at 0. `charAt`, `indexOf` and `lastIndexOf` work with positions, and `substring(start, end)` excludes `end`. `contains` and `startsWith` answer questions about the text, `split` breaks it into an array of pieces and `String.join` glues pieces back together. A `char` is a number underneath, so `'a' + 1` is the number 98 and `(char) ('a' + 1)` is `'b'`; the `Character` class has helpers such as `isLetter`, `isUpperCase` and `toUpperCase`. `==` asks whether two references point at the same object; `equals()` asks whether the text is the same, which is almost always the question you mean. `Integer.parseInt("42")` turns text into an `int`. `String.format` builds text from a template (`%.2f` for two decimals, `%03d` for zero padding), and passing `Locale.US` as the first argument fixes the decimal point whatever language the machine is set to. Joining many pieces in a loop is cheaper with a `StringBuilder`, which, unlike `String`, can be changed in place.
- **Objectives.**
  - Use `length`, `charAt`, `substring`, `indexOf`, `lastIndexOf`, `contains`, `startsWith`, `replace`, `split`, `trim` and `toUpperCase`, and predict their results.
  - Explain string immutability and spot code that ignores a method's return value.
  - Compare strings with `equals()` and `equalsIgnoreCase()`, and explain why `==` is the wrong test for text.
  - Work with single characters: compare them, shift them with arithmetic, and use the `Character` helpers.
  - Count a character's occurrences, with a `charAt` loop or by comparing lengths before and after `replace`.
  - Convert text to a number with `Integer.parseInt`, and format a price line with `String.format`.
- **Challenge mix (8).** MC 1, PO 3, SB 2, FB 1, WS 1. The spot-the-bugs: a discarded `toUpperCase()` result, and `==` used on text built at run time.
- **Workplace scenario.** Marketing wants discount codes to work in any capitalisation; Sunniva points out that short, guessable codes are already being shared online. [Security, Management] Feeds C1-B2 (Security lines).
- **Difficulty.** 1: 2, 2: 4, 3: 2.
- **Story.** Followed by beat C1-B2 (the discount code).
- **Beyond the notes.** String immutability as a rule, and `trim()`: the course uses `trim()` to clean input but teaches neither as theory.
- **Writer's notes.** `==` on two identical string literals is `true`, because Java reuses one object for equal literals (interning). A predict-the-output key must not assume `==` between strings is always `false`; build the bug from a string made at run time, such as one read in or joined from a variable.
- **Source.** `coursework.html#w1d1` (the table of common String methods), `coursework.html#w1d1-exercises` (`equalsIgnoreCase`, `replace`), `coursework.html#w1d1-advanced` (`split`, `lastIndexOf`, `String.join`, `Integer.parseInt`, `Character` helpers, the count-by-replace trick); `coursework.html#w2d1-advanced` and `coursework.html#w3d1` (`String.format`); `coursework.html#w3d1-advanced` (`StringBuilder`, shifting characters in a Caesar cipher); `coursework.html#w3-async-lab` (feedback on `Locale.US`); `udemy.html#java-master` (the `==` versus `equals()` explain-it drill).

### 1.4 Loops

- **Concept.** Loops repeat a block: `for` when the number of repetitions is known, `while` when it depends on a condition checked first, `do`-`while` when the body must run at least once. `break` leaves the loop; `continue` skips to the next round, and in a `while` loop a `continue` placed before the counter update means the loop never ends. Nested loops run the inner loop completely for each round of the outer one. A menu is a common shape: a `while` loop that shows the options, reads a choice, handles it with a `switch` and stops when the choice is "quit". Most loop bugs are off by one: starting or stopping one step early or late.
- **Objectives.**
  - Pick the right loop for a task and write it.
  - Count exactly how many times a loop body runs, including nested loops.
  - Trace the effect of `break` and `continue` on the output.
  - Find off-by-one and never-ending loops.
- **Challenge mix (6).** MC 1, PO 2, SB 1, OL 1, WS 1. The order-the-lines: a menu loop.
- **Workplace scenario.** At 2 a.m. Barty rings: an overnight job is sending every customer the same text message again and again. Stop it now, wait for morning, or wake Ruth? [Operations, Management] Feeds C1-B3 (Operations lines).
- **Difficulty.** 1: 2, 2: 2, 3: 2.
- **Source.** `coursework.html#w1d2` (when to use which loop, `break` versus `continue`, the `continue` infinite-loop example), `coursework.html#w1d2-cfu` (pattern printing); `coursework.html#w2d1-advanced` (a menu loop); `precourse.html#lesson-3`.

### 1.5 Arrays

- **Concept.** An array holds a fixed number of values of one type, created with its size or with literal values. Indexes run from 0 to `length - 1` (`length` is a field, with no brackets); reading outside that range throws `ArrayIndexOutOfBoundsException`. New arrays are filled with default values (`0`, `false`, `null`). The enhanced `for` visits every element when the index is not needed. A two-dimensional array is an array of arrays. Common jobs are a running sum and a minimum or maximum, where the starting value matters: start from the first element, or from `Integer.MAX_VALUE` for a minimum, because starting from 0 gives a wrong minimum when every value is positive. Two elements are swapped through a temporary variable; repeated swaps of neighbours sort an array (bubble sort), random swaps with `Math.random()` shuffle it, `Arrays.fill` sets every element to one value, and two arrays can be merged by copying both into a bigger one. The `String[] args` parameter of the classic `main` is an array too: it holds the command-line arguments, so reading `args[0]` without checking `args.length` first throws when none were given.
- **Objectives.**
  - Declare, create and fill arrays, and state their default values.
  - Read and change elements by index and stay in bounds, including with `args`.
  - Loop over an array to find a sum, a maximum or a minimum, with a correct starting value.
  - Swap two elements, and put the steps of a simple sort in order.
  - Traverse a two-dimensional array with nested loops.
- **Challenge mix (8).** MC 1, PO 2, SB 2, FB 1, OL 1, WS 1. The spot-the-bugs: a minimum that starts at 0, and a basket-total loop that stops one item early (`i < prices.length - 1`), the bug C1-B3 credits the player with fixing. The `i <= length` overrun suits the multiple choice. The order-the-lines: a swap, or one pass of bubble sort.
- **Workplace scenario.** Support forwards you an email: a customer ordered four lamps, was charged for three and received all four. Before the fix is even written, who do you tell first, and what do you say? [Operations, Management, Security] Feeds C1-B3 (Operations lines).
- **Difficulty.** 1: 2, 2: 4, 3: 2.
- **Story.** Followed by beat C1-B3 (the free lamp).
- **Source.** `coursework.html#w1d2` (arrays), `coursework.html#w1d2-cfu` (array operations and manipulation, bubble sort, merging two arrays), `coursework.html#w1d2-advanced` (swap, shuffle with `Math.random`, `Arrays.fill`); `coursework.html#w2-async-lab` (finding the smallest values, `Integer.MAX_VALUE`); `coursework.html#w1d1` and `coursework.html#w1d1-advanced` (command-line arguments and the `args.length` guard); `precourse.html#lesson-3` (default values, the `<=` bound quiz item), `precourse.html#challenges` (the max-initialisation gotcha).

### 1.6 Methods

- **Concept.** A method is a named block with parameters and a return type (`void` if it returns nothing). Calling it passes copies of the argument values, so reassigning a parameter never changes the caller's variable. Variables declared inside a method exist only there. `static` methods belong to the class and can be called without an object. `Math` is the everyday example: `Math.sqrt`, `Math.random()` and the constant `Math.PI` need no object's data, so they are static and called on the class name. Overloading means several methods with the same name and different parameter lists; a different return type alone does not count.
- **Objectives.**
  - Read a method signature: modifiers, return type, name, parameters.
  - Write methods that take parameters and return a value.
  - Explain pass-by-value and local scope with a short trace.
  - Call static helpers such as `Math.sqrt`, and explain why they need no object.
  - Tell which overload a call picks.
- **Challenge mix (6).** MC 1, PO 1, SB 1, FB 1, OL 1, WS 1.
- **Workplace scenario.** Ruth's code review asks you to split a 200-line method before merging; Gavin wants the change live today, and Barty's last deploy window of the day closes at 4 p.m. [Management, Operations] Feeds C2-B3 (Management lines); C1-B4 has no alternative lines.
- **Difficulty.** 1: 2, 2: 2, 3: 2.
- **Beyond the notes.** Pass-by-value and local scope: the course uses methods throughout but teaches neither as theory.
- **Source.** `precourse.html#lesson-7` (method declarations, access modifiers, `static`, why `Math` methods are static), `precourse.html#lesson-6` (overloading); `coursework.html#w2d2` (static methods), `coursework.html#w1d2-advanced` (a helper method in an exercise, `Math.random`), `coursework.html#w2d2-exercises` and `coursework.html#w2d2-advanced` (`Math` in use).

### Chapter 1 Performance Review

- **Concept.** Mixes all six lessons: types and casts, operators and conditions, strings, loops, arrays and methods. Passing at 80% in order, or 90% as a test-out (D90, Req 26), restores the Annex and unlocks chapter 2.
- **Objectives.** Show every chapter 1 objective at once, in short programs that combine two or more topics.
- **Challenge mix (8).** MC 1, PO 2, SB 2, FB 1, OL 1, WS 1. Written for the review, not reused from the lessons; at least one gradable challenge per lesson (D177).
- **Workplace scenario.** The whiteboard counter of days since the checkout last broke reaches 7, and Gavin wants to tell the press the checkout is "fixed forever". Before he rings them, he asks what you would tell him to say. The options are advice, not the outcome: beat C1-B4 shows what Gavin actually told the press. [Management, Security, Operations] Feeds C2-B2 (Security lines).
- **Difficulty.** 1: 2, 2: 3, 3: 3.
- **Story.** Followed by beat C1-B4 (chapter end).
- **Source.** As lessons 1.1–1.6.

## Chapter 2: Object-oriented programming (the Depot)

**Summary.** Modelling the world as objects: classes, constructors, encapsulation, inheritance, polymorphism, interfaces, enums, exceptions and exact money maths. By the end the player can read a small class hierarchy and say which method runs. Story arc: "Special Cases" (story.md).

### 2.1 Classes and objects

- **Concept.** A class is a blueprint; `new` creates an object from it, with its own copy of the fields. A constructor sets the object up and has no return type. If a class declares no constructor, Java provides an empty one, and as soon as it declares any, that free one disappears. A class may have several constructors with different parameter lists, so an order can be created with or without a delivery note. `this` refers to the current object and tells a field apart from a parameter with the same name. Variables of class type hold references, which can be `null`. Objects work together: an `Order` can hold a `Customer` in a field and call its methods. That link is composition, a "has-a", as opposed to the "is-a" link of inheritance in lesson 2.3. Overriding `toString()` controls how an object prints.
- **Objectives.**
  - Write a class with fields, constructors and a method, and create objects from it.
  - Explain what a reference holds and what `null` means.
  - Use `this` to fix a parameter that hides a field.
  - Give one class a field of another class, and tell a has-a link from an is-a link.
  - Predict the printed form of an object with and without `toString()`.
- **Challenge mix (6).** MC 2, PO 1, SB 1, FB 1, WS 1. The spot-the-bug: the constructor parameter that hides a field.
- **Workplace scenario.** Barty asks you to add digital gift cards, sent by email instead of in a box, by copying the order class "like everyone else does", because Gavin has promised upstairs digital gift cards by Friday. Doing it properly will take longer than that, and the copied code would also copy the order class's habit of printing the full gift card number in the log. [Operations, Management, Security] Feeds C2-B2 (Security lines).
- **Difficulty.** 1: 3, 2: 2, 3: 1.
- **Source.** `coursework.html#w2d1` (classes, objects and encapsulation), `coursework.html#w2d1-cfu` (the field-hiding debug exercise), `coursework.html#w2d1-advanced` (objects that hold and call other objects); `precourse.html#lesson-4`, `precourse.html#lesson-6` (constructors, overloaded constructors).

### 2.2 Encapsulation and static members

- **Concept.** Encapsulation keeps fields `private` and lets other code reach them only through methods that can check what comes in, such as a setter that rejects a negative price; a constructor can call that setter so the check also applies at creation. A getter for a `boolean` field is usually named `isPaid()` rather than `getPaid()`. Access modifiers set who can see a member: `private` (the class), package-private (no keyword, the package), `protected` (package and subclasses) and `public` (everyone). Marking a field `static` gives the class one copy instead of one per object: a count of orders created can live on `Order` itself, and every order sees the same number. A `static` method runs without any object, so it has no `this` and can only reach an instance field through an object it is handed. `final` stops a variable from being reassigned, and a `static final` field is a constant shared by the whole class, named in capitals by convention (`MAX_ITEMS`).
- **Objectives.**
  - Make fields private and add getters, including `isX()` for a `boolean`, and validating setters.
  - Pick the narrowest access modifier that works.
  - Tell static from instance members, and predict a shared static counter's value.
  - Explain what `final` prevents on a variable, and declare a `static final` constant.
- **Challenge mix (6).** MC 2, PO 1, SB 1, FB 1, WS 1.
- **Workplace scenario.** Sunniva has found that any code can set an order's total, even to a negative number, and wants all deploys frozen until the public fields are fixed; Gavin wants the spring sale banner out today. C2-B2 refers back to this as "the feature I mentioned this morning" and does not say whether the banner went out. [Security, Management] Feeds C2-B2 (Security lines).
- **Difficulty.** 1: 2, 2: 3, 3: 1.
- **Story.** Followed by beat C2-B2 (refund yourself).
- **Source.** `precourse.html#lesson-5` (getters, setters and encapsulation, boolean getter naming), `precourse.html#lesson-7` (access modifiers, static versus non-static); `coursework.html#w2d1`, `coursework.html#w2d2` (static members); `coursework.html#w2-async-lab` (`static final` constants).

### 2.3 Inheritance

- **Concept.** `extends` makes a subclass that inherits the fields and methods of its superclass, and Java allows only one superclass. In the classic form the course teaches, a subclass constructor calls a superclass constructor with `super(...)` as its first statement, or Java inserts a call to the no-argument one there. Construction then runs parent first: the parent's constructor completes, then the child's field initialisers (and any instance initialiser blocks) run, then the rest of the child's constructor body. Java 25 relaxes the first-statement rule: statements may come before `super(...)`, such as a check on an argument, as long as they do not use the object being built. They may not read its fields, call its methods or use `this`; the only thing they may do to the object is assign one of its own fields that has no initialiser. The order then becomes: the statements before `super(...)`, the parent constructor, the child's field initialisers, the rest of the child's body. Overriding replaces an inherited instance method with the same signature; `@Override` asks the compiler to check that it really does, and `super.method()` calls the parent's version. Static methods are not overridden. A static method with the same signature in the subclass hides the parent's, and which one runs depends on the type the call is written against, not on the object. Private members are not visible to subclasses, so they cannot be overridden. Every class ultimately extends `Object`.
- **Objectives.**
  - Build a two-level hierarchy with `extends` and `super(...)`.
  - Predict the order in which the parent constructor, the child's field initialisers and the child's constructor body run, in the classic and the Java 25 form.
  - Override a method correctly and explain what `@Override` catches.
  - Explain why a private method cannot be overridden, and why a static method is hidden rather than overridden.
- **Challenge mix (7).** MC 2, PO 2, SB 1, OL 1, WS 1.
- **Workplace scenario.** A contractor Barty hired last year has written a subclass of `OrderManager2_FINAL` whose overridden refund method quietly changes how refunds behave. Gavin has already approved it, and you are the second reviewer. [Operations, Management, Security] Feeds C2-B3 (Management lines).
- **Difficulty.** 1: 2, 2: 3, 3: 2.
- **Beyond the notes.** Statements before `super(...)` (Java 25, JEP 513): the source teaches `super(...)` as the mandatory first line. The place of the child's field initialisers in the construction order is also not in the source.
- **Writer's notes.** Challenges never mark a statement before `super(...)` as a bug for its position alone (D183). A statement before `super(...)` that reads a field, calls an instance method or uses `this` is a compile error and makes a fair spot-the-bug. Any predict-the-output on construction order that involves an initialised field must follow the full order above.
- **Source.** `coursework.html#w2d2` (core concepts, `super(...)` as the first line, static members cannot be overridden), `coursework.html#w2d2-cfu` (missing `super()` and private-method debug exercises), `coursework.html#w3-async-lab` (`super.getInfo()`); `precourse.html#lesson-8`, `precourse.html#lesson-9`.

### 2.4 Polymorphism and abstract classes

- **Concept.** A variable of a parent type can hold any subclass object, so one array or list can hold lamps, pans and gift cards together. The declared type decides which methods can be called; the object's actual type decides which version runs, at run time. `instanceof` checks the actual type, and a cast then gives access to the subclass's own methods. The modern form, shown alongside, does both in one step with a pattern: `if (p instanceof GiftCard g)`. Some parents only make sense as a starting point: the shop sells lamps, pans and gift cards, never a plain "product". Marking `Product` as `abstract` makes `new Product()` a compile error, and an `abstract` method (a signature with no body) is a promise the compiler holds each concrete subclass to.
- **Objectives.**
  - Predict which overridden method runs through a parent-type reference.
  - Tell a compile error (method not on the declared type) from a run-time result.
  - Use `instanceof` and casting safely, in the classic and the pattern form.
  - Write an abstract class with an abstract method and a concrete subclass.
- **Challenge mix (6).** MC 1, PO 2, SB 1, FB 1, WS 1.
- **Workplace scenario.** In a workshop, Gavin asks for "one class that handles every product, like a Swiss army knife". How do you push back? [Management, Operations] Feeds C2-B3 (Management lines).
- **Difficulty.** 1: 2, 2: 2, 3: 2.
- **Source.** `coursework.html#w2d2` (run-time method choice, `instanceof` and casting), `coursework.html#w2d2-cfu` (abstract classes, abstract employee hierarchy), `coursework.html#w3-async-lab` (a list of mixed subclasses).

### 2.5 Interfaces and enums

- **Concept.** An interface says what a class can do without saying how: a `PaymentProvider` interface might list `charge` and `refund`, and each provider class writes its own versions. A class may implement any number of interfaces while still extending at most one class. An interface method without a body is implicitly `public` and `abstract`. A `default` method adds a body that implementing classes inherit, and since Java 9 a `private` method with a body can hold helper code for those defaults. A private method therefore always needs a body: no implementing class could see it to supply one. Interface methods are either public or private; a `protected` one does not compile. To choose between the two, ask whether the types share data. If they share fields and set-up code, an abstract class can hold them; if they only share an ability, an interface lets types from different families sign up to it. The course labs use interfaces to plug parts in: handler classes implement one interface and register themselves, the main code hands each request to the handler that matches, and one class can implement both a reader and a writer interface to load and save the same data. An `enum` names every allowed value of a type, such as `OrderStatus.PAID` and `OrderStatus.SHIPPED`. Each constant is an object, so an enum can carry data per constant (a display label, say) and define methods. Its constructor is implicitly `private`, because only the constants themselves may call it, and marking it `public` does not compile; its fields need not be `final`, though they usually should be. A `switch` can branch on an enum, and `values()` returns the constants in the order they are declared.
- **Objectives.**
  - Define an interface and implement it in two classes.
  - Choose between an interface and an abstract class for a design.
  - Write an enum with a field, a constructor and a method, and use it in a `switch`.
  - Spot illegal interface and enum code, such as a private abstract method, a protected interface method or a public enum constructor.
- **Challenge mix (7).** MC 2, PO 1, SB 1, FB 1, OL 1, WS 1.
- **Workplace scenario.** The Depot is adding a second courier. Barty wants both couriers handled the same way, Sunniva asks where each courier's access key will be kept, and Gavin has already told the new courier "Monday". [Operations, Security, Management] Feeds C2-B3 (Management lines).
- **Difficulty.** 1: 2, 2: 3, 3: 2.
- **Story.** Followed by beat C2-B3 (TallyBird).
- **Source.** `coursework.html#w3d1` (interfaces, abstract classes, the comparison table, enums), `coursework.html#w3d1-cfu` (interface debug exercise, the private-method and `protected` questions, enum with behaviour, the enum-constructor question), `coursework.html#w3d1-advanced` (plug-in registration, handler dispatch, reader and writer interfaces), `coursework.html#w3-async-lab`.

### 2.6 Exceptions and money

- **Concept.** An exception interrupts normal flow when something goes wrong. `try` wraps risky code, `catch` handles a matching exception type, and `finally` runs either way. Catch blocks are checked top to bottom, so specific types must come before general ones, and one block can catch several unrelated types: `catch (NumberFormatException | ArithmeticException e)`. An exception that a method does not catch travels up to its caller, and every `finally` on the way still runs. Checked exceptions (such as `IOException`) must be caught or declared with `throws`; unchecked ones (`RuntimeException` and its subclasses) need not be. `throw` raises an exception. Code that validates its input throws `IllegalArgumentException` for a bad argument, and `Objects.requireNonNull` throws a `NullPointerException` straight away for a missing one. A custom exception is a class that extends `Exception` or `RuntimeException`, and it can carry extra data such as the order number. When one exception causes another, pass the original along as the cause, `new PaymentException("Charge failed", e)`, so the trail is not lost. When a later step fails, undo the earlier ones (refund the charge) before passing the error on. An empty `catch` hides the problem instead of handling it.

  Money is the other half of the lesson. A `double` stores binary fractions, so `0.1 + 0.2` prints `0.30000000000000004` and totals drift by fractions of a penny. `BigDecimal` keeps exact decimals. Create it from a `String`, `new BigDecimal("0.10")`, not from a `double`, which brings the binary error in with it. It is an object, so `+` and `*` do not work: use `add`, `subtract`, `multiply`, `divide` and `negate` (for a refund). Round with `setScale(2, RoundingMode.HALF_UP)`, and compare with `compareTo`, because `equals` also compares the number of decimal places: `2.0` and `2.00` are not `equals`. `divide` throws `ArithmeticException` when the exact result never ends, as with 1 divided by 3, unless it is given a scale and a rounding mode. Dividing an `int` by zero throws the same exception.
- **Objectives.**
  - Predict output through `try`, `catch` and `finally`, including when nothing is thrown and when the exception passes up through several methods.
  - Order catch blocks correctly, and combine unrelated types in one multi-catch.
  - Tell checked from unchecked exceptions and apply `throws`.
  - Validate arguments with `IllegalArgumentException`, and write a custom exception that carries extra data and keeps its cause.
  - Do money maths with `BigDecimal`: create it from a `String`, add and multiply, round with `setScale`, compare with `compareTo`, and explain the `ArithmeticException` from `divide`.
- **Challenge mix (8).** MC 1, PO 2, SB 2, FB 1, OL 1, WS 1. At least one spot-the-bug is a `double` rounding bug in a basket total (D182); the other is a `BigDecimal` built from a `double` or compared with `equals`, or an empty `catch`.
- **Workplace scenario.** Forty customers were charged twice because an error was silently caught. Gavin wants a name for the post-mortem; you wrote part of that code. [Management, Security, Operations] Feeds C2-B4 (Operations lines).
- **Difficulty.** 1: 2, 2: 4, 3: 2.
- **Writer's notes.** Only put a printed `double` result in a predict-the-output key after checking the exact digits on Java 25; `0.1 + 0.2` is safe, longer sums are risky. `new BigDecimal(0.1)` prints a long exact expansion of the binary value, so use it in a spot-the-bug, not as a predict-the-output.
- **Source.** `coursework.html#w3d2` (try / catch / finally, `IllegalArgumentException`, `BigDecimal` and `ArithmeticException`), `coursework.html#w3d2-cfu` (banking exception hierarchy, propagation through `finally`, the divide-by-zero debug exercise, `BigDecimal`), `coursework.html#w3d2-exercises` (multi-catch, a custom exception with an extra field), `coursework.html#w3d2-advanced` (exception chaining, rollback on failure); `coursework.html#w3-async-lab` (`Objects.requireNonNull`, `BigDecimal` rounding); `coursework.html#w3-async-files` (checked exceptions from file access).

### Chapter 2 Performance Review

- **Concept.** Mixes all six lessons: classes and objects, encapsulation and static, inheritance, polymorphism and abstract classes, interfaces and enums, exceptions and money. Passing at 80% in order, or 90% as a test-out, restores the Depot and unlocks chapter 3.
- **Objectives.** Read and reason about a small hierarchy that uses an interface, an abstract class, an enum and a custom exception together.
- **Challenge mix (8).** MC 1, PO 2, SB 2, FB 1, OL 1, WS 1. Written for the review, not reused from the lessons; at least one gradable challenge per lesson (D177).
- **Workplace scenario.** The switch-over to TallyBird, the new payment provider, is ready at 4 p.m. on a Friday, and upstairs has just rung Gavin asking for it live before the weekend. Gavin, who had agreed earlier that a Friday go-live was a bad idea, is wobbling and passes the request on; Barty, who runs the Depot, wants to wait until the following Thursday evening, when his whole team is in. Gavin asks for your recommendation before he decides. The options are advice, not the outcome: the decision is shown in beat C2-B4. [Operations, Management, Security] Feeds C2-B4 (Operations lines).
- **Difficulty.** 1: 2, 2: 3, 3: 3.
- **Story.** Followed by beat C2-B4 (chapter end).
- **Source.** As lessons 2.1–2.6.

## Chapter 3: Collections and streams (Head Office)

**Summary.** Working with groups of objects: lists, maps and sets, what makes two objects equal, passing behaviour as lambdas, and processing data with streams. By the end the player can read a short data pipeline and say what it returns. Story arc: "Stocktake" (story.md).

### 3.1 Lists

- **Concept.** An `ArrayList` is a resizable list that keeps insertion order and allows duplicates. Declare it by its interface, `List<Product> items = new ArrayList<>()`, where the type in angle brackets (a generic) fixes what it holds; `new List<>()` does not compile, because `List` is an interface. Lists hold objects, so primitives are stored as wrapper types (`Integer`, `Double`) through autoboxing. Core methods are `add` (at the end or at an index), `get`, `set`, `remove`, `size`, `contains` and `indexOf`. On a `List<Integer>`, `remove(1)` removes the element at index 1, not the value 1. Underneath, an `ArrayList` keeps an array: when it fills up, the list makes a bigger one and copies the elements across, which the course's own `IntList` lab does by hand with `System.arraycopy`. `List.of(...)` makes a list that cannot be changed.
- **Objectives.**
  - Choose between an array and a list for a task.
  - Use the core list methods and predict the list's contents after a sequence of calls.
  - Explain the `remove(int)` versus `remove(Object)` trap.
  - Explain why removing elements inside an enhanced `for` over the same list usually throws `ConcurrentModificationException`, and remove safely instead (with an index loop that runs backwards, or `removeIf` in lesson 3.4).
- **Challenge mix (6).** MC 1, PO 2, SB 1, FB 1, WS 1.
- **Workplace scenario.** The warehouse keeps a paper list of "known broken products" taped to a monitor. Gavin wants it in the system today; nobody owns it. [Operations, Management] Feeds C3-B4 (Management lines); C3-B2 has no alternative lines.
- **Difficulty.** 1: 2, 2: 3, 3: 1.
- **Writer's notes.** Removing the second-to-last element inside an enhanced `for` ends the loop quietly, with no exception, because the loop's next check sees the smaller size. Avoid that case in answer keys, or test it on purpose with an explanation that says why.
- **Source.** `coursework.html#w2d1` (resizable lists, the `remove()` overload trap), `coursework.html#w2d1-exercises`; `coursework.html#w3-async-lab` (the `IntList` task: growing an array with `System.arraycopy`); `precourse.html#lesson-10` (declaring by the interface, `new List<>()`).

### 3.2 Maps

- **Concept.** A map stores values under unique keys. `put` adds or replaces, `get` returns the value or `null` when the key is missing, `getOrDefault` supplies a fallback, and `containsKey` and `remove` do what they say. Declare it by its interface, `Map<String, Integer>`. Iterate with `keySet()`, `values()` or `entrySet()`; `entrySet()` gives key and value together without a second lookup. A `HashMap` promises no order, a `LinkedHashMap` keeps insertion order and a `TreeMap` keeps keys sorted. A map suits lookup by key, where a list would need a search. Counting things (words, products, orders per customer) is a common map pattern.
- **Objectives.**
  - Store, look up, replace and remove entries, and predict `get` on a missing key.
  - Iterate a map with `entrySet()` and print key-value pairs.
  - Count occurrences with `getOrDefault` or `merge`.
  - Choose `HashMap`, `LinkedHashMap` or `TreeMap` by the ordering needed, and a map or a list by how the data is looked up.
- **Challenge mix (7).** MC 1, PO 2, SB 1, FB 1, OL 1, WS 1.
- **Workplace scenario.** The warehouse and the website use different product codes for the same item. Who decides which code wins? [Operations, Management] Feeds C3-B4 (Management lines); C3-B2 has no alternative lines.
- **Difficulty.** 1: 2, 2: 3, 3: 2.
- **Story.** Followed by beat C3-B2 (three gnomes, one gnome).
- **Beyond the notes.** `merge` as a counting shortcut: the source counts with `getOrDefault` only.
- **Source.** `coursework.html#w3-async-hashmaps` (key-value basics, iteration with `keySet`, HashMap versus ArrayList, TreeMap and LinkedHashMap, word-counter drill), `coursework.html#w3-async-cfu` (`entrySet` iteration, `getOrDefault` for missing keys).

### 3.3 Sets, equality and records

- **Concept.** A `Set` holds no duplicates: `add` returns `false` when the element is already there, and `Set.of(...)` makes a fixed set, handy for constants. `HashSet` and `HashMap` decide "already there" with `hashCode()` and `equals()`, so a class used in them must override both, consistently; overriding only `equals()` lets duplicates in. A `TreeSet` keeps elements sorted. The classic way to get equality right is to write both methods by hand. The modern way, shown alongside, is a `record`: a compact data class whose `equals()`, `hashCode()` and `toString()` are generated from its components, which makes it a natural choice for data passed between layers. A record is only shallowly immutable: its components cannot be reassigned, but a component that is itself a changeable list can still change. A record is therefore a safe set element or map key only when its components are immutable too. A record can check or tidy its values in a compact constructor, a constructor written without a parameter list: in `record Price(BigDecimal amount)`, the body `Price { if (amount.signum() < 0) throw new IllegalArgumentException(); }` rejects a negative amount. It can also add methods that compute values from its components, and a static factory such as `from(order)` that builds it from another object.
- **Objectives.**
  - Use a set to remove duplicates and predict its size.
  - State the `equals()` / `hashCode()` contract and spot a class that breaks it.
  - Declare a record, predict how two records with the same values compare, and validate its values in a compact constructor.
  - Choose between a list, a set and a map for a task.
- **Challenge mix (7).** MC 2, PO 1, SB 1, FB 2, WS 1.
- **Workplace scenario.** Marketing wants duplicate customer accounts merged automatically tonight; Sunniva wants to review the list first; a customer has asked what data you hold about her. C3-B3 follows up on that customer and reveals how many accounts she has. [Security, Management] Feeds C3-B3 (Security lines).
- **Difficulty.** 1: 2, 2: 3, 3: 2.
- **Story.** Followed by beat C3-B3 (fifty-seven emails).
- **Beyond the notes.** Most of the set material, including `TreeSet` and `add` returning `false`: the source uses sets only inside the Spring weeks.
- **Writer's notes.** Do not key a challenge on "records are immutable" without the shallow caveat: a record holding a `List` changes when the list does, and an element changed that way can get lost in a `HashSet`.
- **Source.** `coursework.html#w9-async-records` (records, DTO use, record versus Lombok versus class, generated `equals()` and `hashCode()`), `coursework.html#w9-async-records-advanced` and `coursework.html#w9-async-records-exercises` (compact constructor, computed values, the static `from` factory); `coursework.html#w8d2` and `coursework.html#w8d2-advanced` (`equals()` and `hashCode()` on entities, sets), `coursework.html#w7d1-advanced` and `coursework.html#w7d2-advanced` (`Set.of`). Sets are only lightly covered in the source.

### 3.4 Lambdas and comparators

- **Concept.** A class can define its own natural order by implementing `Comparable<T>` and its `compareTo` method, which returns a negative number, zero or a positive number; sorting a list of that class then uses it. Any other order is a `Comparator`, written outside the class. A functional interface has a single abstract method, and a lambda such as `p -> p.price()` is a short way to supply that method. A method reference such as `Product::name` does the same when a lambda would only call one existing method. `Comparator.comparing(...)` and `Comparator.comparingInt(...)` build a sort order from a key, `thenComparing` breaks ties and `reversed()` flips it. Lists take behaviour directly: `sort`, `forEach` and `removeIf`.
- **Objectives.**
  - Implement `Comparable` for a natural order, and use a `Comparator` for any other.
  - Read and write simple lambdas, and rewrite one as a method reference.
  - Sort a list by one key, then by a second, in either direction.
  - Use `forEach` and `removeIf` on a list.
  - Recognise a functional interface.
- **Challenge mix (7).** MC 1, PO 2, SB 1, FB 2, WS 1.
- **Workplace scenario.** Gavin wants the product list sorted "by what matters most". Marketing says newest first, Barty's warehouse says lowest stock first, and Gavin says "both". [Management, Operations] Feeds C3-B4 (Management lines).
- **Difficulty.** 1: 2, 2: 3, 3: 2.
- **Beyond the notes.** Lambdas and functional interfaces as a topic, `thenComparing`, `reversed()` and `forEach`: the source uses lambdas without teaching them.
- **Source.** `coursework.html#w2d2-advanced` (`Comparable`, sorting by a computed value, a stretch task), `coursework.html#w9-async-records-advanced` (`Comparator.comparingInt`, method references), `coursework.html#w7d1` (method references, `orElseThrow` with a lambda), `coursework.html#w5d1-advanced` (`removeIf`).

### 3.5 Streams

- **Concept.** A stream processes a collection as a pipeline: a source (`list.stream()`), intermediate steps (`filter`, `map`, `sorted`, `distinct`, `limit`) and one terminal step (`toList()`, `count()`, `forEach`, `collect`). Nothing runs until the terminal step, and a stream can be used only once. `mapToInt(...).sum()` adds numbers. `Collectors.groupingBy` and `Collectors.toMap` build maps, and `map.entrySet().stream()` turns a map back into a stream. Steps like `max` and `findFirst` return an `Optional`, which is unwrapped with `orElse` or `orElseThrow`, or changed with `map`, instead of risking `null`.
- **Objectives.**
  - Read a pipeline and predict its result.
  - Write `filter` / `map` / `toList()` pipelines.
  - Group and count with `Collectors.groupingBy`.
  - Handle an `Optional` result without a `NullPointerException`.
- **Challenge mix (7).** MC 1, PO 2, SB 1, FB 1, OL 1, WS 1.
- **Workplace scenario.** Gavin wants the live order feed on the big screen in the Head Office lobby. Sunniva points out that, as built, it would show customers' names and postcodes to anyone walking past. [Management, Security] Feeds C3-B4 (Management lines).
- **Difficulty.** 1: 2, 2: 2, 3: 3.
- **Story.** Followed by beat C3-B4 (the dashboard).
- **Beyond the notes.** Streams as a topic, and `sorted`, `distinct`, `limit`, `mapToInt` and `forEach`: the source uses streams only inside later exercises.
- **Source.** `coursework.html#w10d1` and `coursework.html#w10d1-exercises` (stream pipelines in tool methods), `coursework.html#w9-async-records-exercises` and `coursework.html#w9-async-records-advanced` (`map`, `toList()`, `Collectors.groupingBy`, `Collectors.toMap`, `max` with a comparator, `entrySet().stream()`); `coursework.html#w7d1`, `coursework.html#w7d1-cfu` and `coursework.html#w7d2` (`Optional` with `map`, `orElse` and `orElseThrow`).

### Chapter 3 Performance Review

- **Concept.** Mixes all five lessons: lists, maps, sets and equality, lambdas and comparators, streams. Passing at 80% in order, or 90% as a test-out, restores Head Office and completes the v1 syllabus.
- **Objectives.** Pick the right collection for a task and read a short program that fills it, sorts it and reports on it with a stream.
- **Challenge mix (8).** MC 1, PO 2, SB 2, FB 1, OL 1, WS 1. Written for the review, not reused from the lessons; at least one gradable challenge per lesson (D177).
- **Workplace scenario.** At 11 p.m. on stocktake night one aisle is a few units short, and the warehouse crew ask what you would tell Barty, who runs the Depot: report the gap, recount the aisle, or nudge the count so the dashboard is green by morning. The options are advice, not the outcome: beat C3-B5 shows the gap reported. [Operations, Management, Security] C3-B5 has no alternative lines; this is the last v1 scenario.
- **Difficulty.** 1: 2, 2: 3, 3: 3.
- **Story.** Followed by beat C3-B5 (chapter end).
- **Source.** As lessons 3.1–3.5.

## Coming soon

The campus shows these as locked "coming soon" buildings (D143, D191). They are not part of v1 and are not detailed here.

| Building | Planned topic | Where the source covers it |
|---|---|---|
| The Greenhouse | Spring Boot and REST APIs | `coursework.html#w4d1` to `#w5d2-advanced`, including `#w4-async-lab` and `#w4-async-http` |
| The Archive | SQL and Spring Data JPA | `precourse-sql.html`; `coursework.html#w6d1` to `#w8d2-trips-lab`; loading `schema.sql` and `data.sql` at start-up and Lombok pitfalls on entities in `#w9-async-records` |
| The Gatehouse | Spring Security | `coursework.html#w11d1`, `#w11d1-cfu`, `#w11d1-practice` |
| The Lab | Spring AI and MCP | `coursework.html#w10d1`, `#w10d1-cfu`, `#w10d1-exercises`, `#w10d1-advanced` |

## Source topics not in v1

Topics the java-dojo material covers that this outline leaves out:

- **Reading user input with `Scanner`** (`coursework.html#w2d1`): v1 never runs player code (Req 6.13), so console input has little to test beyond what predict-the-output already covers.
- **File reading and writing** (`coursework.html#w3-async-files`, `coursework.html#w3-async-cfu`): only its checked exceptions are used, in lesson 2.6.
- **Dates and times with `java.time`** (`LocalDate`, `LocalDateTime.now()`, `ChronoUnit.DAYS.between`; `coursework.html#w2d1-advanced`, `#w3d1-exercises`, `#w4-async-lab`, `#w7d1-advanced` and others): used in exercises, never taught as a topic; a candidate for a later core-Java chapter.
- **Text blocks** (`"""`; `coursework.html#w7d2-advanced`, `#w8d2`): they appear only inside database queries, which belong to the Archive.
- **Linked lists, stacks and queues** (`precourse.html#lesson-11`): the source treats them as overview-only.
- **Tooling and design topics, not Java-language topics:** Maven (`coursework.html#w3d2`, `#w3d2-cfu`), Gson JSON conversion (`coursework.html#w3d2`, `#w3d2-advanced`), Git (`precourse-git.html`, `coursework.html#w1-async-git`), Lombok (`coursework.html#w9-async-records`), UML diagrams (`coursework.html#w9d2`, `#w9d2-cfu`).
- **General computing background** (`precourse.html#lesson-1`): what a program and a language are, binary, and how source reaches the CPU. Lesson 1.1 keeps only the compile-and-run steps.
- **The final project brief** (`coursework.html#final-project`): a capstone assignment, not a topic.
- **The Udemy course trackers** (`udemy.html`): only the `==` versus `equals()` drill has topic content, and lesson 1.3 uses it. The Web and C trackers are not Java.

## Decisions taken

The author settled the draft's open questions one at a time, and asked for the coverage audit to be applied in full.

- **Lesson split.** 6 / 6 / 5 lessons as drafted (D180). The coverage audit (`.agents/tasks/coverage-check/report.md`) found no need for a new lesson, and chapters stay within 4–6 lessons (D42).
- **Performance Review challenges.** Each review has its own 8 challenges, written for it (D177; Req 26.1 reworded to match). The syllabus size is not capped: 140 challenges in this outline.
- **Scenario difficulty.** Always 1 (D181).
- **`BigDecimal`.** In v1, as the money half of lesson 2.6, with `double` rounding bugs for spot-the-bug challenges (D182). Its `ArithmeticException` sits in the same lesson.
- **Beyond the notes.** Allowed, using standard Java knowledge, and flagged in each lesson's "Beyond the notes" line (D178).
- **Java 25.** Classic forms first, the modern form alongside, and no challenge marks valid Java 25 code as a bug (D183). Lesson 1.2 now teaches the classic `switch` first, and lesson 2.3 teaches `super(...)` as the first statement before the Java 25 rule.
- **Scenario premises.** Tied to the story at that point, keeping the departments of the surrounding beats, with a dedicated continuity review (D184). Each premise names the beat it feeds.
- **Order inside a lesson.** Easy to hard, workplace scenario in the middle (D185).
- **Performance Review scenarios.** Ask for the player's recommendation; the end beat shows the decision (D200). The chapter 1 review now follows the same pattern.
- **Testing out and the story.** A player who tests out skips the chapter's start and mid-chapter beats but sees its end beat, and the next chapter's start beat plays its recap line; a multi-chapter test-out plays every passed chapter's end beat in order (D193, detailed in `docs/story.md`).
- **Names.** The payment provider is TallyBird (D198). Spring AI and MCP have a coming-soon building, the Lab (D191).
- **Coverage audit applied in full** (D202): BigDecimal (C1); the classic `switch` and its pointers (C3, C4); the complete construction order in 2.3 (C2); the ternary's source note (C5); the five wrong pointers in 3.3, 3.2, 3.4 and 3.5, plus `#w7d1` for `Optional` (C6); the writer's notes for 1.3, 3.1 and 3.3 (C8) and for the `void main()` source error in 1.1 (C9); the missing core-Java topics in their suggested lessons, with command-line arguments moved into 1.5; the Lab; the Archive range widened to `#w8d2-trips-lab` and `schema.sql` / `data.sql` loading; and every remaining unaccounted topic in "Source topics not in v1".
