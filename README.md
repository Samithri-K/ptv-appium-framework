# PTV Appium Test Framework
**Author:** Samithri Kariyawasam
**Platform:** Android | **Tool:** Appium 2.0 + TestNG + Java 17

---

## Framework Structure

```
ptv-appium-framework/
├── config/
│   └── android.properties        ← Device & app configuration
├── src/main/java/
│   ├── base/
│   │   └── BaseTest.java         ← Driver setup, teardown, screenshots
│   ├── pages/
│   │   ├── BasePage.java         ← Common mobile actions (scroll, tap, type)
│   │   ├── HomePage.java         ← Home screen page object
│   │   ├── JourneyPlannerPage.java ← Journey planner page object
│   │   ├── ResultsPage.java      ← Results page object
│   │   └── JourneyDetailsPage.java ← Detail view page object
│   └── utils/
│       ├── ConfigReader.java     ← Reads android.properties
│       ├── DriverManager.java    ← Creates & manages AndroidDriver
│       ├── WaitUtils.java        ← All explicit wait helpers
│       ├── ScreenshotUtils.java  ← Captures screenshots on failure
│       ├── JsonReader.java       ← Reads JSON test data
│       └── ReportManager.java    ← ExtentReports HTML reports
├── src/test/java/tests/
│   └── JourneyPlannerTest.java   ← All journey planner tests
├── src/test/resources/testdata/
│   └── journey_planner.json      ← Test data (stops, scenarios)
├── smoke-suite.xml               ← Smoke tests only
├── regression-suite.xml          ← Full regression suite
├── Jenkinsfile                   ← CI/CD pipeline
└── pom.xml                       ← Maven dependencies
```

---

## Prerequisites
- Java JDK 17+
- Maven 3.8+
- Node.js 18+
- Appium 2.0 (`npm install -g appium`)
- UIAutomator2 driver (`appium driver install uiautomator2`)
- Android Studio + Android SDK
- Android device or emulator running

---

## Setup

**1. Clone the project**
```bash
git clone <your-repo-url>
cd ptv-appium-framework
```

**2. Edit config/android.properties**
```properties
device.name=Pixel 6          # your device name
platform.version=13          # your Android version
app.package=au.gov.vic.ptv   # PTV app package
app.activity=.MainActivity
```

**3. Start Appium server**
```bash
appium
```

---

## Running Tests

```bash
# Run smoke tests (fast — ~2 tests)
mvn test -Dsuite=smoke-suite.xml

# Run full regression
mvn test -Dsuite=regression-suite.xml

# Run a single test
mvn test -Dsuite=regression-suite.xml -Dtest=JourneyPlannerTest#testBasicJourneySearch

# Override device from command line (for CI)
mvn test -Dsuite=smoke-suite.xml -Ddevice.name="Pixel 7" -Dplatform.version=14
```

---

## Test Data

Test scenarios are defined in `src/test/resources/testdata/journey_planner.json`.
Add new journey combinations there — no code changes needed.

```json
{
  "journeyScenarios": [
    {
      "scenarioName": "My new scenario",
      "fromStop": "Flinders Street Station",
      "toStop": "Dandenong Station",
      "expectedResult": "RESULTS_SHOWN"
    }
  ]
}
```

---

## Reports

After running tests, open the HTML report:
```
test-output/ExtentReports/PTV_Test_Report.html
```

Screenshots of failures are saved in:
```
screenshots/
```

---

## Adding a New Test

1. Add test data to `journey_planner.json` if data-driven
2. Add locators to the relevant Page class if new UI elements are needed
3. Add the test method to `JourneyPlannerTest.java`
4. Tag with `@Test(groups = {"smoke"})` or `@Test(groups = {"regression"})`

---

## CI/CD (Jenkins)

Import `Jenkinsfile` into a Jenkins Pipeline job.
Parameters available at runtime:
- `TEST_SUITE` — smoke or regression
- `DEVICE_NAME` — target device
- `PLATFORM_VERSION` — Android version
