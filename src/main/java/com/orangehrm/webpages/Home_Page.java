package com.orangehrm.webpages;

import java.util.List;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.orangehrm.actiondriver.ActionDriver;
import com.orangehrm.base.BaseClass;

public class Home_Page {

	private WebDriver driver;
	private ActionDriver actiondriver;
	public static final Logger log = BaseClass.log; // Using logger from BaseClass

	public Home_Page(WebDriver driver) {
		this.driver = driver;
		this.actiondriver = new ActionDriver(driver);
		log.info("Home_Page initialized with driver: {}", driver);
	}

	By userProfileImage = By.xpath("//span[@class='oxd-userdropdown-tab']/img");
	By inputPassword = By.xpath("//input[@name='password']");
	By homePageOptions = By.xpath("//ul[@class='oxd-main-menu']/li/a/span");
	By myInfoOption = By.xpath("//ul[@class='oxd-main-menu']/li/a/span[text()='My Info']");
	By btnSearch = By.xpath("//button[@class='oxd-icon-button oxd-main-menu-button']");
	By btnLogout = By.xpath("//ul[@class='oxd-dropdown-menu']/li[4]");
	By userDropdown = By.xpath("//ul[@class='oxd-dropdown-menu']/li");

	// Reusable method to fetch visible text from elements
	// It trims spaces and removes empty values
	private List<String> getElementsText(By locator) {
		log.debug("Fetching text from elements with locator: {}", locator);
		List<String> texts = driver.findElements(locator).stream().map(e -> e.getText().trim())
				.filter(text -> !text.isEmpty()).toList();
		log.debug("Found {} text items for locator {}", texts.size(), locator);
		return texts;
	}

	// Checks if user profile image is displayed on the page
	public boolean isUserProfileImageDisplayed() {
		log.debug("Checking if user profile image is displayed");
		boolean displayed = actiondriver.isDisplayed(userProfileImage);
		log.debug("User profile image displayed -> {}", displayed);
		return displayed;
	}

	// Returns all home page menu options as a String array
	public String[] getHomePageOptions() {
		log.debug("Retrieving home page menu options");
		List<String> options = getElementsText(homePageOptions);
		log.debug("Home page options retrieved: count = {}", options.size());
		return options.toArray(new String[0]);
	}

	// Generic method to click on any menu option based on visible text
	public void clickOnMenuOption(String optionName) {
		log.info("Attempting to click on menu option: {}", optionName);
		var elements = driver.findElements(homePageOptions).stream().filter(e -> optionName.equals(e.getText().trim()))
				.findFirst();
		if (elements.isPresent()) {
			log.debug("Menu option '{}' found, performing click", optionName);
			elements.get().click();
		} else {
			log.warn("Menu option '{}' not found on the home page", optionName);
		}
	}

	// Navigates specifically to My Info page using generic method
	public HomePage_MyInfoPage navigateToMyInfo() {
		log.info("Navigating to My Info page");
		clickOnMenuOption("My Info");
		log.info("Navigation to My Info attempted");
		return new HomePage_MyInfoPage(driver);
	}

	// Performs logout by opening profile dropdown and clicking logout
	public Login_Page logout() {
		log.info("Performing logout");
		actiondriver.click(userProfileImage);
		log.debug("User profile image clicked to open dropdown");
		actiondriver.click(btnLogout);
		log.info("Logout option clicked");
		return new Login_Page(driver);
	}

}