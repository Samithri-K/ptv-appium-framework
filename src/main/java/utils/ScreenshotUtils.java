package utils;

import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * ScreenshotUtils
 * Captures screenshots on test failure and saves them to the screenshots folder.
 * Called automatically by BaseTest on every test failure.
 */
public class ScreenshotUtils {

    private static final Logger log = LogManager.getLogger(ScreenshotUtils.class);
    private static final String SCREENSHOT_DIR =
        ConfigReader.getInstance().getScreenshotDir();

    private ScreenshotUtils() {}

    /**
     * Capture a screenshot and save it.
     * @param testName  used as the file name
     * @return file path of the saved screenshot (for attaching to reports)
     */
    public static String capture(String testName) {
        try {
            // Ensure directory exists
            File dir = new File(SCREENSHOT_DIR);
            if (!dir.exists()) dir.mkdirs();

            // Timestamp so files don't overwrite each other
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String fileName  = testName + "_" + timestamp + ".png";
            String filePath  = SCREENSHOT_DIR + File.separator + fileName;

            // Take screenshot
            File src = ((TakesScreenshot) DriverManager.getDriver())
                .getScreenshotAs(OutputType.FILE);
            File dest = new File(filePath);
            FileUtils.copyFile(src, dest);

            log.info("Screenshot saved: {}", filePath);
            return dest.getAbsolutePath();

        } catch (Exception e) {
            log.error("Failed to capture screenshot for: {}", testName, e);
            return null;
        }
    }
}
