# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Backend for an Armenian language learning assistant: Spring Boot 4, Java 25, Spring AI (Google Gemini for dialogue generation and embeddings), PostgreSQL + pgvector, Flyway, Piper TTS (separate HTTP service) for Armenian speech synthesis. Base package: `com.blbulyandavbulyan.larm`.

## Commands

```bash
docker compose up -d                 # Postgres (pgvector) on :5432 + Piper TTS on :5000
mvn clean compile                    # also runs Checkstyle + PMD (both bound to compile, build fails on violations) and Hibernate bytecode enhancement
mvn verify                           # unit tests (surefire) + integration tests (*IT, failsafe) — use this, not `mvn test`
mvn test -Dtest=ArchitectureTest     # single unit test
mvn verify -Dtest=NONE -Dsurefire.failIfNoSpecifiedTests=false -Dit.test=DialogueControllerIT   # single IT
mvn test-compile org.pitest:pitest-maven:mutationCoverage   # mutation testing (80% threshold, history in .pitest/)
```

- Integration tests need Docker (Testcontainers starts `pgvector/pgvector:pg17`).
- Running the app locally: Spring profile `local`, env vars `GEMINI_API_KEY` and `STORAGE_FOLDER_NAME` (existing directory for stored audio files; default is a Linux path). JWT auth is validated against a Supabase issuer configured in `application-local.yaml`.
- Hibernate bytecode enhancement (`hibernate-maven-plugin`, `compile` phase) is required for lazy-loading large fields such as embeddings. In IntelliJ, don't delegate build to Maven; instead add a "Run Maven Goal: compile" step *after* "Build" in the run config's "Before launch" list, otherwise IDE builds overwrite the enhanced classes.
- CI (`.github/workflows/maven.yml`): compile → test → verify → Pitest → SonarCloud.

## Generated files

**NEVER edit these files manually!** They are generated automatically during `mvn verify`:

- `openapi.yaml`: from the Swagger annotations
- `docs/generated/DomainModel.puml`: from the JPA entities
- `docs/generated/DB.puml`: from the database schema after all Flyway migrations

## Architecture

Request flow: `api` (controllers) → `core` (orchestrators) / domain services → `dao` (JPA entities + repositories).

- **`api`**: outward-facing layer. Each feature subpackage has a `*Api` interface carrying all Spring MVC mapping + Swagger/OpenAPI annotations, a package-private `*Controller` implementing it, request/response records, and hand-written `@Component` mappers converting to/from internal resources. Error handling lives in `api.advice`.
- **`core`**: cross-domain orchestration. `DialogueOrchestrator.saveDialogue` vectorizes the dialogue (embedding), runs each title/speaker/phrase through `PhraseProcessor` (TTS via Piper → store audio via `ObjectStorageService` → build media metadata), then persists through `DialogueSavingService`.
- **`ai`**: `ai.chat.DialogueChatService` calls Gemini via `ChatClient` with the system prompt `src/main/resources/prompts/ARMENIAN-DIALOGUE-GENERATOR.md`, chat memory (window of 10, keyed by `userId:chatId`), and `JakartaValidationAdvisor`, which validates the structured output with Jakarta Validation and re-prompts the LLM (up to 5 attempts) before throwing `UnfixableValidationException`. `ai.embedding` builds dialogue embeddings; `ai.tts` is the Piper REST client.
- **`dialogue`, `phrase`, `asset`, `user`, `storage`**: domain services. Phrases are deduplicated by text on save (`PhraseStoringService`). `storage.local.LocalObjectStorageService` is the only storage impl and guards against path traversal.
- **`security`**: OAuth2 resource server (JWT); `DatabaseUserJwtConverter` maps the JWT to a DB user, exposed to controllers as `DatabaseUserJwtAuthenticationToken`. `app.security.enabled=false` permits all requests.
- **Schema** is managed only by Flyway (`src/main/resources/db/migration`); add a new `V<n>__*.sql` rather than editing existing ones.

### Enforced architectural rules (`ArchitectureTest`)

