package com.vasanth.TestPilotAI.duplicate.service;

import com.vasanth.TestPilotAI.duplicate.model.DuplicateResponse;
import com.vasanth.TestPilotAI.testcase.entity.TestCase;
import com.vasanth.TestPilotAI.testcase.repository.TestCaseRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class DuplicateService {

    private final TestCaseRepository testCaseRepository;

    public DuplicateService(TestCaseRepository testCaseRepository) {
        this.testCaseRepository = testCaseRepository;
    }

    public List<DuplicateResponse> checkDuplicates() {
        List<DuplicateResponse> duplicateList = new ArrayList<>();
        Set<String> seenTitles = new HashSet<>();

        for (TestCase tc : testCaseRepository.findAll()) {
            String normalized = normalizeTitle(tc.getTitle());
            boolean isDuplicate = !normalized.isEmpty() && !seenTitles.add(normalized);
            String status = isDuplicate ? "Duplicate" : "Unique";
            duplicateList.add(new DuplicateResponse(tc.getTestCaseId(), tc.getTitle(), status));
        }

        return duplicateList;
    }

    private String normalizeTitle(String title) {
        if (title == null) {
            return "";
        }
        return title.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }
}
