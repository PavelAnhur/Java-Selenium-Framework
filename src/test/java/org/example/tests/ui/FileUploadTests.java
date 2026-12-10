package org.example.tests.ui;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.example.pages.FileUploadPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("The Internet")
@Feature("File Upload")
public class FileUploadTests extends BaseTest {

    @Autowired
    private FileUploadPage fileUploadPage;

    @BeforeMethod
    public void setUpPage() {
        fileUploadPage.open();
    }

    @Test(groups = {"utils", "upload"})
    @Story("Uploading a file displays the uploaded file name")
    @Severity(SeverityLevel.NORMAL)
    public void uploadFileUploadsGivenFile() throws IOException {
        Path sharedDir = Path.of("/app/upload-shared");
        Files.createDirectories(sharedDir);
        String prefix = "upload-";
        String suffix = ".txt";
        Path sharedFile = Files.createTempFile(sharedDir, prefix, suffix);
        Files.writeString(sharedFile, "hello from FileUpload test");
        fileUploadPage.uploadFile(sharedFile);
        assertThat(fileUploadPage.getUploadedFileName())
                .as("Uploaded file name should be displayed")
                .isEqualTo(sharedFile.getFileName().toString());
    }
}
