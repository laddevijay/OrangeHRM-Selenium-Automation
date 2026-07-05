package com.orangehrm.utilities;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelUtility {

    // Logger instance for this class
    private static final Logger log = LogManager.getLogger(ExcelUtility.class);

    /**
     * This method converts a cell value into String format based on its type.
     * Handles String, Numeric, Boolean, Formula, and Blank cells.
     */
    private static String getCellValue(Cell cell) {

        if (cell == null) {
            log.debug("Encountered null cell, returning empty string");
            return "";
        }

        switch (cell.getCellType()) {

            case STRING:
                log.debug("Reading STRING cell value");
                return cell.getStringCellValue();

            case NUMERIC:
                log.debug("Reading NUMERIC cell value");
                if (DateUtil.isCellDateFormatted(cell)) {
                    log.debug("Cell is DATE formatted");
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf(cell.getNumericCellValue());
                }

            case BOOLEAN:
                log.debug("Reading BOOLEAN cell value");
                return String.valueOf(cell.getBooleanCellValue());

            case FORMULA:
                log.debug("Reading FORMULA cell");
                return cell.getCellFormula();

            case BLANK:
                log.debug("Encountered BLANK cell");
                return "";

            default:
                log.warn("Unknown cell type encountered");
                return "";
        }
    }

    /**
     * Reads data from the given Excel file and sheet.
     * 
     * @param filePath  Path of the Excel file
     * @param sheetName Name of the sheet to read
     * @return List of String arrays (each array represents one row)
     */
    public static List<String[]> getExcelData(String filePath, String sheetName) {

        log.info("Reading Excel file: {} | Sheet: {}", filePath, sheetName);

        List<String[]> data = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            // Fetch the sheet
            Sheet sheet = workbook.getSheet(sheetName);

            if (sheet == null) {
                log.error("Sheet not found: {}", sheetName);
                throw new RuntimeException("Sheet not found: " + sheetName);
            }

            log.info("Successfully accessed sheet: {}", sheetName);

            // Iterate through rows
            for (Row row : sheet) {

                // Skip header row (row index 0)
                if (row.getRowNum() == 0) {
                    log.debug("Skipping header row");
                    continue;
                }

                List<String> rowDataList = new ArrayList<>();

                // Iterate through cells in a row
                for (Cell cell : row) {
                    rowDataList.add(getCellValue(cell));
                }

                log.debug("Row {} data: {}", row.getRowNum(), rowDataList);

                // Convert List<String> to String[] and add to main list
                data.add(rowDataList.toArray(new String[0]));
            }

            log.info("Total rows read (excluding header): {}", data.size());

        } catch (IOException e) {
            log.error("Error reading Excel file: {}", filePath, e);
            throw new RuntimeException("Unable to read Excel file: " + filePath, e);
        }

        return data;
    }
}