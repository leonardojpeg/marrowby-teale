# Chapter 1 challenges

Format: structured Markdown, identical across all chapter files, for mechanical conversion to the final JSON shape (D85).
One section per lesson, then one for the Performance Review, in syllabus order.
Each challenge is a `###` block with fields in this order: `id`, `type`, `difficulty`, `prompt`, `code` (when used), the type's answer fields, `explanation`, `hint` (optional), `beyond-notes`, `source`.
Types: multiple-choice, predict-output, spot-the-bug, fill-in-blank, order-lines, workplace-scenario.
Fill-in-blank blank marker: `___`. Scenario options carry a `tier` (best | good | poor) and `reputation` deltas for Security, Operations and Management.

## Lesson 1.1 — Hello, checkout

Count: 7 challenges

### 1.1-01
- id: 1.1-01
- type: multiple-choice
- difficulty: 1
- prompt: You save a program in a file called `Checkout.java` and run `javac Checkout.java`. What does that command do?
- options:
  - A: It runs the program and shows whatever the program prints
  - B: It compiles the source into bytecode, saved as `Checkout.class`
  - C: It turns the source into an `.exe` file that only runs on Windows
  - D: It checks the layout of the code but does not create any file
- correct: B
- explanation: `javac` is the Java compiler. It reads `Checkout.java` and, if it finds no errors, writes `Checkout.class`, which holds bytecode. Bytecode is not tied to one processor or operating system: the Java Virtual Machine (JVM) runs it when you type `java Checkout`. `javac` itself never runs your program, so nothing from it is printed. For a single-file program, `java Checkout.java` does both steps at once: it compiles in memory and runs, without leaving a `.class` file behind.
- hint: Two tools are involved: one translates the code, the other runs it. Which one is this?
- beyond-notes: no
- source: precourse.html#setup

### 1.1-02
- id: 1.1-02
- type: fill-in-blank
- difficulty: 1
- prompt: This variable records whether the customer asked for gift wrapping. Type the primitive type that fits the declaration.
- code:
  ```java
  ___ giftWrap = true;
  ```
- accepted:
  - boolean
- explanation: `true` and `false` are the only two values of the `boolean` type, so a yes-or-no flag such as gift wrapping is a `boolean`. `int` holds whole numbers and `char` a single character, and neither accepts `true`. `Boolean` with a capital B would also compile, but it is a wrapper class, not a primitive type, and `var` only asks the compiler to work the type out for you. `String` is not a primitive either. It is a class, and like other class names it starts with a capital letter by convention.
- hint: The variable can only ever hold one of two values.
- beyond-notes: no
- source: coursework.html#w1d1

### 1.1-03
- id: 1.1-03
- type: predict-output
- difficulty: 1
- prompt: This is a complete Java 25 program in the compact form: a `void main()` method with no class written around it. What does it print?
- code:
  ```java
  void main() {
      // one line of the receipt
      String product = "Lamp";
      int quantity = 2;
      System.out.println(product + " x" + quantity);
  }
  ```
- expected:
  ```text
  Lamp x2
  ```
- explanation: The line starting with `//` is a comment, and the compiler ignores it. When one side of `+` is a `String`, `+` joins text: `"Lamp" + " x"` gives `"Lamp x"`, and joining the `int` 2 adds the character `2`. Since Java 25 a source file can hold just a `void main()` method like this one. It does the same job as a class with `public static void main(String[] args)`, which is the classic form.
- hint: Look carefully at where the spaces are inside the quotes.
- beyond-notes: no
- source: coursework.html#w1d1

### 1.1-04
- id: 1.1-04
- type: workplace-scenario
- difficulty: 1
- prompt: It is your first morning in the Annex. Your laptop works, but your access to the live checkout has not been approved yet. Gavin leans over your desk: the checkout is showing its error page again, and he has spotted what looks like a one-line fix. "Quick one. Could you just push it live? Use my login for now, it's fine." What do you do?
- options:
  - A: Say you will go through the fix with Ruth now so someone with access can deploy it, and ask who approves your access.
    - tier: best
    - reputation: Security +1, Operations +1, Management 0
  - B: Decline politely and explain that you cannot change the live system at all until your own access has been approved.
    - tier: good
    - reputation: Security +1, Operations 0, Management -1
  - C: Log in with Gavin's account, since he is the one asking, and push the one-line change straight to the live checkout yourself.
    - tier: poor
    - reputation: Security -2, Operations -1, Management +1
  - D: Ask Barty to push the change from the server room on your behalf, and tell Ruth about it once it is live.
    - tier: poor
    - reputation: Security -1, Operations -1, Management +1
- explanation: The best answer gets the bug looked at today without anyone sharing a login: Ruth can check the fix, someone who already has access can deploy it, and your own access goes through the normal approval. Declining is safe, but it leaves Gavin with nothing, and the checkout stays broken. Using Gavin's login means the logs show him making a change he never made, and Security takes shared logins very seriously. Asking Barty to push an unchecked change on your behalf moves the risk onto Operations and skips the person who knows the code.
- hint: Is there a way for the bug to get attention today without anyone borrowing anyone else's access?
- beyond-notes: no
- source: standard Java

### 1.1-05
- id: 1.1-05
- type: multiple-choice
- difficulty: 2
- prompt: Each line below is placed on its own inside an otherwise empty `main` method. Which one compiles?
- options:
  - A: `int 2ndItem = 5;`
  - B: `double basketTotal = 12;`
  - C: `int itemCount = 3`
  - D: `double totalPrice = price * 2;`
- correct: B
- explanation: Java widens an `int` to a `double` by itself, so `double basketTotal = 12;` stores `12` as `12.0` and compiles. `2ndItem` breaks the naming rules, because a variable name cannot start with a digit. `int itemCount = 3` is missing the semicolon that ends every statement. The `totalPrice` line uses `price`, which was never declared, so the compiler reports that it cannot find the symbol.
- hint: Check each line against the naming rules, the punctuation rules and the rule that a variable must be declared before it is used.
- beyond-notes: no
- source: precourse.html#lesson-2

### 1.1-06
- id: 1.1-06
- type: predict-output
- difficulty: 2
- prompt: What does this code print?
- code:
  ```java
  double price = 9.99;
  int pounds = (int) price;
  // System.out.println("Price: " + price);
  double back = pounds;
  System.out.println(pounds + " " + back);
  ```
- expected:
  ```text
  9 9.0
  ```
- explanation: `(int) price` cuts off the decimal part instead of rounding, so `pounds` is 9. The third line is a comment, so it never runs. Assigning `pounds` to a `double` widens it, and a `double` always prints with a decimal part, so `back` prints as `9.0`. The `" "` in the middle makes the whole expression text, so the two numbers are joined, not added.
- hint: A cast to `int` does not round. And how does Java print a whole number stored in a `double`?
- beyond-notes: no
- source: coursework.html#w1d2

### 1.1-07
- id: 1.1-07
- type: spot-the-bug
- difficulty: 3
- prompt: The basket total must keep the pence, but this program does not compile. Find the faulty line and pick the fix that prints the total with its pence.
- code:
  ```java
  public class Basket {
      public static void main(String[] args) {
          double lampPrice = 24.99;
          int quantity = 2;
          int total = lampPrice * quantity;
          System.out.println("Total: " + total);
      }
  }
  ```
