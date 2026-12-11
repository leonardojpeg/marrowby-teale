package com.marrowbyteale.common;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.stereotype.Component;

/** The one source of "now" (design §3.3): game days are Madrid days, so streaks and daily limits roll over at local midnight. */
@Component
public class GameClock {

    public static final ZoneId GAME_ZONE = ZoneId.of("Europe/Madrid");

    private final Clock clock;

    public GameClock() {
        this(Clock.system(GAME_ZONE));
    }

    GameClock(Clock clock) {
        this.clock = clock;
    }

    public static GameClock fixed(Instant instant) {
        return new GameClock(Clock.fixed(instant, GAME_ZONE));
    }

    public Instant now() {
        return clock.instant();
    }

    public LocalDate today() {
        return LocalDate.now(clock.withZone(GAME_ZONE));
    }
}
