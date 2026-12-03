# Chapter 2 challenges

Format: structured Markdown, identical across all chapter files, for mechanical conversion to the final JSON shape (D85).
One section per lesson, then one for the Performance Review, in syllabus order.
Each challenge is a `###` block with fields in this order: `id`, `type`, `difficulty`, `prompt`, `code` (when used), the type's answer fields, `explanation`, `hint` (optional), `beyond-notes`, `source`.
Types: multiple-choice, predict-output, spot-the-bug, fill-in-blank, order-lines, workplace-scenario.
Fill-in-blank blank marker: `___`. Scenario options carry a `tier` (best | good | poor) and `reputation` deltas for Security, Operations and Management.

## Lesson 2.1 — Classes and objects

Count: 6 challenges

### 2.1-01
- id: 2.1-01
- type: multiple-choice
- difficulty: 1
- prompt: In the Depot's new code, every `Order` keeps the `Customer` who placed it and asks that customer for an email address when the receipt goes out. What kind of link between the two classes is this?
- code:
  ```java
  public class Order {
      private Customer customer;

      public Order(Customer customer) {
          this.customer = customer;
      }

      public String receiptAddress() {
          return customer.getEmail();
      }
  }
  ```
- options:
  - A: Inheritance: an order is a special kind of customer
  - B: Overloading: the order reuses one of the customer's method names
  - C: Composition: an order has a customer as one of its parts
  - D: Encapsulation: the order hides the customer's email from everyone
- correct: C
- explanation: `Order` holds a `Customer` in a field and calls one of its methods. That is composition, a "has-a" link: an order has a customer. Inheritance (`extends`, lesson 2.3) would claim that an order is a customer, which is false. Overloading means several methods sharing one name, and encapsulation means keeping fields private; neither describes how these two classes are connected.
- hint: Look at the field at the top of `Order`. What does an order keep, and is an order itself one of those?
- beyond-notes: no
- source: coursework.html#w2d1-advanced

### 2.1-02
- id: 2.1-02
- type: fill-in-blank
- difficulty: 1
- prompt: Elsewhere in the code, a gift card is created from a code and a balance in pence. Fill in the blank so that the block below is the constructor that runs when that happens.
- code:
  ```java
  public class GiftCard {
      private String code;
      private int balancePence;

      public ___(String code, int balancePence) {
          this.code = code;
          this.balancePence = balancePence;
      }

      public int getBalancePence() {
          return balancePence;
      }
  }
  ```
- accepted:
  - GiftCard
- explanation: A constructor is named exactly like its class and declares no return type, not even `void`. `public void GiftCard(...)` would compile, but as an ordinary method that happens to share the class's name; `new GiftCard("GC-1", 2500)` would then find no matching constructor and fail to compile. Because this class declares a constructor, Java no longer supplies the empty one, so `new GiftCard()` would not compile either.
- hint: A constructor is not named like a method. What name must it have?
- beyond-notes: no
- source: precourse.html#lesson-6

### 2.1-03
- id: 2.1-03
- type: multiple-choice
- difficulty: 2
- prompt: `Van` does not override `toString()`. What does the last line print?
- code:
  ```java
  public class Van {
      private String registration;
      private int capacity;

      public Van(String registration, int capacity) {
          this.registration = registration;
          this.capacity = capacity;
      }

      public static void main(String[] args) {
          Van van = new Van("MT 24 VAN", 120);
          System.out.println(van);
      }
  }
  ```
- options:
  - A: `Van[registration=MT 24 VAN, capacity=120]`
  - B: `Van@` and a hexadecimal number, for example `Van@1b6d3586`
  - C: `MT 24 VAN 120`, the field values in declaration order
  - D: Nothing: it does not compile until `Van` has a `toString()`
- correct: B
- explanation: Every class inherits `toString()` from `Object`. Unless a class overrides it, printing an object shows the class name, an `@` and the object's hash code in hexadecimal, and the number can differ from one run to the next. The bracketed form with field names is what a record prints (lesson 3.3). To print the registration and capacity, override `toString()` and build the text yourself.
- hint: Which class does `Van` inherit `toString()` from when it does not write its own?
- beyond-notes: yes
- source: standard Java

### 2.1-04
- id: 2.1-04
- type: workplace-scenario
- difficulty: 1
- prompt: Barty catches you by the loading bay. "Gavin's promised upstairs digital gift cards by Friday. Sent by email, no box. Copy the order class and change what you need, like everyone else does. I know, I know." You open the order class. Building gift cards as a proper class of their own would take until the middle of next week. You also notice that the order class writes the full number of every gift card it handles into the log file, so a copy would do the same.
- options:
  - A: Copy the order class so Friday holds, but strip the card-number logging out of the copy and book time next week to replace the copy with a proper class.
    - tier: good
    - reputation: Security 0, Operations +1, Management +1
  - B: Tell Barty and Gavin today that gift cards will be ready on Wednesday, as their own small class with the number masked, and tell Sunniva what gets logged.
    - tier: best
    - reputation: Security +2, Operations +1, Management +1
  - C: Copy the order class as it is, card-number logging included, so that Friday holds, and raise the logging with Sunniva once the launch is safely out of the way.
    - tier: poor
    - reputation: Security -2, Operations +1, Management +1
  - D: Refuse to start on gift cards until Sunniva has been through everything the order class writes to its logs, however long that takes, and tell Barty why.
    - tier: poor
    - reputation: Security +1, Operations -1, Management -1
- explanation: A gift card is a new kind of thing, so it deserves its own class rather than a copy of a class that already does too much. Telling Gavin about Wednesday now gives him a date he can repeat upstairs, and a gift card number in a log is as good as the card itself to anyone who reads the log, which is why Sunniva needs to hear about it whichever way the code goes. Copying to make Friday keeps Barty and Gavin happy for a week, and removing the logging from the copy helps; leaving it in spreads the leak. Refusing to start protects the logs but leaves everyone else stuck.
- beyond-notes: no
- source: standard Java

### 2.1-05
- id: 2.1-05
- type: spot-the-bug
- difficulty: 2
- prompt: Every parcel created with this constructor has a weight of 0, whatever weight is passed in. Find the faulty line and pick the fix.
- code:
  ```java
  public class Parcel {
      private String label;
      private int weightGrams;

      public Parcel(String label, int weightGrams) {
          this.label = label;
          weightGrams = weightGrams;
      }

      public int getWeightGrams() {
          return weightGrams;
      }
  }
  ```
- buggy-line: 7
- fix-options:
  - A: `weightGrams = this.weightGrams;`
  - B: `this.weightGrams = weightGrams;`
  - C: `this.weightGrams = this.weightGrams;`
  - D: `int weightGrams = weightGrams;`
- correct-fix: B
- explanation: Inside the constructor, the parameter `weightGrams` hides the field with the same name, so line 7 copies the parameter into itself and the field keeps its default value of 0. `this.weightGrams` names the field of the object being built, which is where the value has to go. `weightGrams = this.weightGrams;` copies the field into the parameter, `this.weightGrams = this.weightGrams;` copies the field into itself, and `int weightGrams = weightGrams;` does not compile, because a parameter called `weightGrams` already exists.
- hint: Inside the constructor, which `weightGrams` is the field and which is the parameter? How could Java tell them apart?
- beyond-notes: no
- source: coursework.html#w2d1-cfu

### 2.1-06
- id: 2.1-06
- type: predict-output
- difficulty: 3
- prompt: What does this program print?
- code:
  ```java
  class Customer {
      String name;

      Customer(String name) {
          this.name = name;
      }
  }

  class Order {
      String id;
      Customer customer;
      String note;

      Order(String id, Customer customer) {
          this.id = id;
          this.customer = customer;
          this.note = "no note";
      }

      Order(String id, Customer customer, String note) {
          this.id = id;
          this.customer = customer;
          this.note = note;
      }

      @Override
      public String toString() {
          return id + " for " + customer.name + " (" + note + ")";
      }
  }

  public class Main {
      public static void main(String[] args) {
          Customer ada = new Customer("Ada");
          Order first = new Order("A-1", ada);
          Order second = new Order("A-2", ada, "leave at door");
          Order copy = first;
          Order later = null;
          ada.name = "Ada L.";
          copy.note = "fragile";
          System.out.println(first);
          System.out.println(second);
          System.out.println(later);
      }
  }
  ```
- expected:
  ```text
  A-1 for Ada L. (fragile)
  A-2 for Ada L. (leave at door)
  null
  ```
