# Destiny: v1 syllabus outline

> Status: **draft for the author's review.** Drafted by the agent under D139; the author approves it before any challenge is written (Req 4.7). Challenges themselves are drafted later (D140). Every choice the decisions do not settle is listed in "Open questions for the author" at the end.

This outline lists every v1 lesson: 3 chapters of 5–6 lessons each, plus a closing Performance Review per chapter (D42, D67, Req 4.5). Story beats and buildings referenced here are defined in `docs/story.md`.

## Conventions

**Challenge types** (Req 6, D103), with the abbreviations used in the mix lines:

| Abbr. | Type | How it is answered |
|---|---|---|
| MC | Multiple choice | Pick one option |
| PO | Predict the output | Type the exact output; surrounding whitespace is trimmed (D100) |
| SB | Spot the bug | Select the faulty line, then pick the fix; both must be right (D102, D134) |
| FB | Fill in the blank | Type the missing code; case-sensitive, with listed alternatives (D101) |
| OL | Order the lines | Arrange a method's shuffled lines (D103) |
| WS | Workplace scenario | Choose an option; moves reputation with Security, Operations and Management and earns XP; not graded and not part of the run score (D20, D69) |

**Each lesson** has a title, a concept summary (the seed for the public concept page, D122), learning objectives, a challenge mix of 5–8 challenges with **exactly one workplace scenario** (D141, Req 4.9), a difficulty spread and a pointer to the source material.

**Difficulty** is 1, 2 or 3 per challenge (Req 4.4), worth 10 / 20 / 30 XP (D15). The spread line counts every challenge in the lesson. A workplace scenario is counted at difficulty 1 unless noted, since its XP comes from the chosen option rather than from being right.

**Source pointers** name a file in `C:\Users\leonacue\java-dojo` and the section anchor inside it, for example `coursework.html#w1d2` (Week 1, Day 2). Pointers show where the topic appears; no wording is taken from those files (D26). Where the source covers a topic only lightly, the pointer says so.

**Buildings** change a step with each lesson passed and are fully restored by the Performance Review (Req 5.3); the stages are listed in `docs/story.md` under "Restoration stages".

**Scenario premises** are one-line situations for the challenge writer, tied to the chapter's story arc. Departments in brackets are the ones whose reputation the options are expected to move.

## Totals

| Chapter | Building | Lessons | Lesson challenges | Performance Review | Total |
|---|---|---|---|---|---|
| 1. Java fundamentals | The Annex | 6 | 37 | 8 | 45 |
| 2. Object-oriented programming | The Depot | 6 | 38 | 8 | 46 |
| 3. Collections and streams | Head Office | 5 | 32 | 8 | 40 |
| **All** | | **17** | **107** | **24** | **131** |

The lesson challenges come to about 100, as D42 expects. In this proposal the Performance Reviews add 24 challenges of their own; open question 2 sets that against the wording of Req 26.1.

## Chapter 1: Java fundamentals (the Annex)

**Summary.** How a Java program is put together and how it runs: values and types, decisions, text, repetition, arrays and methods. By the end the player can read a short program and say exactly what it prints. Story arc: "Days Since" (story.md).

### 1.1 Hello, checkout

- **Concept.** A Java program is a class with a `main` method where execution starts; each statement ends with a semicolon and runs top to bottom. Values live in variables, and every variable has a type fixed when it is declared: whole numbers (`int`, `long`), decimals (`double`), `true`/`false` (`boolean`), single characters (`char`), and text (`String`, which is an object rather than a primitive). Java 25 also allows a compact source file with a plain `void main()`.
- **Objectives.**
  - Identify the parts of a minimal program: class, `main`, statements, comments.
  - Choose the right primitive type for a value, and tell primitives from `String`.
  - Declare, assign and print variables, including joining text and numbers with `+`.
  - Recognise compile errors from a missing semicolon, a wrong type or an undeclared variable.
- **Challenge mix (6).** MC 2, PO 1, SB 1, FB 1, WS 1.
- **Workplace scenario.** On your first morning Gavin asks you to "just push a quick fix" to the live checkout before you have been given access. [Security, Management, Operations]
- **Difficulty.** 1: 4, 2: 2, 3: 0.
- **Source.** `coursework.html#w1d1` (data types, program structure, compact source quiz item), `coursework.html#w1d1-cfu`; `precourse.html#lesson-1`, `precourse.html#lesson-2`.

