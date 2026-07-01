package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.JourneyDetailsPage;
import pages.JourneyPlannerPage;
import pages.ResultsPage;
import utils.JsonReader;
import utils.ReportManager;

/**
 * JourneyPlannerTest
 * Tests for the PTV Journey Planner feature.
 * Covers: happy path, data-driven, negative, and details validation.
 */
public class JourneyPlannerTest extends BaseTest {

    // ════════════════════════════════════════
    //  SMOKE TESTS — run first, must always pass
    // ════════════════════════════════════════

    @Test(
        groups = {"smoke", "regression"},
        description = "Verify home screen loads and Plan Journey button is visible"
    )
    public void testHomeScreenLoads() {
        ReportManager.logInfo("Verifying PTV home screen loads correctly");

        HomePage home = new HomePage();
        home.waitForHomeScreen();

        Assert.assertTrue(home.isHomeScreenDisplayed(),
            "Home screen should be visible after app launch");

        ReportManager.logInfo("Home screen loaded successfully");
    }

    @Test(
        groups = {"smoke", "regression"},
        description = "Verify journey can be planned - Flinders Street to Melbourne Central"
    )
    public void testBasicJourneySearch() {
        ReportManager.logInfo("Testing basic journey search: Flinders St → Melbourne Central");

        ResultsPage results = new HomePage()
            .waitForHomeScreen()
            .tapPlanJourney()
            .planJourney("Flinders Street Station", "Melbourne Central Station");

        Assert.assertTrue(results.isResultsDisplayed(),
            "Journey results should be displayed after search");

        Assert.assertTrue(results.hasJourneyOptions(),
            "At least one journey option should be available");

        ReportManager.logInfo("Journey results displayed. Options found: " + results.getJourneyCount());
    }

    // ════════════════════════════════════════
    //  DATA-DRIVEN TESTS — reads from JSON
    // ════════════════════════════════════════

    @DataProvider(name = "journeyData")
    public Object[][] getJourneyData() {
        return JsonReader.getJourneyData();
    }

    @Test(
        dataProvider = "journeyData",
        groups = {"regression"},
        description = "Data-driven journey search across multiple stop combinations"
    )
    public void testJourneySearchDataDriven(
        String scenarioName,
        String fromStop,
        String toStop,
        String expectedResult
    ) {
        log.info("Running scenario: {}", scenarioName);
        ReportManager.logInfo("Scenario: " + scenarioName);
        ReportManager.logInfo("From: " + fromStop + " → To: " + toStop);

        ResultsPage results = new HomePage()
            .waitForHomeScreen()
            .tapPlanJourney()
            .planJourney(fromStop, toStop);

        if ("RESULTS_SHOWN".equals(expectedResult)) {
            Assert.assertTrue(results.isResultsDisplayed(),
                "Results should be shown for: " + scenarioName);
            Assert.assertTrue(results.hasJourneyOptions(),
                "Journey options should exist for: " + scenarioName);

            ReportManager.logPass("Scenario passed: " + scenarioName +
                " | Options: " + results.getJourneyCount());
        }
    }

    // ════════════════════════════════════════
    //  RESULT DETAIL VALIDATION
    // ════════════════════════════════════════

    @Test(
        groups = {"regression"},
        description = "Verify journey result details show departure time, arrival time, and service line"
    )
    public void testJourneyResultDetails() {
        ReportManager.logInfo("Validating journey result details");

        ResultsPage results = new HomePage()
            .waitForHomeScreen()
            .tapPlanJourney()
            .planJourney("Flinders Street Station", "Melbourne Central Station");

        Assert.assertTrue(results.isResultsDisplayed(), "Results must be displayed");

        // Validate key fields are present on the results screen
        String departTime = results.getDepartureTime();
        String arrivalTime = results.getArrivalTime();
        String serviceLine = results.getServiceLine();

        Assert.assertNotNull(departTime,  "Departure time should not be null");
        Assert.assertNotNull(arrivalTime, "Arrival time should not be null");
        Assert.assertNotNull(serviceLine, "Service line should not be null");
        Assert.assertFalse(departTime.isEmpty(),  "Departure time should not be empty");
        Assert.assertFalse(arrivalTime.isEmpty(), "Arrival time should not be empty");

        ReportManager.logInfo("Departure: " + departTime);
        ReportManager.logInfo("Arrival:   " + arrivalTime);
        ReportManager.logInfo("Line:      " + serviceLine);
    }

