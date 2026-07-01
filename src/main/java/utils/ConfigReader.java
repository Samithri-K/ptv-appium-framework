package utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * ConfigReader
 * Reads values from config/android.properties.
 * Single instance (Singleton) — loaded once and reused everywhere.
 */
public class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);
    private static ConfigReader instance;
    private final Properties props = new Properties();

    private ConfigReader() {
        String configPath = "config/android.properties";
        try (FileInputStream fis = new FileInputStream(configPath)) {
            props.load(fis);
            log.info("Config loaded from: {}", configPath);
        } catch (IOException e) {
            log.error("Failed to load config from: {}", configPath, e);
            throw new RuntimeException("Cannot load config file: " + configPath, e);
        }
    }

    /** Get the singleton instance */
    public static ConfigReader getInstance() {
        if (instance == null) {
            instance = new ConfigReader();
        }
        return instance;
    }

    /** Get a property value — throws if key is missing */
    public String get(String key) {
        // System property overrides config file (useful for CI)
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isEmpty()) {
            return sysProp;
        }
        String value = props.getProperty(key);
        if (value == null) {
            throw new RuntimeException("Missing config key: " + key);
        }
        return value.trim();
    }

    /** Get a property with a default fallback */
    public String get(String key, String defaultValue) {
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isEmpty()) return sysProp;
        return props.getProperty(key, defaultValue).trim();
    }

    public boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    public int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public String getAppiumUrl()        { return get("appium.server.url"); }
    public String getPlatformName()     { return get("platform.name"); }
    public String getAutomationName()   { return get("automation.name"); }
    public String getDeviceName()       { return get("device.name"); }
    public String getPlatformVersion()  { return get("platform.version"); }
    public String getAppPackage()       { return get("app.package"); }
    public String getAppActivity()      { return get("app.activity"); }
    public boolean getNoReset()         { return getBoolean("no.reset"); }
    public boolean getAutoGrant()       { return getBoolean("auto.grant.permissions"); }
    public int getExplicitWait()        { return getInt("explicit.wait"); }
    public String getScreenshotDir()    { return get("screenshot.dir"); }
    public String getReportDir()        { return get("report.dir"); }
    public String getReportName()       { return get("report.name"); }
}
