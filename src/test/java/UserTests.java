import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import data.dataproviders.UserDataProvider;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import models.User;
import org.testng.Assert;
import org.testng.annotations.Test;
import utils.BaseTest;

import java.util.Map;

public class UserTests extends BaseTest {

    private static final String USERS_ENDPOINT = "/users";
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test(dataProvider = "userDataProvider", dataProviderClass = UserDataProvider.class)
    public void usersTest(String testCaseName, Map<String, String> queryParams, int expectedStatusCode, int expectedUserCount, String expectedFirstPersonName) throws JsonProcessingException {
        Response response = RestAssured.given(requestSpec)
                .queryParams(queryParams)
                .log()
                .all()
                .when()
                .get(USERS_ENDPOINT)
                .then()
                .log().all()
                .extract()
                .response();

        Assert.assertEquals(response.getStatusCode(), expectedStatusCode, "Incorrect status code for: " + testCaseName);

        if (expectedStatusCode == 200) {
            User[] users = objectMapper.readValue(response.asPrettyString() ,User[].class);
            Assert.assertEquals(users.length, expectedUserCount, "Incorrect count of users");

            if (expectedFirstPersonName != null && users.length > 0) {
                Assert.assertEquals(users[0].getName(), expectedFirstPersonName, "First matched context name mismatch");
            }
        }
    }
}