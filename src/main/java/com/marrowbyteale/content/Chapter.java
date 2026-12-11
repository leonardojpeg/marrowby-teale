package com.marrowbyteale.content;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** A syllabus chapter, placed in one campus building (design §4.5). Lessons point at it; it holds no lesson list. */
@Entity
@Table(name = "chapters")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Chapter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** {@code null} once archived, so the unique index lets another chapter take the place. */
    private Integer position;

    @Column(nullable = false, length = 80)
    private String slug;

    @Column(nullable = false, length = 80)
    private String title;

    @Column(nullable = false, columnDefinition = "MEDIUMTEXT")
    private String summary;

    @Column(name = "building_key", nullable = false, length = 20)
    private String buildingKey;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 16)
    private ContentStatus status;

    public Chapter(Integer position, String slug, String title, String summary, String buildingKey,
            ContentStatus status) {
        update(position, slug, title, summary, buildingKey, status);
    }

    public void update(Integer position, String slug, String title, String summary, String buildingKey,
            ContentStatus status) {
        this.position = status == ContentStatus.ARCHIVED ? null : position;
        this.slug = slug;
        this.title = title;
        this.summary = summary;
        this.buildingKey = buildingKey;
        this.status = status;
    }

    public void archive() {
        status = ContentStatus.ARCHIVED;
        position = null;
    }
}
