package pages;

import org.openqa.selenium.By;

/**
 * JourneyDetailsPage
 * Represents the detailed view of a selected journey.
 * Shows stop-by-stop breakdown, platform info, and accessibility details.
 */
public class JourneyDetailsPage extends BasePage {

    // ── Locators ─────────────────────────────────────────────────────
    private final By PLATFORM_INFO      = By.xpath("//*[@content-desc='Platform']");
    private final By STOP_LIST          = By.xpath("//*[@content-desc='Stop list']");
    private final By ACCESSIBILITY_INFO = By.xpath("//*[@content-desc='Accessibility']");
    private final By TOTAL_DURATION     = By.xpath("//*[@content-desc='Total duration']");
    private final By DEPARTURE_DETAIL   = By.xpath("//*[@content-desc='Departs']");
    private final By ARRIVAL_DETAIL     = By.xpath("//*[@content-desc='Arrives']");
    private final By SERVICE_ALERT      = By.xpath("//*[contains(@content-desc,'alert') or contains(@content-desc,'disruption')]");

    // ── Getters ──────────────────────────────────────────────────────

    public boolean isDetailScreenDisplayed() {
        return isDisplayed(DEPARTURE_DETAIL) || isDisplayed(TOTAL_DURATION);
    }

    public String getPlatformInfo() {
        if (isDisplayed(PLATFORM_INFO)) return getText(PLATFORM_INFO);
        return "Platform info not shown";
    }

    public String getTotalDuration() {
        return getText(TOTAL_DURATION);
    }

    public String getDepartsTime() {
        return getText(DEPARTURE_DETAIL);
    }

    public String getArrivesTime() {
        return getText(ARRIVAL_DETAIL);
    }

    public boolean isAccessibilityInfoDisplayed() {
        return isDisplayed(ACCESSIBILITY_INFO);
    }

    public boolean isServiceAlertDisplayed() {
        return isDisplayed(SERVICE_ALERT);
    }

    public String getServiceAlertText() {
        if (isServiceAlertDisplayed()) return getText(SERVICE_ALERT);
        return "";
    }

    // ── Actions ──────────────────────────────────────────────────────

    public ResultsPage goBackToResults() {
        goBack();
        return new ResultsPage();
    }
}
