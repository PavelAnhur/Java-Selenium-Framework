package org.example.pages;

import org.openqa.selenium.By;
import org.springframework.stereotype.Component;

@Component
public class LoginPage extends BasePage {

    private final By usernameInput = By.id("username");
    private final By passwordInput = By.id("password");
    private final By loginButton = By.cssSelector("button[type='submit']");
    private final By flashMessage = By.id("flash");

    public void open() {
        logger.info("Opening Login Page");
        driver.get(getBaseUrl() + "/login");
    }

    public void login(String username, String password) {
        logger.info("Attempting login with username: {}", username);
        type(usernameInput, username);
        type(passwordInput, password);
        click(loginButton);
    }

    public String getFlashMessage() {
        logger.info("Retrieving flash message");
        return getText(flashMessage);
    }

    public boolean isLoginButtonDisplayed() {
        logger.info("Checking if login button is displayed");
        return isElementDisplayed(loginButton);
    }
}
