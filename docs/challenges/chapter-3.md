# Chapter 3 challenges

Format: structured Markdown, identical across all chapter files, for mechanical conversion to the final JSON shape (D85).
One section per lesson, then one for the Performance Review, in syllabus order.
Each challenge is a `###` block with fields in this order: `id`, `type`, `difficulty`, `prompt`, `code` (when used), the type's answer fields, `explanation`, `hint` (optional), `beyond-notes`, `source`.
Types: multiple-choice, predict-output, spot-the-bug, fill-in-blank, order-lines, workplace-scenario.
Fill-in-blank blank marker: `___`. Scenario options carry a `tier` (best | good | poor) and `reputation` deltas for Security, Operations and Management.

## Lesson 3.1 — Lists

Count: 6 challenges

### 3.1-01
- id: 3.1-01
- type: fill-in-blank
- difficulty: 1
- prompt: The Depot's records class keeps two things: the names of its seven aisles, a number that has not changed in years, and the codes of broken products, which the crew add whenever they find one, with no telling how many there will be. The same code is added twice when two of the same product break, and the crew read the codes back in the order they were added. `java.util` is imported. Fill in the type of the `brokenCodes` field.
- code:
  ```java
  class DepotRecords {
      String[] aisles = new String[7];
      ___ brokenCodes;
  }
  ```
- accepted:
  - List<String>
  - ArrayList<String>
  - LinkedList<String>
  - java.util.List<String>
  - java.util.ArrayList<String>
  - java.util.LinkedList<String>
- explanation: An array suits data whose size is known and fixed when the array is created, like seven aisles. A list suits data that grows, or whose size nobody knows yet, because `add` makes room for each new element. An array of broken codes would need a size chosen in advance, and a new array whenever the crew outgrew it. Declaring the field by the interface, `List<String>`, is the usual choice, so the class behind it can change without touching the code that uses it. When the field is filled, it takes `new ArrayList<>()`. Writing `new List<>()` fails to compile, because an interface has no code of its own to run.
- hint: Which of the two has a size you already know today?
- beyond-notes: no
- source: coursework.html#w2d1, precourse.html#lesson-10

### 3.1-02
- id: 3.1-02
- type: predict-output
- difficulty: 2
- prompt: Barty's crew update the list of products on one shelf. What does this code print?
- code:
  ```java
  List<String> shelf = new ArrayList<>();
  shelf.add("rake");
  shelf.add("hose");
  shelf.add(0, "gnome");
  shelf.set(2, "lamp");
  shelf.add("rake");
  System.out.println(shelf);
  System.out.println(shelf.indexOf("rake") + " " + shelf.contains("hose") + " " + shelf.size());
  ```
- expected:
  ```text
  [gnome, rake, lamp, rake]
  1 false 4
  ```
- explanation: After the first two calls the list is `[rake, hose]`. `add(0, "gnome")` inserts at the front and shifts the others right: `[gnome, rake, hose]`. `set(2, "lamp")` replaces the element at index 2, so `hose` is gone: `[gnome, rake, lamp]`. The last `add` appends a second `rake`, because a list allows duplicates. `indexOf` gives the position of the first match (1), `contains("hose")` is `false` now, and the size is 4.
- hint: `add` with an index inserts and shifts; `set` overwrites. Write the list down after every line.
- beyond-notes: no
- source: coursework.html#w2d1, coursework.html#w2d1-exercises

### 3.1-03
- id: 3.1-03
- type: workplace-scenario
- difficulty: 1
- prompt: Barty walks you over to the Depot to show you the warehouse's list of "known broken products": a sheet of paper taped to a monitor, written in at least four different handwritings. Some of the products on it are still for sale on the website. Gavin wants the list "in the system, today". Barty says his crew add to the paper whenever they find something broken, and nobody is actually in charge of it. What do you do?
- options:
  - A: Enter the list in the stock system today, ask Barty to name someone on his crew who owns it from now on, and tell Gavin it is in and who looks after it.
    - tier: best
    - reputation: Security 0, Operations +1, Management +1
  - B: Enter the list in the stock system today and look after it yourself until an owner turns up, while the crew carry on adding to the paper copy in the meantime.
    - tier: good
    - reputation: Security 0, Operations 0, Management +1
  - C: Tell Gavin the list goes in next week, once Barty's crew have agreed who owns it, so that the copy in the system never falls behind the paper one.
    - tier: good
    - reputation: Security 0, Operations +1, Management 0
  - D: Photograph the sheet, save the photo to the shared drive where everyone can find it, and tell Gavin that the list is now in the system.
    - tier: poor
    - reputation: Security 0, Operations -1, Management -1
- explanation: The stock count already lives in four lists that disagree, and two of them have no owner. A list only stays right if someone is responsible for keeping it right. Option A gives Gavin his "today" and gives the list an owner in the team that actually finds the broken products. Option B also meets the deadline, but the paper copy keeps changing, so by Friday there are two lists again, and the person keeping it is you rather than the crew. Option C keeps one accurate list, at the cost of Gavin's deadline; he hears it straight, so he is not misled. Option D adds another copy that nobody can search, and Gavin finds out later that "in the system" meant a photo.
- beyond-notes: no
- source: standard Java

### 3.1-04
- id: 3.1-04
- type: multiple-choice
- difficulty: 2
- prompt: This code is meant to take every code that starts with `OLD` off the list. What happens when it runs?
- code:
  ```java
  List<String> codes = new ArrayList<>(List.of("OLD-1", "OLD-2", "LAMP-7", "HOSE-3"));
  for (String code : codes) {
      if (code.startsWith("OLD")) {
          codes.remove(code);
      }
  }
  System.out.println(codes);
  ```
- options:
  - A: It prints `[LAMP-7, HOSE-3]`.
  - B: It prints `[OLD-2, LAMP-7, HOSE-3]`.
  - C: It throws a `ConcurrentModificationException`.
  - D: It does not compile, because `remove` needs an index.
- correct: C
- explanation: An enhanced `for` walks the list with an iterator, and the iterator checks on every step that the list has not been changed behind its back. Removing `OLD-1` changes the list, so the next step throws `ConcurrentModificationException` before anything is printed. `remove(code)` does compile: on a `List<String>` it removes by value. To remove while looping, use an index loop that counts down from the end, or, from lesson 3.4, `removeIf`. Watch out for one quiet case: if the removed element is the second-to-last, the loop simply ends without throwing, because the size check runs before the modification check, so the last element is never looked at.
- hint: The enhanced `for` hides an object that keeps track of where it is in the list. What does that object expect of the list while it works?
- beyond-notes: yes
- source: coursework.html#w2d1

### 3.1-05
- id: 3.1-05
- type: spot-the-bug
- difficulty: 2
- prompt: Product 3 has been repaired, so this code should take the id 3 off the broken list and print `[12, 7, 1042]`. It prints `[3, 12, 7]` instead. Find the faulty line and pick the fix.
- code:
  ```java
  List<Integer> brokenIds = new ArrayList<>(List.of(3, 12, 7, 1042));
  brokenIds.remove(3);
  System.out.println(brokenIds);
  ```
