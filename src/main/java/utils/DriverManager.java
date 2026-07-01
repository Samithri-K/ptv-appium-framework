package utils;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.URL;
import java.time.Duration;

/**
 * DriverManager
 * Creates and manages the AndroidDriver instance.
 * Uses ThreadLocal so parallel test runs each get their own driver.
 */
public class DriverManager {

    private static final Logger log = LogManager.getLogger(DriverManager.class);

    // ThreadLocal ensures each thread/test gets its own driver (safe for parallel runs)
    private static final ThreadLocal<AndroidDriver> driverThread = new ThreadLocal<>();

    private DriverManager() {}

    /** Create a new driver session using config/android.properties */
    public static void initDriver() {
        ConfigReader config = ConfigReader.getInstance();

        try {
            UiAutomator2Options options = new UiAutomator2Options();
            options.setPlatformName(config.getPlatformName());
            options.setAutomationName(config.getAutomationName());
            options.setDeviceName(config.getDeviceName());
            options.setPlatformVersion(config.getPlatformVersion());
            options.setAppPackage(config.getAppPackage());
            options.setAppActivity(config.getAppActivity());
            options.setNoReset(config.getNoReset());

            if (config.getAutoGrant()) {
                options.autoGrantPermissions();
            }

            // New command timeout — prevents session hanging
            options.setNewCommandTimeout(Duration.ofSeconds(
                config.getInt("new.command.timeout")
            ));

            String serverUrl = config.getAppiumUrl();
            log.info("Starting driver session on: {}", serverUrl);
            log.info("Device: {} | App: {}", config.getDeviceName(), config.getAppPackage());

            AndroidDriver driver = new AndroidDriver(new URL(serverUrl), options);

            driverThread.set(driver);
            log.info("Session started: {}", driver.getSessionId());

        } catch (Exception e) {
            log.error("Failed to initialise driver", e);
            throw new RuntimeException("Driver initialisation failed: " + e.getMessage(), e);
        }
    }

    /** Get the current thread's driver */
    public static AndroidDriver getDriver() {
        AndroidDriver driver = driverThread.get();
        if (driver == null) {
            throw new IllegalStateException(
                "Driver not initialised. Call DriverManager.initDriver() first."
            );
        }
        return driver;
    }

    /** Quit driver and clean up ThreadLocal */
    public static void quitDriver() {
        AndroidDriver driver = driverThread.get();
        if (driver != null) {
            try {
                driver.quit();
                log.info("Driver session closed");
            } catch (Exception e) {
                log.warn("Error closing driver: {}", e.getMessage());
            } finally {
                driverThread.remove();
            }
        }
    }
}
