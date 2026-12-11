package com.marrowbyteale.common.error;

import java.util.Locale;
import org.springframework.http.HttpStatus;

/** The stable problem codes of design §23 that this slice uses; each fixes its HTTP status and title. */
public enum ProblemCode {
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "Invalid request"),
    TYPE_CHANGE_NOT_ALLOWED(HttpStatus.BAD_REQUEST, "Type cannot change"),
    ANSWER_SHAPE_MISMATCH(HttpStatus.BAD_REQUEST, "Answer does not fit the challenge"),
    DUCK_NOT_APPLICABLE(HttpStatus.BAD_REQUEST, "Rubber Duck not applicable"),
    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "Authentication required"),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Invalid credentials"),
    ACCOUNT_DISABLED(HttpStatus.UNAUTHORIZED, "Account disabled"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "Forbidden"),
    LESSON_LOCKED(HttpStatus.FORBIDDEN, "Lesson locked"),
    ALCHEMY_LOCKED(HttpStatus.FORBIDDEN, "Alchemy locked"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "Not found"),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "Method not allowed"),
    UNSUPPORTED_MEDIA_TYPE(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Unsupported media type"),
    USERNAME_TAKEN(HttpStatus.CONFLICT, "Username taken"),
    EMAIL_TAKEN(HttpStatus.CONFLICT, "Email taken"),
    SLUG_TAKEN(HttpStatus.CONFLICT, "Slug taken"),
    POSITION_TAKEN(HttpStatus.CONFLICT, "Position taken"),
    BUILDING_TAKEN(HttpStatus.CONFLICT, "Building taken"),
    CODE_TAKEN(HttpStatus.CONFLICT, "Code taken"),
    INSUFFICIENT_STORY_POINTS(HttpStatus.CONFLICT, "Not enough Story Points"),
    INSUFFICIENT_MATERIALS(HttpStatus.CONFLICT, "Not enough materials"),
    MAX_LEVEL(HttpStatus.CONFLICT, "Maximum level"),
    CHANCE_CHANGED(HttpStatus.CONFLICT, "Chance changed"),
    NOT_CURRENT_CHALLENGE(HttpStatus.CONFLICT, "Not the current challenge"),
    ALREADY_ANSWERED(HttpStatus.CONFLICT, "Already answered"),
    CHALLENGE_CHANGED(HttpStatus.CONFLICT, "Challenge changed"),
    CONFLICT(HttpStatus.CONFLICT, "Conflict"),
    AI_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "AI tutor unavailable"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Internal error");

    private final HttpStatus status;
    private final String title;

    ProblemCode(HttpStatus status, String title) {
        this.status = status;
        this.title = title;
    }

    public HttpStatus status() {
        return status;
    }

    public String title() {
        return title;
    }

    /** The problem {@code type} URI, for example {@code https://marrowby-teale.example/problems/email-taken}. */
    public String typeUri() {
        return "https://marrowby-teale.example/problems/" + name().toLowerCase(Locale.ROOT).replace('_', '-');
    }
}
