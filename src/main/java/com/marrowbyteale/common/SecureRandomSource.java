package com.marrowbyteale.common;

import java.security.SecureRandom;
import org.springframework.stereotype.Component;

/** Production randomness: one {@link SecureRandom}, so rolls and keys cannot be predicted from earlier outputs. */
@Component
public class SecureRandomSource implements RandomSource {

    private final SecureRandom random = new SecureRandom();

    @Override
    public int nextInt(int bound) {
        return random.nextInt(bound);
    }

    @Override
    public long nextLong() {
        return random.nextLong();
    }

    @Override
    public void nextBytes(byte[] bytes) {
        random.nextBytes(bytes);
    }
}
