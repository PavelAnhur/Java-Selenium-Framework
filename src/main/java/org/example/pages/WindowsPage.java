package org.example.pages;

import org.example.core.WebDriverUtils;
import org.openqa.selenium.By;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class WindowsPage extends BasePage {

    private final By clickHereLink = By.linkText("Click Here");
    private final By newWindowHeading = By.tagName("h3");

    @Autowired
    private WebDriverUtils webDriverUtils;

    public WindowsPage open() {
        logger.info("Opening Windows Page");
        driver.get(getBaseUrl() + "/windows");
        return this;
    }

    public void clickOpenNewWindowAndSwitch() {
        logger.info("Clicking 'Click Here' and switching to the new window");
        String originalWindow = driver.getWindowHandle();
        click(clickHereLink);
        webDriverUtils.switchToNewWindow(originalWindow);
    }

    public String getNewWindowHeading() {
        logger.info("Getting new window heading");
        return getText(newWindowHeading);
    }
}