- buggy-line: 5
- fix-options:
  - A: `int total = (int) lampPrice * quantity;`
  - B: `double total = lampPrice * quantity;`
  - C: `int total = (int) (lampPrice * quantity);`
  - D: `int total = lampPrice * (int) quantity;`
- correct-fix: B
- explanation: Multiplying a `double` by an `int` gives a `double`, here 49.98. Java will not put a `double` into an `int` variable by itself, because the decimals would be lost, so it reports a possible lossy conversion. Declaring `total` as a `double` keeps the pence and prints `Total: 49.98`. Casting only `lampPrice` compiles but gives 24 × 2 = 48, and casting the finished product compiles but gives 49, so both lose the pence. Casting `quantity` changes nothing, because it is already an `int`: the line still multiplies by a `double`, so it fails in the same way as the original.
- hint: What type does `double * int` produce, and which declaration can hold it without losing anything?
- beyond-notes: no
- source: coursework.html#w1d2-advanced

## Lesson 1.2 — Making decisions

Count: 7 challenges

### 1.2-01
- id: 1.2-01
- type: fill-in-blank
- difficulty: 1
- prompt: This `switch` uses the arrow form that much Java 25 code prefers to `case ...: ... break;`. Any country not listed pays 12.00. Type the keyword missing from the last label.
- code:
  ```java
  String country = "DE";
  double fee = switch (country) {
      case "UK" -> 3.95;
      case "IE" -> 6.50;
      ___ -> 12.00;
  };
  System.out.println(fee);
  ```
- accepted:
  - default
- explanation: `default` catches every value that no `case` matches, so `"DE"` gets 12.00 and the program prints `12.0`. In the arrow form each label is followed by `->` and then the value for that case. Arrow cases never fall through, so no `break` is needed, and the whole `switch` produces a value, which is stored in `fee`. The classic colon form uses the same `default` label.
- hint: The classic `switch` has a label for "anything else" too.
- beyond-notes: no
- source: coursework.html#w8d1-advanced

### 1.2-02
- id: 1.2-02
- type: multiple-choice
- difficulty: 2
- prompt: A basket of 7 items is split across 2 parcels. Which expression gives the average of 3.5 items per parcel?
- code:
  ```java
  int items = 7;
  int parcels = 2;
  ```
- options:
  - A: `items / parcels`
  - B: `(double) (items / parcels)`
  - C: `(double) items / parcels`
  - D: `items / parcels * 1.0`
- correct: C
- explanation: Dividing one `int` by another throws the remainder away, so `items / parcels` is 3. A cast binds more tightly than `/`, so in `(double) items / parcels` the value of `items` becomes 7.0 before the division happens, and 7.0 / 2 is 3.5. `(double) (items / parcels)` and `items / parcels * 1.0` convert too late: the integer division has already produced 3, which then becomes 3.0.
- hint: Ask when the conversion to `double` happens: before the division or after it?
- beyond-notes: no
- source: coursework.html#w1d2

### 1.2-03
- id: 1.2-03
- type: predict-output
- difficulty: 2
- prompt: Mugs ship in boxes of 6, plus one extra box for any loose mugs. What does this code print?
- code:
  ```java
  int mugs = 10;
  mugs += 4;
  int boxes = mugs / 6;
  int loose = mugs % 6;
  boxes++;
  String note = loose == 1 ? "1 loose mug" : loose + " loose mugs";
  if (boxes > 3) {
      System.out.println("Pallet");
  } else if (boxes > 2) {
      System.out.println("Crate, " + note);
  } else if (boxes > 1) {
      System.out.println("Box, " + note);
  } else {
      System.out.println("Bag");
  }
  ```
- expected:
  ```text
  Crate, 2 loose mugs
  ```
- explanation: `mugs += 4` is short for `mugs = mugs + 4`, so `mugs` is 14. `14 / 6` is 2 in integer division, and `14 % 6` is the remainder, 2. `boxes++` adds one, so `boxes` is 3. The ternary picks its second value because `loose` is not 1, which gives `"2 loose mugs"`. In the `if` chain, `boxes > 3` is false and `boxes > 2` is true, so only that branch prints. The later conditions are never checked, even though `boxes > 1` would also be true.
- hint: Work out `boxes` and `loose` first. In the chain, only the first true condition counts.
- beyond-notes: no
- source: coursework.html#w1d1

### 1.2-04
- id: 1.2-04
- type: workplace-scenario
- difficulty: 1
- prompt: Marketing wants "free shipping on orders over 50" live within the hour, and Gavin has already approved the banner. As you open the shipping code, you notice that nobody has said whether an order of exactly 50.00 qualifies. Barty's team books its couriers around the shipping rule the checkout applies. What do you do?
- options:
  - A: Ask Marketing whether exactly 50.00 qualifies, build the rule they confirm, and tell Barty before it goes live.
    - tier: best
    - reputation: Security 0, Operations +1, Management +1
  - B: Use "50 or more", since that is what customers will expect, put it live within the hour, and email Marketing your choice.
    - tier: good
    - reputation: Security 0, Operations 0, Management +1
  - C: Tell Gavin an hour is too tight, move the change to tomorrow morning once everyone has agreed on the wording, and tell Barty the new date.
    - tier: good
    - reputation: Security 0, Operations +1, Management -1
  - D: Build it as strictly more than 50, exactly as worded, switch it on, and let Marketing speak up if they meant otherwise.
    - tier: poor
    - reputation: Security 0, Operations -1, Management -1
- explanation: The difference between `>` and `>=` is one character, but it decides what many customers pay. Asking takes a minute and still meets the deadline, and a word to Barty means the warehouse is ready for the change in orders. Choosing "50 or more" yourself is reasonable and keeps Marketing happy, but you have made a business decision alone and Operations hears nothing. Delaying is safe, and Barty knows the new date, but it misses a deadline that could have been met. Putting the literal reading live without telling anyone leaves both Marketing and Operations to find out from customers.
- hint: Which is quicker to settle: guessing what "over 50" means, or asking the people who wrote it?
- beyond-notes: no
- source: standard Java

### 1.2-05
- id: 1.2-05
- type: spot-the-bug
- difficulty: 2
- prompt: The agreed rule is 50 or more: orders of 50.00 and above ship free. This basket comes to 38.50, yet the program says shipping is free. Find the faulty line and pick the fix.
- code:
  ```java
  double total = 38.50;
  double shipping = 4.99;
  if (total >= 50);
  {
      shipping = 0.0;
  }
  System.out.println("Shipping: " + shipping);
  ```
- buggy-line: 3
- fix-options:
  - A: `if (total > 50);`
  - B: `if (total >= 50)`
  - C: `if (total >= 50) {`
  - D: `if (total => 50)`
- correct-fix: B
- explanation: The semicolon straight after `if (total >= 50)` is an empty statement, and it becomes the whole body of the `if`. The block in braces below is then an ordinary block that runs every time, so every basket gets free shipping and this one prints `Shipping: 0.0`. Without the semicolon, the block is the body of the `if` again, and this basket prints `Shipping: 4.99`. Changing `>=` to `>` keeps the stray semicolon. Ending line 3 with an opening brace leaves a brace that is never closed, so it does not compile, and `=>` is not a Java operator.
- hint: Where does the `if` statement on line 3 actually end?
- beyond-notes: no
- source: coursework.html#w1d1-cfu

