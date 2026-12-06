package org.example.pages;

import io.qameta.allure.Step;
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

    @Step("Open the Windows page")
    public WindowsPage open() {
        logger.info("Opening Windows Page");
        driver.get(getBaseUrl() + "/windows");
        return this;
    }

    @Step("Click 'Click Here' and switch to the new window")
    public void clickOpenNewWindowAndSwitch() {
        logger.info("Clicking 'Click Here' and switching to the new window");
        String originalWindow = driver.getWindowHandle();
        click(clickHereLink);
        webDriverUtils.switchToNewWindow(originalWindow);
    }

    @Step("Get the new window heading")
    public String getNewWindowHeading() {
        logger.info("Getting new window heading");
        return getText(newWindowHeading);
    }
}
