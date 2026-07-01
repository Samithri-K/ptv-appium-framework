package pages;

import org.openqa.selenium.By;
import utils.WaitUtils;

/**
 * JourneyPlannerPage
 * Represents the Journey Planner screen in the PTV app.
 * All locators and actions for entering From/To stops and searching.
 */
public class JourneyPlannerPage extends BasePage {

    // ── Locators ─────────────────────────────────────────────────────
    private final By FROM_FIELD         = By.xpath("//*[@content-desc='From']");
    private final By TO_FIELD           = By.xpath("//*[@content-desc='To']");
    private final By SEARCH_BTN         = By.xpath("//*[@content-desc='Get directions']");
    private final By SWAP_BTN           = By.xpath("//*[@content-desc='Swap origin and destination']");
    private final By CLEAR_FROM         = By.xpath("//*[@content-desc='Clear from location']");
    private final By CLEAR_TO           = By.xpath("//*[@content-desc='Clear to location']");
    private final By DEPART_NOW_BTN     = By.xpath("//*[@content-desc='Depart now']");
    private final By DEPART_AT_BTN      = By.xpath("//*[@content-desc='Depart at']");
    private final By LOADING_INDICATOR  = By.id("au.gov.vic.ptv:id/progress_bar");
    private final By NO_RESULTS_MSG     = By.xpath("//*[contains(@text,'No results found')]");
    private final By ERROR_MSG          = By.xpath("//*[contains(@text,'Unable to find') or contains(@text,'Please try again')]");

    // Dynamic locator — suggestion list item matching typed text
    private By suggestionContaining(String text) {
        return By.xpath("//*[contains(@text,'" + text + "') and @clickable='true']");
    }

    // ── Actions ──────────────────────────────────────────────────────

    /**
     * Enter a FROM stop and select the first matching suggestion.
     * @param stop  e.g. "Flinders Street Station"
     * @return this — for method chaining
     */
    public JourneyPlannerPage enterFromStop(String stop) {
        log.info("Entering FROM stop: {}", stop);
        tap(FROM_FIELD);
        type(FROM_FIELD, stop);
        selectSuggestion(stop);
        return this;
    }

    /**
     * Enter a TO stop and select the first matching suggestion.
     * @param stop  e.g. "Melbourne Central"
     * @return this — for method chaining
     */
    public JourneyPlannerPage enterToStop(String stop) {
        log.info("Entering TO stop: {}", stop);
        tap(TO_FIELD);
        type(TO_FIELD, stop);
        selectSuggestion(stop);
        return this;
    }

    /**
     * Tap the search/get directions button.
     * Returns the ResultsPage once results load.
     */
    public ResultsPage search() {
        log.info("Tapping search button");
        hideKeyboard();
        tap(SEARCH_BTN);

        // Wait for loading to complete
        if (isDisplayed(LOADING_INDICATOR)) {
            WaitUtils.waitForInvisible(LOADING_INDICATOR);
        }
        return new ResultsPage();
    }

    /**
     * Convenience method — enter From, To and search in one call.
     * Used in most tests.
     */
    public ResultsPage planJourney(String fromStop, String toStop) {
        return enterFromStop(fromStop)
              .enterToStop(toStop)
              .search();
    }

    /** Swap From and To stops */
    public JourneyPlannerPage swapStops() {
        log.info("Swapping From and To stops");
        tap(SWAP_BTN);
        return this;
    }

    /** Clear the FROM field */
    public JourneyPlannerPage clearFrom() {
        if (isDisplayed(CLEAR_FROM)) tap(CLEAR_FROM);
        return this;
    }

    /** Clear the TO field */
    public JourneyPlannerPage clearTo() {
        if (isDisplayed(CLEAR_TO)) tap(CLEAR_TO);
        return this;
    }

    /** Check if the error message is displayed (e.g. invalid stop) */
    public boolean isErrorDisplayed() {
        return isDisplayed(ERROR_MSG) || isDisplayed(NO_RESULTS_MSG);
    }

    /** Get the error message text */
    public String getErrorText() {
        if (isDisplayed(ERROR_MSG)) return getText(ERROR_MSG);
        if (isDisplayed(NO_RESULTS_MSG)) return getText(NO_RESULTS_MSG);
        return "";
    }

    /** Select Depart At option (for scheduling tests) */
    public JourneyPlannerPage selectDepartAt() {
        tap(DEPART_AT_BTN);
        return this;
    }

    // ── Private helpers ───────────────────────────────────────────────

    /**
     * Wait for suggestion dropdown and tap the first result
     * that contains the typed stop name.
     */
    private void selectSuggestion(String stopText) {
        log.debug("Waiting for suggestion containing: {}", stopText);
        // Suggestions appear in a dropdown — wait for them
        WaitUtils.waitForClickable(suggestionContaining(stopText)).click();
        log.debug("Suggestion selected: {}", stopText);
    }
}