### 1.2-06
- id: 1.2-06
- type: predict-output
- difficulty: 3
- prompt: What does this code print?
- code:
  ```java
  int items = 0;
  int totalPence = 0;
  boolean staff = true;
  if (staff || items > 0 && totalPence / items > 2000) {
      System.out.println("Free delivery");
  } else {
      System.out.println("Standard delivery");
  }
  if (items > 0 && totalPence / items > 2000) {
      System.out.println("Big basket");
  }
  System.out.println("Done");
  ```
- expected:
  ```text
  Free delivery
  Done
  ```
- explanation: `&&` binds more tightly than `||`, so the first condition means `staff || (items > 0 && totalPence / items > 2000)`. `staff` is true, and `||` stops as soon as the result is known, so nothing on its right is evaluated. In the second `if`, `items > 0` is false, and `&&` stops there, so `totalPence / items` never runs either. That matters, because dividing an `int` by zero throws an `ArithmeticException`. Read left to right as `(staff || items > 0) && ...`, the division would run and the program would crash.
- hint: Group the `&&` part first. Then ask which parts Java actually needs to evaluate.
- beyond-notes: yes
- source: coursework.html#w1d1

### 1.2-07
- id: 1.2-07
- type: spot-the-bug
- difficulty: 3
- prompt: Delivery to Ireland ("IE") costs 6.50, but this program prints a different fee. Find the faulty line and pick the fix.
- code:
  ```java
  String country = "IE";
  double fee;
  switch (country) {
      case "UK":
          fee = 3.95;
          break;
      case "IE":
          fee = 6.50;
      case "FR":
          fee = 8.00;
          break;
      default:
          fee = 12.00;
  }
  System.out.println("Fee: " + fee);
  ```
- buggy-line: 8
- fix-options:
  - A: `fee = 6.50; continue;`
  - B: `break; fee = 6.50;`
  - C: `fee = 6.50; break;`
  - D: `fee = 6.50; return;`
- correct-fix: C
- explanation: A classic `switch` starts at the matching label and keeps going until it meets a `break` or the end of the `switch`. The `"IE"` case sets `fee` to 6.50, then falls through into the `"FR"` case, which overwrites it with 8.00, so the program prints `Fee: 8.0`. Adding `break;` after the assignment stops there and prints `Fee: 6.5`. `continue` only belongs in loops, so that fix does not compile. Putting `break;` before the assignment means the assignment can never run, which Java rejects. `return;` leaves `main` before anything is printed. The arrow form (`case "IE" -> fee = 6.50;`) cannot fall through, so this bug cannot happen there.
- hint: After line 8 runs, which line runs next?
- beyond-notes: no
- source: coursework.html#w1d2-advanced

## Lesson 1.3 — Working with text

Count: 8 challenges

### 1.3-01
- id: 1.3-01
- type: multiple-choice
- difficulty: 1
- prompt: Warehouse product codes look like the one below. What does `sku.charAt(4)` return?
- code:
  ```java
  String sku = "MUG-042";
  ```
- options:
  - A: `'-'`
  - B: `'0'`
  - C: `'4'`
  - D: `'G'`
- correct: B
- explanation: Positions in a `String` start at 0: `M` is at 0, `U` at 1, `G` at 2, `-` at 3 and `0` at 4. Counting from 1 instead would land on the hyphen.
- hint: What is the position of the first character?
- beyond-notes: no
- source: coursework.html#w1d1

### 1.3-02
- id: 1.3-02
- type: fill-in-blank
- difficulty: 2
- prompt: The "WELCOME" code should work however the customer types it: `welcome`, `Welcome` or `WELCOME`. Type the name of the `String` method that compares two pieces of text while ignoring upper and lower case.
- code:
  ```java
  String entered = "Welcome";
  if (entered.___("WELCOME")) {
      System.out.println("Code accepted");
  }
  ```
- accepted:
  - equalsIgnoreCase
- explanation: `equalsIgnoreCase` compares the characters of two strings and treats capital and small letters as the same, so `"Welcome"` matches `"WELCOME"` and the program prints `Code accepted`. `equals` also compares the case, so it would print nothing here. `==` is the wrong test for text altogether, because it asks whether both sides are the same object rather than whether they say the same thing.
- hint: The method's name describes exactly what it does, written in camelCase.
- beyond-notes: no
- source: coursework.html#w1d1-exercises

### 1.3-03
- id: 1.3-03
- type: predict-output
- difficulty: 2
- prompt: A product line arrives with stray spaces around it. What does this code print?
- code:
  ```java
  String line = "  desk-lamp-blue ";
  String clean = line.trim();
  System.out.println(clean.length());
  System.out.println(clean.substring(0, clean.indexOf('-')));
  System.out.println(clean.substring(clean.lastIndexOf('-') + 1));
  System.out.println(String.join("/", clean.split("-")));
  System.out.println(clean.startsWith("desk"));
  System.out.println(clean.contains("Lamp"));
  ```
- expected:
  ```text
  14
  desk
  blue
  desk/lamp/blue
  true
  false
  ```
- explanation: `trim()` removes the spaces at both ends, leaving `desk-lamp-blue`, which is 14 characters long. The first hyphen is at position 4, and `substring(0, 4)` stops just before position 4, giving `desk`. The last hyphen is at position 9, so `substring(10)` runs from 10 to the end: `blue`. `split("-")` breaks the text into three pieces, and `String.join` glues them back together with `/` between them. `startsWith` checks only the beginning of the text, and `desk-lamp-blue` begins with `desk`. `contains` is case-sensitive, so `"Lamp"` with a capital L is not found.
- hint: The end position of `substring` is not included in the result.
- beyond-notes: yes
- source: coursework.html#w1d1-advanced

### 1.3-04
- id: 1.3-04
- type: predict-output
- difficulty: 2
- prompt: Size codes are single characters. What does this code print?
- code:
  ```java
  char size = 'm';
  System.out.println(size + 1);
  System.out.println((char) (size + 1));
  System.out.println(Character.toUpperCase(size));
  System.out.println(Character.isLetter('7'));
  System.out.println(size < 'z');
  ```
- expected:
  ```text
  110
  n
  M
  false
  true
  ```
- explanation: A `char` is stored as a number, and `'m'` is 109. Adding 1 gives the `int` 110, and `println` prints that number. Casting back to `char` turns 110 into `n`, the next letter. `Character.toUpperCase` returns the capital `M`. `'7'` is a digit, not a letter. Comparing two characters compares their numbers, and `m` comes before `z`.
- hint: What type does `char + int` produce?
- beyond-notes: no
- source: coursework.html#w3d1-advanced

### 1.3-05
- id: 1.3-05
- type: workplace-scenario
- difficulty: 1
- prompt: Marketing asked for discount codes to work in any capitalisation, so "welcome" and "WELCOME" both count. Your change is ready, and Marketing wants it live today. Just as you are about to ship it, Sunniva from Security stops by your desk: the short codes, such as "SAVE5", are already being swapped on a bargain forum, and the next ones are easy to guess. What do you do?
- options:
  - A: Put the change live today, and set up a short call with Sunniva and Marketing about longer, random codes.
    - tier: best
    - reputation: Security +1, Operations 0, Management +1
  - B: Ship the change today and forward Sunniva's concern to Marketing by email, leaving the decision about the codes to them.
    - tier: good
    - reputation: Security 0, Operations 0, Management +1
  - C: Hold the change until Security and Marketing have agreed on a safer kind of code, even if that takes a few weeks.
    - tier: good
    - reputation: Security +1, Operations 0, Management -1
  - D: Ship the change and tell Sunniva that codes being shared online is a question for Marketing, not for the code.
    - tier: poor
    - reputation: Security -1, Operations 0, Management 0
