package com.example.library.util;

import com.example.library.domain.BookRecord;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

import java.io.IOException;
import java.util.List;

public class PdfUtil {

    /* ===============================
       COMMON SAFE METHOD
    ================================ */
    private static String safe(String v) {
        return v == null ? "" : v;
    }

    /* ===============================
       TABLE PDF (FILTERED / BULK)
    ================================ */
    public static void generateBooksTablePdf(
            String title,
            List<BookRecord> books,
            HttpServletResponse response) {

        try (PDDocument document = new PDDocument()) {

            PDPage page = new PDPage();
            document.addPage(page);

            PDPageContentStream content =
                    new PDPageContentStream(document, page);

            // ===== TITLE =====
            content.setFont(PDType1Font.HELVETICA_BOLD, 16);
            content.beginText();
            content.newLineAtOffset(200, 750);
            content.showText(title);
            content.endText();

            // ===== TABLE HEADER =====
            float startX = 50;
            float startY = 700;
            float rowHeight = 20;
            float[] colWidths = {150, 150, 100, 80};

            content.setFont(PDType1Font.HELVETICA_BOLD, 12);
            float x = startX;

            String[] headers = {"Title", "Author", "Genre", "Year"};
            for (int i = 0; i < headers.length; i++) {
                content.beginText();
                content.newLineAtOffset(x + 5, startY);
                content.showText(headers[i]);
                content.endText();
                x += colWidths[i];
            }

            content.moveTo(startX, startY - 5);
            content.lineTo(startX + 480, startY - 5);
            content.stroke();

            // ===== ROWS =====
            content.setFont(PDType1Font.HELVETICA, 11);
            float y = startY - rowHeight;

            for (BookRecord book : books) {
                x = startX;

                String[] row = {
                        safe(book.getTitle()),
                        safe(book.getAuthor()),
                        safe(book.getGenre()),
                        String.valueOf(book.getPublicationYear())
                };

                for (int i = 0; i < row.length; i++) {
                    content.beginText();
                    content.newLineAtOffset(x + 5, y);
                    content.showText(row[i]);
                    content.endText();
                    x += colWidths[i];
                }

                y -= rowHeight;

                if (y < 50) {
                    content.close();
                    page = new PDPage();
                    document.addPage(page);
                    content = new PDPageContentStream(document, page);
                    y = 700;
                }
            }

            content.close();
            document.save(response.getOutputStream());

        } catch (IOException e) {
            throw new RuntimeException("PDF generation failed", e);
        }
    }

    /* ===============================
       SINGLE BOOK PDF
    ================================ */
    public static void generateSingleBookPdf(
            BookRecord book,
            HttpServletResponse response) {

        try (PDDocument document = new PDDocument()) {

            PDPage page = new PDPage();
            document.addPage(page);

            PDPageContentStream cs =
                    new PDPageContentStream(document, page);

            float startX = 80;
            float startY = 700;
            float gap = 22;

            cs.setFont(PDType1Font.HELVETICA_BOLD, 20);
            cs.beginText();
            cs.newLineAtOffset(180, 750);
            cs.showText("BOOK DETAILS");
            cs.endText();

            cs.moveTo(80, 735);
            cs.lineTo(520, 735);
            cs.stroke();

            cs.setFont(PDType1Font.HELVETICA_BOLD, 13);
            cs.beginText();
            cs.newLineAtOffset(startX, startY);
            cs.showText("Title:");
            cs.newLineAtOffset(0, -gap);
            cs.showText("Author:");
            cs.newLineAtOffset(0, -gap);
            cs.showText("Genre:");
            cs.newLineAtOffset(0, -gap);
            cs.showText("Year:");
            cs.endText();

            cs.setFont(PDType1Font.HELVETICA, 13);
            cs.beginText();
            cs.newLineAtOffset(startX + 140, startY);
            cs.showText(safe(book.getTitle()));
            cs.newLineAtOffset(0, -gap);
            cs.showText(safe(book.getAuthor()));
            cs.newLineAtOffset(0, -gap);
            cs.showText(safe(book.getGenre()));
            cs.newLineAtOffset(0, -gap);
            cs.showText(String.valueOf(book.getPublicationYear()));
            cs.endText();

            cs.close();
            document.save(response.getOutputStream());

        } catch (IOException e) {
            throw new RuntimeException("Single book PDF failed", e);
        }
    }
}

