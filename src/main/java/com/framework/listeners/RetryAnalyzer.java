package com.framework.listeners;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * RetryAnalyzer — automatically retries flaky/failed tests.
 *
 * Usage: Add to @Test annotation:
 *   @Test(retryAnalyzer = RetryAnalyzer.class)
 *
 * OR apply globally via TestListener.onTestFailure().
 *
 * Interview Tip: IRetryAnalyzer is useful for flaky tests (network
 * timeouts, occasional UI rendering delays). Keep max retries low (2-3)
 * to avoid masking genuine bugs.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger log     = LogManager.getLogger(RetryAnalyzer.class);
    private static final int    MAX_RETRY = 2;

    private int retryCount = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < MAX_RETRY) {
            retryCount++;
            log.warn("Retrying test '{}' — attempt {}/{}",
                    result.getName(), retryCount, MAX_RETRY);
            return true;  // retry
        }
        log.error("Test '{}' failed after {} retries", result.getName(), MAX_RETRY);
        return false;     // give up
    }
}
