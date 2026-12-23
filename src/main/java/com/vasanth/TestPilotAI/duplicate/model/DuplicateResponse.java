package com.vasanth.TestPilotAI.duplicate.model;

public class DuplicateResponse {

    private String testCaseId;
    private String title;
    private String duplicateStatus;

    public DuplicateResponse() {
    }

    public DuplicateResponse(String testCaseId, String title, String duplicateStatus) {
        this.testCaseId = testCaseId;
        this.title = title;
        this.duplicateStatus = duplicateStatus;
    }

    public String getTestCaseId() {
        return testCaseId;
    }

    public void setTestCaseId(String testCaseId) {
        this.testCaseId = testCaseId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDuplicateStatus() {
        return duplicateStatus;
    }

    public void setDuplicateStatus(String duplicateStatus) {
        this.duplicateStatus = duplicateStatus;
    }
}