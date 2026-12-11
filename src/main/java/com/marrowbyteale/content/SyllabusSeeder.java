package com.marrowbyteale.content;

import com.marrowbyteale.common.startup.StartupTask;
import com.marrowbyteale.content.dto.ChallengeRequest;
import com.marrowbyteale.content.dto.ChapterRequest;
import com.marrowbyteale.content.dto.LessonRequest;
import com.marrowbyteale.economy.Material;
import com.marrowbyteale.economy.ShopOffer;
import com.marrowbyteale.economy.ShopOfferRepository;
import com.marrowbyteale.reward.DeskItem;
import com.marrowbyteale.reward.DeskItemRepository;
import com.marrowbyteale.reward.DeskSlot;
import com.marrowbyteale.reward.RewardRepository;
import com.marrowbyteale.reward.Title;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

/**
 * Seeds an empty database in every profile (design §4.7): the hand-written catalog (rewards and shop offers) when no
 * reward exists, and the syllabus (chapters, lessons, challenges) when no chapter exists. Syllabus records go through
 * Bean Validation and the same admin services as an admin save, so seed content obeys every content rule. Runs before
 * the web server starts; any broken record stops the start, naming the file and the seed id.
 */
@Component
@Order(2)
public class SyllabusSeeder implements StartupTask {

    private static final Logger log = LoggerFactory.getLogger(SyllabusSeeder.class);
    private static final String CATALOG = "seed/catalog.json";
    private static final String SYLLABUS = "classpath:seed/syllabus/chapter-*.json";

    private final ObjectMapper objectMapper;
    private final Validator validator;
    private final RewardRepository rewards;
    private final DeskItemRepository deskItems;
    private final ShopOfferRepository offers;
    private final ChapterRepository chapters;
    private final ChapterAdminService chapterService;
    private final LessonAdminService lessonService;
    private final ChallengeAdminService challengeService;

    public SyllabusSeeder(ObjectMapper objectMapper, Validator validator, RewardRepository rewards,
            DeskItemRepository deskItems, ShopOfferRepository offers, ChapterRepository chapters,
            ChapterAdminService chapterService, LessonAdminService lessonService,
            ChallengeAdminService challengeService) {
        this.objectMapper = objectMapper;
        this.validator = validator;
        this.rewards = rewards;
        this.deskItems = deskItems;
        this.offers = offers;
        this.chapters = chapters;
        this.chapterService = chapterService;
        this.lessonService = lessonService;
        this.challengeService = challengeService;
    }

    @Override
    public void run() {
        if (rewards.count() == 0) {
            seedCatalog(read(new ClassPathResource(CATALOG), CatalogFile.class));
        }
        if (chapters.count() == 0) {
            seedSyllabus();
        }
    }

    private void seedCatalog(CatalogFile catalog) {
        for (DeskItemSeed item : catalog.deskItems()) {
            deskItems.save(new DeskItem(item.code(), item.name(), item.description(), item.slot(), item.spriteKey()));
        }
        for (TitleSeed title : catalog.titles()) {
            rewards.save(new Title(title.code(), title.name(), title.description()));
        }
        for (OfferSeed offer : catalog.shopOffers()) {
            DeskItem deskItem = offer.deskItemCode() == null ? null : deskItems.findByCode(offer.deskItemCode())
                    .orElseThrow(() -> new IllegalStateException(CATALOG + ": unknown desk item " + offer.deskItemCode()));
            offers.save(new ShopOffer(offer.material(), deskItem, offer.quantity(), offer.price(), true,
                    offer.position()));
        }
        log.info("Seeded the catalog: {} desk items, {} titles, {} shop offers", catalog.deskItems().size(),
                catalog.titles().size(), catalog.shopOffers().size());
    }

    private void seedSyllabus() {
        Resource[] files;
        try {
            files = new PathMatchingResourcePatternResolver().getResources(SYLLABUS);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot list " + SYLLABUS, e);
        }
        Arrays.sort(files, Comparator.comparing(Resource::getFilename));
        int lessonCount = 0;
        int challengeCount = 0;
        for (Resource file : files) {
            String name = file.getFilename();
            JsonNode root = read(file, JsonNode.class);
            ChapterRequest chapterRequest = convert(root.get("chapter"), ChapterRequest.class, name, "chapter");
            long chapterId = chapterService.create(chapterRequest).id();
            for (JsonNode lessonEntry : root.get("lessons")) {
                ObjectNode lessonNode = (ObjectNode) lessonEntry.get("lesson");
                lessonNode.put("chapterId", chapterId);
                LessonRequest lessonRequest = convert(lessonNode, LessonRequest.class, name,
                        lessonNode.get("slug").asString());
                long lessonId = lessonService.create(lessonRequest).id();
                lessonCount++;
                for (JsonNode challengeEntry : lessonEntry.get("challenges")) {
                    String seedId = challengeEntry.get("seedId").asString();
                    ObjectNode challengeNode = (ObjectNode) challengeEntry.get("challenge");
                    challengeNode.put("lessonId", lessonId);
                    ChallengeRequest request = convert(challengeNode, ChallengeRequest.class, name, seedId);
                    try {
                        challengeService.create(request);
                    } catch (RuntimeException e) {
                        throw new IllegalStateException(name + " " + seedId + ": " + e.getMessage(), e);
                    }
                    challengeCount++;
                }
            }
        }
        log.info("Seeded the syllabus: {} chapters, {} lessons, {} challenges", files.length, lessonCount,
                challengeCount);
    }

    private <T> T convert(JsonNode node, Class<T> type, String file, String seedId) {
        T value = objectMapper.treeToValue(node, type);
        Set<ConstraintViolation<T>> violations = validator.validate(value);
        if (!violations.isEmpty()) {
            String problems = violations.stream()
                    .map(v -> v.getPropertyPath() + " " + v.getMessage())
                    .sorted()
                    .collect(Collectors.joining("; "));
            throw new IllegalStateException(file + " " + seedId + ": " + problems);
        }
        return value;
    }

    private <T> T read(Resource resource, Class<T> type) {
        try (InputStream in = resource.getInputStream()) {
            return objectMapper.readValue(in, type);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + resource.getFilename(), e);
        }
    }

    record CatalogFile(List<DeskItemSeed> deskItems, List<TitleSeed> titles, List<OfferSeed> shopOffers) {
    }

    record DeskItemSeed(String code, String name, String description, DeskSlot slot, String spriteKey) {
    }

    record TitleSeed(String code, String name, String description) {
    }

    record OfferSeed(Material material, String deskItemCode, int quantity, long price, int position) {
    }
}
