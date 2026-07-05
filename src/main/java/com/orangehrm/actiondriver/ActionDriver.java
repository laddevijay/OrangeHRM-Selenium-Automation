package com.orangehrm.actiondriver;

import java.time.Duration;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.orangehrm.base.BaseClass;
import com.orangehrm.utilities.JavaScriptUtilities;

public class ActionDriver {

	private WebDriver driver;
	private WebDriverWait wait;
	private JavaScriptUtilities jsUtil;
	public static final Logger logger = BaseClass.log; // Using logger from BaseClass

	public ActionDriver(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		this.jsUtil = new JavaScriptUtilities(driver); // JS util injected
	}

	// ------------------ CLICK ------------------ //
	public void click(By locator) {
		logger.info("Click started for locator: {}", locator);
		try {
			WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
			element.click();
			highlightWithFlash(locator, true); // Highlight on success
			logger.info("Click successful for locator: {}", locator);
		} catch (Exception e) {
			logger.warn("Normal click failed. Trying JS Click for: {}", locator);
			try {
				WebElement element = driver.findElement(locator);
				jsUtil.click(element);
				highlightWithFlash(locator, true); // Highlight on success
				logger.info("JS Click successful for locator: {}", locator);
			} catch (Exception ex) {
				logger.error("Both normal click and JS click failed for: {}", locator, ex);
				throw new RuntimeException("Both normal click and JS click failed: " + locator, ex);
			}
		}
	}

	// ------------------ TYPE ------------------ //

	public void type(By locator, String value) {
		logger.info("Typing started for locator: {} with value: {}", locator, value);
		try {
			WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
			element.clear();
			element.sendKeys(value);
			logger.info("Typing successful for locator: {}", locator);
		} catch (Exception e) {
			logger.warn("Normal sendKeys failed. Trying JS sendKeys for: {}", locator);
			try {
				WebElement element = driver.findElement(locator);
				jsUtil.type(element, value);
				logger.info("JS typing successful for locator: {}", locator);
			} catch (Exception ex) {
				logger.error("Both normal type and JS type failed for: {}", locator, ex);
				throw new RuntimeException("Both normal type and JS type failed: " + locator, ex);
			}
		}
	}

	// ------------------ GET TEXT ------------------ //

	public String getText(By locator) {
		logger.info("Getting text for locator: {}", locator);
		try {
			String text = wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getText();
			logger.debug("Text retrieved: {}", text);
			return text;
		} catch (Exception e) {
			logger.error("Unable to get text from element: {}", locator, e);
			throw new RuntimeException("Unable to get text from element: " + locator, e);
		}
	}

	// ------------------ STATE METHODS ------------------ //

