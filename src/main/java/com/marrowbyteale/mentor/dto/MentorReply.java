package com.marrowbyteale.mentor.dto;

/** Ruth's reply as plain text; the page inserts it with {@code textContent} (design §17.2 "Output handling"). */
public record MentorReply(String reply) {
}
