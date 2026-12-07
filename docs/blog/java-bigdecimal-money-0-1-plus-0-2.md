---
slug: java-bigdecimal-money-0-1-plus-0-2
title: "Why 0.1 + 0.2 Isn't 0.3 in Java: Handling Money with BigDecimal"
metaDescription: "Why Java's double prints 0.30000000000000004, why it breaks prices, and how BigDecimal keeps money exact: creating, rounding, comparing, dividing."
tags: [java, bigdecimal, floating-point, money, beginners]
publishedAt: null
status: draft
---

Put this in any `main` method and Java will tell you something your calculator never would:

```java
System.out.println(0.1 + 0.2);         // 0.30000000000000004
System.out.println(0.1 + 0.2 == 0.3);  // false
```

Java is not broken, and neither is your machine. Every language that uses standard 64-bit floating-point numbers stores the same slightly wrong result. It only becomes a problem when the numbers are prices, which is to say, as soon as somebody's money is involved.

## Why `double` gets it wrong

A `double` stores a number in binary, as a sum of halves, quarters, eighths and so on. Most decimal fractions cannot be written exactly that way. One tenth in binary is a repeating pattern that never ends, the same way one third in decimal is `0.333...` forever. The computer keeps the closest value it can fit in 64 bits and throws the rest away.

Usually the leftover error is too small to see, because Java prints the shortest decimal that identifies the stored value. Once you start adding such values up, the error can grow into something visible. Here is a lamp and its delivery charge:

```java
double lamp = 20.00;
double delivery = 4.99;
System.out.println(lamp + delivery);   // 24.990000000000002
```

And ten items at 10p each:

```java
double total = 0;
for (int i = 0; i < 10; i++) {
    total += 0.10;
}
System.out.println(total);             // 0.9999999999999999
```

Formatting the output to two decimals hides the symptom on screen. It does not fix the value underneath, which keeps drifting as you add, multiply and compare. A check such as `total == 1.0` quietly returns `false`.

## `BigDecimal` keeps decimals exact

`java.math.BigDecimal` stores a number as a whole number plus a scale (how many digits sit after the decimal point). `24.99` is stored as `2499` with a scale of 2. Nothing is approximated, so sums of prices come out exactly as they would on paper.

It is an object, not a primitive, so the arithmetic operators do not work on it. You call methods instead: `add`, `subtract`, `multiply`, `divide` and `negate`.

```java
import java.math.BigDecimal;
import java.math.RoundingMode;

BigDecimal price = new BigDecimal("24.99");
BigDecimal subtotal = price.multiply(BigDecimal.valueOf(3));
BigDecimal vat = subtotal.multiply(new BigDecimal("0.20"));

System.out.println(subtotal);                                // 74.97
System.out.println(vat);                                     // 14.9940
System.out.println(vat.setScale(2, RoundingMode.HALF_UP));   // 14.99
```

Multiplying keeps every digit, so the VAT comes out with four decimal places. `setScale(2, RoundingMode.HALF_UP)` rounds it to pennies the way most people learnt at school: 5 and above goes up.

## The four mistakes everyone makes once

**1. Creating it from a `double`.** `new BigDecimal(0.1)` faithfully copies the binary near-miss, all of it:

```java
System.out.println(new BigDecimal(0.1));     // 0.1000000000000000055511151231257827021181583404541015625
System.out.println(new BigDecimal("0.1"));   // 0.1
System.out.println(BigDecimal.valueOf(0.1)); // 0.1
```

Build amounts from a `String`. If a `double` is all you have, `BigDecimal.valueOf(d)` goes through the double's printed form and gives the value you expected.

**2. Comparing with `equals()`.** `BigDecimal.equals()` compares the scale as well as the value, so `2.0` and `2.00` are not equal. `compareTo()` compares the value only:

```java
BigDecimal two = new BigDecimal("2.0");
BigDecimal alsoTwo = new BigDecimal("2.00");
System.out.println(two.equals(alsoTwo));          // false
System.out.println(two.compareTo(alsoTwo) == 0);  // true
```

For "is this amount the same as that one?", use `compareTo(...) == 0`.

**3. Dividing without a rounding rule.** Split a £10.00 bill three ways and the exact answer never ends, so `BigDecimal` refuses to guess:

```java
BigDecimal bill = new BigDecimal("10.00");
BigDecimal people = BigDecimal.valueOf(3);

bill.divide(people);   // throws ArithmeticException
```

The message is "Non-terminating decimal expansion; no exact representable decimal result." Tell `divide` how many decimal places you want and how to round the last one:

```java
System.out.println(bill.divide(people, 2, RoundingMode.HALF_UP));   // 3.33
```

Then decide who pays the missing penny, because 3 × £3.33 is £9.99. `BigDecimal` is exact. It is not a diplomat.

**4. Throwing away the result.** Like `String`, a `BigDecimal` never changes. `add` returns a new object, and the original stays as it was:

```java
BigDecimal total = new BigDecimal("10.00");
total.add(new BigDecimal("5.00"));          // result thrown away
System.out.println(total);                  // 10.00
total = total.add(new BigDecimal("5.00"));
System.out.println(total);                  // 15.00
```

## What about storing pennies in a `long`?

That works too, and some systems do it: keep `2499` instead of `24.99` and only add the decimal point when printing. Whole numbers are exact in a `long`. The cost is that every division, percentage and currency with a different number of decimal places is now your problem to get right by hand. For most business code, `BigDecimal` is the clearer choice.

## A modern touch: a record for prices

Since Java 16, a `record` is a short way to write a small value class. It generates the constructor, the accessors, `equals()`, `hashCode()` and `toString()` for you. A compact constructor (a constructor without a parameter list) can check and tidy the value before it is stored:

```java
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

record Price(BigDecimal amount) {

    Price {
        Objects.requireNonNull(amount, "amount");
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("A price cannot be negative: " + amount);
        }
        amount = amount.setScale(2, RoundingMode.HALF_UP);
    }

    Price plus(Price other) {
        return new Price(amount.add(other.amount()));
    }
}
```

Fixing every amount to two decimals in the constructor has a pleasant side effect: the generated `equals()` now treats `new Price(new BigDecimal("2.0"))` and `new Price(new BigDecimal("2.00"))` as equal, because both are stored as `2.00`. `new Price(new BigDecimal("20.00")).plus(new Price(new BigDecimal("4.99")))` prints `Price[amount=24.99]`, without a stray 2 at the end.

## Where this goes next

In the Marrowby & Teale course, set at the online shop of the same name, the checkout used to charge £24.990000000000002 on a bad day, and this is the lesson where you stop it. It sits next to exceptions, because the money and the error handling usually break together: a payment fails, gets caught, gets ignored, and a customer is charged twice.

Read the free lesson notes on [exceptions and money in Java](/learn/exceptions-and-money), or [create a free account](/register) and hunt down `double` rounding bugs in spot-the-bug challenges.
