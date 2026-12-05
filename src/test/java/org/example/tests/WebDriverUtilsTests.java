package org.example.tests;


import org.example.core.WebDriverUtils;
import org.openqa.selenium.By;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;


public class WebDriverUtilsTests extends BaseTest {

    private static final String BASE_URL = "https://the-internet.herokuapp.com";
    @Autowired
    private WebDriverUtils webDriverUtils;


    @Test(groups = {"utils", "alerts"})
    public void acceptAlertAcceptsJavascriptAlert() {
        driver.get(BASE_URL + "/javascript_alerts");
        driver.findElement(By.cssSelector("button[onclick='jsAlert()']")).click();
        webDriverUtils.acceptAlert();
        assertThat(driver.findElement(By.id("result")).getText())
                .as("Result should confirm the alert was accepted")
                .contains("You successfully clicked an alert");
    }

    @Test(groups = {"utils", "alerts"})
    public void getAlertTextReturnsAlertMessage() {
        driver.get(BASE_URL + "/javascript_alerts");
        driver.findElement(By.cssSelector("button[onclick='jsConfirm()']")).click();
        String alertText = webDriverUtils.getAlertText();
        assertThat(alertText)
                .as("Alert text should match the confirm dialog")
                .isEqualTo("I am a JS Confirm");
        webDriverUtils.acceptAlert();
    }

    @Test(groups = {"utils", "frames"})
    public void switchToFrameByIndexAndBackToDefaultContent() {
        driver.get(BASE_URL + "/iframe");
        webDriverUtils.switchToFrameByIndex(0);
        assertThat(driver.findElement(By.id("tinymce")).isDisplayed())
                .as("Editor body should be visible inside the frame")
                .isTrue();
        webDriverUtils.switchToDefaultContent();
        assertThat(driver.findElement(By.tagName("iframe")).isDisplayed())
                .as("Iframe element should be visible after switching back to default content ")
                .isTrue();
    }


    @Test(groups = {"utils", "windows"})
    public void switchToNewWindowSwitchesToOpenedWindow() {
        driver.get(BASE_URL + "/windows");
        String originalWindow = driver.getWindowHandle();
        driver.findElement(By.linkText("Click Here")).click();
        webDriverUtils.switchToNewWindow(originalWindow);
        assertThat(driver.findElement(By.tagName("h3")).getText())
                .as("New window should show the expected heading")
                .isEqualTo("New Window");
    }


    @Test(groups = {"utils", "upload"})
    public void uploadFileUploadsGivenFile() throws IOException {
        Path tempFile = Files.createTempFile("upload-", ".txt");
        Files.writeString(tempFile, "hello from WebDriverUtils test");
        driver.get(BASE_URL + "/upload");
        webDriverUtils.uploadFile(By.id("file-upload"), tempFile.toAbsolutePath().toString());
        driver.findElement(By.id("file-submit")).click();
        assertThat(driver.findElement(By.id("uploaded-files"))
                .getText())
                .as("Uploaded file name should be displayed")
                .isEqualTo(tempFile.getFileName().toString());
    }

    @Test(groups = {"utils"})
    public void clickWithStaleElementRetryClicksElement() {
        driver.get(BASE_URL + "/checkboxes");
        By firstCheckbox = By.xpath("(//input[@type='checkbox'])[1]");
        webDriverUtils.clickWithStaleElementRetry(firstCheckbox, 3);
        assertThat(driver.findElement(firstCheckbox).isSelected())
                .as("Checkbox should be selected after the click")
                .isTrue();
    }
}
