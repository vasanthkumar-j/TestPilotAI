package com.vasanth.TestPilotAI.ai.controller;

import com.vasanth.TestPilotAI.ai.model.AiResponse;
import com.vasanth.TestPilotAI.ai.service.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.vasanth.TestPilotAI.requirement.entity.Requirement;
import com.vasanth.TestPilotAI.requirement.service.RequirementService;
import com.vasanth.TestPilotAI.testcase.entity.TestCase;
import com.vasanth.TestPilotAI.testcase.repository.TestCaseRepository;

@RestController
@RequestMapping("/ai")
public class AiController {

    @Autowired
    private AiService aiService;

    @Autowired
    private RequirementService requirementService;

    @Autowired
    private TestCaseRepository testCaseRepository;

    @PostMapping("/generate")
    public List<AiResponse> generateTestCases(@RequestBody String requirement) {

        Requirement req = new Requirement();
        req.setTitle("AI Generated Requirement");
        req.setDescription(requirement);
        req.setPriority("High");
        req.setStatus("New");
        requirementService.saveRequirement(req);

        List<AiResponse> responses = aiService.generateTestCases(requirement);

        for (AiResponse ai : responses) {

            TestCase testCase = new TestCase();

            testCase.setTestCaseId(ai.getTestCaseId());
            testCase.setTitle(ai.getTitle());
            testCase.setSteps(ai.getSteps());
            testCase.setExpectedResult(ai.getExpectedResult());
            testCase.setPriority(ai.getPriority());
            testCase.setRiskScore(ai.getRiskScore());
            testCase.setDuplicateStatus(ai.getDuplicateStatus());
            testCase.setStatus("Pending");
            System.out.println("Risk Score = " + ai.getRiskScore());
            System.out.println("Priority = " + ai.getPriority());
            System.out.println("Duplicate = " + ai.getDuplicateStatus());

            testCaseRepository.save(testCase);
        }

        return responses;
    }
}