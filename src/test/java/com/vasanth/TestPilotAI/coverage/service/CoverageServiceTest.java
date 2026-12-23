package com.vasanth.TestPilotAI.coverage.service;

import com.vasanth.TestPilotAI.coverage.model.CoverageResponse;
import com.vasanth.TestPilotAI.requirement.repository.RequirementRepository;
import com.vasanth.TestPilotAI.testcase.entity.TestCase;
import com.vasanth.TestPilotAI.testcase.repository.TestCaseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CoverageServiceTest {

    @Mock
    private RequirementRepository requirementRepository;

    @Mock
    private TestCaseRepository testCaseRepository;

    @InjectMocks
    private CoverageService coverageService;

    @Test
    void calculateCoverage_countsDistinctLinkedRequirementsAndMarksGood() {
        when(requirementRepository.count()).thenReturn(5L);

        TestCase tc1 = new TestCase();
        tc1.setRequirementId(1L);
        TestCase tc2 = new TestCase();
        tc2.setRequirementId(1L); // duplicate requirement link
        TestCase tc3 = new TestCase();
        tc3.setRequirementId(2L);
        TestCase tc4 = new TestCase();
        tc4.setRequirementId(3L);
        TestCase tc5 = new TestCase();
        tc5.setRequirementId(4L);

        when(testCaseRepository.findAll()).thenReturn(List.of(tc1, tc2, tc3, tc4, tc5));

        CoverageResponse response = coverageService.calculateCoverage();

        assertThat(response.getTotalRequirements()).isEqualTo(5);
        assertThat(response.getCoveredRequirements()).isEqualTo(4);
        assertThat(response.getCoveragePercentage()).isEqualTo(80.0);
        assertThat(response.getCoverageStatus()).isEqualTo("GOOD");
    }

    @Test
    void calculateCoverage_marksAverageBetween50And79() {
        when(requirementRepository.count()).thenReturn(4L);
        TestCase tc1 = new TestCase();
        tc1.setRequirementId(1L);
        TestCase tc2 = new TestCase();
        tc2.setRequirementId(2L);
        when(testCaseRepository.findAll()).thenReturn(List.of(tc1, tc2));

        CoverageResponse response = coverageService.calculateCoverage();

        assertThat(response.getCoveragePercentage()).isEqualTo(50.0);
        assertThat(response.getCoverageStatus()).isEqualTo("AVERAGE");
    }

    @Test
    void calculateCoverage_handlesZeroRequirementsSafely() {
        when(requirementRepository.count()).thenReturn(0L);
        when(testCaseRepository.findAll()).thenReturn(List.of());

        CoverageResponse response = coverageService.calculateCoverage();

        assertThat(response.getCoveragePercentage()).isZero();
        assertThat(response.getCoverageStatus()).isEqualTo("POOR");
    }
}
