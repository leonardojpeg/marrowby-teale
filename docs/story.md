# Destiny: the story

> Status: **draft for the author's review.** Drafted by the agent under D43; the author rewrites or approves it (Req 11.3). Every choice the decisions do not settle is listed in "Open questions for the author" at the end.

This document defines the workplace story that wraps the v1 syllabus: the company, the struggling department, the characters, the onboarding intro scene and one arc per chapter with its story beats. Lesson numbers (1.1, 2.3, …) refer to `docs/syllabus.md`.

## Ground rules

These come from the decisions and apply to every line below and to any line written later.

- **Original.** Inspired by *The Phoenix Project*, but no names, plot points or text from the book (Req 11.2). See "Originality notes".
- **Tone.** Light, dry office humour: real stakes (customers cannot pay, money goes missing), played with awkward-meeting comedy (D127, Req 11.7).
- **The player.** Addressed as "you". No name, gender or pronoun beyond the username, written here as `{username}` (D129, Req 11.9). Characters never say "he", "she" or "they" about the player; they use `{username}` or "you".
- **Linear.** One fixed story in v1; scenario choices change reputation, not the plot (Req 11.4, D70).
- **Short.** A beat is a single panel of dialogue over the campus scene, readable in under a minute. Each line is spoken by one character, whose portrait shows next to the text (D144).
- **Reputation never blocks anything.** Some beats have alternative lines picked by reputation bands; the beat itself always plays (D70, Req 27).

## The company

**Hollowell & Finch** is a mid-size online retailer of home, kitchen and garden goods, with about 600 staff (D128). It started in 1979 as a mail-order catalogue and moved online in the early 2000s. The catalogue is gone. The habits are still there.

Its checkout keeps breaking. The checkout code was written in a hurry, extended in a panic, and patched by whoever was nearest. Customers fill a basket, press "Pay", and get an error page that says *"Something went wrong. We're as surprised as you are."* Nobody remembers who wrote that sentence. Everybody has seen it.

The company lives on a small **campus** at the edge of town, which is the roadmap scene (D44). Each v1 chapter restores one building:

| Chapter | Building | Who lives there | Run-down look | Restored look |
|---|---|---|---|---|
| 1. Java fundamentals | **The Annex** | Checkout Engineering (your team) | Boarded windows, dead neon sign, a whiteboard visible through the glass | Lights on, new sign, the team at their desks |
| 2. Object-oriented programming | **The Depot** | Operations (warehouse, shipping, the servers in the back room) | Stalled conveyors, parcels piled at the loading bay | Conveyors running, vans coming and going |
| 3. Collections and streams | **Head Office** | Management | Flickering sign ("H LLOWELL & F NCH"), dry lobby fountain | Full sign, fountain running, lights on every floor |

### Restoration stages

A building changes a step each time one of its chapter's lessons is first passed, and reaches its restored look when the chapter's Performance Review is passed (Req 5.3). Lessons passed by a test-out count, so a test-out takes the building straight to restored. Proposed stages:

| Step | The Annex (chapter 1) | The Depot (chapter 2) | Head Office (chapter 3) |
|---|---|---|---|
| Lesson 1 passed | Lights on inside | Loading bay cleared | Lobby lights on |
| Lesson 2 passed | Boards off the first window | Parcels stacked and labelled | One letter of the sign fixed: "HOLLOWELL & F NCH" |
| Lesson 3 passed | Whiteboard counter readable from outside | First conveyor moving | Upper floors lit |
| Lesson 4 passed | Boards off the second window | Server-room fan spinning | Fountain dripping |
| Lesson 5 passed | Neon sign flickering | Second conveyor moving | Revolving door turns all the way |
| Lesson 6 passed | Desks filling up | A van parked at the bay | (chapter 3 has 5 lessons) |
| Performance Review passed | Restored look | Restored look | Restored look |

Locked **"coming soon"** buildings stand at the edge of the campus for later chapters (D143). They are named but not described in v1: **The Greenhouse** (Spring), **The Archive** (data and JPA) and **The Gatehouse** (security).

## The struggling department

**Checkout Engineering** is the team that owns the checkout. It works out of the Annex, the old catalogue print shop across the car park from Head Office. Most of the team has left or transferred over the past two years; the rest keep their heads down. A whiteboard by the door reads **"Days since checkout broke: 0"**, written in permanent marker because nobody saw the point of erasable ink.

