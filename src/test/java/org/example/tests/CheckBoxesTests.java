package org.example.tests;

import org.example.pages.CheckBoxesPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class CheckBoxesTests extends BaseTest {

    @Autowired
    private CheckBoxesPage checkBoxesPage;

    @BeforeMethod
    public void setUpPage() {
        checkBoxesPage.open();
    }

    @Test(groups = {"utils", "checkboxes"})
    public void clickFirstCheckboxWithRetrySelectsCheckbox() {
        checkBoxesPage.clickFirstCheckboxWithRetry(3);
        assertThat(checkBoxesPage.isFirstCheckboxSelected())
                .as("Checkbox should be selected after the click")
                .isTrue();
    }
}
