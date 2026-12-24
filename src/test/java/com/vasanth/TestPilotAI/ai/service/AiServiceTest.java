package com.vasanth.TestPilotAI.ai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vasanth.TestPilotAI.ai.model.AiResponse;
import com.vasanth.TestPilotAI.testcase.entity.TestCase;
import com.vasanth.TestPilotAI.testcase.repository.TestCaseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiServiceTest {

    @Mock
    private GeminiClient geminiClient;

    @Mock
    private TestCaseRepository testCaseRepository;

    private AiService aiService;

    @BeforeEach
    void setUp() {
        aiService = new AiService(geminiClient, testCaseRepository, new ObjectMapper());
    }

    @Test
    void generateTestCases_usesGeminiResponseAndDetectsDuplicatesAndPriorities() {
        when(geminiClient.isConfigured()).thenReturn(true);
        when(geminiClient.generateContent(anyString())).thenReturn("""
                ```json
                [
                  {
                    "testCaseId": "TC010",
                    "type": "Positive",
                    "priority": "Low",
                    "riskScore": 92,
                    "duplicateStatus": "Unique",
                    "title": "Valid Checkout",
                    "steps": "1. Add item\\n2. Checkout",
                    "expectedResult": "Order placed"
                  },
                  {
                    "testCaseId": "",
                    "type": "Negative",
                    "priority": "High",
                    "riskScore": 40,
                    "duplicateStatus": "Unique",
                    "title": "  valid   login ",
                    "steps": "1. Submit form",
                    "expectedResult": "Rejected"
                  }
                ]
                ```
                """);

        TestCase existing = new TestCase();
        existing.setTitle("Valid Login");
        when(testCaseRepository.findAll()).thenReturn(List.of(existing));

        List<AiResponse> results = aiService.generateTestCases("User checkout flow");

        assertThat(results).hasSize(2);
        assertThat(results.get(0).getTestCaseId()).isEqualTo("TC010");
        assertThat(results.get(0).getPriority()).isEqualTo("High"); // derived from riskScore 92
        assertThat(results.get(0).getDuplicateStatus()).isEqualTo("Unique");

        assertThat(results.get(1).getTestCaseId()).isEqualTo("TC002"); // auto-assigned when blank
        assertThat(results.get(1).getPriority()).isEqualTo("Low"); // derived from riskScore 40
        assertThat(results.get(1).getDuplicateStatus()).isEqualTo("Duplicate"); // matches "Valid Login"
    }

    @Test
    void generateTestCases_fallsBackWhenGeminiKeyNotConfigured() {
        when(geminiClient.isConfigured()).thenReturn(false);
        when(testCaseRepository.findAll()).thenReturn(List.of());

        List<AiResponse> results = aiService.generateTestCases("Login requirement");

        assertThat(results).hasSize(4);
        assertThat(results)
                .extracting(AiResponse::getTestCaseId)
                .containsExactly("TC001", "TC002", "TC003", "TC004");
        verify(geminiClient, never()).generateContent(anyString());
    }

    @Test
    void generateTestCases_fallsBackWhenGeminiThrowsException() {
        when(geminiClient.isConfigured()).thenReturn(true);
        when(geminiClient.generateContent(anyString())).thenThrow(new RuntimeException("Upstream timeout"));
        when(testCaseRepository.findAll()).thenReturn(List.of());

        List<AiResponse> results = aiService.generateTestCases("Login requirement");

        assertThat(results).hasSize(4);
        assertThat(results.get(2).getDuplicateStatus()).isEqualTo("Duplicate");
    }

    @Test
    void generateTestCases_extractsJsonArrayWhenSurroundedByProse() {
        when(geminiClient.isConfigured()).thenReturn(true);
        when(geminiClient.generateContent(anyString())).thenReturn("""
                Here are your generated test cases:
                ```json
                [
                  {
                    "testCaseId": "TC001",
                    "type": "Positive",
                    "priority": "High",
                    "riskScore": 88,
                    "duplicateStatus": "Unique",
                    "title": "Password Reset via OTP",
                    "steps": "1. Request OTP\\n2. Enter valid OTP",
                    "expectedResult": "Password reset succeeds"
                  }
                ]
                ```
                Let me know if you need more.
                """);
        when(testCaseRepository.findAll()).thenReturn(List.of());

        List<AiResponse> results = aiService.generateTestCases("Password reset via email OTP");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getTitle()).isEqualTo("Password Reset via OTP");
        assertThat(results.get(0).getPriority()).isEqualTo("High");
        assertThat(results.get(0).getDuplicateStatus()).isEqualTo("Unique");
    }

    @Test
    void generateTestCases_fallsBackOnHttpErrorFromGemini() {
        when(geminiClient.isConfigured()).thenReturn(true);
        when(geminiClient.generateContent(anyString())).thenThrow(
                org.springframework.web.client.HttpClientErrorException.create(
                        org.springframework.http.HttpStatus.NOT_FOUND,
                        "Not Found",
                        org.springframework.http.HttpHeaders.EMPTY,
                        new byte[0],
                        null
                )
        );
        when(testCaseRepository.findAll()).thenReturn(List.of());

        List<AiResponse> results = aiService.generateTestCases("Password reset");

        assertThat(results).hasSize(4);
        assertThat(results.get(0).getTitle()).isEqualTo("Valid Login");
    }
}
