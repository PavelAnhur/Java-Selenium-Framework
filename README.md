# Java Selenium Test Automation Framework

A parallel-ready UI **and** API test automation framework built to enterprise standards, with
strict separation of concerns: Spring-managed infrastructure, Page Objects owning all
locators, and tests containing only business intent + assertions.

Target application under test: [the-internet.herokuapp.com](https://the-internet.herokuapp.com)
(login, alerts, iframes, windows, uploads, checkboxes).

## 🛠 Tech Stack

| Concern              | Choice                                                   |
|----------------------|----------------------------------------------------------|
| Language             | Java 21 LTS                                              |
| Build                | Maven (all versions centralized in `<properties>`)       |
| Test runner          | TestNG 7.10.2 — parallel execution via `testng.xml`      |
| Browser automation   | Selenium 4.54.0 + WebDriverManager 5.9.2                 |
| Dependency injection | Spring Framework 6.2.2 (plain Spring, not Boot)          |
| Assertions           | AssertJ 3.26.3 (fluent)                                  |
| API testing          | REST Assured 5.4.0 + JSON Schema Validator 5.4.0         |
| JSON handling        | Jackson (JSON serialization/deserialization)             |
| Reporting            | Allure 2.29.0 + AspectJ 1.9.22.1 weaver                  |
| Logging              | SLF4J 2.0.16 + Logback 1.5.12                            |
| Backend verification | Spring JDBC 6.2.2 (`JdbcTemplate`) + embedded H2 2.3.232 |
| Containerized runs   | Docker Compose + Selenium Grid 4.27.0                    |

## 🎯 Key Features

1. **Spring DI instead of static `ThreadLocal`**
   `WebDriver` is a thread-scoped bean (`@Scope("thread", proxyMode = TARGET_CLASS)`)
   registered through `SimpleThreadScope`, injected into pages via `@Autowired`.
   Parallel-safe with zero manual thread-management boilerplate.

2. **Strict Page Object Model**
   Abstract `BasePage` owns all interaction primitives (explicit `WebDriverWait`,
   `By` locators only). Concrete pages are Spring `@Component`s. Tests contain **no raw locators** — only page method
   calls and AssertJ assertions.
   `By`-based locators re-query the DOM on every action, which is what makes
   stale-element retries viable.

3. **Advanced workflows in `WebDriverUtils`**
   Alerts, iframe switching, multi-window handling, file upload via `sendKeys`,
   stale-element retry loop. For new windows the caller captures the original
   handle *before* the click and hands it to `switchToNewWindow`, which waits for a
   second window to appear and then switches to the handle that is **not** the
   original — the client is never asked to guess which handle is new. Alert and
   iframe waits use the same framework-configured timeout as the page objects.

4. **Failure evidence, automatically attached to Allure**
   On any test failure the listener captures, in order: alert text (if an alert is
   open — captured *before* dismissal, so the report shows *why*), screenshot,
   page source, current URL. Screenshots are additionally persisted to a local
   `screenshots/` directory. Steps are reported through `@Step` on
   `WebDriverUtils` methods and on business-level page actions such as
   `FileUploadPage.uploadFile`; the `BasePage` primitives themselves are
   deliberately annotation-free, so the report shows intents rather than every raw
   click. When no `WebDriver` is present (API tests), screenshot capture is
   skipped gracefully so a failing API test does not crash the listener.

5. **Backend state verification with an embedded H2 database**
   `DbVerifier` wraps a Spring `JdbcTemplate` over an in-memory H2 `DataSource`
   whose schema is created automatically from `schema.sql`. Tests assert that a
   successful UI login produces the expected audit-log row — and that a failed
   login does **not** — proving end-to-end data consistency rather than trusting
   the UI text alone. The happy path attaches a DB snapshot to the Allure report
   for immediate visibility of the persisted state.

6. **API contract testing with REST Assured + JSON Schema**
   `AuthApiContractTests` drives an embedded `HttpServer` mock and validates the
   response against a JSON Schema (the "contract"), so structural drift in the
   API is caught independently of exact values. `ApiBaseTest` owns the mock
   server lifecycle: it starts the server on a random port in `@BeforeMethod`,
   applies the handlers registered by subclasses via `registerEndpoint`, and
   stops it in `@AfterMethod`, pointing REST Assured at the resulting base URI.
   This decouples API tests from Selenium/WebDriver entirely, so they run without
   a browser. A single `api.mock.enabled` flag switches the suite between the
   embedded mock and a live API base URL, making the same contract assertions
   usable against real environments. Mock credentials, URI template, token, and
   user id are externalized to `config.properties` via Spring `@Value`, so no
   test data is hardcoded. Hardcoded HTTP headers, status codes, and methods are
   replaced with constants from the Spring / Apache HTTP Client libraries.

7. **Defect classification in Allure**
   `categories.json` splits failures into *Test defects* (flakiness: timeouts,
   stale elements, missing elements) and *Product defects* (assertion failures),
   so a red build is triaged at a glance.

8. **Professional logging**
   `logback.xml` suppresses noisy Apache HTTP wire logs while keeping test and
   framework activity readable. No `System.out` anywhere.

9. **Dockerized parallel execution against Selenium Grid**
   `docker-compose.yml` spins up a `selenium-hub` with `node-chrome` and
   `node-firefox` (`SE_NODE_MAX_SESSIONS: 4`, `shm_size: 2gb`) plus a `tests`
   service built from the repo's `Dockerfile`. The `tests` service is pointed at
   the hub with `-Dselenium.grid.url=http://selenium-hub:4444/wd/hub` and receives
   `-Dbrowser` / `-Dselenium.headless` from the environment, so the suite runs
   headless by default and against `RemoteWebDriver` instead of a local browser.
   Bind mounts carry **Allure results**, **failure screenshots**, and the **upload fixtures** back to the host, and the
   same `upload-shared/` directory
   is mounted into both Grid nodes at `/app/upload-shared` so `sendKeys` uploads
   resolve on the node as well. The same stack runs unchanged in CI.

## 🧠 Design Decisions Worth Knowing

These cost real debugging time and are the interesting part of the framework:

- **`ScopedProxyMode.TARGET_CLASS` does not guarantee CGLIB.** CGLIB proxies by *subclassing*, and `WebDriver` is an
  interface — so Spring's `DefaultAopProxyFactory`
  silently falls back to a **JDK dynamic proxy** implementing only the advised
  interfaces. Consequence: `(TakesScreenshot) driver` throws `ClassCastException`,
  because `TakesScreenshot` isn't on the proxy. The listener therefore **unwraps** the
  proxy via `Advised.getTargetSource().getTarget()` before casting. This is
  thread-correct: listener callbacks run on the same worker thread as the test, so the
  scoped target source resolves that thread's real `RemoteWebDriver`.

- **Failure artifacts are captured in `IInvokedMethodListener.afterInvocation`, not
  `ITestListener.onTestFailure`.** Allure's own `AllureTestNg` listener also implements
  `ITestListener`, and in *its* `onTestFailure` it stops and writes the test case —
  closing the Allure context that `@Attachment` needs. Since TestNG 7.5, finish events
  are dispatched in **reverse registration order**, so a custom listener can easily run *after* the report context is
  closed (`Could not add attachment: no test is running`).
  `afterInvocation` runs inside the method-invocation pipeline: before any terminal
  listener event, and before `@AfterMethod` quits the driver. Deterministic and
  independent of listener ordering.

- **`@Attachment` attaches a method's *return value*.** A `void` method annotated with
  `@Attachment` attaches nothing — the aspect takes `proceed()`'s result. Attachment
  methods must return `String` or `byte[]`.

- **API tests must be robust when there is no `WebDriver`.** API contract tests never
  start a browser, so the shared failure listener can find no driver in the Spring
  context. The listener guards against a missing/absent driver and skips screenshot,
  page-source, and URL capture instead of throwing — otherwise the first API test
  failure would corrupt TestNG internals and mask the real assertion error.

- **Grid-safe file uploads need a shared path, not the JVM temp dir.** Selenium's
  `sendKeys` upload is performed on the Grid **node**, not the test client, so a path
  that only exists on the client silently produces an empty file input with no error.
  `FileUploadTests` writes its fixture into a shared directory — `/app/upload-shared`
  by default, the path bind-mounted into the `tests` container **and** both Grid nodes —
  so client and node resolve the identical file. The directory is overridable (`-Dupload.shared.dir=` /
  `UPLOAD_SHARED_DIR`) because the Grid default is not
  writable on a developer machine; a local run points it at a relative directory.

- **Pact was evaluated and dropped.** Consumer-driven contract testing via Pact is a
  poor fit for a pure TestNG (non-JUnit) runner. JSON Schema validation through REST
  Assured delivers the same structural-contract guarantee — the shape of the payload is
  enforced — with no additional runner or broker infrastructure, so it is the chosen
  approach here.

- **The DB layer is embedded and in-memory on purpose.** H2 is built from
  `schema.sql` at context startup, so the verification layer needs no external
  service and stays hermetic in CI. It is a *stand-in* for a real backend: the
  tests exercise the same `JdbcTemplate`-based assertions they would against a
  live database, keeping the UI-to-data consistency check honest without coupling
  the suite to infrastructure.

Supporting choices: `SimpleThreadScope` has no destruction callbacks, so `BaseTest`
calls `driver.quit()` explicitly in `@AfterMethod` to avoid zombie browsers; and the
listener is wrapped in a broad try/catch because **a throwing listener corrupts TestNG
internals** — but that catch logs with stack trace, since a silent catch is exactly what
hid the two bugs above. Container images are pinned to a single
`SELENIUM_GRID_VERSION` (`4.27.0`) across hub and every node, since mismatched
hub/node versions produce connection errors that look like flakiness.

## 📂 Project Structure

```text
.
├── pom.xml                  # versions centralized in <properties>
├── testng.xml               # parallel suite definition
├── Dockerfile               # image for the `tests` service (JDK 21 + Maven)
├── docker-compose.yml       # selenium-hub + node-chrome + node-firefox + tests
├── .dockerignore            # keeps build output, IDE, CI, docs out of the context
├── .github/workflows/ci.yml # Docker Compose run + Allure/Surefire/screenshot artifacts
├── .gitignore
├── upload-shared/           # bind-mounted upload fixtures (not committed)
└── src
    ├── main/java/org/example
    │   ├── config/          # SpringConfig, SpringContext, TestProperties,
    │   │                    # AllureEnvironmentWriter (writes environment.properties)
    │   ├── core/            # Browser enum, WebDriverFactory, WebDriverUtils,
    │   │                    # DbVerifier
    │   ├── listeners/       # TestListener — failure evidence (UI) / safe no-op (API)
    │   └── pages/           # BasePage + LoginPage, WindowsPage, FileUploadPage,
    │                        # IFramePage, JavaScriptAlertsPage, CheckBoxesPage
    └── test
        ├── java/org/example
        │   ├── data/        # LoginDataProvider (TestNG @DataProvider)
        │   └── tests/
        │       ├── api/     # ApiBaseTest (embedded HttpServer lifecycle)
        │       │            # + AuthApiContractTests (REST Assured + JSON Schema)
        │       └── ui/      # BaseTest + one test class per page area
        └── resources/       # config.properties, logback.xml, allure.properties,
                             # schema.sql, categories.json, contracts/
```

Generated output is never committed: target/, allure-results/, allure-report/,
screenshots/, test-output/, upload-shared/.

## 🚀 How to Run

Requires Java 21 and Maven. The first run auto-downloads the matching ChromeDriver.
API tests need no browser at all. Which test classes run is controlled by `testng.xml`
(the suite is parallel at the method level).

```bash
mvn clean test                                  # full suite (UI + API), parallel
mvn test "-Dtest=LoginTests"                    # single UI class (quote args in PowerShell)
mvn test "-Dtest=LoginTests#methodName"         # single method
mvn test "-Dtest=AuthApiContractTests"          # API contract tests only
```

The upload test needs a **writable shared directory** so the browser (or Grid node)
can open the fixture. It defaults to `/app/upload-shared`, which only exists inside the
Docker setup, so when running locally point it at a relative directory:

```bash
mvn clean test -Dupload.shared.dir=upload-shared   # local run, any OS
```

Runtime settings live in `src/test/resources/config.properties` and can be overridden
from the command line without editing the file:

```bash
mvn test -Dbrowser=FIREFOX                      # CHROME (default) / FIREFOX / EDGE
mvn test -Denv.base.url=https://staging.example.com  # point the suite at another environment
mvn test -Denv.default.timeout=20                    # explicit-wait timeout (pages + WebDriverUtils), in seconds
```

The API layer is configured the same way — mock credentials, URI template, token, and
user id all come from `config.properties` (`api.mock.uri`, `api.mock.username`,
`api.mock.password`, `api.mock.token`, `api.mock.userId`), and the suite can be pointed
at a live API instead of the embedded mock:

```bash
mvn test -Dapi.mock.enabled=false -Denv.base.url=https://api.example.com
```

### 🐳 Running on Selenium Grid in Docker

The full suite (UI + API) can also be executed inside Docker Compose against a Selenium
Grid — this is exactly how CI runs it. The stack consists of a `selenium-hub`, a
`node-chrome`, a `node-firefox`, and a `tests` service built from the repo's `Dockerfile`.

```bash
docker compose up --abort-on-container-exit --exit-code-from tests
docker compose down -v --remove-orphans
```

The `tests` service receives `-Dselenium.grid.url=http://selenium-hub:4444/wd/hub`,
`-Dselenium.headless`, and `-Dbrowser` from Compose environment variables, so the
regular `config.properties` defaults still apply but `WebDriverFactory` builds a
`RemoteWebDriver` attached to the hub instead of a local browser. Node, browser, and
headless mode are all overridable from the shell:

```bash
BROWSER=FIREFOX SELENIUM_HEADLESS=true SELENIUM_GRID_VERSION=4.27.0 \
  docker compose up --abort-on-container-exit --exit-code-from tests
```

**Upload fixtures.** The host `upload-shared/` directory is bind-mounted into the
`tests` container **and** into both Grid nodes at the same absolute path (`/app/upload-shared`). `FileUploadTests`
writes its fixture there by default, so the
node can open the same file the client produced — a plain temp-file path would only
exist on the client and the upload would silently attach nothing. Inside the container
the default path needs no override; the `-Dupload.shared.dir` knob exists purely so the
same test is runnable outside Docker.

**Results flow back via bind mounts.** `target/allure-results`, `screenshots/`, and
`upload-shared/` are mounted out of the container, so Allure data, failure evidence,
and uploaded artifacts survive `docker compose down` and are ready for CI collection.

## Allure report

```bash
mvn allure:serve    # build + open report in browser, Ctrl+C to stop
mvn allure:report   # generate static report into target/allure-report
```

`@Step` / `@Attachment` require the AspectJ weaver, configured as a `-javaagent` in
Surefire's `argLine` — without it the build stays green and the annotations are silent
no-ops. Failures are grouped by `categories.json` (test defects vs product defects).

The report's ENVIRONMENT section is populated automatically: `AllureEnvironmentWriter`
writes `environment.properties` (browser, base URL, timeout, OS, Java version) into the
results directory when the Spring context starts, so the report always reflects the
configuration actually used for that run.

## ☁️ CI

`.github/workflows/ci.yml` runs on every push and pull request to `main`, and can be
triggered manually. It sets `BROWSER=CHROME` and `SELENIUM_HEADLESS=true`, caches the
Maven repository keyed on `pom.xml`, and executes:

```bash
docker compose up --abort-on-container-exit --exit-code-from tests
```

so a failing test fails the workflow with the suite's exit code. Regardless of outcome,
the workflow uploads:

- **Allure results** → `target/allure-results`
- **Surefire reports** → `target/surefire-reports`
- **Screenshots** → `screenshots/`

(`if: always()`, so failures still publish evidence), then tears the stack down with
`docker compose down -v --remove-orphans`.

## 🔗 End-to-End Verification Flow

The suite verifies consistency across layers rather than isolated assertions. A UI login
is checked against persisted backend state (`UI login → H2 audit-log insertion, asserted
via JdbcTemplate`), and the authentication API is checked against its JSON Schema
contract on an embedded mock server. Together they show the UI action, the stored data,
and the API payload shape all agree.

## 📈 Roadmap

- Extend JSON Schema contracts to cover error and edge-case payloads
- Publish the Allure report to GitHub Pages (or a report portal) from CI, instead of
  downloading artifacts per run
- Harden `switchToNewWindow` against leftover windows from a previous test (its current
  guard is satisfied by any second window, not specifically a newly opened one)

Built with SOLID principles and a bias toward explainable engineering decisions.
