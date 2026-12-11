package com.marrowbyteale.content;

import com.marrowbyteale.content.dto.LessonRequest;
import com.marrowbyteale.content.dto.LessonResponse;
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

/** {@code /api/admin/lessons}: ADMIN only (SecurityConfig). */
@RestController
@RequestMapping("/api/admin/lessons")
public class AdminLessonController {

    private final LessonAdminService service;

    public AdminLessonController(LessonAdminService service) {
        this.service = service;
    }

    @GetMapping
    public List<LessonResponse> list(@RequestParam(required = false) @Positive Long chapterId) {
        return service.list(chapterId);
    }

    @PostMapping
    public ResponseEntity<LessonResponse> create(@Valid @RequestBody LessonRequest request) {
        LessonResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/admin/lessons/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    public LessonResponse get(@PathVariable @Positive long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public LessonResponse update(@PathVariable @Positive long id, @Valid @RequestBody LessonRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable @Positive long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
