-- Syllabus content and the challenge hierarchy (design §4.2 view B, §4.3, §4.5).
-- Challenge subclasses share one table (SINGLE_TABLE); per-type CHECKs replace the NOT NULLs a subclass table would have.

CREATE TABLE chapters (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    position     INT         NULL,
    slug         VARCHAR(80) NOT NULL,
    title        VARCHAR(80) NOT NULL,
    summary      MEDIUMTEXT  NOT NULL,
    building_key VARCHAR(20) NOT NULL,
    status       VARCHAR(16) NOT NULL,
    CONSTRAINT pk_chapters PRIMARY KEY (id),
    CONSTRAINT uq_chapters_slug UNIQUE (slug),
    CONSTRAINT uq_chapters_position UNIQUE (position),
    CONSTRAINT ck_chapters_status CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE lessons (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    chapter_id       BIGINT       NOT NULL,
    position         INT          NULL,
    slug             VARCHAR(80)  NOT NULL,
    title            VARCHAR(80)  NOT NULL,
    concept_markdown MEDIUMTEXT   NOT NULL,
    meta_description VARCHAR(160) NOT NULL,
    kind             VARCHAR(24)  NOT NULL,
    status           VARCHAR(16)  NOT NULL,
    updated_at       DATETIME(6)  NOT NULL,
    CONSTRAINT pk_lessons PRIMARY KEY (id),
    CONSTRAINT fk_lessons_chapter FOREIGN KEY (chapter_id) REFERENCES chapters (id),
    CONSTRAINT uq_lessons_slug UNIQUE (slug),
    CONSTRAINT uq_lessons_chapter_position UNIQUE (chapter_id, position),
    CONSTRAINT ck_lessons_kind CHECK (kind IN ('REGULAR', 'PERFORMANCE_REVIEW')),
    CONSTRAINT ck_lessons_status CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE challenges (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    type             VARCHAR(24)  NOT NULL,
    lesson_id        BIGINT       NULL,
    position         INT          NULL,
    difficulty       INT          NOT NULL,
    topic            VARCHAR(24)  NOT NULL,
    prompt           TEXT         NOT NULL,
    explanation      TEXT         NOT NULL,
    hint             VARCHAR(500) NULL,
    beyond_notes     BOOLEAN      NOT NULL DEFAULT FALSE,
    source_ref       VARCHAR(120) NULL,
    archived         BOOLEAN      NOT NULL DEFAULT FALSE,
    content_version  INT          NOT NULL DEFAULT 0,
    updated_at       DATETIME(6)  NOT NULL,
    code             TEXT         NULL,
    expected_output  TEXT         NULL,
    buggy_line       INT          NULL,
    code_template    TEXT         NULL,
    CONSTRAINT pk_challenges PRIMARY KEY (id),
    CONSTRAINT fk_challenges_lesson FOREIGN KEY (lesson_id) REFERENCES lessons (id),
    CONSTRAINT uq_challenges_lesson_position UNIQUE (lesson_id, position),
    CONSTRAINT ck_challenges_type CHECK (type IN ('MULTIPLE_CHOICE', 'PREDICT_OUTPUT', 'SPOT_THE_BUG',
                                                  'FILL_IN_THE_BLANK', 'ORDER_LINES', 'WORKPLACE_SCENARIO')),
    CONSTRAINT ck_challenges_difficulty CHECK (difficulty BETWEEN 1 AND 3),
    CONSTRAINT ck_challenges_scenario_difficulty CHECK (type <> 'WORKPLACE_SCENARIO' OR difficulty = 1),
    CONSTRAINT ck_challenges_predict_output CHECK (type <> 'PREDICT_OUTPUT'
                                                   OR (code IS NOT NULL AND expected_output IS NOT NULL)),
    CONSTRAINT ck_challenges_spot_the_bug CHECK (type <> 'SPOT_THE_BUG' OR (code IS NOT NULL AND buggy_line IS NOT NULL)),
    CONSTRAINT ck_challenges_fill_in_the_blank CHECK (type <> 'FILL_IN_THE_BLANK' OR code_template IS NOT NULL)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE INDEX ix_challenges_lesson_archived ON challenges (lesson_id, archived);

CREATE TABLE challenge_options (
    challenge_id BIGINT       NOT NULL,
    position     INT          NOT NULL,
    text         VARCHAR(300) NOT NULL,
    correct      BOOLEAN      NOT NULL,
    CONSTRAINT pk_challenge_options PRIMARY KEY (challenge_id, position),
    CONSTRAINT fk_challenge_options_challenge FOREIGN KEY (challenge_id) REFERENCES challenges (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE challenge_fix_options (
    challenge_id BIGINT       NOT NULL,
    position     INT          NOT NULL,
    text         VARCHAR(300) NOT NULL,
    correct      BOOLEAN      NOT NULL,
    CONSTRAINT pk_challenge_fix_options PRIMARY KEY (challenge_id, position),
    CONSTRAINT fk_challenge_fix_options_challenge FOREIGN KEY (challenge_id) REFERENCES challenges (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE challenge_accepted_answers (
    challenge_id BIGINT       NOT NULL,
    position     INT          NOT NULL,
    answer       VARCHAR(200) NOT NULL,
    CONSTRAINT pk_challenge_accepted_answers PRIMARY KEY (challenge_id, position),
    CONSTRAINT fk_challenge_accepted_answers_challenge FOREIGN KEY (challenge_id) REFERENCES challenges (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE challenge_lines (
    challenge_id BIGINT       NOT NULL,
    position     INT          NOT NULL,
    line_key     VARCHAR(8)   NOT NULL,
    text         VARCHAR(200) NOT NULL,
    CONSTRAINT pk_challenge_lines PRIMARY KEY (challenge_id, position),
    CONSTRAINT fk_challenge_lines_challenge FOREIGN KEY (challenge_id) REFERENCES challenges (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE challenge_accepted_orders (
    challenge_id   BIGINT      NOT NULL,
    position       INT         NOT NULL,
    accepted_order VARCHAR(34) NOT NULL,
    CONSTRAINT pk_challenge_accepted_orders PRIMARY KEY (challenge_id, position),
    CONSTRAINT fk_challenge_accepted_orders_challenge FOREIGN KEY (challenge_id) REFERENCES challenges (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE challenge_scenario_options (
    challenge_id     BIGINT       NOT NULL,
    position         INT          NOT NULL,
    text             VARCHAR(300) NOT NULL,
    tier             VARCHAR(8)   NOT NULL,
    security_delta   INT          NOT NULL,
    operations_delta INT          NOT NULL,
    management_delta INT          NOT NULL,
    CONSTRAINT pk_challenge_scenario_options PRIMARY KEY (challenge_id, position),
    CONSTRAINT fk_challenge_scenario_options_challenge FOREIGN KEY (challenge_id) REFERENCES challenges (id) ON DELETE CASCADE,
    CONSTRAINT ck_challenge_scenario_options_tier CHECK (tier IN ('BEST', 'GOOD', 'POOR'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
