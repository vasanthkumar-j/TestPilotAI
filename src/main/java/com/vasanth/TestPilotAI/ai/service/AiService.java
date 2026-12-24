package com.vasanth.TestPilotAI.ai.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vasanth.TestPilotAI.ai.model.AiResponse;
import com.vasanth.TestPilotAI.testcase.entity.TestCase;
import com.vasanth.TestPilotAI.testcase.repository.TestCaseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class AiService {

    private static final Logger log = LoggerFactory.getLogger(AiService.class);

    private final GeminiClient geminiClient;
    private final TestCaseRepository testCaseRepository;
    private final ObjectMapper objectMapper;

    public AiService(GeminiClient geminiClient,
                     TestCaseRepository testCaseRepository,
                     ObjectMapper objectMapper) {
        this.geminiClient = geminiClient;
        this.testCaseRepository = testCaseRepository;
        this.objectMapper = objectMapper;
    }

    public List<AiResponse> generateTestCases(String requirement) {
        List<AiResponse> generated;

        if (!geminiClient.isConfigured()) {
            log.warn("Gemini API failed, using fallback: GEMINI_API_KEY is not configured");
            generated = buildFallbackTestCases();
        } else {
            try {
                String raw = geminiClient.generateContent(buildPrompt(requirement));
                generated = parseGeminiJson(raw);
                if (generated.isEmpty()) {
                    log.warn("Gemini API failed, using fallback: empty test case list returned");
                    generated = buildFallbackTestCases();
                } else {
                    log.info("Gemini API call succeeded ({} test cases generated)", generated.size());
                }
            } catch (Exception ex) {
                log.error("Gemini API failed, using fallback: {}", shortReason(ex));
                generated = buildFallbackTestCases();
            }
        }

        return enrichWithRiskAndDuplicateChecks(generated);
    }

    private List<AiResponse> enrichWithRiskAndDuplicateChecks(List<AiResponse> items) {
        Set<String> seenTitles = new HashSet<>();
        for (TestCase existing : testCaseRepository.findAll()) {
            if (existing.getTitle() != null && !existing.getTitle().isBlank()) {
                seenTitles.add(normalizeTitle(existing.getTitle()));
            }
        }

        for (int i = 0; i < items.size(); i++) {
            AiResponse item = items.get(i);
            if (item.getTestCaseId() == null || item.getTestCaseId().isBlank()) {
                item.setTestCaseId(String.format("TC%03d", i + 1));
            }
            int clampedScore = Math.max(0, Math.min(100, item.getRiskScore()));
            item.setRiskScore(clampedScore);
            item.setPriority(derivePriority(clampedScore));

            String normalized = normalizeTitle(item.getTitle());
            if (!normalized.isEmpty() && !seenTitles.add(normalized)) {
                item.setDuplicateStatus("Duplicate");
            } else if (item.getDuplicateStatus() == null || item.getDuplicateStatus().isBlank()) {
                item.setDuplicateStatus("Unique");
            }
        }

        return items;
    }

    private String buildPrompt(String requirement) {
        return """
                You are a senior QA engineer. Generate 4 to 6 software test cases for the requirement below.
                Return ONLY a valid JSON array (no markdown fences, no commentary). Each object must have:
                - "testCaseId" (string, e.g. "TC001")
                - "type" (one of "Positive", "Negative", "Validation", "Boundary")
                - "priority" (one of "High", "Medium", "Low")
                - "riskScore" (integer 0 to 100)
                - "duplicateStatus" ("Unique")
                - "title" (short string)
                - "steps" (numbered steps separated by newlines)
                - "expectedResult" (string)

                Requirement:
                """ + requirement;
    }

    private List<AiResponse> parseGeminiJson(String raw) throws Exception {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        String cleaned = raw.trim();
        int firstBracket = cleaned.indexOf('[');
        int lastBracket = cleaned.lastIndexOf(']');
        if (firstBracket >= 0 && lastBracket > firstBracket) {
            cleaned = cleaned.substring(firstBracket, lastBracket + 1).trim();
        }
        return objectMapper.readValue(cleaned, new TypeReference<List<AiResponse>>() {});
    }

    private String shortReason(Exception ex) {
        if (ex instanceof org.springframework.web.client.RestClientResponseException httpEx) {
            return "HTTP " + httpEx.getStatusCode().value() + " " + httpEx.getStatusText();
        }
        String msg = ex.getMessage();
        if (msg == null || msg.isBlank()) {
            return ex.getClass().getSimpleName();
        }
        String sanitized = msg.replaceAll("[\\r\\n]+", " ").trim();
        if (sanitized.length() > 120) {
            sanitized = sanitized.substring(0, 120) + "...";
        }
        return ex.getClass().getSimpleName() + ": " + sanitized;
    }

    private List<AiResponse> buildFallbackTestCases() {
        List<AiResponse> testCases = new ArrayList<>();

        testCases.add(new AiResponse(
                "TC001",
                "Positive",
                "High",
                95,
                "Unique",
                "Valid Login",
                "1. Open Application\n2. Enter valid email and password\n3. Click Login",
                "User should login successfully"
        ));

        testCases.add(new AiResponse(
                "TC002",
                "Negative",
                "High",
                90,
                "Unique",
                "Invalid Password",
                "1. Open Application\n2. Enter valid email and wrong password\n3. Click Login",
                "System should display 'Invalid Credentials'"
        ));

        testCases.add(new AiResponse(
                "TC003",
                "Validation",
                "Medium",
                70,
                "Duplicate",
                "Empty Fields",
                "1. Leave email and password empty\n2. Click Login",
                "Validation message should be displayed"
        ));

        testCases.add(new AiResponse(
                "TC004",
                "Boundary",
                "Low",
                50,
                "Unique",
                "Minimum Password Length",
                "1. Enter minimum allowed password length\n2. Click Login",
                "System should validate according to password policy"
        ));

        return testCases;
    }

    static String derivePriority(int riskScore) {
        if (riskScore >= 80) {
            return "High";
        }
        if (riskScore >= 50) {
            return "Medium";
        }
        return "Low";
    }

    static String normalizeTitle(String title) {
        if (title == null) {
            return "";
        }
        return title.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }
}
