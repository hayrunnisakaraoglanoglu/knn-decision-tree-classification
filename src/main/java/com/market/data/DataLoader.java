package com.market.data;

import com.market.model.UserRecord;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DataLoader {

    public List<UserRecord> loadFromXlsx(String filePath) {
        List<UserRecord> records = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);

            int clientCodeIdx   = -1;
            int genderIdx       = -1;
            int lineNetTotalIdx = -1;
            int brandIdx        = -1;
            int brandCodeIdx    = -1;
            int categoryIdx     = -1;

            for (Cell cell : headerRow) {
                String header = cell.getStringCellValue().trim().toUpperCase();
                int idx = cell.getColumnIndex();
                switch (header) {
                    case "CLIENTCODE"      -> clientCodeIdx   = idx;
                    case "GENDER"          -> genderIdx       = idx;
                    case "LINENETTOTAL"    -> lineNetTotalIdx = idx;
                    case "BRAND"           -> brandIdx        = idx;
                    case "BRANDCODE"       -> brandCodeIdx    = idx;
                    case "CATEGORY_NAME1"  -> categoryIdx     = idx;
                }
            }

            System.out.println("Sutun indeksleri:");
            System.out.println("  CLIENTCODE   : " + clientCodeIdx);
            System.out.println("  GENDER       : " + genderIdx);
            System.out.println("  LINENETTOTAL : " + lineNetTotalIdx);
            System.out.println("  BRAND        : " + brandIdx);
            System.out.println("  BRANDCODE    : " + brandCodeIdx);
            System.out.println("  CATEGORY     : " + categoryIdx);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                try {
                    String clientCode   = getCellValue(row, clientCodeIdx);
                    String gender       = getCellValue(row, genderIdx);
                    String lineNetStr   = getCellValue(row, lineNetTotalIdx);
                    String brand        = getCellValue(row, brandIdx);
                    String brandCodeStr = getCellValue(row, brandCodeIdx);
                    String category     = getCellValue(row, categoryIdx);

                    if (clientCode.isEmpty() || gender.isEmpty() ||
                        lineNetStr.isEmpty()  || category.isEmpty()) continue;

                    double lineNetTotal = Double.parseDouble(lineNetStr);
                    int brandCode = (int) Double.parseDouble(brandCodeStr);

                    records.add(new UserRecord(clientCode, gender,
                                               lineNetTotal, brand,
                                               brandCode, category));

                } catch (Exception e) {
                    System.out.println("Satir " + i + " atildi: " + e.getMessage());
                }
            }

            System.out.println("Yuklenen kayit sayisi: " + records.size());

        } catch (IOException e) {
            System.out.println("Dosya okunamadi: " + e.getMessage());
        }

        return records;
    }

    private String getCellValue(Row row, int idx) {
        if (idx == -1) return "";
        Cell cell = row.getCell(idx);
        if (cell == null) return "";

        return switch (cell.getCellType()) {
            case STRING  -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf(cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default      -> "";
        };
    }
}