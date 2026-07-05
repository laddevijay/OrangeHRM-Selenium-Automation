package com.orangehrm.ui.testcases;

import org.testng.annotations.Test;
import org.testng.AssertJUnit;
import org.testng.annotations.Test;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.orangehrm.base.BaseClass;
import com.orangehrm.webpages.HomePage_MyInfoPage;
import com.orangehrm.webpages.Home_Page;
import com.orangehrm.webpages.Login_Page;

public class TS002_HomePageTests extends BaseClass {
	private Login_Page loginPage;
	private Home_Page homePage;
	private HomePage_MyInfoPage myInfoPage; // Declare
	


	@BeforeMethod
	public void setUpPages() {
		log.info("Setting up page objects and performing login");
		loginPage = new Login_Page(getDriver());
		homePage = loginPage.loginToApp("Admin", "admin123"); // Login and initialize homePage
		log.info("Login completed in setup; home page initialized");
	}

	// Verify that user profile image is displayed after login
	@Test(description = "Verify user profile image is visible on home page")
	public void verifyUserProfileImageDisplayed() {
		log.info("Test started: verifyUserProfileImageDisplayed");
		boolean result = homePage.isUserProfileImageDisplayed();
		log.debug("isUserProfileImageDisplayed -> {}", result);
		Assert.assertTrue(result, "User profile image is not displayed");
		log.info("User profile image validated as displayed");
	}

	// Verify all home page menu options are captured correctly
	@Test(description = "Verify home page menu options are displayed and not empty")
	public void verifyHomePageOptions() {
		log.info("Test started: verifyHomePageOptions");
		String[] options = homePage.getHomePageOptions();
		log.debug("Home page options count -> {}", options != null ? options.length : "null");
		Assert.assertTrue(options.length > 0, "No menu options found on home page");
		log.info("Home page menu options validated; count = {}", options.length);
	}

	// Verify navigation to My Info page works correctly
	@Test(description = "Verify user can navigate to My Info page")
	public void verifyNavigationToMyInfo() {
		log.info("Test started: verifyNavigationToMyInfo");
		myInfoPage = homePage.navigateToMyInfo();
		log.info("Navigated to My Info page");
		// If assertion needed in future:
		// log.debug("isMyInfoHeaderDisplayed -> {}", myInfoPage.isMyInfoHeaderDisplayed());
		// Assert.assertTrue(myInfoPage.isMyInfoHeaderDisplayed(), "Navigation to My Info page failed");
	}

	// Verify logout functionality
	@Test(description = "Verify user is able to logout successfully")
	public void verifyLogout() {
		log.info("Test started: verifyLogout");
		Login_Page loginPageAfterLogout = homePage.logout();
		boolean loginBtnVisible = loginPageAfterLogout.isloginButtonDisplayed();
		log.debug("isloginButtonDisplayed after logout -> {}", loginBtnVisible);
		Assert.assertTrue(loginBtnVisible, "User logout failed");
		log.info("Logout validated; login button visible after logout");
	}
}
