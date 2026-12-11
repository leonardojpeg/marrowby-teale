-- Per-player lesson progress (design §4.2 view C). Runs and attempts arrive with the gameplay pages (V6).

CREATE TABLE lesson_progress (
    id                    BIGINT      NOT NULL AUTO_INCREMENT,
    player_id             BIGINT      NOT NULL,
    lesson_id             BIGINT      NOT NULL,
    passed                BOOLEAN     NOT NULL DEFAULT FALSE,
    passed_at             DATETIME(6) NULL,
    passed_by_test_out    BOOLEAN     NOT NULL DEFAULT FALSE,
    best_score_percent    INT         NOT NULL DEFAULT 0,
    mastery               VARCHAR(16) NOT NULL,
    first_proficient_day  DATE        NULL,
    CONSTRAINT pk_lesson_progress PRIMARY KEY (id),
    CONSTRAINT fk_lesson_progress_player FOREIGN KEY (player_id) REFERENCES player_profiles (user_id) ON DELETE CASCADE,
    CONSTRAINT fk_lesson_progress_lesson FOREIGN KEY (lesson_id) REFERENCES lessons (id),
    CONSTRAINT uq_lesson_progress_player_lesson UNIQUE (player_id, lesson_id),
    CONSTRAINT ck_lesson_progress_mastery CHECK (mastery IN ('ATTEMPTED', 'FAMILIAR', 'PROFICIENT', 'MASTERED')),
    CONSTRAINT ck_lesson_progress_score CHECK (best_score_percent BETWEEN 0 AND 100)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
