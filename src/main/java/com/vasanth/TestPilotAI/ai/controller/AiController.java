package com.vasanth.TestPilotAI.ai.controller;

import com.vasanth.TestPilotAI.ai.model.AiResponse;
import com.vasanth.TestPilotAI.ai.service.AiService;
import com.vasanth.TestPilotAI.requirement.entity.Requirement;
import com.vasanth.TestPilotAI.requirement.service.RequirementService;
import com.vasanth.TestPilotAI.testcase.entity.TestCase;
import com.vasanth.TestPilotAI.testcase.repository.TestCaseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/ai")
public class AiController {

    private static final Logger log = LoggerFactory.getLogger(AiController.class);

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
        Requirement savedReq = requirementService.saveRequirement(req);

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
            if (savedReq != null) {
                testCase.setRequirementId(savedReq.getId());
            }

            log.info("Saving generated testCaseId={} priority={} riskScore={} duplicateStatus={}",
                    ai.getTestCaseId(), ai.getPriority(), ai.getRiskScore(), ai.getDuplicateStatus());

            testCaseRepository.save(testCase);
        }

        return responses;
    }
}
