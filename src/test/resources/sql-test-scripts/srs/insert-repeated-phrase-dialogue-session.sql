-- needs insert-dialogue-with-repeated-phrase.sql, the session is for the speaker who repeats the phrase,
-- only the first of the two lines with this phrase is answered
INSERT INTO learning_enrolments (id, user_id, dialogue_id, learnable_content_type, enrolled_at, excluded_at)
VALUES ('1a1a1a1a-0000-0000-0000-000000000004', '5a5a5a5a-0000-0000-0000-000000000001',
        'e1e1e1e1-0000-0000-0000-000000000001', 'DIALOGUE', '2026-08-15T09:00:00Z', NULL);

INSERT INTO learning_cards (id, learning_enrolment_id, exercise_type, speaker_id, next_review_date, interval_days,
                            ease_factor, repetition_count, created_at, updated_at)
VALUES ('2b2b2b2b-0000-0000-0000-0000000004aa', '1a1a1a1a-0000-0000-0000-000000000004', 'DICTATION',
        'e2e2e2e2-0000-0000-0000-000000000001', '2026-08-15', 0, 2.5, 0,
        '2026-08-15T09:00:00Z', '2026-08-15T09:00:00Z'),
       ('2b2b2b2b-0000-0000-0000-0000000004bb', '1a1a1a1a-0000-0000-0000-000000000004', 'DICTATION',
        'e2e2e2e2-0000-0000-0000-000000000002', '2026-08-15', 0, 2.5, 0,
        '2026-08-15T09:00:00Z', '2026-08-15T09:00:00Z');

INSERT INTO exercise_sessions (id, learning_card_id, user_id, aggregate_score, started_at, completed_at)
VALUES ('3c3c3c3c-0000-0000-0000-000000000006', '2b2b2b2b-0000-0000-0000-0000000004aa',
        '5a5a5a5a-0000-0000-0000-000000000001', NULL, '2026-08-15T09:50:00Z', NULL);

INSERT INTO exercise_attempts (id, session_id, dialogue_phrase_id, answer_type, answer_text, used_hint,
                               raw_quality, quality, correct, evaluated_at)
VALUES ('4d4d4d4d-0000-0000-0000-000000000011', '3c3c3c3c-0000-0000-0000-000000000006',
        'e3e3e3e3-0000-0000-0000-000000000001', 'TEXT', 'Բարեւ:', FALSE, 5, 5, TRUE, '2026-08-15T09:51:00Z');
