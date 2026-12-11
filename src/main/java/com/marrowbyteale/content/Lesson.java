package com.marrowbyteale.content;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** A lesson in a chapter (design §4.5). The slug is unique across all chapters because concept pages use it. */
@Entity
@Table(name = "lessons")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Lesson {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chapter_id", nullable = false)
    private Chapter chapter;

    /** {@code null} once archived; an archived lesson keeps its slug. */
    private Integer position;

    @Column(nullable = false, length = 80)
    private String slug;

    @Column(nullable = false, length = 80)
    private String title;

    @Column(name = "concept_markdown", nullable = false, columnDefinition = "MEDIUMTEXT")
    private String conceptMarkdown;

    @Column(name = "meta_description", nullable = false, length = 160)
    private String metaDescription;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 24)
    private LessonKind kind;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 16)
    private ContentStatus status;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Lesson(Chapter chapter, Integer position, String slug, String title, String conceptMarkdown,
            String metaDescription, LessonKind kind, ContentStatus status, Instant now) {
        update(chapter, position, slug, title, conceptMarkdown, metaDescription, kind, status, now);
    }

    public void update(Chapter chapter, Integer position, String slug, String title, String conceptMarkdown,
            String metaDescription, LessonKind kind, ContentStatus status, Instant now) {
        this.chapter = chapter;
        this.position = status == ContentStatus.ARCHIVED ? null : position;
        this.slug = slug;
        this.title = title;
        this.conceptMarkdown = conceptMarkdown;
        this.metaDescription = metaDescription;
        this.kind = kind;
        this.status = status;
        this.updatedAt = now;
    }

    public void archive(Instant now) {
        status = ContentStatus.ARCHIVED;
        position = null;
        updatedAt = now;
    }
}
