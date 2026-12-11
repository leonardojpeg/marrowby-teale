-- Shop offers and purchases (design §4.5, §11.3).

CREATE TABLE shop_offers (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    kind         VARCHAR(16) NOT NULL,
    material     VARCHAR(16) NULL,
    desk_item_id BIGINT      NULL,
    quantity     INT         NOT NULL,
    price        BIGINT      NOT NULL,
    active       BOOLEAN     NOT NULL,
    position     INT         NOT NULL,
    CONSTRAINT pk_shop_offers PRIMARY KEY (id),
    CONSTRAINT fk_shop_offers_desk_item FOREIGN KEY (desk_item_id) REFERENCES desk_items (reward_id),
    CONSTRAINT ck_shop_offers_kind CHECK (kind IN ('MATERIAL', 'DESK_ITEM')),
    CONSTRAINT ck_shop_offers_material CHECK ((kind = 'MATERIAL') = (material IS NOT NULL)),
    CONSTRAINT ck_shop_offers_desk_item CHECK ((kind = 'DESK_ITEM') = (desk_item_id IS NOT NULL)),
    CONSTRAINT ck_shop_offers_material_value CHECK (material IS NULL
                                                    OR material IN ('COFFEE_BEAN', 'LUCKY_COMMIT', 'RUBBER_DUCK')),
    CONSTRAINT ck_shop_offers_price CHECK (price > 0),
    CONSTRAINT ck_shop_offers_quantity CHECK (quantity BETWEEN 1 AND 100)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE purchases (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    player_id   BIGINT      NOT NULL,
    offer_id    BIGINT      NOT NULL,
    quantity    INT         NOT NULL,
    total_price BIGINT      NOT NULL,
    created_at  DATETIME(6) NOT NULL,
    CONSTRAINT pk_purchases PRIMARY KEY (id),
    CONSTRAINT fk_purchases_player FOREIGN KEY (player_id) REFERENCES player_profiles (user_id) ON DELETE CASCADE,
    CONSTRAINT fk_purchases_offer FOREIGN KEY (offer_id) REFERENCES shop_offers (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE INDEX ix_purchases_player_created ON purchases (player_id, created_at);
