# Use case diagram

The UML use case diagram of Marrowby & Teale, copied unchanged from [design §5](../../.kiro/specs/marrowby-teale/design.md#5-use-case-diagram) with its legend. Rendered: [SVG](rendered/use-case-diagram-1.svg), [PNG](rendered/use-case-diagram-1.png); [README](README.md) explains how the images are regenerated.

Legend: boxes marked «actor» are UML actors; rounded shapes inside the "Marrowby & Teale" boundary are use cases; a dotted arrow labelled «include» points from a use case to one it always includes; «extend» marks an optional extension; an arrow labelled «is a» is UML actor generalisation and goes from the more specific actor to the more general one (a Player is a Registered user, so a Player can do everything a Registered user and a Visitor can). Mermaid flowcharts have no hollow-triangle arrowhead, so the label carries the meaning. Mermaid has no native use case diagram type, so this flowchart uses UML's stereotypes to keep the UML meaning while rendering on GitHub.

```mermaid
flowchart LR
    visitor["«actor»<br/>Visitor"]
    user["«actor»<br/>Registered user"]
    player["«actor»<br/>Player"]
    admin["«actor»<br/>Admin"]
    scheduler["«actor»<br/>Scheduler (time)"]
    aimodel["«actor»<br/>AI model<br/>(Ollama or OpenAI)"]
    mail["«actor»<br/>Mail server"]

    subgraph marrowbyteale["Marrowby & Teale"]
        ucBrowse(["Browse landing page, blog,<br/>concept pages, public profiles"])
        ucSample(["Try the sample challenge"])
        ucRegister(["Register"])
        ucLogin(["Log in / log out / log out everywhere"])
        ucReset(["Reset password"])
        ucAccount(["Manage account:<br/>email, password, export, delete"])
        ucOnboard(["Complete onboarding"])
        ucRun(["Play a lesson run"])
        ucTestOut(["Test out of a chapter"])
        ucReview(["Do the daily review"])
        ucHint(["Reveal a hint"])
        ucMentor(["Ask the mentor"])
        ucReport(["Report a problem with a challenge"])
        ucStory(["Watch story beats"])
        ucShop(["Buy materials or desk items"])
        ucEnhance(["Enhance a desk item"])
        ucRoll(["Watch the enhancement roll"])
        ucDesk(["Equip desk items and title"])
        ucBoards(["View leaderboards and announcements"])
        ucSubmit(["Submit or revise a community challenge"])
        ucSolve(["Solve and vote on community challenges"])
        ucNotif(["Read notifications"])
        ucUsers(["Manage users, grant Story Points or materials"])
        ucContent(["Manage syllabus, story beats,<br/>milestones, rewards, shop"])
        ucPreview(["Preview a lesson"])
        ucModerate(["Review community submissions"])
        ucPrecheck(["AI pre-check a submission"])
        ucReports(["Resolve problem reports"])
        ucBlog(["Manage blog posts"])
        ucMetrics(["View metrics and audit log"])
        ucPresenter(["Choose next roll outcome<br/>(local demo only)"])
        ucWeekly(["Close the weekly leaderboard"])
        ucPurge(["Purge expired data"])
    end

    user -->|"«is a»"| visitor
    player -->|"«is a»"| user
    admin -->|"«is a»"| user

    visitor --- ucBrowse
    visitor --- ucSample
    visitor --- ucRegister
    visitor --- ucReset
    user --- ucLogin
    user --- ucAccount
    player --- ucOnboard
    player --- ucRun
    player --- ucTestOut
    player --- ucReview
    player --- ucMentor
    player --- ucReport
    player --- ucShop
    player --- ucEnhance
    player --- ucDesk
    player --- ucBoards
    player --- ucSubmit
    player --- ucSolve
    player --- ucNotif
    admin --- ucUsers
    admin --- ucContent
    admin --- ucPreview
    admin --- ucModerate
    admin --- ucReports
    admin --- ucBlog
    admin --- ucMetrics
    admin --- ucPresenter
    admin --- ucBoards
    scheduler --- ucWeekly
    scheduler --- ucPurge

    ucHint -.->|"«extend»"| ucRun
    ucStory -.->|"«extend»"| ucRun
    ucEnhance -.->|"«include»"| ucRoll
    ucTestOut -.->|"«include»"| ucRun
    ucSubmit -.->|"«include»"| ucPrecheck
    ucMentor --- aimodel
    ucPrecheck --- aimodel
    ucReset --- mail
```
