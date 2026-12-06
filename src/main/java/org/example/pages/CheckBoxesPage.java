package org.example.pages;

import io.qameta.allure.Step;
import org.example.core.WebDriverUtils;
import org.openqa.selenium.By;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class CheckBoxesPage extends BasePage {

    private final By firstCheckbox = By.xpath("(//input[@type='checkbox'])[1]");

    @Autowired
    private WebDriverUtils webDriverUtils;

    @Step("Open the Checkboxes page")
    public CheckBoxesPage open() {
        logger.info("Opening Checkboxes Page");
        driver.get(getBaseUrl() + "/checkboxes");
        return this;
    }

    @Step("Click the first checkbox with retry, maxRetries: {maxRetries}")
    public void clickFirstCheckboxWithRetry(int maxRetries) {
        logger.info("Clicking first checkbox with retry, maxRetries: {}", maxRetries);
        webDriverUtils.clickWithStaleElementRetry(firstCheckbox, maxRetries);
    }

    @Step("Check if the first checkbox is selected")
    public boolean isFirstCheckboxSelected() {
        logger.info("Checking if first checkbox is selected");
        return driver.findElement(firstCheckbox).isSelected();
    }
}