- buggy-line: 2
- fix-options:
  - A: `brokenIds.remove(Integer.valueOf(3));`
  - B: `brokenIds.remove(brokenIds.get(3));`
  - C: `brokenIds.remove(3 - 1);`
  - D: `brokenIds.remove((int) 3);`
- correct-fix: A
- explanation: `List` has two `remove` methods: one takes an `int` position, the other takes an object to search for. With a plain `int` argument Java picks the index version, so `remove(3)` deletes the element at index 3, which is `1042`. `Integer.valueOf(3)` is an `Integer` object, so the value version runs and the first `3` goes. Option B fetches `1042` and removes that value, option C removes index 2 (the `7`), and option D is the same call as the bug.
- hint: The list holds `Integer` objects, but the argument `3` is a primitive `int`. Which of the two `remove` methods does that match?
- beyond-notes: no
- source: coursework.html#w2d1

### 3.1-06
- id: 3.1-06
- type: predict-output
- difficulty: 3
- prompt: Two loops try to remove every `OLD` code, one counting up and one counting down. What does this code print?
- code:
  ```java
  List<String> up = new ArrayList<>(List.of("OLD-1", "OLD-2", "LAMP-7", "OLD-3", "HOSE-3"));
  List<String> down = new ArrayList<>(up);
  for (int i = 0; i < up.size(); i++) {
      if (up.get(i).startsWith("OLD")) {
          up.remove(i);
      }
  }
  for (int i = down.size() - 1; i >= 0; i--) {
      if (down.get(i).startsWith("OLD")) {
          down.remove(i);
      }
  }
  System.out.println(up);
  System.out.println(down);
  ```
- expected:
  ```text
  [OLD-2, LAMP-7, HOSE-3]
  [LAMP-7, HOSE-3]
  ```
- explanation: `new ArrayList<>(up)` makes a separate copy, so the two loops work on different lists. Counting up, removing `OLD-1` at index 0 slides `OLD-2` into index 0, but `i` moves on to 1 and never looks at it. The same happens after `OLD-3` is removed, so `OLD-2` survives. Counting down, a removal only shifts elements the loop has already checked, so every `OLD` code goes. Neither loop throws, because an index loop has no iterator to notice the change.
- hint: After a removal at index `i`, which element now sits at index `i`, and does the next round look at it?
- beyond-notes: no
- source: coursework.html#w2d1, coursework.html#w2d1-exercises

## Lesson 3.2 — Maps

Count: 7 challenges

### 3.2-01
- id: 3.2-01
- type: predict-output
- difficulty: 1
- prompt: The stock map keeps a count per product code. What does this code print?
- code:
  ```java
  Map<String, Integer> stock = new HashMap<>();
  stock.put("GNOME-01", 12);
  stock.put("HOSE-15", 4);
  stock.put("GNOME-01", 30);
  stock.remove("HOSE-15");
  System.out.println(stock.get("GNOME-01"));
  System.out.println(stock.get("HOSE-15"));
  System.out.println(stock.size());
  ```
- expected:
  ```text
  30
  null
  1
  ```
- explanation: Keys in a map are unique, so the second `put` for `GNOME-01` replaces 12 with 30 instead of adding a new entry. `remove` takes `HOSE-15` out, and `get` on a key that is not there returns `null` rather than throwing. One entry is left.
- hint: Can a map hold the same key twice?
- beyond-notes: no
- source: coursework.html#w3-async-hashmaps, coursework.html#w3-async-cfu

### 3.2-02
- id: 3.2-02
- type: multiple-choice
- difficulty: 2
- prompt: The stocktake report must show every product code with its count, in alphabetical order of code. Codes arrive in the order the scanners read them, and while the report is built the program looks up a code's count thousands of times. Which declaration fits best?
- options:
  - A: `Map<String, Integer> counts = new HashMap<>();`
  - B: `Map<String, Integer> counts = new TreeMap<>();`
  - C: `Map<String, Integer> counts = new LinkedHashMap<>();`
  - D: `List<Integer> counts = new ArrayList<>();`
- correct: B
- explanation: All three maps give fast lookup by key; they differ in the order they iterate. A `TreeMap` keeps its keys sorted, so the report comes out alphabetical with no extra step. A `HashMap` promises no order at all, and a `LinkedHashMap` keeps the order the codes arrived in, which here is scan order. A list of counts has no keys, so finding one product's count means searching for it, and the code is lost unless it is stored somewhere else.
- hint: All three maps find a key quickly. Which one also decides the order the keys come out in?
- beyond-notes: no
- source: coursework.html#w3-async-hashmaps

### 3.2-03
- id: 3.2-03
- type: fill-in-blank
- difficulty: 2
- prompt: This loop counts how many times each product code was scanned. A code seen for the first time has no entry yet. Fill in the map method that returns the current count, or 0 when the code is not in the map.
- code:
  ```java
  Map<String, Integer> counts = new HashMap<>();
  for (String code : scans) {
      counts.put(code, counts.___(code, 0) + 1);
  }
  ```
- accepted:
  - getOrDefault
- explanation: `getOrDefault(key, fallback)` returns the stored value when the key is present and the fallback otherwise. The first scan of a code therefore stores `0 + 1`, and each later scan adds one to what is there. With plain `get`, the first scan would return `null`, and adding 1 to it would throw a `NullPointerException`.
- hint: Plain `get` would return `null` for a new code. You need its cousin that takes a second argument.
- beyond-notes: no
- source: coursework.html#w3-async-hashmaps, coursework.html#w3-async-cfu

### 3.2-04
- id: 3.2-04
- type: workplace-scenario
- difficulty: 1
- prompt: Matching the warehouse list against the website, you find the same rake under two product codes: the warehouse uses the code printed on its shelf labels, and the website uses one created when the shop went online. Plenty of other products are the same. Barty's crew and Gavin's web team each assume their own code is the real one, and nobody has ever decided. What do you do?
- options:
  - A: List every product with more than one code and ask Gavin to make the call with Barty in the room. Until then, keep a map from each code to its product so both systems keep working.
    - tier: best
    - reputation: Security 0, Operations +1, Management +1
  - B: Choose the shelf-label codes yourself, because the warehouse cannot relabel thousands of shelves overnight, switch the website over to them, and tell both teams once the change is done.
    - tier: good
    - reputation: Security 0, Operations +1, Management -1
  - C: Let the website codes win, since the website is where the money comes in, and ask the warehouse crew to relabel every shelf to match over the coming weekend, ready for Monday.
    - tier: poor
    - reputation: Security 0, Operations -1, Management 0
  - D: Leave both codes exactly as they are, and give every product a third, clean code that only the new dashboard uses, so that nobody else has to change a thing.
    - tier: poor
    - reputation: Security 0, Operations -1, Management -1
- explanation: Which code wins is a business decision that affects two departments, so the person who can settle it, Gavin, should make it with the people who live with it, Barty's crew, in the room. Option A brings them the facts and keeps both systems running while they decide; a map from code to product is exactly the tool for that. Option B is probably the right technical answer, but Gavin hears about a change to his website after it has happened. Option C overrules the warehouse and hands it a weekend of relabelling. Option D adds yet another code for the same product, which is how the company got here.
- beyond-notes: no
- source: standard Java

