package com.company.listeners;

import com.company.driver.DriverManager;
import com.company.utils.ScreenshotUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestListener;
import org.testng.ITestResult;

/** Logging: every test start/pass/fail goes to console + logs/automation.log. */
public class TestListener implements ITestListener {
    private static final Logger log = LogManager.getLogger(TestListener.class);

    @Override
    public void onTestStart(ITestResult r) {
        log.info("===== START : {} (thread: {}) =====", r.getMethod().getMethodName(), Thread.currentThread().getName());
    }

    @Override
    public void onTestSuccess(ITestResult r) {
        log.info("PASS : {}", r.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult r) {
        log.error("FAIL : {} -> {}", r.getMethod().getMethodName(), r.getThrowable().getMessage());
        if (DriverManager.hasDriver()) {
            log.error("Screenshot saved: {}", ScreenshotUtils.capture(r.getMethod().getMethodName()));
        }
    }

    @Override
    public void onTestSkipped(ITestResult r) {
        log.warn("SKIP : {}", r.getMethod().getMethodName());
    }
}
