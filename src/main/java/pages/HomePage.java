package pages;

import org.openqa.selenium.By;
import utils.WaitUtils;

/**
 * HomePage
 * Represents the PTV app home screen.
 * Contains locators and actions for the home screen only.
 */
public class HomePage extends BasePage {

    // ── Locators ─────────────────────────────────────────────────────
    // Use accessibility IDs where possible — they are most stable
    // and also validate WCAG compliance (two benefits in one)

    private final By PLAN_JOURNEY_BTN   = By.xpath("//*[@content-desc='Plan a journey']");
    private final By NEARBY_TAB         = By.xpath("//*[@content-desc='Nearby']");
    private final By DEPARTURES_TAB     = By.xpath("//*[@content-desc='Departures']");
    private final By DISRUPTIONS_BANNER = By.xpath("//*[@content-desc='Service disruption']");
    private final By HOME_SCREEN_LOADER = By.id("au.gov.vic.ptv:id/loading_spinner");

    // ── Actions ──────────────────────────────────────────────────────

    /**
     * Wait for the home screen to fully load.
     * Call this at the start of tests to ensure the app is ready.
     */
    public HomePage waitForHomeScreen() {
        log.info("Waiting for home screen to load");
        // Wait for Plan Journey button — confirms home screen is ready
        WaitUtils.waitForVisible(PLAN_JOURNEY_BTN);

        // If a loading spinner is present, wait for it to disappear
        if (isDisplayed(HOME_SCREEN_LOADER)) {
            WaitUtils.waitForInvisible(HOME_SCREEN_LOADER);
        }

        log.info("Home screen loaded");
        return this;
    }

    /** Tap Plan a Journey button to open journey planner */
    public JourneyPlannerPage tapPlanJourney() {
        log.info("Tapping 'Plan a journey'");
        tap(PLAN_JOURNEY_BTN);
        return new JourneyPlannerPage();
    }

    /** Check if home screen is displayed */
    public boolean isHomeScreenDisplayed() {
        return isDisplayed(PLAN_JOURNEY_BTN);
    }

    /** Check if a service disruption banner is showing */
    public boolean isDisruptionBannerDisplayed() {
        boolean present = isDisplayed(DISRUPTIONS_BANNER);
        log.info("Disruption banner present: {}", present);
        return present;
    }

    /** Get disruption banner text if visible */
    public String getDisruptionText() {
        if (isDisruptionBannerDisplayed()) {
            return getText(DISRUPTIONS_BANNER);
        }
        return "";
    }

    /** Navigate to Nearby tab */
    public void tapNearbyTab() {
        tap(NEARBY_TAB);
    }

    /** Navigate to Departures tab */
    public void tapDeparturesTab() {
        tap(DEPARTURES_TAB);
    }
}
