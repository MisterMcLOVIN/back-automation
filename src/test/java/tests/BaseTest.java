package tests;

import com.github.tomakehurst.wiremock.client.WireMock;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.parsing.Parser;
import io.restassured.specification.RequestSpecification;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeSuite;
import utils.DatabaseUtils;
import wiremock.WireMockStubs;

public class BaseTest {
    private static final String BASE_URL = "http://localhost:8080";
    protected RequestSpecification requestSpec;

    @BeforeSuite(alwaysRun = true)
    public void setupSuite() {
        RestAssured.defaultParser = Parser.JSON;
        DatabaseUtils.initializeDatabase();

        WireMock.configureFor("localhost", 8080);
        WireMock.reset();
        WireMockStubs.setupAllStubs();

        requestSpec = new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .addHeader("Accept", "application/json")
                .build();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownMethod(ITestResult result) {
        String testName = result.getMethod().getMethodName();

        if (result.getParameters().length > 0) {
            testName += "_" + result.getParameters()[0].toString().replaceAll("[^a-zA-Z0-9_]", "");
        }

        String status = (result.getStatus() == ITestResult.SUCCESS) ? "PASSED" : "FAILED";

        DatabaseUtils.saveOrUpdateTestResult(testName, status);
    }
}
