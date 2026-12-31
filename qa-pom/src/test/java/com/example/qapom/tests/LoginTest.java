package com.example.qapom.tests;

import com.example.qapom.core.BaseTest;
import org.testng.Reporter;
import com.example.qapom.models.TestCaseFile;
import com.example.qapom.pages.InventoryPage;
import com.example.qapom.pages.LoginPage;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.qameta.allure.Allure;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.InputStream;

public class LoginTest extends BaseTest {
    @Test(description = "A valid login opens the Products page", groups = "smoke")
    public void validUserCanLogin() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        TestCaseFile data;

        try (InputStream input = getClass().getResourceAsStream("/testcases.json")) {
            Assert.assertNotNull(input, "Missing testcases.json resource");
            data = mapper.readValue(input, TestCaseFile.class);
        }

        TestCaseFile.TestCase testCase = data.test_cases.get(0);
        Allure.parameter("Test case", testCase.id);
        Allure.description(testCase.title);
        Reporter.getCurrentTestResult().setAttribute("testCaseId", testCase.id);
        WebDriver driver = driver();
        LoginPage login = new LoginPage(driver);
        Allure.step("Open the SauceDemo login page", () -> login.open(data.app_under_test));
        Allure.step("Sign in with valid credentials", () -> login.login(testCase.username, testCase.password));

        Allure.step("Verify the inventory URL and page title", () -> {
            InventoryPage inventory = new InventoryPage(driver);
            Assert.assertTrue(inventory.isOpen(), "Expected inventory page URL");
            Assert.assertEquals(inventory.getTitle(), testCase.expected_title);
        });
    }
}
