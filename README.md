# Selenium E2 Day 4 - Parallel Execution, Reporting, CI/CD

UI: https://www.saucedemo.com    API: https://restful-booker.herokuapp.com
Same Cucumber + RestAssured tests as Day 3 (17 tests), now running in parallel, with Extent report and CI/CD.

## Run
| What | How |
|---|---|
| Parallel (default) | right-click testng.xml > Run   or   mvn test |
| Sequential (compare time) | right-click testng-sequential.xml > Run   or   mvn test "-Dsuite=testng-sequential.xml" |
| By tag | mvn test "-Dcucumber.filter.tags=@smoke" |
| Headless / fast (CI) | mvn test "-Dheadless=true" "-Ddemo.delay=0" |
| Selenium Grid | docker compose up -d , then mvn test "-Dgrid.url=http://localhost:4444" |

## Parallel
- TestRunner.scenarios() -> @DataProvider(parallel = true)
- testng.xml -> parallel="tests" thread-count="2" data-provider-thread-count="3"
- DriverManager uses ThreadLocal -> one browser per thread
- Logs show thread name: [TestNG-PoolService-1]

## Reports
- Extent: reports/ExtentReport.html  (Cucumber scenarios + API tests, screenshots on failure)
- Cucumber: target/cucumber-reports/cucumber.html
- TestNG/JUnit XML: target/surefire-reports
- Logs: logs/automation.log
- Settings: src/test/resources/extent.properties, spark-config.xml

## CI/CD
- Jenkinsfile -> Jenkins pipeline (parameters ENV, BROWSER, TAGS, SUITE; nightly cron; Extent + Cucumber HTML published)
- .github/workflows/selenium-tests.yml -> GitHub Actions (push, PR, nightly, manual Run workflow; reports as artifact)
