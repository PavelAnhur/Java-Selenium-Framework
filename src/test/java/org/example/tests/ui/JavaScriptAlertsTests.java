package org.example.tests.ui;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.example.pages.JavaScriptAlertsPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("The Internet")
@Feature("JavaScript Alerts")
public class JavaScriptAlertsTests extends BaseTest {

    @Autowired
    private JavaScriptAlertsPage javaScriptAlertsPage;

    @BeforeMethod
    public void setUpPage() {
        javaScriptAlertsPage.open();
    }

    @Test(groups = {"utils", "alerts"})
    @Story("Accepting a JavaScript alert confirms the action")
    @Severity(SeverityLevel.NORMAL)
    public void acceptAlertAcceptsJavascriptAlert() {
        javaScriptAlertsPage.clickJsAlert();
        javaScriptAlertsPage.acceptAlert();
        assertThat(javaScriptAlertsPage.getResultText())
                .as("Result should confirm the alert was accepted")
                .contains("You successfully clicked an alert");
    }

    @Test(groups = {"utils", "alerts"})
    @Story("Reading the text of a JavaScript confirm dialog")
    @Severity(SeverityLevel.MINOR)
    public void getAlertTextReturnsAlertMessage() {
        javaScriptAlertsPage.clickJsConfirm();
        assertThat(javaScriptAlertsPage.getAlertText())
                .as("Alert text should match the confirm dialog")
                .isEqualTo("I am a JS Confirm");
        javaScriptAlertsPage.acceptAlert();
    }
}
