package com.vasanth.TestPilotAI.coverage.controller;

import com.vasanth.TestPilotAI.coverage.model.CoverageResponse;
import com.vasanth.TestPilotAI.coverage.service.CoverageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CoverageController {

    @Autowired
    private CoverageService coverageService;

    @GetMapping("/coverage")
    public CoverageResponse getCoverage() {
        return coverageService.calculateCoverage();
    }
}