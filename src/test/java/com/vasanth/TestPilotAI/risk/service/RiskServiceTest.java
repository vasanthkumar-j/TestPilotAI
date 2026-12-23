package com.vasanth.TestPilotAI.risk.service;

import com.vasanth.TestPilotAI.risk.model.RiskResponse;
import com.vasanth.TestPilotAI.testcase.entity.TestCase;
import com.vasanth.TestPilotAI.testcase.repository.TestCaseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.groups.Tuple.tuple;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RiskServiceTest {

    @Mock
    private TestCaseRepository testCaseRepository;

    @InjectMocks
    private RiskService riskService;

    @Test
    void calculateRisk_derivesPriorityAndSortsDescending() {
        TestCase low = new TestCase();
        low.setTestCaseId("TC004");
        low.setRiskScore(30);

        TestCase high = new TestCase();
        high.setTestCaseId("TC001");
        high.setRiskScore(120); // clamped to 100

        TestCase medium = new TestCase();
        medium.setTestCaseId("TC003");
        medium.setRiskScore(65);

        when(testCaseRepository.findAll()).thenReturn(List.of(low, high, medium));

        List<RiskResponse> results = riskService.calculateRisk();

        assertThat(results)
                .extracting(RiskResponse::getTestCaseId, RiskResponse::getRiskScore, RiskResponse::getPriority)
                .containsExactly(
                        tuple("TC001", 100, "High"),
                        tuple("TC003", 65, "Medium"),
                        tuple("TC004", 30, "Low")
                );
    }

    @Test
    void calculateRisk_returnsEmptyListWhenNoTestCasesExist() {
        when(testCaseRepository.findAll()).thenReturn(List.of());

        assertThat(riskService.calculateRisk()).isEmpty();
    }
}
