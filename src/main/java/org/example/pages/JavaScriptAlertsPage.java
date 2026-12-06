package org.example.pages;

import io.qameta.allure.Step;
import org.example.core.WebDriverUtils;
import org.openqa.selenium.By;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class JavaScriptAlertsPage extends BasePage {

    private final By jsAlertButton = By.cssSelector("button[onclick='jsAlert()']");
    private final By jsConfirmButton = By.cssSelector("button[onclick='jsConfirm()']");
    private final By resultText = By.id("result");

    @Autowired
    private WebDriverUtils webDriverUtils;

    @Step("Open JavaScript Alerts Page")
    public JavaScriptAlertsPage open() {
        logger.info("Opening JavaScript Alerts Page");
        driver.get(getBaseUrl() + "/javascript_alerts");
        return this;
    }

    @Step("Click JS Alert button")
    public void clickJsAlert() {
        logger.info("Clicking JS Alert button");
        click(jsAlertButton);
    }

    @Step("Click JS Confirm button")
    public void clickJsConfirm() {
        logger.info("Clicking JS Confirm button");
        click(jsConfirmButton);
    }

    @Step("Accept alert")
    public void acceptAlert() {
        logger.info("Accepting alert");
        webDriverUtils.acceptAlert();
    }

    @Step("Get alert text")
    public String getAlertText() {
        logger.info("Getting alert text");
        return webDriverUtils.getAlertText();
    }

    @Step("Get result text")
    public String getResultText() {
        logger.info("Getting result text");
        return getText(resultText);
    }
}
