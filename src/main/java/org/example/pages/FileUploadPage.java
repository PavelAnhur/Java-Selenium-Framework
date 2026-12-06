package org.example.pages;

import io.qameta.allure.Step;
import org.example.core.WebDriverUtils;
import org.openqa.selenium.By;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

@Component
public class FileUploadPage extends BasePage {

    private final By fileInput = By.id("file-upload");
    private final By submitButton = By.id("file-submit");
    private final By uploadedFileName = By.id("uploaded-files");

    @Autowired
    private WebDriverUtils webDriverUtils;

    @Step("Open File Upload Page")
    public void open() {
        logger.info("Opening File Upload Page");
        driver.get(getBaseUrl() + "/upload");
    }

    @Step("Upload file: {0}")
    public void uploadFile(Path filePath) {
        logger.info("Uploading file: {}", filePath);
        webDriverUtils.uploadFile(fileInput, filePath.toAbsolutePath().toString());
        click(submitButton);
    }

    @Step("Get uploaded file name")
    public String getUploadedFileName() {
        logger.info("Getting uploaded file name");
        return getText(uploadedFileName);
    }
}
