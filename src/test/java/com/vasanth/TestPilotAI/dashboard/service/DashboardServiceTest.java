package com.vasanth.TestPilotAI.dashboard.service;

import com.vasanth.TestPilotAI.dashboard.model.DashboardResponse;
import com.vasanth.TestPilotAI.requirement.repository.RequirementRepository;
import com.vasanth.TestPilotAI.testcase.repository.TestCaseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private RequirementRepository requirementRepository;

    @Mock
    private TestCaseRepository testCaseRepository;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void getDashboardData_aggregatesCountsAndRoundsCoverage() {
        when(requirementRepository.count()).thenReturn(5L);
        when(testCaseRepository.count()).thenReturn(6L);
        when(testCaseRepository.countByRiskScoreGreaterThanEqual(80)).thenReturn(4L);
        when(testCaseRepository.countByDuplicateStatus("Duplicate")).thenReturn(1L);

        DashboardResponse response = dashboardService.getDashboardData();

        assertThat(response.getTotalRequirements()).isEqualTo(5);
        assertThat(response.getTotalTestCases()).isEqualTo(6);
        assertThat(response.getHighRiskTestCases()).isEqualTo(4);
        assertThat(response.getDuplicateTestCases()).isEqualTo(1);
        assertThat(response.getCoveragePercentage()).isEqualTo(66.67);
    }

    @Test
    void getDashboardData_returnsZeroCoverageWhenNoTestCasesExist() {
        when(requirementRepository.count()).thenReturn(2L);
        when(testCaseRepository.count()).thenReturn(0L);
        when(testCaseRepository.countByRiskScoreGreaterThanEqual(80)).thenReturn(0L);
        when(testCaseRepository.countByDuplicateStatus("Duplicate")).thenReturn(0L);

        DashboardResponse response = dashboardService.getDashboardData();

        assertThat(response.getTotalRequirements()).isEqualTo(2);
        assertThat(response.getTotalTestCases()).isZero();
        assertThat(response.getHighRiskTestCases()).isZero();
        assertThat(response.getDuplicateTestCases()).isZero();
        assertThat(response.getCoveragePercentage()).isZero();
    }
}
