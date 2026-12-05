package org.example.tests;

import org.example.data.LoginDataProvider;
import org.example.pages.LoginPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.example.data.LoginDataProvider.VALID_PASSWORD;
import static org.example.data.LoginDataProvider.VALID_USERNAME;

public class LoginTests extends BaseTest {

    @Autowired
    private LoginPage loginPage;

    @BeforeMethod
    public void setUpPage() {
        loginPage.open();
    }

    @Test(groups = {"smoke", "login"})
    public void loginPageIsDisplayed() {
        assertThat(loginPage.isLoginButtonDisplayed())
                .as("Login button should be visible on the login page")
                .isTrue();
    }

    @Test(groups = {"smoke", "login"})
    public void successfulLoginShowsSuccessMessage() {
        loginPage.login(VALID_USERNAME, VALID_PASSWORD);
        assertThat(loginPage.getFlashMessage())
                .as("Flash message should confirm a successful login")
                .contains("You logged into a secure area!");
    }

    @Test(dataProvider = "invalidCredentials", dataProviderClass = LoginDataProvider.class, groups = {"login"})
    public void failedLoginShowsErrorMessage(String username, String password, String expectedMessage) {
        loginPage.login(username, password);
        assertThat(loginPage.getFlashMessage())
                .as("Flash message should describe the login failure")
                .contains(expectedMessage);
    }
}
