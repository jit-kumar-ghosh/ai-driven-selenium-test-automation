package com.example.qapom.core;

import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

public final class TestListener implements ITestListener, IInvokedMethodListener {
    @Override
    public void onTestStart(ITestResult result) {
        System.out.println("Starting " + result.getMethod().getQualifiedName());
    }

    // Attach before Allure finalizes the result in its test outcome callbacks.
    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        if (!method.isTestMethod()) {
            return;
        }
        String status = switch (result.getStatus()) {
            case ITestResult.SUCCESS -> "PASS";
            case ITestResult.SKIP -> "SKIP";
            default -> "FAIL";
        };
        report(result, status);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        // A setup failure can skip the test without invoking its method.
        if (result.getAttribute("reported") == null) {
            report(result, "SKIP");
        }
    }
    private void report(ITestResult result, String status) {
        if (result.getInstance() instanceof BaseTest test) {
            result.setAttribute("reported", true);
            String id = (String) result.getAttribute("testCaseId");
            Throwable cause = result.getThrowable();
            Reporter.write(test.driver(), id == null ? result.getName() : id, status,
                    cause == null ? result.getMethod().getDescription() : cause.toString());
        }
    }
}
