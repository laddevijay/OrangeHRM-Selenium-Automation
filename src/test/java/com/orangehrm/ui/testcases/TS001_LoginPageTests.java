package com.orangehrm.ui.testcases;

import org.testng.annotations.Test;
import org.testng.AssertJUnit;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.orangehrm.base.BaseClass;
import com.orangehrm.utilities.DataProviders;
import com.orangehrm.webpages.Home_Page;
import com.orangehrm.webpages.Login_Page;

public class TS001_LoginPageTests extends BaseClass {

	private Login_Page loginPage;
	private Home_Page homePage;

	@BeforeMethod
	public void setUpPages() {
		loginPage = new Login_Page(getDriver());
		homePage = new Home_Page(getDriver());
	}

	@Test(description = "Verify user is able to login with valid credentials")
	public void verifySuccessfulLogin() {
		log.info("Test started: verifySuccessfulLogin");

		// Validate page title
		String actualTitle = loginPage.titleOfPage();
		log.debug("Login page title retrieved: {}", actualTitle);
		Assert.assertTrue(actualTitle.contains("OrangeHRM"), "Login page title mismatch");
		log.info("Login page title validated");

		// Perform login
		log.info("Performing login with user: Admin");
		loginPage.loginToApp("Admin", "admin123");

		// Validate successful login
		boolean profileDisplayed = homePage.isUserProfileImageDisplayed();
		log.debug("Is user profile image displayed: {}", profileDisplayed);
		Assert.assertTrue(profileDisplayed, "User profile image is not displayed. Login might have failed.");
		log.info("Login successful - user profile image is displayed");

		// Driver (Single Instance)
		// ↓
		// Login_Page(driver)
		// ↓ click login
		// Browser navigates
		// ↓
		// Home_Page(driver) ← same driver reused
	}

	@Test(description = "Verify company logo is visible on login page")
	public void verifyCompanyLogoDisplayed() {
		log.info("Test started: verifyCompanyLogoDisplayed");
		boolean isLogoVisible = loginPage.isCompanyLogoDisplayed();
		log.debug("Company logo visible: {}", isLogoVisible);

		Assert.assertTrue(isLogoVisible, "Company logo is not displayed");
		log.info("Company logo visibility validated");
	}

	@Test(description = "Verify error message is displayed for invalid login credentials",
			dataProvider = "inValidLoginData", dataProviderClass=DataProviders.class)
	public void verifyInvalidLogin(String username, String password) {
		log.info("Test started: verifyInvalidLogin");
		log.info("Attempting invalid login with user: wrongUser");
		String errorMsg = loginPage.loginToAppWithInvalidCredentials(username, password);
		log.debug("Error message returned: {}", errorMsg);

		AssertJUnit.assertEquals(errorMsg, "Invalid credentials");
		log.info("Invalid login error message validated");
	}

	@Test(description = "Verify that login page title is displayed correctly")
	public void verifyPageTitle() {
		log.info("Test started: verifyPageTitle");
		String actualTitle = loginPage.titleOfPage();
		log.debug("Login page title retrieved: {}", actualTitle);
		AssertJUnit.assertEquals(actualTitle, "OrangeHRM");
		log.info("Login page title exact match validated");
	}

}