### 1.2 Making decisions

- **Concept.** Operators combine values: arithmetic (including integer division and the remainder `%`), comparison, and the logical `&&`, `||` and `!`, where `&&` binds tighter than `||` and both stop evaluating as soon as the result is known. `if` / `else if` / `else` runs the first branch whose condition is true and skips the rest. `switch` picks a branch by value, and the ternary `? :` chooses between two values in one expression.
- **Objectives.**
  - Evaluate arithmetic expressions, including integer division and `%`.
  - Work out the result of mixed `&&` / `||` conditions.
  - Trace an `if` / `else if` chain and say which single branch runs.
  - Write a `switch` (arrow form) and a ternary for simple choices.
- **Challenge mix (6).** MC 1, PO 2, SB 1, FB 1, WS 1.
- **Workplace scenario.** Marketing wants "free shipping over 50" live within the hour, and nobody can say whether an order of exactly 50 qualifies. [Management, Operations]
- **Difficulty.** 1: 2, 2: 3, 3: 1.
- **Source.** `coursework.html#w1d1` (operators, conditionals, precedence quiz item), `coursework.html#w1d1-cfu`; `coursework.html#w3d1` (`switch`); `precourse.html#lesson-3`. The ternary operator is barely covered in the source.

### 1.3 Working with text

- **Concept.** A `String` is an immutable object: methods such as `toUpperCase()`, `trim()` or `substring()` return a new string and leave the original unchanged. Positions start at 0, and `substring(start, end)` excludes `end`. `==` asks whether two references point at the same object; `equals()` asks whether the text is the same, which is almost always the question you mean. `String.format` builds text from a template.
- **Objectives.**
  - Use `length()`, `charAt()`, `substring()`, `indexOf()`, `contains()`, `toUpperCase()` and `trim()`, and predict their results.
  - Explain string immutability and spot code that ignores a method's return value.
  - Compare strings correctly with `equals()` and `equalsIgnoreCase()`, and explain why `==` is a bug.
  - Format a price line with `String.format`.
- **Challenge mix (6).** MC 1, PO 2, SB 1, FB 1, WS 1.
- **Workplace scenario.** Marketing wants discount codes to work in any capitalisation; Sunniva points out that short, guessable codes are already being shared online. [Security, Management]
- **Difficulty.** 1: 2, 2: 3, 3: 1.
- **Story.** Followed by beat C1-B2 (the discount code).
- **Source.** `coursework.html#w1d1` (common String methods), `coursework.html#w1d1-exercises`; `udemy.html` (the `==` versus `equals()` explain-it drill).

### 1.4 Loops

- **Concept.** Loops repeat a block: `for` when the number of repetitions is known, `while` when it depends on a condition checked first, `do`-`while` when the body must run at least once. `break` leaves the loop; `continue` skips to the next round. Nested loops run the inner loop completely for each round of the outer one. Most loop bugs are off by one: starting or stopping one step early or late.
- **Objectives.**
  - Pick the right loop for a task and write it.
  - Count exactly how many times a loop body runs, including nested loops.
  - Trace the effect of `break` and `continue` on the output.
  - Find off-by-one and never-ending loops.
- **Challenge mix (6).** MC 1, PO 2, SB 1, OL 1, WS 1.
- **Workplace scenario.** At 2 a.m. Barty rings: an overnight job is sending every customer the same email again and again. Stop it now, wait for morning, or wake Ruth? [Operations, Management]
- **Difficulty.** 1: 2, 2: 2, 3: 2.
- **Source.** `coursework.html#w1d2` (when to use which loop, `break` versus `continue`), `coursework.html#w1d2-cfu` (pattern printing); `precourse.html#lesson-3`.

### 1.5 Arrays

