package com.orangehrm.webpages;

import org.openqa.selenium.WebDriver;

import com.orangehrm.actiondriver.ActionDriver;

public class HomePage_MyInfoPage {
	private WebDriver driver;
	private ActionDriver actiondriver;

	public HomePage_MyInfoPage(WebDriver driver) {
		this.driver = driver;
		this.actiondriver = new ActionDriver(driver);
	}

}
