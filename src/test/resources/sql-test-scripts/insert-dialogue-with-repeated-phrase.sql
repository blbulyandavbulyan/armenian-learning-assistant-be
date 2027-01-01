-- Karen says the same phrase in the first and in the last line, because Mariam did not hear it the first time
INSERT INTO phrases (id, iso_language_code, phrase, transcription, created_at)
VALUES ('e4e4e4e4-0000-0000-0000-000000000001', 'hy', 'Հեռախոսազանգ', 'Herakhosazang', CURRENT_TIMESTAMP),
       ('e4e4e4e4-0000-0000-0000-000000000002', 'hy', 'Կարեն', 'Karen', CURRENT_TIMESTAMP),
       ('e4e4e4e4-0000-0000-0000-000000000003', 'hy', 'Մարիամ', 'Mariam', CURRENT_TIMESTAMP),
       ('e4e4e4e4-0000-0000-0000-000000000004', 'hy', 'Բարեւ:', 'Barev.', CURRENT_TIMESTAMP),
       ('e4e4e4e4-0000-0000-0000-000000000005', 'hy', 'Չեմ լսում:', 'Chem lsum.', CURRENT_TIMESTAMP);

INSERT INTO dialogues (id, title_phrase_id, created_at, embedding)
VALUES ('e1e1e1e1-0000-0000-0000-000000000001', 'e4e4e4e4-0000-0000-0000-000000000001', CURRENT_TIMESTAMP, array_fill(0, ARRAY[3072])::vector);

INSERT INTO dialogue_speakers (id, dialogue_id, name_phrase_id, created_at)
VALUES ('e2e2e2e2-0000-0000-0000-000000000001', 'e1e1e1e1-0000-0000-0000-000000000001', 'e4e4e4e4-0000-0000-0000-000000000002', '2023-10-27 10:00:00'),
       ('e2e2e2e2-0000-0000-0000-000000000002', 'e1e1e1e1-0000-0000-0000-000000000001', 'e4e4e4e4-0000-0000-0000-000000000003', '2023-10-27 10:00:01');

INSERT INTO dialogue_phrases (id, dialogue_id, phrase_id, speaker_id, order_index)
VALUES ('e3e3e3e3-0000-0000-0000-000000000001', 'e1e1e1e1-0000-0000-0000-000000000001', 'e4e4e4e4-0000-0000-0000-000000000004', 'e2e2e2e2-0000-0000-0000-000000000001', 0),
       ('e3e3e3e3-0000-0000-0000-000000000002', 'e1e1e1e1-0000-0000-0000-000000000001', 'e4e4e4e4-0000-0000-0000-000000000005', 'e2e2e2e2-0000-0000-0000-000000000002', 1),
       ('e3e3e3e3-0000-0000-0000-000000000003', 'e1e1e1e1-0000-0000-0000-000000000001', 'e4e4e4e4-0000-0000-0000-000000000004', 'e2e2e2e2-0000-0000-0000-000000000001', 2);

INSERT INTO dialogue_title_translations (id, dialogue_id, iso_language_code, translation_text)
VALUES ('e5e5e5e5-0000-0000-0000-000000000001', 'e1e1e1e1-0000-0000-0000-000000000001', 'en', 'Phone call');

INSERT INTO dialogue_speaker_translations (id, dialogue_speaker_id, iso_language_code, translation_text)
VALUES ('e5e5e5e5-0000-0000-0000-000000000002', 'e2e2e2e2-0000-0000-0000-000000000001', 'en', 'Karen'),
       ('e5e5e5e5-0000-0000-0000-000000000003', 'e2e2e2e2-0000-0000-0000-000000000002', 'en', 'Mariam');

INSERT INTO dialogue_phrase_translations (id, dialogue_phrase_id, iso_language_code, translation_text)
VALUES ('e5e5e5e5-0000-0000-0000-000000000004', 'e3e3e3e3-0000-0000-0000-000000000001', 'en', 'Hello.'),
       ('e5e5e5e5-0000-0000-0000-000000000005', 'e3e3e3e3-0000-0000-0000-000000000002', 'en', 'I can''t hear you.'),
       ('e5e5e5e5-0000-0000-0000-000000000006', 'e3e3e3e3-0000-0000-0000-000000000003', 'en', 'Hello.');
