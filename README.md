# Playwright Java Demo Framework

A production-ready test automation framework built with:

| Layer | Technology |
|---|---|
| Browser automation | [Playwright for Java](https://playwright.dev/java/) 1.49 |
| Test runner | [TestNG](https://testng.org/) 7.10 |
| Build tool | [Maven](https://maven.apache.org/) |
| Reporting | [Allure](https://allurereport.org/) 2.29 |
| Logging | [Logback](https://logback.qos.ch/) via SLF4J |
| Java | 17+ |

---

## Project Structure

```
src/
├── main/java/com/yourcompany/framework/
│   ├── config/
│   │   └── ConfigReader.java          # Singleton — reads config.properties
│   ├── base/
│   │   └── BasePage.java              # Reusable Playwright page actions
│   └── pages/
│       ├── LoginPage.java             # Page Object for the login screen
│       └── HomePage.java              # Page Object for the products dashboard
└── test/
    ├── java/com/yourcompany/framework/
    │   ├── base/
    │   │   └── BaseTest.java          # Browser lifecycle (ThreadLocal, teardown)
    │   ├── tests/
    │   │   ├── LoginTest.java         # Authentication test scenarios
    │   │   └── HomeTest.java          # Dashboard smoke tests
    │   └── listeners/
    │       ├── AllureListener.java    # Attaches stack traces to Allure report
    │       └── TestNGListener.java    # Structured console logging
    └── resources/
        ├── config.properties          # Runtime configuration
        ├── testng.xml                 # Default single-browser suite
        ├── testng-parallel.xml        # Multi-browser parallel suite
        └── logback-test.xml           # Log format and appenders
```

---

## Prerequisites

| Tool | Version | Install |
|---|---|---|
| Java JDK | 17+ | [adoptium.net](https://adoptium.net/) |
| Maven | 3.9+ | [maven.apache.org](https://maven.apache.org/download.cgi) |
| Node.js | 18+ (Playwright CLI) | [nodejs.org](https://nodejs.org/) |

---

## Quick Start

### 1. Clone and install dependencies

```bash
git clone <repo-url>
cd playwright-java-demo-framework
mvn clean install -DskipTests
```

### 2. Install Playwright browser binaries

This step downloads Chromium, Firefox, and WebKit locally:

```bash
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install"
```

To install only specific browsers:

```bash
# Chromium only
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install chromium"

# Firefox only
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install firefox"
```

---

## Running Tests

### Default run (Chromium, headless)

```bash
mvn clean test
```

### Select a different browser

```bash
mvn clean test -Dbrowser=firefox
mvn clean test -Dbrowser=webkit
mvn clean test -Dbrowser=chromium   # explicit default
```

### Run with a visible browser window

```bash
mvn clean test -Dheadless=false
```

### Combine options

```bash
mvn clean test -Dbrowser=firefox -Dheadless=false
```

### Run against a different base URL

```bash
mvn clean test -DbaseUrl=https://staging.yourapp.com
```

### Run the multi-browser parallel suite

Runs Chromium, Firefox, and WebKit **concurrently** (3 threads):

```bash
mvn clean test -DsuiteXmlFile=src/test/resources/testng-parallel.xml
```

---

## Allure Reporting

### Generate the HTML report (after `mvn test`)

```bash
mvn allure:report
```

Report is saved to `target/allure-report/index.html`.

### Generate and instantly open in browser

```bash
mvn allure:serve
```

---

## Configuration Reference

Edit `src/test/resources/config.properties` or pass any key as a `-D` flag.

| Property | Default | Description |
|---|---|---|
| `browser` | `chromium` | Browser engine: `chromium`, `firefox`, `webkit` |
| `headless` | `true` | `true` = no UI; `false` = visible browser window |
| `baseUrl` | `https://www.saucedemo.com` | Application URL under test |
| `timeout` | `30000` | Default element-wait timeout (ms) |
| `slowMo` | `0` | Delay between Playwright actions (ms); useful for debugging |

**Priority order** (highest wins): JVM system property `-D` > `config.properties`.

---

## Browser Configuration via TestNG XML

In `testng.xml` / `testng-parallel.xml`, each `<test>` block can declare its own browser:

```xml
<test name="Firefox - Login Tests">
    <parameter name="browser" value="firefox"/>
    <classes>
        <class name="com.yourcompany.framework.tests.LoginTest"/>
    </classes>
</test>
```

This overrides both `-Dbrowser` and `config.properties` for that specific block.

---

## Parallel Execution

### Method-level parallelism (default `testng.xml`)

```xml
<suite parallel="methods" thread-count="3">
```

Each test method runs in its own thread. `ThreadLocal` fields in `BaseTest` ensure
every thread has its own `Playwright`, `Browser`, `BrowserContext`, and `Page`.

### Cross-browser parallelism (`testng-parallel.xml`)

```xml
<suite parallel="tests" thread-count="3">
```

Each `<test>` block (one per browser) runs concurrently.

---

## Adding New Tests

1. Create a new class in `src/test/java/com/yourcompany/framework/tests/` that extends `BaseTest`.
2. Add Allure annotations (`@Epic`, `@Feature`, `@Story`, `@Severity`).
3. Use `getPage()` to obtain the Playwright `Page` and pass it to a page-object constructor.
4. Register the class in `testng.xml`.

```java
@Epic("Checkout")
@Feature("Payment")
public class PaymentTest extends BaseTest {

    @Test
    @Story("Credit Card")
    @Severity(SeverityLevel.BLOCKER)
    public void testCreditCardPayment() {
        // new PaymentPage(getPage()).open(config.getBaseUrl())...
    }
}
```

---

## Troubleshooting

| Symptom | Fix |
|---|---|
| `Browser not found` error | Run `mvn exec:java ... install` (see Quick Start step 2) |
| Tests time out on CI | Increase `timeout` in `config.properties` or via `-Dtimeout=60000` |
| Allure report is empty | Ensure `mvn test` completed before running `mvn allure:report` |
| Flaky parallel tests | Each test must be fully independent; avoid shared static state |
| `aspectjweaver` not found | Run `mvn dependency:resolve` first to pull all JARs |
