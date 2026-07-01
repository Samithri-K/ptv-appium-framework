package base;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestResult;
import org.testng.annotations.*;
import utils.DriverManager;
import utils.ReportManager;
import utils.ScreenshotUtils;

/**
 * BaseTest
 * Every test class extends this.
 * Handles:
 *   - Driver start/stop
 *   - Report initialisation/flush
 *   - Automatic screenshot on failure
 *   - Logging
 *
 * Do NOT put any test logic here.
 */
public class BaseTest {

    protected static final Logger log = LogManager.getLogger(BaseTest.class);

    // ── Called ONCE before entire test suite ──────────────────────────
    @BeforeSuite(alwaysRun = true)
    public void beforeSuite() {
        log.info("========== TEST SUITE STARTED ==========");
        ReportManager.initReport();
    }

    // ── Called before EACH test method ───────────────────────────────
    @BeforeMethod(alwaysRun = true)
    public void beforeMethod(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();

        log.info("--- Starting test: {} ---", testName);
        DriverManager.initDriver();
        ReportManager.startTest(testName, description != null ? description : testName);
        ReportManager.logInfo("Test started on: " +
            utils.ConfigReader.getInstance().getDeviceName());
    }

    // ── Called after EACH test method ────────────────────────────────
    @AfterMethod(alwaysRun = true)
    public void afterMethod(ITestResult result) {
        String testName = result.getMethod().getMethodName();

        switch (result.getStatus()) {
            case ITestResult.SUCCESS:
                log.info("PASSED: {}", testName);
                ReportManager.logPass("Test PASSED");
                break;

            case ITestResult.FAILURE:
                log.error("FAILED: {} — {}", testName, result.getThrowable().getMessage());
                // Take screenshot and attach to report
                String screenshotPath = ScreenshotUtils.capture(testName + "_FAIL");
                ReportManager.logFail(
                    "Test FAILED: " + result.getThrowable().getMessage(),
                    screenshotPath
                );
                break;

            case ITestResult.SKIP:
                log.warn("SKIPPED: {}", testName);
                ReportManager.logSkip("Test SKIPPED: " +
                    (result.getThrowable() != null ? result.getThrowable().getMessage() : ""));
                break;
        }

        DriverManager.quitDriver();
        log.info("--- Finished test: {} ---", testName);
    }

    // ── Called ONCE after entire test suite ──────────────────────────
    @AfterSuite(alwaysRun = true)
    public void afterSuite() {
        ReportManager.flushReport();
        log.info("========== TEST SUITE FINISHED ==========");
    }
}
