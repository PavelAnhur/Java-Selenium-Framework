# Java Selenium Test Automation Framework

A robust, scalable, and parallel-ready UI test automation framework built to address enterprise-grade testing standards. This framework was designed with a strong focus on clean architecture, maintainability, and resolving common Selenium pitfalls.

## 🛠 Tech Stack
- **Language**: Java 21 LTS
- **Build Tool**: Maven
- **Test Runner**: TestNG (configured for parallel execution)
- **Core Library**: Selenium 4
- **Dependency Injection**: Spring Framework 6.2.x
- **Assertions**: AssertJ (Fluent assertions)
- **Logging**: SLF4J + Logback
- **Driver Management**: WebDriverManager (auto-resolves browser drivers)

## 🎯 Key Features & Feedback Resolutions
This framework was explicitly designed to address specific technical assessment feedback, implementing the following best practices:

1. **Spring Dependency Injection (DIP)**: 
   - The `WebDriver` is managed as a Spring Bean with `@Scope(value = "thread", proxyMode = ScopedProxyMode.TARGET_CLASS)`. 
   - This ensures true thread safety during parallel TestNG execution without relying on manual static `ThreadLocal` boilerplate, strictly adhering to the Dependency Inversion Principle.
2. **Robust Page Object Model (POM)**: 
   - `BasePage` encapsulates all interactions, enforcing the use of `WebDriverWait` (explicit waits) over `Thread.sleep`.
   - Locators are strictly defined using `By`, preventing `StaleElementReferenceException` by re-evaluating the DOM on every action.
3. **Advanced Selenium Workflows (`WebDriverUtils`)**:
   - Dedicated, reliable methods for handling Alerts, iFrames, Multiple Windows/Tabs, File Uploads (`input[type='file']`), and Stale Element retries.
4. **Automated Failure Handling**:
   - A custom TestNG `@Listener` automatically captures and saves high-resolution screenshots to a `screenshots/` directory upon test failure, utilizing the Spring Context to safely access the thread-scoped driver.
5. **Professional Logging**:
   - SLF4J/Logback is configured to suppress noisy Apache HTTP wire logs, providing clean, readable, and actionable test execution logs.

## 📂 Project Structure
```text
src/
├── main/
│   ├── java/org/example/
│   │   ├── config/          # Spring configuration & Thread-scoped Bean setup
│   │   ├── core/            # WebDriverFactory, WebDriverUtils (advanced handlers)
│   │   ├── listeners/       # TestNG listeners (e.g., Screenshot on failure)
│   │   └── pages/           # Page Object Model classes (BasePage, LoginPage)
├── test/
│   ├── java/org/example/
│   │   └── tests/           # Test classes extending BaseTest
│   └── resources/
│       └── logback.xml      # Logging configuration
```

## 🚀 How to Run
Ensure you have Java 21 and Maven installed.
Clone the repository.
Navigate to the project root.

Run the tests using Maven:
``` bash
 mvn clean test
```
(Note: The first run will automatically download the correct ChromeDriver via WebDriverManager).

## 📈 Future Enhancements
- Integration of Allure Reports for rich HTML test reporting.
- JDBC utilities for database state verification post-UI actions.
- Consumer-Driven Contract Testing (Pact) for API validation.
- Dockerization for headless CI/CD pipeline execution.

Built with a focus on SOLID principles, maintainability, and enterprise testing standards.