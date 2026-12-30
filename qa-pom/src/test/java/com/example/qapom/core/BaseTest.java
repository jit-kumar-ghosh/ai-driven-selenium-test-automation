package com.example.qapom.core;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public abstract class BaseTest {
    private final ThreadLocal<WebDriver> browsers = new ThreadLocal<>();

    @BeforeMethod
    public void startBrowser() {
        browsers.set(DriverFactory.create());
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
