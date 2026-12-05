package org.example.tests;

import org.example.pages.FileUploadPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

public class FileUploadTests extends BaseTest {

    @Autowired
    private FileUploadPage fileUploadPage;

    @BeforeMethod
    public void setUpPage() {
        fileUploadPage.open();
    }

    @Test(groups = {"utils", "upload"})
    public void uploadFileUploadsGivenFile() throws IOException {
        Path tempFile = Files.createTempFile("upload-", ".txt");
        Files.writeString(tempFile, "hello from FileUpload test");
        fileUploadPage.uploadFile(tempFile);
        assertThat(fileUploadPage.getUploadedFileName())
                .as("Uploaded file name should be displayed")
                .isEqualTo(tempFile.getFileName().toString());
    }
}
