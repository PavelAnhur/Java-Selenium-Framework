package org.example.tests.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.http.ContentType;
import io.restassured.http.Method;
import org.apache.hc.core5.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;

@Epic("API Contracts")
@Feature("Authentication Service")
public class AuthApiContractTests extends ApiBaseTest {

    private static final String LOGIN_ENDPOINT = "/auth/login";
    private static final String LOGIN_RESPONSE_SCHEMA = "contracts/auth-login-response.schema.json";
    @Value("${api.mock.username}")
    private String mockUsername;
    @Value("${api.mock.password}")
    private String mockPassword;
    @Value("${api.mock.token}")
    private String mockToken;
    @Value("${api.mock.userId}")
    private int mockUserId;

    @BeforeClass
    public void defineContracts() {
        registerEndpoint(LOGIN_ENDPOINT, exchange -> {
            if (Method.POST.name().equals(exchange.getRequestMethod())) {
                try {
                    Map<String, Object> response = Map.of(
                            "token", mockToken,
                            "user", Map.of(
                                    "id", mockUserId,
                                    "name", mockUsername
                            )
                    );
                    String json = new ObjectMapper().writeValueAsString(response);
                    byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
                    exchange.getResponseHeaders().add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
                    exchange.sendResponseHeaders(HttpStatus.SC_OK, bytes.length);
                    exchange.getResponseBody().write(bytes);
                } catch (IOException e) {
                    logger.error("Failed to serialize mock response", e);
                    exchange.sendResponseHeaders(HttpStatus.SC_INTERNAL_SERVER_ERROR, -1);
                }
            } else {
                exchange.sendResponseHeaders(HttpStatus.SC_METHOD_NOT_ALLOWED, -1);
            }
        });
    }

    @Test
    @Story("Login response strictly matches defined JSON Schema")
    public void verifyLoginResponseAgainstContract() throws JsonProcessingException {
        var requestBody = Map.of(
                "username", mockUsername,
                "password", mockPassword
        );
        String requestJson = new ObjectMapper().writeValueAsString(requestBody);
        given()
                .contentType(ContentType.JSON)
                .body(requestJson)
                .when()
                .post(LOGIN_ENDPOINT)
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body(matchesJsonSchemaInClasspath(LOGIN_RESPONSE_SCHEMA))
                .body("user.name", equalTo(mockUsername))
                .body("user.id", equalTo(mockUserId));
    }
}
