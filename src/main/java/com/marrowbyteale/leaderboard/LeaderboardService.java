package com.marrowbyteale.leaderboard;

import com.marrowbyteale.leaderboard.LeaderboardQueries.BestItem;
import com.marrowbyteale.leaderboard.dto.AlchemyLeaderboardResponse;
import com.marrowbyteale.leaderboard.dto.AlchemyLeaderboardResponse.Entry;
import com.marrowbyteale.leaderboard.dto.AlchemyLeaderboardResponse.Me;
import com.marrowbyteale.leaderboard.dto.AlchemyLeaderboardResponse.PlayerDisplay;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The Alchemy leaderboard (design §14.1); the weekly XP board is Future Work in the slice. */
@Service
public class LeaderboardService {

    public static final int TOP = 50;

    private final LeaderboardQueries queries;

    public LeaderboardService(LeaderboardQueries queries) {
        this.queries = queries;
    }

    /** Ranks are positions in the ordered list, so ties on level go to whoever reached it first (D72). */
    @Transactional(readOnly = true)
    public AlchemyLeaderboardResponse alchemy(long viewerId) {
        List<BestItem> ranked = queries.bestItems();
        List<Entry> entries = new ArrayList<>();
        Me me = null;
        for (int i = 0; i < ranked.size(); i++) {
            BestItem best = ranked.get(i);
            if (i < TOP) {
                entries.add(new Entry(i + 1, new PlayerDisplay(best.username(), "Lv " + best.playerLevel()),
                        best.itemName(), best.level()));
            }
            if (best.playerId() == viewerId) {
                me = new Me(i + 1, best.level());
            }
        }
        return new AlchemyLeaderboardResponse(entries, me);
    }
}
