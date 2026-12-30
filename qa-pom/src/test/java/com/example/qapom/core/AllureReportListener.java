package com.example.qapom.core;

import org.testng.IExecutionListener;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class AllureReportListener implements IExecutionListener {
    @Override
    public void onExecutionFinish() {
        if (!Files.isDirectory(Path.of("target/allure-results"))) {
            System.err.println("Skipping Allure HTML generation because no results directory exists.");
            return;
        }
        List<String> command = System.getProperty("os.name").startsWith("Windows")
                ? List.of("cmd.exe", "/d", "/c", "allure.cmd")
                : List.of("allure");
        ProcessBuilder builder = new ProcessBuilder(new java.util.ArrayList<>(command));
        builder.command().addAll(List.of("generate", "target/allure-results", "--clean"));
        try {
            Process process = builder.redirectErrorStream(true)
                    .redirectOutput(ProcessBuilder.Redirect.INHERIT).start();
            int exit = process.waitFor();
            if (exit == 0 && Files.isRegularFile(Path.of("allure-report/index.html"))) {
                System.out.println("Allure report generated at allure-report/index.html");
            } else {
                System.err.println("Allure generation failed (exit " + exit + "). Check the Allure CLI installation.");
            }
        } catch (IOException e) {
            System.err.println("Cannot run Allure CLI. Check PATH. " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Allure generation interrupted.");
        }
    }
}
