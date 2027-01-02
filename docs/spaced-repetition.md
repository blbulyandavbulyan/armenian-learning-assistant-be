# Spaced repetition

The user picks a dialogue to study, and the app brings it back for review just before they would forget it.
The better they know it, the longer the pause between reviews.

## What is stored

```
LearningEnrolment      "I'm studying this dialogue"
  └─ LearningCard      "when I should practise the dictation of Anna's lines again"
       └─ ExerciseSession   "one run through Anna's lines"
            └─ ExerciseAttempt   "one answer for one line"
```

## The flow

As an example, take a dialogue between Anna and Aram.

1. **Start studying the dialogue** (`POST /learning-enrolments`).
   The user chooses how they want to practise, for example `DICTATION`. The endpoint creates the enrolment and one card per chosen
   exercise type and speaker: here two, one for the dictation of Anna's lines and one for Aram's. Both are due right away.
2. **See what to practise today** (`GET /exercises/queue`).
   Returns the cards whose review date is today or earlier. The time of the day doesn't matter.
3. **Start a session** (`POST /exercises/sessions`).
   The user picks Anna's card and gets the list of her lines. If they already have an unfinished session for this card,
   they get that one back.
4. **Answer line by line** (`POST /exercises/sessions/{sessionId}/attempts`).
   Each answer is compared with the real line and graded from 0 to 5. Case and punctuation count, only extra spaces are
   ignored. Using a hint costs 1 point.
   The user can retry a line until the answer is correct or the attempts are used up (5 by default,
   `app.exercise.max-attempts-per-sub-item`). Every try counts: the line's grade is their average.
   The response says which attempt it was (`attemptNumber`) and how many are allowed (`maxAttempts`). After that the line
   is closed, and answering it again returns `409`.
5. **Complete the session** (`POST /exercises/sessions/{sessionId}/complete`).
   Possible only when every line has an answer. Calculates the score and moves Anna's card to its next review date.
   Aram's card doesn't change.

If the user closes the app in the middle, `POST /exercises/sessions` with the same card returns the same open session, and its attempts are kept.
For each line the response says if it is already answered correctly (`answeredCorrectly`) and how many attempts are left (`attemptsLeft`).

To stop studying the dialogue, call `DELETE /learning-enrolments/{learningEnrolmentId}`. It leaves the queue, but the
progress is kept. Adding the dialogue again continues from the same place.

## How the frontend uses it

The user is only enrolled in the exercise types they chose. A new exercise type is never added for them automatically.

### Dialogue screen: "am I studying this?"

```
GET /learning-enrolments?learnableContentId={dialogueId}&learnableContentType=DIALOGUE
```

* `404` with type `/problems/active-learning-enrolment-not-found`: not studying it, show the "Study" button.
* `200`: studying it. `exerciseTypes` says which exercise types are switched on:

```json
{
  "id": "1a1a1a1a-0000-0000-0000-000000000001",
  "learnableContentId": "99999999-9999-9999-9999-999999999999",
  "learnableContentType": "DIALOGUE",
  "exerciseTypes": ["DICTATION"],
  "enrolledAt": "2026-08-15T10:00:00Z"
}
```

### The user starts studying

```
POST /learning-enrolments
{ "learnableContentId": "{dialogueId}", "learnableContentType": "DIALOGUE", "exerciseTypes": ["DICTATION"] }
```

Returns the same body as above: `201` if the enrolment is new, `200` if it already existed. While there is only `DICTATION`,
the frontend doesn't have to ask anything and can always send `["DICTATION"]`.

`exerciseTypes` is always the complete list of what the user wants to practise, not a list of types to add.

An empty or missing `exerciseTypes` is a `400`. So is a type which this content doesn't support
(`/problems/unsupported-exercise-types`).

### The user practises

Steps 2 to 5 of the flow above. Each card in the queue has an `exerciseType`, which tells the frontend which screen to
open. To show only one kind of exercise, use `GET /exercises/queue?exerciseType=DICTATION`.

### A new exercise type appears

Say `SPEAKING` was released, and the user already studies the dialogue with `DICTATION`.

1. Nothing changes for the user: no new cards, and the enrolment still returns `"exerciseTypes": ["DICTATION"]`.
2. The frontend compares the types the content supports with `exerciseTypes` of the enrolment. `SPEAKING` is only in the
   first list, so it shows that toggle switched off, maybe with a small "new" badge.
3. The user switches it on, and the frontend sends the same request as for enrolling, with all the
   types which are on now:

   ```
   POST /learning-enrolments
   { "learnableContentId": "{dialogueId}", "learnableContentType": "DIALOGUE", "exerciseTypes": ["DICTATION", "SPEAKING"] }
   ```

4. The answer is `200` with `"exerciseTypes": ["DICTATION", "SPEAKING"]`. Only the speaking cards are created, due right away.
   The dictation cards and their progress are untouched.

If the user ignores it, nothing happens. The backend doesn't remember that a "new" badge was dismissed; that is up to the
frontend.

### The user switches an exercise type off

