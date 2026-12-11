package com.marrowbyteale.seedtool;

import com.marrowbyteale.common.error.MarrowbyTealeException;
import com.marrowbyteale.content.ContentStatus;
import com.marrowbyteale.content.ContentValidator;
import com.marrowbyteale.content.LessonKind;
import com.marrowbyteale.content.ScenarioTier;
import com.marrowbyteale.content.Topic;
import com.marrowbyteale.content.dto.ChallengeRequest;
import com.marrowbyteale.content.dto.ChapterRequest;
import com.marrowbyteale.content.dto.LessonRequest;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Converts the approved Markdown (docs/syllabus.md and docs/challenges/chapter-N.md) into the seed records of design
 * §4.8: chapters, lessons and challenges. Story beats, blog posts and the public text rule are Future Work in the
 * presentation slice. Every format error is collected as {@code file:line: message}; a run with errors produces no
 * output. Test scope only, so it never ships in the jar.
 */
public final class SeedConverter {

    public static final List<Integer> CHAPTERS = List.of(1, 2, 3);

    private static final Pattern CHAPTER_HEADING = Pattern.compile("^## Chapter (\\d+): (.+) \\((.+)\\)$");
    private static final Pattern LESSON_HEADING = Pattern.compile("^### (\\d+)\\.(\\d+) (.+)$");
    private static final Pattern REVIEW_HEADING = Pattern.compile("^### Chapter (\\d+) Performance Review$");
    private static final Pattern MIX = Pattern.compile("^- \\*\\*Challenge mix \\((\\d+)\\)\\.\\*\\* (.*)$");
    private static final Pattern MIX_ENTRY = Pattern.compile("\\b(MC|PO|SB|FB|OL|WS) (\\d+)");
    private static final Pattern SPREAD = Pattern.compile("^- \\*\\*Difficulty\\.\\*\\* (.*)$");
    private static final Pattern SPREAD_ENTRY = Pattern.compile("([123]): (\\d+)");
    private static final Pattern DECISION_REFERENCE = Pattern.compile("\\s*\\((?:D\\d+|Req \\d+)[^)]*\\)");
    private static final Pattern SECTION_LESSON = Pattern.compile("^## Lesson (\\d+)\\.(\\d+) \u2014 (.+)$");
    private static final Pattern SECTION_REVIEW = Pattern.compile("^## Performance Review (\\d+)\\.PR$");
    private static final Pattern COUNT = Pattern.compile("^Count: (\\d+) challenges$");
    private static final Pattern FIELD = Pattern.compile("^- ([a-z-]+):(?: (.*))?$");
    private static final Pattern LABELLED_ITEM = Pattern.compile("^ {2}- ([A-Z]): (.+)$");
    private static final Pattern PLAIN_ITEM = Pattern.compile("^ {2}- (.+)$");
    private static final Pattern NESTED_ITEM = Pattern.compile("^ {4}- ([a-z]+): (.+)$");
    private static final Pattern REPUTATION = Pattern.compile(
            "^Security ([+-]?\\d+), Operations ([+-]?\\d+), Management ([+-]?\\d+)$");

    private static final Map<String, String> BUILDINGS = Map.of(
            "the Annex", "annex", "the Depot", "depot", "Head Office", "head-office");

    private static final Map<String, Topic> TOPICS = Map.ofEntries(
            Map.entry("1.1", Topic.BASICS), Map.entry("1.2", Topic.CONTROL_FLOW), Map.entry("1.3", Topic.STRINGS),
            Map.entry("1.4", Topic.CONTROL_FLOW), Map.entry("1.5", Topic.ARRAYS), Map.entry("1.6", Topic.METHODS),
            Map.entry("2.1", Topic.OOP), Map.entry("2.2", Topic.OOP), Map.entry("2.3", Topic.INHERITANCE),
            Map.entry("2.4", Topic.INHERITANCE), Map.entry("2.5", Topic.INTERFACES), Map.entry("2.6", Topic.EXCEPTIONS),
            Map.entry("3.1", Topic.COLLECTIONS), Map.entry("3.2", Topic.COLLECTIONS), Map.entry("3.3", Topic.COLLECTIONS),
            Map.entry("3.4", Topic.LAMBDAS), Map.entry("3.5", Topic.STREAMS));