- **Concept.** An array holds a fixed number of values of one type, created with its size or with literal values. Indexes run from 0 to `length - 1`; reading outside that range throws `ArrayIndexOutOfBoundsException`. New arrays are filled with default values (`0`, `false`, `null`). The enhanced `for` visits every element when the index is not needed. A two-dimensional array is an array of arrays.
- **Objectives.**
  - Declare, create and fill arrays, and state their default values.
  - Read and change elements by index, and avoid going out of bounds.
  - Loop over an array to find a sum, a maximum or a minimum.
  - Traverse a two-dimensional array with nested loops.
- **Challenge mix (7).** MC 1, PO 2, SB 1, FB 1, OL 1, WS 1.
- **Workplace scenario.** A customer writes that they paid for four items and received five. Who do you tell first, and what do you say? [Operations, Management, Security]
- **Difficulty.** 1: 2, 2: 3, 3: 2.
- **Story.** Followed by beat C1-B3 (the free lamp).
- **Source.** `coursework.html#w1d2` (arrays), `coursework.html#w1d2-cfu` (array operations and manipulation); `precourse.html#lesson-3` (default values); `coursework.html#w2-async-lab` (array tasks such as finding the smallest values).

### 1.6 Methods

- **Concept.** A method is a named block with parameters and a return type (`void` if it returns nothing). Calling it passes copies of the argument values, so reassigning a parameter never changes the caller's variable. Variables declared inside a method exist only there. `static` methods belong to the class and can be called without an object. Overloading means several methods with the same name and different parameter lists.
- **Objectives.**
  - Read a method signature: modifiers, return type, name, parameters.
  - Write methods that take parameters and return a value.
  - Explain pass-by-value and local scope with a short trace.
  - Tell which overload a call picks.
- **Challenge mix (6).** MC 1, PO 1, SB 1, FB 1, OL 1, WS 1.
- **Workplace scenario.** Ruth's code review asks you to split a 200-line method before merging; Gavin wants the change live today. [Management, Operations]
- **Difficulty.** 1: 2, 2: 2, 3: 2.
- **Source.** `precourse.html#lesson-7` (method declarations, access modifiers, `static`), `precourse.html#lesson-6` (overloading); `coursework.html#w2d2` (static methods), `coursework.html#w1d2-advanced` (a helper method in an exercise).

### Chapter 1 Performance Review

- **Concept.** Mixes all six lessons: types, operators and conditions, strings, loops, arrays and methods. Passing at 80% in order, or 90% as a test-out (D90, Req 26), restores the Annex and unlocks chapter 2.
- **Objectives.** Show every chapter 1 objective at once, in short programs that combine two or more topics.
- **Challenge mix (8).** MC 1, PO 2, SB 2, FB 1, OL 1, WS 1. At least one gradable challenge per lesson topic.
- **Workplace scenario.** The counter reaches 7 days and Gavin wants to tell the press the checkout is "fixed forever". [Management, Security, Operations]
- **Difficulty.** 1: 2, 2: 3, 3: 3.
- **Story.** Followed by beat C1-B4 (chapter end).
- **Source.** As lessons 1.1–1.6.

## Chapter 2: Object-oriented programming (the Depot)

**Summary.** Modelling the world as objects: classes, constructors, encapsulation, inheritance, polymorphism, interfaces, enums and exceptions. By the end the player can read a small class hierarchy and say which method runs. Story arc: "Special Cases" (story.md).

### 2.1 Classes and objects

- **Concept.** A class is a blueprint; `new` creates an object from it, with its own copy of the fields. A constructor sets the object up and has no return type; if a class declares none, Java provides an empty one, and as soon as it declares any, that free one disappears. `this` refers to the current object and tells a field apart from a parameter with the same name. Variables of class type hold references, which can be `null`. Overriding `toString()` controls how an object prints.
- **Objectives.**
  - Write a class with fields, a constructor and a method, and create objects from it.
  - Explain what a reference holds and what `null` means.
  - Use `this` to fix a parameter that hides a field.
  - Predict the printed form of an object with and without `toString()`.
- **Challenge mix (6).** MC 2, PO 1, SB 1, FB 1, WS 1.
- **Workplace scenario.** Barty asks you to add gift cards by copying the order class "like everyone else does"; doing it properly will take longer. [Operations, Management]
- **Difficulty.** 1: 3, 2: 2, 3: 1.
- **Source.** `coursework.html#w2d1` (classes, objects and encapsulation), `coursework.html#w2d1-cfu` (the field-hiding debug exercise); `precourse.html#lesson-4`, `precourse.html#lesson-6` (constructors).

