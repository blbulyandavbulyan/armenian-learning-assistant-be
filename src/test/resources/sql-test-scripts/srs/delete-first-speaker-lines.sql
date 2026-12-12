-- leaves the card of speaker A without any line to answer
DELETE FROM dialogue_phrase_translations
WHERE dialogue_phrase_id IN (SELECT id FROM dialogue_phrases WHERE speaker_id = 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa');

DELETE FROM dialogue_phrases
WHERE speaker_id = 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa';
