package com.vasanth.TestPilotAI.report.service;

import com.vasanth.TestPilotAI.dashboard.model.DashboardResponse;
import com.vasanth.TestPilotAI.dashboard.service.DashboardService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private DashboardService dashboardService;

    @InjectMocks
    private ReportService reportService;

    @Test
    void generatePdf_producesValidPdfFromLiveDashboardData() throws Exception {
        when(dashboardService.getDashboardData()).thenReturn(new DashboardResponse(3, 12, 5, 1, 41.67));

        byte[] pdf = reportService.generatePdf();

        assertThat(pdf).isNotEmpty();
        assertThat(new String(pdf, 0, 5, StandardCharsets.US_ASCII)).isEqualTo("%PDF-");
        verify(dashboardService).getDashboardData();
    }
}
