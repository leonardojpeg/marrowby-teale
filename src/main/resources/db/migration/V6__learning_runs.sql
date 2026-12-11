-- Runs, their snapshot of challenges, and every answer (design §4.2 view C, §4.5). The player references are
-- nullable with ON DELETE SET NULL: lesson metrics count subject_key, so they survive an account deletion (§18.2).
CREATE TABLE runs (
    id               BIGINT      NOT NULL AUTO_INCREMENT,
    player_id        BIGINT      NULL,
    lesson_id        BIGINT      NOT NULL,
    subject_key      BINARY(16)  NOT NULL,
    mode             VARCHAR(16) NOT NULL,
    status           VARCHAR(16) NOT NULL,
    shuffle_seed     BIGINT      NOT NULL,
    day              DATE        NOT NULL,
    started_at       DATETIME(6) NOT NULL,
    last_activity_at DATETIME(6) NOT NULL,
    score_percent    INT         NULL,
    passed           BOOLEAN     NULL,
    CONSTRAINT pk_runs PRIMARY KEY (id),
    CONSTRAINT fk_runs_player FOREIGN KEY (player_id) REFERENCES player_profiles (user_id) ON DELETE SET NULL,
    CONSTRAINT fk_runs_lesson FOREIGN KEY (lesson_id) REFERENCES lessons (id),
    CONSTRAINT ck_runs_mode CHECK (mode IN ('LESSON', 'REPLAY')),
    CONSTRAINT ck_runs_status CHECK (status IN ('IN_PROGRESS', 'COMPLETED')),
    CONSTRAINT ck_runs_score CHECK (score_percent IS NULL OR score_percent BETWEEN 0 AND 100)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
CREATE INDEX ix_runs_player_lesson_status ON runs (player_id, lesson_id, status);
CREATE INDEX ix_runs_player_mode_day ON runs (player_id, mode, day);
CREATE INDEX ix_runs_lesson_subject_passed ON runs (lesson_id, subject_key, passed);

CREATE TABLE run_items (
    id                   BIGINT  NOT NULL AUTO_INCREMENT,
    run_id               BIGINT  NOT NULL,
    challenge_id         BIGINT  NOT NULL,
    position             INT     NOT NULL,
    first_answer_correct BOOLEAN NULL,
    practice_done        BOOLEAN NOT NULL DEFAULT FALSE,
    hint_revealed        BOOLEAN NOT NULL DEFAULT FALSE,
    mentor_used          BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_run_items PRIMARY KEY (id),
    CONSTRAINT fk_run_items_run FOREIGN KEY (run_id) REFERENCES runs (id) ON DELETE CASCADE,
    CONSTRAINT fk_run_items_challenge FOREIGN KEY (challenge_id) REFERENCES challenges (id),
    CONSTRAINT uq_run_items_run_position UNIQUE (run_id, position)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE attempts (
    id                        BIGINT      NOT NULL AUTO_INCREMENT,
    player_id                 BIGINT      NULL,
    challenge_id              BIGINT      NOT NULL,
    run_id                    BIGINT      NULL,
    subject_key               BINARY(16)  NOT NULL,
    context                   VARCHAR(16) NOT NULL,
    answer_json               TEXT        NOT NULL,
    challenge_content_version INT         NOT NULL,
    correct                   BOOLEAN     NULL,
    scored                    BOOLEAN     NOT NULL,
    first_try                 BOOLEAN     NOT NULL,
    hint_used                 BOOLEAN     NOT NULL,
    xp_awarded                INT         NOT NULL,
    created_at                DATETIME(6) NOT NULL,
    CONSTRAINT pk_attempts PRIMARY KEY (id),
    CONSTRAINT fk_attempts_player FOREIGN KEY (player_id) REFERENCES player_profiles (user_id) ON DELETE SET NULL,
    CONSTRAINT fk_attempts_challenge FOREIGN KEY (challenge_id) REFERENCES challenges (id),
    CONSTRAINT fk_attempts_run FOREIGN KEY (run_id) REFERENCES runs (id) ON DELETE SET NULL,
    CONSTRAINT ck_attempts_context CHECK (context IN ('LESSON', 'REPLAY')),
    CONSTRAINT ck_attempts_xp CHECK (xp_awarded >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
CREATE INDEX ix_attempts_player_challenge ON attempts (player_id, challenge_id);
