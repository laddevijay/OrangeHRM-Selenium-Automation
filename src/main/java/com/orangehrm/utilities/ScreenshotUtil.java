package com.orangehrm.utilities;


import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.imageio.ImageIO;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import ru.yandex.qatools.ashot.AShot;
import ru.yandex.qatools.ashot.Screenshot;
import ru.yandex.qatools.ashot.shooting.ShootingStrategies;

/**
 * Utility class for screenshot operations
 * Handles both Base64 and file-based screenshots
 */
public class ScreenshotUtil {

    /**
     * Capture screenshot in Base64 format (for Extent Report)
     */
    public static String captureBase64(WebDriver driver) {
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Capture screenshot and store in file system
     */
    public static String captureScreenshotToFile(WebDriver driver, String testName) {

    	String folderPath = System.getProperty("user.dir") 
    	        + "/src/test/resources/TestScreenprints/";

        // Create folder if not exists
        File directory = new File(folderPath);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String filePath = folderPath + testName + "_" + timestamp + ".png";

        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(src.toPath(), new File(filePath).toPath(), StandardCopyOption.REPLACE_EXISTING);
            return filePath;

        } catch (IOException e) {
            return "Screenshot capture failed: " + e.getMessage();
        }
    }
    public static String captureFullPageScreenshot(WebDriver driver, String testName) {

        String folderPath = System.getProperty("user.dir")
                + "/reports/screenshots/";

        // Create folder if not exists
        File dir = new File(folderPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String filePath = folderPath + testName + "_FULL_" + timestamp + ".png";

        try {
            // AShot full page screenshot
            Screenshot screenshot = new AShot()
                    .shootingStrategy(ShootingStrategies.viewportPasting(1000)) // scroll delay
                    .takeScreenshot(driver);

            ImageIO.write(screenshot.getImage(), "PNG", new File(filePath));

            return filePath;

        } catch (Exception e) {
            return "Full page screenshot failed: " + e.getMessage();
        }
    }
}