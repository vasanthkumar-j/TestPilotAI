package com.vasanth.TestPilotAI.coverage.service;

import com.vasanth.TestPilotAI.coverage.model.CoverageResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CoverageServiceTest {

    private CoverageService coverageService;

    @BeforeEach
    void setUp() {
        coverageService = new CoverageService();
    }

    @Test
    void calculateCoverage_returnsExpectedMetricsAndStatus() {
        CoverageResponse response = coverageService.calculateCoverage();

        assertThat(response.getTotalRequirements()).isEqualTo(10);
        assertThat(response.getCoveredRequirements()).isEqualTo(8);
        assertThat(response.getCoveragePercentage()).isEqualTo(80.0);
        assertThat(response.getCoverageStatus()).isEqualTo("GOOD");
    }
}
