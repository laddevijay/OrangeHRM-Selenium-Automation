package com.orangehrm.listeners;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import org.openqa.selenium.WebDriver;
import org.testng.IAnnotationTransformer;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.annotations.ITestAnnotation;

import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.orangehrm.base.BaseClass;
import com.orangehrm.utilities.ExtentReportManager;
import com.orangehrm.utilities.RetryAnalyzer;
import com.orangehrm.utilities.ScreenshotUtil;

/**
 * TestNG Listener for automatic reporting
 */
public class TestListener implements ITestListener, IAnnotationTransformer {

	public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
		// Apply RetryAnalyzer to all test methods

		annotation.setRetryAnalyzer(RetryAnalyzer.class);

	}

	@Override
	public void onStart(ITestContext context) {
		ExtentReportManager.initReport();
	}

	@Override
	public void onTestStart(ITestResult result) {
		ExtentReportManager.createTest(result.getMethod().getMethodName());
	}

	@Override
	public void onTestSuccess(ITestResult result) {
		ExtentReportManager.getTest().log(Status.PASS, "Test Passed");
	}

	@Override
	public void onTestFailure(ITestResult result) {

		WebDriver driver = ((BaseClass) result.getInstance()).getDriver();
		String testName = result.getMethod().getMethodName();

		// Log failure
		ExtentReportManager.getTest().fail(result.getThrowable());

		// ✅ Base64 screenshot (for report)
		String base64 = ScreenshotUtil.captureBase64(driver);

		ExtentReportManager.getTest().fail("Screenshot",
				MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());

		// ✅ File screenshot (for storage)
		String filePath = ScreenshotUtil.captureScreenshotToFile(driver, testName);

		// Optional: attach file path
		ExtentReportManager.getTest().info("Saved at: " + filePath);

		// Optional: clickable screenshot
		try {
			ExtentReportManager.getTest().addScreenCaptureFromPath(filePath);
		} catch (Exception e) {
			// ignore
		}
	}

	@Override
	public void onTestSkipped(ITestResult result) {
		ExtentReportManager.getTest().log(Status.SKIP, "Test Skipped");
	}

	@Override
	public void onFinish(ITestContext context) {
		ExtentReportManager.flush();
	}
}