### 2.2 Encapsulation and static members

- **Concept.** Encapsulation keeps fields `private` and lets other code reach them only through methods that can check what comes in, such as a setter that rejects a negative price. Access modifiers set who can see a member: `private` (the class), package-private (no keyword, the package), `protected` (package and subclasses) and `public` (everyone). Marking a field `static` gives the class one copy instead of one per object: a count of orders created can live on `Order` itself, and every order sees the same number. A `static` method runs without any object, so it has no `this` and can only reach an instance field through an object it is handed. `final` stops a variable from being reassigned.
- **Objectives.**
  - Make fields private and add getters and validating setters.
  - Pick the narrowest access modifier that works.
  - Tell static from instance members, and predict a shared static counter's value.
  - Explain what `final` prevents on a variable.
- **Challenge mix (6).** MC 2, PO 1, SB 1, FB 1, WS 1.
- **Workplace scenario.** Sunniva wants all deploys frozen until the public fields are fixed; Gavin wants the spring sale banner out today. [Security, Management]
- **Difficulty.** 1: 2, 2: 3, 3: 1.
- **Story.** Followed by beat C2-B2 (refund yourself).
- **Source.** `precourse.html#lesson-5` (getters, setters and encapsulation), `precourse.html#lesson-7` (access modifiers, static versus non-static); `coursework.html#w2d1`, `coursework.html#w2d2` (static members).

### 2.3 Inheritance

- **Concept.** `extends` makes a subclass that inherits the fields and methods of its superclass, and Java allows only one superclass. A subclass constructor must call a superclass constructor with `super(...)`, or Java inserts a call to the no-argument one at the start. Since Java 25 a constructor may run statements before `super(...)`, such as checking an argument, as long as they do not read the new object's fields or call its methods. So construction runs in this order: the child's statements before `super(...)`, then the parent constructor, then the rest of the child's. Overriding replaces an inherited method with the same signature; `@Override` asks the compiler to check that it really does. `super.method()` calls the parent's version. Private members are not visible to subclasses, so they cannot be overridden. Every class ultimately extends `Object`.
- **Objectives.**
  - Build a two-level hierarchy with `extends` and `super(...)`.
  - Predict the order constructors run in.
  - Override a method correctly and explain what `@Override` catches.
  - Explain why a private method cannot be overridden.
- **Challenge mix (6).** MC 1, PO 2, SB 1, OL 1, WS 1.
- **Workplace scenario.** A senior colleague's change overrides a method and quietly changes how refunds behave; you are the reviewer. [Operations, Management, Security]
- **Difficulty.** 1: 2, 2: 2, 3: 2.
- **Source.** `coursework.html#w2d2` (core concepts), `coursework.html#w2d2-cfu` (missing `super()` and private-method debug exercises); `precourse.html#lesson-8`, `precourse.html#lesson-9`.

### 2.4 Polymorphism and abstract classes

- **Concept.** A variable of a parent type can hold any subclass object. The declared type decides which methods can be called; the object's actual type decides which version runs, at run time. `instanceof` checks the actual type, and a cast (or a pattern such as `if (p instanceof GiftCard g)`) gives access to subclass methods. Some parents only make sense as a starting point: the shop sells lamps, pans and gift cards, never a plain "product". Marking `Product` as `abstract` makes `new Product()` a compile error, and an `abstract` method (a signature with no body) is a promise the compiler holds each concrete subclass to.
- **Objectives.**
  - Predict which overridden method runs through a parent-type reference.
  - Tell a compile error (method not on the declared type) from a run-time result.
  - Use `instanceof` and casting safely.
  - Write an abstract class with an abstract method and a concrete subclass.
- **Challenge mix (6).** MC 1, PO 2, SB 1, FB 1, WS 1.
- **Workplace scenario.** In a workshop, Gavin asks for "one class that handles every product, like a Swiss army knife". How do you push back? [Management, Operations]
- **Difficulty.** 1: 2, 2: 2, 3: 2.
- **Source.** `coursework.html#w2d2` (run-time method choice, `instanceof` and casting), `coursework.html#w2d2-cfu` (abstract classes, abstract employee hierarchy).

