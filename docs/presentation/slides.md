---
marp: true
theme: default
size: 16:9
paginate: true
title: Marrowby & Teale
author: Leonardo Cuevas
style: |
  section {
    background: #fbf7f0;
    color: #2b2420;
    font-family: "Segoe UI", "Helvetica Neue", Arial, sans-serif;
    font-size: 30px;
    padding: 56px 72px;
    line-height: 1.4;
  }
  h1, h2 {
    color: #1f6f6b;
    font-weight: 700;
  }
  h1 { font-size: 72px; margin-bottom: 0.2em; }
  h2 { font-size: 44px; margin-bottom: 0.5em; }
  strong { color: #b5482a; }
  ul, ol { margin-top: 0.2em; }
  li { margin: 0.3em 0; }
  a { color: #1f6f6b; }
  section::after { color: #8a7f76; font-size: 22px; }
  section figure { image-rendering: pixelated; }
  section.lead {
    background: #1f6f6b;
    color: #fbf7f0;
    justify-content: center;
    text-align: center;
  }
  section.lead h1, section.lead h2 { color: #fbf7f0; }
  section.lead strong { color: #ffd27a; }
  section.lead a { color: #ffd27a; }
  section.lead p { font-size: 40px; }
  section.demo h1 { font-size: 160px; letter-spacing: 0.08em; margin: 0; }
  section.demo p { font-size: 44px; }
  .small { font-size: 26px; color: #6b615a; }
---

<!-- _class: lead -->
<!-- _paginate: false -->

![bg left:38% contain](../../src/main/resources/static/images/portraits/ruth-pleased.png)

# Marrowby & Teale

Learn Java by fixing a shop's checkout

**Leonardo Cuevas**

<!--
Hi, I'm Leonardo Cuevas, and this is Marrowby & Teale: a game where you learn Java by fixing a shop's broken checkout. (about 10 s)
-->

---

## About me

- From **Venezuela**, living in **Spain** for 10 years
- Favourite programming language: **C**
- Plays Korean **grind-heavy MMORPGs**
- Summers: driving to the **Costa Brava** beaches

<!--
A bit about me. I'm from Venezuela and I've lived in Spain for ten years. My favourite language is C, because nothing is hidden from you. I love Korean MMORPGs, the grind-heavy kind where you play for weeks to make one item a bit stronger. Remember that, it comes back in a minute. And in summer you'll find me driving up to the Costa Brava beaches. (about 25 s)
-->

---

![bg right:28% contain](../../src/main/resources/static/images/portraits/gavin-worried.png)

## What it is, how it works

A free story game for learning Java

- You are the new hire at **Marrowby & Teale**, an online shop whose checkout keeps breaking
- Short lessons and challenges fix it, chapter by chapter
- Right answers earn **XP**, **levels** and **Story Points**
- Story Points buy **desk items** that you can enhance

<!--
Marrowby & Teale is a free story game for learning Java. You're the new hire at an online homeware shop whose checkout keeps breaking, and Gavin from management is very worried about it. Each lesson is a short set of challenges: put lines in order, find the bug, fill the blank. The server grades every answer. Right answers give you XP, levels and Story Points, and Story Points buy desk items: a mug, a keyboard, a plant. And those items can be enhanced. (about 30 s)
-->

---

![bg right:28% contain](../../prototypes/enhancement-roll/assets/items/kenney_mug.png)

## Why I chose it

- **Silkroad Online** and **Black Desert Online** kept me grinding for years
- Their hook: **alchemy**, enhancing an item +1 at a time, with real risk
- Learning to code needs that same pull
- So every desk item can be enhanced: **+1 up to +15**, and it can break

<!--
Why this project? Because of those MMORPGs. In Silkroad Online and Black Desert Online the thing that kept me playing was alchemy: you put an item in, press Fuse, and it either goes up one level or it fails, and at high levels it can be destroyed. That tension is what keeps people coming back. Learning to code needs that pull too. So the reward in Marrowby & Teale is an alchemy box for your desk items, from +1 to +15. (about 30 s)
-->

---

![bg right:28% contain](../../src/main/resources/static/images/portraits/sunniva-neutral.png)

## Technical challenge: a roll nobody can cheat

If the browser decided the roll, a player could reload or edit the page until they win.

1. The **server decides** the outcome first, with a secure random number
2. The **same database transaction** spends the materials and saves the result
3. Only then the **animation plays**, replaying the stored result

Reloading or editing the page cannot change a roll.

<!--
My biggest technical challenge was making that roll fair and impossible to cheat. A roll is a game of chance with real stakes, so it can't be decided in the browser: anyone could reload the page or edit the JavaScript until they win. So the order is reversed. The server decides the outcome first, using Java's SecureRandom. In the same database transaction it spends the materials and saves the result, so you can't get the roll without paying for it. Only then does the browser play the animation, and the animation just replays a result that's already stored. Reload, retry, edit the page: the roll stays the same. (about 40 s)
-->

---

![bg right:28% contain](../../src/main/resources/static/images/portraits/barty-worried.png)

## Big mistake: names I didn't check

- The company was first called **"Hollowell & Finch"**: almost the name of a real online store. I spotted it myself.
- The payment provider was **"PayPlume"**: a live website
- Renamed to **Marrowby & Teale** and **TallyBird** before the build started

**Lesson:** check names against the real world before building on them.

<!--
My biggest mistake was not checking names. The fictional company was first called Hollowell & Finch, and I found out myself that it was almost the name of a real online store. The payment provider in the story was PayPlume, and payplume.com is a live website. A public project can't borrow real businesses' names, so both had to go: they became Marrowby & Teale and TallyBird, before the build started. The lesson: before you build anything on a name, search for it in the real world. (about 30 s)
-->

---

<!-- _class: lead demo -->
<!-- _paginate: false -->

# DEMO

[github.com/leonardojpeg/marrowby-teale](https://github.com/leonardojpeg/marrowby-teale)

<!--
Let me show you. (Open the browser tab. Follow docs/presentation/demo-script.md.)
-->

---

<!-- _class: lead -->
<!-- _paginate: false -->

![bg left:38% contain](../../src/main/resources/static/images/portraits/ruth-pleased.png)

# Marrowby & Teale

**Leonardo Cuevas**

## Thank you

<!--
That's Marrowby & Teale. Thank you! (about 5 s)
-->