### 3.2-05
- id: 3.2-05
- type: order-lines
- difficulty: 2
- prompt: Put the lines in order to make a method that prints the code and the units of every product with fewer than 5 units in stock, one product per line. Indentation has been removed.
- code:
  ```java
  System.out.println(entry.getKey() + " " + entry.getValue());
  }
  static void printLowStock(Map<String, Integer> stock) {
  if (entry.getValue() < 5) {
  }
  for (Map.Entry<String, Integer> entry : stock.entrySet()) {
  }
  ```
- accepted-orders:
  - 3, 6, 4, 1, 2, 5, 7
- explanation: The method header comes first, then a loop over `entrySet()`, which hands over each key and its value together as a `Map.Entry`. Inside the loop, `getValue()` gives the units, and only when they are below 5 does the line print, with `getKey()` for the code beside the units. The three closing braces end the `if`, the loop and the method. Looping over `keySet()` and calling `get` for each key would also work, but it does a second lookup for every product.
- hint: `entry` must exist before anything can call a method on it.
- beyond-notes: no
- source: coursework.html#w3-async-hashmaps, coursework.html#w3-async-cfu

### 3.2-06
- id: 3.2-06
- type: spot-the-bug
- difficulty: 3
- prompt: This method should count how often each code appears in the scans. It compiles, but the first call throws a `NullPointerException`. Find the faulty line and pick the fix.
- code:
  ```java
  static Map<String, Integer> countScans(List<String> scans) {
      Map<String, Integer> counts = new HashMap<>();
      for (String code : scans) {
          int current = counts.get(code);
          counts.put(code, current + 1);
      }
      return counts;
  }
  ```
- buggy-line: 4
- fix-options:
  - A: `int current = counts.getOrDefault(code, 0);`
  - B: `Integer current = counts.get(code);`
  - C: `int current = counts.containsKey(code) ? counts.get(code) : 1;`
  - D: `int current = counts.size();`
- correct-fix: A
- explanation: The map holds `Integer` objects. For a code not seen before, `get` returns `null`, and storing that in an `int` makes Java unbox it, which throws. `getOrDefault(code, 0)` returns 0 for a new code, so the count starts correctly. Option B delays the same crash to the next line, where `current + 1` unboxes `null`. Option C avoids the crash but starts every new code at 1, so each count ends up one too high. Option D counts the entries in the map, not the scans of this code.
- hint: What does `get` return for a code the map has never seen, and what happens when that value has to become an `int`?
- beyond-notes: no
- source: coursework.html#w3-async-hashmaps, coursework.html#w3-async-cfu

### 3.2-07
- id: 3.2-07
- type: predict-output
- difficulty: 3
- prompt: The pickers' scans are counted with `merge`, which adds 1 to a code's count or stores 1 for a new code. What does this code print?
- code:
  ```java
  Map<String, Integer> picks = new LinkedHashMap<>();
  String[] scans = {"HOSE", "GNOME", "LAMP", "GNOME", "HOSE", "GNOME"};
  for (String code : scans) {
      picks.merge(code, 1, Integer::sum);
  }
  picks.put("HOSE", 0);
  System.out.println(picks);
  System.out.println(new TreeMap<>(picks));
  ```
- expected:
  ```text
  {HOSE=0, GNOME=3, LAMP=1}
  {GNOME=3, HOSE=0, LAMP=1}
  ```
- explanation: `merge(code, 1, Integer::sum)` stores 1 the first time a code appears and otherwise adds 1 to the old value, so the counts are HOSE 2, GNOME 3, LAMP 1. A `LinkedHashMap` keeps the order in which keys were first inserted. Replacing the value for an existing key with `put` does not move it, so `HOSE` stays first even though it now holds 0. Copying the map into a `TreeMap` sorts the keys alphabetically.
- hint: Does giving an existing key a new value count as inserting it again?
- beyond-notes: yes
- source: coursework.html#w3-async-hashmaps

## Lesson 3.3 — Sets, equality and records

Count: 7 challenges

### 3.3-01
- id: 3.3-01
- type: multiple-choice
- difficulty: 1
- prompt: The newsletter list should hold each email address once, however many times someone signs up. Nothing else needs storing about an address. Which declaration fits best?
- options:
  - A: `List<String> addresses = new ArrayList<>();`
  - B: `Set<String> addresses = new HashSet<>();`
  - C: `Map<String, String> addresses = new HashMap<>();`
  - D: `String[] addresses = new String[1000];`
- correct: B
- explanation: A set refuses duplicates by itself: adding an address that is already there changes nothing, and `add` returns `false` to say so. A list or an array would store the address again on every sign-up unless extra code checks first, and the array also caps the list at 1,000. A map's keys are unique too, but a map pairs every key with a value, and here there is nothing to store as a value.
- hint: Which of these collections, by its own rules, cannot hold the same element twice?
- beyond-notes: yes
- source: coursework.html#w8d2, coursework.html#w3-async-hashmaps

### 3.3-02
- id: 3.3-02
- type: fill-in-blank
- difficulty: 2
- prompt: A `Price` must never be negative. Fill in the blank to finish the compact constructor, the constructor a record can declare without a parameter list, which runs every time a `Price` is created.
- code:
  ```java
  record Price(BigDecimal amount) {
      ___ {
          if (amount.signum() < 0) {
              throw new IllegalArgumentException("negative price: " + amount);
          }
      }
  }
  ```
- accepted:
  - Price
  - public Price
  - protected Price
- explanation: A compact constructor is written as the record's name followed straight by a block, with no brackets and no parameters: it receives the record's components automatically and assigns them to the fields after its body has run. Throwing in the body stops a negative `Price` from ever existing. `signum()` returns -1, 0 or 1 for a negative, zero or positive `BigDecimal`. Adding `public` or `protected` is allowed too, because the constructor may be more visible than the record, never less, so only `private` is ruled out here.
- hint: An ordinary constructor is the class name followed by a parameter list. A compact one drops part of that.
- beyond-notes: no
- source: coursework.html#w9-async-records-advanced, coursework.html#w9-async-records-exercises

### 3.3-03
- id: 3.3-03
- type: predict-output
- difficulty: 2
- prompt: The same product code goes into two sets, once wrapped in a record and once in a plain class. What does this program print?
- code:
  ```java
  record Sku(String code) { }

  class Box {
      String code;
      Box(String code) { this.code = code; }
  }

  void main() {
      Set<Sku> skus = new HashSet<>();
      skus.add(new Sku("G1"));
      System.out.println(skus.add(new Sku("G1")));
      Set<Box> boxes = new HashSet<>();
      boxes.add(new Box("G1"));
      System.out.println(boxes.add(new Box("G1")));
      System.out.println(skus.size() + " " + boxes.size() + " " + new Sku("G1"));
  }
  ```
- expected:
  ```text
  false
  true
  1 2 Sku[code=G1]
  ```
