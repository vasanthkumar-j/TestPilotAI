package com.vasanth.TestPilotAI.duplicate.service;

import com.vasanth.TestPilotAI.duplicate.model.DuplicateResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DuplicateServiceTest {

    private DuplicateService duplicateService;

    @BeforeEach
    void setUp() {
        duplicateService = new DuplicateService();
    }

    @Test
    void checkDuplicates_returnsUniqueAndDuplicateStatuses() {
        List<DuplicateResponse> results = duplicateService.checkDuplicates();

        assertThat(results).hasSize(4);
        assertThat(results)
                .extracting(DuplicateResponse::getTestCaseId, DuplicateResponse::getDuplicateStatus)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("TC001", "Unique"),
                        org.assertj.core.groups.Tuple.tuple("TC002", "Unique"),
                        org.assertj.core.groups.Tuple.tuple("TC003", "Duplicate"),
                        org.assertj.core.groups.Tuple.tuple("TC004", "Unique")
                );
    }

    @Test
    void checkDuplicates_containsNonBlankTitlesForAllEntries() {
        List<DuplicateResponse> results = duplicateService.checkDuplicates();

        assertThat(results)
                .allSatisfy(item -> assertThat(item.getTitle()).isNotBlank());
    }
}
