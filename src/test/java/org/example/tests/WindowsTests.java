package org.example.tests;

import org.example.pages.WindowsPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class WindowsTests extends BaseTest {

    @Autowired
    private WindowsPage windowsPage;

    @BeforeMethod
    public void setUpPage() {
        windowsPage.open();
    }

    @Test(groups = {"utils", "windows"})
    public void switchToNewWindowSwitchesToOpenedWindow() {
        windowsPage.clickOpenNewWindowAndSwitch();
        assertThat(windowsPage.getNewWindowHeading())
                .as("New window should show the expected heading")
                .isEqualTo("New Window");
    }
}