package com.vasanth.TestPilotAI.ai.model;

public class AiResponse {

    private String testCaseId;
    private String type;
    private String priority;
    private int riskScore;
    private String duplicateStatus;
    private String title;
    private String steps;
    private String expectedResult;

    public AiResponse() {
    }

    public AiResponse(String testCaseId,
                      String type,
                      String priority,
                      int riskScore,
                      String duplicateStatus,
                      String title,
                      String steps,
                      String expectedResult) {

        this.testCaseId = testCaseId;
        this.type = type;
        this.priority = priority;
        this.riskScore = riskScore;
        this.duplicateStatus = duplicateStatus;
        this.title = title;
        this.steps = steps;
        this.expectedResult = expectedResult;
    }

    public String getTestCaseId() {
        return testCaseId;
    }

    public void setTestCaseId(String testCaseId) {
        this.testCaseId = testCaseId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getPriority() {
        return priority;
    }

    public int getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(int riskScore) {
        this.riskScore = riskScore;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getDuplicateStatus() {
        return duplicateStatus;
    }

    public void setDuplicateStatus(String duplicateStatus) {
        this.duplicateStatus = duplicateStatus;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSteps() {
        return steps;
    }

    public void setSteps(String steps) {
        this.steps = steps;
    }

    public String getExpectedResult() {
        return expectedResult;
    }

    public void setExpectedResult(String expectedResult) {
        this.expectedResult = expectedResult;
    }
}