- explanation: A variable of class type holds a reference to an object, not the object itself. Both orders refer to the same `Customer`, so renaming `ada` shows up in both. `copy = first` copies the reference, so `copy` and `first` are one order, and setting `copy.note` changes `first`. The two-argument constructor gives `first` its "no note" default, which is then replaced. `later` refers to no object at all, and `println` prints a `null` reference as the word `null`; calling a method on it, such as `later.toString()`, would throw a `NullPointerException`.
- hint: Count the objects that `new` actually creates. How many customers and how many orders are there?
- beyond-notes: yes
- source: coursework.html#w2d1-advanced

## Lesson 2.2 — Encapsulation and static members

Count: 6 challenges

### 2.2-01
- id: 2.2-01
- type: multiple-choice
- difficulty: 1
- prompt: `recalculateTotal()` is only ever called by other methods inside `Order`, and no other class should be able to call it. Which access modifier should replace the comment?
- code:
  ```java
  public class Order {
      private int totalPence;

      public void addItem(int pricePence) {
          totalPence += pricePence;
          recalculateTotal();
      }

      /* modifier? */ void recalculateTotal() {
          // applies any discounts to totalPence
      }
  }
  ```
- options:
  - A: `public`
  - B: `protected`
  - C: no modifier at all (package-private)
  - D: `private`
- correct: D
- explanation: Pick the narrowest access that still works. `private` limits the method to the `Order` class itself, which is exactly who calls it. Leaving the modifier out opens it to every class in the same package, `protected` adds subclasses in other packages, and `public` opens it to everyone. Each of those would let other code call a method that is only meant to be a step inside `Order`.
- hint: List every class that needs to call this method. Which modifier allows that list and nobody else?
- beyond-notes: no
- source: precourse.html#lesson-7

### 2.2-02
- id: 2.2-02
- type: fill-in-blank
- difficulty: 2
- prompt: `MAX_ITEMS` should be a constant: one value for the whole `Basket` class that no code anywhere can reassign. Fill in the missing keyword.
- code:
  ```java
  public class Basket {
      public static ___ int MAX_ITEMS = 20;

      private int itemCount;

      public boolean canAdd() {
          return itemCount < MAX_ITEMS;
      }
  }
  ```
- accepted:
  - final
- explanation: `static` gives the class one shared copy of the field instead of one per basket, and `final` stops that copy from ever being reassigned. Together they make a constant, which by convention is named in capitals. Without `final`, any class could write `Basket.MAX_ITEMS = 5000;` and every basket would change its limit at once.
- hint: One keyword is already there to make the field shared. Which one stops a variable from being given a new value?
- beyond-notes: no
- source: coursework.html#w2-async-lab

### 2.2-03
- id: 2.2-03
- type: workplace-scenario
- difficulty: 1
- prompt: Mid-morning in the Depot. Sunniva has found that the order total is a public field: any code anywhere can set it, even to a negative number. She wants every deploy frozen until it is fixed. Gavin wants the spring sale banner live today, and it is in the release Sunniva wants frozen. They both turn to you.
- options:
  - A: Back Sunniva's freeze in full: fix the public fields first, and tell Gavin that the banner waits until the fix is in, however long that takes.
    - tier: good
    - reputation: Security +2, Operations 0, Management -1
  - B: Ship the banner now, since it never touches orders, and start on the public fields straight afterwards, before anyone else finds the hole.
    - tier: poor
    - reputation: Security -2, Operations 0, Management +1
  - C: Fix the total first, as a private field with a check, ask Sunniva to review it, and give Gavin a firm time this afternoon for the banner.
    - tier: best
    - reputation: Security +2, Operations 0, Management +1
- explanation: The public total is a real hole, and the fix is small: a private field and a setter that refuses a negative amount. Doing it first and letting Sunniva review it answers her worry, and a firm time for the banner is something Gavin can plan around. A full freeze is safe but costs Gavin his launch for longer than needed. Shipping the banner without asking may well be harmless, but it means going around the person who just found the problem.
- beyond-notes: no
- source: standard Java

### 2.2-04
- id: 2.2-04
- type: multiple-choice
- difficulty: 2
- prompt: One of the four methods in `Basket` does not compile. Which one?
- code:
  ```java
  public class Basket {
      private int itemCount;
      private boolean paid;

      public boolean isPaid() {
          return paid;
      }

      public static boolean isFull(Basket basket) {
          return basket.itemCount >= 20;
      }

      public static boolean isEmpty() {
          return itemCount == 0;
      }

      public void markPaid() {
          paid = true;
      }
  }
  ```
- options:
  - A: `isPaid()`
  - B: `isFull(Basket basket)`
  - C: `isEmpty()`
  - D: `markPaid()`
- correct: C
- explanation: A `static` method belongs to the class and runs without any basket, so it has no `this`, and `itemCount` belongs to each basket separately. `isEmpty()` asks for "the" item count without saying whose, which the compiler rejects. `isFull` is static too, but it reads the field through the basket it is handed, which is allowed; being inside `Basket`, it can even see the private field. `isPaid()` is the usual name for the getter of a `boolean` field.
- hint: For each static method, ask: which basket's `itemCount` is it reading?
- beyond-notes: no
- source: precourse.html#lesson-7

### 2.2-05
- id: 2.2-05
- type: spot-the-bug
- difficulty: 2
- prompt: `setPricePence(-500)` is rejected, yet `new Product("Lamp", -500)` happily creates a lamp with a negative price. Find the faulty line and pick the fix.
- code:
  ```java
  public class Product {
      private String name;
      private int pricePence;

      public Product(String name, int pricePence) {
          this.name = name;
          this.pricePence = pricePence;
      }

      public void setPricePence(int pricePence) {
          if (pricePence < 0) {
              throw new IllegalArgumentException("Price cannot be negative");
          }
          this.pricePence = pricePence;
      }

      public int getPricePence() {
          return pricePence;
      }
  }
  ```
- buggy-line: 7
- fix-options:
  - A: `setPricePence(this.pricePence);`
  - B: `pricePence = this.pricePence;`
  - C: `setPricePence(pricePence);`
  - D: `this.pricePence = setPricePence(pricePence);`
- correct-fix: C
- explanation: The check lives in the setter, but line 7 writes the field directly, so the constructor skips it. Calling the setter from the constructor puts every new product through the same check. `setPricePence(this.pricePence);` passes the field's current value (still 0) instead of the parameter, so every product would cost nothing; `pricePence = this.pricePence;` copies the field into the parameter and also leaves the price at 0; `this.pricePence = setPricePence(pricePence);` does not compile, because the setter returns nothing. In a class that others extend, make such a setter `final` so a subclass cannot change what the constructor relies on.
- hint: Which line of the class contains the check? Does the constructor ever go through it?
- beyond-notes: no
- source: coursework.html#w2d1-exercises

### 2.2-06
- id: 2.2-06
- type: predict-output
- difficulty: 3
- prompt: What does this program print?
- code:
  ```java
  class Order {
      static int created = 0;
      final int number;
      int items;

      Order(int items) {
          created++;
          number = created;
          this.items = items;
      }
  }

  public class Main {
      public static void main(String[] args) {
          Order a = new Order(2);
          Order b = new Order(5);
          a.items += 3;
          Order c = new Order(a.items);
          System.out.println(a.number + " " + b.number + " " + c.number);
          System.out.println(Order.created + " " + c.items);
          System.out.println(b.created);
      }
  }
  ```
- expected:
  ```text
  1 2 3
  3 5
  3
  ```
- explanation: `created` is `static`, so all orders share one counter, and each constructor call adds one to it. Each order copies the counter's value at that moment into its own `final` field `number`, which can be set once and never changed. `a.items` becomes 5 before `c` is created, so `c` gets 5 items. `b.created` reads the same shared counter as `Order.created`; Java allows it, but writing the class name makes it clear that the value is not `b`'s own.
- hint: How many copies of `created` exist, and how many of `number`?
- beyond-notes: no
- source: coursework.html#w2d2

## Lesson 2.3 — Inheritance

Count: 7 challenges

### 2.3-01
- id: 2.3-01
- type: predict-output
- difficulty: 1
- prompt: What does this program print?
- code:
  ```java
  class Product {
      Product() {
          System.out.println("Product set up");
      }
  }

  class Lamp extends Product {
      Lamp(String colour) {
          System.out.println(colour + " lamp set up");
      }
  }

  public class Main {
      public static void main(String[] args) {
          new Lamp("Green");
          System.out.println("Done");
      }
  }
  ```
