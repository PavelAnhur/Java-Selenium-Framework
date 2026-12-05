package org.example.data;

import org.testng.annotations.DataProvider;

public class LoginDataProvider {

    public static final String VALID_USERNAME = "tomsmith";
    public static final String VALID_PASSWORD = "SuperSecretPassword!";

    @DataProvider(name = "invalidCredentials")
    public static Object[][] invalidCredentials() {
        return new Object[][]{
                {"invalidUser", VALID_PASSWORD, "Your username is invalid!"},
                {VALID_USERNAME, "invalidPassword", "Your password is invalid!"},
                {"", VALID_PASSWORD, "Your username is invalid!"},
                {VALID_USERNAME, "", "Your password is invalid!"}
        };
    }
}
