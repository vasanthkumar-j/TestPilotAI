package com.vasanth.TestPilotAI.coverage.service;

import com.vasanth.TestPilotAI.coverage.model.CoverageResponse;
import org.springframework.stereotype.Service;

@Service
public class CoverageService {

    public CoverageResponse calculateCoverage() {

        int totalRequirements = 10;
        int coveredRequirements = 8;

        double coveragePercentage =
                ((double) coveredRequirements / totalRequirements) * 100;

        String coverageStatus;

        if (coveragePercentage >= 80) {
            coverageStatus = "GOOD";
        } else if (coveragePercentage >= 50) {
            coverageStatus = "AVERAGE";
        } else {
            coverageStatus = "POOR";
        }

        return new CoverageResponse(
                totalRequirements,
                coveredRequirements,
                coveragePercentage,
                coverageStatus
        );
    }
}