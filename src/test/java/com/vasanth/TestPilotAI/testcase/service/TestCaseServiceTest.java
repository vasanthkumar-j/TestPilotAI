package com.vasanth.TestPilotAI.testcase.service;

import com.vasanth.TestPilotAI.testcase.entity.TestCase;
import com.vasanth.TestPilotAI.testcase.repository.TestCaseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TestCaseServiceTest {

    @Mock
    private TestCaseRepository testCaseRepository;

    @InjectMocks
    private TestCaseService testCaseService;

    @Test
    void saveTestCase_persistsAndReturnsEntity() {
        TestCase input = new TestCase();
        input.setTestCaseId("TC001");
        input.setTitle("Valid Login");
        input.setStatus("Pending");

        when(testCaseRepository.save(input)).thenReturn(input);

        TestCase saved = testCaseService.saveTestCase(input);

        assertThat(saved).isSameAs(input);
        verify(testCaseRepository).save(input);
    }

    @Test
    void getAllTestCases_returnsAllRecords() {
        TestCase tc1 = new TestCase();
        tc1.setTestCaseId("TC001");
        TestCase tc2 = new TestCase();
        tc2.setTestCaseId("TC002");

        when(testCaseRepository.findAll()).thenReturn(List.of(tc1, tc2));

        List<TestCase> results = testCaseService.getAllTestCases();

        assertThat(results).containsExactly(tc1, tc2);
    }

    @Test
    void updateTestCase_updatesExecutionStatusAndFieldsWhenFound() {
        TestCase existing = new TestCase();
        existing.setId(1L);
        existing.setTestCaseId("TC001");
        existing.setTitle("Valid Login");
        existing.setStatus("Pending");

        TestCase updates = new TestCase();
        updates.setTestCaseId("TC001");
        updates.setTitle("Valid Login - Updated");
        updates.setSteps("1. Open app\n2. Login");
        updates.setExpectedResult("Redirect to dashboard");
        updates.setActualResult("Redirected to dashboard");
        updates.setStatus("Passed");
        updates.setRequirementId(10L);

        when(testCaseRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(testCaseRepository.save(existing)).thenReturn(existing);

        TestCase result = testCaseService.updateTestCase(1L, updates);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Valid Login - Updated");
        assertThat(result.getSteps()).isEqualTo("1. Open app\n2. Login");
        assertThat(result.getExpectedResult()).isEqualTo("Redirect to dashboard");
        assertThat(result.getActualResult()).isEqualTo("Redirected to dashboard");
        assertThat(result.getStatus()).isEqualTo("Passed");
        assertThat(result.getRequirementId()).isEqualTo(10L);
        verify(testCaseRepository).save(existing);
    }

    @Test
    void updateTestCase_returnsNullWhenNotFound() {
        TestCase updates = new TestCase();
        updates.setStatus("Failed");

        when(testCaseRepository.findById(99L)).thenReturn(Optional.empty());

        TestCase result = testCaseService.updateTestCase(99L, updates);

        assertThat(result).isNull();
        verify(testCaseRepository, never()).save(any());
    }

    @Test
    void deleteTestCase_deletesById() {
        testCaseService.deleteTestCase(5L);

        verify(testCaseRepository).deleteById(5L);
    }
}
