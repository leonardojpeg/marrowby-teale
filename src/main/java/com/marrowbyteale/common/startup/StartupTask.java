package com.marrowbyteale.common.startup;

/**
 * Work that must finish before the application serves requests (seeding, checks). Tasks run in {@code @Order}
 * order, each in its own transaction; an exception stops the start before the web server opens its port.
 */
public interface StartupTask {

    void run();
}
