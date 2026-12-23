package com.vasanth.TestPilotAI.risk.model;

public class RiskResponse {

    private String testCaseId;
    private int riskScore;
    private String priority;

    public RiskResponse() {
    }

    public RiskResponse(String testCaseId, int riskScore, String priority) {
        this.testCaseId = testCaseId;
        this.riskScore = riskScore;
        this.priority = priority;
    }

    public String getTestCaseId() {
        return testCaseId;
    }

    public void setTestCaseId(String testCaseId) {
        this.testCaseId = testCaseId;
    }

    public int getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(int riskScore) {
        this.riskScore = riskScore;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }
}