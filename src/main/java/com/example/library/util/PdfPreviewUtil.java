package com.example.library.util;

import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;

import java.io.File;
import java.io.IOException;

public class PdfPreviewUtil {

    public static void generatePreview(
            File fullPdf,
            File previewPdf,
            int maxPages
    ) throws IOException {

        try (PDDocument fullDoc = PDDocument.load(fullPdf);
             PDDocument previewDoc = new PDDocument()) {

            int pages = Math.min(maxPages, fullDoc.getNumberOfPages());

            for (int i = 0; i < pages; i++) {
                PDPage page = fullDoc.getPage(i);
                previewDoc.addPage(page);
            }

            previewDoc.save(previewPdf);
        }
    }
}

