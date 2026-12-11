package com.marrowbyteale.mentor;

import com.marrowbyteale.mentor.dto.MentorMessageRequest;
import com.marrowbyteale.mentor.dto.MentorReply;
import com.marrowbyteale.security.MarrowbyTealePrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** The mentor: PLAYER only (SecurityConfig, {@code /api/me/**}), always for the caller's own runs and lessons. */
@RestController
public class MentorController {

    private final MentorService mentorService;

    public MentorController(MentorService mentorService) {
        this.mentorService = mentorService;
    }

    /** 200 {@code {reply}}, or 503 {@code AI_UNAVAILABLE} with Ruth's in-character line when no model answers. */
    @PostMapping("/api/me/mentor/conversations/{lessonId}/messages")
    public MentorReply message(@AuthenticationPrincipal MarrowbyTealePrincipal principal,
            @PathVariable @Positive long lessonId, @Valid @RequestBody MentorMessageRequest request) {
        return mentorService.reply(principal.userId(), lessonId, request);
    }
}