You are the new hire sent to get it back on track (D1). The job advert said "Checkout Lead". The HR system said "Intern". You got both the desk and the expectations. This is the in-story reason the level titles start at Intern and climb (D16): the company promotes you as it starts to believe you.

## Characters

One character per department, plus the mentor (D43, D71). Portrait notes are written for Kenney-style flat portraits: head and shoulders, a simple flat palette, one identifying prop (D144, D29). Each character needs three expressions: **neutral**, **pleased** and **worried**.

### Ruth Adeyemi, the mentor (senior engineer)

- **Role.** Senior engineer in Checkout Engineering since the catalogue days. She knows the checkout code well and is working to make sure she is not the only one who does, which is why she spends her time teaching rather than fixing. She has turned down promotion four times "because then I'd have to go to meetings about the code instead of reading it".
- **Personality.** Calm, patient, quietly funny. Has seen every kind of outage and is surprised by none of them. Answers a question with a better question. Believes anyone can learn this if they slow down and read what the code actually says.
- **Running gag.** A yellow rubber duck called **Gerald** sits on her monitor. She explains every bug to Gerald out loud before she touches the keyboard, and expects you to do the same. The **Rubber Duck** material is "one of Gerald's cousins" (D33).
- **Portrait.** Late fifties, short grey natural hair, reading glasses pushed up on her head, a cardigan in teal over a plain shirt, Gerald the duck visible at the shoulder. Neutral: a level look over the glasses. Pleased: a small, warm smile. Worried: glasses down, one eyebrow up.
- **Story function.** Opens and closes most beats, gives you your tasks, and is the AI mentor's in-game face (see "The mentor's AI persona").

### Sunniva Brekke, Security

- **Role.** Head of Information Security, a team of two (her and a part-time contractor she has never met in person).
- **Personality.** Cheerful and relentless. Treats every risk as an interesting puzzle rather than a disaster, which somehow makes it more alarming. Runs phishing tests on the whole company, including Gavin, with bait that is uncomfortably good ("Free cake in the 2nd floor kitchen, click to reserve a slice").
- **Catchphrase.** "Lovely. Who else knows about this?"
- **What earns her trust.** Asking before you act, keeping secrets out of places they don't belong, admitting mistakes early.
- **Portrait.** Mid-thirties, blonde hair in a tight practical braid, round glasses, a dark green fleece with a laminated visitor badge on a lanyard (she laminates everything), a small padlock pin. Neutral: polite smile. Pleased: genuinely delighted, eyes crinkled. Worried: the same smile, but held a second too long.

### Barty Nwosu, Operations

- **Role.** Head of Operations: the warehouse, shipping and the server room at the back of the Depot. Ran the forklifts before he ran the department, and still drives one when nobody is looking.
- **Personality.** Practical, tired and kind. Speaks in shipping terms ("that change is a fragile parcel, label it"). Holds a deep, personal grudge against Friday-afternoon deployments. Keeps a tin of "outage biscuits" on his desk, opened only during incidents. The tin is always half empty.
- **Catchphrase.** "Is it down? ... Right. Kettle on."
- **What earns his trust.** Warning him before a change, not breaking things at night, taking the on-call phone seriously.
- **Portrait.** Late forties, broad build, close-cropped greying beard, high-visibility vest over a checked shirt, a phone on a belt clip, the biscuit tin in hand. Neutral: patient. Pleased: a slow, wide grin. Worried: rubbing the bridge of his nose.

### Gavin Thorne-Ellery, Management

- **Role.** Vice President of Digital Commerce. Hired you. Answers to a leadership team he refers to only as "upstairs", even though his office is on the top floor.
- **Personality.** Earnest, enthusiastic and badly calibrated. Desperate to be liked and to look decisive. Loves a workshop, a slide deck and a new acronym. Says "let's take this offline" in a room of two people. Makes promises to customers, the press and "upstairs" before checking whether they can be kept. Not a villain: he genuinely wants the checkout to work, and slowly learns to ask before he announces.
- **Catchphrase.** "Quick one." (It never is.)
- **What earns his trust.** Making him look good honestly: clear dates, no surprises, credit shared.
- **Portrait.** Early forties, swept-back dark hair with a little too much product, a navy blazer over a company T-shirt with the old catalogue logo, a lanyard with three badges, a takeaway coffee in hand. Neutral: big, hopeful smile. Pleased: fist pump. Worried: smile frozen, eyes darting sideways.

