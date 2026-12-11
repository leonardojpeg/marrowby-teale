-- Rewards (design §4.2 view D, §4.3): Reward is the JOINED parent of Badge, Title and DeskItem, so the
-- references below point at their own subclass tables and the subclass columns can be NOT NULL.

CREATE TABLE rewards (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    type        VARCHAR(16)  NOT NULL,
    code        VARCHAR(40)  NOT NULL,
    name        VARCHAR(60)  NOT NULL,
    description VARCHAR(300) NULL,
    CONSTRAINT pk_rewards PRIMARY KEY (id),
    CONSTRAINT uq_rewards_code UNIQUE (code),
    CONSTRAINT ck_rewards_type CHECK (type IN ('BADGE', 'TITLE', 'DESK_ITEM'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE badges (
    reward_id BIGINT      NOT NULL,
    rarity    VARCHAR(16) NOT NULL,
    icon_key  VARCHAR(60) NOT NULL,
    CONSTRAINT pk_badges PRIMARY KEY (reward_id),
    CONSTRAINT fk_badges_reward FOREIGN KEY (reward_id) REFERENCES rewards (id) ON DELETE CASCADE,
    CONSTRAINT ck_badges_rarity CHECK (rarity IN ('COMMON', 'RARE', 'EPIC', 'LEGENDARY'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE titles (
    reward_id BIGINT NOT NULL,
    CONSTRAINT pk_titles PRIMARY KEY (reward_id),
    CONSTRAINT fk_titles_reward FOREIGN KEY (reward_id) REFERENCES rewards (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE desk_items (
    reward_id  BIGINT      NOT NULL,
    slot       VARCHAR(16) NOT NULL,
    sprite_key VARCHAR(60) NOT NULL,
    CONSTRAINT pk_desk_items PRIMARY KEY (reward_id),
    CONSTRAINT fk_desk_items_reward FOREIGN KEY (reward_id) REFERENCES rewards (id) ON DELETE CASCADE,
    CONSTRAINT ck_desk_items_slot CHECK (slot IN ('KEYBOARD', 'MONITOR', 'MUG', 'CHAIR', 'PLANT'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE owned_desk_items (
    id                BIGINT      NOT NULL AUTO_INCREMENT,
    owner_id          BIGINT      NOT NULL,
    desk_item_id      BIGINT      NOT NULL,
    enhancement_level INT         NOT NULL DEFAULT 0,
    level_reached_at  DATETIME(6) NULL,
    equipped_slot     VARCHAR(16) NULL,
    source            VARCHAR(16) NOT NULL,
    acquired_at       DATETIME(6) NOT NULL,
    destroyed_at      DATETIME(6) NULL,
    CONSTRAINT pk_owned_desk_items PRIMARY KEY (id),
    CONSTRAINT fk_owned_desk_items_owner FOREIGN KEY (owner_id) REFERENCES player_profiles (user_id) ON DELETE CASCADE,
    CONSTRAINT fk_owned_desk_items_desk_item FOREIGN KEY (desk_item_id) REFERENCES desk_items (reward_id),
    -- MySQL allows many NULLs in a unique key, so only equipped rows can collide: one item per slot.
    CONSTRAINT uq_owned_desk_items_owner_slot UNIQUE (owner_id, equipped_slot),
    CONSTRAINT ck_owned_desk_items_level CHECK (enhancement_level BETWEEN 0 AND 15),
    CONSTRAINT ck_owned_desk_items_slot CHECK (equipped_slot IS NULL
                                               OR equipped_slot IN ('KEYBOARD', 'MONITOR', 'MUG', 'CHAIR', 'PLANT')),
    CONSTRAINT ck_owned_desk_items_source CHECK (source IN ('REGISTRATION', 'SHOP', 'MILESTONE', 'TITLE_BAND',
                                                            'ADMIN_GRANT'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE INDEX ix_owned_desk_items_owner_destroyed ON owned_desk_items (owner_id, destroyed_at);
CREATE INDEX ix_owned_desk_items_board ON owned_desk_items (destroyed_at, enhancement_level, level_reached_at);

ALTER TABLE player_profiles
    ADD CONSTRAINT fk_player_profiles_equipped_title FOREIGN KEY (equipped_title_id) REFERENCES titles (reward_id);
