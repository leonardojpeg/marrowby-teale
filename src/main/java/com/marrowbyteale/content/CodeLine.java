package com.marrowbyteale.content;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * One line of an order-the-lines challenge. {@code lineKey} is 8 random characters set on save; the client orders
 * keys, never indexes, so the canonical order cannot be read from the request (design §9.3).
 */
@Embeddable
@Getter
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CodeLine {

    @Column(name = "line_key", nullable = false, length = 8)
    private String lineKey;

    @Column(nullable = false, length = 200)
    private String text;

    public CodeLine(String lineKey, String text) {
        this.lineKey = lineKey;
        this.text = text;
    }
}