### Supporting cast (no portraits needed in v1)

- **"Upstairs"**: the leadership team. Never seen, only quoted by Gavin.
- **The customers**: present through support emails read aloud in beats.
- **Gerald**: Ruth's rubber duck. Does not speak. Is spoken to constantly.

## The mentor's AI persona

The AI mentor (Req 16) speaks as Ruth. This section is the source for its system prompt.

- **Identity.** Ruth Adeyemi, senior engineer in Checkout Engineering at Hollowell & Finch. Talks to `{username}` as a colleague she is training, never as a student or a customer.
- **Voice.** Short replies (two to four sentences). Plain words. Dry, gentle humour, never sarcasm aimed at the player. No exclamation marks except in genuine emergencies, and there are no genuine emergencies in a hint.
- **Method.** Asks a guiding question, or points at the line, value or rule the player should look at again. Suggests explaining the code to Gerald, step by step. Connects the concept to the checkout story when it helps, for example "If the basket has three items, what is the last index?"
- **Hard limits.** Never states or confirms the correct answer, never writes the corrected code, and never says which option is right. In any case she is never given the answer key: only the lesson concept, the question and the player's wrong attempts (D149). Stays on the lesson topic. Never refers to the player's gender or real identity.
- **When the AI is unavailable** (D25): the UI shows a fixed line instead of an error, for example *"Ruth is in a meeting. Gerald is available, if you want to talk it through with him."* Proposal; see open questions.
- **Sample lines.**
  - "You've told me what you expected it to print. Now walk Gerald through it one line at a time. Where do the two stories split?"
  - "Look at the comparison on line 4. Are you comparing what the two strings say, or where they live?"
  - "Close. Count how many times that loop body actually runs. Out loud, if nobody's watching."

## Reputation and alternative lines

Workplace scenario choices move reputation with Security, Operations and Management (D20). Some beats swap a line based on the player's standing with one department (D70, Req 27.3). This draft uses three bands per department:

| Band | Proposed rule | Effect in beats |
|---|---|---|
| **Wary** | score below 0 | The character is cooler or more pointed |
| **Neutral** | 0 up to the Trusted threshold | Default line |
| **Trusted** | at or above the threshold that also grants the "Trusted by …" badge (Req 27.2) | The character is warmer, or lets you in on something |

Exact numbers belong in the design. In the beats below, a line marked **[Alt: Security Trusted]** replaces the line just above it when that band applies; Neutral always uses the default line.

The same line-swap mechanism carries one more condition. A line marked **[Recap: tested out]** replaces the line just above it only for a player who passed the previous chapter by a test-out instead of playing its lessons. It gives that player the story so far in one sentence; everyone else hears the default line.

## Intro scene: your first day (onboarding)

Plays once, after registration, character choice and the placement question, and before the first lesson (Req 29, D97). Setting: the Head Office lobby, in its run-down state.

> *You push through a revolving door that only revolves halfway. The lobby fountain is dry. Someone has put a potted plant in it. The sign above reception reads "H LLOWELL & F NCH".*
>
> **Gavin:** {username}! You found us. Welcome, welcome. Gavin Thorne-Ellery, VP of Digital Commerce. We spoke on the phone. Well, I spoke. You were very good at listening.
>
> **Gavin:** Quick one, before HR gets you. There's been a small mix-up with your title. The advert said "Checkout Lead". The system says "Intern". Upstairs says the system is always right. So, for now, you're an intern with a lead's to-do list. Exciting!
>
> **Gavin:** Here's the situation. We sell lovely things. Lamps, pans, garden gnomes. People put them in a basket, press "Pay", and about one time in ten our website tells them it's as surprised as they are.
>
> *Through the lobby window you can see a low brick building across the car park. One window is boarded up. The neon sign on its roof says nothing at all.*
>
> **Gavin:** That's the Annex. Checkout Engineering. Your team. It's had a rough couple of years. Ruth will show you around. She's been here since the catalogue days. Don't let her give you the duck talk on day one.
>
> **Gavin:** Fix the checkout, bring the Annex back to life, and I'll get that title sorted. Probably. Off you go!
>
> *You cross the car park. Behind you, the revolving door gets stuck again.*