- Nothing outside `api` may depend on `api` (checked both in bytecode via ArchUnit and in source via JavaParser, to catch inlined constants). Internal code uses its own `*Resource`/`*Parameters` records instead of API DTOs.
- Swagger annotations (`io.swagger..`) only inside `api`.
- `api.chat`, `api.assets`, `api.phrases` must not depend on each other; `api.advice` and `api.openapi` are self-contained.

### Testing conventions

INTEGRATION TESTS ARE THE MAIN TESTS IN THIS PROJECT!
We do not mock services and write a bunch of stupid unit tests for them!
Everything is tested via MockMvc hitting the API endpoint asserting the response and (if needed) the database state after that.
The testcontainers are also used because of that.
The only things which are mocked are "external dependencies", which I cannot just launch in a test container:
* text-to-speech
* LLM to which application might make a request
* embedding model
The reason why we do that, is because mocking services and unit testing them is stupid, if they can be just tested via the API itself.

THE ONLY exception to this rule, is whenever something is a "complex algorithm" with a bunch of edge cases → then it must be unit tested, but it does not mean that we must "mock it" in integration tests!

* `mvn verify` - launches ALL tests from the project unit + integration
* `mvn test` - launches ONLY unit tests!

The reason why I prefer integration tests in this case are:
* easier to maintain the tests
* easier to refactor the code, cause integration tests are coupled only to the API and the database schema (mostly, because sometimes we do `Mockito.verify` on a spy beans or so)
* if everything is tested via unit tests only → it becomes fragile, everything is green, works together, but as soon as you launch the app, something breaks
* this app INTERACTS with DATABASE mostly, so this is also the reason why integration tests are preferred here

Therefore, if you asked to do something, for any change use `mvn verify` to launch ALL the tests.
The pipeline here is not that slow, so it is not like it will run for hours.

`mvn verify` needs Docker running, and if it isn't, stop and tell the user instead of falling back to mvn test, `mvn test` is never a substitute for `mvn verify`.
**Never** report a change as verified or done unless `mvn verify` passed.

#### Mutation testing
Only run it if `mvn verify` passed.

Keep in mind, that there is also mutation testing present, and making it so that as many mutations as possible are covered (if something is impossible to cover → report that and explain why) → is essential.
Not just to get the "green checkmark" on github, but to get the truly working application which follows all the requirements.

To run the mutation testing, run this command:
```
mvn test-compile org.pitest:pitest-maven:mutationCoverage
```
The mutation testing must be run after each feature implementation, to ensure that new code is properly tested.
The mutation testing step is also included in the github pipeline, so the results could be fetched from there as well, if it already finished.
Typically, local machine runs the mutation tests faster than github runner, so this is also important to consider in order to not wait for pipeline to finish.
The mutation testing is the "pre final" step, before you say that you implemented the feature, you must run it first.

- Name the integration tests of a controller `<ControllerName>IT`, e.g. `BooksControllerIT` for `BooksController`. If the class gets too big, split it into one class per endpoint: `<ControllerName><MethodName>IT`, e.g. `BooksControllerGetBookIT` and `BooksControllerRenameBookIT`. **Never** mix both styles for the same controller, and **never** use a name of a controller which does not exist.
- Integration tests extend `BaseIT`: Testcontainers Postgres, MockMvc, WireMock for Piper (`PiperWireMock`), and `@MockitoBean` for the Gemini `Client`, `EmbeddingModel` and `JwtDecoder`. After each test it truncates data (`sql-test-scripts/drop-all-data-after-test.sql`), clears caches and the temp storage dir.
- **NEVER verify the database state in a test with production repositories, queries or services!** It is an anti-pattern: the test would check production code with that same production code, so a bug in a query hides itself.
  - Use a separate repository in the test scope: `Test<Entity>Repository` in `<feature>.dao`, e.g. `TestExerciseSessionRepository`. If there is none for the entity yet, create it.
  - Prefer the default Spring methods (`findById`, `findAll`, `count`...). The only custom methods allowed there are `find...Eagerly` ones: a trivial select by id (or of everything) with an `@EntityGraph` which fetches all that the assertions need. **Never** copy a production query; filter in the test code instead.
  - This applies even when only a default method like `findById` or `count` is needed: never inject a production repository to verify the state.
