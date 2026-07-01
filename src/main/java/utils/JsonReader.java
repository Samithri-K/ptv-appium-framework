package utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * JsonReader
 * Reads test data from JSON files in src/test/resources/testdata/
 * Used for data-driven tests — keeps test data out of test code.
 */
public class JsonReader {

    private static final Logger log = LogManager.getLogger(JsonReader.class);
    private static final String DATA_DIR = "src/test/resources/testdata/";
    private static final ObjectMapper mapper = new ObjectMapper();

    private JsonReader() {}

    /**
     * Read a JSON file and return the root node.
     * @param fileName  e.g. "journey_planner.json"
     */
    public static JsonNode readJson(String fileName) {
        String path = DATA_DIR + fileName;
        try {
            JsonNode root = mapper.readTree(new File(path));
            log.info("Test data loaded from: {}", path);
            return root;
        } catch (IOException e) {
            log.error("Cannot read test data file: {}", path, e);
            throw new RuntimeException("Failed to read test data: " + path, e);
        }
    }

    /**
     * Get all journey test scenarios as a 2D array for TestNG @DataProvider.
     * Each row = [scenarioName, fromStop, toStop, expectedResult]
     */
    public static Object[][] getJourneyData() {
        JsonNode root = readJson("journey_planner.json");
        JsonNode scenarios = root.get("journeyScenarios");

        List<Object[]> data = new ArrayList<>();
        for (JsonNode scenario : scenarios) {
            data.add(new Object[]{
                scenario.get("scenarioName").asText(),
                scenario.get("fromStop").asText(),
                scenario.get("toStop").asText(),
                scenario.get("expectedResult").asText()
            });
        }

        log.info("Loaded {} journey scenarios", data.size());
        return data.toArray(new Object[0][]);
    }

    /**
     * Get invalid journey scenarios for negative testing.
     */
    public static Object[][] getInvalidJourneyData() {
        JsonNode root = readJson("journey_planner.json");
        JsonNode scenarios = root.get("invalidScenarios");

        List<Object[]> data = new ArrayList<>();
        for (JsonNode scenario : scenarios) {
            data.add(new Object[]{
                scenario.get("scenarioName").asText(),
                scenario.get("fromStop").asText(),
                scenario.get("toStop").asText(),
                scenario.get("expectedError").asText()
            });
        }
        return data.toArray(new Object[0][]);
    }
}