- explanation: A record gets `equals()`, `hashCode()` and `toString()` generated from its components, so two `Sku("G1")` objects are equal and the set refuses the second one: `add` returns `false`. `Box` overrides neither method, so it inherits the versions from `Object`, which treat every object as different from every other. The second box goes in and `add` returns `true`. The generated `toString()` prints the record's name and its components in square brackets.
- hint: What does `HashSet` ask an object before deciding that it is "already there", and which of the two types answers by its values?
- beyond-notes: yes
- source: coursework.html#w9-async-records, coursework.html#w8d2-advanced

### 3.3-04
- id: 3.3-04
- type: workplace-scenario
- difficulty: 1
- prompt: This morning Marketing found hundreds of customers with more than one account and wants a job to merge them all automatically tonight, before the next newsletter goes out. Sunniva wants to read the list of accounts to be merged before anything runs. Meanwhile a customer has emailed asking what personal data Marrowby & Teale holds about her, and her name turns up on more than one account. What do you tell Marketing and Sunniva?
- options:
  - A: Hold the merge, build the list of likely duplicates for Sunniva, agree a review date with her and give Marketing that date, and pass the customer's request to Sunniva to answer across every account.
    - tier: best
    - reputation: Security +1, Operations 0, Management +1
  - B: Hold the merge until Sunniva has reviewed the list, and reply to the customer yourself tonight with everything held on the account she emailed from, so that she is not left waiting for an answer.
    - tier: good
    - reputation: Security -1, Operations 0, Management 0
  - C: Run the merge tonight only for accounts whose email addresses match exactly, character for character, and leave every less certain match on a list for Sunniva to review later in the week.
    - tier: good
    - reputation: Security -2, Operations 0, Management +1
  - D: Let Marketing's job merge everything tonight as planned; Sunniva can check the results first thing in the morning, and the customer will then have one tidy account to ask about.
    - tier: poor
    - reputation: Security -2, Operations 0, Management 0
- explanation: Merging accounts cannot easily be undone, and deciding that two accounts are the same person is the exact question this lesson is about: a rule that is too loose merges strangers, and one that is too strict misses real duplicates. Option A gives Sunniva her review, gives Marketing a clear date instead of a vague "later", and gets the customer a complete answer. Option B is kind to the customer, but answering a data request from one account, outside Security's process, gives her an incomplete answer. Option C is a fair compromise for Marketing and keeps the merge to the most certain matches, but it still runs a merge that cannot be undone, which Sunniva asked to read first, and it leaves the customer's request unanswered, so Security takes it as badly as D. Option D trades a newsletter deadline for a change nobody has checked, on data a customer has just asked about.
- beyond-notes: no
- source: standard Java

### 3.3-05
- id: 3.3-05
- type: multiple-choice
- difficulty: 2
- prompt: A class overrides `equals()` and `hashCode()` so that it can be used in a `HashSet` and as a `HashMap` key. Which rule must the two methods follow?
- options:
  - A: If two objects are equal by `equals()`, they must return the same `hashCode()`.
  - B: If two objects return the same `hashCode()`, they must be equal by `equals()`.
  - C: Every object must return a `hashCode()` that no other object returns.
  - D: `hashCode()` must use every field, including any that `equals()` ignores.
- correct: A
- explanation: A `HashSet` first uses the hash code to pick the bucket where an element would live, and only then calls `equals()` on what it finds there. If two equal objects had different hash codes, they would land in different buckets, `equals()` would never be called, and the duplicate would get in. The reverse is not required: different objects may share a hash code; that only makes lookups slower. Using a field that `equals()` ignores, as option D demands, is exactly what breaks the rule.
- hint: Think about the order in which a `HashSet` uses the two methods.
- beyond-notes: no
- source: coursework.html#w8d2, coursework.html#w8d2-advanced

### 3.3-06
- id: 3.3-06
- type: fill-in-blank
- difficulty: 3
- prompt: A record is only shallowly immutable: if `items` is a normal `ArrayList`, the caller can keep changing that list after creating the `Basket`, and the basket changes with it. Fill in the blank so that each basket keeps its own copy that nobody can change.
- code:
  ```java
  record Basket(String customer, List<String> items) {
      Basket {
          items = List.___(items);
      }
  }
  ```
- accepted:
  - copyOf
- explanation: The record's field is final, so it always points at the same list, but that says nothing about what is inside the list. `List.copyOf` makes a new list holding the same elements, which cannot be changed: `add` or `remove` on it throws `UnsupportedOperationException`. Assigning it to the parameter `items` in the compact constructor means the copy, not the caller's list, is what ends up in the field. This matters for sets and maps too: a record whose list changes after it was added to a `HashSet` gets a new hash code, and the set can no longer find it.
- hint: You need a `List` method that builds a new unmodifiable list from an existing collection.
- beyond-notes: yes
- source: coursework.html#w9-async-records-advanced, coursework.html#w9-async-records

### 3.3-07
- id: 3.3-07
- type: spot-the-bug
- difficulty: 3
- prompt: Two sign-ups with the same email address should count as one customer in a `HashSet<Customer>`, even if they signed up at different times. The set ends up holding both. Find the faulty line and pick the fix.
- code:
  ```java
  class Customer {
      private final String email;
      private final long signedUpAt;

      Customer(String email, long signedUpAt) {
          this.email = email;
          this.signedUpAt = signedUpAt;
      }

      @Override
      public boolean equals(Object o) {
          return o instanceof Customer other && email.equals(other.email);
      }

      @Override
      public int hashCode() {
          return Objects.hash(email, signedUpAt);
      }
  }
  ```
- buggy-line: 17
- fix-options:
  - A: `return Objects.hash(email);`
  - B: `return Objects.hash(signedUpAt);`
  - C: `return super.hashCode();`
  - D: `return email.hashCode() + (int) signedUpAt;`
- correct-fix: A
- explanation: `equals()` says two customers are the same when their emails match, but `hashCode()` also mixes in the sign-up time. Two equal customers then get different hash codes, the set looks in the wrong bucket, never calls `equals()`, and keeps both. Building the hash from `email` alone, the same field `equals()` uses, keeps the pair consistent. Options B, C and D all still give equal customers different hash codes. The `equals()` method is fine as it is: it uses the `instanceof` pattern, which checks the type and names the cast result in one step.
- hint: List the fields `equals()` compares, then the fields `hashCode()` uses. Are they the same?
- beyond-notes: yes
- source: coursework.html#w8d2, coursework.html#w8d2-advanced

## Lesson 3.4 — Lambdas and comparators

Count: 7 challenges

### 3.4-01
- id: 3.4-01
- type: multiple-choice
- difficulty: 1
- prompt: `Product` is the record `record Product(String name, int stock)`. Which of these types can the lambda `p -> p.stock() == 0` implement?
- options:
  - A: `interface StockCheck { boolean test(Product p); }`
  - B: `interface StockCheck { boolean test(Product p); boolean strict(Product p); }`
  - C: `interface StockCheck { }`
  - D: `abstract class StockCheck { abstract boolean test(Product p); }`
