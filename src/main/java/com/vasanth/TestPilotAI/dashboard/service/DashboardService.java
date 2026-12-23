package com.vasanth.TestPilotAI.dashboard.service;

import com.vasanth.TestPilotAI.dashboard.model.DashboardResponse;
import org.springframework.stereotype.Service;
import com.vasanth.TestPilotAI.requirement.repository.RequirementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import com.vasanth.TestPilotAI.testcase.repository.TestCaseRepository;

@Service
public class DashboardService {
    @Autowired
    private RequirementRepository requirementRepository;

    @Autowired
    private TestCaseRepository testCaseRepository;

    public DashboardResponse getDashboardData() {
        long highRisk = testCaseRepository.countByRiskScoreGreaterThanEqual(80);
        long duplicateCount = testCaseRepository.countByDuplicateStatus("Duplicate");
        long totalRequirements = requirementRepository.count();
        long totalTestCases = testCaseRepository.count();

        double coverage = 0;

        if (totalTestCases > 0) {
            coverage = ((double) highRisk / totalTestCases) * 100;
        }
        System.out.println("Requirement Count = " + totalRequirements);
        return new DashboardResponse(
                (int) totalRequirements,
                (int) totalTestCases,
                (int) highRisk,
                (int) duplicateCount,
                Math.round(coverage * 100.0) / 100.0
        );
    }
}