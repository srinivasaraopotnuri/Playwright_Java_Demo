# Playwright Java Demo Framework — Installation & Execution Guide

## Prerequisites

Before starting, ensure the following are installed:

| Tool | Version | Verify Command |
|------|---------|----------------|
| Java JDK | 17+ | `java -version` |
| Maven | 3.9+ | `mvn -version` |
| Git | Any | `git --version` |

> **Note:** Node.js is NOT required — Playwright browsers are bundled via Maven.

---

## Step 1 — Clone the Repository

```bash
git clone <your-repo-url>
cd Playwright_Java_Demo_Framework
```

Or if you already have the project locally, navigate to:
```
c:\Users\vamc0\Srinivasarao\Playwright_Java_Demo_Framework
```

---

## Step 2 — Install Dependencies

```bash
mvn clean install -DskipTests
```

This downloads all Maven dependencies (Playwright, TestNG, Allure, etc.) into your local `.m2` cache.

---

## Step 3 — Install Playwright Browsers

```bash
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install"
```

This installs Chromium, Firefox, and WebKit browser binaries locally. Only needs to be done once.

To install a specific browser only:
```bash
# Chromium only
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install chromium"

# Firefox only
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install firefox"

# WebKit only
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install webkit"
```

---

## Step 4 — Verify Setup

Check your Java and Maven versions:
```bash
java -version    # Should show: openjdk 17.x.x or higher
mvn -version     # Should show: Apache Maven 3.9.x
```

---

## Running Tests

### Basic Execution (Default Suite — Chromium, Headless)

```bash
mvn clean test
```

Runs all 4 test classes (Login, Home, Cart, Checkout) in parallel using `testng.xml`.

---

### Browser Selection

```bash
# Chromium (default)
mvn clean test -Dbrowser=chromium

# Firefox
mvn clean test -Dbrowser=firefox

# WebKit (Safari engine)
mvn clean test -Dbrowser=webkit
```

---

### Headless vs Headed Mode

```bash
# Headless (default — no visible browser window)
mvn clean test -Dheadless=true

# Headed (visible browser window — useful for debugging)
mvn clean test -Dheadless=false
```

---

### Run Specific Test Suites

```bash
# Default suite (all tests, parallel methods, Chromium)
mvn clean test -DsuiteXmlFile=src/test/resources/testng.xml

# Multi-browser suite (Chromium + Firefox + WebKit in parallel)
mvn clean test -DsuiteXmlFile=src/test/resources/testng-parallel.xml

# Cart & Checkout suite only
mvn clean test -DsuiteXmlFile=src/test/resources/testng-cart-checkout.xml
```

---

### Run Specific Test Classes

```bash
# Login tests only
mvn clean test -Dtest=LoginTest

# Cart tests only
mvn clean test -Dtest=CartTest

# Multiple classes
mvn clean test -Dtest=CartTest,CheckoutTest
```

---

### Combined Options

```bash
# Firefox, headed mode
mvn clean test -Dbrowser=firefox -Dheadless=false

# WebKit, slow motion (500ms delay), headed
mvn clean test -Dbrowser=webkit -Dheadless=false -DslowMo=500

# Multi-browser parallel with headed windows
mvn clean test -DsuiteXmlFile=src/test/resources/testng-parallel.xml -Dheadless=false

# Custom timeout (60 seconds)
mvn clean test -Dtimeout=60000
```

---

### Configuration via `config.properties`

You can also edit `src/test/resources/config.properties` directly:

```properties
browser=chromium              # chromium | firefox | webkit
headless=true                 # true | false
baseUrl=https://www.saucedemo.com
timeout=30000                 # milliseconds
slowMo=0                      # milliseconds delay between actions
```

> JVM `-D` properties always override `config.properties` values.

---

## Viewing Reports

### Generate Allure Report

```bash
mvn allure:report
```

Report is generated at `target/site/allure-maven-plugin/index.html`.

### Serve Allure Report (Opens in Browser)

```bash
mvn allure:serve
```

Starts a local server and automatically opens the report in your default browser.

### View Logs

Test execution logs are saved at:
```
target/logs/test-run.log
```

---

## Project Structure Reference

```
Playwright_Java_Demo_Framework/
├── pom.xml                          ← Maven config (dependencies, plugins)
├── src/
│   ├── main/java/com/yourcompany/framework/
│   │   ├── base/BasePage.java       ← Reusable Playwright actions
│   │   ├── config/ConfigReader.java ← Singleton config loader
│   │   └── pages/                   ← Page Object classes
│   │       ├── LoginPage.java
│   │       ├── HomePage.java
│   │       ├── CartPage.java
│   │       ├── CheckoutInfoPage.java
│   │       ├── CheckoutOverviewPage.java
│   │       └── CheckoutCompletePage.java
│   └── test/
│       ├── java/com/yourcompany/framework/
│       │   ├── base/BaseTest.java    ← Browser lifecycle (ThreadLocal)
│       │   ├── tests/               ← Test classes
│       │   │   ├── LoginTest.java
│       │   │   ├── HomeTest.java
│       │   │   ├── CartTest.java
│       │   │   └── CheckoutTest.java
│       │   └── listeners/
│       │       ├── AllureListener.java
│       │       └── TestNGListener.java
│       └── resources/
│           ├── config.properties
│           ├── testng.xml           ← Default suite
│           ├── testng-parallel.xml  ← Multi-browser suite
│           ├── testng-cart-checkout.xml
│           └── logback-test.xml     ← Logging config
└── target/
    ├── allure-results/              ← Raw Allure data
    ├── site/allure-maven-plugin/    ← Generated HTML report
    └── logs/test-run.log            ← Execution logs
```

---

## Test Application

All tests run against **SauceDemo**: `https://www.saucedemo.com`

Default credentials used in tests:

| Field | Value |
|-------|-------|
| Username | `standard_user` |
| Password | `secret_sauce` |

---

## Technology Stack

| Component | Technology | Version |
|-----------|------------|---------|
| Language | Java | 17+ |
| Browser Automation | Playwright for Java | 1.49.0 |
| Test Framework | TestNG | 7.10.2 |
| Reporting | Allure | 2.29.0 |
| Build Tool | Maven | 3.9+ |
| Logging | SLF4J + Logback | 2.0.13 / 1.5.6 |
| AOP | AspectJ | 1.9.22 |

---

## Quick Reference Cheat Sheet

```bash
# Full setup (first time only)
mvn clean install -DskipTests
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install"

# Run all tests (headless Chromium)
mvn clean test

# Run with visible browser
mvn clean test -Dheadless=false

# Run on Firefox
mvn clean test -Dbrowser=firefox

# Run on WebKit
mvn clean test -Dbrowser=webkit

# Run multi-browser in parallel
mvn clean test -DsuiteXmlFile=src/test/resources/testng-parallel.xml

# Run Cart & Checkout suite only
mvn clean test -DsuiteXmlFile=src/test/resources/testng-cart-checkout.xml

# View results in browser
mvn allure:serve
```