- correct: A
- explanation: A lambda supplies the body of exactly one method, so it can only stand for a functional interface: an interface with a single abstract method. Option A has one. Option B has two, so Java cannot tell which one the lambda is meant to be, and option C has none to supply. Option D has one abstract method but is a class, and a lambda can never stand for a class, abstract or not.
- hint: A lambda has one parameter list and one body. How many methods can it fill in?
- beyond-notes: yes
- source: coursework.html#w7d1, coursework.html#w9-async-records-advanced

### 3.4-02
- id: 3.4-02
- type: fill-in-blank
- difficulty: 2
- prompt: The second `forEach` should print the same lines as the first, but with a method reference instead of a lambda. Fill in the method reference.
- code:
  ```java
  List<String> lowStock = List.of("HOSE-15", "RAKE-02");
  lowStock.forEach(code -> System.out.println(code));
  lowStock.forEach(___);
  ```
- accepted:
  - System.out::println
- explanation: `forEach` runs the given code once for every element. The lambda does nothing except pass its argument to `System.out.println`, which is exactly the case a method reference is for: `System.out::println` means "call `println` on `System.out` with each element". Written as `object::method`, the method name has no brackets after it, because the reference only names the method; `forEach` calls it later.
- hint: A method reference is written with two colons, and the method name gets no brackets.
- beyond-notes: yes
- source: coursework.html#w9-async-records-advanced, coursework.html#w7d1

### 3.4-03
- id: 3.4-03
- type: predict-output
- difficulty: 2
- prompt: `Product` defines its own natural order. What does this program print?
- code:
  ```java
  class Product implements Comparable<Product> {
      String name;
      int stock;

      Product(String name, int stock) {
          this.name = name;
          this.stock = stock;
      }

      @Override
      public int compareTo(Product other) {
          return Integer.compare(this.stock, other.stock);
      }

      @Override
      public String toString() {
          return name;
      }
  }

  void main() {
      List<Product> products = new ArrayList<>(List.of(
              new Product("Gnome", 42), new Product("Hose", 2), new Product("Lamp", 7)));
      Collections.sort(products);
      System.out.println(products);
      products.sort(Comparator.comparing(p -> p.name));
      System.out.println(products);
  }
  ```
- expected:
  ```text
  [Hose, Lamp, Gnome]
  [Gnome, Hose, Lamp]
  ```
- explanation: `Collections.sort` with no comparator uses the natural order from `compareTo`. `Integer.compare` returns a negative number when this product has less stock, so the list goes from lowest stock to highest: 2, 7, 42. The second sort passes a `Comparator` built from a lambda that picks the name, which overrides the natural order for that one call, so the list ends up alphabetical. `toString()` returns the name, which is why only names are printed.
- hint: The first sort has no comparator. Where does it get its order from?
- beyond-notes: no
- source: coursework.html#w2d2-advanced, coursework.html#w9-async-records-advanced

### 3.4-04
- id: 3.4-04
- type: workplace-scenario
- difficulty: 1
- prompt: Gavin wants the product list sorted "by what matters most" before the All-Hands. Marketing says newest products first. Barty says his crew need the lowest stock first, so they can see what to reorder. When you ask Gavin which one, he says "both". What do you do?
- options:
  - A: Ask who reads each list, then build two sort orders: newest first on the shop's product pages and lowest stock first on the warehouse screen. Show Gavin both first.
    - tier: best
    - reputation: Security 0, Operations +1, Management +1
  - B: Build one order that covers both: lowest stock first, and newest first among products with the same stock. Tell Marketing and the warehouse that it is a compromise.
    - tier: good
    - reputation: Security 0, Operations +1, Management 0
  - C: Sort newest first everywhere, since the All-Hands is about the shop, and tell the warehouse crew they can scroll down the list to find the products running low.
    - tier: poor
    - reputation: Security 0, Operations -1, Management 0
  - D: Pick whichever order you think matters most, ship it without mentioning it to anyone, and wait to see whether Marketing or the warehouse crew complain about it.
    - tier: poor
    - reputation: Security 0, Operations -1, Management -1
- explanation: "Both" usually means two audiences with two needs. A comparator is cheap to write, so the shop and the warehouse can each have the order that suits them, and Gavin sees it before the All-Hands rather than during it. Option B is a reasonable reading of "both" and suits the warehouse, but the shop still does not show newest first. Option C pleases Marketing and leaves the warehouse hunting for low stock. Option D gives nobody what they asked for and tells nobody what changed.
- beyond-notes: no
- source: standard Java

### 3.4-05
- id: 3.4-05
- type: fill-in-blank
- difficulty: 2
- prompt: `Product` is the record `record Product(String name, int stock)`, and `products` is an `ArrayList<Product>`. Marketing's gift-guide email should list only products a customer can buy today. Complete the lambda so that `removeIf` drops every product with no stock. Its body is already written.
- code:
  ```java
  products.removeIf(___ p.stock() == 0);
  ```
- accepted:
  - p ->
  - p->
  - (p) ->
  - (p)->
  - (Product p) ->
  - (Product p)->
  - (var p) ->
  - (var p)->
- explanation: A lambda is a parameter list, an arrow, then a body. `removeIf` expects a `Predicate<Product>`, a function that takes one product and returns a `boolean`, and it removes every product for which the body returns `true`. Java works out the parameter's type from the list, so a single parameter can be written bare, without a type or brackets. Once the type is written out, the brackets are required: `Product p -> ...` does not compile.
- hint: The body already uses the name `p`, so the lambda has to declare it. What separates a lambda's parameters from its body?
- beyond-notes: yes
- source: coursework.html#w5d1-advanced

### 3.4-06
- id: 3.4-06
- type: predict-output
- difficulty: 3
- prompt: Marketing's homepage banner promotes the products the shop has most of: it leaves out anything that has run out and shows the best-stocked first. What does this program print?
- code:
  ```java
  record Item(String name, int stock) { }

  void main() {
      List<Item> items = new ArrayList<>(List.of(
              new Item("rake", 3), new Item("Gnome", 3), new Item("hose", 0), new Item("Lamp", 7)));
      items.removeIf(i -> i.stock() == 0);
      items.sort(Comparator.comparingInt(Item::stock).reversed().thenComparing(Item::name));
      items.forEach(i -> System.out.println(i.name() + " " + i.stock()));
  }
  ```
- expected:
  ```text
  Lamp 7
  Gnome 3
  rake 3
  ```
- explanation: `removeIf` deletes every element for which the lambda returns `true`, so `hose` goes. `reversed()` flips the stock order to highest first, and because it comes before `thenComparing`, it flips only the stock comparison. The tie between the two items with 3 units is then settled by name, A–Z. Strings compare by character code, and every capital letter comes before every lower-case one, so `Gnome` sorts before `rake`.
- hint: Two things to check: what `reversed()` applies to at that point in the chain, and how a capital G compares with a small r.
- beyond-notes: yes
- source: coursework.html#w5d1-advanced, coursework.html#w9-async-records-advanced

