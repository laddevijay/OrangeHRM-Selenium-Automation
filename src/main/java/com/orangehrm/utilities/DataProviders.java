package com.orangehrm.utilities;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.DataProvider;

public class DataProviders {

    // Logger instance
    private static final Logger log = LogManager.getLogger(DataProviders.class);

    // Excel file path (Test data location)
    public static String excelFilePath = System.getProperty("user.dir")
            + "/src/test/resources/testdata/UserCredentials.xlsx";

    /**
     * DataProvider for Valid Login Credentials
     * Reads data from "ValidCredentials" sheet
     */
    @DataProvider(name = "validLoginData")
    public static Object[][] getValidLoginData() {
        log.info("Fetching VALID login data from Excel");
        return getLoginData("ValidCredentials");
    }

    /**
     * DataProvider for Invalid Login Credentials
     * Reads data from "InValidCredentials" sheet
     */
    @DataProvider(name = "inValidLoginData")
    public static Object[][] getInvalidLoginData() {
        log.info("Fetching INVALID login data from Excel");
        return getLoginData("InValidCredentials");
    }

    /**
     * Generic method to fetch login data from given sheet
     * 
     * @param sheetName Name of the Excel sheet
     * @return Object[][] formatted for TestNG DataProvider
     */
    public static Object[][] getLoginData(String sheetName) {

        log.info("Reading data from sheet: {}", sheetName);

        // Fetch data from ExcelUtility (List of String arrays)
        List<String[]> dataList = ExcelUtility.getExcelData(excelFilePath, sheetName);

        if (dataList.isEmpty()) {
            log.warn("No data found in sheet: {}", sheetName);
            return new Object[0][0];
        }

        log.info("Total records fetched: {}", dataList.size());

        // Initialize Object array for TestNG DataProvider
        Object[][] dataArray = new Object[dataList.size()][dataList.get(0).length];

        // Convert List<String[]> → Object[][]
        for (int i = 0; i < dataList.size(); i++) {

            log.debug("Processing row {}: {}", i, (Object) dataList.get(i));

            dataArray[i][0] = dataList.get(i)[0]; // Username
            dataArray[i][1] = dataList.get(i)[1]; // Password
        }

        log.info("Data successfully converted to DataProvider format");

        return dataArray;
    }
}