# Spaced Repetition Exercise Mode - Technical Design

## 1. Overview

This spec describes the backend for the interactive Spaced Repetition System (SRS) exercise mode
(GitHub Issue #49). The user enrols a saved dialogue, picks a speaker to role-play, and types that
speaker's lines. Every answer is evaluated on the server with immediate feedback. When the session
is completed, the SM-2 algorithm schedules the next review.

**In scope for #49:** content type `DIALOGUE`, exercise type `TYPING`, answer type `TEXT`.

**Designed for, not built:** spoken answers (`SPEAKING` exercise, `AUDIO` answers) and other content
types (vocabulary, grammar). §12 lists exactly what adding them touches. The rule used throughout:
anything a client sends or receives must already be shaped so that these additions are **new
values / new optional fields**, never a changed field.

---

## 2. Domain Model

### 2.1 Glossary

| Term | Meaning |
|---|---|
| **Learnable content** | A piece of global content, e.g. a dialogue. Not owned by any user. |
| **Speaker** | The role the user plays in a dialogue. Each speaker is practised separately. |
| **Sub-item** | One thing the user must answer inside a session. For `DIALOGUE` it is one `dialogue_phrases` row (one line of the dialogue). |
| **LearningEnrolment** | User-owned enrolment: "I am studying *this* learnable content". Can be soft-excluded. |
| **LearningCard** | SM-2 scheduling state for one `(LearningEnrolment, exerciseType, speaker)`. A two-speaker dialogue enrolled for `TYPING` gets two cards with independent schedules. |
| **ExerciseSession** | One study attempt of a LearningCard, from start to completion. |
| **ExerciseAttempt** | One evaluated answer for a sub-item inside a session. Retries are allowed up to a limit; every attempt is kept. |

### 2.2 Enums

```
LearnableContentType — DIALOGUE            (later: VOCABULARY, GRAMMAR_RULE, …)
ExerciseType    — TYPING              (later: SPEAKING, …)
AnswerType      — TEXT                (later: AUDIO, …)
```

All three are PostgreSQL enum types (`learnable_content_type`, `exercise_type`, `answer_type`), so
adding a value is `ALTER TYPE … ADD VALUE …` in a new Flyway migration. Rejected: `VARCHAR` with
`CHECK (… IN (…))`, because every new value means repeating all the old ones, and it is easy to forget one.
PostgreSQL can't use a new value in the transaction which added it, so a constraint or data that needs
it goes in a separate, later migration.
They are mapped with `@Enumerated(EnumType.STRING)` and `@JdbcTypeCode(SqlTypes.NAMED_ENUM)` and live
in `larm.dao.entities` next to the existing `StorageProvider` enum.

### 2.3 Why a card per speaker

Typing speaker A's lines and typing speaker B's lines are different exercises. If they shared one
schedule, the user would always pick the easier role and the schedule would describe neither.
So each speaker gets their own card, and a session only asks for the lines of that card's speaker.
The API exposes it as an optional `speakerId`: every card has one now, but future content types may
have no speakers.

### 2.4 Why a separate exercise type for speech (future)

Speaking is a different skill from spelling. When voice answers arrive they get their own
`ExerciseType.SPEAKING` and therefore their own cards and schedule. A good spoken session must not
postpone the typing review, and the reverse. This keeps "how is an answer evaluated" a pure
function of the card's `exerciseType`.

### 2.5 Content Ownership

Dialogues are **global content**. Any authenticated user may enrol any existing learnable content.
Enrolment checks that the learnable content exists (404 otherwise), but not who created it.

### 2.6 Hint Integrity

`usedHint` is **client-asserted**. The server applies a quality penalty when it is `true` but does
not verify that a hint was shown. This is a personal learning tool; the user only cheats themselves.

---

## 3. Database Schema (Flyway `V4__create_srs_tables.sql`)

### `learning_enrolments`

| column | type | notes |
|---|---|---|
| `id` | UUID PK | |
| `user_id` | UUID NOT NULL FK → users | owner |
| `learnable_content_type` | learnable_content_type NOT NULL | enum type; selects the `LearningEnrolment` subclass |
| `dialogue_id` | UUID NULL FK → dialogues | filled only for `DIALOGUE` (`CHECK` constraint `chk_learning_enrolments_dialogue`); each content type gets its own column |
| `enrolled_at` | TIMESTAMPTZ NOT NULL | |
| `excluded_at` | TIMESTAMPTZ NULL | soft-delete; NULL = active |

`UNIQUE (user_id, dialogue_id)`.

Soft delete keeps `learning_cards` (and SR progress) across exclude/re-enrol cycles.

### `learning_cards`

| column | type | notes |
|---|---|---|
| `id` | UUID PK | |
| `learning_enrolment_id` | UUID NOT NULL FK → learning_enrolments | |
| `exercise_type` | exercise_type NOT NULL | enum type |
| `speaker_id` | UUID NULL FK → dialogue_speakers | the speaker the user plays; always set for now, NULL is reserved for future content without speakers |
| `next_review_at` | TIMESTAMPTZ NOT NULL | |
| `interval_days` | INTEGER NOT NULL | |
| `ease_factor` | DOUBLE PRECISION NOT NULL | `CHECK (ease_factor >= 1.3)` |
| `repetition_count` | INTEGER NOT NULL | |
| `created_at` | TIMESTAMPTZ NOT NULL | |
| `updated_at` | TIMESTAMPTZ NOT NULL | last SM-2 update |

`UNIQUE NULLS NOT DISTINCT (learning_enrolment_id, exercise_type, speaker_id)`: without
`NULLS NOT DISTINCT`, two cards with a NULL speaker would not conflict. Needs PostgreSQL 15+
(docker-compose uses 16, Testcontainers uses 17).

### `exercise_sessions`

| column | type | notes |
|---|---|---|
| `id` | UUID PK | |
| `learning_card_id` | UUID NOT NULL FK → learning_cards | |
| `user_id` | UUID NOT NULL FK → users | denormalized for single-table ownership checks |
| `aggregate_score` | INTEGER NULL | 0–100, set on completion |
| `started_at` | TIMESTAMPTZ NOT NULL | |
| `completed_at` | TIMESTAMPTZ NULL | NULL = in progress (single source of truth) |

`CREATE UNIQUE INDEX uq_exercise_sessions_one_in_progress ON exercise_sessions (learning_card_id)
WHERE completed_at IS NULL;` This guarantees at most one open session per card, even if the
application-level lock (§5) were bypassed.

### `exercise_attempts`

| column | type | notes |
|---|---|---|
| `id` | UUID PK | |
| `session_id` | UUID NOT NULL FK → exercise_sessions | |
| `dialogue_phrase_id` | UUID NOT NULL FK → dialogue_phrases | the answered line |
| `answer_type` | answer_type NOT NULL | enum type |
| `answer_text` | TEXT NULL | the typed text for `TEXT` answers (`CHECK`: required when `answer_type = 'TEXT'`) |
| `used_hint` | BOOLEAN NOT NULL | |
| `raw_quality` | INTEGER NOT NULL | 0–5, evaluator output before hint penalty |
| `quality` | INTEGER NOT NULL | 0–5, after hint penalty; used by SM-2 |
| `correct` | BOOLEAN NOT NULL | answer matched exactly (independent of hint) |
| `evaluated_at` | TIMESTAMPTZ NOT NULL | |

The answer itself is stored so that attempts can be re-scored when the evaluator improves, and so
that odd scores can be debugged. A future `AUDIO` answer adds an `answer_media_id` column (§12).

### Indexes

```sql
CREATE INDEX idx_learning_cards_enrolment_review ON learning_cards (learning_enrolment_id, next_review_at);
CREATE INDEX idx_exercise_attempts_session ON exercise_attempts (session_id);
```

`learning_enrolments (user_id, …)` lookups are already covered by the unique constraint's index.

---

## 4. Learnable Content Resolver (content-type plug-in point)

The exercise code must work for any content type without knowing its tables. Each content type
provides one `LearnableContentResolver` bean (interface in `larm.learning`):

```java
public interface LearnableContentResolver {

    LearnableContentType supportedType();

    /** Exercise types the user can choose from for this content type. */
    Set<ExerciseType> supportedExerciseTypes();

    boolean exists(UUID learnableContentId);

    /** Ordered sub-items the user must answer when practising this card. */
    List<UUID> resolveSubItemIds(LearningCard card);

    /** Expected answer for a sub-item; empty if the sub-item does not belong to the learnable content. */
    Optional<ExpectedAnswer> resolveExpectedAnswer(UUID learnableContentId, UUID contentSubItemId);
}

public record ExpectedAnswer(String text, @Nullable String transcription) { }
```

`DialogueLearnableContentResolver` (in `larm.dialogue`) implements it for `DIALOGUE`:

| method | dialogue implementation |
|---|---|
| `resolveSubItemIds` | `dialogue_phrases.id` of the card's speaker, ordered by `order_index` |
| `resolveExpectedAnswer` | `dialogue_phrases → phrases.phrase` / `phrases.transcription`, filtered by dialogue id |

`ExpectedAnswer` is internal, so a future evaluator that needs more (e.g. the reference TTS audio)
adds a field here without any API change.

Creating cards is not part of the resolver, because what a card points to differs per content type.
`LearningEnrolmentService` switches on the content type; for `DIALOGUE` it creates one card per chosen
exercise type and speaker of the dialogue.

---

## 5. Session Lifecycle

```
[Not started]
     │  POST /exercises/sessions                     (idempotent: returns the open session if any)
     ▼
[IN PROGRESS] ── GET  /exercises/sessions/{id}            (recovery, any time)
     │         ── POST /exercises/sessions/{id}/attempts   (one answer per call; limited retries)
     │  POST /exercises/sessions/{id}/complete      (all sub-items must have ≥ 1 attempt)
     ▼
[COMPLETED]    completed_at + aggregate_score set; SM-2 applied to the card
```

Concurrency:

- **Start** locks the card row (`SELECT … FOR UPDATE`) before looking for an open session, so
  two parallel starts return the same session. The partial unique index is the safety net.
- **Attempt** and **complete** lock the session row. An attempt can never land on a session that
  is being completed, and a second complete sees `completed_at` and returns `409`.

---

## 6. API Contract

All endpoints require the JWT user (`DatabaseUserJwtAuthenticationToken`). No `/api/` prefix.
Resources of another user are reported as **404**, exactly like missing ones. Every lookup is
`WHERE id = ? AND user_id = ?`, and 404 does not reveal that the id exists.

### 6.1 Learning enrolments (`/learning-enrolments`)

**`POST /learning-enrolments`** — enrol learnable content.

```json
{ "learnableContentId": "uuid", "learnableContentType": "DIALOGUE", "exerciseTypes": ["TYPING"] }
```

- `exerciseTypes` is the complete list of types the user wants to practise; required and not empty. The user is never enrolled in a type
  they did not choose.
- Learnable content does not exist → `400` (`/problems/learnable-content-not-found`).
- A type is not in `supportedExerciseTypes()` → `400` (`/problems/unsupported-exercise-types`).
- New → `201`, creates the enrolment and one card per `chosen exercise type × speaker`, each with
  `next_review_at = now`, so it is due immediately.
- Already enrolled (active or excluded) → `200`. Clears `excluded_at` and **creates any missing
  cards** of the chosen types (e.g. when the user adds a newly released type). Existing cards
  keep their progress. Types left out of the request are switched off: their cards leave the queue, the
  progress is saved. With a single type this can't happen yet, so it is built with the second one (§12.1).

```json
{
  "id": "uuid",
  "learnableContentId": "uuid",
  "learnableContentType": "DIALOGUE",
  "exerciseTypes": ["TYPING"],
  "enrolledAt": "2026-08-15T10:00:00Z"
}
```

**`DELETE /learning-enrolments/{learningEnrolmentId}`** → `204`. Sets `excluded_at` (idempotent). Cards are kept.

**`GET /learning-enrolments?learnableContentId={uuid}&learnableContentType={type}`** → `200` with the enrolment above,
`404` if not enrolled or excluded. Used while browsing dialogues ("am I studying this?").

**`GET /learning-enrolments/{learningEnrolmentId}/cards`** → all cards of the enrolment (one per exercise type
and speaker). Used on the dialogue screen: "As Anna: next review in 3 days".

```json
{
  "cards": [{
    "learningCardId": "uuid",
    "learningEnrolmentId": "uuid",
    "exerciseType": "TYPING",
    "speakerId": "uuid-speaker",
    "nextReviewAt": "2026-08-23T00:00:00Z"
  }]
}
```

### 6.2 Queue (`GET /exercises/queue`)

Due cards (`next_review_at <= now`, enrolment not excluded), ordered by `next_review_at, id`.
Query params (all optional): `exerciseType`, `learnableContentType`, `page` (default 0), `size`
(default 20, max 100).

```json
{
  "items": [{
    "learningCardId": "uuid",
    "learningEnrolmentId": "uuid",
    "learnableContentId": "uuid",
    "learnableContentType": "DIALOGUE",
    "exerciseType": "TYPING",
    "speakerId": "uuid-speaker",
    "nextReviewAt": "2026-08-15T00:00:00Z"
  }],
  "page": 0,
  "size": 20,
  "totalElements": 12
}
```

### 6.3 Sessions (`/exercises/sessions`)

**`POST /exercises/sessions`** — start or resume.

```json
{ "learningCardId": "uuid" }
```

`201` when a session was created, `200` when the open session was returned. `404` for an unknown
or foreign card, `409` when the card's learning enrolment is excluded.

```json
{
  "sessionId": "uuid",
  "learningCardId": "uuid",
  "learningEnrolmentId": "uuid",
  "learnableContentId": "uuid",
  "learnableContentType": "DIALOGUE",
  "exerciseType": "TYPING",
  "speakerId": "uuid-speaker",
  "subItemIds": ["uuid-line-1", "uuid-line-3"],
  "maxAttempts": 5,
  "startedAt": "2026-08-15T10:00:00Z",
  "completedAt": null
}
```

`subItemIds` are the lines the user must answer, in dialogue order. The client renders the
dialogue from `GET /dialogues/{id}`, which exposes each line's `id` (see §9), and asks for input on
exactly these lines.

**`POST /exercises/sessions/{sessionId}/attempts`** — evaluate one answer.

```json
{
  "contentSubItemId": "uuid-line-1",
  "usedHint": false,
  "answer": { "type": "TEXT", "text": "Բարեւ ձեզ" }
}
```

`answer` is polymorphic on `type`. Only `TEXT` exists today; a future `AUDIO` answer becomes
`{ "type": "AUDIO", "assetId": "uuid" }` without changing this request. The answer type must suit
the card's exercise type (`TYPING` accepts `TEXT`), otherwise `400`.

```json
{
  "attemptId": "uuid",
  "contentSubItemId": "uuid-line-1",
  "usedHint": false,
  "quality": 5,
  "correct": true,
  "attemptNumber": 1,
  "maxAttempts": 5
}
```

- `quality` is after the hint penalty.
- `correct` means the answer matched exactly, independent of the hint.
- `attemptNumber` counts the attempts for this sub-item in this session, starting from 1.
- `maxAttempts` is `app.exercise.max-attempts-per-sub-item` (default 5). The limit lives on the backend
  because attempts affect the score, and because a session can be resumed on another device.
- A sub-item is closed once it is answered correctly or its attempts are used up. Using them up does not
  block completion.
- The expected text is not returned: the client already has it from `GET /dialogues/{id}`.

Errors:
- `404`: unknown or foreign session.
- `409`: the session is completed, the sub-item is already answered correctly, its attempts are used up, or the sub-item is not part of this session (e.g. the other
  speaker's line).
- `400`: validation failed (missing `answer`, missing `text`, unknown `type`, unsuitable type).

**`GET /exercises/sessions/{sessionId}`** — recovery after app restart.

```json
{
  "session": { "...": "same object as the start response" },
  "attemptedSubItems": [{
    "contentSubItemId": "uuid-line-1",
    "attempts": [
      { "attemptId": "uuid", "answerType": "TEXT", "answerText": "Բարև", "usedHint": false,
        "quality": 2, "correct": false, "evaluatedAt": "2026-08-15T10:01:00Z" }
    ]
  }],
  "pendingSubItemIds": ["uuid-line-3"]
}
```

**`POST /exercises/sessions/{sessionId}/complete`** — seal and schedule. No body.
`409` if any sub-item has no attempt, or if the session is already completed.

```json
{
  "sessionId": "uuid",
  "completedAt": "2026-08-15T10:12:00Z",
  "aggregateScore": 75,
  "nextReviewAt": "2026-08-30T10:12:00Z"
}
```

The API exposes only algorithm-independent scheduling data (`nextReviewAt`, scores). SM-2 internals
(ease factor, interval, repetition count) stay in the database, so the algorithm can be replaced
without changing the API.

---

## 7. Evaluation & SM-2

### 7.1 Typing evaluation

Both texts are normalized before comparison:
1. Unicode NFKC. This maps the Armenian ligature `և` to `եւ`, so `Բարև` equals `Բարեւ`.
2. `toLowerCase(Locale.ROOT)`.
3. Remove punctuation (`\p{P}`). This covers `՞ ՛ ՜ ։ ՝` as well as ASCII.
4. Collapse whitespace and trim.

Exact match → `rawQuality = 5`, `correct = true`. Otherwise normalized Levenshtein similarity:
`> 0.8 → 4`, `> 0.6 → 3`, `> 0.4 → 2`, `> 0.2 → 1`, else `0`. An answer that is empty after
normalization (e.g. only punctuation) → `0`; blank text is rejected with `400`.

Hint penalty: `quality = max(0, rawQuality - 1)` when `usedHint`. The penalty is a constant in
`ExerciseSessionService`.

### 7.2 SM-2 (run once, on complete)

```
subItemMean(i)   = mean of the attempt qualities of sub-item i          (retries lower the mean)
sessionMean      = mean of all subItemMean(i)                           (unrounded)
q                = round(sessionMean)                                   (SM-2 input, 0..5)
aggregateScore   = round(sessionMean / 5 * 100)                         (0..100, e.g. 75)

if q >= 3:
    repetitionCount += 1
    intervalDays = 1 if repetitionCount == 1
                   6 if repetitionCount == 2
                   round(intervalDays * easeFactor) otherwise           (previous ease factor)
    easeFactor   = max(1.3, easeFactor + 0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))
else:
    repetitionCount = 0
    intervalDays    = 1
    easeFactor      unchanged

nextReviewAt = now + intervalDays days;  updatedAt = now
```

A session with zero sub-items is rejected before SM-2 runs (409). The algorithm itself also
rejects empty input. "Now" comes from an injected `java.time.Clock` so tests are deterministic.

---

## 8. Package Structure

Follows the existing layout: entities and enums in `dao.entities`, repositories in `dao.repository`,
services in domain packages, HTTP in `api.*`. Services return records ("resources") built inside
the transaction. With `open-in-view: false`, mapping lazy entities in a controller would throw
`LazyInitializationException`.

| Package | Contents |
|---|---|
| `dao.entities` | `LearningEnrolment`, `LearningCard`, `ExerciseSession`, `ExerciseAttempt`, enums `LearnableContentType`, `ExerciseType`, `AnswerType` |
| `dao.repository` | repositories for the four entities; `DialoguePhraseRepository`, `DialogueSpeakerRepository` (read queries for the resolver and for creating cards) |
| `learning` | `LearnableContentResolver`, `LearnableContentResolverProvider` (lookup by type), `ExpectedAnswer`, `LearningEnrolmentService`, resource records |
| `exercise` | `ExerciseSessionService`, `ExerciseQueueService`, `Answer`/`TextAnswer`, resource records |
| `exercise.evaluation` | `AnswerEvaluator`, `AnswerEvaluatorProvider`, `Evaluation`, `TypingAnswerEvaluator`, `UnsupportedAnswerTypeException` |
| `exercise.srs` | `Sm2Algorithm`, `Sm2Input`, `Sm2Result` |
| `dialogue` | `DialogueLearnableContentResolver` |
| `core.exception` | existing `EntityNotFoundException` (404), new `ConflictException` (409) |
| `api.learning` | `LearningEnrolmentsApi`, controller, DTOs, mapper |
| `api.exercises` | `ExercisesApi`, controller, DTOs (incl. polymorphic `AnswerRequest`), mapper |

Dependencies point one way: `exercise → learning → dao`. `learning` never imports `exercise`.

---

## 9. Changes to Existing Code

- `GetDialogueResponse.DialoguePhraseResponse` gains `id` (the `dialogue_phrases.id`). This is
  additive. The client needs it to match `subItemIds` to lines. `phrase.id` cannot be used because
  phrases are deduplicated: the same phrase used twice in a dialogue has one id.
- `GlobalControllerAdvice` gains handlers for `ConflictException` (409) and
  `UnsupportedAnswerTypeException` (400).
- A `Clock` bean (`config.ClockConfig`) is added; `BaseIT` replaces it with a fixed clock.

---

## 10. Testing Strategy

Integration tests follow the existing conventions (`DialogueControllerIT`):

- **State is prepared with SQL fixtures; each test calls only the endpoint under test.**
  Fixtures use hard-coded UUIDs and timestamps, and the clock is fixed, so responses are compared
  in full against JSON files with `JsonCompareMode.STRICT`.
- **Mutating calls also assert the resulting database rows.**
- Test names follow `endpoint_condition`, e.g. `startSession_whenSessionInProgress`.
- The existing `insert-dialogue.sql` (two speakers, three lines, with transcriptions) is the
  dialogue for all SRS tests.

| Test | Covers |
|---|---|
| `LearningEnrolmentsControllerIT` | enrol new (cards per speaker), re-enrol excluded (progress kept), enrol active, enrol unknown content, unsupported exercise type, validation, exclude, exclude foreign, lookup (found / excluded / not enrolled), cards (found / foreign) |
| `ExercisesControllerStartSessionIT` | new, resume, excluded enrolment, foreign card |
| `ExercisesControllerGetSessionIT` | in progress, hint used, completed, foreign session |
| `ExercisesControllerSubmitAttemptIT` | correct incl. `և` normalization, wrong, hint, retry, attempt limit, already answered, answered in a previous session, other speaker's line, completed session, foreign session, invalid answer |
| `ExercisesControllerCompleteSessionIT` | happy path with retries + hint, perfect answers, failed answers, nothing to answer, pending, already completed |
| `ExercisesControllerGetQueueIT` | due vs future card, no filters (null parameters), filters, excluded enrolment |
| `Sm2AlgorithmTest` | interval progression, reset, ease factor unchanged on failure, ease factor floor, averaging, score not a multiple of 20, empty input rejected |
| `TypingAnswerEvaluatorTest` | exact, case, `և`/`եւ`, punctuation incl. `՞`, whitespace, typo, incomplete, mismatch, empty |
| `JpaEntitiesIT` | `toString`/`equals`/`hashCode` of the four new entities |

---

## 11. Error Handling

| Situation | Status | Exception |
|---|---|---|
| Learning enrolment / card / session / learnable content not found, or owned by another user | 404 | `EntityNotFoundException` |
| Starting a session on an excluded enrolment | 409 | `ConflictException` |
| Sub-item not part of the session | 409 | `ConflictException` |
| Attempt on, or completion of, a completed session | 409 | `ConflictException` |
| Sub-item already answered correctly | 409 | `SubItemAlreadyAnsweredException` |
| All attempts for the sub-item used | 409 | `AttemptLimitReachedException` |
| Completing with pending sub-items | 409 | `ConflictException` |
| Exercise type not supported by the content type | 400 | `UnsupportedExerciseTypesException` |
| Answer type unsuitable for the exercise type | 400 | `UnsupportedAnswerTypeException` |
| Bean validation / unreadable JSON | 400 | existing `ValidationControllerAdvice` / Spring defaults |

---

## 12. Extension Guide

### 12.1 Spoken answers (`SPEAKING`)

| Change | Where | Breaks clients? |
|---|---|---|
| `ExerciseType.SPEAKING`, `AnswerType.AUDIO` + migration adding the values to the two enum types | `dao.entities`, Flyway | no (new values) |
| Upload endpoint for the recording (reusing `ObjectStorageService` / `medias`) returning an asset id | new `api` endpoint | no (new endpoint) |
| `AudioAnswerRequest { type: "AUDIO", assetId }` subtype, `AudioAnswer` domain record | `api.exercises`, `exercise` | no (new subtype) |
| `answer_media_id` column on `exercise_attempts` + CHECK `AUDIO ⇒ answer_media_id NOT NULL` | Flyway, `ExerciseAttempt` | no |
| `SpeakingAnswerEvaluator implements AnswerEvaluator` | `exercise.evaluation` | no |
| Optional extra feedback, e.g. `recognizedText` on the attempt response | `api.exercises` | no (new nullable field) |
| `DialogueLearnableContentResolver.supportedExerciseTypes()` returns `TYPING, SPEAKING` | `dialogue` | no |
| `GET /learnable-content-types` returning the supported exercise types per content type, so clients can offer the choice | new `api` endpoint | no (new endpoint) |
| `POST /learning-enrolments` switches off the types left out of `exerciseTypes` and back on the ones chosen again: nullable `excluded_at` on `learning_cards`, respected by queue, session start and `exerciseTypes` in the response | `learning`, `dao`, Flyway | no (already the documented contract) |

Already enrolled users do **not** get speaking cards automatically, so there is no data migration. They
opt in by enrolling again with `TYPING, SPEAKING`, see "A new exercise type appears" in `docs/spaced-repetition.md`.
Test it in `LearningEnrolmentsControllerIT`: enrolled with `TYPING`, enrol with `TYPING, SPEAKING` → typing cards untouched,
speaking cards created for every speaker.

If evaluation becomes slow enough to need asynchronous processing, `quality`/`correct` become
nullable with an evaluation status. That is a migration plus a new optional response field, not a
redesign. Until then evaluation stays synchronous, like the existing multi-second Gemini chat
endpoint.

### 12.2 New content type (e.g. `VOCABULARY`)

Add the Java enum value and a migration with `ALTER TYPE learnable_content_type ADD VALUE …`, then implement `LearnableContentResolver` for it. No exercise
code changes.

---

## 13. Out of Scope / Follow-ups

- A list of completed sessions (history). It is a separate feature, nothing here depends on it.
- Display data in queue items (dialogue title, speaker name). Today the client fetches the
  dialogue separately; adding a `title` field later is additive.
- Daily limit for new cards (enrolling 30 dialogues makes 60 cards due today).
- `phrases.transcription NOT NULL`. Transcription is optional in the save-dialogue request today,
  so making it mandatory is a separate change to validation plus a data migration.
