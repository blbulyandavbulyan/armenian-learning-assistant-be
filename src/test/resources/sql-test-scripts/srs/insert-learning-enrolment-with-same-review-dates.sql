-- both reviews are planned for today (TestTime.TODAY), the card of speaker B is inserted first on purpose:
-- the queue must have a stable order itself, not rely on the insertion order
INSERT INTO learning_enrolments (id, user_id, dialogue_id, learnable_content_type, enrolled_at, excluded_at)
VALUES ('1a1a1a1a-0000-0000-0000-000000000001', '5a5a5a5a-0000-0000-0000-000000000001',
        '99999999-9999-9999-9999-999999999999', 'DIALOGUE', '2026-08-01T09:00:00Z', NULL);

INSERT INTO learning_cards (id, learning_enrolment_id, exercise_type, speaker_id, next_review_date, interval_days,
                            ease_factor, repetition_count, created_at, updated_at)
VALUES ('2b2b2b2b-0000-0000-0000-0000000000bb', '1a1a1a1a-0000-0000-0000-000000000001', 'DICTATION',
        'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', '2026-08-15', 6, 2.5, 2,
        '2026-08-01T09:00:00Z', '2026-08-09T00:00:00Z'),
       ('2b2b2b2b-0000-0000-0000-0000000000aa', '1a1a1a1a-0000-0000-0000-000000000001', 'DICTATION',
        'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', '2026-08-15', 6, 2.5, 2,
        '2026-08-01T09:00:00Z', '2026-08-09T00:00:00Z');