- explanation: Matching any capitalisation is a small, safe change, it is already built, and Marketing needs it. Sunniva's point is separate and bigger: codes that can be guessed or shared cost money however they are typed, and ignoring case even makes them slightly easier to guess. Delivering the change while getting Security and Marketing to plan better codes serves both. Forwarding the concern by email is better than nothing, but the decision then waits in an inbox. Holding the requested change pleases Security at Marketing's expense. Waving the concern away tells Security you will not help.
- hint: Can you deliver what was asked and still act on the warning?
- beyond-notes: no
- source: standard Java

### 1.3-06
- id: 1.3-06
- type: spot-the-bug
- difficulty: 2
- prompt: Discount codes are stored in capitals. The customer typed "welcome", so the program should print `Code accepted`, but it prints `Code not recognised`. Find the faulty line and pick the fix.
- code:
  ```java
  String entered = "welcome";
  entered.toUpperCase();
  if (entered.equals("WELCOME")) {
      System.out.println("Code accepted");
  } else {
      System.out.println("Code not recognised");
  }
  ```
- buggy-line: 2
- fix-options:
  - A: `String upper = entered.toUpperCase();`
  - B: `entered = entered.toUpperCase();`
  - C: `entered.trim().toUpperCase();`
- correct-fix: B
- explanation: A `String` can never be changed. `toUpperCase()` builds a new string, `"WELCOME"`, and leaves `entered` exactly as it was, and line 2 throws that new string away. Assigning the result back to `entered` means the comparison sees the capitals. Storing the result in a new variable `upper` keeps it, but the `if` never looks at that variable. `entered.trim().toUpperCase();` still throws the result away.
- hint: What does `toUpperCase()` return, and where does that value end up?
- beyond-notes: yes
- source: coursework.html#w1d1

### 1.3-07
- id: 1.3-07
- type: spot-the-bug
- difficulty: 3
- prompt: The customer typed the code with stray spaces. Once trimmed, it should be accepted, but the program prints `Code not recognised`. Find the faulty line and pick the fix.
- code:
  ```java
  String typed = "  WELCOME ";
  String code = typed.trim();
  if (code == "WELCOME") {
      System.out.println("10% off applied");
  } else {
      System.out.println("Code not recognised");
  }
  ```
- buggy-line: 3
- fix-options:
  - A: `if (code.trim() == "WELCOME") {`
  - B: `if (code.equals("WELCOME")) {`
  - C: `if ("WELCOME" == code) {`
  - D: `if (code.compareTo("WELCOME")) {`
- correct-fix: B
- explanation: On objects, `==` asks whether both sides are the very same object. `trim()` built a new `String` while the program ran, so `code` holds the right text in a different object from the literal `"WELCOME"`, and `==` is false. `equals` compares the characters, so it is true. Trimming again before `==`, or swapping the two sides of `==`, still compares objects; trimming a string that has no spaces left simply returns the same object. The `compareTo` fix does not compile, because `compareTo` returns an `int` and an `if` needs a `boolean`. Beware the trap: two identical literals, as in `"WELCOME" == "WELCOME"`, are `true`, because Java reuses one object for equal literals. That is why `==` sometimes seems to work.
- hint: Is the question "do they say the same thing?" or "are they the same object?"
- beyond-notes: yes
- source: udemy.html#java-master

### 1.3-08
- id: 1.3-08
- type: predict-output
- difficulty: 3
- prompt: This compact Java 25 program reads a basket stored as text. What does it print?
- code:
  ```java
  import java.util.Locale;

  void main() {
      String basket = "mug,lamp,mug,pan,mug";
      int commas = basket.length() - basket.replace(",", "").length();
      int mugs = (basket.length() - basket.replace("mug", "").length()) / 3;
      String qtyText = "12";
      System.out.println(commas + 1);
      System.out.println(mugs);
      System.out.println(qtyText + mugs);
      System.out.println(Integer.parseInt(qtyText) + mugs);
      System.out.println(String.format(Locale.US, "Ref %03d: %.2f", mugs, mugs * 4.5));
  }
  ```
- expected:
  ```text
  5
  3
  123
  15
  Ref 003: 13.50
  ```
- explanation: Removing every comma shortens the text by one character per comma: there are 4 commas, so 5 items. Removing `"mug"` takes away 3 characters for each mug, so the difference of 9 is divided by 3, giving 3. `qtyText + mugs` joins text: `"12"` followed by `3`. `Integer.parseInt` turns `"12"` into the number 12 first, so the next line adds and prints 15. In the format, `%03d` pads the number with zeros to three digits and `%.2f` shows two decimals; `Locale.US` makes the decimal point a `.` whatever language the computer is set to.
- hint: Each "mug" that `replace` removes takes three characters with it.
- beyond-notes: no
- source: coursework.html#w1d1-advanced

## Lesson 1.4 — Loops

Count: 6 challenges

### 1.4-01
- id: 1.4-01
- type: multiple-choice
- difficulty: 1
- prompt: The payment screen must appear at least once, and appear again for as long as the customer's card is declined. Which loop fits this best?
- options:
  - A: A `for` loop that counts from 0 up to 3
  - B: A `do`-`while` loop that checks for a decline at the end
  - C: A `while` loop that checks for a decline before the first try
  - D: An enhanced `for` loop over the list of saved cards
- correct: B
- explanation: A `do`-`while` loop runs its body first and checks the condition afterwards, so the screen always appears once and repeats only while the card is declined. A `while` loop checks before the first round, so it needs an invented starting value to get going at all. A `for` loop suits a number of rounds known in advance, and nobody knows how many tries a customer will need.
- hint: Which loop checks its condition after the body has run?
- beyond-notes: no
- source: coursework.html#w1d2

### 1.4-02
- id: 1.4-02
- type: predict-output
- difficulty: 2
- prompt: What does this code print?
- code:
  ```java
  for (int shelf = 1; shelf <= 3; shelf++) {
      for (int box = shelf; box <= 3; box++) {
          System.out.print(shelf);
      }
      System.out.println();
  }
  ```
- expected:
  ```text
  111
  22
  3
  ```
- explanation: The inner loop runs completely for each round of the outer loop, and it starts from the current value of `shelf`. For shelf 1 it runs for boxes 1, 2 and 3, printing `1` three times; for shelf 2 it runs twice; for shelf 3 once. `print` keeps everything on the same line, and the `println()` after the inner loop ends that line. Writing `box < 3` instead of `box <= 3` would drop one round from every shelf, an off-by-one error, and print `11`, `2` and an empty line.
- hint: Count the inner rounds separately for each value of `shelf`.
- beyond-notes: no
- source: coursework.html#w1d2-cfu

### 1.4-03
- id: 1.4-03
- type: predict-output
- difficulty: 2
- prompt: What does this code print?
- code:
  ```java
  for (int order = 1; order <= 8; order++) {
      if (order % 3 == 0) {
          continue;
      }
      if (order == 7) {
          break;
      }
      System.out.print(order + " ");
  }
  System.out.println("end");
  ```
- expected:
  ```text
  1 2 4 5 end
  ```
