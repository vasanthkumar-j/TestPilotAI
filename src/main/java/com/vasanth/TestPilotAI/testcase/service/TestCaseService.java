package com.vasanth.TestPilotAI.testcase.service;

import com.vasanth.TestPilotAI.testcase.entity.TestCase;
import com.vasanth.TestPilotAI.testcase.repository.TestCaseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TestCaseService {

    @Autowired
    private TestCaseRepository testCaseRepository;

    public TestCase saveTestCase(TestCase testCase) {
        return testCaseRepository.save(testCase);
    }

    public List<TestCase> getAllTestCases() {
        return testCaseRepository.findAll();
    }

    public TestCase updateTestCase(Long id, TestCase testCase) {
        TestCase existing = testCaseRepository.findById(id).orElse(null);

        if (existing != null) {
            existing.setTestCaseId(testCase.getTestCaseId());
            existing.setTitle(testCase.getTitle());
            existing.setSteps(testCase.getSteps());
            existing.setExpectedResult(testCase.getExpectedResult());
            existing.setActualResult(testCase.getActualResult());
            existing.setStatus(testCase.getStatus());
            existing.setRequirementId(testCase.getRequirementId());

            return testCaseRepository.save(existing);
        }

        return null;
    }

    public void deleteTestCase(Long id) {
        testCaseRepository.deleteById(id);
    }
}