# Architecture in 60 seconds

Say this if an instructor asks "how is it built?". It takes about a minute at a calm pace.

## What to say

Marrowby & Teale is one Spring Boot application with one MySQL database. The code is split into packages by feature, like account, content, economy and alchemy. Inside each package the layers are the same. A controller only translates HTTP. A service holds the rules and the transaction. A repository reads and writes the database through JPA, and Flyway owns the schema.

Follow one player. They log in with POST /api/sessions. The login service checks the password against its BCrypt hash and returns a signed JWT. From then on the browser sends that token in the Authorization header. On every request, Spring Security checks the signature and the expiry, loads the user from the database and gives them their role. One rule table decides whether that role may call the route: 401 if we don't know who you are, 403 if your role may not.

Then the player presses Fuse. The browser posts to /api/me/enhancements. The enhancement service locks the player's profile, checks the materials, rolls with SecureRandom, spends the materials and saves the result, all in one transaction. Only after the 201 does the browser play the animation for the stored result.

*If the alchemy page is not in the build, end the last paragraph with: "That last step is designed and is the next thing I build; today you can see the roll in my prototype."*

## Whiteboard sketch

Draw the stack first, then number the requests beside it.

```text
  Browser  (Thymeleaf page + plain JS, token kept in sessionStorage)
     |
     |  Authorization: Bearer <JWT>
     v
  Spring Security   checks signature + expiry, loads user and role
     |              no or bad token -> 401    wrong role -> 403
     v
  Controller        HTTP in and out, request records checked with @Valid
     |
     v
  Service           @Transactional: rules, row locks, SecureRandom
     |
     v
  Repository        Spring Data JPA
     |
     v
  MySQL             schema written by Flyway, Hibernate only validates it


  One player, start to finish:

  1  POST /api/sessions              email + password   -> 201 { accessToken }
  2  GET  /api/me/inventory          Bearer             -> 200 items + wallet
  3  GET  /api/me/enhancement-quote  Bearer             -> 200 exact chance + cost
  4  POST /api/me/enhancements       Bearer             -> lock profile, check,
                                                           roll, spend, save
                                                        -> 201 { outcome }
  5  browser plays the animation for the outcome it was given
```

Packages to name if asked: `common`, `security`, `account`, `player`, `progression`, `content`, `learning`, `reward`, `economy`, `alchemy`, `admin`, and, if the gameplay pages landed, `leaderboard` and `web` (the page controllers).