- expected:
  ```text
  Product set up
  Green lamp set up
  Done
  ```
- explanation: `Lamp`'s constructor has no `super(...)` call, so Java inserts `super()` at its start, and the `Product` part of the object is set up first. Only then does the rest of the `Lamp` constructor run. Construction always works from the parent down to the child.
- hint: Before a lamp can be a lamp, what else does it have to be?
- beyond-notes: no
- source: coursework.html#w2d2

### 2.3-02
- id: 2.3-02
- type: multiple-choice
- difficulty: 2
- prompt: What happens when this code is compiled?
- code:
  ```java
  class Product {
      private int discountPercent() {
          return 0;
      }
  }

  class Lamp extends Product {
      @Override
      int discountPercent() {
          return 10;
      }
  }
  ```
- options:
  - A: It compiles, and a lamp's `discountPercent()` returns 10 wherever it is called
  - B: It does not compile: `Lamp` inherits no `discountPercent()` that it could override
  - C: It compiles, but `Product`'s version still runs, because a private method takes priority
  - D: It does not compile: a method that overrides a private one has to be private as well
- correct: B
- explanation: A private method is visible only inside its own class, so `Lamp` does not inherit it and has nothing to override. `@Override` asks the compiler to confirm that the method really overrides something, and here the check fails. Without the annotation the code compiles, and `Lamp` simply gains a new, unrelated method, which is how such mistakes slip through unnoticed. The same check catches a misspelt name or a wrong parameter list.
- hint: Can `Lamp` see `Product`'s `discountPercent()` at all? What does `@Override` ask the compiler to check?
- beyond-notes: no
- source: coursework.html#w2d2-cfu

### 2.3-03
- id: 2.3-03
- type: order-lines
- difficulty: 2
- prompt: `GiftCard` extends `Product`, which has a `label()` method that returns the product's name. Put the lines of `GiftCard`'s own `label()` in order: it overrides the parent's method, starts from the parent's label and adds the email address when the card has one.
- code:
  ```java
  return base + " (sent to " + email + ")";
  }
  String base = super.label();
  public String label() {
  if (email == null) {
  }
  @Override
  return base;
  ```
- accepted-orders:
  - 7, 4, 3, 5, 8, 2, 1, 6
- explanation: `@Override` goes directly above the method it marks. `super.label()` runs the parent's version, so the gift card reuses the name instead of repeating that code. When there is no email the method returns the plain label early; otherwise the last line adds the address. Swapping the two `return` lines would still compile, but would print "(sent to null)" for a card without an email.
- hint: Which line can only come first, and which value do both `return` lines need before they can run?
- beyond-notes: no
- source: coursework.html#w3-async-lab

### 2.3-04
- id: 2.3-04
- type: workplace-scenario
- difficulty: 1
- prompt: A contractor Barty hired last year has added `PartnerOrderManager`, a subclass of `OrderManager2_FINAL`. Its overridden `refund()` no longer calls `super.refund()`, so it skips the parent's check that a refund cannot be larger than what the customer paid. Gavin has already approved the change ("he's very senior"). You are the second reviewer, and it cannot merge without you.
- options:
  - A: Approve it, since Gavin already has and the contractor is senior, and leave a comment suggesting the refund check be put back in a later change.
    - tier: poor
    - reputation: Security -2, Operations -1, Management 0
  - B: Ask the contractor to walk you through the refund change on a call before you decide either way, and leave the review open until then.
    - tier: good
    - reputation: Security 0, Operations +1, Management 0
  - C: Hold your approval, write down what the override skips and ask for a call to `super.refund()`; tell Gavin first, and warn Barty's refunds team.
    - tier: best
    - reputation: Security +1, Operations +1, Management +1
  - D: Reject it, with a note in the review saying that it should never have been approved in the first place, and that Gavin missed the problem.
    - tier: good
    - reputation: Security +1, Operations +1, Management -2
- explanation: An override replaces the parent's method completely unless it calls `super`, so a check the parent made silently disappears. A second review exists to catch exactly that, and the refund check is what stops refunds larger than the payment. That cap is a Security control, the same kind of hole as the public order total you have just closed for Sunniva. Saying so in the review and telling Gavin in person keeps him from being surprised. Rejecting with a rebuke reaches the same code outcome but embarrasses him in writing; waiting for a walkthrough is careful but delays the point; approving lets the hole through.
- beyond-notes: no
- source: standard Java

### 2.3-05
- id: 2.3-05
- type: multiple-choice
- difficulty: 2
- prompt: What does this program print?
- code:
  ```java
  class Product {
      static String category() {
          return "product";
      }

      String describe() {
          return "a product";
      }
  }

  class Lamp extends Product {
      static String category() {
          return "lamp";
      }

      @Override
      String describe() {
          return "a lamp";
      }
  }

  public class Main {
      public static void main(String[] args) {
          Product p = new Lamp();
          System.out.println(p.describe() + ", " + p.category());
      }
  }
  ```
- options:
  - A: `a lamp, lamp`
  - B: `a product, product`
  - C: `a lamp, product`
  - D: `a product, lamp`
- correct: C
- explanation: `describe()` is an instance method that `Lamp` overrides, so the actual object, a lamp, decides which version runs. `category()` is static: `Lamp`'s version hides `Product`'s rather than overriding it, and a static call is fixed by the type it is written against. `p` is declared as `Product`, so `p.category()` runs `Product.category()`. Calling a static method through a variable is legal but misleading; writing `Product.category()` says what actually happens.
- hint: One method belongs to each object, the other to a class. Which type does the compiler see for `p`?
- beyond-notes: yes
- source: coursework.html#w2d2

### 2.3-06
- id: 2.3-06
- type: spot-the-bug
- difficulty: 3
- prompt: This Java 25 code does not compile. Find the faulty line and pick the fix that keeps the value check ahead of the call to `super(...)`.
- code:
  ```java
  class Product {
      private final String name;

      Product(String name) {
          this.name = name;
      }

      String getName() {
          return name;
      }
  }

  class GiftCard extends Product {
      private final int valuePence;

      GiftCard(String name, int valuePence) {
          if (valuePence <= 0) {
              throw new IllegalArgumentException("No value for " + getName());
          }
          super(name);
          this.valuePence = valuePence;
      }
  }
  ```
- buggy-line: 18
- fix-options:
  - A: `throw new IllegalArgumentException("No value for " + this.getName());`
  - B: `throw new IllegalArgumentException("No value for " + super.getName());`
  - C: `throw new IllegalArgumentException("No value for " + this.name);`
  - D: `throw new IllegalArgumentException("No value for " + name);`
- correct-fix: D
- explanation: Since Java 25, statements may come before `super(...)`, so checking `valuePence` there is fine. What they may not do is use the object being built: its `Product` part has not been set up yet, so line 18 cannot call `getName()` on it. The parameter `name` already holds the same text and belongs to no object. `this.getName()` and `super.getName()` still call the method on the unfinished object, and `this.name` uses the unfinished object too (and the field is private to `Product` anyway). In the classic form, the check would move below `super(name)`.
- hint: Before `super(name)` has run, which values can the constructor use without touching the object being built?
- beyond-notes: yes
- source: standard Java

### 2.3-07
- id: 2.3-07
- type: predict-output
- difficulty: 3
- prompt: This program uses Java 25's statements before `super(...)`. What does it print?
- code:
  ```java
  class Product {
      Product(String name) {
          System.out.println("Product constructor: " + name);
      }
  }

  class GiftCard extends Product {
      private String note = makeNote();

      GiftCard(int valuePence) {
          System.out.println("Checking " + valuePence);
          if (valuePence <= 0) {
              throw new IllegalArgumentException("No value");
          }
          super("Gift card");
          System.out.println("GiftCard body, note is " + note);
      }

      private String makeNote() {
          System.out.println("Field initialiser runs");
          return "by email";
      }
  }

  public class Main {
      public static void main(String[] args) {
          new GiftCard(2500);
      }
  }
  ```
- expected:
  ```text
  Checking 2500
  Product constructor: Gift card
  Field initialiser runs
  GiftCard body, note is by email
  ```
- explanation: The statements before `super(...)` run first; they use only the parameter, which is allowed. Then the parent's constructor runs. Only after it has finished does the child set up its own fields, so the initialiser `note = makeNote()` runs next, even though it is written above the constructor. Finally the rest of the child's constructor body runs, and by then `note` has its value. Without the statements before `super(...)`, the order is the same, minus the first line: parent constructor, field initialisers, then the rest of the body.
- hint: The field initialiser is written first in the class, but can a child's fields be set up before its parent part exists?
- beyond-notes: yes
- source: standard Java