### 2.5 Interfaces and enums

- **Concept.** An interface says what a class can do without saying how: a `PaymentProvider` interface might list `charge` and `refund`, and each provider class writes its own versions. A class may implement any number of interfaces while still extending at most one class. An interface method without a body is implicitly `public` and `abstract`. A `default` method adds a body that implementing classes inherit, and since Java 9 a `private` method with a body can hold helper code for those defaults. A private method therefore always needs a body: no implementing class could see it to supply one. To choose between the two, ask whether the types share data. If they share fields and set-up code, an abstract class can hold them; if they only share an ability, an interface lets types from different families sign up to it. An `enum` names every allowed value of a type, such as `OrderStatus.PAID` and `OrderStatus.SHIPPED`. Each constant is an object, so an enum can carry data per constant (a display label, say) and define methods; a `switch` can branch on it, and `values()` returns the constants in the order they are declared.
- **Objectives.**
  - Define an interface and implement it in two classes.
  - Choose between an interface and an abstract class for a design.
  - Write an enum with a field and a method, and use it in a `switch`.
  - Spot illegal interface code, such as a private abstract method.
- **Challenge mix (7).** MC 2, PO 1, SB 1, FB 1, OL 1, WS 1.
- **Workplace scenario.** The Depot is adding a second courier. Barty wants both couriers handled the same way, Sunniva asks where each courier's access key will be kept, and Gavin has already told the new courier "Monday". [Operations, Security, Management]
- **Difficulty.** 1: 2, 2: 3, 3: 2.
- **Story.** Followed by beat C2-B3 (PayPlume).
- **Source.** `coursework.html#w3d1` (interfaces, abstract classes, the comparison table, enums), `coursework.html#w3d1-cfu` (interface debug exercise, enum with behaviour), `coursework.html#w3-async-lab`.

### 2.6 Exceptions

- **Concept.** An exception interrupts normal flow when something goes wrong. `try` wraps risky code, `catch` handles a matching exception type, and `finally` runs either way. Catch blocks are checked top to bottom, so specific types must come before general ones. Checked exceptions (such as `IOException`) must be caught or declared with `throws`; unchecked ones (`RuntimeException` and its subclasses) need not be. `throw` raises an exception, and a custom exception is a class that extends `Exception` or `RuntimeException`. An empty `catch` hides the problem instead of handling it.
- **Objectives.**
  - Predict output through `try`, `catch` and `finally`, including when nothing is thrown.
  - Order catch blocks correctly.
  - Tell checked from unchecked exceptions and apply `throws`.
  - Write and throw a custom exception with a clear message.
- **Challenge mix (7).** MC 1, PO 2, SB 1, FB 1, OL 1, WS 1.
- **Workplace scenario.** Forty customers were charged twice because an error was silently caught. Gavin wants a name for the post-mortem; you wrote part of that code. [Management, Security, Operations]
- **Difficulty.** 1: 1, 2: 4, 3: 2.
- **Source.** `coursework.html#w3d2` (try / catch / finally), `coursework.html#w3d2-cfu` (banking exception hierarchy); `coursework.html#w3-async-files` (checked exceptions from file access).

### Chapter 2 Performance Review

- **Concept.** Mixes all six lessons: classes and objects, encapsulation and static, inheritance, polymorphism and abstract classes, interfaces and enums, exceptions. Passing at 80% in order, or 90% as a test-out, restores the Depot and unlocks chapter 3.
- **Objectives.** Read and reason about a small hierarchy that uses an interface, an abstract class, an enum and a custom exception together.
- **Challenge mix (8).** MC 1, PO 2, SB 2, FB 1, OL 1, WS 1. At least one gradable challenge per lesson topic.
- **Workplace scenario.** The PayPlume switch-over is ready at 4 p.m. on a Friday, and upstairs has just rung Gavin asking for it live before the weekend. Gavin, who agreed in C2-B3 that Friday was wrong, is wobbling and passes the request on; Barty wants to wait until the following Thursday evening, when his whole team is in. Gavin asks for your recommendation before he decides. The options are advice, not the outcome: the decision is made in beat C2-B4. [Operations, Management, Security]
- **Difficulty.** 1: 2, 2: 3, 3: 3.
- **Story.** Followed by beat C2-B4 (chapter end).
- **Source.** As lessons 2.1–2.6.

