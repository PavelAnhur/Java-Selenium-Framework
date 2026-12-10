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
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("The Internet")
@Feature("File Upload")
public class FileUploadTests extends BaseTest {

    private static final String UPLOAD_DIR_PROPERTY = "upload.shared.dir";
    private static final String UPLOAD_DIR_ENV = "UPLOAD_SHARED_DIR";
    private static final String GRID_UPLOAD_DIR = "/app/upload-shared";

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
        Path sharedDir = resolveUploadDir();
        String prefix = "upload-";
        String suffix = ".txt";
        Path sharedFile = Files.createTempFile(sharedDir, prefix, suffix);
        Files.writeString(sharedFile, "hello from FileUpload test");
        makeWorldReadableIfPosix(sharedFile);
        fileUploadPage.uploadFile(sharedFile);
        assertThat(fileUploadPage.getUploadedFileName())
                .as("Uploaded file name should be displayed")
                .isEqualTo(sharedFile.getFileName().toString());
    }

    private Path resolveUploadDir() throws IOException {
        String configured = System.getProperty(UPLOAD_DIR_PROPERTY);
        if (null == configured || configured.isBlank()) {
            configured = System.getenv(UPLOAD_DIR_ENV);
        }
        if (null == configured || configured.isBlank()) {
            configured = GRID_UPLOAD_DIR;
        }
        return Files.createDirectories(Path.of(configured));
    }

    private void makeWorldReadableIfPosix(Path file) throws IOException {
        if (FileSystems.getDefault().supportedFileAttributeViews().contains("posix")) {
            Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rw-r--r--"));
        }
    }
}
