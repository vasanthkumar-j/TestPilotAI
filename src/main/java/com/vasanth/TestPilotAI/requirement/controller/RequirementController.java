package com.vasanth.TestPilotAI.requirement.controller;

import com.vasanth.TestPilotAI.requirement.entity.Requirement;
import com.vasanth.TestPilotAI.requirement.service.RequirementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/requirements")
public class RequirementController {

    @Autowired
    private RequirementService requirementService;

    @PostMapping
    public Requirement saveRequirement(@RequestBody Requirement requirement) {
        return requirementService.saveRequirement(requirement);
    }

    @GetMapping
    public List<Requirement> getAllRequirements() {
        return requirementService.getAllRequirements();
    }

    @PutMapping("/{id}")
    public Requirement updateRequirement(@PathVariable Long id,
                                         @RequestBody Requirement requirement) {
        return requirementService.updateRequirement(id, requirement);
    }

    @DeleteMapping("/{id}")
    public String deleteRequirement(@PathVariable Long id) {
        requirementService.deleteRequirement(id);
        return "Requirement deleted successfully";
    }
}