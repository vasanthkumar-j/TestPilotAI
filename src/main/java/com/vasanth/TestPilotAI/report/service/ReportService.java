package com.vasanth.TestPilotAI.report.service;

import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import com.vasanth.TestPilotAI.dashboard.model.DashboardResponse;
import com.vasanth.TestPilotAI.dashboard.service.DashboardService;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

@Service
public class ReportService {

    private final DashboardService dashboardService;

    public ReportService(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    public byte[] generatePdf() throws Exception {
        DashboardResponse dashboard = dashboardService.getDashboardData();

        Document document = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        PdfWriter.getInstance(document, out);

        document.open();

        document.add(new Paragraph("TestPilot AI Report"));
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Total Requirements : " + dashboard.getTotalRequirements()));
        document.add(new Paragraph("Total Test Cases : " + dashboard.getTotalTestCases()));
        document.add(new Paragraph("High Risk Test Cases : " + dashboard.getHighRiskTestCases()));
        document.add(new Paragraph("Duplicate Test Cases : " + dashboard.getDuplicateTestCases()));
        document.add(new Paragraph("Coverage : " + dashboard.getCoveragePercentage() + "%"));

        document.close();

        return out.toByteArray();
    }
}
