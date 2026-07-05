package com.orangehrm.ui.testcases;

import org.testng.annotations.Test;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.openqa.selenium.By;
import com.orangehrm.base.BaseClass;
import com.orangehrm.webpages.Login_Page;

public class TS000_DemoTests extends BaseClass {

	Login_Page loginPage;

	@Test
	public void testLogin() {
		loginPage = new Login_Page(getDriver());
		String title = loginPage.titleOfPage();
		Assert.assertEquals(title, "OrangeHRM");
	}

	@Test
	public void testLogin2() {
		loginPage = new Login_Page(getDriver()); // inject driver
		loginPage.titleOfPage();
	}
}