- explanation: `continue` skips the rest of the body for orders divisible by 3, which are 3 and 6, and the loop carries on with the next order. At order 7, `break` leaves the loop completely, so 7 and 8 are never printed. The last line runs once, after the loop.
- hint: One of the two keywords ends the loop for good; the other only skips one round.
- beyond-notes: no
- source: coursework.html#w1d2

### 1.4-04
- id: 1.4-04
- type: workplace-scenario
- difficulty: 1
- prompt: 2 a.m. Your phone rings: it is Barty, in the server room. An overnight job that should text each customer once about a late parcel has been texting all of them, again and again, for an hour. Every text costs money, and customers are starting to reply in capitals. Barty can pause the job from the server room. What do you do?
- options:
  - A: Ask Barty to pause the job now, note what you both saw, and leave Ruth and Gavin a summary for the morning.
    - tier: best
    - reputation: Security 0, Operations +1, Management +1
  - B: Ring Ruth, who knows the overnight job best, and stay on the line with Barty while she decides what to do about it.
    - tier: good
    - reputation: Security 0, Operations +1, Management 0
  - C: Tell Barty it can wait until the team is in at nine, because nobody can fix the code properly at this hour.
    - tier: poor
    - reputation: Security 0, Operations -1, Management -1
  - D: Open your laptop, patch the loop from home and redeploy the job straight away, then go back to sleep.
    - tier: poor
    - reputation: Security 0, Operations -1, Management 0
- explanation: Stopping the damage comes before fixing the cause. Pausing the job ends the texts and the cost within a minute, and a short summary means Gavin hears about it from you rather than from customers. Waking Ruth is a sound call, since she knows the job, but it costs her a night's sleep for a decision you and Barty can make. Waiting until morning lets thousands more texts go out. Patching and redeploying at 2 a.m. with nobody checking the change swaps one night-time surprise for another, which is exactly what Operations dreads.
- hint: What stops the texts fastest while adding the least new risk?
- beyond-notes: no
- source: standard Java

### 1.4-05
- id: 1.4-05
- type: spot-the-bug
- difficulty: 3
- prompt: Item 2 is out of stock and must be skipped, so the loop should print `Shipped: 4`. Instead it never finishes. Find the faulty line and pick the fix.
- code:
  ```java
  int item = 0;
  int shipped = 0;
  while (item < 5) {
      if (item == 2) {
          continue;
      }
      shipped++;
      item++;
  }
  System.out.println("Shipped: " + shipped);
  ```
- buggy-line: 5
- fix-options:
  - A: `break;`
  - B: `item--;`
  - C: `item++; continue;`
  - D: `continue; item++;`
- correct-fix: C
- explanation: When `item` is 2, `continue` jumps straight back to the loop condition and skips `item++`, so `item` stays at 2 for ever. Moving the counter on before `continue` skips item 2 and lets the loop reach 5, shipping items 0, 1, 3 and 4. `break` ends the loop at item 2 and prints `Shipped: 2`. `item--` pushes the counter backwards, so the loop still never ends. An `item++` placed after `continue` can never run, and Java rejects unreachable code.
- hint: Follow `item` from 0. Which line changes it, and what makes the loop skip that line?
- beyond-notes: no
- source: coursework.html#w1d2

### 1.4-06
- id: 1.4-06
- type: order-lines
- difficulty: 3
- prompt: Put these lines in order to make a menu. It shows the menu, reads a choice, handles it with a `switch`, repeats until the choice is `q`, and then says goodbye. `in` is a `Scanner` that reads from the keyboard and is already set up.
- code:
  ```java
  case "q" -> open = false;
  System.out.println("Goodbye");
  }
  String choice = in.nextLine();
  while (open) {
  switch (choice) {
  boolean open = true;
  }
  System.out.println("t = track, q = quit");
  case "t" -> System.out.println("Your parcel is on its way");
  ```
- accepted-orders:
  - 7, 5, 9, 4, 6, 10, 1, 3, 8, 2
  - 7, 5, 9, 4, 6, 1, 10, 3, 8, 2
- explanation: The flag starts as `true`, so the loop runs at least once. Inside the loop the menu is printed before the choice is read, and the `switch` handles the choice. Choosing `q` sets the flag to `false`, so the condition fails at the next check and the loop ends. The two `case` lines can go in either order, because arrow cases never fall through. The first closing brace ends the `switch` and the second ends the loop. "Goodbye" comes after both, so it prints only once.
- hint: Declare the flag before the loop that tests it, and close the inner block before the outer one.
- beyond-notes: no
- source: coursework.html#w2d1-advanced

## Lesson 1.5 — Arrays

Count: 8 challenges

### 1.5-01
- id: 1.5-01
- type: fill-in-blank
- difficulty: 1
- prompt: Fill in the blank so that the loop visits every price in the array, whatever its size.
- code:
  ```java
  double[] prices = {4.50, 12.00, 24.99};
  for (int i = 0; i < prices.___; i++) {
      System.out.println(prices[i]);
  }
  ```
- accepted:
  - length
- explanation: The size of an array is its `length` field, written without brackets. `length()` with brackets is the `String` method, and on an array it does not compile. With `i < prices.length`, `i` runs from 0 to 2, which is the last valid index.
- hint: Arrays and strings ask for their size in slightly different ways.
- beyond-notes: no
- source: coursework.html#w1d2

### 1.5-02
- id: 1.5-02
- type: multiple-choice
- difficulty: 2
- prompt: What happens when this code runs?
- code:
  ```java
  int[] stock = {4, 0, 7};
  for (int i = 0; i <= stock.length; i++) {
      System.out.println(stock[i]);
  }
  ```
- options:
  - A: It prints 4, 0 and 7, and then the loop finishes without any error
  - B: It prints 4, 0 and 7, and then throws an `ArrayIndexOutOfBoundsException`
  - C: It does not compile, because `<=` cannot be used together with `length`
  - D: It prints 4, 0 and 7, and then a 0 for the extra empty slot at the very end
- correct: B
- explanation: The array has 3 elements, at indexes 0, 1 and 2. With `<=`, the loop also runs for `i = 3` after the three values have been printed, and reading `stock[3]` throws an `ArrayIndexOutOfBoundsException`. The compiler does not check index ranges, so the code compiles. An array never gains an extra slot. The fix is `i < stock.length`.
- hint: List the values `i` takes, then list the valid indexes.
- beyond-notes: no
- source: precourse.html#lesson-3

### 1.5-03
- id: 1.5-03
- type: predict-output
- difficulty: 2
- prompt: This program is run with `java Stock.java` and no command-line arguments. What does it print?
- code:
  ```java
  public class Stock {
      public static void main(String[] args) {
          int[] counts = new int[3];
          boolean[] packed = new boolean[2];
          String[] labels = new String[2];
          counts[1] = 5;
          System.out.println(counts[0] + counts[1] + counts.length);
          System.out.println(packed[1] + " " + labels[0]);
          if (args.length > 0) {
              System.out.println("Reading " + args[0]);
          } else {
              System.out.println("No file given");
          }
      }
  }
  ```
- expected:
  ```text
  8
  false null
  No file given
  ```
- explanation: A new array is filled with default values: 0 for numbers, `false` for `boolean` and `null` for objects such as `String`. So the first line adds 0 + 5 + 3. With no arguments, `args` is an empty array and `args.length` is 0, so the check prints the fallback message instead of reading `args[0]`, which would throw an `ArrayIndexOutOfBoundsException`.
- hint: What is in an array slot that was never assigned?
- beyond-notes: no
- source: coursework.html#w1d1-advanced