## Lesson 2.4 — Polymorphism and abstract classes

Count: 6 challenges

### 2.4-01
- id: 2.4-01
- type: fill-in-blank
- difficulty: 1
- prompt: The shop sells lamps, pans and gift cards, never a plain "product". Fill in the keyword that turns `new Product("thing")` into a compile error while still letting `Lamp`, `Pan` and `GiftCard` extend `Product`.
- code:
  ```java
  public ___ class Product {
      private final String name;

      protected Product(String name) {
          this.name = name;
      }

      public String getName() {
          return name;
      }
  }
  ```
- accepted:
  - abstract
- explanation: An `abstract` class cannot be created with `new`; it exists only to be extended, and its constructor still runs through `super(...)` when a lamp is built. An abstract class may also declare abstract methods, signatures without a body such as `public abstract int shippingPence();`, and the compiler then requires every concrete subclass to supply the body. `final` would do the opposite: it stops a class from being extended at all.
- hint: The class should be a starting point for other classes and never an object of its own. Which keyword says that?
- beyond-notes: no
- source: coursework.html#w2d2-cfu

### 2.4-02
- id: 2.4-02
- type: predict-output
- difficulty: 2
- prompt: What does this program print?
- code:
  ```java
  class Product {
      String label() {
          return "product";
      }
  }

  class Lamp extends Product {
      @Override
      String label() {
          return "lamp";
      }
  }

  class Pan extends Product {
  }

  class GiftCard extends Product {
      @Override
      String label() {
          return "gift card";
      }
  }

  public class Main {
      public static void main(String[] args) {
          Product[] basket = { new Lamp(), new Pan(), new GiftCard() };
          for (Product p : basket) {
              System.out.println(p.label());
          }
      }
  }
  ```
- expected:
  ```text
  lamp
  product
  gift card
  ```
- explanation: The array's type is `Product`, so it can hold any subclass. Each call `p.label()` is decided at run time by the actual object: the lamp and the gift card run their own overrides. `Pan` does not override `label()`, so it inherits `Product`'s version and prints "product".
- hint: For each object in the array, does its own class write `label()`?
- beyond-notes: no
- source: coursework.html#w2d2

### 2.4-03
- id: 2.4-03
- type: workplace-scenario
- difficulty: 1
- prompt: Gavin is running a whiteboard workshop in the Depot about `OrderManager2_FINAL`. He caps his pen. "What if we had one class that handles every product? Like a Swiss army knife. One place for everything." Barty looks at you. Ruth looks at Gerald.
- options:
  - A: Say it's a great idea to keep the workshop moving, then quietly build separate classes for each product afterwards without mentioning it to him.
    - tier: poor
    - reputation: Security 0, Operations 0, Management -1
  - B: Agree with the goal, one place to start from, and sketch it: a `Product` parent that every product extends, each kind in its own small class.
    - tier: best
    - reputation: Security 0, Operations +1, Management +1
  - C: Point out, kindly, that `OrderManager2_FINAL` already is a Swiss army knife, and that it once shipped a gift card in a box the size of a fridge.
    - tier: good
    - reputation: Security 0, Operations +1, Management -1
  - D: Suggest taking it offline: you, Ruth and Barty will think it through after the workshop and bring him a written proposal later in the week.
    - tier: good
    - reputation: Security 0, Operations +1, Management 0
- explanation: Gavin's wish for "one place" is reasonable; what fails is putting every product's special case in that one place. A parent class gives him the single starting point, and subclasses keep each product's differences apart, which is the design the Depot needs anyway. Showing it in his own workshop lets him own the idea. Taking it offline is fair but loses the moment; the fridge box is true but makes him look silly in front of the room; agreeing and then doing something else saves the meeting and costs his trust later.
- beyond-notes: no
- source: standard Java

### 2.4-04
- id: 2.4-04
- type: multiple-choice
- difficulty: 2
- prompt: What happens with this code?
- code:
  ```java
  abstract class Product {
      abstract int shippingPence();
  }

  class GiftCard extends Product {
      @Override
      int shippingPence() {
          return 0;
      }

      String getEmail() {
          return "ada@example.com";
      }
  }

  public class Main {
      public static void main(String[] args) {
          Product p = new GiftCard();
          System.out.println(p.getEmail());
      }
  }
  ```
- options:
  - A: It prints `ada@example.com`, because the object is a gift card
  - B: It compiles, then throws a `ClassCastException` when it runs
  - C: It prints `null`, because `Product` has no email field to read
  - D: It does not compile: `Product` has no `getEmail()` method
- correct: D
- explanation: The declared type of the variable decides which methods may be called, and the compiler checks that before the program ever runs. `p` is a `Product`, and `Product` has no `getEmail()`, so the call is a compile error even though the object is a gift card. To reach it, check the actual type first: `if (p instanceof GiftCard) { GiftCard g = (GiftCard) p; ... }`, or in one step with a pattern, `if (p instanceof GiftCard g) { ... }`.
- hint: Which type does the compiler see when it reads `p.getEmail()`?
- beyond-notes: yes
- source: coursework.html#w2d2

### 2.4-05
- id: 2.4-05
- type: spot-the-bug
- difficulty: 3
- prompt: This program prints one email line and then crashes with a `ClassCastException`. Find the faulty line and pick the fix.
- code:
  ```java
  abstract class Product {
  }

  class DigitalProduct extends Product {
  }

  class GiftCard extends DigitalProduct {
      String getEmail() {
          return "ada@example.com";
      }
  }

  class EBook extends DigitalProduct {
  }

  class Lamp extends Product {
  }

  public class Main {
      public static void main(String[] args) {
          Product[] basket = { new Lamp(), new GiftCard(), new EBook() };
          for (Product p : basket) {
              if (p instanceof DigitalProduct) {
                  GiftCard card = (GiftCard) p;
                  System.out.println("Email to " + card.getEmail());
              }
          }
      }
  }
  ```
- buggy-line: 23
- fix-options:
  - A: `if (p instanceof Product) {`
  - B: `if (p instanceof GiftCard) {`
  - C: `if (!(p instanceof Lamp)) {`
  - D: `if (p instanceof DigitalProduct && p != null) {`
- correct-fix: B
- explanation: The e-book is a `DigitalProduct` too, so it passes the check on line 23 and then fails the cast to `GiftCard` on the next line. A cast is only safe when the `instanceof` test names the same type you cast to. Testing for `Product`, testing that the item is not a `Lamp`, or adding a `null` check all still let the e-book through. The pattern form `if (p instanceof GiftCard card)` tests and casts in one step, so the two can never drift apart; with it, the separate cast line would go.
- hint: Is every `DigitalProduct` a `GiftCard`? Walk the e-book through the loop.
- beyond-notes: yes
- source: coursework.html#w2d2

### 2.4-06
- id: 2.4-06
- type: predict-output
- difficulty: 3
- prompt: What does this program print?
- code:
  ```java
  abstract class Product {
      private final String name;

      Product(String name) {
          this.name = name;
      }

      abstract int shippingPence();

      String summary() {
          return name + ": " + shippingPence();
      }
  }

  class Lamp extends Product {
      Lamp() {
          super("Lamp");
      }

      @Override
      int shippingPence() {
          return 499;
      }
  }

  class GiftCard extends Product {
      GiftCard() {
          super("Gift card");
      }

      @Override
      int shippingPence() {
          return 0;
      }

      @Override
      String summary() {
          return super.summary() + " (by email)";
      }
  }

  class FloorLamp extends Lamp {
      @Override
      int shippingPence() {
          return super.shippingPence() * 2;
      }
  }

  public class Main {
      public static void main(String[] args) {
          Product[] basket = { new Lamp(), new GiftCard(), new FloorLamp() };
          int lampShipping = 0;
          for (Product p : basket) {
              System.out.println(p.summary());
              if (p instanceof Lamp lamp) {
                  lampShipping += lamp.shippingPence();
              }
          }
          System.out.println("Lamp shipping: " + lampShipping);
      }
  }
  ```
- expected:
  ```text
  Lamp: 499
  Gift card: 0 (by email)
  Lamp: 998
  Lamp shipping: 1497
  ```