- **Assert the stored state as a whole object, NEVER with `tuple(...)` or field by field on entities!** The steps:
  1. `Test<Entity>Repository` fetches the entity eagerly.
  2. A `<Entity>RecordAssertHelper` (in `<feature>.util`, imported in `BaseIT`) converts it to a `<Entity>Record` (in `<feature>.dao.projections`) which has all the fields important for assertions.
  3. A `<Entity>Mother` (in `<feature>.dao`) builds the expected record; the test overrides only what the tested operation changes.
     Always write the mother's name: `BookMother.NewBook.builder()`, **never** import the nested interface and write just `NewBook.builder()`. Otherwise it is unclear which mother it comes from, and different mothers can have nested interfaces with the same name.
     - Before creating a new mother, check if there is already one for this entity.
     - Each nested interface **declares its values as constants** (`ID`, `TITLE`...) and uses them in `builder()`, no literals there. A value which belongs to another entity comes from the mother of that entity, e.g. `AuthorMother.StoredAuthor.ID`.
     - Ids are declared **only** in the mothers, **never** in a shared "test data" class. If a test needs only the id, a nested interface with just `ID` is enough.
     - `builder()` and `build()` **never** take parameters, otherwise it is a constructor which only looks like a builder. The mother has a default for everything except for generated ids, the test overrides the rest with `.with...(...)`.
  4. The test compares them with `usingRecursiveComparison()`, ignoring only the fields which are really unpredictable, e.g. generated ids. `Instant`s are predictable when they come from the mocked `clock` (`TestTime.NOW`), so compare them.

  A mini example (`Book` is made up):
  ```java
  @Test
  @Sql(SqlScripts.BOOK)
  void renameBook() throws Exception {
      mockMvc.perform(patch("/books/{bookId}", BookMother.StoredBook.ID)
                      .contentType(MediaType.APPLICATION_JSON)
                      .content(readResourceToString("/requests/book/rename/rename-book-request.json")))
              .andExpect(status().isOk());

      bookRecordAssertHelper.assertThatBookWithId(BookMother.StoredBook.ID)
              .get()
              .usingRecursiveComparison()
              .isEqualTo(BookMother.StoredBook.builder()
                      .withTitle("New title")
                      .withUpdatedAt(TestTime.NOW)
                      .build());
  }
  ```
- **Never** put `@Transactional` on a test to get rid of a `LazyInitializationException`: it hides real lazy loading bugs in the production code. Fetch eagerly in the test repository instead.
- Test data is seeded with SQL scripts in `src/test/resources/sql-test-scripts/`, their paths are constants in `SqlScripts`. Object Mothers (`*Mother`) build test objects; `@WithMockDatabaseUser` sets up an authenticated user.
- JSON fixtures of OUR API (the endpoints this application provides) live under `src/test/resources/`, grouped by feature and operation:
  - requests: `requests/<feature>/<operation>/<operation>-<case>-request.json`
  - expected responses: `responses/<feature>/<operation>/<operation>-<case>-response.json`, e.g. `responses/dialogue/save/save-dialogue-too-long-phrase-response.json`
  - **Never** build the request JSON in Java: no text blocks with `.formatted(...)`, no `.replace(...)` on another fixture, no helpers which take the field values. Each different request has its own file, so that it is visible what exactly is sent; tests which send the same request share the file.
  - **Never** put data of external services we depend on (e.g. LLM responses) in `requests/` or `responses/`. It goes in its own folder, e.g. mocked LLM responses are in `structured-dialogue/`.
- PMD requires JUnit 5 test classes/methods to be package-private.

## Design docs

Feature designs and implementation plans live in `docs/superpowers/specs/` and `docs/superpowers/plans/` (dated filenames); check for an existing spec/plan before implementing a feature. `TODO.md` tracks outstanding work.
