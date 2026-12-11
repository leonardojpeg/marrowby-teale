package com.marrowbyteale.support;

import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * P1-01 probe for the "ollama" tag exclusion (design §24.2): it always fails, so a default
 * {@code ./mvnw verify} proves the tag is skipped and {@code -Pollama} proves it runs.
 */
@Tag("ollama")
class OllamaTagProbeIT {

    @Test
    void runsOnlyWithTheOllamaProfile() {
        fail("OllamaTagProbeIT ran: tests tagged ollama were selected");
    }
}
