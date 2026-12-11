package com.marrowbyteale.content;

import com.marrowbyteale.content.dto.ChapterRequest;
import com.marrowbyteale.content.dto.ChapterResponse;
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
import org.springframework.web.bind.annotation.RestController;

/** {@code /api/admin/chapters}: ADMIN only (SecurityConfig). */
@RestController
@RequestMapping("/api/admin/chapters")
public class AdminChapterController {

    private final ChapterAdminService service;

    public AdminChapterController(ChapterAdminService service) {
        this.service = service;
    }

    @GetMapping
    public List<ChapterResponse> list() {
        return service.list();
    }

    @PostMapping
    public ResponseEntity<ChapterResponse> create(@Valid @RequestBody ChapterRequest request) {
        ChapterResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/admin/chapters/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    public ChapterResponse get(@PathVariable @Positive long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public ChapterResponse update(@PathVariable @Positive long id, @Valid @RequestBody ChapterRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable @Positive long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
