package com.vasanth.TestPilotAI.requirement.service;

import com.vasanth.TestPilotAI.requirement.entity.Requirement;
import com.vasanth.TestPilotAI.requirement.repository.RequirementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RequirementService {

    @Autowired
    private RequirementRepository requirementRepository;

    public Requirement saveRequirement(Requirement requirement) {
        return requirementRepository.save(requirement);
    }

    public List<Requirement> getAllRequirements() {
        return requirementRepository.findAll();
    }
    public Requirement updateRequirement(Long id, Requirement requirement) {

        Requirement existing = requirementRepository.findById(id).orElse(null);

        if (existing != null) {
            existing.setTitle(requirement.getTitle());
            existing.setDescription(requirement.getDescription());
            existing.setPriority(requirement.getPriority());
            existing.setStatus(requirement.getStatus());

            return requirementRepository.save(existing);
        }

        return null;
    }

    public void deleteRequirement(Long id) {
        requirementRepository.deleteById(id);
    }
}