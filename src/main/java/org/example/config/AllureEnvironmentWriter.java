package org.example.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Writes the Allure {@code environment.properties} file into the Allure results
 * directory so the ENVIRONMENT section of the report is populated.
 *
 * <p>Values are taken from {@link TestProperties} plus a few runtime details
 * (OS, Java version). Because the file is generated at runtime, it always
 * reflects the configuration actually used for the run, which keeps it correct
 * across local machines and CI without any manual maintenance.</p>
 *
 * <p>The file is generated automatically once the Spring context is
 * initialized (see {@link #afterPropertiesSet()}), so no explicit call from the
 * test code is required.</p>
 */
@Component
public class AllureEnvironmentWriter implements InitializingBean {

    private static final Logger logger = LoggerFactory.getLogger(AllureEnvironmentWriter.class);
    private static final String RESULTS_DIRECTORY = "target/allure-results";
    private static final String ENVIRONMENT_FILE = "environment.properties";
    private final TestProperties testProperties;

    @Autowired
    public AllureEnvironmentWriter(TestProperties testProperties) {
        this.testProperties = testProperties;
    }

    @Override
    public void afterPropertiesSet() {
        write();
    }

    public void write() {
        Map<String, String> environment = new LinkedHashMap<>();
        environment.put("browser", testProperties.getBrowser());
        environment.put("env.base.url", testProperties.getBaseUrl());
        environment.put("env.default.timeout", String.valueOf(testProperties.getDefaultTimeout()));
        environment.put("os", System.getProperty("os.name", "unknown"));
        environment.put("java.version", System.getProperty("java.version", "unknown"));
        Properties properties = new Properties();
        environment.forEach(properties::setProperty);
        Path resultsDirectory = Paths.get(RESULTS_DIRECTORY);
        Path environmentFile = resultsDirectory.resolve(ENVIRONMENT_FILE);
        try {
            Files.createDirectories(resultsDirectory);
            try (OutputStream outputStream = Files.newOutputStream(environmentFile)) {
                properties.store(outputStream, "Allure environment");
            }
            logger.info("Wrote Allure environment file: {}", environmentFile.toAbsolutePath());
        } catch (IOException e) {
            logger.error("Failed to write Allure environment file: {}", environmentFile.toAbsolutePath(), e);
        }
    }
}
