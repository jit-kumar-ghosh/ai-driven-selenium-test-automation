package com.example.qapom.models;

import java.util.List;

public class TestCaseFile {
    public String test_suite_id;
    public String app_under_test;
    public List<TestCase> test_cases;

    public static class TestCase {
        public String id;
        public String title;
        public String priority;
        public String username;
        public String password;
        public String expected_title;
    }
}
