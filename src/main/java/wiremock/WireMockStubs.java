package wiremock;

import com.fasterxml.jackson.databind.ObjectMapper;
import models.User;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

public class WireMockStubs {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static void setupAllStubs() {
        try {
            User alice = new User(1, "Alice", 30, "female");
            User bob = new User(2, "Bob", 25, "male");

            // 200 Get All Users
            stubFor(get(urlPathEqualTo("/users"))
                    .willReturn(aResponse()
                            .withStatus(200)
                            .withHeader("Content-Type", "application/json")
                            .withBody(objectMapper.writeValueAsString(List.of(alice, bob)))));

            // 200 Filter by Age
            stubFor(get(urlPathEqualTo("/users"))
                    .withQueryParam("age", equalTo("30"))
                    .willReturn(aResponse()
                            .withStatus(200)
                            .withHeader("Content-Type", "application/json")
                            .withBody(objectMapper.writeValueAsString(List.of(alice)))));

            // 200 Filter by Gender
            stubFor(get(urlPathEqualTo("/users"))
                    .withQueryParam("gender", equalTo("male"))
                    .willReturn(aResponse()
                            .withStatus(200)
                            .withHeader("Content-Type", "application/json")
                            .withBody(objectMapper.writeValueAsString(List.of(bob)))));

            // 400 Bad Request
            stubFor(get(urlPathEqualTo("/users"))
                    .withQueryParam("age", equalTo("-1"))
                    .willReturn(aResponse()
                            .withStatus(400)
                            .withHeader("Content-Type", "application/json")
                            .withBody(objectMapper.writeValueAsString(
                                    Map.of("error", "Bad Request", "message", "Invalid age")
                            ))));

            // 422 Unprocessable Entity
            stubFor(get(urlPathEqualTo("/users"))
                    .withQueryParam("gender", equalTo("unknown"))
                    .willReturn(aResponse()
                            .withStatus(422)
                            .withHeader("Content-Type", "application/json")
                            .withBody(objectMapper.writeValueAsString(Collections.emptyList()))));

            // 500 Internal Server Error
            stubFor(get(urlPathEqualTo("/users"))
                    .withQueryParam("error", equalTo("true"))
                    .willReturn(aResponse()
                            .withStatus(500)
                            .withHeader("Content-Type", "application/json")
                            .withBody(objectMapper.writeValueAsString(
                                    Map.of("error", "Internal Server Error")
                            ))));

        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize WireMock stubs via Jackson serialization templates", e);
        }
    }
}