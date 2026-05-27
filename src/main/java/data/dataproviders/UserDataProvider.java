package data.dataproviders;

import org.testng.annotations.DataProvider;
import java.util.Collections;
import java.util.Map;

public class UserDataProvider {
    @DataProvider(name = "userDataProvider")
    public static Object[][] userDataProvider() {
        return new Object[][]{
                {"testGetAllUsers_Positive", Collections.emptyMap(), 200, 2, "Alice"},
                {"testFilterByAge_Positive", Map.of("age", "30"), 200, 1, "Alice"},
                {"testFilterByGender_Positive", Map.of("gender", "male"), 200, 1, "Bob"},
                {"testInvalidAge_Negative", Map.of("age", "-1"), 400, 0, null},
                {"testInvalidGender_Negative", Map.of("gender", "unknown"), 422, 0, null},
                {"testInternalServerError_Negative", Map.of("error", "true"), 500, 0, null}
        };
    }
}