## Chapter 3: Collections and streams (Head Office)

**Summary.** Working with groups of objects: lists, maps and sets, what makes two objects equal, passing behaviour as lambdas, and processing data with streams. By the end the player can read a short data pipeline and say what it returns. Story arc: "Stocktake" (story.md).

### 3.1 Lists

- **Concept.** An `ArrayList` is a resizable list that keeps insertion order and allows duplicates. Declare it by its interface, `List<Product> items = new ArrayList<>()`, where the type in angle brackets (a generic) fixes what it holds. Lists hold objects, so primitives are stored as wrapper types (`Integer`, `Double`) through autoboxing. Core methods are `add`, `get`, `set`, `remove`, `size`, `contains` and `indexOf`. On a `List<Integer>`, `remove(1)` removes the element at index 1, not the value 1. `List.of(...)` makes a list that cannot be changed.
- **Objectives.**
  - Choose between an array and a list for a task.
  - Use the core list methods and predict the list's contents after a sequence of calls.
  - Explain the `remove(int)` versus `remove(Object)` trap.
  - Explain why removing elements inside an enhanced `for` over the same list fails.
- **Challenge mix (6).** MC 1, PO 2, SB 1, FB 1, WS 1.
- **Workplace scenario.** The warehouse keeps a paper list of "known broken products" taped to a monitor. Gavin wants it in the system today; nobody owns it. [Operations, Management]
- **Difficulty.** 1: 2, 2: 3, 3: 1.
- **Source.** `coursework.html#w2d1` (resizable lists, the `remove()` overload trap), `coursework.html#w2d1-exercises`; `precourse.html#lesson-10`.

### 3.2 Maps

- **Concept.** A map stores values under unique keys. `put` adds or replaces, `get` returns the value or `null` when the key is missing, `getOrDefault` supplies a fallback, and `containsKey` and `remove` do what they say. Iterate with `keySet()`, `values()` or `entrySet()`. A `HashMap` promises no order, a `LinkedHashMap` keeps insertion order and a `TreeMap` keeps keys sorted. Counting things (words, products, orders per customer) is a common map pattern.
- **Objectives.**
  - Store, look up, replace and remove entries, and predict `get` on a missing key.
  - Iterate a map with `entrySet()` and print key-value pairs.
  - Count occurrences with `getOrDefault` or `merge`.
  - Choose `HashMap`, `LinkedHashMap` or `TreeMap` by the ordering needed.
- **Challenge mix (7).** MC 1, PO 2, SB 1, FB 1, OL 1, WS 1.
- **Workplace scenario.** The warehouse and the website use different product codes for the same item. Who decides which code wins? [Operations, Management]
- **Difficulty.** 1: 2, 2: 3, 3: 2.
- **Story.** Followed by beat C3-B2 (three gnomes, one gnome).
- **Source.** `coursework.html#w3-async-hashmaps` (key-value basics, iteration, HashMap versus ArrayList, TreeMap and LinkedHashMap, word-counter drill); `precourse.html#lesson-11`.

### 3.3 Sets, equality and records

- **Concept.** A `Set` holds no duplicates: `add` returns `false` when the element is already there. `HashSet` and `HashMap` decide "already there" with `hashCode()` and `equals()`, so a class used in them must override both, consistently; overriding only `equals()` lets duplicates in. A `TreeSet` keeps elements sorted. A `record` is a compact, immutable data class whose `equals()`, `hashCode()` and `toString()` are generated from its fields, which makes it a safe set element or map key.
- **Objectives.**
  - Use a set to remove duplicates and predict its size.
  - State the `equals()` / `hashCode()` contract and spot a class that breaks it.
  - Declare a record and predict how two records with the same values compare.
  - Choose between a list, a set and a map for a task.
