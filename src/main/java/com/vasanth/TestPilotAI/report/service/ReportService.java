package com.vasanth.TestPilotAI.report.service;

import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

@Service
public class ReportService {

    public byte[] generatePdf() throws Exception {

        Document document = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        PdfWriter.getInstance(document, out);

        document.open();

        document.add(new Paragraph("TestPilot AI Report"));
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Total Requirements : 10"));
        document.add(new Paragraph("Total Test Cases : 40"));
        document.add(new Paragraph("High Risk Test Cases : 8"));
        document.add(new Paragraph("Duplicate Test Cases : 2"));
        document.add(new Paragraph("Coverage : 80%"));

        document.close();

        return out.toByteArray();
    }
}