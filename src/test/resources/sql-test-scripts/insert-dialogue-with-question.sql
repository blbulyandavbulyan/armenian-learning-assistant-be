-- Aram asks a question which has Armenian question marks both inside a word and at the end, Anna answers it
INSERT INTO phrases (id, iso_language_code, phrase, transcription, created_at)
VALUES ('d4d4d4d4-0000-0000-0000-000000000001', 'hy', 'Հանդիպում', 'Handipum', CURRENT_TIMESTAMP),
       ('d4d4d4d4-0000-0000-0000-000000000002', 'hy', 'Արամ', 'Aram', CURRENT_TIMESTAMP),
       ('d4d4d4d4-0000-0000-0000-000000000003', 'hy', 'Աննա', 'Anna', CURRENT_TIMESTAMP),
       ('d4d4d4d4-0000-0000-0000-000000000004', 'hy', 'Ե՞րբ ես գալիս, հիմա՞:', 'Yerb es galis, hima?', CURRENT_TIMESTAMP),
       ('d4d4d4d4-0000-0000-0000-000000000005', 'hy', 'Այո, հիմա:', 'Ayo, hima.', CURRENT_TIMESTAMP);

INSERT INTO dialogues (id, title_phrase_id, created_at, embedding)
VALUES ('d1d1d1d1-0000-0000-0000-000000000001', 'd4d4d4d4-0000-0000-0000-000000000001', CURRENT_TIMESTAMP, array_fill(0, ARRAY[3072])::vector);

INSERT INTO dialogue_speakers (id, dialogue_id, name_phrase_id, created_at)
VALUES ('d2d2d2d2-0000-0000-0000-000000000001', 'd1d1d1d1-0000-0000-0000-000000000001', 'd4d4d4d4-0000-0000-0000-000000000002', '2023-10-27 10:00:00'),
       ('d2d2d2d2-0000-0000-0000-000000000002', 'd1d1d1d1-0000-0000-0000-000000000001', 'd4d4d4d4-0000-0000-0000-000000000003', '2023-10-27 10:00:01');

INSERT INTO dialogue_phrases (id, dialogue_id, phrase_id, speaker_id, order_index)
VALUES ('d3d3d3d3-0000-0000-0000-000000000001', 'd1d1d1d1-0000-0000-0000-000000000001', 'd4d4d4d4-0000-0000-0000-000000000004', 'd2d2d2d2-0000-0000-0000-000000000001', 0),
       ('d3d3d3d3-0000-0000-0000-000000000002', 'd1d1d1d1-0000-0000-0000-000000000001', 'd4d4d4d4-0000-0000-0000-000000000005', 'd2d2d2d2-0000-0000-0000-000000000002', 1);

INSERT INTO dialogue_title_translations (id, dialogue_id, iso_language_code, translation_text)
VALUES ('d5d5d5d5-0000-0000-0000-000000000001', 'd1d1d1d1-0000-0000-0000-000000000001', 'en', 'Meeting');

INSERT INTO dialogue_speaker_translations (id, dialogue_speaker_id, iso_language_code, translation_text)
VALUES ('d5d5d5d5-0000-0000-0000-000000000002', 'd2d2d2d2-0000-0000-0000-000000000001', 'en', 'Aram'),
       ('d5d5d5d5-0000-0000-0000-000000000003', 'd2d2d2d2-0000-0000-0000-000000000002', 'en', 'Anna');

INSERT INTO dialogue_phrase_translations (id, dialogue_phrase_id, iso_language_code, translation_text)
VALUES ('d5d5d5d5-0000-0000-0000-000000000004', 'd3d3d3d3-0000-0000-0000-000000000001', 'en', 'When are you coming, now?'),
       ('d5d5d5d5-0000-0000-0000-000000000005', 'd3d3d3d3-0000-0000-0000-000000000002', 'en', 'Yes, now.');
