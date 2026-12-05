package org.example.core;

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

    private WebDriverWait getWait() {
        return new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void acceptAlert() {
        logger.info("Accepting alert");
        getWait().until(ExpectedConditions.alertIsPresent());
        driver.switchTo().alert().accept();
    }

    public String getAlertText() {
        getWait().until(ExpectedConditions.alertIsPresent());
        return driver.switchTo().alert().getText();
    }

    public void switchToFrameByIndex(int index) {
        logger.info("Switching to frame by index: {}", index);
        getWait().until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(index));
    }

    public void switchToDefaultContent() {
        logger.info("Switching to default content");
        driver.switchTo().defaultContent();
    }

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

    public void uploadFile(By locator, String filePath) {
        logger.info("Uploading file: {} to element: {}", filePath, locator);
        driver.findElement(locator).sendKeys(filePath);
    }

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
