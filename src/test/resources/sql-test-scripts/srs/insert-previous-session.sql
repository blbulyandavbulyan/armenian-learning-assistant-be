-- completed session for the same card as in insert-in-progress-session.sql, with all lines answered correctly
INSERT INTO exercise_sessions (id, learning_card_id, user_id, aggregate_score, started_at, completed_at)
VALUES ('3c3c3c3c-0000-0000-0000-000000000004', '2b2b2b2b-0000-0000-0000-0000000000aa',
        '5a5a5a5a-0000-0000-0000-000000000001', 100, '2026-08-14T09:00:00Z', '2026-08-14T09:10:00Z');

INSERT INTO exercise_attempts (id, session_id, dialogue_phrase_id, answer_type, answer_text, used_hint,
                               raw_quality, quality, correct, evaluated_at)
VALUES ('4d4d4d4d-0000-0000-0000-000000000009', '3c3c3c3c-0000-0000-0000-000000000004',
        'cccccccc-cccc-cccc-cccc-cccccccccccc', 'TEXT', 'Բարեւ ձեզ', FALSE, 5, 5, TRUE, '2026-08-14T09:05:00Z'),
       ('4d4d4d4d-0000-0000-0000-000000000010', '3c3c3c3c-0000-0000-0000-000000000004',
        'eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee', 'TEXT', 'Ահա, խնդրեմ:', FALSE, 5, 5, TRUE, '2026-08-14T09:06:00Z');
