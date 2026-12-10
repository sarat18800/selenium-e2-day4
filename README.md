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
- Jenkinsfile -> Jenkins pipeline (API tests only remotely; parameters ENV, BROWSER, TAGS with default @api; nightly cron; Extent + Cucumber HTML published)
- .github/workflows/selenium-tests.yaml -> GitHub Actions (manual Run workflow + nightly cron; default tag @api = API tests only, no UI tests; reports as artifact)
