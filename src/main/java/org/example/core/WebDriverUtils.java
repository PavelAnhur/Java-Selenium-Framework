package org.example.core;

import io.qameta.allure.Step;
import org.example.config.TestProperties;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Set;

@Component
public class WebDriverUtils {

    private static final Logger logger = LoggerFactory.getLogger(WebDriverUtils.class);
    @Autowired
    private WebDriver driver;
    @Autowired
    private TestProperties testProperties;

    private WebDriverWait getWait() {
        return new WebDriverWait(driver, Duration.ofSeconds(testProperties.getDefaultTimeout()));
    }

    @Step("Accept alert")
    public void acceptAlert() {
        logger.info("Accepting alert");
        getWait().until(ExpectedConditions.alertIsPresent());
        driver.switchTo().alert().accept();
    }

    @Step("Get alert text")
    public String getAlertText() {
        getWait().until(ExpectedConditions.alertIsPresent());
        return driver.switchTo().alert().getText();
    }

    @Step("Switch to frame by index: {0}")
    public void switchToFrameByIndex(int index) {
        logger.info("Switching to frame by index: {}", index);
        getWait().until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(index));
    }

    @Step("Switch to default content")
    public void switchToDefaultContent() {
        logger.info("Switching to default content");
        driver.switchTo().defaultContent();
    }

    @Step("Switch to new window")
    public void switchToNewWindow(String originalWindowHandle) {
        logger.info("Waiting for a new window to open. Original window: {}", originalWindowHandle);
        getWait().until(driver -> driver.getWindowHandles().size() > 1);
        Set<String> allWindows = driver.getWindowHandles();
        for (String window : allWindows) {
            if (!window.equals(originalWindowHandle)) {
                driver.switchTo().window(window);
                logger.info("Switched to new window: {}", window);
                return;
            }
        }
        throw new RuntimeException("Failed to find a new window to switch to.");
    }

    @Step("Upload file: {1} to element: {0}")
    public void uploadFile(By locator, String filePath) {
        logger.info("Uploading file: {} to element: {}", filePath, locator);
        driver.findElement(locator).sendKeys(filePath);
    }

    @Step("Click element with stale element retry: {0}")
    public void clickWithStaleElementRetry(By locator, int maxRetries) {
        int attempts = 0;
        while (attempts < maxRetries) {
            try {
                logger.debug("Attempting to click element: {} (Attempt {})", locator, attempts + 1);
                WebElement element = getWait().until(ExpectedConditions.elementToBeClickable(locator));
                element.click();
                return;
            } catch (StaleElementReferenceException e) {
                logger.warn("Stale element encountered for {}. Retrying...", locator);
                attempts++;
            }
        }
        throw new RuntimeException("Failed to click element due to stale element after " + maxRetries + " attempts: " + locator);
    }
}
