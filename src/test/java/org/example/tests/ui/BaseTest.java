package org.example.tests.ui;

import io.qameta.allure.Step;
import org.example.config.SpringConfig;
import org.example.listeners.TestListener;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.config.Scope;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Listeners;

@ContextConfiguration(classes = SpringConfig.class)
@Listeners(TestListener.class)
public abstract class BaseTest extends AbstractTestNGSpringContextTests {

    private static final String THREAD_SCOPE_NAME = "thread";
    private static final String WEB_DRIVER_BEAN_NAME = "webDriver";
    private static final String SCOPED_TARGET_PREFIX = "scopedTarget.";
    private final Logger logger = LoggerFactory.getLogger(BaseTest.class);

    @Autowired
    protected WebDriver driver;

    @AfterMethod(alwaysRun = true)
    @Step("Tear down WebDriver")
    public void tearDown() {
        try {
            if (driver != null) {
                driver.quit();
            }
        } catch (Exception e) {
            logger.warn("Failed to quit the WebDriver cleanly", e);
        } finally {
            evictThreadScopedDriver();
        }
    }

    private void evictThreadScopedDriver() {
        if (!(applicationContext instanceof ConfigurableApplicationContext configurableContext)) {
            return;
        }
        ConfigurableListableBeanFactory beanFactory = configurableContext.getBeanFactory();
        Scope threadScope = beanFactory.getRegisteredScope(THREAD_SCOPE_NAME);
        if (threadScope != null) {
            threadScope.remove(SCOPED_TARGET_PREFIX + WEB_DRIVER_BEAN_NAME);
        }
    }
}
