package com.marrowbyteale.learning;

import com.marrowbyteale.learning.RunService.StartedRun;
import com.marrowbyteale.learning.dto.AnswerRequest;
import com.marrowbyteale.learning.dto.AnswerResult;
import com.marrowbyteale.learning.dto.RoadmapResponse;
import com.marrowbyteale.learning.dto.RunResponse;
import com.marrowbyteale.learning.dto.StartRunRequest;
import com.marrowbyteale.security.MarrowbyTealePrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** The roadmap, runs and answers: PLAYER only (SecurityConfig), always for the caller's own runs. */
@RestController
public class RunController {

    private final RoadmapService roadmapService;
    private final RunService runService;
    private final AnswerService answerService;

    public RunController(RoadmapService roadmapService, RunService runService, AnswerService answerService) {
        this.roadmapService = roadmapService;
        this.runService = runService;
        this.answerService = answerService;
    }

    @GetMapping("/api/me/roadmap")
    public RoadmapResponse roadmap(@AuthenticationPrincipal MarrowbyTealePrincipal principal) {
        return roadmapService.roadmap(principal.userId());
    }

    /** 201 with {@code Location} for a new run, 200 when an unfinished run of the lesson is resumed. */
    @PostMapping("/api/me/runs")
    public ResponseEntity<RunResponse> start(@AuthenticationPrincipal MarrowbyTealePrincipal principal,
            @Valid @RequestBody StartRunRequest request) {
        StartedRun started = runService.start(principal.userId(), request.lessonId());
        if (!started.created()) {
            return ResponseEntity.ok(started.run());
        }
        return ResponseEntity.created(URI.create("/api/me/runs/" + started.run().id())).body(started.run());
    }

    @GetMapping("/api/me/runs/{runId}")
    public RunResponse run(@AuthenticationPrincipal MarrowbyTealePrincipal principal,
            @PathVariable @Positive long runId) {
        return runService.get(principal.userId(), runId);
    }

    @PostMapping("/api/me/runs/{runId}/answers")
    public AnswerResult answer(@AuthenticationPrincipal MarrowbyTealePrincipal principal,
            @PathVariable @Positive long runId, @Valid @RequestBody AnswerRequest request) {
        return answerService.submit(principal.userId(), runId, request);
    }
}
