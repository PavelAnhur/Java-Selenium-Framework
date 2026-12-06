package org.example.pages;

import org.example.core.WebDriverUtils;
import org.openqa.selenium.By;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class CheckBoxesPage extends BasePage {

    private final By firstCheckbox = By.xpath("(//input[@type='checkbox'])[1]");

    @Autowired
    private WebDriverUtils webDriverUtils;

    public CheckBoxesPage open() {
        logger.info("Opening Checkboxes Page");
        driver.get(getBaseUrl() + "/checkboxes");
        return this;
    }

    public void clickFirstCheckboxWithRetry(int maxRetries) {
        logger.info("Clicking first checkbox with retry, maxRetries: {}", maxRetries);
        webDriverUtils.clickWithStaleElementRetry(firstCheckbox, maxRetries);
    }

    public boolean isFirstCheckboxSelected() {
        logger.info("Checking if first checkbox is selected");
        return driver.findElement(firstCheckbox).isSelected();
    }
}
