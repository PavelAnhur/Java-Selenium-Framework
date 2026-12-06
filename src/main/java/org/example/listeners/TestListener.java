package org.example.listeners;

import io.qameta.allure.Attachment;
import org.example.config.SpringContext;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TestListener implements ITestListener {

    private final Logger logger = LoggerFactory.getLogger(TestListener.class);

    @Override
    public void onTestFailure(ITestResult result) {
        logger.error("Test failed: {}", result.getName());
        captureFailureArtifacts(result.getName());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        logger.warn("Test skipped: {}", result.getName());
    }

    private void captureFailureArtifacts(String testName) {
        try {
            WebDriver driver = SpringContext.getBean(WebDriver.class);
            byte[] screenshot = attachScreenshot(driver);
            attachPageSource(driver);
            attachCurrentUrl(driver);
            Path screenshotsDir = Paths.get("screenshots");
            if (!Files.exists(screenshotsDir)) {
                Files.createDirectories(screenshotsDir);
            }
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = testName + "_" + timestamp + ".png";
            Path screenshotPath = screenshotsDir.resolve(fileName);
            Files.write(screenshotPath, screenshot);
            logger.info("Screenshot saved as: {}", screenshotPath.toAbsolutePath());
        } catch (Exception e) {
            logger.error("Failed to capture failure artifacts", e);
        }
    }

    @Attachment(value = "Screenshot on failure", type = "image/png", fileExtension = "png")
    private byte[] attachScreenshot(WebDriver driver) {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    @Attachment(value = "Page source on failure", type = "text/html", fileExtension = "html")
    private void attachPageSource(WebDriver driver) {
        driver.getPageSource();
    }

    @Attachment(value = "Current URL on failure", type = "text/plain")
    private void attachCurrentUrl(WebDriver driver) {
        driver.getCurrentUrl();
    }
}