### 3.4-07
- id: 3.4-07
- type: spot-the-bug
- difficulty: 3
- prompt: `Product` is the record `record Product(String name, int launchYear)`. The shop wants the newest products first, and products from the same year in A–Z order of name. Newest first works, but each year's products come out Z–A. Find the faulty line and pick the fix.
- code:
  ```java
  // Newest first; products from the same year in A-Z order of name
  static void sortForShop(List<Product> products) {
      products.sort(Comparator.comparingInt(Product::launchYear).thenComparing(Product::name).reversed());
  }
  ```
- buggy-line: 3
- fix-options:
  - A: `products.sort(Comparator.comparingInt(Product::launchYear).reversed().thenComparing(Product::name));`
  - B: `products.sort(Comparator.comparingInt(Product::launchYear).thenComparing(Product::name));`
  - C: `products.sort(Comparator.comparing(Product::name).thenComparingInt(Product::launchYear).reversed());`
  - D: `products.sort(Comparator.comparingInt(Product::launchYear).reversed().thenComparing(Product::name).reversed());`
- correct-fix: A
- explanation: `reversed()` flips everything built before it in the chain. At the end, it reverses the year order and the name tie-breaker together, so names come out Z–A. Calling it straight after `comparingInt` flips only the year, and `thenComparing` then adds the name in its normal A–Z order. Option B is oldest first. Option C sorts by name first, Z–A. Option D reverses twice, which puts the years back to oldest first and the names Z–A.
- hint: `reversed()` returns a new comparator that reverses the one it was called on. What has been built when it is called?
- beyond-notes: yes
- source: coursework.html#w9-async-records-advanced

## Lesson 3.5 — Streams

Count: 7 challenges

### 3.5-01
- id: 3.5-01
- type: multiple-choice
- difficulty: 1
- prompt: In the pipeline `orders.stream().filter(o -> o.paid()).map(o -> o.region()).sorted().count()`, which step is the terminal operation, the one that makes the stream actually do its work?
- options:
  - A: `filter`
  - B: `map`
  - C: `sorted`
  - D: `count`
- correct: D
- explanation: `filter`, `map` and `sorted` are intermediate steps: each one only adds a stage to the pipeline and returns another stream, and nothing is processed yet. `count` is terminal: it asks for a result, so the elements finally flow through every stage, and it returns a `long` instead of a stream. After a terminal step the stream is used up and cannot be used again.
- hint: Which of these returns something that is no longer a stream?
- beyond-notes: yes
- source: coursework.html#w10d1, coursework.html#w9-async-records-exercises

### 3.5-02
- id: 3.5-02
- type: fill-in-blank
- difficulty: 2
- prompt: `Order` is the record `record Order(String code, int pence)`. Fill in the terminal step that collects the codes of orders over £50 into a list.
- code:
  ```java
  List<String> bigOrders = orders.stream()
          .filter(o -> o.pence() > 5000)
          .map(Order::code)
          .___();
  ```
- accepted:
  - toList
- explanation: `filter` keeps the orders whose total is over 5,000 pence, `map` turns each remaining order into its code, and `toList()` gathers the results into a `List` that cannot be changed afterwards. Older code writes `.collect(Collectors.toList())` for the same job; it does not fit this blank, which is followed by empty brackets.
- hint: The result is a `List`, and the method name says so.
- beyond-notes: yes
- source: coursework.html#w9-async-records-exercises, coursework.html#w10d1

### 3.5-03
- id: 3.5-03
- type: predict-output
- difficulty: 2
- prompt: What does this pipeline over a morning's scans print?
- code:
  ```java
  List<String> scans = List.of("hose", "gnome", "rake", "gnome", "lamp", "hose", "trowel");
  List<String> report = scans.stream()
          .distinct()
          .filter(s -> !s.equals("rake"))
          .map(String::toUpperCase)
          .sorted()
          .limit(3)
          .toList();
  System.out.println(report);
  ```
- expected:
  ```text
  [GNOME, HOSE, LAMP]
  ```
- explanation: `distinct` drops repeats and keeps first appearances: hose, gnome, rake, lamp, trowel. `filter` removes `rake`. `map` turns each word into capitals, `sorted` puts them in alphabetical order (GNOME, HOSE, LAMP, TROWEL), and `limit(3)` keeps the first three. `toList()` collects them, and printing a list shows its elements in square brackets.
- hint: Apply the steps one at a time, in the order written, and write down what is left after each.
- beyond-notes: yes
- source: coursework.html#w10d1, coursework.html#w9-async-records-exercises

### 3.5-04
- id: 3.5-04
- type: workplace-scenario
- difficulty: 1
- prompt: Gavin wants the live order feed on the big screen in the Head Office lobby, in time for the All-Hands. As built, each line of the feed shows the customer's name, their postcode and what they bought. Sunniva points out that anyone walking through the lobby, visitors and couriers included, could read it. What do you do?
- options:
  - A: Change the feed to show totals instead of people: orders per hour, orders per region, failed orders. Show Gavin and Sunniva the new version before it goes up.
    - tier: best
    - reputation: Security +1, Operations 0, Management +1
  - B: Keep the feed as it is, but cut each name down to initials and each postcode to its first half, and put it on the lobby screen today, as Gavin asked.
    - tier: good
    - reputation: Security -1, Operations 0, Management +1
  - C: Keep the lobby screen switched off until Sunniva has reviewed the whole feed line by line, and tell Gavin it may not be ready in time for the All-Hands.
    - tier: good
    - reputation: Security +1, Operations 0, Management -1
  - D: Put the feed up as built; the lobby is mostly staff anyway, and watching real orders come in from real customers is the whole point of having the screen.
    - tier: poor
    - reputation: Security -2, Operations 0, Management 0
- explanation: What Gavin wants on the screen is the sense that orders are flowing, and that does not need anyone's name. A stream that groups orders by hour or region and counts them gives him a livelier dashboard and shows no personal data, and showing it to both of them first means no surprises on the day. Option B keeps the deadline, but initials plus part of a postcode can still point to a real person, and Sunniva, who raised the problem, never gets to check the fix. Option C protects customers, but Gavin is left with a blank screen and a problem rather than a choice. Option D puts customers' details in front of anyone who walks in.
- beyond-notes: no
- source: standard Java

### 3.5-05
- id: 3.5-05
- type: order-lines
- difficulty: 3
- prompt: `Product` is the record `record Product(String name, int stock, int pricePence)`. Put the lines in order to make a method that returns the name of the most expensive product that is in stock, or `"nothing in stock"` when none is. Indentation has been removed.
- code:
  ```java
  .map(Product::name)
  static String priciestInStock(List<Product> products) {
  .orElse("nothing in stock");
  .filter(p -> p.stock() > 0)
  }
  return products.stream()
  .max(Comparator.comparingInt(Product::pricePence))
  ```
- accepted-orders:
  - 2, 6, 4, 7, 1, 3, 5
