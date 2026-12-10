package org.example.core;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URL;

public class WebDriverFactory {

    private static final String WINDOW_SIZE = "1920,1080";
    private static final String HEADLESS_BROWSER_ARGUMENT = "--headless=new";
    private static final String NO_SANDBOX_ARGUMENT = "--no-sandbox";
    private static final String DISABLE_DEV_SHM_ARGUMENT = "--disable-dev-shm-usage";
    private static final String WINDOW_SIZE_ARGUMENT = "--window-size=" + WINDOW_SIZE;
    private static final String FIREFOX_HEADLESS_ARGUMENT = "-headless";

    public static WebDriver createDriver(Browser browser, String gridUrl, boolean headless) {
        WebDriver driver = isGridUrl(gridUrl)
                ? createRemoteDriver(browser, gridUrl, headless)
                : createLocalDriver(browser, headless);
        driver.manage().window().maximize();
        return driver;
    }

    private static boolean isGridUrl(String gridUrl) {
        return gridUrl != null && !gridUrl.isBlank();
    }

    private static WebDriver createLocalDriver(Browser browser, boolean headless) {
        return switch (browser) {
            case CHROME -> {
                WebDriverManager.chromedriver().setup();
                yield new ChromeDriver(chromeOptions(headless));
            }
            case FIREFOX -> {
                WebDriverManager.firefoxdriver().setup();
                yield new FirefoxDriver(firefoxOptions(headless));
            }
            case EDGE -> {
                WebDriverManager.edgedriver().setup();
                yield new EdgeDriver(edgeOptions(headless));
            }
        };
    }

    private static WebDriver createRemoteDriver(Browser browser, String gridUrl, boolean headless) {
        try {
            return new RemoteWebDriver(new URL(gridUrl), capabilitiesFor(browser, headless));
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid selenium.grid.url: " + gridUrl, e);
        }
    }

    private static Capabilities capabilitiesFor(Browser browser, boolean headless) {
        return switch (browser) {
            case CHROME -> chromeOptions(headless);
            case FIREFOX -> firefoxOptions(headless);
            case EDGE -> edgeOptions(headless);
        };
    }

    private static ChromeOptions chromeOptions(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments(HEADLESS_BROWSER_ARGUMENT, NO_SANDBOX_ARGUMENT, DISABLE_DEV_SHM_ARGUMENT, WINDOW_SIZE_ARGUMENT);
        }
        return options;
    }

    private static FirefoxOptions firefoxOptions(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments(FIREFOX_HEADLESS_ARGUMENT);
        }
        return options;
    }

    private static EdgeOptions edgeOptions(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        if (headless) {
            options.addArguments(HEADLESS_BROWSER_ARGUMENT, NO_SANDBOX_ARGUMENT, DISABLE_DEV_SHM_ARGUMENT, WINDOW_SIZE_ARGUMENT);
        }
        return options;
    }
}