    private static final String[] HEADER = {
        "Format: structured Markdown, identical across all chapter files, for mechanical conversion to the final JSON shape (D85).",
        "One section per lesson, then one for the Performance Review, in syllabus order.",
        "Each challenge is a `###` block with fields in this order: `id`, `type`, `difficulty`, `prompt`, `code` (when used), the type's answer fields, `explanation`, `hint` (optional), `beyond-notes`, `source`.",
        "Types: multiple-choice, predict-output, spot-the-bug, fill-in-blank, order-lines, workplace-scenario.",
        "Fill-in-blank blank marker: `___`. Scenario options carry a `tier` (best | good | poor) and `reputation` deltas for Security, Operations and Management."
    };

    private final Path root;
    private final List<String> errors = new ArrayList<>();
    private final ContentValidator contentValidator = new ContentValidator();

    private SeedConverter(Path root) {
        this.root = root;
    }

    /** Converts every chapter; the map is empty when {@link Result#errors()} is not. */
    public static Result convert(Path repositoryRoot) {
        SeedConverter converter = new SeedConverter(repositoryRoot);
        Map<Integer, SeedChapter> chapters = converter.run();
        return new Result(converter.errors.isEmpty() ? chapters : Map.of(), List.copyOf(converter.errors));
    }

    public record Result(Map<Integer, SeedChapter> chapters, List<String> errors) {
    }

    public record SeedChapter(ChapterRequest chapter, List<SeedLesson> lessons) {
    }

    public record SeedLesson(LessonRequest lesson, List<SeedChallenge> challenges) {
    }

    public record SeedChallenge(String seedId, ChallengeRequest challenge) {
    }

    // ---------------------------------------------------------------- syllabus

    private record SyllabusLesson(String key, int position, String title, LessonKind kind, String concept, int line,
            Integer mixCount, Map<String, Integer> mix, Map<Integer, Integer> spread) {
    }

    private record SyllabusChapter(int number, String title, String building, String summary, int line,
            List<SyllabusLesson> lessons) {
    }

    private Map<Integer, SeedChapter> run() {
        String syllabusFile = "docs/syllabus.md";
        Map<Integer, SyllabusChapter> syllabus = parseSyllabus(syllabusFile, read(syllabusFile));
        Map<Integer, SeedChapter> result = new LinkedHashMap<>();
        for (int number : CHAPTERS) {
            SyllabusChapter chapter = syllabus.get(number);
            if (chapter == null) {
                errors.add(syllabusFile + ": chapter " + number + " is missing");
                continue;
            }
            String file = "docs/challenges/chapter-" + number + ".md";
            result.put(number, convertChapter(chapter, file, read(file)));
        }
        return result;
    }

