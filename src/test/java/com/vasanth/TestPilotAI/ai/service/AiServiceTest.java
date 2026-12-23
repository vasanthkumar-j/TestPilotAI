package com.vasanth.TestPilotAI.ai.service;

import com.vasanth.TestPilotAI.ai.model.AiResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AiServiceTest {

    private AiService aiService;

    @BeforeEach
    void setUp() {
        aiService = new AiService();
    }

    @Test
    void generateTestCases_returnsExpectedTestCaseSet() {
        List<AiResponse> results = aiService.generateTestCases("User should login using email and password");

        assertThat(results).hasSize(4);
        assertThat(results)
                .extracting(AiResponse::getTestCaseId)
                .containsExactly("TC001", "TC002", "TC003", "TC004");
        assertThat(results)
                .extracting(AiResponse::getType)
                .containsExactly("Positive", "Negative", "Validation", "Boundary");
        assertThat(results)
                .allSatisfy(tc -> {
                    assertThat(tc.getTitle()).isNotBlank();
                    assertThat(tc.getSteps()).isNotBlank();
                    assertThat(tc.getExpectedResult()).isNotBlank();
                    assertThat(tc.getPriority()).isNotBlank();
                    assertThat(tc.getDuplicateStatus()).isNotBlank();
                    assertThat(tc.getRiskScore()).isBetween(0, 100);
                });
    }

    @Test
    void generateTestCases_flagsExpectedDuplicateAndHighRiskEntries() {
        List<AiResponse> results = aiService.generateTestCases("Any requirement");

        long highPriorityCount = results.stream()
                .filter(tc -> "High".equals(tc.getPriority()))
                .count();
        long duplicateCount = results.stream()
                .filter(tc -> "Duplicate".equals(tc.getDuplicateStatus()))
                .count();

        assertThat(highPriorityCount).isEqualTo(2);
        assertThat(duplicateCount).isEqualTo(1);
        assertThat(results.get(2).getTestCaseId()).isEqualTo("TC003");
        assertThat(results.get(2).getDuplicateStatus()).isEqualTo("Duplicate");
    }
}
