-- 6 wrong attempts, the limit is 5: as if it was lowered while the session was open
INSERT INTO exercise_attempts (id, session_id, dialogue_phrase_id, answer_type, answer_text, used_hint,
                               raw_quality, quality, correct, evaluated_at)
VALUES ('4d4d4d4d-0000-0000-0000-000000000021', '3c3c3c3c-0000-0000-0000-000000000001',
        'cccccccc-cccc-cccc-cccc-cccccccccccc', 'TEXT', 'Բարեւ', FALSE, 2, 2, FALSE, '2026-08-15T09:51:00Z'),
       ('4d4d4d4d-0000-0000-0000-000000000022', '3c3c3c3c-0000-0000-0000-000000000001',
        'cccccccc-cccc-cccc-cccc-cccccccccccc', 'TEXT', 'Բարեւ', FALSE, 2, 2, FALSE, '2026-08-15T09:52:00Z'),
       ('4d4d4d4d-0000-0000-0000-000000000023', '3c3c3c3c-0000-0000-0000-000000000001',
        'cccccccc-cccc-cccc-cccc-cccccccccccc', 'TEXT', 'Բարեւ', FALSE, 2, 2, FALSE, '2026-08-15T09:53:00Z'),
       ('4d4d4d4d-0000-0000-0000-000000000024', '3c3c3c3c-0000-0000-0000-000000000001',
        'cccccccc-cccc-cccc-cccc-cccccccccccc', 'TEXT', 'Բարեւ', FALSE, 2, 2, FALSE, '2026-08-15T09:54:00Z'),
       ('4d4d4d4d-0000-0000-0000-000000000025', '3c3c3c3c-0000-0000-0000-000000000001',
        'cccccccc-cccc-cccc-cccc-cccccccccccc', 'TEXT', 'Բարեւ', FALSE, 2, 2, FALSE, '2026-08-15T09:55:00Z'),
       ('4d4d4d4d-0000-0000-0000-000000000026', '3c3c3c3c-0000-0000-0000-000000000001',
        'cccccccc-cccc-cccc-cccc-cccccccccccc', 'TEXT', 'Բարեւ', FALSE, 2, 2, FALSE, '2026-08-15T09:56:00Z');