    private List<String> read(String relative) {
        try {
            String text = Files.readString(root.resolve(relative), StandardCharsets.UTF_8);
            return List.of(text.replace("\r\n", "\n").split("\n", -1));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Map<Integer, SyllabusChapter> parseSyllabus(String file, List<String> lines) {
        Map<Integer, SyllabusChapter> chapters = new LinkedHashMap<>();
        SyllabusChapter chapter = null;
        int i = 0;
        while (i < lines.size()) {
            String line = lines.get(i);
            Matcher chapterHeading = CHAPTER_HEADING.matcher(line);
            if (chapterHeading.matches()) {
                int number = Integer.parseInt(chapterHeading.group(1));
                String building = BUILDINGS.get(chapterHeading.group(3));
                if (building == null) {
                    errors.add(file + ":" + (i + 1) + ": unknown building " + chapterHeading.group(3));
                }
                chapter = new SyllabusChapter(number, chapterHeading.group(2), building, null, i + 1, new ArrayList<>());
                chapters.put(number, chapter);
                i++;
                continue;
            }
            if (line.startsWith("## ")) {
                chapter = null;
            }
            if (chapter != null && line.startsWith("**Summary.** ")) {
                String summary = removeReferences(withoutStoryArc(line.substring("**Summary.** ".length())));
                chapter = new SyllabusChapter(chapter.number(), chapter.title(), chapter.building(), summary,
                        chapter.line(), chapter.lessons());
                chapters.put(chapter.number(), chapter);
            }
            Matcher lessonHeading = LESSON_HEADING.matcher(line);
            Matcher reviewHeading = REVIEW_HEADING.matcher(line);
            if (chapter != null && (lessonHeading.matches() || reviewHeading.matches())) {
                int end = i + 1;
                while (end < lines.size() && !lines.get(end).startsWith("#")) {
                    end++;
                }
                chapter.lessons().add(parseLesson(file, lines, i, end, chapter.number(), lessonHeading, reviewHeading));
                i = end;
                continue;
            }
            i++;
        }
        return chapters;
    }

    private SyllabusLesson parseLesson(String file, List<String> lines, int heading, int end, int chapterNumber,
            Matcher lessonHeading, Matcher reviewHeading) {
        String key;
        int position;
        String title;
        LessonKind kind;
        if (lessonHeading.matches()) {
            if (Integer.parseInt(lessonHeading.group(1)) != chapterNumber) {
                errors.add(file + ":" + (heading + 1) + ": lesson outside its chapter");
            }
            key = chapterNumber + "." + lessonHeading.group(2);
            position = Integer.parseInt(lessonHeading.group(2));
            title = lessonHeading.group(3);
            kind = LessonKind.REGULAR;
        } else {
            key = chapterNumber + ".PR";
            position = -1;
            title = "Chapter " + chapterNumber + " Performance Review";
            kind = LessonKind.PERFORMANCE_REVIEW;
        }
        String concept = null;
        Integer mixCount = null;
        Map<String, Integer> mix = new LinkedHashMap<>();
        Map<Integer, Integer> spread = new LinkedHashMap<>();
        for (int i = heading + 1; i < end; i++) {
            String line = lines.get(i);
            if (line.startsWith("- **Concept.** ")) {
                concept = removeReferences(concept(lines, i, end));
            }
            Matcher mixLine = MIX.matcher(line);
            if (mixLine.matches()) {
                mixCount = Integer.parseInt(mixLine.group(1));
                String firstSentence = mixLine.group(2).split("\\. ", 2)[0];
                Matcher entry = MIX_ENTRY.matcher(firstSentence);
                while (entry.find()) {
                    mix.put(entry.group(1), Integer.parseInt(entry.group(2)));
                }
            }
            Matcher spreadLine = SPREAD.matcher(line);
            if (spreadLine.matches()) {
                Matcher entry = SPREAD_ENTRY.matcher(spreadLine.group(1));
                while (entry.find()) {
                    spread.put(Integer.parseInt(entry.group(1)), Integer.parseInt(entry.group(2)));
                }
            }
        }
        if (concept == null) {
            errors.add(file + ":" + (heading + 1) + ": lesson " + key + " has no Concept bullet");
        }
        return new SyllabusLesson(key, position, title, kind, concept, heading + 1, mixCount, mix, spread);
    }

    /** The Concept bullet: its first line, then two-space continuation paragraphs, joined with a blank line. */
    private static String concept(List<String> lines, int start, int end) {
        List<String> paragraphs = new ArrayList<>();
        StringBuilder current = new StringBuilder(lines.get(start).substring("- **Concept.** ".length()).strip());
        for (int i = start + 1; i < end; i++) {
            String line = lines.get(i);
            if (line.startsWith("- ")) {
                break;
            }
            if (line.isBlank()) {
                if (!current.isEmpty()) {
                    paragraphs.add(current.toString());
                    current.setLength(0);
                }
            } else if (line.startsWith("  ")) {
                if (!current.isEmpty()) {
                    current.append(' ');
                }
                current.append(line.strip());
            } else {
                break;
            }
        }
        if (!current.isEmpty()) {
            paragraphs.add(current.toString());
        }
        return String.join("\n\n", paragraphs);
    }

    private static String withoutStoryArc(String summary) {
        int at = summary.lastIndexOf(" Story arc:");
        return at >= 0 ? summary.substring(0, at).strip() : summary.strip();
    }

    private static String removeReferences(String text) {
        return DECISION_REFERENCE.matcher(text).replaceAll("");
    }

    static String slug(String title) {
        return title.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
    }

    /** Concept without code marks, cut at the last word boundary before 157 characters plus an ellipsis. */
    static String metaDescription(String concept) {
        String plain = concept.replace("`", "").replaceAll("\\s+", " ").strip();
        if (plain.length() <= 160) {
            return plain;
        }
        String cut = plain.substring(0, 157);
        int space = cut.lastIndexOf(' ');
        return plain.substring(0, space).replaceAll("[\\s,;:]+$", "") + "\u2026";
    }

    // ---------------------------------------------------------------- challenges

    private SeedChapter convertChapter(SyllabusChapter chapter, String file, List<String> lines) {
        checkHeader(chapter.number(), file, lines);
        ChapterRequest chapterRequest = new ChapterRequest(chapter.title(), slug(chapter.title()), chapter.summary(),
                chapter.building(), chapter.number(), ContentStatus.PUBLISHED);
        try {
            contentValidator.validateChapter(chapterRequest);
        } catch (MarrowbyTealeException e) {
            errors.add("docs/syllabus.md:" + chapter.line() + ": " + e.errors());
        }
        Map<String, List<SeedChallenge>> bySection = parseSections(chapter, file, lines);
        List<SeedLesson> lessons = new ArrayList<>();
        int regularLessons = (int) chapter.lessons().stream().filter(l -> l.kind() == LessonKind.REGULAR).count();
        for (SyllabusLesson lesson : chapter.lessons()) {
            int position = lesson.kind() == LessonKind.REGULAR ? lesson.position() : regularLessons + 1;
            String metaDescription = lesson.concept() == null ? null : metaDescription(lesson.concept());
            if (metaDescription != null && metaDescription.length() < 50) {
                errors.add("docs/syllabus.md:" + lesson.line() + ": the concept is too short for a meta description");
            }
            LessonRequest lessonRequest = new LessonRequest(null, lesson.title(), slug(lesson.title()), lesson.concept(),
                    metaDescription, position, lesson.kind(), ContentStatus.PUBLISHED);
            List<SeedChallenge> challenges = bySection.getOrDefault(lesson.key(), List.of());
            if (!bySection.containsKey(lesson.key())) {
                errors.add(file + ": no section for lesson " + lesson.key());
            }
            crossCheck(lesson, challenges, file);
            lessons.add(new SeedLesson(lessonRequest, challenges));
        }
        for (String key : bySection.keySet()) {
            if (chapter.lessons().stream().noneMatch(l -> l.key().equals(key))) {
                errors.add(file + ": section " + key + " is not in the syllabus");
            }
        }
        return new SeedChapter(chapterRequest, lessons);
    }

    private void checkHeader(int chapter, String file, List<String> lines) {
        if (lines.isEmpty() || !lines.getFirst().equals("# Chapter " + chapter + " challenges")) {
            errors.add(file + ":1: expected the title \"# Chapter " + chapter + " challenges\"");
        }
        List<String> header = new ArrayList<>();
        for (int i = 1; i < lines.size() && !lines.get(i).startsWith("## "); i++) {
            if (!lines.get(i).isBlank()) {
                header.add(lines.get(i));
            }
        }
        if (!header.equals(List.of(HEADER))) {
            errors.add(file + ":2: the header lines differ from the format");
        }
    }

    private void crossCheck(SyllabusLesson lesson, List<SeedChallenge> challenges, String file) {
        String where = file + ": lesson " + lesson.key() + ": ";
        if (lesson.mixCount() == null || lesson.mixCount() != challenges.size()) {
            errors.add(where + challenges.size() + " challenges, syllabus mix says " + lesson.mixCount());
        }
        Map<String, Integer> types = new LinkedHashMap<>();
        Map<Integer, Integer> spread = new LinkedHashMap<>();
        for (SeedChallenge seed : challenges) {
            types.merge(abbreviation(seed.challenge()), 1, Integer::sum);
            spread.merge(seed.challenge().difficulty(), 1, Integer::sum);
        }
        if (!sameCounts(types, lesson.mix())) {
            errors.add(where + "types " + types + ", syllabus mix says " + lesson.mix());
        }
        if (!sameCounts(spread, lesson.spread())) {
            errors.add(where + "difficulties " + spread + ", syllabus says " + lesson.spread());
        }
    }

    private static <K> boolean sameCounts(Map<K, Integer> a, Map<K, Integer> b) {
        return new HashMap<>(a).equals(new HashMap<>(b));
    }

    private static String abbreviation(ChallengeRequest request) {
        return switch (request) {
            case ChallengeRequest.MultipleChoice r -> "MC";
            case ChallengeRequest.PredictOutput r -> "PO";
            case ChallengeRequest.SpotTheBug r -> "SB";
            case ChallengeRequest.FillInTheBlank r -> "FB";
            case ChallengeRequest.OrderLines r -> "OL";
            case ChallengeRequest.WorkplaceScenario r -> "WS";
        };
    }

    private Map<String, List<SeedChallenge>> parseSections(SyllabusChapter chapter, String file, List<String> lines) {
        Map<String, List<SeedChallenge>> sections = new LinkedHashMap<>();
        String key = null;
        Integer declaredCount = null;
        int sectionLine = 0;
        List<SeedChallenge> current = null;
        int i = 1;
        while (i < lines.size()) {
            String line = lines.get(i);
            if (line.equals("## Problems found")) {
                break;
            }
            Matcher lesson = SECTION_LESSON.matcher(line);
            Matcher review = SECTION_REVIEW.matcher(line);
            if (lesson.matches() || review.matches()) {
                closeSection(file, key, declaredCount, current, sectionLine);
                if (lesson.matches()) {
                    key = lesson.group(1) + "." + lesson.group(2);
                    String title = lesson.group(3);
                    String syllabusTitle = chapter.lessons().stream().filter(l -> l.key().equals(lesson.group(1) + "."
                            + lesson.group(2))).map(SyllabusLesson::title).findFirst().orElse(null);
                    if (!title.equals(syllabusTitle)) {
                        errors.add(file + ":" + (i + 1) + ": title differs from the syllabus: " + title);
                    }
                } else {
                    key = review.group(1) + ".PR";
                }
                if (Integer.parseInt(key.substring(0, key.indexOf('.'))) != chapter.number()) {
                    errors.add(file + ":" + (i + 1) + ": section of another chapter");
                }
                current = new ArrayList<>();
                sections.put(key, current);
                declaredCount = null;
                sectionLine = i + 1;
                i++;
                continue;
            }
            Matcher count = COUNT.matcher(line);
            if (count.matches() && current != null && current.isEmpty()) {
                declaredCount = Integer.parseInt(count.group(1));
                i++;
                continue;
            }
            if (line.startsWith("### ") && current != null) {
                int end = i + 1;
                while (end < lines.size() && !lines.get(end).startsWith("## ") && !lines.get(end).startsWith("### ")) {
                    end++;
                }
                SeedChallenge challenge = parseChallenge(file, lines, i, end, key, current.size() + 1);
                if (challenge != null) {
                    current.add(challenge);
                }
                i = end;
                continue;
            }
            if (!line.isBlank() && i > 0 && current != null) {
                errors.add(file + ":" + (i + 1) + ": unexpected line: " + line);
            } else if (line.startsWith("#") && !line.startsWith("# ")) {
                errors.add(file + ":" + (i + 1) + ": unexpected heading: " + line);
            }
            i++;
        }
        closeSection(file, key, declaredCount, current, sectionLine);
        return sections;
    }

    private void closeSection(String file, String key, Integer declaredCount, List<SeedChallenge> challenges,
            int line) {
        if (key == null) {
            return;
        }
        if (declaredCount == null) {
            errors.add(file + ":" + line + ": section " + key + " has no Count line");
        } else if (declaredCount != challenges.size()) {
            errors.add(file + ":" + line + ": Count says " + declaredCount + ", found " + challenges.size());
        }
    }

    /** One field of a challenge block: its inline value, its list items and its fenced code, with their lines. */
    private record Field(String name, String value, List<String> items, List<Integer> itemLines,
            List<String> fence, String fenceLanguage, int line) {
    }

    private SeedChallenge parseChallenge(String file, List<String> lines, int heading, int end, String sectionKey,
            int position) {
        String headingId = lines.get(heading).substring(4).strip();
        int errorsBefore = errors.size();
        List<Field> fields = parseFields(file, lines, heading + 1, end);
        Map<String, Field> byName = new LinkedHashMap<>();
        for (Field field : fields) {
            if (byName.put(field.name(), field) != null) {
                errors.add(file + ":" + field.line() + ": duplicate field " + field.name());
            }
        }
        String expectedId = sectionKey + "-" + String.format(Locale.ROOT, "%02d", position);
        String at = file + ":" + (heading + 1) + ": ";
        if (!headingId.equals(expectedId)) {
            errors.add(at + "expected id " + expectedId + ", found " + headingId);
        }
        Field id = byName.get("id");
        if (id == null || !headingId.equals(id.value())) {
            errors.add(at + "the id field must equal the heading");
        }
        Field typeField = byName.get("type");
        String type = typeField == null ? null : typeField.value();
        List<String> order = expectedOrder(type);
        if (order == null) {
            errors.add(at + "unknown type " + type);
            return null;
        }
        checkOrder(at, fields, order);
        if (errors.size() > errorsBefore) {
            return null;
        }
        try {
            ChallengeRequest request = build(at, type, byName, position, TOPICS.getOrDefault(sectionKey,
                    sectionKey.endsWith(".PR") ? Topic.OTHER : null));
            if (request == null) {
                return null;
            }
            contentValidator.validateChallenge(request);
            return new SeedChallenge(headingId, request);
        } catch (MarrowbyTealeException e) {
            errors.add(at + e.errors());
        } catch (RuntimeException e) {
            errors.add(at + e.getMessage());
        }
        return null;
    }

    private List<Field> parseFields(String file, List<String> lines, int start, int end) {
        List<Field> fields = new ArrayList<>();
        int i = start;
        while (i < end) {
            String line = lines.get(i);
            if (line.isBlank()) {
                i++;
                continue;
            }
            Matcher field = FIELD.matcher(line);
            if (!field.matches()) {
                errors.add(file + ":" + (i + 1) + ": expected a field, found: " + line);
                i++;
                continue;
            }
            int fieldLine = i + 1;
            List<String> items = new ArrayList<>();
            List<Integer> itemLines = new ArrayList<>();
            List<String> fence = null;
            String language = null;
            i++;
            while (i < end && !FIELD.matcher(lines.get(i)).matches()) {
                String body = lines.get(i);
                if (body.startsWith("  ```") && fence == null) {
                    language = body.substring(5).strip();
                    fence = new ArrayList<>();
                    i++;
                    while (i < end && !lines.get(i).equals("  ```")) {
                        String code = lines.get(i);
                        if (code.isEmpty()) {
                            fence.add("");
                        } else if (code.startsWith("  ")) {
                            fence.add(code.substring(2));
                        } else {
                            errors.add(file + ":" + (i + 1) + ": code line without the list indentation");
                        }
                        i++;
                    }
                    if (i >= end) {
                        errors.add(file + ":" + fieldLine + ": unclosed code fence");
                    }
                    i++;
                    continue;
                }
                if (body.isBlank()) {
                    i++;
                    continue;
                }
                if (body.startsWith("  ")) {
                    items.add(body);
                    itemLines.add(i + 1);
                } else {
                    errors.add(file + ":" + (i + 1) + ": unexpected line: " + body);
                }
                i++;
            }
            fields.add(new Field(field.group(1), field.group(2) == null ? null : field.group(2).strip(), items,
                    itemLines, fence, language, fieldLine));
        }
        return fields;
    }

    /** Field order per type (format.md §4); a leading "?" marks an optional field. */
    private static List<String> expectedOrder(String type) {
        if (type == null) {
            return null;
        }
        List<String> answer = switch (type) {
            case "multiple-choice" -> List.of("?code", "options", "correct");
            case "predict-output" -> List.of("code", "expected");
            case "fill-in-blank" -> List.of("code", "accepted");
            case "spot-the-bug" -> List.of("code", "buggy-line", "fix-options", "correct-fix");
            case "order-lines" -> List.of("code", "accepted-orders");
            case "workplace-scenario" -> List.of("?code", "options");
            default -> null;
        };
        if (answer == null) {
            return null;
        }
        List<String> order = new ArrayList<>(List.of("id", "type", "difficulty", "prompt"));
        order.addAll(answer);
        order.addAll(List.of("explanation", "?hint", "beyond-notes", "source"));
        return order;
    }

    private void checkOrder(String at, List<Field> fields, List<String> order) {
        int next = 0;
        for (Field field : fields) {
            while (next < order.size() && !order.get(next).replace("?", "").equals(field.name())) {
                if (!order.get(next).startsWith("?")) {
                    errors.add(at + "missing field " + order.get(next) + " before " + field.name());
                }
                next++;
            }
            if (next == order.size()) {
                errors.add(at + "unknown or misplaced field " + field.name());
                return;
            }
            next++;
        }
        for (; next < order.size(); next++) {
            if (!order.get(next).startsWith("?")) {
                errors.add(at + "missing field " + order.get(next));
            }
        }
    }

    private ChallengeRequest build(String at, String type, Map<String, Field> f, int position, Topic topic) {
        if (topic == null) {
            errors.add(at + "no topic for this lesson in the converter's table");
            return null;
        }
        int difficulty = Integer.parseInt(f.get("difficulty").value());
        String prompt = f.get("prompt").value();
        String explanation = f.get("explanation").value();
        String hint = f.containsKey("hint") ? f.get("hint").value() : null;
        Boolean beyondNotes = switch (f.get("beyond-notes").value()) {
            case "yes" -> Boolean.TRUE;
            case "no" -> Boolean.FALSE;
            default -> throw new IllegalArgumentException("beyond-notes must be yes or no");
        };
        String source = f.get("source").value();
        return switch (type) {
            case "multiple-choice" -> {
                Map<String, String> options = labelled(f.get("options"));
                String correct = f.get("correct").value();
                if (!options.containsKey(correct)) {
                    throw new IllegalArgumentException("correct names no option: " + correct);
                }
                String code = f.containsKey("code") ? code(f.get("code"), "java") : null;
                yield new ChallengeRequest.MultipleChoice(null, position, difficulty, topic, prompt, explanation, hint,
                        beyondNotes, source, code, options.entrySet().stream()
                        .map(e -> new ChallengeRequest.Option(e.getValue(), e.getKey().equals(correct))).toList());
            }
            case "predict-output" -> new ChallengeRequest.PredictOutput(null, position, difficulty, topic, prompt,
                    explanation, hint, beyondNotes, source, code(f.get("code"), "java"), code(f.get("expected"), "text"));
            case "fill-in-blank" -> {
                String code = code(f.get("code"), "java");
                if (code.split("___", -1).length != 2) {
                    throw new IllegalArgumentException("the code must contain ___ exactly once");
                }
                yield new ChallengeRequest.FillInTheBlank(null, position, difficulty, topic, prompt, explanation, hint,
                        beyondNotes, source, code.replace("___", "{{blank}}"), plain(f.get("accepted")));
            }
            case "spot-the-bug" -> {
                Map<String, String> fixes = labelled(f.get("fix-options"));
                String correct = f.get("correct-fix").value();
                if (!fixes.containsKey(correct)) {
                    throw new IllegalArgumentException("correct-fix names no fix option: " + correct);
                }
                yield new ChallengeRequest.SpotTheBug(null, position, difficulty, topic, prompt, explanation, hint,
                        beyondNotes, source, code(f.get("code"), "java"), Integer.parseInt(f.get("buggy-line").value()),
                        fixes.entrySet().stream()
                                .map(e -> new ChallengeRequest.Option(e.getValue(), e.getKey().equals(correct))).toList());
            }
            case "order-lines" -> orderLines(f, position, difficulty, topic, prompt, explanation, hint, beyondNotes,
                    source);
            case "workplace-scenario" -> new ChallengeRequest.WorkplaceScenario(null, position, difficulty, topic,
                    prompt, explanation, hint, beyondNotes, source, scenarioOptions(f.get("options")));
            default -> throw new IllegalArgumentException("unknown type " + type);
        };
    }

    private static ChallengeRequest.OrderLines orderLines(Map<String, Field> f, int position, int difficulty,
            Topic topic, String prompt, String explanation, String hint, Boolean beyondNotes, String source) {
        List<String> scrambled = List.of(code(f.get("code"), "java").split("\n", -1));
        List<int[]> orders = new ArrayList<>();
        for (String item : plain(f.get("accepted-orders"))) {
            int[] order = Arrays.stream(item.split(",")).map(String::strip).mapToInt(Integer::parseInt)
                    .toArray();
            if (order.length != scrambled.size()) {
                throw new IllegalArgumentException("an accepted order must list every line once: " + item);
            }
            orders.add(order);
        }
        if (orders.isEmpty()) {
            throw new IllegalArgumentException("accepted-orders is empty");
        }
        int[] canonical = orders.getFirst();
        List<String> lines = Arrays.stream(canonical).mapToObj(n -> scrambled.get(n - 1)).toList();
        List<String> alternatives = new ArrayList<>();
        for (int[] order : orders.subList(1, orders.size())) {
            List<String> indexes = new ArrayList<>();
            for (int scrambledNumber : order) {
                int index = -1;
                for (int j = 0; j < canonical.length; j++) {
                    if (canonical[j] == scrambledNumber) {
                        index = j;
                    }
                }
                if (index < 0) {
                    throw new IllegalArgumentException("line number " + scrambledNumber + " is not in the first order");
                }
                indexes.add(Integer.toString(index));
            }
            alternatives.add(String.join(",", indexes));
        }
        return new ChallengeRequest.OrderLines(null, position, difficulty, topic, prompt, explanation, hint,
                beyondNotes, source, lines, alternatives);
    }

    private static String code(Field field, String language) {
        if (field.fence() == null || !language.equals(field.fenceLanguage()) || !field.items().isEmpty()) {
            throw new IllegalArgumentException("field " + field.name() + " must be a ```" + language + " block");
        }
        return String.join("\n", field.fence());
    }

    private static Map<String, String> labelled(Field field) {
        Map<String, String> options = new LinkedHashMap<>();
        char expected = 'A';
        for (String item : field.items()) {
            Matcher m = LABELLED_ITEM.matcher(item);
            if (!m.matches() || m.group(1).charAt(0) != expected) {
                throw new IllegalArgumentException("expected option " + expected + " in " + field.name() + ": " + item);
            }
            options.put(m.group(1), m.group(2).strip());
            expected++;
        }
        return options;
    }

    private static List<String> plain(Field field) {
        List<String> values = new ArrayList<>();
        for (String item : field.items()) {
            Matcher m = PLAIN_ITEM.matcher(item);
            if (!m.matches()) {
                throw new IllegalArgumentException("expected a list item in " + field.name() + ": " + item);
            }
            values.add(m.group(1).strip());
        }
        return values;
    }

    private static List<ChallengeRequest.ScenarioOption> scenarioOptions(Field field) {
        List<ChallengeRequest.ScenarioOption> options = new ArrayList<>();
        char expected = 'A';
        int i = 0;
        List<String> items = field.items();
        while (i < items.size()) {
            Matcher option = LABELLED_ITEM.matcher(items.get(i));
            if (!option.matches() || option.group(1).charAt(0) != expected) {
                throw new IllegalArgumentException("expected scenario option " + expected + ": " + items.get(i));
            }
            Map<String, String> nested = nestedValues(items, i + 1);
            if (!nested.keySet().equals(Set.of("tier", "reputation"))) {
                throw new IllegalArgumentException("option " + expected + " needs tier and reputation");
            }
            ScenarioTier tier = ScenarioTier.valueOf(nested.get("tier").toUpperCase(Locale.ROOT));
            Matcher reputation = REPUTATION.matcher(nested.get("reputation"));
            if (!reputation.matches()) {
                throw new IllegalArgumentException("bad reputation line: " + nested.get("reputation"));
            }
            options.add(new ChallengeRequest.ScenarioOption(option.group(2).strip(), tier,
                    Integer.parseInt(reputation.group(1)), Integer.parseInt(reputation.group(2)),
                    Integer.parseInt(reputation.group(3))));
            i += 3;
            expected++;
        }
        return options;
    }

    /** Reads the two nested {@code - key: value} lines under a scenario option. */
    private static Map<String, String> nestedValues(List<String> items, int from) {
        Map<String, String> values = new LinkedHashMap<>();
        for (int i = from; i < Math.min(items.size(), from + 2); i++) {
            Matcher m = NESTED_ITEM.matcher(items.get(i));
            if (m.matches()) {
                values.put(m.group(1), m.group(2).strip());
            }
        }
        return values;
    }

}
