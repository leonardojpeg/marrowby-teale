package com.marrowbyteale.seedtool;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import tools.jackson.core.util.DefaultIndenter;
import tools.jackson.core.util.DefaultPrettyPrinter;
import tools.jackson.databind.ObjectWriter;
import tools.jackson.databind.json.JsonMapper;

/**
 * The committed seed JSON must equal what the approved Markdown converts to (design §4.8). Regenerate with
 * {@code mvn test "-Dtest=SeedJsonUpToDateTest" "-Dseed.write=true"}; files are written only when every input
 * converted without an error.
 */
class SeedJsonUpToDateTest {

    private static final Path ROOT = Path.of("").toAbsolutePath();
    private static final Path OUTPUT = ROOT.resolve("src/main/resources/seed/syllabus");

    static ObjectWriter writer() {
        JsonMapper mapper = JsonMapper.builder()
                .changeDefaultPropertyInclusion(inclusion -> inclusion.withValueInclusion(JsonInclude.Include.NON_NULL))
                .build();
        DefaultIndenter indenter = new DefaultIndenter("  ", "\n");
        DefaultPrettyPrinter printer = new DefaultPrettyPrinter()
                .withObjectIndenter(indenter)
                .withArrayIndenter(indenter);
        return mapper.writer().with(printer);
    }

    static String fileName(int chapter) {
        return "chapter-" + chapter + ".json";
    }

    @Test
    void committedSeedMatchesTheMarkdown() throws IOException {
        SeedConverter.Result result = SeedConverter.convert(ROOT);
        assertThat(result.errors()).as("conversion errors").isEmpty();

        ObjectWriter writer = writer();
        boolean write = Boolean.getBoolean("seed.write");
        for (Map.Entry<Integer, SeedConverter.SeedChapter> chapter : result.chapters().entrySet()) {
            String json = writer.writeValueAsString(chapter.getValue()) + "\n";
            Path file = OUTPUT.resolve(fileName(chapter.getKey()));
            if (write) {
                Files.createDirectories(OUTPUT);
                Files.writeString(file, json, StandardCharsets.UTF_8);
            } else {
                assertThat(file).as(file + " (run with -Dseed.write=true to regenerate)").exists();
                String committed = Files.readString(file, StandardCharsets.UTF_8).replace("\r\n", "\n");
                assertThat(committed).as(file + " differs from the Markdown; run with -Dseed.write=true").isEqualTo(json);
            }
        }
        assertThat(result.chapters()).hasSize(SeedConverter.CHAPTERS.size());
    }

    @Test
    void slugsAndDescriptionsFollowTheRules() {
        assertThat(SeedConverter.slug("Hello, checkout")).isEqualTo("hello-checkout");
        assertThat(SeedConverter.slug("Chapter 1 Performance Review")).isEqualTo("chapter-1-performance-review");
        String longConcept = "word ".repeat(60).strip();
        String description = SeedConverter.metaDescription(longConcept);
        assertThat(description).endsWith("\u2026").hasSizeLessThanOrEqualTo(158);
        assertThat(SeedConverter.metaDescription("Uses `int` and `double` values.")).isEqualTo("Uses int and double values.");
    }
}
