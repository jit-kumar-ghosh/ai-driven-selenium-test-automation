package com.example.qapom.core;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

public abstract class BaseTest {
    private final ThreadLocal<WebDriver> browsers = new ThreadLocal<>();

    @BeforeMethod(alwaysRun = true)
    @Parameters("browser")
    public void startBrowser(@Optional("chrome") String browser) {
        browsers.set(DriverFactory.create(browser));
    }

    protected WebDriver driver() {
        return browsers.get();
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        WebDriver browser = driver();
        browsers.remove();
        if (browser != null) {
            browser.quit();
        }
    }
}