- **Challenge mix (6).** MC 2, PO 1, SB 1, FB 1, WS 1.
- **Workplace scenario.** Marketing wants duplicate customer accounts merged automatically tonight; Sunniva wants to review the list first; a customer has asked what data you hold about her. [Security, Management]
- **Difficulty.** 1: 2, 2: 2, 3: 2.
- **Story.** Followed by beat C3-B3 (fifty-seven emails).
- **Source.** `coursework.html#w9-async-records` (records), `coursework.html#w9d2-cfu` (records, `equals()` and `hashCode()`); `coursework.html#w8d1-advanced` (sets in entity relationships); `precourse.html#lesson-11`. Sets are only lightly covered in the source.

### 3.4 Lambdas and comparators

- **Concept.** A functional interface has a single abstract method, and a lambda such as `p -> p.price()` is a short way to supply that method. A method reference such as `Product::name` does the same when a lambda would only call one existing method. `Comparator.comparing(...)` builds a sort order from a key, `thenComparing` breaks ties and `reversed()` flips it. Lists take behaviour directly: `sort`, `forEach` and `removeIf`.
- **Objectives.**
  - Read and write simple lambdas, and rewrite one as a method reference.
  - Sort a list by one key, then by a second, in either direction.
  - Use `forEach` and `removeIf` on a list.
  - Recognise a functional interface.
- **Challenge mix (6).** MC 1, PO 1, SB 1, FB 2, WS 1.
- **Workplace scenario.** Gavin wants the product list sorted "by what matters most", and three departments each have a different idea of what that is. [Management, Operations]
- **Difficulty.** 1: 2, 2: 2, 3: 2.
- **Source.** `coursework.html#w9-async-records-exercises` (comparators and method references in exercise solutions), `coursework.html#w7d1` (method references). The source uses lambdas without teaching them as a topic; this lesson goes beyond it.

### 3.5 Streams

- **Concept.** A stream processes a collection as a pipeline: a source (`list.stream()`), intermediate steps (`filter`, `map`, `sorted`, `distinct`, `limit`) and one terminal step (`toList()`, `count()`, `forEach`, `collect`). Nothing runs until the terminal step, and a stream can be used only once. `mapToInt(...).sum()` adds numbers. `Collectors.groupingBy` and `Collectors.toMap` build maps. Steps like `max` and `findFirst` return an `Optional`, which is unwrapped with `orElse` or `orElseThrow` instead of risking `null`.
- **Objectives.**
  - Read a pipeline and predict its result.
  - Write `filter` / `map` / `toList()` pipelines.
  - Group and count with `Collectors.groupingBy`.
  - Handle an `Optional` result without a `NullPointerException`.
- **Challenge mix (7).** MC 1, PO 2, SB 1, FB 1, OL 1, WS 1.
- **Workplace scenario.** Gavin wants the live order feed on the big screen in the Head Office lobby. Sunniva points out that, as built, it would show customers' names and postcodes to anyone walking past. [Management, Security]
- **Difficulty.** 1: 2, 2: 2, 3: 3.
- **Story.** Followed by beat C3-B4 (the dashboard).
- **Source.** `coursework.html#w9-async-records-exercises` and `coursework.html#w9-async-records-advanced` (streams with `map`, `toList()`, `Collectors.groupingBy`, `Collectors.toMap`, `max` with a comparator); `coursework.html#w10d1-cfu` (stream pipelines in tool methods). Streams appear only inside later exercises in the source; this lesson goes beyond it.

### Chapter 3 Performance Review

- **Concept.** Mixes all five lessons: lists, maps, sets and equality, lambdas and comparators, streams. Passing at 80% in order, or 90% as a test-out, restores Head Office and completes the v1 syllabus.
- **Objectives.** Pick the right collection for a task and read a short program that fills it, sorts it and reports on it with a stream.
- **Challenge mix (8).** MC 1, PO 2, SB 2, FB 1, OL 1, WS 1. At least one gradable challenge per lesson topic.
- **Workplace scenario.** At 11 p.m. on stocktake night one aisle is a few units short, and the Depot crew ask what you would tell Barty: report the gap, recount the aisle, or nudge the count so the dashboard is green by morning. The options are advice, not the outcome: beat C3-B5 shows the gap reported. [Operations, Management, Security]
- **Difficulty.** 1: 2, 2: 3, 3: 3.
- **Story.** Followed by beat C3-B5 (chapter end).
- **Source.** As lessons 3.1–3.5.