### 1.5-04
- id: 1.5-04
- type: predict-output
- difficulty: 2
- prompt: The warehouse stores shelf counts in a two-dimensional array. What does this code print?
- code:
  ```java
  int[][] shelves = {
      {3, 1},
      {0, 4, 2}
  };
  int total = 0;
  for (int row = 0; row < shelves.length; row++) {
      for (int col = 0; col < shelves[row].length; col++) {
          total += shelves[row][col];
      }
      System.out.println("Shelf " + row + ": " + shelves[row].length + " slots");
  }
  System.out.println("Items: " + total);
  ```
- expected:
  ```text
  Shelf 0: 2 slots
  Shelf 1: 3 slots
  Items: 10
  ```
- explanation: A two-dimensional array is an array of arrays. `shelves.length` counts the rows, which is 2, and each row has its own length, here 2 and 3. The inner loop adds every value in a row, and the outer loop prints one line per row. The total is 3 + 1 + 0 + 4 + 2 = 10.
- hint: The rows do not have to be the same length.
- beyond-notes: no
- source: coursework.html#w1d2

### 1.5-05
- id: 1.5-05
- type: workplace-scenario
- difficulty: 1
- prompt: Support forwards you a customer email: "I ordered four lamps and was charged for three. I'm not complaining. I just wanted someone to know." You suspect the basket total skips an item, and the fix is not written yet. Who do you tell first, and what do you say?
- options:
  - A: Tell Ruth and Barty what the email shows and that other baskets may be hit, then send Gavin the same note.
    - tier: best
    - reputation: Security 0, Operations +1, Management +1
  - B: Go straight to Gavin, because money is involved and he will want to hear about it before anyone upstairs does.
    - tier: good
    - reputation: Security 0, Operations 0, Management +1
  - C: Say nothing until the fix is written and tested, so that you can report the problem and the solution together.
    - tier: poor
    - reputation: Security 0, Operations -1, Management -1
  - D: Paste the email, with the customer's name and address, into the all-staff chat and ask who owns the basket code.
    - tier: poor
    - reputation: Security -1, Operations 0, Management -1
- explanation: Ruth knows the code, and Barty's warehouse may already be shipping these orders, so the two people who can limit the damage need to hear first. A short, factual note to Gavin follows, without guesses about numbers. Going to Gavin first is not wrong, but it means the people who can act hear about it second. Waiting for the fix lets the problem grow in silence. Posting a customer's personal details to the whole company creates a privacy problem on top of the bug.
- hint: Who can limit the damage while the fix is being written?
- beyond-notes: no
- source: standard Java

### 1.5-06
- id: 1.5-06
- type: spot-the-bug
- difficulty: 2
- prompt: A customer bought four lamps at 12.50 each and should be charged 50.0. The program prints `Charged: 37.5`. Find the faulty line and pick the fix.
- code:
  ```java
  double[] prices = {12.50, 12.50, 12.50, 12.50};
  double total = 0;
  for (int i = 0; i < prices.length - 1; i++) {
      total += prices[i];
  }
  System.out.println("Charged: " + total);
  ```
- buggy-line: 3
- fix-options:
  - A: `for (int i = 1; i < prices.length; i++) {`
  - B: `for (int i = 0; i <= prices.length; i++) {`
  - C: `for (int i = 0; i < prices.length; i++) {`
  - D: `for (int i = 0; i <= prices.length - 2; i++) {`
- correct-fix: C
- explanation: The valid indexes go from 0 up to `length - 1`, so `i < prices.length` already stops at the last item. Writing `i < prices.length - 1` stops one step early, and the last lamp is never added. Starting at 1 skips the first lamp instead. `<=` with `length` reaches index 4, which does not exist, so it throws. `i <= prices.length - 2` is the original bound written a different way.
- hint: With four prices, what is the last index the loop must reach?
- beyond-notes: no
- source: coursework.html#w1d2

### 1.5-07
- id: 1.5-07
- type: spot-the-bug
- difficulty: 3
- prompt: The stock report should show the lowest stock level, which is 6. It prints `Lowest stock: 0`. Find the faulty line and pick the fix.
- code:
  ```java
  int[] stock = {14, 9, 22, 6, 11};
  int lowest = 0;
  for (int i = 0; i < stock.length; i++) {
      if (stock[i] < lowest) {
          lowest = stock[i];
      }
  }
  System.out.println("Lowest stock: " + lowest);
  ```
- buggy-line: 2
- fix-options:
  - A: `int lowest = Integer.MIN_VALUE;`
  - B: `int lowest = stock.length;`
  - C: `int lowest = stock[0];`
  - D: `int lowest = stock[stock.length];`
- correct-fix: C
- explanation: Every stock level is above 0, so `stock[i] < lowest` is never true and `lowest` keeps its starting value. Starting from the first element guarantees the answer is a real value from the array, and the loop then finds 6. `Integer.MAX_VALUE` would also be a safe start, because every value is smaller than it; `Integer.MIN_VALUE` is the opposite: nothing is ever smaller, so it would be reported as the lowest. `stock.length` is 5, which is below every level, so 5 would be reported. `stock[stock.length]` is one past the end and throws.
- hint: Can any value in this array be smaller than the starting value?
- beyond-notes: no
- source: coursework.html#w2-async-lab

### 1.5-08
- id: 1.5-08
- type: order-lines
- difficulty: 3
- prompt: Put these lines in order to make one pass of bubble sort over the `int[] prices` array: compare each pair of neighbours and swap them when the left one is bigger.
- code:
  ```java
  prices[i + 1] = temp;
  }
  if (prices[i] > prices[i + 1]) {
  int temp = prices[i];
  for (int i = 0; i < prices.length - 1; i++) {
  prices[i] = prices[i + 1];
  }
  ```
- accepted-orders:
  - 5, 3, 4, 6, 1, 2, 7
  - 5, 4, 3, 6, 1, 2, 7
- explanation: The loop stops at `length - 1` because each round also looks at `prices[i + 1]`. Inside it, the `if` compares one pair, and the swap takes three steps in this order: keep the left value in `temp`, copy the right value over the left, then put the saved value on the right. Copying before saving would lose a value. The `temp` line can also sit just before the `if`: saving the left value on every round is wasted work when no swap follows, but the result is the same. After one pass the largest price has moved to the end of the array.
- hint: Before you overwrite a value, where do you keep it?
- beyond-notes: no
- source: coursework.html#w1d2-cfu

## Lesson 1.6 — Methods

Count: 6 challenges

### 1.6-01
- id: 1.6-01
- type: fill-in-blank
- difficulty: 1
- prompt: A square parcel's base has an area of 2.25 square metres. Type the `Math` method that makes the program print the length of one side, `1.5`.
- code:
  ```java
  double area = 2.25;
  double side = Math.___(area);
  System.out.println(side);
  ```
- accepted:
  - sqrt
- explanation: The side of a square is the square root of its area, and `Math.sqrt(2.25)` is 1.5. The `Math` methods are `static`: they only work on the values you pass in and need no object's data, so you call them on the class name and never create a `Math` object.
- hint: Which operation undoes squaring a number?
- beyond-notes: no
- source: coursework.html#w2d2-exercises

