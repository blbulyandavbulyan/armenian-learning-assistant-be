-- needs insert-dialogue.sql and insert-dialogue-with-question.sql
-- All cards are due and their review dates alternate between the dialogues. So the cards are in the right order only if
-- the whole queue is sorted by the review date: neither the ids, nor the insertion order, nor reading the cards of one
-- dialogue after another through the index gives the same result.
INSERT INTO learning_enrolments (id, user_id, dialogue_id, learnable_content_type, enrolled_at, excluded_at)
VALUES ('1a1a1a1a-0000-0000-0000-000000000001', '5a5a5a5a-0000-0000-0000-000000000001',
        '99999999-9999-9999-9999-999999999999', 'DIALOGUE', '2026-08-01T09:00:00Z', NULL),
       ('1a1a1a1a-0000-0000-0000-000000000003', '5a5a5a5a-0000-0000-0000-000000000001',
        'd1d1d1d1-0000-0000-0000-000000000001', 'DIALOGUE', '2026-08-01T09:00:00Z', NULL);

INSERT INTO learning_cards (id, learning_enrolment_id, exercise_type, speaker_id, next_review_date, interval_days,
                            ease_factor, repetition_count, created_at, updated_at)
VALUES ('2b2b2b2b-0000-0000-0000-0000000000aa', '1a1a1a1a-0000-0000-0000-000000000001', 'DICTATION',
        'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', '2026-08-14', 6, 2.5, 2,
        '2026-08-01T09:00:00Z', '2026-08-02T00:00:00Z'),
       ('2b2b2b2b-0000-0000-0000-0000000000bb', '1a1a1a1a-0000-0000-0000-000000000001', 'DICTATION',
        'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', '2026-08-10', 6, 2.5, 2,
        '2026-08-01T09:00:00Z', '2026-08-02T00:00:00Z'),
       ('2b2b2b2b-0000-0000-0000-0000000003aa', '1a1a1a1a-0000-0000-0000-000000000003', 'DICTATION',
        'd2d2d2d2-0000-0000-0000-000000000001', '2026-08-12', 6, 2.5, 2,
        '2026-08-01T09:00:00Z', '2026-08-02T00:00:00Z'),
       ('2b2b2b2b-0000-0000-0000-0000000003bb', '1a1a1a1a-0000-0000-0000-000000000003', 'DICTATION',
        'd2d2d2d2-0000-0000-0000-000000000002', '2026-08-08', 6, 2.5, 2,
        '2026-08-01T09:00:00Z', '2026-08-02T00:00:00Z');
