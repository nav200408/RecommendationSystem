package com.example.demo.service;
import com.example.demo.model.MatchResult;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.ByteArrayOutputStream;
import java.util.List;
public class MatchResultExcelExporter {

    public static byte[] export(List<MatchResult> results) throws Exception {

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Matching Results");

        // Header
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Buyer");
        header.createCell(1).setCellValue("Seller");
        header.createCell(2).setCellValue("Fitness Buyer → Seller");
        header.createCell(3).setCellValue("Fitness Seller → Buyer");

        int rowIdx = 1;
        for (MatchResult r : results) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(r.getBuyer());
            row.createCell(1).setCellValue(r.getSeller());
            row.createCell(2).setCellValue(r.getFitnessBtoS());
            row.createCell(3).setCellValue(r.getFitnessStoB());
        }

        for (int i = 0; i < 4; i++) {
            sheet.autoSizeColumn(i);
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        workbook.close();

        return out.toByteArray();
    }
}