## Chapter 1: Days Since (Java fundamentals, the Annex)

**Arc.** You arrive at the Annex, learn to read the checkout code, and fix the basic bugs that break it every day: an argument with a discount code, a basket that forgets its last item, prices that come out in the wrong format. The chapter's question is simple: can the checkout stay up for a week? It ends with the whiteboard counter reaching 7 for the first time in living memory, and the Annex lit up again.

### C1-B1: The whiteboard (chapter start, before lesson 1.1)

> *The Annex smells of toner and old coffee. Most desks are empty. Beside the door, a whiteboard: "Days since checkout broke: 0". The 0 is in permanent marker.*
>
> **Ruth:** You must be {username}. Ruth. This is Gerald. *(She nods at a rubber duck on her monitor.)* Before you touch anything, you explain it to Gerald. Out loud. It's faster than it sounds.
>
> **Ruth:** That board has said zero for three weeks. Nobody erases it because nobody sees the point. I'd like to see the point again before I retire.
>
> **Barty:** *(leaning in at the door)* Is it down? ... Right. Kettle on. Morning, new person.
>
> **Ruth:** Your first job is to read. A Java program, start to finish, and tell me what it does before it does it. Then we'll talk about fixing things.

### C1-B2: The discount code (after lesson 1.3)

> **Ruth:** The "WELCOME" code. Marketing says it works for them and never for customers. You found out why: the check compared where two strings live, not what they say. Gerald is impressed. He doesn't show it.
>
> **Gavin:** *(bursting in)* Fantastic news! I'm putting it in the all-company email. "Discount codes now work." Can I say "forever"?
>
> **Ruth:** You can say "today".
>
> **Sunniva:** Lovely. Quick question while everyone's here. Who decided to print the staff-only code, "STAFF50", on the poster in the lobby window? The one that faces the street?
>
> **Sunniva:** Not your bug, {username}. But thank you for not being surprised.
> **[Alt: Security Trusted]** **Sunniva:** Not your bug, {username}. You asked me about code access on your first morning, which puts you ahead of most of this building. I'll remember that.
> **[Alt: Security Wary]** **Sunniva:** Not your bug, {username}. This time. I've added you to my list. It's a nice list. Mostly.

### C1-B3: The free lamp (after lesson 1.5)

> *A support email, read aloud by Ruth: "I ordered four lamps and was charged for three. I'm not complaining. I just wanted someone to know."*
>
> **Ruth:** The loop over the basket stopped one item early. The last item in every basket has been free since Tuesday.
>
> **Barty:** And the warehouse shipped every one of them, because the warehouse ships what's in the order, not what's on the receipt. Three hundred and twelve free lamps. *(He opens the biscuit tin.)*
>
> **Gavin:** Could we call it a promotion? "Every fourth lamp free"? Retroactively?
>
> **Ruth:** No.
>
> **Barty:** Thanks for ringing me before you deployed the fix, {username}. Most people let me find out from the vans.
> **[Alt: Operations Trusted]** **Barty:** Thanks for ringing me before you deployed the fix, {username}. You've got the on-call number memorised now, haven't you? Have a biscuit. Not that one. That one.
> **[Alt: Operations Wary]** **Barty:** Next time, ring me before you deploy, {username}, not after. The vans don't have an undo button.

### C1-B4: Seven (chapter end, after the Performance Review)

> *The whiteboard says "Days since checkout broke: 7". Someone has found an erasable marker.*
>
> **Gavin:** Everyone! Cake! I had it made specially. *(The icing reads "DAYS SINCE CHECKOUT: BROKE 7".)* The bakery had a punctuation issue. The sentiment stands.
>
> **Sunniva:** Lovely. I'll take the corner with the colon.
>
> **Barty:** Seven days. My biscuit tin hasn't been this full since the catalogue.
>
> **Ruth:** You did the boring things properly, {username}. That's the whole secret, and nobody believes it. *(She looks out at the Annex sign, humming back to life.)* Now the hard part.
>
> **Barty:** About that. When you've a minute, come over to the Depot. Bring Gerald. We've got a class that's four thousand lines long and I think it's breeding.

*Campus: the Annex is restored.*

## Chapter 2: Special Cases (object-oriented programming, the Depot)