- explanation: `summary()` is written once in `Product`, but its call to `shippingPence()` runs the version of the actual object, so the floor lamp reports 998. `FloorLamp` has no constructor, so Java gives it one that calls `Lamp()`, which names it "Lamp". The gift card's override reuses the parent's summary through `super.summary()`. The pattern `p instanceof Lamp lamp` is true for the floor lamp as well, because a floor lamp is a lamp, so the total is 499 + 998.
- hint: Which class's `shippingPence()` runs inside `summary()` for the third object?
- beyond-notes: yes
- source: coursework.html#w2d2-cfu

## Lesson 2.5 — Interfaces and enums

Count: 7 challenges

### 2.5-01
- id: 2.5-01
- type: multiple-choice
- difficulty: 1
- prompt: `Lamp`, `Pan` and `GiftCard` already extend `Product`. Marketing now wants some of them, and the unrelated `Customer` class too, to accept a discount through one method, `applyDiscount(int percent)`. The classes share no fields. What should `Discountable` be?
- options:
  - A: An abstract class that all four classes extend
  - B: An interface that all four classes implement
  - C: An enum with one constant for each of the four classes
  - D: A concrete class that checks each type with `if` statements
- correct: B
- explanation: The products already have a superclass and Java allows only one, so none of them could also extend an abstract `Discountable`; `Customer` belongs to a different family altogether. An interface is a promise any class can make alongside its superclass, which is what a shared ability with no shared data needs. An abstract class is the better fit when the types also share fields and set-up code.
- hint: How many classes can one class extend, and how many interfaces can it implement?
- beyond-notes: no
- source: coursework.html#w3d1

### 2.5-02
- id: 2.5-02
- type: fill-in-blank
- difficulty: 2
- prompt: Every payment provider should get `chargeWithReceipt` without writing it. Fill in the blank so that this interface method can have a body that implementing classes inherit.
- code:
  ```java
  public interface PaymentProvider {
      String charge(int pence);

      ___ String chargeWithReceipt(int pence) {
          return charge(pence) + ", receipt sent";
      }
  }

  class CardDesk implements PaymentProvider {
      public String charge(int pence) {
          return "CardDesk took " + pence + "p";
      }
  }

  class OldBank implements PaymentProvider {
      public String charge(int pence) {
          return "OldBank took " + pence + "p";
      }
  }
  ```
- accepted:
  - default
  - public default
  - default public
- explanation: A `default` method gives an interface method a body, and every implementing class inherits it unless it overrides it. Both providers write only `charge`, and `chargeWithReceipt` works on either, calling whichever `charge` the object has. A `private` method could also have a body, but implementing classes could not call it; a `static` one would belong to the interface rather than to each provider.
- hint: Interface methods normally have no body. Which keyword marks one that does, for implementing classes to use?
- beyond-notes: no
- source: coursework.html#w3d1

### 2.5-03
- id: 2.5-03
- type: order-lines
- difficulty: 2
- prompt: Each handler class implements `Handler`, which has `canHandle(String request)` and `handle(String request)`. Put the lines of `dispatch` in order: it passes the request to the first handler that can deal with it, and reports when none can.
- code:
  ```java
  return "No handler for " + request;
  }
  for (Handler h : handlers) {
  return h.handle(request);
  static String dispatch(Handler[] handlers, String request) {
  }
  if (h.canHandle(request)) {
  }
  ```
- accepted-orders:
  - 5, 3, 7, 4, 2, 6, 1, 8
- explanation: The loop asks each handler in turn whether it can take the request, and the first one that says yes handles it and ends the method. Only when the loop finishes without a match does the last `return` run. Placed inside the loop, that `return` would leave the method with no return after the loop, which does not compile; placed before `return h.handle(request)`, it would make that line unreachable. This is the plug-in shape: adding a handler means writing a new class, not editing `dispatch`.
- hint: Which `return` should only be reached after every handler has been asked?
- beyond-notes: no
- source: coursework.html#w3d1-advanced

### 2.5-04
- id: 2.5-04
- type: workplace-scenario
- difficulty: 1
- prompt: The Depot is adding a second courier, Parcel Pigeon, next to the current one. Barty wants both couriers handled the same way, so the warehouse never has to care which van turns up. Sunniva asks where each courier's access key will be kept. And Gavin has already told Parcel Pigeon "Monday".
- options:
  - A: Make Monday by copying the current courier's class for Parcel Pigeon, and paste the new access key into the same settings file as the first.
    - tier: poor
    - reputation: Security -2, Operations -1, Management 0
  - B: Make Monday with a quick copy of the courier class, but ask Sunniva to set up proper storage for both access keys before anything goes live.
    - tier: good
    - reputation: Security +1, Operations -1, Management +1
  - C: Do it properly, behind one interface with both keys stored where Sunniva says, and tell Gavin it will be ready on the Wednesday after.
    - tier: good
    - reputation: Security +1, Operations +1, Management 0
  - D: Use one `Courier` interface and Sunniva's key store, and tell Gavin today what Monday can hold: labels Monday, live tracking a week later.
    - tier: best
    - reputation: Security +1, Operations +1, Management +1
- explanation: One interface gives Barty his wish: the warehouse code talks to "a courier" and never needs to know which one. Access keys belong in a store Sunniva controls, not in code or a shared settings file. Splitting the work lets Gavin keep a smaller Monday promise instead of breaking a big one, and telling him today means he can tell the courier himself. A copied class meets the date but doubles the code Barty has to look after. Pasting the key into the shared file as well leaves Gavin's Monday resting on a risk nobody has told him about, so it wins him nothing.
- beyond-notes: no
- source: standard Java

### 2.5-05
- id: 2.5-05
- type: multiple-choice
- difficulty: 2
- prompt: Exactly one of these declarations compiles. Which one?
- options:
  - A: `interface Courier { protected String prefix() { return "C-"; } }`
  - B: `interface Courier { private abstract String prefix(); }`
  - C: `interface Courier { private String prefix() { return "C-"; } }`
  - D: `enum Courier { VAN; public Courier() { } }`
- correct: C
- explanation: Interface methods are either public or private, so the `protected` method does not compile. A private interface method is a helper for the interface's own default methods, so it must have a body: no implementing class can see it to supply one, which is why the `private abstract` method does not compile. An enum's constructor is implicitly private, because only the constants may call it, so the enum with a `public` constructor does not compile. The private helper with a body is legal since Java 9.
- hint: For each one, ask who could ever see or call the method or constructor.
- beyond-notes: no
- source: coursework.html#w3d1-cfu

### 2.5-06
- id: 2.5-06
- type: spot-the-bug
- difficulty: 3
- prompt: This program does not compile. Find the faulty line and pick the fix.
- code:
  ```java
  interface Courier {
      String book(String parcelId);
  }

  class ParcelPigeon implements Courier {
      String book(String parcelId) {
          return "Pigeon booked " + parcelId;
      }
  }

  public class Main {
      public static void main(String[] args) {
          Courier courier = new ParcelPigeon();
          System.out.println(courier.book("P-301"));
      }
  }
  ```
- buggy-line: 6
- fix-options:
  - A: `protected String book(String parcelId) {`
  - B: `private String book(String parcelId) {`
  - C: `public String book(String parcelId) {`
  - D: `static String book(String parcelId) {`
- correct-fix: C
- explanation: A method declared in an interface without a body is implicitly `public` and `abstract`, even though line 2 does not say so. An implementing class may not give that method less access than the interface promised, and leaving the modifier out on line 6 makes it package-private. Only `public` keeps the promise; `protected` and `private` are narrower still, and a `static` method cannot implement an instance method at all.
- hint: What access does line 2 really have, even with nothing written in front of it?
- beyond-notes: no
- source: coursework.html#w3d1-cfu

### 2.5-07
- id: 2.5-07
- type: predict-output
- difficulty: 3
- prompt: What does this program print?
- code:
  ```java
  enum OrderStatus {
      NEW("Awaiting payment"),
      PAID("Paid"),
      SHIPPED("On its way"),
      DELIVERED("Delivered");

      private final String label;

      OrderStatus(String label) {
          this.label = label;
      }

      String label() {
          return label;
      }

      OrderStatus next() {
          switch (this) {
              case NEW:
                  return PAID;
              case PAID:
                  return SHIPPED;
              default:
                  return DELIVERED;
          }
      }
  }

  public class Main {
      public static void main(String[] args) {
          for (OrderStatus s : OrderStatus.values()) {
              System.out.println(s + " -> " + s.next().label());
          }
      }
  }
  ```
- expected:
  ```text
  NEW -> Paid
  PAID -> On its way
  SHIPPED -> Delivered
  DELIVERED -> Delivered
  ```
