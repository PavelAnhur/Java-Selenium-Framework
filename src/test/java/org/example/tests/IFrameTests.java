package org.example.tests;

import org.example.pages.IFramePage;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class IFrameTests extends BaseTest {

    @Autowired
    private IFramePage iframePage;

    @BeforeMethod
    public void setUpPage() {
        iframePage.open();
    }

    @Test(groups = {"utils", "frames"})
    public void switchToFrameByIndexAndBackToDefaultContent() {
        iframePage.switchToEditorFrame();
        assertThat(iframePage.isEditorDisplayed())
                .as("Editor body should be visible inside the frame")
                .isTrue();
        iframePage.switchBackToDefaultContent();
        assertThat(iframePage.isIframeElementDisplayed())
                .as("Iframe element should be visible after switching back to default content")
                .isTrue();
    }
}
