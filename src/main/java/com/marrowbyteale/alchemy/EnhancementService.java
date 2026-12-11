package com.marrowbyteale.alchemy;

import com.marrowbyteale.alchemy.dto.EnhancementHistoryEntry;
import com.marrowbyteale.alchemy.dto.EnhancementRequest;
import com.marrowbyteale.alchemy.dto.EnhancementResult;
import com.marrowbyteale.alchemy.dto.QuoteResponse;
import com.marrowbyteale.common.GameClock;
import com.marrowbyteale.common.PageResponse;
import com.marrowbyteale.common.SecureRandomSource;
import com.marrowbyteale.common.error.ConflictException;
import com.marrowbyteale.common.error.MarrowbyTealeException;
import com.marrowbyteale.common.error.NotFoundException;
import com.marrowbyteale.common.error.ProblemCode;
import com.marrowbyteale.economy.Material;
import com.marrowbyteale.economy.WalletService;
import com.marrowbyteale.player.PlayerProfile;
import com.marrowbyteale.player.PlayerProfileRepository;
import com.marrowbyteale.player.dto.WalletView;
import com.marrowbyteale.reward.GlowTier;
import com.marrowbyteale.reward.OwnedDeskItem;
import com.marrowbyteale.reward.OwnedDeskItemRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The enhancement of design §12.2. The outcome is decided here, with {@link SecureRandomSource}, inside the same
 * transaction that spends the materials and stores the attempt; the response leaves only after the commit, so the
 * roll the page then plays is a replay of a stored result that no reload or edited request can change (§13.2).
 */
@Service
public class EnhancementService {

    public static final int MAX_LEVEL = 15;
    /** Targets from +4 have a penalty on failure, so they always play the full roll (D132). */
    public static final int FIRST_FULL_ROLL_TARGET = 4;

    private final PlayerProfileRepository profiles;
    private final OwnedDeskItemRepository items;
    private final EnhancementAttemptRepository attempts;
    private final AlchemyProperties table;
    private final OddsCalculator odds;
    private final WalletService walletService;
    private final SecureRandomSource random;
    private final GameClock clock;

    public EnhancementService(PlayerProfileRepository profiles, OwnedDeskItemRepository items,
            EnhancementAttemptRepository attempts, AlchemyProperties table, OddsCalculator odds,
            WalletService walletService, SecureRandomSource random, GameClock clock) {
        this.profiles = profiles;
        this.items = items;
        this.attempts = attempts;
        this.table = table;
        this.odds = odds;
        this.walletService = walletService;
        this.random = random;
        this.clock = clock;
    }

    /** The same checks as an attempt, in the same order, without spending anything (§7.3 "Enhancement quote"). */
    @Transactional(readOnly = true)
    public QuoteResponse quote(long playerId, long ownedItemId, boolean luckyCommit, boolean rubberDuck) {
        PlayerProfile profile = unlockedProfile(profiles.findById(playerId).orElse(null));
        OwnedDeskItem item = items.findByIdAndOwnerIdAndDestroyedAtIsNull(ownedItemId, playerId)
                .orElseThrow(EnhancementService::noItem);
        int target = checkTarget(item, rubberDuck);
        AlchemyLevel row = table.forTarget(target);
        int chance = odds.chanceBasisPoints(target, profile.getFailstacks(), luckyCommit);
        int base = row.baseChanceBasisPoints();
        QuoteResponse.Breakdown breakdown = new QuoteResponse.Breakdown(base,
                (int) ((long) base * 5 * Math.min(profile.getFailstacks(), OddsCalculator.MAX_COUNTED_FAILSTACKS) / 100),
                luckyCommit ? base * 50 / 100 : 0);
        return new QuoteResponse(item.getId(), item.getDeskItem().getName(), item.getEnhancementLevel(), target, chance,
                breakdown, row.coffeeBeans(), row.failureBand(), profile.getFailstacks(),
                missing(profile, row.coffeeBeans(), luckyCommit, rubberDuck).isEmpty(),
                target >= FIRST_FULL_ROLL_TARGET);
    }

    /** Steps 1–10 of §12.2 in one transaction; any exception rolls back everything, spent materials included. */
    @Transactional
    public EnhancementResult enhance(long playerId, EnhancementRequest request) {
        PlayerProfile profile = unlockedProfile(profiles.findByIdForUpdate(playerId).orElse(null));
        OwnedDeskItem item = items.findByIdAndOwnerIdForUpdate(request.ownedItemId(), playerId)
                .orElseThrow(EnhancementService::noItem);
        boolean lucky = request.luckyCommit();
        boolean duck = request.rubberDuck();
        int target = checkTarget(item, duck);
        AlchemyLevel row = table.forTarget(target);
        List<String> missing = missing(profile, row.coffeeBeans(), lucky, duck);
        if (!missing.isEmpty()) {
            throw new MarrowbyTealeException(ProblemCode.INSUFFICIENT_MATERIALS,
                    "Not enough materials: " + String.join(", ", missing) + ".", List.of(),
                    Map.of("missing", missing));
        }
        int failstacksBefore = profile.getFailstacks();
        int chance = odds.chanceBasisPoints(target, failstacksBefore, lucky);
        if (chance != request.expectedChanceBasisPoints()) {
            throw new MarrowbyTealeException(ProblemCode.CHANCE_CHANGED,
                    "The chance is now " + chance + " basis points. Check it and fuse again.", List.of(),
                    Map.of("currentChanceBasisPoints", chance));
        }

        walletService.debitMaterial(profile, Material.COFFEE_BEAN, row.coffeeBeans());
        if (lucky) {
            walletService.debitMaterial(profile, Material.LUCKY_COMMIT, 1);
        }
        if (duck) {
            walletService.debitMaterial(profile, Material.RUBBER_DUCK, 1);
        }

        boolean success = random.nextInt(10_000) < chance;
        EnhancementOutcome outcome = success ? EnhancementOutcome.SUCCESS
                : EnhancementOutcome.failure(row.failureBand(), duck);
        int startLevel = item.getEnhancementLevel();
        Instant now = clock.now();
        apply(profile, item, outcome, target, now);
        EnhancementAttempt attempt = attempts.save(new EnhancementAttempt(profile, item, startLevel, row.coffeeBeans(),
                lucky, duck, failstacksBefore, chance, outcome, now));
        return result(attempt, profile);
    }

