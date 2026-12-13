# Spaced repetition

The user picks a dialogue to study, and the app brings it back for review just before they would forget it.
The better they know it, the longer the pause between reviews.

## What is stored

```
LearningEnrolment      "I'm studying this dialogue"
  └─ LearningCard      "when I should practise Anna's lines again"
       └─ ExerciseSession   "one run through Anna's lines"
            └─ ExerciseAttempt   "one answer for one line"
```

## The flow

As an example, take a dialogue between Anna and Aram.

1. **Start studying the dialogue** (`POST /learning-enrolments`).
   Creates the enrolment and two cards, one for playing Anna and one for playing Aram. Both are due right away.
2. **See what to practise today** (`GET /exercises/queue`).
   Returns the cards whose review date has come.
3. **Start a session** (`POST /exercises/sessions`).
   The user picks Anna's card and gets the list of her lines. If they already have an unfinished session for this card,
   they get that one back.
4. **Answer line by line** (`POST /exercises/sessions/{sessionId}/attempts`).
   Each answer is compared with the real line and graded from 0 to 5. Using a hint costs 1 point.
   The user can retry a line, but every try counts.
5. **Complete the session** (`POST /exercises/sessions/{sessionId}/complete`).
   Possible only when every line has an answer. Calculates the score and moves Anna's card to its next review date.
   Aram's card doesn't change.

If the user closes the app in the middle, `GET /exercises/sessions/{sessionId}` shows what is already answered and what
is left. Completed sessions are in `GET /exercises/history`.

To stop studying the dialogue, call `DELETE /learning-enrolments/{learningEnrolmentId}`. It leaves the queue, but the
progress is kept. Adding the dialogue again continues from the same place.

## How the next review date is chosen

This is done by `Sm2Algorithm`, based on the SM-2 algorithm.

First, the session gets one grade from 0 to 5: the tries of each line are averaged, then the lines are averaged.

* **Grade 3 or higher: passed.** The next review is in 1 day after the first pass, in 6 days after the second one, and
  after that the previous pause is multiplied by the card's ease factor. The ease factor starts at 2.5. Grade 5
  raises it, 4 keeps it, and 3 lowers it, but never below 1.3.
* **Below 3: failed.** The next review is tomorrow, and the pauses start again from 1 day. The ease factor stays the same.

For example, if every session is perfect, the pauses are 1, 6 and 16 days, and they keep growing up to 10 years.

## Adding more later

* **New way of practising** (e.g. speaking): a new `ExerciseType` with its own `AnswerEvaluator`. It gets separate cards,
  so typing and speaking progress don't mix.
* **New kind of content** (e.g. single phrases):
  * A new `LearnableContentType` with its own `LearnableContentResolver`, which tells the exercises what has to be
    answered and what the right answer is.
  * A new subclass of `LearningEnrolment`, and a column with a foreign key and the same two constraints as `dialogue_id`.
    `LearningEnrolmentStore` finds and creates it.
  * Cards and attempts currently point to dialogue speakers and lines, so decide there what the new content needs.
