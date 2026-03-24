package com.yourcompany.framework.base;

import com.microsoft.playwright.*;
import com.yourcompany.framework.config.ConfigReader;
import io.qameta.allure.Attachment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * BaseTest manages the full Playwright lifecycle (Playwright → Browser →
 * BrowserContext → Page) for every test method.
 *
 * <p><b>Thread safety:</b> All browser state is stored in {@link ThreadLocal}
 * fields, so each thread in a parallel-execution suite gets its own isolated
 * browser session.
 *
 * <p><b>Browser resolution order (highest → lowest priority):</b>
 * <ol>
 *   <li>TestNG XML {@code <parameter name="browser" value="..."/>}</li>
 *   <li>JVM system property {@code -Dbrowser=...}</li>
 *   <li>{@code config.properties} key {@code browser}</li>
 *   <li>Hard-coded default: {@code chromium}</li>
 * </ol>
 */
public abstract class BaseTest {

    private static final Logger log = LoggerFactory.getLogger(BaseTest.class);

    // ── Thread-local browser state ─────────────────────────────────────────
    private static final ThreadLocal<Playwright>      playwrightLocal = new ThreadLocal<>();
    private static final ThreadLocal<Browser>         browserLocal    = new ThreadLocal<>();
    private static final ThreadLocal<BrowserContext>  contextLocal    = new ThreadLocal<>();
    private static final ThreadLocal<Page>            pageLocal       = new ThreadLocal<>();

    /** Captured browser console messages for the current test. */
    private static final ThreadLocal<List<String>> consoleLogsLocal = new ThreadLocal<>();

    protected final ConfigReader config = ConfigReader.getInstance();

    // ── Accessors ──────────────────────────────────────────────────────────

    /**
     * Returns the Playwright {@link Page} for the current thread.
     *
     * @return active Page
     */
    protected Page getPage() {
        return pageLocal.get();
    }

    /**
     * Returns the {@link BrowserContext} for the current thread.
     *
     * @return active BrowserContext
     */
    protected BrowserContext getContext() {
        return contextLocal.get();
    }

    // ── Lifecycle ──────────────────────────────────────────────────────────

    /**
     * Called before every test method. Launches a browser, opens a new context
     * and page, and wires up console-log capture.
     *
     * @param method  the Java {@link Method} object of the test about to run
     * @param context the TestNG {@link ITestContext} for this test run
     */
    @BeforeMethod(alwaysRun = true)
    public void setUp(Method method, ITestContext context) {
        // ── Resolve browser name ──────────────────────────────────────────
        // Priority: TestNG XML parameter → system property → config.properties
        String browserParam = context.getCurrentXmlTest().getParameter("browser");
        String browserName  = (browserParam != null && !browserParam.isBlank())
                ? browserParam.trim()
                : config.getBrowser();

        boolean headless = config.isHeadless();
        int     slowMo   = config.getSlowMo();

        log.info("▶  Starting test '{}' | browser={} | headless={} | slowMo={}ms",
                method.getName(), browserName, headless, slowMo);

        // ── Launch Playwright ─────────────────────────────────────────────
        Playwright playwright = Playwright.create();
        playwrightLocal.set(playwright);

        BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions()
                .setHeadless(headless)
                .setSlowMo(slowMo);

        Browser browser = resolveBrowser(playwright, browserName, launchOptions);
        browserLocal.set(browser);
        log.info("Browser launched: {}", browserName);

        // ── Create isolated context ───────────────────────────────────────
        BrowserContext browserContext = browser.newContext(
                new Browser.NewContextOptions()
                        .setViewportSize(1440, 900)
        );
        contextLocal.set(browserContext);

        // ── Capture console logs ──────────────────────────────────────────
        List<String> consoleLogs = new ArrayList<>();
        consoleLogsLocal.set(consoleLogs);
        browserContext.onPage(p ->
            p.onConsoleMessage(msg ->
                consoleLogs.add("[" + msg.type().toUpperCase() + "] " + msg.text())
            )
        );

        // ── Open a new page ───────────────────────────────────────────────
        Page page = browserContext.newPage();
        page.setDefaultTimeout(config.getTimeout());
        pageLocal.set(page);
    }