- explanation: The stream first keeps only products in stock, then `max` picks the dearest of those. `max` returns an `Optional<Product>`, because the stream might be empty. `map(Product::name)` turns the product inside the `Optional`, if there is one, into its name, and `orElse` supplies the fallback text when there is none. Moving `filter` after `max` would still compile, because `Optional` has a `filter` method too, but it would answer a different question: it would find the dearest product overall and then return the fallback if that one happened to be out of stock.
- hint: `max` ends the stream and hands back an `Optional`. Which lines only make sense on the stream, and which on the `Optional`?
- beyond-notes: yes
- source: coursework.html#w9-async-records-advanced, coursework.html#w7d1, coursework.html#w7d2

### 3.5-06
- id: 3.5-06
- type: predict-output
- difficulty: 3
- prompt: The dashboard groups orders by region. What does this program print?
- code:
  ```java
  record Order(String region, int pence) { }

  void main() {
      List<Order> orders = List.of(
              new Order("North", 1200), new Order("South", 800), new Order("North", 450),
              new Order("West", 3000), new Order("South", 800));
      Map<String, Long> perRegion = new TreeMap<>(orders.stream()
              .collect(Collectors.groupingBy(Order::region, Collectors.counting())));
      System.out.println(perRegion);
      int bigTotal = orders.stream()
              .filter(o -> o.pence() >= 800)
              .mapToInt(Order::pence)
              .sum();
      System.out.println(bigTotal);
  }
  ```
- expected:
  ```text
  {North=2, South=2, West=1}
  5800
  ```
- explanation: `groupingBy(Order::region, Collectors.counting())` builds a map from each region to the number of orders in it. Both `South` orders count, even though they are identical, because the stream does not remove duplicates unless told to. The result is copied into a `TreeMap`, so the regions print in alphabetical order. The second pipeline keeps orders of at least 800 pence (1200, 800, 3000 and 800; the 450 is dropped), `mapToInt` turns them into plain `int` values, and `sum` adds them up: 5800.
- hint: Is `>=` inclusive? And does grouping care that two orders are identical?
- beyond-notes: yes
- source: coursework.html#w9-async-records-advanced, coursework.html#w9-async-records-exercises

### 3.5-07
- id: 3.5-07
- type: spot-the-bug
- difficulty: 3
- prompt: `Order` is the record `record Order(String code, boolean backordered)`. The dashboard shows the code of the first order waiting for stock, or `none` when there is no such order. On a good day, with nothing waiting, the call throws an exception. Find the faulty line and pick the fix.
- code:
  ```java
  static String firstBackorder(List<Order> orders) {
      Optional<Order> first = orders.stream()
              .filter(Order::backordered)
              .findFirst();
      return first.get().code();
  }
  ```
- buggy-line: 5
- fix-options:
  - A: `return first.map(Order::code).orElse("none");`
  - B: `return first == null ? "none" : first.get().code();`
  - C: `return first.orElse(null).code();`
  - D: `return first.get().code() == null ? "none" : first.get().code();`
- correct-fix: A
- explanation: `findFirst` returns an `Optional`, which is empty when no order matches. Calling `get()` on an empty `Optional` throws `NoSuchElementException`. `map(Order::code)` turns a present order into its code and leaves an empty `Optional` empty, and `orElse("none")` then supplies the text. Option B never helps, because the `Optional` itself is never `null`. Option C swaps the exception for a `NullPointerException`, and option D still calls `get()` first.
- hint: What is inside the `Optional` on a day when no order is waiting? Look for a way to say what to use instead, without opening the `Optional` first.
- beyond-notes: yes
- source: coursework.html#w7d1, coursework.html#w7d1-cfu, coursework.html#w7d2

## Performance Review 3.PR

Count: 8 challenges

### 3.PR-01
- id: 3.PR-01
- type: multiple-choice
- difficulty: 1
- prompt: On stocktake night Barty's crew need the shelf location of a product from its code, thousands of times. Which structure fits best?
- options:
  - A: A `List` of "code, shelf" pairs, searched from the start each time
  - B: A `Map` with the product code as the key and the shelf as the value
  - C: A `Set` holding every product code exactly once, in any order
  - D: An array of shelves, read at the product's position in the catalogue
- correct: B
- explanation: Looking something up by a unique code is what a map is for: `get(code)` goes straight to the shelf without checking every entry. A list has to be searched from the start until the code turns up. A set can say whether a code exists, but it stores nothing alongside it. An array indexed by catalogue position only works if every code is first turned into a position, which is a lookup of its own.
- hint: The crew start from a code and want one piece of information that belongs to it.
- beyond-notes: no
- source: coursework.html#w3-async-hashmaps

### 3.PR-02
- id: 3.PR-02
- type: predict-output
- difficulty: 2
- prompt: The crew record what is on one aisle. What does this code print?
- code:
  ```java
  List<String> aisle = new ArrayList<>(List.of("hose", "hose", "rake"));
  aisle.add(1, "gnome");
  aisle.remove("hose");
  aisle.set(aisle.size() - 1, "trowel");
  System.out.println(aisle + " " + aisle.indexOf("hose") + " " + aisle.contains("rake"));
  ```
- expected:
  ```text
  [gnome, hose, trowel] 1 false
  ```
- explanation: `add(1, "gnome")` inserts at index 1: `[hose, gnome, hose, rake]`. `remove("hose")` removes only the first match: `[gnome, hose, rake]`. `set` with index `size() - 1` replaces the last element, so `rake` becomes `trowel`. The remaining `hose` is at index 1, and the list no longer contains `rake`.
- hint: When a list holds the same value twice, which one does `remove(Object)` take?
- beyond-notes: no
- source: coursework.html#w2d1

### 3.PR-03
- id: 3.PR-03
- type: fill-in-blank
- difficulty: 2
- prompt: Shelves should sort by aisle number, lowest first, whenever a list of them is sorted without a comparator. Fill in the `Integer` method that compares the two aisle numbers.
- code:
  ```java
  record Shelf(int aisle, String code) implements Comparable<Shelf> {
      @Override
      public int compareTo(Shelf other) {
          return Integer.___(this.aisle, other.aisle);
      }
  }
  ```
- accepted:
  - compare
- explanation: `compareTo` defines the natural order: it returns a negative number when this shelf should come first, zero for a tie and a positive number otherwise. `Integer.compare(a, b)` returns exactly that for two `int` values, so `Collections.sort` or `list.sort(null)` puts the lowest aisle first. A record can implement an interface like any class.
- hint: The `Integer` class has a static method that takes two numbers and returns negative, zero or positive.
- beyond-notes: no
- source: coursework.html#w2d2-advanced

### 3.PR-04
- id: 3.PR-04
- type: workplace-scenario
- difficulty: 1
- prompt: It is 11 p.m. on stocktake night at Marrowby & Teale. Every aisle in the warehouse has been counted, and all but one match the stock system; that one is a few units short. In the morning the stock dashboard goes up in front of the whole company, and Gavin, the vice president who promised a clean count, will be presenting it. The warehouse crew ask you what they should tell Barty, who runs the Depot and signs off the count. What do you advise?
- options:
  - A: Recount that aisle now with two people, and if it is still short, put the real number on the dashboard with a note that it was counted twice.
    - tier: best
    - reputation: Security +1, Operations +1, Management +1
  - B: Put the gap on the dashboard now, exactly as it was counted, and recount the aisle in the morning, so that nothing on the board is a guess.
    - tier: good
    - reputation: Security +1, Operations 0, Management 0
  - C: Recount that aisle now, and if it is still short, leave its number off the dashboard until somebody can explain where the missing units went.
    - tier: good
    - reputation: Security 0, Operations +1, Management -1
  - D: Nudge the count to match the system so the whole dashboard is green by morning, and look for the missing units quietly next week.
    - tier: poor
    - reputation: Security -1, Operations -1, Management -1
