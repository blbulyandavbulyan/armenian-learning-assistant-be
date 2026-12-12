-- the later attempt goes first on purpose: the API must order attempts itself, not rely on the insertion order
INSERT INTO exercise_attempts (id, session_id, content_sub_item_id, answer_type, answer_text, used_hint,
                               raw_quality, quality, correct, evaluated_at)
VALUES ('4d4d4d4d-0000-0000-0000-000000000002', '3c3c3c3c-0000-0000-0000-000000000001',
        'cccccccc-cccc-cccc-cccc-cccccccccccc', 'TEXT', 'Բարեւ ձեզ', FALSE, 5, 5, TRUE, '2026-08-15T09:52:00Z'),
       ('4d4d4d4d-0000-0000-0000-000000000001', '3c3c3c3c-0000-0000-0000-000000000001',
        'cccccccc-cccc-cccc-cccc-cccccccccccc', 'TEXT', 'Բարև', FALSE, 2, 2, FALSE, '2026-08-15T09:51:00Z');
