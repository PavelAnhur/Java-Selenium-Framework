package org.example.tests.ui;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.example.pages.WindowsPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("The Internet")
@Feature("Multiple Windows")
public class WindowsTests extends BaseTest {

    @Autowired
    private WindowsPage windowsPage;

    @BeforeMethod
    public void setUpPage() {
        windowsPage.open();
    }

    @Test(groups = {"utils", "windows"})
    @Story("Switching to a newly opened window shows the new window content")
    @Severity(SeverityLevel.NORMAL)
    public void switchToNewWindowSwitchesToOpenedWindow() {
        windowsPage.clickOpenNewWindowAndSwitch();
        assertThat(windowsPage.getNewWindowHeading())
                .as("New window should show the expected heading")
                .isEqualTo("New Window");
    }
}