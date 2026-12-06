package org.example.pages;

import org.example.core.WebDriverUtils;
import org.openqa.selenium.By;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class IFramePage extends BasePage {

    private final By editorFrame = By.id("tinymce");
    private final By iframeElement = By.tagName("iframe");

    @Autowired
    private WebDriverUtils webDriverUtils;

    public IFramePage open() {
        logger.info("Opening Frame Page");
        driver.get(getBaseUrl() + "/iframe");
        return this;
    }

    public void switchToEditorFrame() {
        logger.info("Switching to editor frame");
        webDriverUtils.switchToFrameByIndex(0);
    }

    public boolean isEditorDisplayed() {
        logger.info("Checking if editor is displayed");
        return driver.findElement(editorFrame).isDisplayed();
    }

    public void switchBackToDefaultContent() {
        logger.info("Switching back to default content");
        webDriverUtils.switchToDefaultContent();
    }

    public boolean isIframeElementDisplayed() {
        logger.info("Checking if iframe element is displayed");
        return driver.findElement(iframeElement).isDisplayed();
    }
}
