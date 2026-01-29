package com.resumeai.resume_shortlisting.util;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;


import java.io.File;
import java.io.FileInputStream;

public class ResumeParserUtil {

    public String extractText(File file) {

        String name = file.getName().toLowerCase();

        try {
            if (name.endsWith(".pdf")) return extractPdf(file);
            if (name.endsWith(".docx")) return extractDocx(file);
            if (name.endsWith(".doc")) return extractDoc(file);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    private String extractPdf(File file) throws Exception {
        try (PDDocument doc = Loader.loadPDF(file)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(doc);
        }
    }


    private String extractDocx(File file) throws Exception {
        try (FileInputStream fis = new FileInputStream(file);
             XWPFDocument doc = new XWPFDocument(fis)) {
            return new XWPFWordExtractor(doc).getText();
        }
    }

    private String extractDoc(File file) throws Exception {
        try (FileInputStream fis = new FileInputStream(file);
             HWPFDocument doc = new HWPFDocument(fis)) {
            return new WordExtractor(doc).getText();
        }
    }
}