    /**
     * Called after every test method. Attaches failure artefacts to Allure,
     * then tears down the browser cleanly regardless of outcome.
     *
     * @param result the TestNG {@link ITestResult} for the completed test
     */
    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        String testName = result.getMethod().getMethodName();

        switch (result.getStatus()) {
            case ITestResult.FAILURE -> {
                log.error("✖  FAILED  — {}", testName);
                if (result.getThrowable() != null) {
                    log.error("   Cause: {}", result.getThrowable().getMessage());
                }
                // Attach screenshot and console logs to the Allure report
                captureScreenshotOnFailure();
                attachConsoleLogs();
            }
            case ITestResult.SUCCESS -> log.info("✔  PASSED  — {}", testName);
            default                  -> log.warn("⚠  SKIPPED — {}", testName);
        }

        // ── Teardown (always) ─────────────────────────────────────────────
        closeSafely(pageLocal.get(),       "Page");
        closeSafely(contextLocal.get(),    "BrowserContext");
        closeSafely(browserLocal.get(),    "Browser");
        closeSafely(playwrightLocal.get(), "Playwright");

        pageLocal.remove();
        contextLocal.remove();
        browserLocal.remove();
        playwrightLocal.remove();
        consoleLogsLocal.remove();
    }

    // ── Allure Attachments ─────────────────────────────────────────────────

    /**
     * Captures and attaches a full-page PNG screenshot to the Allure report.
     * Only called on test failure.
     *
     * @return screenshot bytes (empty array if the page is unavailable)
     */
    @Attachment(value = "Failure Screenshot", type = "image/png")
    public byte[] captureScreenshotOnFailure() {
        Page page = pageLocal.get();
        if (page == null) {
            log.warn("Cannot capture screenshot — Page is null");
            return new byte[0];
        }
        log.info("Attaching failure screenshot to Allure");
        return page.screenshot(new Page.ScreenshotOptions().setFullPage(true));
    }

    /**
     * Attaches collected browser console logs to the Allure report.
     * Only called on test failure.
     *
     * @return console log text (empty string if no logs were captured)
     */
    @Attachment(value = "Browser Console Logs", type = "text/plain")
    public String attachConsoleLogs() {
        List<String> logs = consoleLogsLocal.get();
        if (logs == null || logs.isEmpty()) {
            return "(no console output captured)";
        }
        return String.join("\n", logs);
    }

    // ── Private Helpers ────────────────────────────────────────────────────

    /**
     * Maps the browser name string to the corresponding Playwright browser type
     * and launches it with the supplied options.
     *
     * @param playwright    the Playwright instance
     * @param browserName   {@code chromium}, {@code firefox}, or {@code webkit}
     * @param launchOptions shared launch options
     * @return the launched {@link Browser}
     */
    private Browser resolveBrowser(Playwright playwright, String browserName,
                                   BrowserType.LaunchOptions launchOptions) {
        return switch (browserName.toLowerCase().trim()) {
            case "firefox" -> playwright.firefox().launch(launchOptions);
            case "webkit"  -> playwright.webkit().launch(launchOptions);
            default        -> playwright.chromium().launch(launchOptions);
        };
    }

    /**
     * Closes any {@link AutoCloseable} resource, logging a warning if it fails.
     *
     * @param resource the resource to close (may be {@code null})
     * @param name     human-readable name for logging
     */
    private void closeSafely(AutoCloseable resource, String name) {
        if (resource == null) return;
        try {
            resource.close();
            log.debug("{} closed", name);
        } catch (Exception e) {
            log.warn("Failed to close {}: {}", name, e.getMessage());
        }
    }
}
