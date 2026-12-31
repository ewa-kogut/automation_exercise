# Copilot instructions

The full rules for AI coding agents are in `AGENTS.md` at the repository root. Read it before
changing code. If this file and `AGENTS.md` differ, `AGENTS.md` is right.

The most important rules, in short:

## Project

- UI (Selenium 4) and API (REST Assured 5) tests for https://automationexercise.com.
- Java 21, Maven Wrapper (`./mvnw`, Maven is not installed globally), JUnit 5, AssertJ, Awaitility.
- Two Maven modules: `core-libraries` (`com.qa.core`, reusable framework: `BasePage`,
  `BaseApiClient`, `Config`, drivers, JUnit extensions) and `shop-tests` (`com.qa.automation`,
  everything about this site). Core never depends on the shop: no site URLs, locators or texts.
- In `shop-tests`: page objects in `src/main/java/com/qa/automation/pages/`, API clients in
  `api/clients/`, tests in `src/test/java/com/qa/automation/webui/` and `api/`. Cucumber steps in
  `bdd/`, `.feature` files in `src/test/resources/features/`.

## Code style

- Google Java Style: 2-space indent, +4 for continuation lines, 100-character lines.
- Static imports first, then all other imports in one ASCII-sorted block.

## Tests

- Every test has `// Arrange`, `// Act` and `// Assert` sections, a `@DisplayName` and a unique
  `@Tag` ID: `TC-xx` for UI, `API-xx` for API. Cucumber scenarios carry a `@BDD-xx` tag instead; the
  scenario name and Given/When/Then replace `@DisplayName` and Arrange/Act/Assert.
- Use AssertJ `assertThat` with `.as(...)` descriptions for boolean checks.
- Tests are independent. Each UI test gets a fresh browser from `WebTestBase`.
- Only classes that contain tests end with `Tests`.

## Page objects

- Extend `BasePage` and use its wait helpers (`click`, `type`, `getText`, `isVisible`...).
- Never use `Thread.sleep` or raw `driver.findElement`.
- Locators are `private final By` fields. Prefer `data-qa`, then `id`, then short CSS. XPath only
  when matching on text is unavoidable.
- No assertions in page objects: they return values, the test asserts.

## API

- The API answers HTTP 200 even for errors; the real status is `responseCode` in the body. Parse it
  with `JsonPath.from(response.asString())` and assert the HTTP status, `responseCode` and
  `message`.
- Tests call client methods only, one client class per resource.

## Secrets

- Read settings with `Config.get` / `Config.getRequired`. Never hard-code URLs or credentials.
- Never put real credentials in test parameters, logs or reports. Send them with
  `BaseApiClient.unloggedRequest()`.

## Documentation

- When tests change, update `README.md` (*Project Structure*, *Current Test Coverage*, *Roadmap*)
  and `docs/test-cases.md`.