### 1.6-02
- id: 1.6-02
- type: multiple-choice
- difficulty: 2
- prompt: A class declares these three methods. Which one does the call `total(3, 2.5)` run?
- code:
  ```java
  static int total(int a, int b) { return a + b; }
  static double total(double a, double b) { return a + b; }
  static double total(int a, double b, int c) { return a + b + c; }
  ```
- options:
  - A: `total(int a, int b)`
  - B: `total(double a, double b)`
  - C: `total(int a, double b, int c)`
  - D: None: the class does not compile, because the methods have different return types
- correct: B
- explanation: Java picks an overload by the number and types of the arguments, never by the return type. The call has two arguments, which rules out the three-parameter method. `2.5` is a `double` and cannot go into an `int` parameter, which rules out `total(int a, int b)`. `3` widens to `3.0`, so `total(double a, double b)` runs and returns 5.5. The different return types are allowed because the parameter lists differ. Two methods that differ only in their return type, such as `int total(int a)` and `double total(int a)`, could not both be declared.
- hint: Count the arguments first, then check which parameter types each argument can go into.
- beyond-notes: no
- source: precourse.html#lesson-6

### 1.6-03
- id: 1.6-03
- type: predict-output
- difficulty: 2
- prompt: What does this program print?
- code:
  ```java
  public class Delivery {
      static void addDelivery(double total) {
          total = total + 4.5;
          System.out.println("Inside: " + total);
      }

      public static void main(String[] args) {
          double total = 20.0;
          addDelivery(total);
          System.out.println("Outside: " + total);
      }
  }
  ```
- expected:
  ```text
  Inside: 24.5
  Outside: 20.0
  ```
- explanation: Java passes a copy of the argument's value to the method. Inside `addDelivery`, the parameter `total` is a separate variable that starts at 20.0 and becomes 24.5. It has the same name as the `total` in `main`, but each one exists only inside its own method, so the `total` in `main` is still 20.0.
- hint: Is the `total` inside the method the same variable as the one in `main`, or a copy of its value?
- beyond-notes: yes
- source: precourse.html#lesson-7

### 1.6-04
- id: 1.6-04
- type: workplace-scenario
- difficulty: 1
- prompt: Ruth's review of your checkout change says its 200-line method should be split into smaller methods before it is merged. Gavin wants the change live today, because he has already mentioned it upstairs. Barty's last deploy window of the day closes at 4 p.m., and it is 1 p.m. now. What do you do?
- options:
  - A: Agree a smaller first split with Ruth, deploy it in Barty's window, and give Gavin a date for the rest.
    - tier: best
    - reputation: Security 0, Operations +1, Management +1
  - B: Do the full split Ruth asked for, miss today's window, and tell Gavin now that it will go live tomorrow morning.
    - tier: good
    - reputation: Security 0, Operations +1, Management 0
  - C: Merge it without the split, since the code works, and ask Barty to deploy it at four without mentioning Ruth's open comment.
    - tier: poor
    - reputation: Security 0, Operations -1, Management +1
  - D: Finish the full split in the evening and deploy it at seven, after the window, without telling Gavin it will be late.
    - tier: poor
    - reputation: Security 0, Operations -1, Management -1
- explanation: A review comment, a promise made upstairs and a deploy window can all be respected if the work is cut to fit: a smaller split that Ruth accepts, a deploy inside the window, and a clear date for the rest. Doing the full split and telling Gavin straight away is honest and safe, and it only costs a day. Skipping the review pleases Gavin today, but Ruth's comment is ignored and Barty deploys a change without knowing it was never approved. The evening deploy lands after Operations has gone home, and Gavin is left to notice the delay himself instead of being told.
- hint: Could a smaller piece of the work fit inside the window?
- beyond-notes: no
- source: standard Java

### 1.6-05
- id: 1.6-05
- type: spot-the-bug
- difficulty: 3
- prompt: A 5.00 voucher should bring the basket from 30.0 down to 25.0, but the program prints `To pay: 30.0`. Find the faulty line and pick the fix.
- code:
  ```java
  public class Voucher {
      static double applyVoucher(double total) {
          return total - 5.0;
      }

      public static void main(String[] args) {
          double total = 30.0;
          applyVoucher(total);
          System.out.println("To pay: " + total);
      }
  }
  ```
- buggy-line: 8
- fix-options:
  - A: `applyVoucher(total - 5.0);`
  - B: `double total = applyVoucher(total);`
  - C: `total = applyVoucher(total);`
  - D: `return applyVoucher(total);`
- correct-fix: C
- explanation: `applyVoucher` returns the new total, but line 8 throws the returned value away. The method cannot change the `total` in `main` itself, because it only received a copy of 30.0. Assigning the result back to `total` keeps it, and the program prints `To pay: 25.0`. Passing `total - 5.0` still throws the result away. Writing `double total = ...` declares a second `total` in the same method, which does not compile. `return applyVoucher(total);` tries to return a value from `main`, which is `void`.
- hint: The method hands a value back. Where does that value go?
- beyond-notes: yes
- source: coursework.html#w2d2

### 1.6-06
- id: 1.6-06
- type: order-lines
- difficulty: 3
- prompt: Put these lines in order to make a method that works out a line total: the price times the quantity, with 10% off for 10 or more items, rounded to two decimal places.
- code:
  ```java
  total = total * 0.9;
  return Math.round(total * 100) / 100.0;
  }
  static double lineTotal(double price, int quantity) {
  if (quantity >= 10) {
  double total = price * quantity;
  }
  ```
- accepted-orders:
  - 4, 6, 5, 1, 3, 2, 7
- explanation: The method's signature comes first, and `total` must be declared before any line uses it. The discount sits inside the `if`, so it applies only to 10 or more items. `return` comes last in the body, because code after a `return` could never run and Java rejects it. `Math.round(total * 100)` gives a whole number of pence, and dividing by `100.0` turns that back into pounds with two decimals.
- hint: A variable must exist before the line that changes it.
- beyond-notes: yes
- source: precourse.html#lesson-7

## Performance Review 1.PR

Count: 8 challenges

### 1.PR-01
- id: 1.PR-01
- type: multiple-choice
- difficulty: 1
- prompt: What value does `crates` hold after this line runs?
- code:
  ```java
  int crates = (int) 7.9 / 2;
  ```
- options:
  - A: `4`
  - B: `3`
  - C: `3.95`
  - D: It does not compile
- correct: B
- explanation: The cast applies to `7.9` and cuts it to 7. It does not round, so the value is not 8. Then `7 / 2` divides one `int` by another, which drops the remainder and gives 3. The cast is also what lets the line compile: without `(int)`, `7.9 / 2` would be the `double` 3.95, and Java refuses to store a `double` in an `int` variable, because the decimals would be lost.
- hint: Does a cast round, or does it cut? And what kind of division is left after it?
- beyond-notes: no
- source: coursework.html#w1d2

### 1.PR-02
- id: 1.PR-02
- type: fill-in-blank
- difficulty: 2
- prompt: This method builds initials from a first and a last name, so `initials("Ruth", "Adeyemi")` returns `"RA"`. Type the missing `String` method name.
- code:
  ```java
  static String initials(String first, String last) {
      return first.___(0) + last.substring(0, 1);
  }
  ```
- accepted:
  - charAt
- explanation: `charAt(0)` returns the first character of `first`, `'R'`. `last.substring(0, 1)` returns the first character of `last` as a one-letter `String`, `"A"`. Adding a `char` to a `String` joins them, giving `"RA"`. `substring(0)` in the blank would return the whole first name instead, giving `"RuthA"`.
- hint: Which method gives you the single character at a position?
- beyond-notes: no
- source: coursework.html#w1d1

