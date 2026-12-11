package com.marrowbyteale.common;

/** Randomness behind an interface (design §3.3), so game rules can be tested with a fixed sequence. */
public interface RandomSource {

    /** A uniformly distributed value in {@code [0, bound)}. */
    int nextInt(int bound);

    long nextLong();

    void nextBytes(byte[] bytes);
}
