package org.example.tests.api;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import io.restassured.RestAssured;
import org.example.config.SpringConfig;
import org.example.listeners.TestListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;

@ContextConfiguration(classes = SpringConfig.class)
@Listeners(TestListener.class)
@TestPropertySource(locations = "classpath:config.properties")
public abstract class ApiBaseTest extends AbstractTestNGSpringContextTests {

    protected static final Logger logger = LoggerFactory.getLogger(ApiBaseTest.class);
    private static final int RANDOM_PORT = 0;
    private static final int DEFAULT_BACKLOG_SIZE = 0;
    private final Map<String, HttpHandler> registeredHandlers = new HashMap<>();
    private HttpServer mockServer;
    private int port;
    @Value("${api.mock.enabled:true}")
    private boolean mockEnabled;
    @Value("${api.mock.uri}")
    private String apiMockUri;
    @Value("${env.base.url}")
    private String liveBaseUrl;

    @BeforeMethod(alwaysRun = true)
    public void setupEnvironment() throws IOException {
        if (mockEnabled) {
            startMockServer();
        } else {
            connectToLiveApi();
        }
    }

    private void startMockServer() throws IOException {
        mockServer = HttpServer.create(new InetSocketAddress(RANDOM_PORT), DEFAULT_BACKLOG_SIZE);
        port = mockServer.getAddress().getPort();
        registeredHandlers.forEach(mockServer::createContext);
        mockServer.setExecutor(null);
        mockServer.start();
        RestAssured.baseURI = "%s:%d".formatted(apiMockUri, port);
        logger.info("Mock Auth Server started on port: {}", port);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownEnvironment() {
        if (mockEnabled && mockServer != null) stopMockServer();
    }

    protected void registerEndpoint(String path, HttpHandler handler) {
        registeredHandlers.put(path, handler);
        if (mockServer != null) {
            mockServer.createContext(path, handler);
        }
    }

    protected String getBaseUrl() {
        if (mockEnabled) {
            return "%s:%d".formatted(apiMockUri, port);
        } else {
            return liveBaseUrl;
        }
    }

    private void connectToLiveApi() {
        if (null == liveBaseUrl || liveBaseUrl.isEmpty()) {
            throw new IllegalStateException("api.mock.enabled=false but env.base.url is not configured!");
        }
        RestAssured.baseURI = liveBaseUrl;
        logger.info("LIVE MODE: Connecting to {}", liveBaseUrl);
    }

    private void stopMockServer() {
        int delaySeconds = 0;
        mockServer.stop(delaySeconds);
        registeredHandlers.clear();
        logger.info("MOCK MODE: Server stopped.");
    }
}