- explanation: `values()` returns the constants in the order they are declared. Printing a constant shows its name, such as `NEW`. Each constant is an object with its own `label`, set through the constructor. `next()` switches on the constant it is called on, and both `SHIPPED` and `DELIVERED` fall to `default`, so each of them is followed by `DELIVERED` and its label "Delivered".
- hint: The left side of each line is the constant itself; the right side is the label of the constant that `next()` returns.
- beyond-notes: yes
- source: coursework.html#w3d1

## Lesson 2.6 — Exceptions and money

Count: 8 challenges

### 2.6-01
- id: 2.6-01
- type: multiple-choice
- difficulty: 1
- prompt: Which of these exceptions must a method either catch or declare with `throws`?
- options:
  - A: `IllegalArgumentException`, thrown when an argument is not acceptable
  - B: `NullPointerException`, thrown when a reference turns out to be `null`
  - C: `ArithmeticException`, thrown when an `int` is divided by zero
  - D: `IOException`, thrown when reading or writing a file goes wrong
- correct: D
- explanation: `IOException` is a checked exception: the compiler makes every method that can throw it either catch it or say `throws IOException`, because a missing or locked file is something a program should plan for. The other three extend `RuntimeException`, which makes them unchecked; they usually signal a bug in the code, and the compiler does not insist that they are caught or declared.
- hint: Which of these comes from the world outside the program rather than from a mistake in the code?
- beyond-notes: no
- source: coursework.html#w3-async-files

### 2.6-02
- id: 2.6-02
- type: fill-in-blank
- difficulty: 2
- prompt: `PaymentException` carries the order number and keeps the exception that caused it, so the trail back to the real problem is not lost. Fill in the blank so the parent class receives both the message and the cause.
- code:
  ```java
  public class PaymentException extends Exception {
      private final String orderId;

      public PaymentException(String message, String orderId, Throwable cause) {
          ___;
          this.orderId = orderId;
      }

      public String getOrderId() {
          return orderId;
      }
  }
  ```
- accepted:
  - super(message, cause)
  - super(message,cause)
- explanation: `Exception` has a constructor that takes a message and a cause, and `super(message, cause)` passes both up to it. Later, `getMessage()` returns the message and `getCause()` returns the original exception, so a log shows "Charge failed" together with the underlying error. The extra field `orderId` is what makes this exception more useful than a plain one. Because it extends `Exception` rather than `RuntimeException`, it is checked.
- hint: The parent class, `Exception`, already knows how to store a message and a cause. How does a constructor hand values to its parent?
- beyond-notes: no
- source: coursework.html#w3d2-exercises

### 2.6-03
- id: 2.6-03
- type: predict-output
- difficulty: 2
- prompt: What does this program print?
- code:
  ```java
  public class Main {
      static void reserve(String item, int quantity) {
          System.out.println("reserve " + quantity + " " + item);
          if (quantity <= 0) {
              throw new IllegalArgumentException("bad quantity " + quantity);
          }
      }

      static void checkout(String item, int quantity) {
          System.out.println("charge");
          try {
              reserve(item, quantity);
              System.out.println("ship");
          } finally {
              System.out.println("checkout done");
          }
      }

      public static void main(String[] args) {
          try {
              checkout("lamp", 2);
              checkout("pan", 0);
              checkout("rug", 1);
          } catch (IllegalArgumentException e) {
              System.out.println("failed: " + e.getMessage());
          } finally {
              System.out.println("till closed");
          }
      }
  }
  ```
- expected:
  ```text
  charge
  reserve 2 lamp
  ship
  checkout done
  charge
  reserve 0 pan
  checkout done
  failed: bad quantity 0
  till closed
  ```
- explanation: The lamp goes through every step. For the pan, `reserve` throws, so "ship" is skipped. `checkout` has no `catch`, so the exception travels up to `main`, but `checkout`'s `finally` still runs on the way out. `main` catches it, which also means the rug is never checked out, and `main`'s own `finally` runs last. Note that the pan was charged and never refunded: a real checkout would undo the charge before passing the error on.
- hint: Follow the pan: which blocks does the exception pass through on its way to `main`, and which of them still run?
- beyond-notes: no
- source: coursework.html#w3d2-cfu

### 2.6-04
- id: 2.6-04
- type: order-lines
- difficulty: 2
- prompt: Put the lines of `addToBasket` in order. Text that is not a number gets the "Not a number" reply, and a number that is zero or less gets the "Rejected" reply. Remember that `NumberFormatException` is a subclass of `IllegalArgumentException`.
- code:
  ```java
  } catch (IllegalArgumentException e) {
  return "Added " + quantity + " x " + sku;
  }
  static String addToBasket(String sku, String quantityText) {
  return "Not a number: " + quantityText;
  if (quantity <= 0) throw new IllegalArgumentException("quantity must be at least 1");
  try {
  } catch (NumberFormatException e) {
  int quantity = Integer.parseInt(quantityText);
  return "Rejected: " + e.getMessage();
  }
  ```
- accepted-orders:
  - 4, 7, 9, 6, 2, 8, 5, 1, 10, 3, 11
- explanation: Catch blocks are checked from the top, so the more specific `NumberFormatException` must come before its parent `IllegalArgumentException`. The other way round, the second block could never be reached and the compiler rejects it. The parse has to sit inside `try` so its exception is caught, and the quantity check has to come before the success `return`, or it would be unreachable.
- hint: If the parent type's catch came first, what would be left for the child type's catch to do?
- beyond-notes: yes
- source: coursework.html#w3d2

### 2.6-05
- id: 2.6-05
- type: workplace-scenario
- difficulty: 1
- prompt: Forty customers were charged twice last week. A payment call timed out, the code caught the error without a word and tried again, and the first charge had in fact gone through. Barty's team has the list of orders. Gavin wants "a name" for Monday's post-mortem. You wrote part of the code involved, though not the empty `catch` itself.
- options:
  - A: Give Gavin the name of the colleague who wrote the empty `catch`, since that is the line that actually failed, and leave the rest to the post-mortem.
    - tier: poor
    - reputation: Security -1, Operations -1, Management +1
  - B: Tell Gavin now which part you wrote, suggest the post-mortem asks how a silent `catch` passed review, and help Barty's team refund the forty.
    - tier: best
    - reputation: Security +1, Operations +2, Management +1
  - C: Say nothing about names for now: fix the code, work through the refunds with Barty's team, and leave the question of blame for Monday.
    - tier: good
    - reputation: Security -1, Operations +1, Management -1
  - D: Own up straight away and offer to take all of the blame on your own, so that Monday's meeting can move on quickly to talking about the fix.
    - tier: good
    - reputation: Security +1, Operations 0, Management 0
- explanation: The double charges came from a `catch` that hid a failure, and a name will not stop the next one; asking how it got through review might. Saying early which part you wrote is what Sunniva and Gavin both value, and the forty refunds are the work that matters to customers and to Barty's team. Taking all the blame owns more than your part and teaches nobody anything; fixing quietly helps customers but leaves Gavin without the story he has to tell; naming a colleague gives him what he asked for and makes the next silent `catch` more likely to be hidden.
- beyond-notes: no
- source: standard Java

### 2.6-06
- id: 2.6-06
- type: spot-the-bug
- difficulty: 2
- prompt: Prices arrive from the old catalogue feed as `double` values in pounds, and this method turns a basket into whole pence. For a basket of £19.99 and £0.29 it returns 2026 instead of 2028. Find the faulty line and pick the fix.
- code:
  ```java
  static int totalPence(double[] prices) {
      int total = 0;
      for (double price : prices) {
          total += (int) (price * 100);
      }
      return total;
  }
  ```
- buggy-line: 4
- fix-options:
  - A: `total += (int) price * 100;`
  - B: `total += (int) (price * 100.0);`
  - C: `total += (int) (price * 10) * 10;`
  - D: `total += (int) Math.round(price * 100);`
- correct-fix: D
- explanation: A `double` stores binary fractions, so neither 19.99 nor 0.29 is held exactly: `19.99 * 100` comes out as 1998.9999999999998 and `0.29 * 100` as 28.999999999999996. The `(int)` cast drops the decimals instead of rounding, which loses a penny on each item. `Math.round` rounds to the nearest whole number first. Multiplying by `100.0` is the same calculation, and casting the price before multiplying, or multiplying by 10 first, throws pence away. The lasting fix is to keep money in `BigDecimal`, made from text, or in whole pence from the start.
- hint: Work out `0.29 * 100` the way a `double` does, then apply the cast.
- beyond-notes: yes
- source: coursework.html#w3d2

