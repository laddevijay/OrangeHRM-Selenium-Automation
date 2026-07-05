package com.orangehrm.utilities;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import com.aventstack.extentreports.*;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

/**
 * Centralized Extent Report Manager
 * Handles report creation, logging, and screenshot attachment
 */
public class ExtentReportManager {

    private static ExtentReports extent;
    private static ThreadLocal<ExtentTest> test = new ThreadLocal<>();

    private static final String REPORT_PATH = System.getProperty("user.dir")
            + "/reports/ExtentReport_" + getTimeStamp() + ".html";

    /**
     * Initialize Extent Report instance (Singleton)
     */
    public static ExtentReports initReport() {

        if (extent == null) {

            ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_PATH);

            spark.config().setDocumentTitle("Automation Report");
            spark.config().setReportName("Test Execution Report");
            spark.config().setTheme(com.aventstack.extentreports.reporter.configuration.Theme.DARK);

            extent = new ExtentReports();
            extent.attachReporter(spark);

            extent.setSystemInfo("Framework", "Selenium + TestNG");
            extent.setSystemInfo("Author", "Vijay Ladde");
            extent.setSystemInfo("OS", System.getProperty("os.name"));
        }

        return extent;
    }

    /**
     * Create test node for each test method
     */
    public static void createTest(String testName) {
        ExtentTest extentTest = initReport().createTest(testName);
        test.set(extentTest);
    }

    /**
     * Get current thread test instance
     */
    public static ExtentTest getTest() {
        return test.get();
    }

    /**
     * Capture Base64 screenshot
     */
    public static String captureBase64(WebDriver driver) {
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Flush report (write to file)
     */
    public static void flush() {
        if (extent != null) {
            extent.flush();
        }
    }

    /**
     * Generate timestamp
     */
    private static String getTimeStamp() {
        return new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
    }
}