    @Transactional(readOnly = true)
    public PageResponse<EnhancementHistoryEntry> history(long playerId, int page, int size) {
        return PageResponse.of(attempts.findByPlayerIdOrderByCreatedAtDescIdDesc(playerId, PageRequest.of(page, size)),
                EnhancementHistoryEntry::of);
    }

    /** Re-shows a stored result after a reload (§13.2 step 4); the wallet is today's. */
    @Transactional(readOnly = true)
    public EnhancementResult attempt(long playerId, long attemptId) {
        EnhancementAttempt attempt = attempts.findByIdAndPlayerId(attemptId, playerId)
                .orElseThrow(() -> new NotFoundException("No such attempt."));
        PlayerProfile profile = profiles.findById(playerId).orElseThrow(() -> new NotFoundException("No profile."));
        return result(attempt, profile);
    }

    private static void apply(PlayerProfile profile, OwnedDeskItem item, EnhancementOutcome outcome, int target,
            Instant now) {
        switch (outcome) {
            case SUCCESS -> {
                item.reachLevel(target, now);
                profile.resetFailstacks();
                profile.recordEnhancement(target, item.getDeskItem().getName(), now);
            }
            case FAILED_RESET -> {
                item.resetLevel();
                profile.addFailstack();
            }
            case DESTROYED -> {
                item.destroy(now);
                profile.addFailstack();
            }
            case FAILED_KEPT, SAVED_BY_DUCK -> profile.addFailstack();
        }
    }

    private static EnhancementResult result(EnhancementAttempt attempt, PlayerProfile profile) {
        OwnedDeskItem item = attempt.getItem();
        EnhancementOutcome outcome = attempt.getOutcome();
        int before = attempt.getStartLevel();
        int after = outcome.levelAfter(before);
        boolean destroyed = outcome == EnhancementOutcome.DESTROYED;
        return new EnhancementResult(attempt.getId(),
                new EnhancementResult.Item(item == null ? null : item.getId(), attempt.getItemName(),
                        item == null ? null : item.getDeskItem().getSlot(), before, after, GlowTier.forLevel(before),
                        destroyed ? GlowTier.NONE : GlowTier.forLevel(after), destroyed),
                outcome, attempt.getChanceBasisPoints(),
                outcome == EnhancementOutcome.SUCCESS ? 0 : attempt.getFailstacksBefore() + 1,
                new EnhancementResult.MaterialsUsed(attempt.getCoffeeBeansUsed(), attempt.isLuckyCommitUsed(),
                        attempt.isRubberDuckUsed()),
                WalletView.of(profile.getWallet()),
                new EnhancementResult.Presentation(attempt.getTargetLevel() >= FIRST_FULL_ROLL_TARGET),
                false, List.of(), attempt.getCreatedAt());
    }

    private static PlayerProfile unlockedProfile(PlayerProfile profile) {
        if (profile == null) {
            throw new NotFoundException("No player profile.");
        }
        if (!profile.isAlchemyUnlocked()) {
            throw new MarrowbyTealeException(ProblemCode.ALCHEMY_LOCKED,
                    "Alchemy opens after your first passed lesson.");
        }
        return profile;
    }

    /** §12.2 steps 3 and 4: the target level, refusing +15 and a Rubber Duck where a failure costs nothing. */
    private static int checkTarget(OwnedDeskItem item, boolean rubberDuck) {
        if (item.getEnhancementLevel() >= MAX_LEVEL) {
            throw new ConflictException(ProblemCode.MAX_LEVEL, null, "+15 is the highest level.");
        }
        int target = item.getEnhancementLevel() + 1;
        if (rubberDuck && FailureBand.forTarget(target) == FailureBand.KEPT) {
            throw new MarrowbyTealeException(ProblemCode.DUCK_NOT_APPLICABLE,
                    "A failure toward +1 to +3 costs nothing, so the Rubber Duck would be wasted.");
        }
        return target;
    }

    private static List<String> missing(PlayerProfile profile, int coffeeBeans, boolean lucky, boolean duck) {
        List<String> missing = new ArrayList<>();
        int beans = WalletService.balance(profile, Material.COFFEE_BEAN);
        if (beans < coffeeBeans) {
            missing.add((coffeeBeans - beans) + " Coffee Bean" + (coffeeBeans - beans == 1 ? "" : "s"));
        }
        if (lucky && WalletService.balance(profile, Material.LUCKY_COMMIT) < 1) {
            missing.add("1 Lucky Commit");
        }
        if (duck && WalletService.balance(profile, Material.RUBBER_DUCK) < 1) {
            missing.add("1 Rubber Duck");
        }
        return missing;
    }

    private static NotFoundException noItem() {
        return new NotFoundException("No such item, or it was destroyed.");
    }
}
