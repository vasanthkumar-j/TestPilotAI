package com.vasanth.TestPilotAI.requirement.service;

import com.vasanth.TestPilotAI.requirement.entity.Requirement;
import com.vasanth.TestPilotAI.requirement.repository.RequirementRepository;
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
class RequirementServiceTest {

    @Mock
    private RequirementRepository requirementRepository;

    @InjectMocks
    private RequirementService requirementService;

    @Test
    void saveRequirement_persistsAndReturnsEntity() {
        Requirement req = new Requirement(null, "Login", "User logs in", "High", "New");
        when(requirementRepository.save(req)).thenReturn(req);

        assertThat(requirementService.saveRequirement(req)).isSameAs(req);
        verify(requirementRepository).save(req);
    }

    @Test
    void getAllRequirements_returnsAllRecords() {
        Requirement req = new Requirement(1L, "Login", "User logs in", "High", "New");
        when(requirementRepository.findAll()).thenReturn(List.of(req));

        assertThat(requirementService.getAllRequirements()).containsExactly(req);
    }

    @Test
    void updateRequirement_updatesFieldsWhenFound() {
        Requirement existing = new Requirement(1L, "Old", "Old desc", "Low", "New");
        Requirement updates = new Requirement(null, "New", "New desc", "High", "Reviewed");

        when(requirementRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(requirementRepository.save(existing)).thenReturn(existing);

        Requirement result = requirementService.updateRequirement(1L, updates);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("New");
        assertThat(result.getDescription()).isEqualTo("New desc");
        assertThat(result.getPriority()).isEqualTo("High");
        assertThat(result.getStatus()).isEqualTo("Reviewed");
    }

    @Test
    void updateRequirement_returnsNullWhenNotFound() {
        when(requirementRepository.findById(42L)).thenReturn(Optional.empty());

        Requirement result = requirementService.updateRequirement(42L, new Requirement());

        assertThat(result).isNull();
        verify(requirementRepository, never()).save(any());
    }

    @Test
    void deleteRequirement_deletesById() {
        requirementService.deleteRequirement(7L);

        verify(requirementRepository).deleteById(7L);
    }
}