### 1.PR-03
- id: 1.PR-03
- type: predict-output
- difficulty: 2
- prompt: A loop totals the quantities in an order. A quantity of 0 means "skip this line", and a negative quantity marks the end of the data. What does this code print?
- code:
  ```java
  int[] quantities = {2, 0, 3, -1, 4};
  int total = 0;
  for (int q : quantities) {
      if (q == 0) {
          continue;
      }
      if (q < 0) {
          break;
      }
      total += q;
  }
  System.out.println("Items: " + total);
  ```
- expected:
  ```text
  Items: 5
  ```
- explanation: The enhanced `for` loop visits each element in turn. The 2 is added, the 0 is skipped by `continue`, the 3 is added, and the -1 triggers `break`, so the 4 after it is never reached. The total is 2 + 3 = 5.
- hint: Which values are reached before the loop ends?
- beyond-notes: no
- source: coursework.html#w1d2

### 1.PR-04
- id: 1.PR-04
- type: spot-the-bug
- difficulty: 2
- prompt: The receipt should read `Items: 5`, for 2 lamps plus 3 mugs, but it prints `Items: 23`. Find the faulty line and pick the fix.
- code:
  ```java
  int lamps = 2;
  int mugs = 3;
  String label = "Items: ";
  System.out.println(label + lamps + mugs);
  ```
- buggy-line: 4
- fix-options:
  - A: `System.out.println(label + (lamps + mugs));`
  - B: `System.out.println((label + lamps) + mugs);`
  - C: `System.out.println(label + lamps + (mugs));`
  - D: `System.out.println(label + lamps + + mugs);`
- correct-fix: A
- explanation: `+` is worked out from left to right. `label + lamps` is already text, `"Items: 2"`, so adding `mugs` joins one more character and gives `"Items: 23"`. Brackets around `lamps + mugs` make the numbers add first, giving 5, and only then is the result joined to the label. Brackets around `label + lamps`, or around `mugs` alone, change nothing, and the second `+` in `+ + mugs` only marks `mugs` as a positive number.
- hint: Work along the expression from the left. When does it turn into text?
- beyond-notes: no
- source: coursework.html#w1d1

### 1.PR-05
- id: 1.PR-05
- type: workplace-scenario
- difficulty: 1
- prompt: The whiteboard in the Annex, the building where Checkout Engineering works, counts the days since the online checkout last broke. Today it reached 7 for the first time anyone can remember. Gavin, the VP of Digital Commerce, wants to tell a newspaper that the checkout is "fixed forever". Before he rings them, he asks you what you would tell him to say.
- options:
  - A: Suggest "seven days and counting": credit the team, claim only what was measured, and keep bug details out.
    - tier: best
    - reputation: Security +1, Operations 0, Management +1
  - B: Suggest he waits a month before speaking to the press at all, so the claim rests on more than one good week.
    - tier: good
    - reputation: Security 0, Operations +1, Management -1
  - C: Suggest he says "fixed forever" after all, since confident headlines are the ones that get printed.
    - tier: poor
    - reputation: Security 0, Operations -1, Management 0
  - D: Suggest he walks the reporter through every bug, including how the discount codes could be guessed, to show openness.
    - tier: poor
    - reputation: Security -1, Operations 0, Management 0
- explanation: Gavin wants good news he can stand behind. A measured claim that credits the team is true today and stays true even if the checkout breaks next month, and leaving out how the bugs worked avoids handing anyone a map of past weaknesses. Waiting a month is safe, but it throws away a real, modest story. "Forever" is a promise nobody can keep. Openness is good, but explaining how the codes could be guessed tells the wrong readers exactly where to look.
- hint: Which claim would still be true if the checkout broke again next month?
- beyond-notes: no
- source: standard Java

### 1.PR-06
- id: 1.PR-06
- type: predict-output
- difficulty: 3
- prompt: Two methods share a name. What does this program print?
- code:
  ```java
  public class Labels {
      static String size(int grams) {
          return grams > 1000 ? "heavy" : "light";
      }

      static String size(double litres) {
          return litres > 1.5 ? "large" : "small";
      }

      public static void main(String[] args) {
          System.out.println(size(1200));
          System.out.println(size(2));
          System.out.println(size(2.0));
          System.out.println(size(800) + size(1.0).length());
      }
  }
  ```
- expected:
  ```text
  heavy
  light
  large
  light5
  ```
- explanation: Java picks an overload by the type of the argument. `1200` and `2` are `int` literals, so both calls go to `size(int)`: 1200 grams is heavy and 2 grams is light, even though 2 litres would count as large. `2.0` is a `double`, so it goes to `size(double)`. In the last line, `size(800)` returns `"light"`, `size(1.0)` returns `"small"`, whose `length()` is 5, and joining the two gives `light5`.
- hint: Look at the type of each argument, not at its value.
- beyond-notes: no
- source: precourse.html#lesson-6

### 1.PR-07
- id: 1.PR-07
- type: spot-the-bug
- difficulty: 3
- prompt: The average of the ratings 4, 5, 5 and 3 is 4.25, but the program prints `4.0`. Find the faulty line and pick the fix.
- code:
  ```java
  public class Ratings {
      static double average(int[] ratings) {
          int sum = 0;
          for (int r : ratings) {
              sum += r;
          }
          return sum / ratings.length;
      }

      public static void main(String[] args) {
          int[] ratings = {4, 5, 5, 3};
          System.out.println(average(ratings));
      }
  }
  ```
- buggy-line: 7
- fix-options:
  - A: `double result = sum / ratings.length; return result;`
  - B: `return (double) sum / ratings.length;`
  - C: `return (float) (sum / ratings.length);`
  - D: `return sum / (ratings.length - 1);`
- correct-fix: B
- explanation: `sum` and `ratings.length` are both `int`, so `17 / 4` is an integer division and gives 4. The `double` return type only turns that 4 into 4.0 afterwards. Casting `sum` before dividing makes the division work with decimals, giving 4.25. Storing the result in a `double` variable first, or casting the result to `float`, converts only after the division has already dropped the .25. Dividing by `ratings.length - 1` uses the wrong count.
- hint: At which moment does the division throw the remainder away?
- beyond-notes: no
- source: coursework.html#w1d2

### 1.PR-08
- id: 1.PR-08
- type: order-lines
- difficulty: 3
- prompt: Put these lines in order to make a method that counts how many times a character appears in a text, for example how many `m`s an order code contains.
- code:
  ```java
  }
  if (text.charAt(i) == target) {
  return count;
  static int countChar(String text, char target) {
  }
  count++;
  for (int i = 0; i < text.length(); i++) {
  int count = 0;
  }
  ```
- accepted-orders:
  - 4, 8, 7, 2, 6, 1, 5, 3, 9
- explanation: `count` has to start at 0 before the loop begins. The loop visits every position from 0 to `length() - 1`, and `charAt(i) == target` checks one character at a time; `==` is the right test here, because `char` is a primitive, not an object. `count++` belongs inside the `if`, so only matching characters are counted. `return` comes after the loop has closed, so that every character is checked before the answer is given.
- hint: Start the counter before the loop, and give the answer only once the loop is finished.
- beyond-notes: no
- source: coursework.html#w1d1-advanced
