package com.company.cucumber.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * Cucumber + TestNG runner with PARALLEL scenarios.
 * Each scenario is one row of the scenarios() DataProvider. parallel = true -> rows run on
 * different threads at the same time. How many threads: data-provider-thread-count in testng.xml.
 * Run a subset at run time:  mvn test -Dcucumber.filter.tags="@smoke"
 */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.company.cucumber.steps", "com.company.cucumber.hooks"},
        tags = "@smoke or @api",
        plugin = {
                "pretty",
                "html:target/cucumber-reports/cucumber.html",
                "json:target/cucumber-reports/cucumber.json",
                // Extent Spark report -> reports/ExtentReport.html (settings in extent.properties)
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:",
                // Tracks the current Gherkin step so screenshots can be captioned with it
                "com.company.cucumber.listeners.StepTextTracker",
                // Allure results (allure-results/) -> mvn allure:report
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        },
        monochrome = true,
        dryRun = false
)
public class TestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