- explanation: A count late at night can be wrong, so a second count is worth half an hour; after that, the number is the number. Option A checks once and then reports what is really there, which is the only kind of dashboard worth presenting. Option B is honest, but a tired single count might show a gap that is not real, in front of the whole company. Option C checks the count but then hides an awkward number, which Gavin would rather hear about now than be asked about on stage. Option D makes every other number on the board harder to trust, and a loss hidden in the stock records tonight is still missing next week, only now nobody knows where to look.
- beyond-notes: no
- source: standard Java

### 3.PR-05
- id: 3.PR-05
- type: spot-the-bug
- difficulty: 2
- prompt: Every count should store its code trimmed and in capitals, so that `" gnome-01"` and `"GNOME-01"` count as the same product. This record does not compile. Find the faulty line and pick the fix.
- code:
  ```java
  record Count(String code, int units) {
      Count {
          if (units < 0) {
              throw new IllegalArgumentException("negative count: " + units);
          }
          this.code = code.trim().toUpperCase();
      }
  }
  ```
- buggy-line: 6
- fix-options:
  - A: `code = code.trim().toUpperCase();`
  - B: `this.code() = code.trim().toUpperCase();`
  - C: `String code = code.trim().toUpperCase();`
  - D: `code.trim().toUpperCase();`
- correct-fix: A
- explanation: In a compact constructor the fields are assigned automatically after the body ends, from the parameters, so the body may not assign `this.code` itself. To tidy a value, reassign the parameter: `code = ...`, and the tidied value is what lands in the field. Option B tries to assign to a method call, and option C declares a second variable called `code`, which clashes with the parameter; neither compiles. Option D compiles but throws its result away, because strings never change in place.
- hint: A compact constructor works on its parameters. Who copies them into the fields, and when?
- beyond-notes: no
- source: coursework.html#w9-async-records-advanced, coursework.html#w9-async-records-exercises

### 3.PR-06
- id: 3.PR-06
- type: predict-output
- difficulty: 3
- prompt: The shortfall map holds how many units each product is short. What does this code print?
- code:
  ```java
  Map<String, Integer> shortfall = new TreeMap<>(Map.of("hose", 2, "gnome", 0, "rake", 1, "lamp", 0));
  List<String> report = shortfall.entrySet().stream()
          .filter(e -> e.getValue() > 0)
          .map(e -> e.getKey() + "=" + e.getValue())
          .toList();
  System.out.println(report);
  long exact = shortfall.values().stream().filter(v -> v == 0).count();
  System.out.println(exact + " " + report.size());
  ```
- expected:
  ```text
  [hose=2, rake=1]
  2 2
  ```
- explanation: `Map.of` promises no order, but copying it into a `TreeMap` sorts the keys: gnome, hose, lamp, rake. `entrySet().stream()` turns the map into a stream of entries in that order. `filter` keeps the two products that are short, and `map` builds a text for each. The second pipeline streams just the values and counts the zeros: gnome and lamp. The report holds two entries.
- hint: Work out the `TreeMap`'s order first; the stream sees the entries in that order.
- beyond-notes: yes
- source: coursework.html#w9-async-records-advanced, coursework.html#w3-async-hashmaps

### 3.PR-07
- id: 3.PR-07
- type: order-lines
- difficulty: 3
- prompt: `Tally` is the record `record Tally(String code, String aisle, int counted, int expected)`, and a product can be counted in more than one aisle. Put the lines in order to make a method that returns, in alphabetical order, each code that came up short in at least one aisle, listing each code once. Indentation has been removed.
- code:
  ```java
  .sorted()
  .map(Tally::code)
  static List<String> shortCodes(List<Tally> tallies) {
  .toList();
  return tallies.stream()
  }
  .filter(t -> t.counted() < t.expected())
  .distinct()
  ```
- accepted-orders:
  - 3, 5, 7, 2, 8, 1, 4, 6
  - 3, 5, 7, 2, 1, 8, 4, 6
- explanation: `filter` must come before `map`, because once each tally has become a code, the counts are gone. `distinct` must come after `map`: two tallies for the same code in different aisles are different records, so `distinct` before `map` would keep both and the code would appear twice. Once the stream holds codes, `distinct` and `sorted` can go in either order and give the same list. `sorted` before `map` would fail at run time, because `Tally` has no natural order.
- hint: Ask of each step what kind of element it needs: a `Tally` or a `String`.
- beyond-notes: yes
- source: coursework.html#w9-async-records-exercises, coursework.html#w10d1

### 3.PR-08
- id: 3.PR-08
- type: spot-the-bug
- difficulty: 3
- prompt: `ShelfCount` is the record `record ShelfCount(String code, String aisle, int units)`, and gnomes are counted in more than one aisle. The method should return each code's total units across all aisles. On stocktake night it throws an `IllegalStateException`. Find the faulty line and pick the fix.
- code:
  ```java
  static Map<String, Integer> totalsByCode(List<ShelfCount> counts) {
      return counts.stream()
              .collect(Collectors.toMap(ShelfCount::code, ShelfCount::units));
  }
  ```
- buggy-line: 3
- fix-options:
  - A: `.collect(Collectors.toMap(ShelfCount::code, ShelfCount::units, Integer::sum));`
  - B: `.collect(Collectors.toMap(ShelfCount::code, ShelfCount::units, (a, b) -> a));`
  - C: `.collect(Collectors.groupingBy(ShelfCount::code, Collectors.counting()));`
  - D: `.distinct().collect(Collectors.toMap(ShelfCount::code, ShelfCount::units));`
- correct-fix: A
- explanation: `Collectors.toMap` with two arguments expects every key to be unique, and throws `IllegalStateException` the moment it meets a second count for the same code. The three-argument form takes a merge function for that case, and `Integer::sum` adds the two counts together, which gives the total across aisles. Option B compiles but keeps only the first aisle's count. Option C does not compile here, because it builds a `Map<String, Long>` and counts records rather than adding units. Option D removes only identical records, and counts from different aisles are not identical, so it still throws.
- hint: What should `toMap` do when it meets a code it already has?
- beyond-notes: yes
- source: coursework.html#w9-async-records-advanced, coursework.html#w9-async-records-exercises

## Problems found

- Syllabus lesson 3.1 has no "Beyond the notes" line, but its fourth objective (`ConcurrentModificationException` when removing inside an enhanced `for`) is not in the course notes. 3.1-04 is flagged `beyond-notes: yes`. The author may want to add the flag to the syllabus.
