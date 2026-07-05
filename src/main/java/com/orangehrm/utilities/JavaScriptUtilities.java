package com.orangehrm.utilities;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class JavaScriptUtilities {

	private static WebDriver driver;
	private JavascriptExecutor js;

	public JavaScriptUtilities(WebDriver driver) {
		this.driver = driver;
		this.js = (JavascriptExecutor) driver;
	}

	// ------------------ BASIC ACTIONS ------------------ //

	public void click(WebElement element) {
		try {
			js.executeScript("arguments[0].click();", element);
		} catch (Exception e) {
			throw new RuntimeException("JS Click failed", e);
		}
	}

	public void type(WebElement element, String text) {
		try {
			js.executeScript("arguments[0].value = arguments[1];", element, text);
		} catch (Exception e) {
			throw new RuntimeException("JS Type failed", e);
		}
	}

	public void refreshPage() {
		js.executeScript("history.go(0);");
	}

	public void navigateTo(String url) {
		js.executeScript("window.location='" + url + "';");
	}

	// ------------------ GETTERS ------------------ //

	public String getTitle() {
		return js.executeScript("return document.title;").toString();
	}

	public String getURL() {
		return js.executeScript("return document.URL;").toString();
	}

	public String getDomain() {
		return js.executeScript("return document.domain;").toString();
	}

	public String getPageHeight() {
		return js.executeScript("return window.innerHeight;").toString();
	}

	public String getPageWidth() {
		return js.executeScript("return window.innerWidth;").toString();
	}

	// ------------------ SCROLL ------------------ //

	public void scrollBy(int x, int y) {
		js.executeScript("window.scrollBy(arguments[0], arguments[1]);", x, y);
	}

	public void scrollToElement(WebElement element) {
		js.executeScript("arguments[0].scrollIntoView(true);", element);
	}

	public void scrollToTop() {
		js.executeScript("window.scrollTo(0,0);");
	}

	public void scrollToBottom() {
		js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
	}

	// Smooth scroll utility
	public void scrollSlowly(int pixels, int steps, int delay) {
		try {
			for (int i = 0; i < steps; i++) {
				js.executeScript("window.scrollBy(0, arguments[0]);", pixels);
				Thread.sleep(delay);
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	// ------------------ UI EFFECTS ------------------ //

	public void drawBorder(WebElement element) {
		js.executeScript("arguments[0].style.border='3px solid red';", element);
	}

	public void flash(WebElement element) {
		String originalColor = element.getCssValue("backgroundColor");

		try {
			for (int i = 0; i < 5; i++) {
				changeColor("yellow", element);
				changeColor(originalColor, element);
			}
		} catch (Exception e) {
			throw new RuntimeException("Flash failed", e);
		}
	}

	private void changeColor(String color, WebElement element) throws InterruptedException {
		js.executeScript("arguments[0].style.backgroundColor='" + color + "'", element);
		Thread.sleep(200);
	}

	// ------------------ ALERT ------------------ //

	public void generateAlert(String message) {
		js.executeScript("alert('" + message + "');");
	}

	// ------------------ ZOOM ------------------ //

	public void zoom(String percentage) {
		js.executeScript("document.body.style.zoom='" + percentage + "'");
	}
	

    /**
     * Set border on element
     */
    public static void setBorder( WebElement element, String color) {
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].style.border='3px solid " + color + "'", element);
    }

    /**
     * Revert element style
     */
    public static void revertStyle( WebElement element, String originalStyle) {
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].setAttribute('style', arguments[1]);", element, originalStyle);
    }

    /**
     * Flash element (blink effect)
     */
    public static void flashElement(WebElement element, String flashColor, int times, int delay) {

        for (int i = 0; i < times; i++) {

            setBorder( element, flashColor);
            sleep(delay);

            setBorder( element, ""); // remove border temporarily
            sleep(delay);
        }
    }

    private static void sleep(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}