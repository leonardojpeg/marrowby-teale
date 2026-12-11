package com.marrowbyteale.content;

import com.marrowbyteale.content.dto.ChallengeAdminView;
import com.marrowbyteale.content.dto.ChallengeRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** {@code /api/admin/challenges}: ADMIN only (SecurityConfig); the body's {@code type} picks the challenge type. */
@RestController
@RequestMapping("/api/admin/challenges")
public class AdminChallengeController {

    private final ChallengeAdminService service;

    public AdminChallengeController(ChallengeAdminService service) {
        this.service = service;
    }

    @GetMapping
    public List<ChallengeAdminView> list(@RequestParam(required = false) @Positive Long lessonId,
            @RequestParam(required = false) ChallengeType type) {
        return service.list(lessonId, type);
    }

    @PostMapping
    public ResponseEntity<ChallengeAdminView> create(@Valid @RequestBody ChallengeRequest request) {
        ChallengeAdminView created = service.create(request);
        return ResponseEntity.created(URI.create("/api/admin/challenges/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    public ChallengeAdminView get(@PathVariable @Positive long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public ChallengeAdminView update(@PathVariable @Positive long id, @Valid @RequestBody ChallengeRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable @Positive long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
