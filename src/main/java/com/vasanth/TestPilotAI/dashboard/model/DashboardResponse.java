package com.vasanth.TestPilotAI.dashboard.model;

public class DashboardResponse {

    private int totalRequirements;
    private int totalTestCases;
    private int highRiskTestCases;
    private int duplicateTestCases;
    private double coveragePercentage;

    public DashboardResponse(int totalRequirements,
                             int totalTestCases,
                             int highRiskTestCases,
                             int duplicateTestCases,
                             double coveragePercentage) {

        this.totalRequirements = totalRequirements;
        this.totalTestCases = totalTestCases;
        this.highRiskTestCases = highRiskTestCases;
        this.duplicateTestCases = duplicateTestCases;
        this.coveragePercentage = coveragePercentage;
    }

    public int getTotalRequirements() {
        return totalRequirements;
    }

    public void setTotalRequirements(int totalRequirements) {
        this.totalRequirements = totalRequirements;
    }

    public int getTotalTestCases() {
        return totalTestCases;
    }

    public void setTotalTestCases(int totalTestCases) {
        this.totalTestCases = totalTestCases;
    }

    public int getHighRiskTestCases() {
        return highRiskTestCases;
    }

    public void setHighRiskTestCases(int highRiskTestCases) {
        this.highRiskTestCases = highRiskTestCases;
    }

    public int getDuplicateTestCases() {
        return duplicateTestCases;
    }

    public void setDuplicateTestCases(int duplicateTestCases) {
        this.duplicateTestCases = duplicateTestCases;
    }

    public double getCoveragePercentage() {
        return coveragePercentage;
    }

    public void setCoveragePercentage(double coveragePercentage) {
        this.coveragePercentage = coveragePercentage;
    }
}