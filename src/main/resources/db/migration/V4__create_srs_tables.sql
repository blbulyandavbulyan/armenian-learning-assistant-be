CREATE TABLE learning_enrolments
(
    id                     UUID PRIMARY KEY,
    user_id                UUID                     NOT NULL REFERENCES users (id),
    learnable_content_type VARCHAR(32)              NOT NULL,
    -- every content type has its own column, only the one matching the type is filled
    dialogue_id            UUID REFERENCES dialogues (id),
    enrolled_at            TIMESTAMP WITH TIME ZONE NOT NULL,
    excluded_at            TIMESTAMP WITH TIME ZONE,
    CONSTRAINT chk_learning_enrolments_learnable_content_type CHECK (learnable_content_type IN ('DIALOGUE')),
    CONSTRAINT chk_learning_enrolments_dialogue CHECK ((learnable_content_type = 'DIALOGUE') = (dialogue_id IS NOT NULL)),
    CONSTRAINT uq_learning_enrolments_user_dialogue UNIQUE (user_id, dialogue_id)
);

CREATE TABLE learning_cards
(
    id                    UUID PRIMARY KEY,
    learning_enrolment_id UUID                     NOT NULL REFERENCES learning_enrolments (id),
    exercise_type         VARCHAR(32)              NOT NULL,
    -- the role the user plays; NULL for content without roles
    speaker_id            UUID REFERENCES dialogue_speakers (id),
    next_review_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    interval_days         INTEGER                  NOT NULL DEFAULT 0 CHECK (interval_days >= 0),
    ease_factor           DOUBLE PRECISION         NOT NULL DEFAULT 2.5 CHECK (ease_factor >= 1.3),
    repetition_count      INTEGER                  NOT NULL DEFAULT 0 CHECK (repetition_count >= 0),
    created_at            TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at            TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT chk_learning_cards_exercise_type CHECK (exercise_type IN ('TYPING')),
    CONSTRAINT uq_learning_cards_enrolment_exercise_speaker UNIQUE NULLS NOT DISTINCT (learning_enrolment_id, exercise_type, speaker_id)
);

CREATE TABLE exercise_sessions
(
    id               UUID PRIMARY KEY,
    learning_card_id UUID                     NOT NULL REFERENCES learning_cards (id),
    user_id          UUID                     NOT NULL REFERENCES users (id),
    aggregate_score  INTEGER CHECK (aggregate_score BETWEEN 0 AND 100),
    started_at       TIMESTAMP WITH TIME ZONE NOT NULL,
    completed_at     TIMESTAMP WITH TIME ZONE,
    CONSTRAINT chk_exercise_sessions_completed_has_score CHECK ((completed_at IS NULL) = (aggregate_score IS NULL))
);

-- at most one open session per card
CREATE UNIQUE INDEX uq_exercise_sessions_one_in_progress
    ON exercise_sessions (learning_card_id)
    WHERE completed_at IS NULL;

CREATE TABLE exercise_attempts
(
    id                  UUID PRIMARY KEY,
    session_id          UUID                     NOT NULL REFERENCES exercise_sessions (id),
    dialogue_phrase_id  UUID                     NOT NULL REFERENCES dialogue_phrases (id),
    answer_type         VARCHAR(32)              NOT NULL,
    answer_text         TEXT,
    used_hint           BOOLEAN                  NOT NULL,
    raw_quality         INTEGER                  NOT NULL CHECK (raw_quality BETWEEN 0 AND 5),
    quality             INTEGER                  NOT NULL CHECK (quality BETWEEN 0 AND 5),
    correct             BOOLEAN                  NOT NULL,
    evaluated_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT chk_exercise_attempts_answer_type CHECK (answer_type IN ('TEXT')),
    CONSTRAINT chk_exercise_attempts_text_answer CHECK (answer_type <> 'TEXT' OR answer_text IS NOT NULL)
);

CREATE INDEX idx_learning_cards_enrolment_review ON learning_cards (learning_enrolment_id, next_review_at);
CREATE INDEX idx_exercise_sessions_user_completed ON exercise_sessions (user_id, completed_at);
CREATE INDEX idx_exercise_attempts_session ON exercise_attempts (session_id);
