---
slug: java-compare-strings-equals-vs-double-equals
title: "How to Compare Strings in Java: Why == Fails and equals() Works"
metaDescription: "Why == gives false for two Java strings that look identical, why it sometimes gives true anyway, and how to compare text safely with equals()."
tags: [java, strings, beginners, java-25]
publishedAt: null
status: draft
---

A customer types the discount code `welcome` at the checkout. Your code tidies it up to `WELCOME`, compares it with the real code, and decides it is not valid. The customer pays full price, and support gets an email that starts "I'm not angry, but".

The code that did it looks perfectly reasonable:

```java
if (typed == "WELCOME") {
    applyDiscount();
}
```

This is one of the most searched Java questions there is, and the fix is one method call. Understanding *why* it happens is worth the extra two minutes, because the same idea comes back with every object you will ever compare.

## What `==` actually compares

A `String` in Java is an object, not a primitive like `int`. A `String` variable does not hold the text itself. It holds a reference: the address of a `String` object somewhere in memory.

On primitives, `==` compares values, so `3 == 3` is `true`. On objects, `==` compares references. It asks "are these two variables pointing at the very same object?" It does not look at the characters at all.

`equals()` asks the question you meant: "do these two strings contain the same characters, in the same order?"

Here is the discount check as a complete program:

```java
public class DiscountCheck {

    public static void main(String[] args) {
        String typed = "welcome".toUpperCase();   // the customer typed it in lower case

        System.out.println(typed);                    // WELCOME
        System.out.println(typed == "WELCOME");       // false
        System.out.println(typed.equals("WELCOME"));  // true
    }
}
```

`toUpperCase()` builds a brand new `String` object with the text `WELCOME`. The literal `"WELCOME"` is a different object that happens to hold the same text. Two objects, two addresses, so `==` says `false`. `equals()` compares the characters and says `true`.

## Why `==` sometimes works, which is worse

If `==` always failed on strings, everyone would notice on day one. The trouble is that it sometimes succeeds:

```java
String a = "WELCOME";
String b = "WELCOME";
System.out.println(a == b);   // true
```

Java keeps a single shared copy of each string literal, so `a` and `b` end up pointing at the same object. The same happens for text the compiler can work out on its own, such as `"WEL" + "COME"`. Your test uses literals, the test passes, and the bug waits patiently for production, where the text arrives from a form, a file or a database and is usually a fresh object.

A good rule: if you catch yourself writing `==` between two strings, stop and use `equals()`. There is no everyday case where `==` is the right question for text.

## Comparing strings safely

**Put the known value first.** If the variable might be `null`, calling a method on it throws a `NullPointerException`. Calling the method on the literal does not:

```java
String code = null;                           // nothing was typed
System.out.println("WELCOME".equals(code));   // false, no exception
System.out.println(code.equals("WELCOME"));   // throws NullPointerException
```

**When both sides could be `null`**, `java.util.Objects.equals(a, b)` handles it for you: it returns `true` if both are `null`, `false` if only one is, and otherwise calls `equals()`.

**When capitalisation should not matter**, use `equalsIgnoreCase()`. It saves you from calling `toUpperCase()` on both sides:

```java
System.out.println("welcome".equalsIgnoreCase("WELCOME"));   // true
```

**Do not "fix" it with `intern()`.** Calling `typed.intern()` would make the `==` check pass, the same way taping over a warning light makes the dashboard look calmer. It works until someone forgets it once.

## The same check in Java 25

In Java 25, a small program no longer needs a class or `public static void main(String[] args)`. A compact source file, a standard feature since Java 25 after several releases as a preview, can hold just a `void main()` method, and the `IO` class reads and prints lines. A `switch` on a `String` compares with `equals()` for you, and the arrow form never falls through to the next case:

```java
void main() {
    String code = IO.readln("Discount code: ").trim().toUpperCase(Locale.ROOT);

    int percent = switch (code) {
        case "WELCOME" -> 10;
        case "SPRING" -> 15;
        default -> 0;
    };

    IO.println("Discount: " + percent + "%");
}
```

Save it as `Discount.java` and run it with `java Discount.java`. Type ` welcome ` with stray spaces and you still get your 10%.

The classic form above is still everywhere in real code, so it is worth reading both fluently. Two details in the compact version. `IO.readln` returns `null` when the input ends, and `.trim()` on `null` throws a `NullPointerException`, so a real program checks for missing input before trimming, not just before the `switch`. (A `switch` on a `null` string throws too, unless it has a `case null ->` branch.) And `toUpperCase(Locale.ROOT)` keeps the result the same on every machine; without it, a Turkish-language system turns `spring` into `SPRİNG`. Compact source files import the core Java packages automatically, so `Locale` needs no import line.

## Where this goes next

The rule generalises. For any object, `==` asks "same object?" and `equals()` asks "same value?". Strings are just the first place most people meet it. Lists, dates, money amounts and your own classes all work the same way, and your own classes only answer the second question properly once you override `equals()` (and `hashCode()` with it).

In the Marrowby & Teale course, this is the bug behind a discount code that "works for marketing and never for customers". Ruth, the senior engineer who trains you, makes you explain it to Gerald, her rubber duck, before you are allowed to fix it. Gerald has heard this one before.

Read the free lesson notes on [working with text in Java](/learn/working-with-text), or [create a free account](/register) and practise it with spot-the-bug and predict-the-output challenges.
