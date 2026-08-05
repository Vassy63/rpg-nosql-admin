package com.nosql.tools;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;

/**
 * Debug: In ra các dòng đầu của mỗi sheet để kiểm tra cấu trúc.
 */
public class SheetDebug {

    public static void main(String[] args) throws Exception {
        String excelPath = args.length > 0 ? args[0] : "..\\NoSQL_GameRPG_Collections.xlsx";
        
        File excelFile = new File(excelPath);
        System.out.println("Reading: " + excelFile.getAbsolutePath());
        System.out.println("Exists: " + excelFile.exists());

        try (Workbook workbook = new XSSFWorkbook(excelFile)) {
            for (String sheetName : new String[]{"vatpham", "giaodichvatpham", "taikhoan", "classnhanvat"}) {
                Sheet sheet = workbook.getSheet(sheetName);
                if (sheet == null) {
                    System.out.println("\nSheet '" + sheetName + "': NOT FOUND");
                    continue;
                }
                System.out.println("\n========== Sheet: " + sheetName + " ==========");
                System.out.println("FirstRowNum: " + sheet.getFirstRowNum());
                System.out.println("LastRowNum: " + sheet.getLastRowNum());
                
                // In 5 dòng đầu
                for (int r = 0; r <= Math.min(5, sheet.getLastRowNum()); r++) {
                    Row row = sheet.getRow(r);
                    if (row == null) {
                        System.out.println("  Row " + r + ": NULL");
                        continue;
                    }
                    System.out.print("  Row " + r + " [" + row.getFirstCellNum() + "-" + row.getLastCellNum() + "]: ");
                    for (int c = 0; c < Math.min(20, row.getLastCellNum()); c++) {
                        Cell cell = row.getCell(c);
                        if (cell != null) {
                            String val = getCellString(cell);
                            System.out.print("|" + c + "=" + val);
                        }
                    }
                    System.out.println("|");
                }
            }
        }
    }

    static String getCellString(Cell cell) {
        if (cell == null) return "NULL";
        switch (cell.getCellType()) {
            case STRING: return "\"" + cell.getStringCellValue() + "\"";
            case NUMERIC: {
                double d = cell.getNumericCellValue();
                if (d == Math.floor(d)) return String.valueOf((long)d);
                return String.valueOf(d);
            }
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            case BLANK: return "BLANK";
            case FORMULA: return "FORMULA";
            default: return "?";
        }
    }
}
