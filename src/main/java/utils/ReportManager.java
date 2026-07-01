package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;

/**
 * ReportManager
 * Manages ExtentReports HTML report generation.
 * Call startTest() at the start of each test, log results during, flush() at the end.
 */
public class ReportManager {

    private static final Logger log = LogManager.getLogger(ReportManager.class);
    private static ExtentReports extent;

    // ThreadLocal so parallel tests each write to their own ExtentTest node
    private static final ThreadLocal<ExtentTest> testThread = new ThreadLocal<>();

    private ReportManager() {}

    /** Initialise the report — call once before all tests */
    public static synchronized void initReport() {
        if (extent == null) {
            ConfigReader config = ConfigReader.getInstance();
            String reportDir  = config.getReportDir();
            String reportName = config.getReportName();

            new File(reportDir).mkdirs();
            String reportPath = reportDir + File.separator + reportName;

            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("PTV Automation Report");
            spark.config().setReportName("PTV Journey Planner Test Results");
            spark.config().setTimeStampFormat("dd MMM yyyy HH:mm:ss");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Platform",    "Android");
            extent.setSystemInfo("Application", "PTV – Public Transport Victoria");
            extent.setSystemInfo("Author",      "Samithri Kariyawasam");

            log.info("Extent report initialised at: {}", reportPath);
        }
    }

    /** Start a new test node in the report */
    public static void startTest(String testName, String description) {
        ExtentTest test = extent.createTest(testName, description);
        testThread.set(test);
    }

    /** Log a PASS */
    public static void logPass(String message) {
        testThread.get().log(Status.PASS, message);
    }

    /** Log a FAIL and attach screenshot */
    public static void logFail(String message, String screenshotPath) {
        ExtentTest test = testThread.get();
        test.log(Status.FAIL, message);
        if (screenshotPath != null) {
            try {
                test.addScreenCaptureFromPath(screenshotPath, "Failure Screenshot");
            } catch (Exception e) {
                log.warn("Could not attach screenshot to report: {}", e.getMessage());
            }
        }
    }

    /** Log an INFO message */
    public static void logInfo(String message) {
        testThread.get().log(Status.INFO, message);
    }

    /** Log a SKIP */
    public static void logSkip(String message) {
        testThread.get().log(Status.SKIP, message);
    }

    /** Write and close the report — call once after all tests */
    public static synchronized void flushReport() {
        if (extent != null) {
            extent.flush();
            log.info("Report flushed");
        }
    }
}