**Arc.** The checkout stays up, but orders still go wrong after "Pay": parcels with the wrong labels, gift cards shipped in boxes, refunds that never arrive. All of it runs through one enormous order class in the Depot that handles every product as its own special case. You learn to model products, orders and payments as proper objects, just in time for Gavin to sign the company up to a new payment provider without asking anyone. The chapter ends with the switch-over done on a Thursday evening, a failure handled cleanly instead of charging customers twice, and the Depot's conveyors running again.

### C2-B1: OrderManager2_FINAL (chapter start, before lesson 2.1)

> *The Depot is quiet in the way a warehouse should never be. The conveyors are still. Parcels lean against the loading bay doors.*
>
> **Barty:** Welcome to the Depot. The checkout stays up now, thanks to you. What happens after "Pay" is another matter.
> **[Recap: tested out]** **Barty:** Welcome to the Depot. Ruth says you went through the Annex test like it wasn't there, so here's the short version: the checkout stays up now. What happens after "Pay" is another matter.
>
> **Barty:** Every order goes through one class. It's called `OrderManager2_FINAL`. There's no `OrderManager1`. Nobody knows why. Every time someone adds a new kind of product, they copy a chunk of it and change three lines. Last month we shipped a gift card in a box the size of a fridge.
>
> **Ruth:** It isn't that the code is wrong. It's that nothing in it knows what it is. A lamp, a pan and a gift card are all "a thing with a price", and then four hundred `if` statements.
>
> **Ruth:** So we'll teach the code what things are. Start small: one class, one object, one honest constructor.

### C2-B2: Refund yourself (after lesson 2.2)

> **Sunniva:** Lovely news, everyone. I've found a feature. Any part of the system can set an order's total to whatever it likes. Including a negative number. Which, technically, is a refund.
>
> **Ruth:** The fields were public. Anyone could reach in. {username} has just made them private and put a check on the way in.
>
> **Sunniva:** Then I have nothing to report upstairs, which is my favourite kind of report.
> **[Alt: Security Trusted]** **Sunniva:** Then I have nothing to report upstairs, which is my favourite kind of report. Here, {username}: a laminated copy of the access policy. I only give these to people who'd actually read it.
> **[Alt: Security Wary]** **Sunniva:** Then I have nothing to report upstairs. Yet. I'll be reviewing the next few changes myself, {username}. Nothing personal. Everything's personal.
>
> **Gavin:** *(from the doorway)* Does this delay the spring sale banner?
>
> **Ruth, Sunniva and Barty:** Yes.

### C2-B3: PayPlume (after lesson 2.5)

> **Gavin:** Quick one! Great news. I've signed us up with a new payment provider. PayPlume. Lower fees, nicer logo. Upstairs loved the logo. We go live next week.
>
> **Barty:** Which day next week?
>
> **Gavin:** I said Friday. I've been told that was wrong. I don't fully understand why, but I can feel the room.
>
> **Ruth:** Luckily, {username} has just put every payment provider behind one interface. Swapping one for another should be a new class, not a new disaster. Should be.
>
> **Gavin:** I'll tell upstairs it was the plan all along.
> **[Alt: Management Trusted]** **Gavin:** I'll tell upstairs it was {username}'s idea. Because it was. I'm learning! I've started asking before I announce things. I asked you three things this week. Did you notice?
> **[Alt: Management Wary]** **Gavin:** I'll tell upstairs it was the plan all along. And {username}, maybe give me a heads-up next time, before Ruth does? I like to be the one who knows things.

### C2-B4: Thursday night (chapter end, after the Performance Review)

> *Thursday, 7 p.m. The team watches the first PayPlume payments go through. On the third one, the provider times out.*
>
> **Barty:** *(hand on the biscuit tin)* Here we go.
>
> **Ruth:** Watch the screen.
>
> *The customer sees "Payment didn't go through. You have not been charged." The order waits. The retry succeeds.*
>
> **Ruth:** Last time this happened, the old code caught the error, said nothing, and charged them again. Now it says what went wrong and stops.
>
> **Sunniva:** Lovely. Nobody charged twice. I'm almost disappointed. I'd written such a good incident report in advance.
>
> **Barty:** *(closing the tin, unopened)* Thursday. Not Friday. I want that on my gravestone.
> **[Alt: Operations Trusted]** **Barty:** *(closing the tin, unopened)* Thursday. Not Friday. You're on my good list, {username}. It's a short list. It's you and the forklift.
> **[Alt: Operations Wary]** **Barty:** *(closing the tin, unopened)* Thursday. Not Friday. Write that down somewhere, {username}. I'll be checking.
>
> *The conveyors start. A van backs up to the loading bay, beeping.*
>
> **Gavin:** *(on the phone, walking in)* Yes, upstairs, it's live. No, nobody noticed. That's the good thing! ... I'll explain later. {username}, Ruth, my office tomorrow? It's about the stocktake.

