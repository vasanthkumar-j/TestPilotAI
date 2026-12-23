package com.vasanth.TestPilotAI.risk.service;

import com.vasanth.TestPilotAI.risk.model.RiskResponse;
import com.vasanth.TestPilotAI.testcase.entity.TestCase;
import com.vasanth.TestPilotAI.testcase.repository.TestCaseRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class RiskService {

    private final TestCaseRepository testCaseRepository;

    public RiskService(TestCaseRepository testCaseRepository) {
        this.testCaseRepository = testCaseRepository;
    }

    public List<RiskResponse> calculateRisk() {
        return testCaseRepository.findAll().stream()
                .map(this::toRiskResponse)
                .sorted(Comparator.comparingInt(RiskResponse::getRiskScore).reversed())
                .toList();
    }

    private RiskResponse toRiskResponse(TestCase tc) {
        int score = Math.max(0, Math.min(100, tc.getRiskScore()));
        String priority = derivePriority(score);
        return new RiskResponse(tc.getTestCaseId(), score, priority);
    }

    private String derivePriority(int riskScore) {
        if (riskScore >= 80) {
            return "High";
        }
        if (riskScore >= 50) {
            return "Medium";
        }
        return "Low";
    }
}
