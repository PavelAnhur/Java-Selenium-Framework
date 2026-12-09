package org.example.listeners;

import io.qameta.allure.Attachment;
import org.example.config.SpringContext;
import org.openqa.selenium.Alert;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.framework.Advised;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TestListener implements ITestListener, IInvokedMethodListener {

    private static final Logger logger = LoggerFactory.getLogger(TestListener.class);

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        if (method.isTestMethod() && result.getStatus() == ITestResult.FAILURE) {
            captureFailureArtifacts(result);
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        logger.error("Test failed: {}", result.getName());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        logger.warn("Test skipped: {}", result.getName());
    }

    private void captureFailureArtifacts(ITestResult result) {
        String testName = result.getName();
        WebDriver driver = getDriverIfExists();
        if (null == driver) {
            logger.debug("No driver available, skipping UI artifacts for '{}'.", testName);
            return;
        }
        try {
            dismissAlertIfPresent(driver);
            byte[] screenshot = attachScreenshot(driver);
            saveScreenshotToDisk(testName, screenshot);
            attachPageSource(driver);
            attachCurrentUrl(driver);
        } catch (IOException e) {
            logger.error("Failed to capture failure artifacts for '{}'", testName, e);
        }
    }

    private WebDriver getDriverIfExists() {
        try {
            if (!SpringContext.containsBean("webDriver")) {
                return null;
            }
            WebDriver bean = SpringContext.getBean(WebDriver.class);
            return unwrapDriver(bean);
        } catch (Exception e) {
            logger.trace("Could not retrieve WebDriver: {}", e.getMessage());
            return null;
        }
    }

    private WebDriver unwrapDriver(WebDriver driver) throws Exception {
        if (driver instanceof Advised advised) {
            Object target = advised.getTargetSource().getTarget();
            if (target instanceof WebDriver webDriver) {
                return webDriver;
            }
            return driver;
        }
        return driver;
    }

    private void dismissAlertIfPresent(WebDriver driver) {
        try {
            Alert alert = driver.switchTo().alert();
            String text = alert.getText();
            logger.warn("Alert was open at failure. Text: {}", text);
            String ignored = attachAlertText(text);
            alert.dismiss();
        } catch (NoAlertPresentException e) {
            // No alert open — expected path, nothing to do.
        }
    }

    private void saveScreenshotToDisk(String testName, byte[] screenshot) throws IOException {
        String sanitizedTestName = testName.replaceAll("[^a-zA-Z0-9._-]", "_");
        Path screenshotsDir = Paths.get("screenshots");
        Files.createDirectories(screenshotsDir);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));
        Path screenshotPath = screenshotsDir.resolve(sanitizedTestName + "_" + timestamp + ".png");
        Files.write(screenshotPath, screenshot);
        logger.info("Screenshot saved as: {}", screenshotPath.toAbsolutePath());
    }

    @Attachment(value = "Screenshot on failure", type = "image/png", fileExtension = "png")
    private byte[] attachScreenshot(WebDriver driver) {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    @Attachment(value = "Page source on failure", type = "text/html", fileExtension = "html")
    private String attachPageSource(WebDriver driver) {
        return driver.getPageSource();
    }

    @Attachment(value = "Current URL on failure", type = "text/plain")
    private String attachCurrentUrl(WebDriver driver) {
        return driver.getCurrentUrl();
    }

    @Attachment(value = "Alert text at failure", type = "text/plain")
    private String attachAlertText(String text) {
        return text;
    }
}