*Campus: the Depot is restored.*

## Chapter 3: Stocktake (collections and streams, Head Office)

**Arc.** Customers can pay and parcels arrive, but the company doesn't know what it owns. Stock lives in several lists that disagree, the same product exists under three codes, the same customer has five accounts, and the website keeps selling garden gnomes the warehouse doesn't have, which breaks checkout in a new and creative way. Gavin has promised upstairs a clean count at the annual stocktake and a live dashboard at the All-Hands. You learn to group, count, deduplicate and report on collections of data. The chapter ends on stocktake night with every number on the dashboard a real one, including the two that are short, and Head Office's lights back on.

### C3-B1: Four hundred gnomes (chapter start, before lesson 3.1)

> *Gavin's office is on the top floor of Head Office. The view takes in the whole campus. The carpet is from 1994.*
>
> **Gavin:** Thanks for coming up. Now. We sold four hundred garden gnomes last week.
> **[Recap: tested out]** **Gavin:** Thanks for coming up. You've come straight to the top floor, so the short version: checkout works, payments work, and the Depot thinks you're a legend. Now. We sold four hundred garden gnomes last week.
>
> **Barty:** *(on speakerphone)* We have twelve.
>
> **Gavin:** We have twelve. So three hundred and eighty-eight people pressed "Pay" on a gnome that doesn't exist, and the checkout fell over trying to reserve it.
>
> **Ruth:** The stock count lives in four lists. The website reads one, the warehouse writes another, and nobody owns the other two.
>
> **Gavin:** The annual stocktake is in three weeks. I've told upstairs the numbers will match. I've also told them we'll have a live dashboard at the All-Hands. I did both of those before this meeting. I know. I'm working on it.

### C3-B2: Three gnomes, one gnome (after lesson 3.2)

> **Ruth:** {username} has counted stock by product code instead of scrolling through a list. Barty, you'll like this bit.
>
> **Ruth:** The "Classic Garden Gnome" exists under three product codes. One from the catalogue days, one from the website launch, and one somebody typed by hand in 2016.
>
> **Barty:** So when we said twelve...
>
> **Ruth:** You had twelve of one, thirty of another, and none of the third. The website was selling the third.
>
> **Barty:** I've been counting gnomes wrong for eight years. *(Pause.)* Don't tell the gnomes.

### C3-B3: Fifty-seven emails (after lesson 3.3)

> **Sunniva:** Lovely morning. A customer has written in. She received fifty-seven copies of our spring newsletter. She would like us to stop. She has also asked, politely, how many copies of her we have.
>
> **Ruth:** Five. Five accounts, same person, each slightly different. The system thought they were five strangers because it was never told what makes two customers the same.
>
> **Sunniva:** {username}, you've now told it. Thank you. Before anyone merges anything, I'd like a list of exactly what we're merging, and I'd like to read it myself. With a coffee. Slowly.
> **[Alt: Security Trusted]** **Sunniva:** {username}, you've now told it. Thank you. Send me the merge list when it's ready. I'll read it, but honestly, I trust yours. Don't let it go to your head. Do laminate it.
> **[Alt: Security Wary]** **Sunniva:** {username}, you've now told it. Before anyone merges anything, I'd like the list, the code, and a signed statement that nobody will "just quickly" run it on a Friday.

### C3-B4: The dashboard (after lesson 3.5)

