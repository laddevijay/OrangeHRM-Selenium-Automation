package com.orangehrm.webpages;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.orangehrm.actiondriver.ActionDriver;
import com.orangehrm.base.BaseClass;

public class Login_Page {
	private WebDriver driver;
	private ActionDriver actiondriver;
	public static final Logger log = BaseClass.log; // Using logger from BaseClass

	public Login_Page(WebDriver driver) {
		this.driver = driver;
		this.actiondriver = new ActionDriver(driver);
		log.info("Login_Page initialized with driver: {}", driver);
	}

	By inputUsername = By.xpath("//input[@name='username']");
	By inputPassword = By.xpath("//input[@name='password']");
	By btnLogin = By.xpath("//button[@type='submit']");
	By errorMessage = By.xpath("//p[text()='Invalid credentials']");
	By companyLogo = By.xpath("//div[@class='orangehrm-login-branding']/img");

	public String titleOfPage() {
		log.debug("Retrieving login page title");
		String title = driver.getTitle();
		log.debug("Login page title retrieved: {}", title);
		return title;
	}

	public Home_Page loginToApp(String username, String password) {
		log.info("Performing login with user: {}", username);
		actiondriver.type(inputUsername, username);
		actiondriver.type(inputPassword, password);
		actiondriver.click(btnLogin);
		log.info("Login submitted for user: {}", username);

		return new Home_Page(driver); // same driver passed
	}

	public String loginToAppWithInvalidCredentials(String username, String password) {
		log.info("Attempting invalid login with user: {}", username);
		actiondriver.type(inputUsername, username);
		actiondriver.type(inputPassword, password);
		actiondriver.click(btnLogin);

		String err = actiondriver.getText(errorMessage);
		log.debug("Invalid login error message: {}", err);
		return err;
	}

	public boolean isCompanyLogoDisplayed() {
		log.debug("Checking if company logo is displayed");
		boolean displayed = actiondriver.isDisplayed(companyLogo);
		log.debug("Company logo displayed -> {}", displayed);
		return displayed;
	}

	public boolean isloginButtonDisplayed() {
		log.debug("Checking if login button is displayed");
		boolean displayed = actiondriver.isDisplayed(btnLogin);
		log.debug("Login button displayed -> {}", displayed);
		return displayed;
	}

}
