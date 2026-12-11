package com.marrowbyteale.content;

import com.marrowbyteale.common.startup.StartupTask;
import com.marrowbyteale.economy.Material;
import com.marrowbyteale.economy.ShopOffer;
import com.marrowbyteale.economy.ShopOfferRepository;
import com.marrowbyteale.reward.DeskItem;
import com.marrowbyteale.reward.DeskItemRepository;
import com.marrowbyteale.reward.DeskSlot;
import com.marrowbyteale.reward.RewardRepository;
import com.marrowbyteale.reward.Title;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/**
 * Seeds the hand-written catalog (rewards and shop offers) into an empty database, in every profile (design §4.7).
 * Runs before the web server starts; a broken file stops the start.
 */
@Component
@Order(2)
public class SyllabusSeeder implements StartupTask {

    private static final Logger log = LoggerFactory.getLogger(SyllabusSeeder.class);
    private static final String CATALOG = "seed/catalog.json";

    private final ObjectMapper objectMapper;
    private final RewardRepository rewards;
    private final DeskItemRepository deskItems;
    private final ShopOfferRepository offers;

    public SyllabusSeeder(ObjectMapper objectMapper, RewardRepository rewards, DeskItemRepository deskItems,
            ShopOfferRepository offers) {
        this.objectMapper = objectMapper;
        this.rewards = rewards;
        this.deskItems = deskItems;
        this.offers = offers;
    }

    @Override
    public void run() {
        if (rewards.count() == 0) {
            seedCatalog(read(CATALOG, CatalogFile.class));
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

    private <T> T read(String path, Class<T> type) {
        try (InputStream in = new ClassPathResource(path).getInputStream()) {
            return objectMapper.readValue(in, type);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + path, e);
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
