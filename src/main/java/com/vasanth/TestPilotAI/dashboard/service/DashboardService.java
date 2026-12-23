package com.vasanth.TestPilotAI.dashboard.service;

import com.vasanth.TestPilotAI.dashboard.model.DashboardResponse;
import com.vasanth.TestPilotAI.requirement.repository.RequirementRepository;
import com.vasanth.TestPilotAI.testcase.repository.TestCaseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private static final Logger log = LoggerFactory.getLogger(DashboardService.class);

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
        log.debug("Dashboard metrics: requirements={} testCases={} highRisk={} duplicates={}",
                totalRequirements, totalTestCases, highRisk, duplicateCount);
        return new DashboardResponse(
                (int) totalRequirements,
                (int) totalTestCases,
                (int) highRisk,
                (int) duplicateCount,
                Math.round(coverage * 100.0) / 100.0
        );
    }
}
