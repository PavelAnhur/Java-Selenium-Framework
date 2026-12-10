package org.example.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Central holder for environment-dependent test configuration.
 *
 * <p>Values are resolved from {@code config.properties} and can be overridden
 * by JVM system properties (e.g. {@code -DbaseUrl=...}) or OS environment
 * variables, which take precedence over the properties file. The inline
 * defaults in the {@code @Value} expressions are the last-resort fallback.</p>
 */
@Component
public class TestProperties {

    private final String browser;
    private final String baseUrl;
    private final int defaultTimeout;
    private final String seleniumGridUrl;
    private final boolean seleniumHeadless;

    public TestProperties(
            @Value("${browser:CHROME}") String browser,
            @Value("${env.base.url:https://the-internet.herokuapp.com}") String baseUrl,
            @Value("${env.default.timeout:10}") int defaultTimeout,
            @Value("${selenium.grid.url:}") String seleniumGridUrl,
            @Value("${selenium.headless:false}") boolean seleniumHeadless
    ) {
        this.browser = browser;
        this.baseUrl = baseUrl;
        this.defaultTimeout = defaultTimeout;
        this.seleniumGridUrl = seleniumGridUrl;
        this.seleniumHeadless = seleniumHeadless;
    }

    public String getBrowser() {
        return browser;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public int getDefaultTimeout() {
        return defaultTimeout;
    }

    public String getSeleniumGridUrl() {
        return seleniumGridUrl;
    }

    public boolean isSeleniumHeadless() {
        return seleniumHeadless;
    }
}