### 2.6-07
- id: 2.6-07
- type: spot-the-bug
- difficulty: 3
- prompt: The receipt for a £19.99 lamp with £4.99 delivery shows a total with dozens of decimal places. Find the faulty line and pick the fix.
- code:
  ```java
  static BigDecimal basketTotal() {
      BigDecimal lamp = new BigDecimal("19.99");
      BigDecimal delivery = new BigDecimal(4.99);
      return lamp.add(delivery);
  }
  ```
- buggy-line: 3
- fix-options:
  - A: `BigDecimal delivery = new BigDecimal(4.99).setScale(2);`
  - B: `BigDecimal delivery = new BigDecimal((float) 4.99);`
  - C: `BigDecimal delivery = new BigDecimal("4.99");`
  - D: `BigDecimal delivery = new BigDecimal(499 / 100);`
- correct-fix: C
- explanation: `new BigDecimal(4.99)` starts from the `double` 4.99, which is already a binary approximation, and copies that approximation exactly, all 49 decimal places of it. Built from the text "4.99", the value is exact. Adding `.setScale(2)` throws an `ArithmeticException`, because cutting the long value to two places needs a rounding mode; the `(float)` version starts from an even rougher value; `499 / 100` divides two `int` values first and gets 4. `BigDecimal.valueOf(4.99)` would also work, but making money from text is the safer habit.
- hint: When you pass a `double` to `new BigDecimal(...)`, what value does it actually receive?
- beyond-notes: no
- source: coursework.html#w3d2

### 2.6-08
- id: 2.6-08
- type: predict-output
- difficulty: 3
- prompt: What does this program print?
- code:
  ```java
  import java.math.BigDecimal;
  import java.math.RoundingMode;

  public class Main {
      public static void main(String[] args) {
          BigDecimal price = new BigDecimal("8.33");
          BigDecimal total = price.multiply(new BigDecimal("3"));
          BigDecimal discount = total.multiply(new BigDecimal("0.15"))
                  .setScale(2, RoundingMode.HALF_UP);
          System.out.println(total + " - " + discount + " = " + total.subtract(discount));

          BigDecimal a = new BigDecimal("2.0");
          BigDecimal b = new BigDecimal("2.00");
          System.out.println(a.equals(b) + " " + (a.compareTo(b) == 0));

          try {
              System.out.println(BigDecimal.ONE.divide(new BigDecimal("3")));
          } catch (ArithmeticException | NumberFormatException e) {
              System.out.println("cannot split exactly");
          }
          System.out.println(BigDecimal.ONE.divide(new BigDecimal("3"), 2, RoundingMode.HALF_UP));
          System.out.println(total.negate());
      }
  }
  ```
- expected:
  ```text
  24.99 - 3.75 = 21.24
  false true
  cannot split exactly
  0.33
  -24.99
  ```
- explanation: 8.33 × 3 is exactly 24.99, and 15% of it is 3.7485; cutting that to two places with `HALF_UP` gives 3.75. `equals` compares the number of decimal places as well as the value, so 2.0 and 2.00 are not equal, while `compareTo` returns 0 because the amounts are the same. One divided by three never ends, so `divide` without a scale throws `ArithmeticException`, which the multi-catch handles; with a scale and a rounding mode it gives 0.33. `negate()` turns the total into a refund amount.
- hint: Which of the two comparisons cares about how many decimal places each number was written with?
- beyond-notes: yes
- source: coursework.html#w3d2-cfu

## Performance Review 2.PR

Count: 8 challenges

### 2.PR-01
- id: 2.PR-01
- type: multiple-choice
- difficulty: 1
- prompt: Other classes must be able to read a gift card's balance, but never set it directly; only the card's own `spend()` method may change it. What is the usual way to arrange that?
- options:
  - A: Make `balancePence` public and `final`, so nobody can change it
  - B: Make `balancePence` private and add a public `getBalancePence()`
  - C: Make `balancePence` static, so all cards share one balance
  - D: Make `balancePence` protected, so only subclasses can set it
- correct: B
- explanation: A private field can only be changed by the class's own code, such as `spend()`, and a public getter lets everyone else read it. A `final` field could not be changed by `spend()` either. `static` would give every card the same balance. `protected` still lets subclasses, and every class in the same package, set the field directly.
- hint: Reading and writing need different rules. Which part of the class can allow one without the other?
- beyond-notes: no
- source: precourse.html#lesson-5

### 2.PR-02
- id: 2.PR-02
- type: fill-in-blank
- difficulty: 2
- prompt: A gift card is a `Product`, and it can also be sent by email like anything else that is `Emailable`. Fill in the blank in the class header.
- code:
  ```java
  interface Emailable {
      String emailAddress();
  }

  abstract class Product {
      abstract int shippingPence();
  }

  class GiftCard extends Product ___ Emailable {
      private final String email;

      GiftCard(String email) {
          this.email = email;
      }

      @Override
      int shippingPence() {
          return 0;
      }

      @Override
      public String emailAddress() {
          return email;
      }
  }
  ```
- accepted:
  - implements
- explanation: A class names its one superclass with `extends` and then any number of interfaces with `implements`, in that order. `GiftCard` must then supply the abstract method from `Product` and the method from `Emailable`; the second is `public` because interface methods are. Writing `extends Product, Emailable` would not compile, because a class can extend only one class.
- hint: A class `extends` its parent class. Which keyword signs it up to an interface?
- beyond-notes: no
- source: coursework.html#w3d1

### 2.PR-03
- id: 2.PR-03
- type: predict-output
- difficulty: 2
- prompt: What does this program print?
- code:
  ```java
  class Customer {
      String name;

      Customer(String name) {
          this.name = name;
      }

      @Override
      public String toString() {
          return name;
      }
  }

  class Order {
      Customer buyer;

      Order(Customer buyer) {
          this.buyer = buyer;
      }

      @Override
      public String toString() {
          return "Order for " + buyer;
      }
  }

  public class Main {
      public static void main(String[] args) {
          Customer c = new Customer("Priya");
          Order first = new Order(c);
          c.name = "Priya S.";
          c = new Customer("Tom");
          Order second = new Order(null);
          System.out.println(first);
          System.out.println(c);
          System.out.println(second);
      }
  }
  ```
- expected:
  ```text
  Order for Priya S.
  Tom
  Order for null
  ```
- explanation: `first` keeps a reference to the customer object, so renaming that object shows up in the order. Pointing the variable `c` at a new customer afterwards changes only the variable: the order still refers to the original object. Joining `null` to a string gives the text "null", so the second order prints without an error.
- hint: When `c` is reassigned, which object does `first` still refer to?
- beyond-notes: yes
- source: coursework.html#w2d1-advanced

### 2.PR-04
- id: 2.PR-04
- type: workplace-scenario
- difficulty: 1
- prompt: It is 4 p.m. on a Friday at Marrowby & Teale. The switch-over to TallyBird, the company's new payment provider, is ready. "Upstairs", the leadership team, has just rung Gavin, the VP of Digital Commerce, asking for it to go live before the weekend. Gavin had agreed earlier that a Friday go-live was a bad idea, and now he is wobbling. Barty, who runs the Depot, wants to wait until next Thursday evening, when his whole team is in. Sunniva, who heads security, still has one check to finish on how TallyBird's access keys are stored. Gavin asks what you would recommend before he decides.
- options:
  - A: Recommend waiting until Thursday, and leave it to Gavin to explain to upstairs why the go-live has moved, since it is his call to make.
    - tier: good
    - reputation: Security +1, Operations +1, Management -1
  - B: Recommend going live tonight only if the old provider stays ready to switch back to, Sunniva's check is finished first, and you are on call.
    - tier: good
    - reputation: Security 0, Operations -1, Management +1
  - C: Recommend giving upstairs what it asked for and going live tonight; anything that breaks over the weekend can be fixed first thing on Monday.
    - tier: poor
    - reputation: Security -1, Operations -2, Management +1
  - D: Recommend next Thursday, with Barty's team in and Sunniva's check done, and offer Gavin a short note for upstairs on why Thursday is safer.
    - tier: best
    - reputation: Security +1, Operations +2, Management +1
