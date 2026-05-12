package com.framework.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ExtentReportManager — manages ExtentReports lifecycle.
 *
 * Design decisions:
 * 1. ExtentReports (getInstance) — shared Singleton across all threads
 * 2. ExtentTest (ThreadLocal)    — each thread logs to its OWN test node
 *    (critical for parallel execution — without this, logs would intermix)
 *
 * Interview Tip: ExtentReports.flush() MUST be called at suite end —
 * without it, the HTML file is created but empty.
 */
public class ExtentReportManager {

    private static final Logger log = LogManager.getLogger(ExtentReportManager.class);

    // Singleton ExtentReports — one report for the whole suite
    private static ExtentReports extent;

    // ThreadLocal ExtentTest — each thread/test gets its own test node
    private static final ThreadLocal<ExtentTest> testThread = new ThreadLocal<>();

    private ExtentReportManager() { /* utility class */ }

    /**
     * Returns (or creates) the ExtentReports Singleton.
     * Thread-safe via synchronized block.
     */
    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            String timestamp  = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
            String reportPath = System.getProperty("user.dir")
                    + "/reports/TestReport_" + timestamp + ".html";

            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
            spark.config().setDocumentTitle(ConfigReader.get("report.title"));
            spark.config().setReportName(ConfigReader.get("report.name"));
            spark.config().setTheme(Theme.DARK);
            spark.config().setEncoding("UTF-8");

            extent = new ExtentReports();
            extent.attachReporter(spark);

            // System info shown in report header
            extent.setSystemInfo("OS",       System.getProperty("os.name"));
            extent.setSystemInfo("Java",     System.getProperty("java.version"));
            extent.setSystemInfo("Browser",  ConfigReader.get("browser"));
            extent.setSystemInfo("Author",   "QA Automation Team");

            log.info("ExtentReports initialized. Report path: {}", reportPath);
        }
        return extent;
    }

    /** Creates a test node in the report — called at test start */
    public static ExtentTest createTest(String testName, String description) {
        ExtentTest test = getInstance().createTest(testName, description);
        testThread.set(test);
        return test;
    }

    public static ExtentTest createTest(String testName) {
        return createTest(testName, "");
    }

    /** Returns the ExtentTest for the current thread */
    public static ExtentTest getTest() {
        return testThread.get();
    }

    /** Writes all test results to the HTML file — MUST be called at suite end */
    public static void flush() {
        if (extent != null) {
            extent.flush();
            log.info("ExtentReports flushed successfully");
        }
    }
}
