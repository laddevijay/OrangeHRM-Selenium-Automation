package com.orangehrm.base;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.Properties;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;

import com.orangehrm.utilities.ExtentReportManager;
import com.orangehrm.utilities.LoggerManager;
import io.github.bonigarcia.wdm.WebDriverManager;

public class BaseClass {

    private static final ThreadLocal<WebDriver> tlDriver = new ThreadLocal<>();
    public static final Logger log = LoggerManager.getLogger(BaseClass.class);
    
    // Load properties once at class loading (read-only, thread-safe)
    private static final Properties PROPS = loadConfigStatic();
    
    static {
        // Setup drivers once to avoid race conditions
        setupDrivers();
    }
    
    private static void setupDrivers() {
        log.info("Setting up WebDriver managers...");
        WebDriverManager.chromedriver().setup();
        WebDriverManager.firefoxdriver().setup();
        WebDriverManager.edgedriver().setup();
        log.info("WebDriver managers setup complete.");
    }
    
    private static Properties loadConfigStatic() {
        Properties prop = new Properties();
        try (FileInputStream fis = new FileInputStream("src/main/resources/configuration.properties")) {
            prop.load(fis);
            log.info("Configuration loaded successfully.");
        } catch (IOException e) {
            log.error("Failed to load configuration file.", e);
            throw new RuntimeException("Failed to load configuration", e);
        }
        return prop;
    }
    
    public static WebDriver getDriver() {
        WebDriver driver = tlDriver.get();
        if (driver == null) {
            throw new IllegalStateException("WebDriver is not initialized. Call setup() first.");
        }
        return driver;
    }
    
    private WebDriver initDriver(String browserName) {
        log.info("Initializing browser: {} for thread: {}", browserName, Thread.currentThread().getName());
        
        switch (browserName.toLowerCase()) {
            case "chrome":
                ChromeOptions chromeOptions = new ChromeOptions();
                chromeOptions.addArguments("--start-maximized", "--disable-notifications");
                return new ChromeDriver(chromeOptions);
                
            case "firefox":
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                firefoxOptions.addArguments("--start-maximized");
                return new FirefoxDriver(firefoxOptions);
                
            case "edge":
                EdgeOptions edgeOptions = new EdgeOptions();
                edgeOptions.addArguments("--start-maximized", "--disable-notifications");
                return new EdgeDriver(edgeOptions);
                
            default:
                throw new IllegalArgumentException("Browser not supported: " + browserName);
        }
    }
    
    @BeforeMethod
    public void setup() {
        log.info("========== TEST SETUP STARTED for thread: {} ==========", 
                 Thread.currentThread().getName());
        
        String browserName = PROPS.getProperty("browser");
        String url = PROPS.getProperty("url");
        long implicitWait = Long.parseLong(PROPS.getProperty("implicitWait"));
        
        log.info("Browser: {}", browserName);
        log.info("Application URL: {}", url);
        log.info("Implicit Wait: {} seconds", implicitWait);
        
        WebDriver driver = initDriver(browserName);
        tlDriver.set(driver);
        
        getDriver().manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
        getDriver().get(url);
        
        log.info("========== TEST SETUP COMPLETED ==========");
    }
    
    @AfterMethod
    public void tearDown() {
        log.info("========== TEST TEARDOWN STARTED for thread: {} ==========", 
                 Thread.currentThread().getName());
        
        try {
            WebDriver driver = tlDriver.get();
            if (driver != null) {
                log.info("Closing browser...");
                driver.quit();
                log.info("Browser closed successfully.");
            }
        } catch (Exception e) {
            log.error("Error during driver teardown.", e);
        } finally {
            tlDriver.remove();
            log.debug("ThreadLocal driver removed for thread: {}", 
                      Thread.currentThread().getName());
        }
        
        log.info("========== TEST TEARDOWN COMPLETED ==========");
    }

}