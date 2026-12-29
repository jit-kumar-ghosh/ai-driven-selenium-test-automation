package com.example.qapom.tests;

import com.example.qapom.core.DriverFactory;
import com.example.qapom.core.Reporter;
import com.example.qapom.models.TestCaseFile;
import com.example.qapom.pages.InventoryPage;
import com.example.qapom.pages.LoginPage;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.InputStream;

public class LoginTest {
    @Test
    public void validUserCanLogin() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        TestCaseFile data;

        try (InputStream input = getClass().getResourceAsStream("/testcases.json")) {
            Assert.assertNotNull(input, "Missing testcases.json resource");
            data = mapper.readValue(input, TestCaseFile.class);
        }

        TestCaseFile.TestCase testCase = data.test_cases.get(0);
        WebDriver driver = DriverFactory.create();
        String status = "FAIL";
        String message = "Test did not complete";

        try {
            new LoginPage(driver).open(data.app_under_test);
            new LoginPage(driver).login(testCase.username, testCase.password);

            InventoryPage inventory = new InventoryPage(driver);
            Assert.assertTrue(inventory.isOpen(), "Expected inventory page URL");
            Assert.assertEquals(inventory.getTitle(), testCase.expected_title);

            status = "PASS";
            message = "Login succeeded and expected page title was displayed";
        } catch (Throwable failure) {
            message = failure.toString();
            throw failure;
        } finally {
            Reporter.write(driver, testCase.id, status, message);
            driver.quit();
        }
    }
}
