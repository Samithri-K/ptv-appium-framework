package pages;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.AppiumBy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import utils.DriverManager;
import utils.WaitUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * BasePage
 * All Page Object classes extend this.
 * Contains common mobile interactions: scroll, swipe, tap, type.
 */
public abstract class BasePage {

    protected final Logger log = LogManager.getLogger(this.getClass());

    protected AndroidDriver getDriver() {
        return DriverManager.getDriver();
    }

    /** Tap an element */
    protected void tap(By locator) {
        WaitUtils.waitAndClick(locator);
    }

    /** Type text into a field */
    protected void type(By locator, String text) {
        WaitUtils.waitAndType(locator, text);
    }

    /** Get visible text from element */
    protected String getText(By locator) {
        return WaitUtils.getText(locator);
    }

    /** Check if element is on screen */
    protected boolean isDisplayed(By locator) {
        return WaitUtils.isElementPresent(locator);
    }

    /** Scroll down on the screen */
    protected void scrollDown() {
        Map<String, Object> args = new HashMap<>();
        args.put("direction", "down");
        ((JavascriptExecutor) getDriver()).executeScript("mobile: scroll", args);
        log.debug("Scrolled down");
    }

    /** Scroll to element by its text using UIAutomator (Android) */


    protected WebElement scrollToText(String text) {
        return getDriver().findElement(AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView(" +
                        "new UiSelector().textContains(\"" + text + "\"))"
        ));
    }


    protected WebElement scrollToContentDesc(String contentDesc) {
        return getDriver().findElement(AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true))" +
                        ".scrollIntoView(new UiSelector().description(\"" + contentDesc + "\"))"
        ));
    }


    /** Hide the keyboard if it is showing */
    protected void hideKeyboard() {
        try {
            getDriver().hideKeyboard();
            log.debug("Keyboard hidden");
        } catch (Exception e) {
            log.debug("Keyboard was not visible");
        }
    }

    /** Navigate back */
    protected void goBack() {
        getDriver().navigate().back();
        log.debug("Navigated back");
    }
}
