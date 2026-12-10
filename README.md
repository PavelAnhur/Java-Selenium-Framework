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
   stale-element retry loop. Window switching captures the original handle *before* the click — waiting for a
   window-count increase loses races when the
   window opens instantly.

4. **Failure evidence, automatically attached to Allure**
   On any test failure the listener captures, in order: alert text (if an alert is
   open — captured *before* dismissal, so the report shows *why*), screenshot,
   page source, current URL. Screenshots are additionally persisted to a local
   `screenshots/` directory. Steps are reported through `@Step` on page methods.
   When no `WebDriver` is present (API tests), screenshot capture is skipped
   gracefully so a failing API test does not crash the listener.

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
hid the two bugs above.

## 📂 Project Structure

```text
.
├── pom.xml                  # versions centralized in <properties>
├── testng.xml               # parallel suite definition
├── .gitignore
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
                             # schema.sql, categories.json
```

Generated output is never committed: target/, allure-results/, allure-report/,
screenshots/, test-output/.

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

Runtime settings live in `src/test/resources/config.properties` and can be overridden
from the command line without editing the file:

```bash
mvn test -Dbrowser=FIREFOX                      # CHROME (default) / FIREFOX / EDGE
mvn test -Denv.base.url=https://staging.example.com  # point the suite at another environment
mvn test -Denv.default.timeout=20                    # explicit-wait timeout, in seconds
```

The API layer is configured the same way — mock credentials, URI template, token, and
user id all come from `config.properties` (`api.mock.uri`, `api.mock.username`,
`api.mock.password`, `api.mock.token`, `api.mock.userId`), and the suite can be pointed
at a live API instead of the embedded mock:

```bash
mvn test -Dapi.mock.enabled=false -Denv.base.url=https://api.example.com
```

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

## 🔗 End-to-End Verification Flow

The suite verifies consistency across layers rather than isolated assertions. A UI login
is checked against persisted backend state (`UI login → H2 audit-log insertion, asserted
via JdbcTemplate`), and the authentication API is checked against its JSON Schema
contract on an embedded mock server. Together they show the UI action, the stored data,
and the API payload shape all agree.

## 📈 Roadmap

- Dockerized headless execution + CI pipeline publishing Allure reports
- Extend JSON Schema contracts to cover error and edge-case payloads

Built with SOLID principles and a bias toward explainable engineering decisions.
