package com.example.qapom.core;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Reporter {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private Reporter() {}

    public static void write(WebDriver driver, String testId, String status, String message) {
        try {
            Path reports = Path.of("Reports");
            Files.createDirectories(reports);

            String screenshotPath = "";
            if (driver instanceof TakesScreenshot screenshotDriver) {
                Path screenshot = reports.resolve(testId + ".png");
                byte[] png = screenshotDriver.getScreenshotAs(OutputType.BYTES);
                Files.write(screenshot, png);
                screenshotPath = screenshot.toString();
                try {
                    Allure.attachment(testId + " browser screenshot", "image/png",
                            new ByteArrayInputStream(png), AttachmentOptions.withFileExtension(".png"));
                } catch (RuntimeException e) {
                    System.err.println("Could not attach screenshot to Allure: " + e.getMessage());
                }
            }

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("test_id", testId);
            result.put("status", status);
            result.put("message", message);
            result.put("timestamp_utc", Instant.now().toString());
            result.put("screenshot", screenshotPath);

            MAPPER.writerWithDefaultPrettyPrinter()
                    .writeValue(reports.resolve("execution_report.json").toFile(), result);
        } catch (Exception e) {
            System.err.println("Could not write report: " + e.getMessage());
        }
    }
}