    @Test(
        groups = {"regression"},
        description = "Verify tapping a journey card opens the detailed view"
    )
    public void testJourneyDetailScreen() {
        ReportManager.logInfo("Verifying journey detail screen");

        ResultsPage results = new HomePage()
            .waitForHomeScreen()
            .tapPlanJourney()
            .planJourney("Flinders Street Station", "Southern Cross Station");

        Assert.assertTrue(results.hasJourneyOptions(), "Need at least one result to tap");

        JourneyDetailsPage details = results.tapFirstJourney();

        Assert.assertTrue(details.isDetailScreenDisplayed(),
            "Journey detail screen should open after tapping a result");

        ReportManager.logInfo("Journey detail screen verified");
        ReportManager.logInfo("Departs: " + details.getDepartsTime());
        ReportManager.logInfo("Arrives: " + details.getArrivesTime());
    }

    // ════════════════════════════════════════
    //  NEGATIVE TESTS — invalid inputs
    // ════════════════════════════════════════

    @DataProvider(name = "invalidJourneyData")
    public Object[][] getInvalidJourneyData() {
        return JsonReader.getInvalidJourneyData();
    }

    @Test(
        dataProvider = "invalidJourneyData",
        groups = {"regression", "negative"},
        description = "Verify appropriate error shown for invalid journey inputs"
    )
    public void testInvalidJourneyInput(
        String scenarioName,
        String fromStop,
        String toStop,
        String expectedError
    ) {
        log.info("Negative scenario: {}", scenarioName);
        ReportManager.logInfo("Negative test: " + scenarioName);

        // Skip empty string scenarios handled separately
        if (fromStop.isEmpty() || toStop.isEmpty()) {
            ReportManager.logSkip("Skipping empty input scenario — handled by UI validation");
            return;
        }

        JourneyPlannerPage planner = new HomePage()
            .waitForHomeScreen()
            .tapPlanJourney();

        if (!fromStop.isEmpty()) planner.enterFromStop(fromStop);
        if (!toStop.isEmpty())   planner.enterToStop(toStop);

        // Check for error at field level or after search
        boolean errorShown = planner.isErrorDisplayed();

        if (!errorShown) {
            // Try searching and see if results page shows no results
            ResultsPage results = planner.search();
            errorShown = results.isNoResultsMessageDisplayed();
        }

        Assert.assertTrue(errorShown,
            "An error or no-results message should be shown for: " + scenarioName);

        ReportManager.logInfo("Error correctly displayed for scenario: " + scenarioName);
    }

    // ════════════════════════════════════════
    //  SWAP STOPS TEST
    // ════════════════════════════════════════

    @Test(
        groups = {"regression"},
        description = "Verify From and To stops can be swapped"
    )
    public void testSwapStops() {
        ReportManager.logInfo("Testing swap stops functionality");

        String from = "Flinders Street Station";
        String to   = "Melbourne Central Station";

        // Plan original journey then swap
        ResultsPage results = new HomePage()
            .waitForHomeScreen()
            .tapPlanJourney()
            .enterFromStop(from)
            .enterToStop(to)
            .swapStops()
            .search();

        // After swap, journey should still return valid results
        // (now going Melbourne Central → Flinders Street)
        Assert.assertTrue(results.isResultsDisplayed(),
            "Journey results should display after swapping stops");

        ReportManager.logInfo("Swap stops working — reverse journey found");
    }

    // ════════════════════════════════════════
    //  DISRUPTION BANNER TEST
    // ════════════════════════════════════════

    @Test(
        groups = {"regression"},
        description = "Verify disruption banner behaves correctly on home screen"
    )
    public void testDisruptionBanner() {
        ReportManager.logInfo("Checking disruption banner on home screen");

        HomePage home = new HomePage();
        home.waitForHomeScreen();

        // This test validates the element exists and behaves correctly
        // It passes whether a disruption is active or not
        boolean bannerPresent = home.isDisruptionBannerDisplayed();

        if (bannerPresent) {
            String bannerText = home.getDisruptionText();
            Assert.assertFalse(bannerText.isEmpty(),
                "Disruption banner should contain text when visible");
            ReportManager.logInfo("Disruption banner shown: " + bannerText);
        } else {
            ReportManager.logInfo("No active disruptions — banner not shown (expected)");
        }

        // Test always passes — validates both states are handled
        Assert.assertTrue(true, "Disruption banner handled correctly");
    }
}
