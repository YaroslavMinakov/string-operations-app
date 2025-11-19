package org.example;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ExcelExporter {

    public static void exportToExcel(Connection connection) throws SQLException, IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("String Operations");
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "Operation Type", "String1", "String2", "Length1",
                "Length2", "Concatenated", "Are Equal", "Comparison Result", "Created At"};

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }
        String sql = "SELECT * FROM string_operations ORDER BY created_at";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            int rowNum = 1;
            while (rs.next()) {
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(rs.getInt("id"));
                row.createCell(1).setCellValue(rs.getString("operation_type"));
                row.createCell(2).setCellValue(rs.getString("string1"));
                row.createCell(3).setCellValue(rs.getString("string2"));

                int length1 = rs.getInt("length1");
                row.createCell(4).setCellValue(rs.wasNull() ? "" : String.valueOf(length1));

                int length2 = rs.getInt("length2");
                row.createCell(5).setCellValue(rs.wasNull() ? "" : String.valueOf(length2));

                row.createCell(6).setCellValue(rs.getString("concatenated"));

                boolean areEqual = rs.getBoolean("are_equal");
                row.createCell(7).setCellValue(rs.wasNull() ? "" : (areEqual ? "Yes" : "No"));

                int comparison = rs.getInt("comparison_result");
                row.createCell(8).setCellValue(rs.wasNull() ? "" : String.valueOf(comparison));

                row.createCell(9).setCellValue(rs.getTimestamp("created_at").toString());
            }
        }
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
        try (FileOutputStream fileOut = new FileOutputStream("string_operations.xlsx")) {
            workbook.write(fileOut);
        }

        workbook.close();
    }
}