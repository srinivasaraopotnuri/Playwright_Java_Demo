package com.yourcompany.framework.listeners;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.*;

/**
 * TestNGListener provides structured, emoji-annotated console logging for every
 * TestNG lifecycle event — suite start/finish, test context boundaries, and
 * individual test pass/fail/skip outcomes.
 *
 * <p>Register this listener in {@code testng.xml}:
 * <pre>
 * &lt;listeners&gt;
 *   &lt;listener class-name="com.yourcompany.framework.listeners.TestNGListener"/&gt;
 * &lt;/listeners&gt;
 * </pre>
 */
public class TestNGListener implements ITestListener, ISuiteListener {

    private static final Logger log = LoggerFactory.getLogger(TestNGListener.class);

    private static final String SEPARATOR =
        "══════════════════════════════════════════════════════════";

    // ── ISuiteListener ─────────────────────────────────────────────────────

    @Override
    public void onStart(ISuite suite) {
        log.info(SEPARATOR);
        log.info("  SUITE STARTING  ▶  {}", suite.getName());
        log.info(SEPARATOR);
    }

    @Override
    public void onFinish(ISuite suite) {
        log.info(SEPARATOR);
        log.info("  SUITE FINISHED  ◀  {}", suite.getName());
        logSuiteSummary(suite);
        log.info(SEPARATOR);
    }

    // ── ITestListener ──────────────────────────────────────────────────────

    @Override
    public void onStart(ITestContext context) {
        log.info("── Context started : {} ──", context.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("── Context finished: {} ──", context.getName());
        log.info("   Passed  : {}", context.getPassedTests().getAllResults().size());
        log.info("   Failed  : {}", context.getFailedTests().getAllResults().size());
        log.info("   Skipped : {}", context.getSkippedTests().getAllResults().size());
    }

    @Override
    public void onTestStart(ITestResult result) {
        log.info("▶  [{}.{}]",
            simpleClassName(result),
            result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        long durationMs = result.getEndMillis() - result.getStartMillis();
        log.info("✔  PASSED  ({} ms)  {}",
            durationMs,
            result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        long durationMs = result.getEndMillis() - result.getStartMillis();
        String cause = result.getThrowable() != null
                ? result.getThrowable().getMessage()
                : "no cause available";
        log.error("✖  FAILED  ({} ms)  {} — {}",
            durationMs,
            result.getMethod().getMethodName(),
            cause);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("⚠  SKIPPED  {}  ({})",
            result.getMethod().getMethodName(),
            result.getThrowable() != null ? result.getThrowable().getMessage() : "no reason");
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        log.warn("⚠  FAILED_WITHIN_SUCCESS_PERCENT  {}",
            result.getMethod().getMethodName());
    }

    // ── Helpers ────────────────────────────────────────────────────────────

    private String simpleClassName(ITestResult result) {
        String fullName = result.getTestClass().getName();
        return fullName.contains(".")
                ? fullName.substring(fullName.lastIndexOf('.') + 1)
                : fullName;
    }

    private void logSuiteSummary(ISuite suite) {
        int totalPassed  = 0;
        int totalFailed  = 0;
        int totalSkipped = 0;

        for (ISuiteResult result : suite.getResults().values()) {
            ITestContext ctx = result.getTestContext();
            totalPassed  += ctx.getPassedTests().getAllResults().size();
            totalFailed  += ctx.getFailedTests().getAllResults().size();
            totalSkipped += ctx.getSkippedTests().getAllResults().size();
        }

        log.info("  SUMMARY  |  Passed: {}  |  Failed: {}  |  Skipped: {}",
            totalPassed, totalFailed, totalSkipped);
    }
}
