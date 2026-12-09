package com.company.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.service.ExtentService;
import io.cucumber.testng.AbstractTestNGCucumberTests;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.Arrays;

/**
 * Adds plain TestNG tests (our RestAssured API tests) to the SAME Extent report as Cucumber.
 * Cucumber scenarios are skipped here - ExtentCucumberAdapter already reports them step by step.
 * ThreadLocal keeps each thread's test separate when running in parallel.
 */
public class ExtentApiListener implements ITestListener, ISuiteListener {
    private static final ThreadLocal<ExtentTest> TEST = new ThreadLocal<>();

    private static boolean isCucumber(ITestResult r) {
        return AbstractTestNGCucumberTests.class.isAssignableFrom(r.getTestClass().getRealClass());
    }

    @Override
    public void onTestStart(ITestResult r) {
        if (isCucumber(r)) return;
        ExtentReports extent = ExtentService.getInstance();
        ExtentTest t = extent.createTest("API: " + r.getMethod().getMethodName(), r.getMethod().getDescription());
        t.assignCategory(r.getMethod().getGroups());
        t.assignAuthor("Sarat Gogada");
        t.info("Thread: " + Thread.currentThread().getName());
        TEST.set(t);
    }

    @Override
    public void onTestSuccess(ITestResult r) {
        if (!isCucumber(r)) TEST.get().pass("Passed");
    }

    @Override
    public void onTestFailure(ITestResult r) {
        if (!isCucumber(r)) TEST.get().fail(r.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult r) {
        if (isCucumber(r)) return;
        if (TEST.get() == null) onTestStart(r);
        TEST.get().skip(r.getThrowable() == null ? "Skipped" : r.getThrowable().getMessage());
    }

    // Write the HTML once, after every test (Cucumber + API) has finished
    @Override
    public void onFinish(ISuite suite) {
        ExtentService.getInstance().flush();
    }

    @Override
    public void onStart(ISuite suite) {
        ExtentService.getInstance().setSystemInfo("Suite", suite.getName());
        ExtentService.getInstance().setSystemInfo("Groups run", Arrays.toString(suite.getXmlSuite().getIncludedGroups().toArray()));
    }
}
