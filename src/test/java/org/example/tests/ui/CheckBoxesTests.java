package org.example.tests.ui;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.example.pages.CheckBoxesPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("The Internet")
@Feature("Check Boxes")
public class CheckBoxesTests extends BaseTest {

    @Autowired
    private CheckBoxesPage checkBoxesPage;

    @BeforeMethod
    public void setUpPage() {
        checkBoxesPage.open();
    }

    @Test(groups = {"utils", "checkboxes"})
    @Story("Clicking the first checkbox with retry selects it")
    @Severity(SeverityLevel.NORMAL)
    public void clickFirstCheckboxWithRetrySelectsCheckbox() {
        int maxRetries = 3;
        checkBoxesPage.clickFirstCheckboxWithRetry(maxRetries);
        assertThat(checkBoxesPage.isFirstCheckboxSelected())
                .as("Checkbox should be selected after the click")
                .isTrue();
    }
}
