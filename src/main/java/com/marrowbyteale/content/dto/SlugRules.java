package com.marrowbyteale.content.dto;

/** The slug pattern shared by chapters, lessons and (later) blog posts (design §7.3). */
final class SlugRules {

    static final String PATTERN = "^[a-z0-9]+(-[a-z0-9]+)*$";
    static final String MESSAGE = "Use lower-case letters and digits separated by single hyphens.";

    private SlugRules() {
    }
}
