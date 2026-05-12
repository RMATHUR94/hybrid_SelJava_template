package com.framework.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * ExcelReader — reads test data from .xlsx files using Apache POI.
 *
 * Supports:
 * - getData()        → returns Object[][] for use with @DataProvider
 * - getDataAsMaps()  → returns List<Map> with column headers as keys
 *
 * Interview Tip: Apache POI is the standard Java library for reading
 * Microsoft Office files. XSSFWorkbook = .xlsx; HSSFWorkbook = .xls.
 */
public class ExcelReader {

    private static final Logger log = LogManager.getLogger(ExcelReader.class);
    private static final String DATA_PATH = "testdata/";

    private ExcelReader() { /* utility class */ }

    /**
     * Reads Excel sheet and returns 2D Object array for TestNG @DataProvider.
     *
     * @param fileName  e.g., "LoginData.xlsx"
     * @param sheetName e.g., "Login"
     * @return Object[][] where each row is one test case
     */
    public static Object[][] getData(String fileName, String sheetName) {
        String filePath = DATA_PATH + fileName;
        log.info("Reading Excel: {} | Sheet: {}", filePath, sheetName);

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new RuntimeException("Sheet '" + sheetName
                        + "' not found in " + fileName);
            }

            int rowCount  = sheet.getLastRowNum();          // excludes header
            int colCount  = sheet.getRow(0).getLastCellNum();

            log.info("Rows: {} | Columns: {}", rowCount, colCount);
            Object[][] data = new Object[rowCount][colCount];

            for (int i = 1; i <= rowCount; i++) {           // row 0 = header
                Row row = sheet.getRow(i);
                for (int j = 0; j < colCount; j++) {
                    Cell cell = row.getCell(j);
                    data[i - 1][j] = getCellValue(cell);
                }
            }
            return data;

        } catch (IOException e) {
            log.error("Failed to read Excel file: {}", filePath);
            throw new RuntimeException("Excel read error: " + filePath, e);
        }
    }

    /**
     * Returns data as a List of Maps (column header → cell value).
     * More readable than Object[][] — use when column names matter.
     *
     * Example: map.get("username"), map.get("password")
     */
    public static List<Map<String, String>> getDataAsMaps(String fileName, String sheetName) {
        String filePath = DATA_PATH + fileName;
        List<Map<String, String>> dataList = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            Row headerRow = sheet.getRow(0);
            int colCount  = headerRow.getLastCellNum();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                Map<String, String> rowMap = new LinkedHashMap<>();
                for (int j = 0; j < colCount; j++) {
                    String header = getCellValue(headerRow.getCell(j));
                    String value  = getCellValue(row.getCell(j));
                    rowMap.put(header, value);
                }
                dataList.add(rowMap);
            }

        } catch (IOException e) {
            throw new RuntimeException("Excel read error: " + filePath, e);
        }
        return dataList;
    }

    /**
     * Safely reads cell value as String regardless of cell type.
     */
    private static String getCellValue(Cell cell) {
        if (cell == null) return "";
        DataFormatter formatter = new DataFormatter();
        return formatter.formatCellValue(cell).trim();
    }
}
