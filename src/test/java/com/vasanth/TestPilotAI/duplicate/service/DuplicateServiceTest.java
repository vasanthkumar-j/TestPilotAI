package com.vasanth.TestPilotAI.duplicate.service;

import com.vasanth.TestPilotAI.duplicate.model.DuplicateResponse;
import com.vasanth.TestPilotAI.testcase.entity.TestCase;
import com.vasanth.TestPilotAI.testcase.repository.TestCaseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.groups.Tuple.tuple;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DuplicateServiceTest {

    @Mock
    private TestCaseRepository testCaseRepository;

    @InjectMocks
    private DuplicateService duplicateService;

    @Test
    void checkDuplicates_detectsNormalizedTitleDuplicates() {
        TestCase tc1 = new TestCase();
        tc1.setTestCaseId("TC001");
        tc1.setTitle("Valid Login");

        TestCase tc2 = new TestCase();
        tc2.setTestCaseId("TC002");
        tc2.setTitle("Invalid Password");

        TestCase tc3 = new TestCase();
        tc3.setTestCaseId("TC003");
        tc3.setTitle("  valid   login ");

        when(testCaseRepository.findAll()).thenReturn(List.of(tc1, tc2, tc3));

        List<DuplicateResponse> results = duplicateService.checkDuplicates();

        assertThat(results)
                .extracting(DuplicateResponse::getTestCaseId, DuplicateResponse::getDuplicateStatus)
                .containsExactly(
                        tuple("TC001", "Unique"),
                        tuple("TC002", "Unique"),
                        tuple("TC003", "Duplicate")
                );
    }

    @Test
    void checkDuplicates_returnsEmptyListWhenNoTestCasesExist() {
        when(testCaseRepository.findAll()).thenReturn(List.of());

        assertThat(duplicateService.checkDuplicates()).isEmpty();
    }
}
