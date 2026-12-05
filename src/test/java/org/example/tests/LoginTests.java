package org.example.tests;

import org.example.pages.LoginPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class LoginTests extends BaseTest {

    @Autowired
    private LoginPage loginPage;

    @BeforeMethod
    public void setUpPage() {
        loginPage.open();
    }

    @Test
    public void testSuccessfulLogin() {
        loginPage.login("tomsmith", "SuperSecretPassword!");
        String flashMessage = loginPage.getFlashMessage();
        assertThat(flashMessage)
                .as("Flash message should contain success text")
                .contains("You logged into a secure area!");
    }

    @Test
    public void testFailedLogin() {
        loginPage.login("invalidUser", "invalidPassword");
        String flashMessage = loginPage.getFlashMessage();
        assertThat(flashMessage)
                .as("Flash message should contain error text")
                .contains("Your username is invalid!");
    }
}