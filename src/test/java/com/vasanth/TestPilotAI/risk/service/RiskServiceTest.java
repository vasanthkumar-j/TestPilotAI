package com.vasanth.TestPilotAI.risk.service;

import com.vasanth.TestPilotAI.risk.model.RiskResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.groups.Tuple.tuple;

class RiskServiceTest {

    private RiskService riskService;

    @BeforeEach
    void setUp() {
        riskService = new RiskService();
    }

    @Test
    void calculateRisk_returnsExpectedScoresAndPriorities() {
        List<RiskResponse> results = riskService.calculateRisk();

        assertThat(results).hasSize(4);
        assertThat(results)
                .extracting(RiskResponse::getTestCaseId, RiskResponse::getRiskScore, RiskResponse::getPriority)
                .containsExactly(
                        tuple("TC001", 95, "High"),
                        tuple("TC002", 90, "High"),
                        tuple("TC003", 70, "Medium"),
                        tuple("TC004", 50, "Low")
                );
    }

    @Test
    void calculateRisk_scoresAreInDescendingOrder() {
        List<RiskResponse> results = riskService.calculateRisk();

        assertThat(results)
                .extracting(RiskResponse::getRiskScore)
                .isSortedAccordingTo((a, b) -> Integer.compare(b, a));
    }
}
