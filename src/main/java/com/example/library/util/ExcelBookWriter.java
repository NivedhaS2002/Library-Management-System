package com.example.library.util;

import com.example.library.domain.BookRecord;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;

public class ExcelBookWriter {

    private static final String FILE_PATH = "books.xlsx";

    public static synchronized void write(BookRecord book) {

        try {
            Workbook workbook;
            Sheet sheet;
            File file = new File(FILE_PATH);

            if (file.exists()) {
                workbook = new XSSFWorkbook(new FileInputStream(file));
                sheet = workbook.getSheetAt(0);
            } else {
                workbook = new XSSFWorkbook();
                sheet = workbook.createSheet("Books");

                Row header = sheet.createRow(0);
                header.createCell(0).setCellValue("Title");
                header.createCell(1).setCellValue("Author");
                header.createCell(2).setCellValue("PublicationYear");
                header.createCell(3).setCellValue("Genre");
            }

            int rowNum = sheet.getLastRowNum() + 1;
            Row row = sheet.createRow(rowNum);

            row.createCell(0).setCellValue(book.getTitle());
            row.createCell(1).setCellValue(book.getAuthor());
            row.createCell(2).setCellValue(book.getPublicationYear());
            row.createCell(3).setCellValue(book.getGenre());

            FileOutputStream fos = new FileOutputStream(FILE_PATH);
            workbook.write(fos);
            workbook.close();
            fos.close();

        } catch (Exception e) {
            e.printStackTrace(); // Excel failure should not stop DB save
        }
    }
}