The user has `DICTATION` and `SPEAKING`, but wants only `DICTATION` from now on. Again the same request, without `SPEAKING`:

```
POST /learning-enrolments
{ "learnableContentId": "{dialogueId}", "learnableContentType": "DIALOGUE", "exerciseTypes": ["DICTATION"] }
```

The answer is `200` with `"exerciseTypes": ["DICTATION"]`. The speaking cards leave the queue, so the user doesn't have to
study them any more. Their progress is only saved: if the user switches `SPEAKING` on again, it continues from there
instead of starting from zero.

To switch off the last type, stop studying the dialogue with `DELETE`, because the list can't be empty.

An old version of the app can meet a type it doesn't know yet (e.g. the user switched it on in a newer version on another
device). It should not show such a type, but still send it back in `exerciseTypes`, otherwise it would switch it off.

### The user stops studying, then comes back

`DELETE /learning-enrolments/{learningEnrolmentId}` stops the whole dialogue, with all its exercise types. To come back,
the user enrols again and gets exactly the types in that request, with their saved progress.

### Not built yet

There is only `DICTATION` so far, so nothing can be switched on or off yet. Build these together with the second type:

* **Which types does the content support?** `GET /learnable-content-types`, so that the frontend doesn't hardcode it:

  ```json
  { "learnableContentTypes": [{ "type": "DIALOGUE", "supportedExerciseTypes": ["DICTATION", "SPEAKING"] }] }
  ```

* **Switching off the types which are left out of the request.** The request already looks as described above, but the
  backend only creates cards so far. Switched off cards need an `excluded_at`, like enrolments have.

## How the next review date is chosen

This is done by `Sm2Algorithm`, based on the SM-2 algorithm.

First, the session gets one grade from 0 to 5: the tries of each line are averaged, then the lines are averaged.

* **Grade 3 or higher: passed.** The next review is in 1 day after the first pass, in 6 days after the second one, and
  after that the previous pause is multiplied by the card's ease factor. The ease factor starts at 2.5. Grade 5
  raises it, 4 keeps it, and 3 lowers it, but never below 1.3.
* **Below 3: failed.** The next review is tomorrow, and the pauses start again from 1 day. The ease factor stays the same.

For example, if every session is perfect, the pauses are 1, 6 and 16 days, and they keep growing up to 10 years.

## Why it is built this way

* **The next review is a date, not a moment.** "Review it tomorrow" must mean the whole day, not "from 22:00, because you
  finished at 22:00". What already happened (attempts, completed sessions) is stored as a moment in UTC.
  * What day is "today" is decided only in `StudyCalendar`, in the timezone `Asia/Yerevan`, which is set in
    `ClockConfig`. It doesn't depend on the timezone of the computer or container where the app runs.
  * For users in other timezones: store the timezone name (`Asia/Yerevan`, not `+04:00`) in `users` and use it in
    `StudyCalendar`. The saved dates don't change.
  * Rejected: the client sends today's date. Every endpoint which needs "today" would have to get it, not only the queue.
* **Real foreign keys, not just ids.** At first, enrolments, cards and attempts stored plain ids of the content. The
  database didn't check them, it wasn't obvious what they point to, and they were missing from the database diagram.
  * Each content type has its own column in `learning_enrolments` (`dialogue_id`) and its own subclass of
    `LearningEnrolment`, so an enrolment can't have getters for content it isn't about.
  * Rejected: a separate link table per content type. The database can't easily guarantee that every enrolment has content.
  * Cards and attempts simply point to the speaker and the line. Rejected for now: wrapping these in an `@Embeddable`. It
    would hold only one field. Reconsider it when a second content type needs its own foreign key there.
* **The user chooses the exercise types.** Nobody should be forced to study something they didn't pick, so a new type is
  never added to existing enrolments automatically.
* **`POST /learning-enrolments` also updates an existing enrolment.** The frontend sends the same request to start, change
  the exercise types or come back. Rejected: a separate `PUT`. The frontend would have to know whether an enrolment
  exists, but `GET` returns `404` for one the user has stopped studying.
* **No default values in the database for the progress of a card.** A forgotten value should fail, not silently become 0.

## Adding more later

* **Editing dialogues:** Right now, there is no plan to add it, BUT sessions don't store which lines they had, and
  attempts don't store the expected answer. Save both **before the first edit** is possible. Otherwise old sessions
  change, and the original data is lost.
* **New way of practising** (e.g. speaking): a new `ExerciseType` with its own `AnswerEvaluator`. It gets separate cards,
  so dictation and speaking progress don't mix. Don't create these cards for existing enrolments in a migration: the user
  decides whether they want the new type. Build what is listed in "Not built yet" together with it.
* **New kind of content** (e.g. single phrases):
  * A new `LearnableContentType` with its own `LearnableContentResolver`, which tells the exercises what has to be
    answered and what the right answer is.
  * A new subclass of `LearningEnrolment`, and a column with a foreign key and the same two constraints as `dialogue_id`.
    `LearningEnrolmentStore` finds and creates it.
  * Cards and attempts currently point to dialogue speakers and lines, so decide there what the new content needs.