## Coming soon

The campus shows these as locked "coming soon" buildings (D143). They are not part of v1 and are not detailed here.

| Building | Planned topic | Where the source covers it |
|---|---|---|
| The Greenhouse | Spring Boot and REST APIs | `coursework.html#w4d1` to `#w5d2` |
| The Archive | SQL and Spring Data JPA | `precourse-sql.html`; `coursework.html#w6d1` to `#w8d2` |
| The Gatehouse | Spring Security | `coursework.html#w11d1` |

## Source topics not in v1

Topics the java-dojo material covers that this outline leaves out, for the author to confirm:

- **Reading user input with `Scanner`** (`coursework.html#w2d1`): v1 never runs player code (Req 6.13), so console input has little to test beyond what predict-the-output already covers.
- **File reading and writing** (`coursework.html#w3-async-files`): only its checked exceptions are used, in lesson 2.6.
- **`BigDecimal` for money** (`coursework.html#w3d2`): a natural fit for a checkout story, but a topic of its own. See open question 4.
- **Maven** (`coursework.html#w3d2`), **Git** (`precourse-git.html`, `coursework.html#w1-async-git`), **command-line arguments** (`coursework.html#w1d1`), **Lombok** (`coursework.html#w9-async-records`), **UML diagrams** (`coursework.html#w9d2`): tooling and design topics, not Java-language topics.
- **Linked lists, stacks and queues** (`precourse.html#lesson-11`): the source treats them as overview-only.

## Open questions for the author

Each is the drafter's proposal; approve, change or reject.

1. **Lesson boundaries.** Proposed: 6 / 6 / 5 lessons as above. Strings get their own lesson (1.3) and methods close chapter 1; exceptions close chapter 2 because the source teaches them right after interfaces; records sit with sets (3.3) because their generated `equals()` and `hashCode()` are the point.
2. **Performance Review challenges.** Req 26.1 says each review "SHALL mix challenges from all of that chapter's lessons". Read literally, a review is assembled from the lessons' own challenges; it can also be read as "covers every lesson". Proposed (the second reading): each Performance Review has 8 challenges written for it, at least one per lesson topic, so a test-out cannot be passed from memory of the lesson challenges. The cost is 24 more challenges, 131 in total against "about 100" in D42. Alternative (the literal reading): draw each review's 8 challenges from its lessons' challenges, which keeps the total at 107 and matches Req 26.1 word for word; the review mix lines above would then describe the draw rather than new content. If you choose the proposal, Req 26.1 needs rewording to match.
3. **Scenario difficulty.** Proposed: workplace scenarios are difficulty 1 (10 XP for the best option, less for the others), because they are not graded. Alternative: set difficulty per scenario by how subtle the trade-off is.
4. **`BigDecimal`.** Proposed: leave it out of v1 (the lessons are full) and keep it for a later chapter. Alternative: replace 1.2's ternary and `switch` material with a short money-math section, or add it to 2.6 as the source does.
5. **Source beyond the notes.** Proposed: lessons 3.4 (lambdas) and 3.5 (streams) and parts of 3.3 (sets) go beyond what the java-dojo notes teach directly, using standard Java knowledge. The challenge writer flags anything not traceable to a source section.
6. **Java 25 specifics.** Proposed: mention the compact `void main()` source file in 1.1 and use the `switch` arrow form, `instanceof` patterns and records where they appear, since the platform targets Java 25 (D131). Older forms stay in challenges where the source uses them. One rule changed under the source: it teaches `super(...)` as a constructor's mandatory first line, but Java 25 allows statements before it that do not use the object being built (lesson 2.3). Challenges therefore never mark a statement before `super(...)` as a bug on that ground alone, and constructor-order questions follow the Java 25 order. Alternative: keep the classic form and state in lesson 2.3 that challenges never put statements before `super(...)`.
7. **Scenario premises.** Proposed: the premises above are tied to the story beats in `docs/story.md` so that reputation earned in a lesson feeds the alternative line in the next beat. The challenge writer may rephrase them but keeps the departments.
8. **Ordering inside a lesson.** Proposed: challenges run roughly easy to hard, with the workplace scenario placed in the middle of the run rather than at the start or end, so it breaks up the code questions.
