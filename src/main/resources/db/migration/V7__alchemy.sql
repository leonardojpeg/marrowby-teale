-- One row per enhancement attempt (design §4.2 view D, §12.2 step 10). The item and the player are nullable so the
-- history survives the item's destruction and, anonymised, an account deletion; item_name is a snapshot.
CREATE TABLE enhancement_attempts (
    id                  BIGINT      NOT NULL AUTO_INCREMENT,
    player_id           BIGINT      NULL,
    owned_item_id       BIGINT      NULL,
    item_name           VARCHAR(60) NOT NULL,
    start_level         INT         NOT NULL,
    target_level        INT         NOT NULL,
    coffee_beans_used   INT         NOT NULL,
    lucky_commit_used   BOOLEAN     NOT NULL,
    rubber_duck_used    BOOLEAN     NOT NULL,
    failstacks_before   INT         NOT NULL,
    chance_basis_points INT         NOT NULL,
    outcome             VARCHAR(16) NOT NULL,
    forced              BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at          DATETIME(6) NOT NULL,
    CONSTRAINT pk_enhancement_attempts PRIMARY KEY (id),
    CONSTRAINT fk_enhancement_attempts_player FOREIGN KEY (player_id) REFERENCES player_profiles (user_id)
        ON DELETE SET NULL,
    CONSTRAINT fk_enhancement_attempts_item FOREIGN KEY (owned_item_id) REFERENCES owned_desk_items (id)
        ON DELETE SET NULL,
    CONSTRAINT ck_enhancement_attempts_levels CHECK (start_level BETWEEN 0 AND 14
                                                     AND target_level = start_level + 1),
    CONSTRAINT ck_enhancement_attempts_chance CHECK (chance_basis_points BETWEEN 0 AND 10000),
    CONSTRAINT ck_enhancement_attempts_outcome CHECK (outcome IN ('SUCCESS', 'FAILED_KEPT', 'FAILED_RESET',
                                                                  'SAVED_BY_DUCK', 'DESTROYED'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
CREATE INDEX ix_enhancement_attempts_player_created ON enhancement_attempts (player_id, created_at);
CREATE INDEX ix_enhancement_attempts_created_outcome ON enhancement_attempts (created_at, outcome);
