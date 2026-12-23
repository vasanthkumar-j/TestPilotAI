package com.vasanth.TestPilotAI.coverage.model;

public class CoverageResponse {

    private int totalRequirements;
    private int coveredRequirements;
    private double coveragePercentage;
    private String coverageStatus;

    public CoverageResponse() {
    }

    public CoverageResponse(int totalRequirements,
                            int coveredRequirements,
                            double coveragePercentage,
                            String coverageStatus) {
        this.totalRequirements = totalRequirements;
        this.coveredRequirements = coveredRequirements;
        this.coveragePercentage = coveragePercentage;
        this.coverageStatus = coverageStatus;
    }

    public int getTotalRequirements() {
        return totalRequirements;
    }

    public void setTotalRequirements(int totalRequirements) {
        this.totalRequirements = totalRequirements;
    }

    public int getCoveredRequirements() {
        return coveredRequirements;
    }

    public void setCoveredRequirements(int coveredRequirements) {
        this.coveredRequirements = coveredRequirements;
    }

    public double getCoveragePercentage() {
        return coveragePercentage;
    }

    public void setCoveragePercentage(double coveragePercentage) {
        this.coveragePercentage = coveragePercentage;
    }

    public String getCoverageStatus() {
        return coverageStatus;
    }

    public void setCoverageStatus(String coverageStatus) {
        this.coverageStatus = coverageStatus;
    }
}