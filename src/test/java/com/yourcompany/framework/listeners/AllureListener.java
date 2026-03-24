package com.yourcompany.framework.listeners;

import io.qameta.allure.Allure;
import io.qameta.allure.model.Status;
import io.qameta.allure.model.StepResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * AllureListener enriches the Allure report with additional metadata for
 * every test: failure details, skipped-reason annotations, and stack-trace
 * attachments are all added here rather than in the test code itself.
 *
 * <p>Register this listener in {@code testng.xml}:
 * <pre>
 * &lt;listeners&gt;
 *   &lt;listener class-name="com.yourcompany.framework.listeners.AllureListener"/&gt;
 * &lt;/listeners&gt;
 * </pre>
 */
public class AllureListener implements ITestListener {

    private static final Logger log = LoggerFactory.getLogger(AllureListener.class);

    // ── ITestListener ──────────────────────────────────────────────────────

    @Override
    public void onTestStart(ITestResult result) {
        log.debug("[Allure] onTestStart → {}", result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.debug("[Allure] onTestSuccess → {}", result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        log.error("[Allure] onTestFailure → {}: {}",
            result.getMethod().getMethodName(),
            result.getThrowable() != null ? result.getThrowable().getMessage() : "unknown error");

        Throwable throwable = result.getThrowable();
        if (throwable == null) return;

        // ── Mark a synthetic "Failure Reason" step as failed ──────────────
        String stepUuid = UUID.randomUUID().toString();
        Allure.getLifecycle().startStep(stepUuid, new StepResult()
            .setName("Failure reason: " + throwable.getMessage())
            .setStatus(Status.FAILED));
        Allure.getLifecycle().stopStep(stepUuid);

        // ── Attach the full stack trace as a plain-text file ──────────────
        String stackTrace = buildStackTrace(throwable);
        Allure.addAttachment(
            "Stack Trace",
            "text/plain",
            new ByteArrayInputStream(stackTrace.getBytes(StandardCharsets.UTF_8)),
            ".txt"
        );
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("[Allure] onTestSkipped → {}", result.getMethod().getMethodName());

        // Attach the skip reason (if any) as a text note
        Throwable cause = result.getThrowable();
        if (cause != null) {
            Allure.addAttachment(
                "Skip Reason",
                "text/plain",
                new ByteArrayInputStream(cause.getMessage()
                        .getBytes(StandardCharsets.UTF_8)),
                ".txt"
            );
        }
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        log.warn("[Allure] onTestFailedWithinSuccessPercentage → {}",
            result.getMethod().getMethodName());
    }

    // ── Helpers ────────────────────────────────────────────────────────────

    /**
     * Builds a formatted stack-trace string from a {@link Throwable}.
     *
     * @param t the throwable to format
     * @return multi-line stack-trace string
     */
    private String buildStackTrace(Throwable t) {
        StringBuilder sb = new StringBuilder();
        sb.append(t.toString()).append("\n");
        for (StackTraceElement element : t.getStackTrace()) {
            sb.append("    at ").append(element).append("\n");
        }
        // Include cause chain
        Throwable cause = t.getCause();
        while (cause != null) {
            sb.append("Caused by: ").append(cause).append("\n");
            for (StackTraceElement element : cause.getStackTrace()) {
                sb.append("    at ").append(element).append("\n");
            }
            cause = cause.getCause();
        }
        return sb.toString();
    }
}
