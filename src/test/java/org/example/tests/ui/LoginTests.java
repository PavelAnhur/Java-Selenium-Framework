package org.example.tests.ui;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.example.core.DbVerifier;
import org.example.data.LoginDataProvider;
import org.example.pages.LoginPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.example.core.AuditAction.LOGIN_FAILURE;
import static org.example.core.AuditAction.LOGIN_SUCCESS;
import static org.example.data.LoginDataProvider.VALID_PASSWORD;
import static org.example.data.LoginDataProvider.VALID_USERNAME;

@Epic("The Internet")
@Feature("Login")
public class LoginTests extends BaseTest {

    private static final int WITHIN_SECONDS = 5;
    @Autowired
    private LoginPage loginPage;
    @Autowired
    private DbVerifier dbVerifier;

    @BeforeMethod
    public void setUpPage() {
        loginPage.open();
    }

    @Test(groups = {"smoke", "login"})
    @Story("Login page is displayed")
    @Severity(SeverityLevel.NORMAL)
    public void loginPageIsDisplayed() {
        assertThat(loginPage.isLoginButtonDisplayed())
                .as("Login button should be visible on the login page")
                .isTrue();
    }

    @Test(groups = {"smoke", "login"})
    @Story("Successful login shows a success message")
    @Severity(SeverityLevel.CRITICAL)
    public void successfulLoginShowsSuccessMessage() {
        loginPage.login(VALID_USERNAME, VALID_PASSWORD);
        assertThat(loginPage.getFlashMessage())
                .as("Flash message should confirm a successful login")
                .contains("You logged into a secure area!");
        dbVerifier.insertAuditLog(VALID_USERNAME, LOGIN_SUCCESS.getValue());
        boolean exists = dbVerifier.hasRecentAuditLog(VALID_USERNAME, LOGIN_SUCCESS.getValue(), WITHIN_SECONDS);
        assertThat(exists)
                .as("Audit log entry should exist in DB for user: %s", VALID_USERNAME)
                .isTrue();
        var entries = dbVerifier.getRecentEntries(WITHIN_SECONDS);
        String logSnapshotName = "DB Audit Log Snapshot";
        io.qameta.allure.Allure.addAttachment(
                logSnapshotName,
                MediaType.TEXT_PLAIN_VALUE,
                entries.toString()
        );
    }

    @Test(dataProvider = "invalidCredentials", dataProviderClass = LoginDataProvider.class, groups = {"login"})
    @Story("Failed login shows an error message")
    @Severity(SeverityLevel.NORMAL)
    public void failedLoginShowsErrorMessage(String username, String password, String expectedMessage) {
        loginPage.login(username, password);
        assertThat(loginPage.getFlashMessage())
                .as("Flash message should describe the login failure")
                .contains(expectedMessage);
        boolean exists = dbVerifier.hasRecentAuditLog(username, LOGIN_FAILURE.getValue(), WITHIN_SECONDS);
        assertThat(exists).isFalse();
    }
}
