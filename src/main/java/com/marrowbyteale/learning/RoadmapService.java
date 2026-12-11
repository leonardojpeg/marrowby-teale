package com.marrowbyteale.learning;

import com.marrowbyteale.content.Chapter;
import com.marrowbyteale.content.ChapterRepository;
import com.marrowbyteale.content.ContentStatus;
import com.marrowbyteale.content.Lesson;
import com.marrowbyteale.content.LessonRepository;
import com.marrowbyteale.learning.UnlockRules.LessonRef;
import com.marrowbyteale.learning.dto.RoadmapResponse;
import com.marrowbyteale.learning.dto.RoadmapResponse.ChapterEntry;
import com.marrowbyteale.learning.dto.RoadmapResponse.LessonEntry;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The player's roadmap (design §8.3 as an HTML list in the slice) and the lesson states the run service checks. */
@Service
public class RoadmapService {

    /** A published chapter with its published lessons, both in position order. */
    public record SyllabusChapter(Chapter chapter, List<Lesson> lessons) {
    }

    private final ChapterRepository chapters;
    private final LessonRepository lessons;
    private final LessonProgressRepository progress;
    private final RunRepository runs;

    public RoadmapService(ChapterRepository chapters, LessonRepository lessons, LessonProgressRepository progress,
            RunRepository runs) {
        this.chapters = chapters;
        this.lessons = lessons;
        this.progress = progress;
        this.runs = runs;
    }

    @Transactional(readOnly = true)
    public RoadmapResponse roadmap(long playerId) {
        List<SyllabusChapter> syllabus = publishedSyllabus();
        Map<Long, LessonState> states = states(playerId, syllabus);
        return new RoadmapResponse(syllabus.stream()
                .map(entry -> new ChapterEntry(entry.chapter().getId(), entry.chapter().getTitle(),
                        entry.chapter().getBuildingKey(), entry.lessons().stream()
                                .map(l -> new LessonEntry(l.getId(), l.getSlug(), l.getTitle(), l.getKind(),
                                        states.get(l.getId())))
                                .toList()))
                .toList());
    }

    /** Only published lessons of published, placed chapters reach players (Requirement 14.7). */
    public List<SyllabusChapter> publishedSyllabus() {
        Map<Long, SyllabusChapter> byChapter = new LinkedHashMap<>();
        for (Chapter chapter : chapters.findAllInOrder()) {
            if (chapter.getStatus() == ContentStatus.PUBLISHED && chapter.getPosition() != null) {
                byChapter.put(chapter.getId(), new SyllabusChapter(chapter, new ArrayList<>()));
            }
        }
        for (Lesson lesson : lessons.findAllInOrder()) {
            SyllabusChapter entry = byChapter.get(lesson.getChapter().getId());
            if (entry != null && lesson.getStatus() == ContentStatus.PUBLISHED && lesson.getPosition() != null) {
                entry.lessons().add(lesson);
            }
        }
        return List.copyOf(byChapter.values());
    }

    public Map<Long, LessonState> states(long playerId, List<SyllabusChapter> syllabus) {
        return states(syllabus, new HashSet<>(progress.findPassedLessonIds(playerId)),
                new HashSet<>(runs.findLessonIdsByPlayerIdAndStatus(playerId, RunStatus.IN_PROGRESS)));
    }

    public static Map<Long, LessonState> states(List<SyllabusChapter> syllabus, Set<Long> passed, Set<Long> open) {
        List<List<LessonRef>> refs = syllabus.stream()
                .map(entry -> entry.lessons().stream().map(l -> new LessonRef(l.getId(), l.getKind())).toList())
                .toList();
        return UnlockRules.states(refs, passed, open);
    }
}