- explanation: This is advice, and Gavin makes the call. A new payment provider going live with half the team away and a security check unfinished puts the weekend's payments at risk, which is the case for Thursday. Giving Gavin the words for upstairs helps him hold the line he agreed to earlier. A Friday launch with a way back and someone on call reduces the risk without removing it, and leaving Gavin to explain the delay alone makes the right call harder for him to make.
- beyond-notes: no
- source: standard Java

### 2.PR-05
- id: 2.PR-05
- type: order-lines
- difficulty: 2
- prompt: Put the lines of `payAndReserve` in order. It charges the customer, then reserves the stock. If the stock is not there, it refunds the charge and reports the failure, with the original exception as its cause. On success it returns the receipt. `reserve` declares `throws OutOfStockException`.
- code:
  ```java
  refund(receipt);
  } catch (OutOfStockException e) {
  return receipt;
  static String payAndReserve(String orderId) throws CheckoutException {
  }
  reserve(orderId);
  throw new CheckoutException(orderId, e);
  String receipt = charge(orderId);
  try {
  }
  ```
- accepted-orders:
  - 4, 8, 9, 6, 2, 1, 7, 5, 3, 10
  - 4, 8, 9, 6, 3, 2, 1, 7, 5, 10
- explanation: The charge happens before `try`, so `receipt` is still in scope inside `catch`, where the refund needs it. In the `catch`, the refund must come before `throw`, because nothing after a `throw` can run. Passing `e` to `CheckoutException` keeps the original cause. `return receipt;` can go either after the whole `try`/`catch` or straight after `reserve` inside the `try`: both versions compile and behave the same, so both orders are accepted.
- hint: Which line has to happen before anything can be undone, and what does the `catch` block need from it?
- beyond-notes: no
- source: coursework.html#w3d2-advanced

### 2.PR-06
- id: 2.PR-06
- type: spot-the-bug
- difficulty: 3
- prompt: This Java 25 code does not compile. Find the faulty line and pick the fix.
- code:
  ```java
  abstract class Product {
      private final String name;

      protected Product(String name) {
          this.name = name;
      }

      String getName() {
          return name;
      }
  }

  class Lamp extends Product {
      private final int watts;

      Lamp(String name, int watts) {
          if (watts <= 0) {
              throw new IllegalArgumentException("watts must be positive");
          }
          super();
          this.watts = watts;
      }
  }
  ```
- buggy-line: 20
- fix-options:
  - A: `this(name);`
  - B: `super(name);`
  - C: `super(name, watts);`
  - D: `Product(name);`
- correct-fix: B
- explanation: The check before `super(...)` is valid Java 25: it uses only the parameter `watts`. The problem is line 20: `Product` has only a constructor that takes a name, so `super()` with no arguments matches nothing. Deleting the line would fail the same way, because Java would insert `super()` itself. `this(name)` looks for a one-argument `Lamp` constructor, `super(name, watts)` for a two-argument `Product` one, and neither exists; `Product(name)` is not how a constructor is called.
- hint: Which constructors does `Product` actually have?
- beyond-notes: yes
- source: coursework.html#w2d2-cfu

### 2.PR-07
- id: 2.PR-07
- type: spot-the-bug
- difficulty: 3
- prompt: A gift card with a balance of 25.00 is spent in full: `cardStatus(new BigDecimal("25.00"), new BigDecimal("25.00"))`. It returns "0.00 left" instead of "used up". Find the faulty line and pick the fix.
- code:
  ```java
  static String cardStatus(BigDecimal balance, BigDecimal spent) {
      BigDecimal remaining = balance.subtract(spent);
      if (remaining.equals(BigDecimal.ZERO)) {
          return "used up";
      }
      return remaining + " left";
  }
  ```
- buggy-line: 3
- fix-options:
  - A: `if (remaining == BigDecimal.ZERO) {`
  - B: `if (remaining.equals(new BigDecimal("0"))) {`
  - C: `if (remaining.compareTo(BigDecimal.ZERO) == 0) {`
  - D: `if (remaining.toString().equals("0")) {`
- correct-fix: C
- explanation: `25.00 - 25.00` is `0.00`, with two decimal places, while `BigDecimal.ZERO` is `0` with none, and `BigDecimal.equals` treats those as different. `compareTo` looks only at the amount, so it returns 0 for any zero. `==` compares references, not amounts, and comparing with `new BigDecimal("0")` or with the text "0" repeats the decimal-places problem in another form.
- hint: Print `remaining` and `BigDecimal.ZERO` side by side. Do they look the same?
- beyond-notes: no
- source: coursework.html#w3d2-exercises

### 2.PR-08
- id: 2.PR-08
- type: predict-output
- difficulty: 3
- prompt: What does this program print?
- code:
  ```java
  interface Shippable {
      int weightGrams();
  }

  enum ShippingMethod {
      POST(2000),
      VAN(30000);

      private final int maxGrams;

      ShippingMethod(int maxGrams) {
          this.maxGrams = maxGrams;
      }

      boolean canCarry(Shippable item) {
          return item.weightGrams() <= maxGrams;
      }
  }

  class TooHeavyException extends Exception {
      TooHeavyException(int grams) {
          super("too heavy at " + grams + "g");
      }
  }

  abstract class Product implements Shippable {
      private final String name;

      Product(String name) {
          this.name = name;
      }

      String getName() {
          return name;
      }
  }

  class Lamp extends Product {
      Lamp() {
          super("Lamp");
      }

      @Override
      public int weightGrams() {
          return 1500;
      }
  }

  class Rug extends Product {
      Rug() {
          super("Rug");
      }

      @Override
      public int weightGrams() {
          return 4000;
      }
  }

  class Sofa extends Product {
      Sofa() {
          super("Sofa");
      }

      @Override
      public int weightGrams() {
          return 45000;
      }
  }

  public class Main {
      static ShippingMethod pick(Shippable item) throws TooHeavyException {
          for (ShippingMethod m : ShippingMethod.values()) {
              if (m.canCarry(item)) {
                  return m;
              }
          }
          throw new TooHeavyException(item.weightGrams());
      }

      public static void main(String[] args) {
          Product[] order = { new Lamp(), new Rug(), new Sofa() };
          for (Product p : order) {
              try {
                  System.out.println(p.getName() + " -> " + pick(p));
              } catch (TooHeavyException e) {
                  System.out.println(p.getName() + " -> " + e.getMessage());
              }
          }
      }
  }
  ```
- expected:
  ```text
  Lamp -> POST
  Rug -> VAN
  Sofa -> too heavy at 45000g
  ```
- explanation: `pick` tries the shipping methods in declaration order and returns the first that can carry the item: the lamp fits the post, the rug only the van. `Product` implements `Shippable` without writing `weightGrams()`, which is fine because it is abstract; each concrete product supplies it. The sofa is too heavy for both, so `pick` throws the custom exception. The exception happens while the line is still being built, so nothing from the `try` is printed, and the `catch` prints the message instead.
- hint: For each product, walk through `ShippingMethod.values()` in order and stop at the first one that can carry it.
- beyond-notes: yes
- source: coursework.html#w3d1-exercises

## Problems found

None of these blocked a challenge; all counts and mixes follow `docs/syllabus.md`. They are syllabus gaps the author may want to check.

- **Lesson 2.1, `toString()`.** The concept summary teaches overriding `toString()`, but the course notes never override it or show the default `ClassName@hash` form, and the lesson has no "Beyond the notes" line. Challenges 2.1-03, 2.1-06 and 2.PR-03 depend on it and are flagged `beyond-notes: yes`.
- **Lesson 2.3, static hiding.** The notes say static members cannot be overridden; that a hidden static method is chosen by the declared type of the call is not in them and not flagged in the lesson. 2.3-05 is flagged `beyond-notes: yes`.
- **Lesson 2.4, the `instanceof` pattern.** The notes use `instanceof` with a cast only; the pattern form is shown alongside under D183 but not flagged. 2.4-06 uses it in code, and the explanations of 2.4-04 and 2.4-05 teach it; all three are flagged `beyond-notes: yes`.
- **Lesson 2.5, `values()`.** The notes never call an enum's `values()`, and the lesson has no "Beyond the notes" line. 2.5-07 and 2.PR-08 are flagged `beyond-notes: yes`.
- **Lesson 2.6, `Math.round` and `NumberFormatException`.** Neither appears in the course notes (nor does `BigDecimal.ONE`), and the lesson has no "Beyond the notes" line. 2.6-06 (`Math.round` as the fix), 2.6-04 and 2.6-08 (`NumberFormatException`, and `BigDecimal.ONE` in 2.6-08) are flagged `beyond-notes: yes`.
