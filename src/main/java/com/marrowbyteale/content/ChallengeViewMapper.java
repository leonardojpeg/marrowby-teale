package com.marrowbyteale.content;

import com.marrowbyteale.content.dto.ChallengeView;
import com.marrowbyteale.content.dto.ChallengeView.LineView;
import com.marrowbyteale.content.dto.ChallengeView.OptionView;
import com.marrowbyteale.learning.ShuffleService;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Component;

/**
 * The only way a challenge reaches a player (design §9.3, Requirement 6.8). Options, fix options and lines are
 * shown in the order {@link ShuffleService} derives from the view seed, and {@code optionId} is the position in that
 * order, so a stored index (authors often put the right option first) never leaves the server. The same seed maps a
 * displayed position back to the stored index when the answer arrives.
 */
@Component
public class ChallengeViewMapper {

    private final ShuffleService shuffle;

    public ChallengeViewMapper(ShuffleService shuffle) {
        this.shuffle = shuffle;
    }

    public ChallengeView toView(Challenge proxyOrEntity, long seed) {
        Challenge challenge = unproxy(proxyOrEntity);
        boolean hasHint = challenge.getHint() != null && !challenge.getHint().isBlank();
        long id = challenge.getId();
        return switch (challenge) {
            case MultipleChoiceChallenge mc -> view(challenge, hasHint, mc.getCode(), null, null,
                    shuffled(mc.getOptions(), seed, id, ShuffleService.OPTIONS, ChoiceOption::getText), null, null);
            case PredictOutputChallenge po -> view(challenge, hasHint, po.getCode(), null, null, null, null, null);
            case FillInTheBlankChallenge fb -> view(challenge, hasHint, null, fb.getCodeTemplate(), null, null, null,
                    null);
            case SpotTheBugChallenge sb -> view(challenge, hasHint, sb.getCode(), null, (int) sb.getCode().lines().count(),
                    null, shuffled(sb.getFixOptions(), seed, id, ShuffleService.FIX_OPTIONS, ChoiceOption::getText),
                    null);
            case OrderLinesChallenge ol -> view(challenge, hasHint, null, null, null, null, null, lines(ol, seed));
            case WorkplaceScenarioChallenge ws -> view(challenge, hasHint, null, null, null,
                    shuffled(ws.getOptions(), seed, id, ShuffleService.OPTIONS, ScenarioOption::getText), null, null);
            default -> throw new IllegalArgumentException("Unknown challenge type " + challenge.type());
        };
    }

    /** The stored index of the option (or scenario option) shown at {@code optionId}, or -1 if there is none. */
    public int storedOptionIndex(Challenge challenge, long seed, int optionId) {
        return stored(seed, challenge.getId(), ShuffleService.OPTIONS, optionCount(unproxy(challenge)), optionId);
    }

    public int storedFixIndex(SpotTheBugChallenge challenge, long seed, int fixOptionId) {
        return stored(seed, challenge.getId(), ShuffleService.FIX_OPTIONS, challenge.getFixOptions().size(),
                fixOptionId);
    }

    public int displayedOptionId(Challenge challenge, long seed, int storedIndex) {
        int[] order = shuffle.permutation(seed, challenge.getId(), ShuffleService.OPTIONS,
                optionCount(unproxy(challenge)));
        return shuffle.displayedPosition(order, storedIndex);
    }

    public int displayedFixId(SpotTheBugChallenge challenge, long seed, int storedIndex) {
        int[] order = shuffle.permutation(seed, challenge.getId(), ShuffleService.FIX_OPTIONS,
                challenge.getFixOptions().size());
        return shuffle.displayedPosition(order, storedIndex);
    }

    public static Challenge unproxy(Challenge challenge) {
        return (Challenge) Hibernate.unproxy(challenge);
    }

    private int stored(long seed, long challengeId, long salt, int n, int displayed) {
        if (displayed < 0 || displayed >= n) {
            return -1;
        }
        return shuffle.permutation(seed, challengeId, salt, n)[displayed];
    }

    private static int optionCount(Challenge challenge) {
        return switch (challenge) {
            case MultipleChoiceChallenge mc -> mc.getOptions().size();
            case WorkplaceScenarioChallenge ws -> ws.getOptions().size();
            default -> throw new IllegalArgumentException(challenge.type() + " has no options");
        };
    }

    private <T> List<OptionView> shuffled(List<T> stored, long seed, long challengeId, long salt,
            Function<T, String> text) {
        int[] order = shuffle.permutation(seed, challengeId, salt, stored.size());
        List<OptionView> views = new ArrayList<>(order.length);
        for (int position = 0; position < order.length; position++) {
            views.add(new OptionView(position, text.apply(stored.get(order[position]))));
        }
        return views;
    }

    private List<LineView> lines(OrderLinesChallenge challenge, long seed) {
        List<CodeLine> stored = challenge.getLines();
        int[] order = shuffle.permutation(seed, challenge.getId(), ShuffleService.LINES, stored.size());
        List<LineView> views = new ArrayList<>(order.length);
        for (int index : order) {
            views.add(new LineView(stored.get(index).getLineKey(), stored.get(index).getText()));
        }
        return views;
    }

    private static ChallengeView view(Challenge challenge, boolean hasHint, String code, String codeTemplate,
            Integer lineCount, List<OptionView> options, List<OptionView> fixOptions, List<LineView> lines) {
        return new ChallengeView(challenge.getId(), challenge.getContentVersion(), challenge.type(),
                challenge.getPrompt(), challenge.getDifficulty(), challenge.getTopic(), hasHint, code, codeTemplate,
                lineCount, options, fixOptions, lines);
    }
}