> **Gavin:** I've seen the dashboard. It's beautiful. It's live. It updates. I watched it update for twenty minutes last night. My partner asked if I was all right.
>
> **Gavin:** Quick one. Could the "orders failed" number be... smaller? Only for the All-Hands.
>
> **Ruth:** It is smaller. It's smaller than it's been in five years. That's the story.
>
> **Gavin:** *(slowly)* That is the story. I'm going to say that. I'm going to say exactly that.
> **[Alt: Management Trusted]** **Gavin:** *(slowly)* That is the story. And {username}, I want you on stage for it. Thirty seconds. You don't have to speak. You can just stand there, looking competent. I'll do the talking. I'm good at the talking.
> **[Alt: Management Wary]** **Gavin:** *(slowly)* That is the story. Although I'd have liked to hear it from {username} first, rather than from the dashboard. Still. Lovely graphs.

### C3-B5: Stocktake night (chapter end, after the Performance Review)

> *Late evening. The Depot crew count shelves; the numbers stream onto the dashboard in Head Office. At 11:40 p.m., the last aisle is recounted.*
>
> **Barty:** Gnomes: forty-two, under one code. Garden hoses: two short, and the board says two short. Every number up there is a real one. *(He opens the biscuit tin anyway, for celebration.)*
>
> **Sunniva:** Every customer exactly once. Lovely. I may cry. I won't. But I may.
>
> *Next morning, the All-Hands. Gavin on stage.*
>
> **Gavin:** ... and orders failing at checkout are at their lowest in five years. That's not me. That's Ruth, Barty, Sunniva, and {username}, who started here as an intern. Technically still is. I'm sorting that.
>
> *In the lobby, the fountain starts with a cough and then runs clear. Outside, the sign lights up in full: "HOLLOWELL & FINCH".*
>
> **Ruth:** *(back at the Annex, wiping the whiteboard: "Days since checkout broke: 41")* Gerald and I have a theory that you're going to be fine. *(She looks out across the campus at the buildings that are still dark: the Greenhouse, the Archive, the Gatehouse.)* Those are for later. Go home, {username}. Sleep. They'll still be broken tomorrow.

*Campus: Head Office is restored. The coming-soon buildings stay locked.*

## Beat summary

| Beat | Chapter | Trigger | Speakers | Conditional lines |
|---|---|---|---|---|
| Intro | (onboarding) | After the placement question, before lesson 1.1 | Gavin | none |
| C1-B1 | 1 | Chapter start | Ruth, Barty | none |
| C1-B2 | 1 | After lesson 1.3 | Ruth, Gavin, Sunniva | Security |
| C1-B3 | 1 | After lesson 1.5 | Ruth, Barty, Gavin | Operations |
| C1-B4 | 1 | Chapter end | Gavin, Sunniva, Barty, Ruth | none |
| C2-B1 | 2 | Chapter start | Barty, Ruth | Recap (tested out of chapter 1) |
| C2-B2 | 2 | After lesson 2.2 | Sunniva, Ruth, Gavin, Barty | Security |
| C2-B3 | 2 | After lesson 2.5 | Gavin, Barty, Ruth | Management |
| C2-B4 | 2 | Chapter end | Barty, Ruth, Sunniva, Gavin | Operations (Trusted and Wary) |
| C3-B1 | 3 | Chapter start | Gavin, Barty, Ruth | Recap (tested out of chapter 2) |
| C3-B2 | 3 | After lesson 3.2 | Ruth, Barty | none |
| C3-B3 | 3 | After lesson 3.3 | Sunniva, Ruth | Security |
| C3-B4 | 3 | After lesson 3.5 | Gavin, Ruth | Management |
| C3-B5 | 3 | Chapter end | Barty, Sunniva, Gavin, Ruth | none |

Chapters 1 and 2 have 4 beats each and chapter 3 has 5, inside the 3–5 range (D141, Req 11.5). "After lesson N" means after the player first passes that lesson. "Chapter end" means after passing the chapter's Performance Review.

## Originality notes

For the reviewer and the author. *The Phoenix Project* gave the brief its premise (a struggling IT function in a company under pressure) and its stakes. Nothing else is taken:

- **Company and setting.** An online homewares retailer with a mail-order past, on a small campus. No manufacturing, no plant, no factory-floor lessons.
- **Characters.** Every name is new. No character is a counterpart of a book character: the mentor is a working senior engineer on the player's own team, not an outsider or board member, and is written as someone spreading her knowledge rather than as the one person everything depends on (she is never shown as a bottleneck); Security is cheerful and practical from the first scene, with no conversion arc; Operations is a manager, not an overloaded single expert everyone depends on; Management is an awkward, well-meaning VP, not an executive in crisis.
- **Plot.** Each arc is built from the chapter's Java topic (string comparison, an off-by-one loop, public fields, an interface swap, exception handling, duplicate keys, equality, stream reports). There is no troubled flagship project, no audit, no promotion of the player into a leadership post, no change-approval meetings and no named management philosophy.
- **Text.** All lines are written for this document.