	public boolean isDisplayed(By locator) {
		try {
			boolean result = wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).isDisplayed();
			logger.debug("isDisplayed [{}] → {}", locator, result);
			return result;
		} catch (Exception e) {
			logger.warn("isDisplayed failed for locator: {}", locator);
			return false;
		}
	}

	public boolean isPresent(By locator) {
		try {
			boolean result = driver.findElements(locator).size() > 0;
			logger.debug("isPresent [{}] → {}", locator, result);
			return result;
		} catch (Exception e) {
			logger.warn("isPresent failed for locator: {}", locator);
			return false;
		}
	}

	public boolean isEnabled(By locator) {
		try {
			boolean result = wait.until(ExpectedConditions.presenceOfElementLocated(locator)).isEnabled();
			logger.debug("isEnabled [{}] → {}", locator, result);
			return result;
		} catch (Exception e) {
			logger.warn("isEnabled failed for locator: {}", locator);
			return false;
		}
	}

	public boolean isSelected(By locator) {
		try {
			boolean result = wait.until(ExpectedConditions.presenceOfElementLocated(locator)).isSelected();
			logger.debug("isSelected [{}] → {}", locator, result);
			return result;
		} catch (Exception e) {
			logger.warn("isSelected failed for locator: {}", locator);
			return false;
		}
	}

	// ------------------ ATTRIBUTE ------------------ //

	public String getAttribute(By locator, String attr) {
		logger.info("Getting attribute '{}' for locator: {}", attr, locator);
		try {
			return wait.until(ExpectedConditions.presenceOfElementLocated(locator)).getAttribute(attr);
		} catch (Exception e) {
			logger.error("Unable to get attribute '{}' from locator: {}", attr, locator, e);
			throw new RuntimeException("Unable to get attribute: " + locator, e);
		}
	}

	// ------------------ CLEAR ------------------ //

	public void clear(By locator) {
		logger.info("Clearing element for locator: {}", locator);
		try {
			wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).clear();
			logger.info("Clear successful for locator: {}", locator);
		} catch (Exception e) {
			logger.error("Unable to clear element: {}", locator, e);
			throw new RuntimeException("Unable to clear element: " + locator, e);
		}
	}

	// ------------------ ELEMENT COUNT ------------------ //

	public int getElementCount(By locator) {
		try {
			int count = driver.findElements(locator).size();
			logger.debug("Element count for [{}] → {}", locator, count);
			return count;
		} catch (Exception e) {
			logger.warn("Failed to get element count for locator: {}", locator);
			return 0;
		}
	}

	// ------------------ WAIT UTILITIES ------------------ //

	public WebElement waitForElementVisible(By locator) {
		logger.debug("Waiting for element visible: {}", locator);
		try {
			return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
		} catch (TimeoutException e) {
			logger.error("Element not visible: {}", locator, e);
			throw new RuntimeException("Element not visible: " + locator, e);
		}
	}

	public WebElement waitForElementClickable(By locator) {
		logger.debug("Waiting for element clickable: {}", locator);
		try {
			return wait.until(ExpectedConditions.elementToBeClickable(locator));
		} catch (TimeoutException e) {
			logger.error("Element not clickable: {}", locator, e);
			throw new RuntimeException("Element not clickable: " + locator, e);
		}
	}

	public WebElement waitForElementPresent(By locator) {
		logger.debug("Waiting for element present: {}", locator);
		try {
			return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
		} catch (TimeoutException e) {
			logger.error("Element not present: {}", locator, e);
			throw new RuntimeException("Element not present: " + locator, e);
		}
	}

	// ------------------ SCROLL ------------------ //

	public void scrollToElement(By locator) {
		logger.info("Scrolling to element: {}", locator);
		try {
			WebElement element = driver.findElement(locator);
			jsUtil.scrollToElement(element);
			logger.info("Scroll successful for locator: {}", locator);
		} catch (Exception e) {
			logger.error("Unable to scroll to element: {}", locator, e);
			throw new RuntimeException("Unable to scroll to element: " + locator, e);
		}
	}

	public String getElementDescription(By locator) {
		if (driver == null) {
			return "Driver is null, cannot get element description.";
		}
		if (locator == null) {
			return "Locator is null, cannot get element description.";
		}

		try {
			WebElement element = driver.findElement(locator);

			// Check each attribute in order of priority, stop at first match
			String id = element.getDomAttribute("id");
			if (!isEmpty(id)) {
				return String.format("Element [id='%s']", id);
			} else if (!isEmpty(element.getDomAttribute("name"))) {
				return String.format("Element [name='%s']", element.getDomAttribute("name"));
			}

			else if (!isEmpty(element.getDomAttribute("aria-label"))) {
				return String.format("Element [aria-label='%s']", element.getDomAttribute("aria-label"));
			} else if (!isEmpty(element.getDomAttribute("placeholder"))) {
				return String.format("Element [placeholder='%s']", element.getDomAttribute("placeholder"));
			} else if (!isEmpty(element.getDomAttribute("value"))) {
				String value = element.getDomAttribute("value");
				String displayValue = value.length() > 20 ? value.substring(0, 20) + "..." : value;
				return String.format("Element [value='%s']", displayValue);
			} else if (!isEmpty(element.getDomAttribute("type"))) {
				return String.format("Element [type='%s']", element.getDomAttribute("type"));
			}

			else if (!isEmpty(element.getDomAttribute("title"))) {
				return String.format("Element [title='%s']", element.getDomAttribute("title"));
			} else if (!isEmpty(element.getDomAttribute("alt"))) {
				return String.format("Element [alt='%s']", element.getDomAttribute("alt"));
			} else if (!isEmpty(element.getDomAttribute("role"))) {
				return String.format("Element [role='%s']", element.getDomAttribute("role"));
			} else if (!isEmpty(element.getDomAttribute("class"))) {
				String className = element.getDomAttribute("class");
				// Handle multiple classes
				if (className.split(" ").length > 1) {
					String firstClass = className.split(" ")[0];
					return String.format("Element [class='%s' + %d more]", firstClass, className.split(" ").length - 1);
				}
				return String.format("Element [class='%s']", className);
			} else {
				String text = element.getText();
				if (!isEmpty(text)) {
					String displayText = text.length() > 20 ? text.substring(0, 20) + "..." : text;
					return String.format("Element [text='%s']", displayText);
				}
			}

		} catch (NoSuchElementException e) {
			return "Element not found for locator: " + locator;
		} catch (StaleElementReferenceException e) {
			return "Element is stale (no longer attached to DOM) for locator: " + locator;
		} catch (Exception e) {
			return "Error retrieving element description: " + e.getMessage();
		}
		return "Element found but no descriptive attributes available for locator: " + locator;

	}

	public boolean isEmpty(String value) {
		return value == null || value.trim().isEmpty();
	}

	public void highlightWithFlash(By locator, boolean isSuccess) {

		String finalColor = isSuccess ? "green" : "red";
		String flashColor = "yellow";

		logger.debug("Highlighting element [{}] with status: {}", locator, isSuccess ? "SUCCESS" : "FAILURE");

		try {
			// Use wait to avoid stale / visibility issues
			WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));

			// Capture original style
			String originalStyle = element.getAttribute("style");

			// ⚡ Flash effect
			JavaScriptUtilities.flashElement(element, flashColor, 3, 120);

			// 🎯 Apply final border
			JavaScriptUtilities.setBorder(element, finalColor);

			// Small wait for visibility
			Thread.sleep(250);

			// 🔄 Revert back to original style
			JavaScriptUtilities.revertStyle(element, originalStyle);

			logger.debug("Highlight applied successfully on: {}", locator);

		} catch (Exception e) {
			logger.warn("HighlightWithFlash failed for locator: {}", locator, e);

		}
	}
}