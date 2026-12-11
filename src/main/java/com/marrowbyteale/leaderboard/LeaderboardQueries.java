package com.marrowbyteale.leaderboard;

import java.time.Instant;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * The Alchemy leaderboard query of design §14.1: each visible player's best non-destroyed item, picked with
 * {@code ROW_NUMBER() OVER (PARTITION BY owner_id ...)}, ordered by level and then the earlier time the level was
 * reached. Visible means role PLAYER, enabled and not opted out; items at +0 are not listed.
 */
@Repository
public class LeaderboardQueries {

    /** One player's best item. */
    public record BestItem(long playerId, String username, int playerLevel, String itemName, int level,
            Instant levelReachedAt) {
    }

    private static final String BEST_ITEMS = """
            SELECT best.owner_id, u.username, p.level AS player_level, r.name AS item_name,
                   best.enhancement_level, best.level_reached_at
            FROM (SELECT i.owner_id, i.desk_item_id, i.enhancement_level, i.level_reached_at,
                         ROW_NUMBER() OVER (PARTITION BY i.owner_id
                                            ORDER BY i.enhancement_level DESC, i.level_reached_at ASC, i.id ASC) AS rn
                  FROM owned_desk_items i
                  WHERE i.destroyed_at IS NULL AND i.enhancement_level > 0) best
            JOIN player_profiles p ON p.user_id = best.owner_id
            JOIN users u ON u.id = p.user_id
            JOIN rewards r ON r.id = best.desk_item_id
            WHERE best.rn = 1 AND u.role = 'PLAYER' AND u.enabled = TRUE AND p.leaderboard_opt_out = FALSE
            ORDER BY best.enhancement_level DESC, best.level_reached_at ASC, best.owner_id ASC
            """;

    private final JdbcClient jdbc;

    public LeaderboardQueries(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Every visible player's best item, best first; the slice ranks in memory instead of caching (§14.1). */
    public List<BestItem> bestItems() {
        return jdbc.sql(BEST_ITEMS)
                .query((rs, row) -> new BestItem(rs.getLong("owner_id"), rs.getString("username"),
                        rs.getInt("player_level"), rs.getString("item_name"), rs.getInt("enhancement_level"),
                        rs.getTimestamp("level_reached_at") == null ? null
                                : rs.getTimestamp("level_reached_at").toInstant()))
                .list();
    }
}