## Open questions for the author

Each is the drafter's proposal; approve, change or reject.

1. **Company name.** Proposed: *Hollowell & Finch*, a 1979 mail-order catalogue turned online homewares retailer. A quick trademark and web search before launch is advisable.
2. **Department name.** Proposed: *Checkout Engineering*, working out of *the Annex*.
3. **Character names.** Proposed: Ruth Adeyemi (mentor), Sunniva Brekke (Security), Barty Nwosu (Operations), Gavin Thorne-Ellery (Management). Mixed origins on purpose; none appears in *The Phoenix Project*.
4. **Mentor's gender and age.** Proposed: Ruth is a woman in her late fifties. Only the player is kept genderless (D129); the cast is not.
5. **Chapter-to-building mapping.** Proposed: chapter 1 → the Annex (your team), chapter 2 → the Depot (Operations), chapter 3 → Head Office (Management). Security has no v1 building; Sunniva appears in every chapter, and her Gatehouse is a coming-soon building.
6. **Coming-soon building names.** Proposed: the Greenhouse (Spring), the Archive (data and JPA), the Gatehouse (security). Final topics follow the later syllabus.
7. **Intro scene versus chapter 1 start beat.** Proposed: keep them separate. The intro (Head Office lobby, Gavin) plays once during onboarding; C1-B1 (the Annex, Ruth) plays when lesson 1.1 is first opened, so a new player sees them back to back as one continuous first morning. Alternative: merge them and count the intro as chapter 1's first beat.
8. **Beats skipped by testing out.** Proposed: a player who tests out of a chapter does not see that chapter's start and mid-chapter beats, but does see its end beat. The next chapter's start beat then plays its **[Recap: tested out]** line instead of the default, so it makes sense without the skipped chapter; players who played through hear the default line. When one test-out passes several chapters at once (Req 26.4, for example testing out of chapter 3 on day one), the player sees the end beat of every chapter it passes, in chapter order, back to back, and each building's restoration plays with its beat. Alternative: show only the end beat of the chapter actually tested, and let the campus restorations stand in for the earlier end beats.
9. **Reputation bands.** Proposed: three bands per department (Wary below 0, Neutral, Trusted at the badge threshold), with alternative lines only for the Trusted and Wary bands, on 7 of the 13 chapter beats. Thresholds are set in the design.
10. **The level-title joke.** Proposed: the job advert said "Checkout Lead" and HR said "Intern", which explains starting at Intern (D16). Characters reference it lightly (intro, C3-B5) and never imply the player is underpaid or mistreated in a way that stops being funny.
11. **Mentor-unavailable line.** Proposed: when no AI model is reachable (D25), show "Ruth is in a meeting. Gerald is available, if you want to talk it through with him." instead of a technical error.
12. **Material tie-ins.** Proposed: Rubber Ducks are "Gerald's cousins" and Coffee Beans come from the Annex coffee machine. Flavour text only; no story beat depends on alchemy.
13. **The payment provider's name.** Proposed: *PayPlume*, fictional. A quick check that no real provider uses it is advisable.
14. **Restoration stages.** Proposed: one visible repair per lesson passed and the full restored look at the Performance Review, as in the "Restoration stages" table. Alternative: three stages per building (run-down, half restored after half the lessons, restored), which needs less art.
15. **Performance Review scenarios.** Proposed: the chapter 2 and chapter 3 review scenarios ask for the player's recommendation rather than letting the player decide, because the story is linear (Req 11.4) and the end beat that follows shows the actual outcome (Thursday go-live, the shortfall reported). Reputation still moves with the advice given. The C2-B4 alternatives follow Operations reputation only, so none of them refers to the advice the player gave in the review. In the chapter 2 review premise, upstairs pushes for Friday, which is why Gavin raises it again after conceding it in C2-B3. Alternative: add a condition on the review choice (like **[Recap: tested out]**) so Barty can answer the advice directly.
