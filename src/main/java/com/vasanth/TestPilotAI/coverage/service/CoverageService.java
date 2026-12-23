package com.vasanth.TestPilotAI.coverage.service;

import com.vasanth.TestPilotAI.coverage.model.CoverageResponse;
import com.vasanth.TestPilotAI.requirement.repository.RequirementRepository;
import com.vasanth.TestPilotAI.testcase.entity.TestCase;
import com.vasanth.TestPilotAI.testcase.repository.TestCaseRepository;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class CoverageService {

    private final RequirementRepository requirementRepository;
    private final TestCaseRepository testCaseRepository;

    public CoverageService(RequirementRepository requirementRepository,
                           TestCaseRepository testCaseRepository) {
        this.requirementRepository = requirementRepository;
        this.testCaseRepository = testCaseRepository;
    }

    public CoverageResponse calculateCoverage() {
        long totalRequirements = requirementRepository.count();
        long coveredRequirements = testCaseRepository.findAll().stream()
                .map(TestCase::getRequirementId)
                .filter(Objects::nonNull)
                .distinct()
                .count();

        double coveragePercentage = 0.0;
        if (totalRequirements > 0) {
            double raw = ((double) coveredRequirements / totalRequirements) * 100.0;
            coveragePercentage = Math.min(100.0, Math.round(raw * 100.0) / 100.0);
        }

        String coverageStatus;
        if (coveragePercentage >= 80) {
            coverageStatus = "GOOD";
        } else if (coveragePercentage >= 50) {
            coverageStatus = "AVERAGE";
        } else {
            coverageStatus = "POOR";
        }

        return new CoverageResponse(
                (int) totalRequirements,
                (int) coveredRequirements,
                coveragePercentage,
                coverageStatus
        );
    }
}
