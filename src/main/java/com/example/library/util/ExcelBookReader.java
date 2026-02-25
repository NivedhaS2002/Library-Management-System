package com.example.library.util;

import com.example.library.domain.BookRecord;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ExcelBookReader {

    public static List<BookRecord> read(MultipartFile file) throws IOException {

        List<BookRecord> books = new ArrayList<>();

        Workbook workbook = new XSSFWorkbook(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {

            Row row = sheet.getRow(i);
            if (row == null) continue;

            BookRecord book = new BookRecord();

            book.setTitle(row.getCell(0).getStringCellValue());
            book.setAuthor(row.getCell(1).getStringCellValue());
            book.setPublicationYear(
                    (int) row.getCell(2).getNumericCellValue()
            );
            book.setGenre(row.getCell(3).getStringCellValue());

            books.add(book);
        }

        workbook.close();
        return books;
    }
}
