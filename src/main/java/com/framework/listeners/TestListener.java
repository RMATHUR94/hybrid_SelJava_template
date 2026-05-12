package com.framework.listeners;

import com.aventstack.extentreports.Status;
import com.framework.utils.ExtentReportManager;
import com.framework.utils.ScreenshotUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestListener — hooks into TestNG test lifecycle events.
 *
 * Implements ITestListener to:
 * 1. Create ExtentTest nodes at test start
 * 2. Log PASS / FAIL / SKIP status
 * 3. Attach screenshots to report on failure
 * 4. Flush the HTML report at suite completion
 *
 * Registration: Add to testng.xml <listeners> block, OR
 *               add @Listeners(TestListener.class) on test class.
 *
 * Interview Tip: ITestListener is a TestNG hook — it doesn't require
 * modifying any test class. This is the "Observer" design pattern.
 *
 * Other useful TestNG listeners:
 * - IRetryAnalyzer  → auto-retry failed tests
 * - ISuiteListener  → suite-level hooks
 * - IReporter       → custom report generation
 */
public class TestListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    // ─────────────────────────────────────────
    //  Suite Level
    // ─────────────────────────────────────────

    @Override
    public void onStart(ITestContext context) {
        log.info("╔══════════════════════════════════════╗");
        log.info("  SUITE STARTED: {}", context.getSuite().getName());
        log.info("╚══════════════════════════════════════╝");
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("╔══════════════════════════════════════╗");
        log.info("  SUITE FINISHED: {}", context.getSuite().getName());
        log.info("  PASSED : {}", context.getPassedTests().size());
        log.info("  FAILED : {}", context.getFailedTests().size());
        log.info("  SKIPPED: {}", context.getSkippedTests().size());
        log.info("╚══════════════════════════════════════╝");

        // CRITICAL: flush writes data to HTML — without this report is empty
        ExtentReportManager.flush();
    }

    // ─────────────────────────────────────────
    //  Test Level
    // ─────────────────────────────────────────

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String desc     = result.getMethod().getDescription();
        log.info("▶ TEST STARTED: {}", testName);

        // Create a new test node in Extent Report
        ExtentReportManager.createTest(testName, desc);
        ExtentReportManager.getTest()
                .info("Test started on thread: " + Thread.currentThread().getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        log.info("✅ TEST PASSED: {}", testName);
        ExtentReportManager.getTest().pass("TEST PASSED ✅");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        log.error("❌ TEST FAILED: {} | Reason: {}",
                testName, result.getThrowable().getMessage());

        // Log failure details
        ExtentReportManager.getTest()
                .fail("TEST FAILED ❌")
                .fail(result.getThrowable());

        // Capture and attach screenshot
        String screenshotPath = ScreenshotUtil.capture(testName);
        try {
            ExtentReportManager.getTest()
                    .addScreenCaptureFromPath(screenshotPath, "Failure Screenshot");
        } catch (Exception e) {
            log.warn("Could not attach screenshot to report: {}", e.getMessage());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        log.warn("⚠️ TEST SKIPPED: {}", testName);
        ExtentReportManager.getTest()
                .skip("TEST SKIPPED ⚠️ | " + result.getThrowable());
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        log.warn("⚠️ TEST FAILED WITHIN SUCCESS PERCENTAGE: {}",
                result.getMethod().getMethodName());
    }

    // ─────────────────────────────────────────
    //  Helper: log to both Logger and ExtentReport
    // ─────────────────────────────────────────

    public static void logInfo(String message) {
        log.info(message);
        if (ExtentReportManager.getTest() != null) {
            ExtentReportManager.getTest().log(Status.INFO, message);
        }
    }
}
