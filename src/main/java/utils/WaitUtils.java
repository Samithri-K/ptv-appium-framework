package utils;

import io.appium.java_client.android.AndroidDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * WaitUtils
 * All explicit wait helpers in one place.
 * Never use Thread.sleep() — always use these methods instead.
 */
public class WaitUtils {

    private static final Logger log = LogManager.getLogger(WaitUtils.class);
    private static final int DEFAULT_WAIT = ConfigReader.getInstance().getExplicitWait();

    private WaitUtils() {}

    private static WebDriverWait getWait(AndroidDriver driver, int seconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(seconds));
    }

    /** Wait for element to be visible and return it */
    public static WebElement waitForVisible(By locator) {
        AndroidDriver driver = DriverManager.getDriver();
        log.debug("Waiting for visible: {}", locator);
        return getWait(driver, DEFAULT_WAIT)
            .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** Wait for element to be clickable and return it */
    public static WebElement waitForClickable(By locator) {
        AndroidDriver driver = DriverManager.getDriver();
        log.debug("Waiting for clickable: {}", locator);
        return getWait(driver, DEFAULT_WAIT)
            .until(ExpectedConditions.elementToBeClickable(locator));
    }

    /** Wait for element to be clickable with custom timeout */
    public static WebElement waitForClickable(By locator, int seconds) {
        AndroidDriver driver = DriverManager.getDriver();
        return getWait(driver, seconds)
            .until(ExpectedConditions.elementToBeClickable(locator));
    }

    /** Wait for text to appear in an element */
    public static boolean waitForText(By locator, String text) {
        AndroidDriver driver = DriverManager.getDriver();
        log.debug("Waiting for text '{}' in: {}", text, locator);
        return getWait(driver, DEFAULT_WAIT)
            .until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    /** Wait for element to disappear (e.g. loading spinners) */
    public static boolean waitForInvisible(By locator) {
        AndroidDriver driver = DriverManager.getDriver();
        log.debug("Waiting for invisible: {}", locator);
        return getWait(driver, DEFAULT_WAIT)
            .until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /** Check if an element is present — returns true/false, no exception */
    public static boolean isElementPresent(By locator) {
        try {
            waitForVisible(locator);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** Wait for element, click it — one-liner convenience method */
    public static void waitAndClick(By locator) {
        waitForClickable(locator).click();
        log.debug("Clicked: {}", locator);
    }

    /** Wait for element, clear it, type text */
    public static void waitAndType(By locator, String text) {
        WebElement el = waitForClickable(locator);
        el.clear();
        el.sendKeys(text);
        log.debug("Typed '{}' into: {}", text, locator);
    }

    /** Get text from a visible element */
    public static String getText(By locator) {
        return waitForVisible(locator).getText();
    }
}
