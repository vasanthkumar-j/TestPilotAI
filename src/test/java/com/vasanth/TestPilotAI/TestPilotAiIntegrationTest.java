package com.vasanth.TestPilotAI;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vasanth.TestPilotAI.requirement.repository.RequirementRepository;
import com.vasanth.TestPilotAI.testcase.entity.TestCase;
import com.vasanth.TestPilotAI.testcase.repository.TestCaseRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TestPilotAiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RequirementRepository requirementRepository;

    @Autowired
    private TestCaseRepository testCaseRepository;

    @Test
    void homePage_rendersIndexTemplate() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));
    }

    @Test
    void generateAiTestCases_persistsEntitiesAndUpdatesDashboardMetrics() throws Exception {
        mockMvc.perform(post("/ai/generate")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("User should login using email and password"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].testCaseId").value("TC001"));

        assertThat(requirementRepository.count()).isEqualTo(1);
        assertThat(testCaseRepository.count()).isEqualTo(4);

        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRequirements").value(1))
                .andExpect(jsonPath("$.totalTestCases").value(4))
                .andExpect(jsonPath("$.highRiskTestCases").value(2))
                .andExpect(jsonPath("$.duplicateTestCases").value(1))
                .andExpect(jsonPath("$.coveragePercentage").value(50.0));
    }

    @Test
    void testCaseCrudLifecycle_persistsAndUpdatesExecutionStatus() throws Exception {
        TestCase testCase = new TestCase();
        testCase.setTestCaseId("TC100");
        testCase.setTitle("Checkout Payment");
        testCase.setSteps("1. Add item\n2. Pay");
        testCase.setExpectedResult("Payment succeeds");
        testCase.setStatus("Pending");
        testCase.setPriority("High");
        testCase.setRiskScore(90);
        testCase.setDuplicateStatus("Unique");

        MvcResult createResult = mockMvc.perform(post("/testcases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testCase)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Pending"))
                .andReturn();

        TestCase created = objectMapper.readValue(
                createResult.getResponse().getContentAsString(),
                TestCase.class
        );
        assertThat(created.getId()).isNotNull();

        created.setStatus("Passed");
        created.setActualResult("Payment succeeded");

        mockMvc.perform(put("/testcases/{id}", created.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(created)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Passed"))
                .andExpect(jsonPath("$.actualResult").value("Payment succeeded"));

        mockMvc.perform(get("/testcases"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].testCaseId").value("TC100"))
                .andExpect(jsonPath("$[0].status").value("Passed"));

        mockMvc.perform(delete("/testcases/{id}", created.getId()))
                .andExpect(status().isOk());

        assertThat(testCaseRepository.findById(created.getId())).isEmpty();
    }
}
