package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import utils.WaitUtils;

import java.util.List;

/**
 * ResultsPage
 * Represents the Journey Results screen in the PTV app.
 * Contains locators and actions for verifying journey options.
 */
public class ResultsPage extends BasePage {

    // ── Locators ─────────────────────────────────────────────────────
    private final By RESULTS_CONTAINER  = By.xpath("//*[@content-desc='Journey options']");
    private final By JOURNEY_CARDS      = By.xpath("//*[contains(@content-desc,'journey option')]");
    private final By FIRST_CARD         = By.xpath("(//*[contains(@content-desc,'journey option')])[1]");
    private final By DEPARTURE_TIME     = By.xpath("//*[@content-desc='Departure time']");
    private final By ARRIVAL_TIME       = By.xpath("//*[@content-desc='Arrival time']");
    private final By SERVICE_LINE       = By.xpath("//*[@content-desc='Service line']");
    private final By DURATION_LABEL     = By.xpath("//*[contains(@content-desc,'Duration')]");
    private final By NO_RESULTS_MSG     = By.xpath("//*[contains(@text,'No results') or contains(@text,'No services')]");
    private final By FILTER_BTN         = By.xpath("//*[@content-desc='Filter']");
    private final By REAL_TIME_BADGE    = By.xpath("//*[@content-desc='Real-time']");

    // ── Assertions / Getters ─────────────────────────────────────────

    /**
     * Verify that the results screen is displayed.
     * Call this in every test that expects results.
     */
    public boolean isResultsDisplayed() {
        boolean displayed = WaitUtils.isElementPresent(RESULTS_CONTAINER);
        log.info("Results screen displayed: {}", displayed);
        return displayed;
    }

    /** Returns true if at least one journey card is shown */
    public boolean hasJourneyOptions() {
        boolean hasOptions = isDisplayed(FIRST_CARD);
        int count = getJourneyCount();
        log.info("Journey options found: {} (count: {})", hasOptions, count);
        return hasOptions;
    }

    /** Count how many journey option cards are shown */
    public int getJourneyCount() {
        try {
            List<WebElement> cards = getDriver().findElements(JOURNEY_CARDS);
            return cards.size();
        } catch (Exception e) {
            return 0;
        }
    }

    /** Get departure time text from the first result */
    public String getDepartureTime() {
        String time = WaitUtils.getText(DEPARTURE_TIME);
        log.info("Departure time: {}", time);
        return time;
    }

    /** Get arrival time text from the first result */
    public String getArrivalTime() {
        String time = WaitUtils.getText(ARRIVAL_TIME);
        log.info("Arrival time: {}", time);
        return time;
    }

    /** Get service line name (e.g. Frankston Line) */
    public String getServiceLine() {
        String line = WaitUtils.getText(SERVICE_LINE);
        log.info("Service line: {}", line);
        return line;
    }

    /** Get journey duration text */
    public String getDuration() {
        return WaitUtils.getText(DURATION_LABEL);
    }

    /** Check if a real-time data badge is shown on results */
    public boolean isRealTimeDataShown() {
        return isDisplayed(REAL_TIME_BADGE);
    }

    /** Returns true if a 'no results' message is displayed */
    public boolean isNoResultsMessageDisplayed() {
        return isDisplayed(NO_RESULTS_MSG);
    }

    /** Get the no-results message text */
    public String getNoResultsText() {
        return getText(NO_RESULTS_MSG);
    }

    // ── Actions ──────────────────────────────────────────────────────

    /** Tap the first journey card to see full details */
    public JourneyDetailsPage tapFirstJourney() {
        log.info("Tapping first journey card");
        WaitUtils.waitAndClick(FIRST_CARD);
        return new JourneyDetailsPage();
    }

    /** Scroll down to load more journey options */
    public ResultsPage scrollForMoreOptions() {
        log.info("Scrolling for more journey options");
        scrollDown();
        return this;
    }

    /** Go back to journey planner to edit the search */
    public JourneyPlannerPage goBackToPlanner() {
        goBack();
        return new JourneyPlannerPage();
    }
}
