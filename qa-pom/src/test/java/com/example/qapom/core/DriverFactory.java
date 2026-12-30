package com.example.qapom.core;

import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import java.util.Locale;

public final class DriverFactory {
    private DriverFactory() {
    }

    public static WebDriver create(String browserName) {
        String browser = browserName.toLowerCase(Locale.ROOT);

        return switch (browser) {
            case "edge", "microsoftedge", "microsoft edge" -> new EdgeDriver(edgeOptions());
            case "chrome" -> new ChromeDriver(chromeOptions());
            default -> throw new IllegalArgumentException("Unsupported browser: " + browserName);
        };
    }

    private static ChromeOptions chromeOptions() {
        ChromeOptions options = new ChromeOptions();
        addCommonOptions(options);
        return options;
    }

    private static EdgeOptions edgeOptions() {
        EdgeOptions options = new EdgeOptions();
        addCommonOptions(options);
        return options;
    }

    private static void addCommonOptions(MutableCapabilities options) {
        if (Boolean.parseBoolean(System.getProperty("headless", "false"))) {
            if (options instanceof ChromeOptions chromeOptions) {
                chromeOptions.addArguments("--headless=new");
            } else if (options instanceof EdgeOptions edgeOptions) {
                edgeOptions.addArguments("--headless=new");
            }
        }

        if (options instanceof ChromeOptions chromeOptions) {
            chromeOptions.addArguments("--window-size=1440,1000");
        } else if (options instanceof EdgeOptions edgeOptions) {
            edgeOptions.addArguments("--window-size=1440,1000");
        }
    }
}
