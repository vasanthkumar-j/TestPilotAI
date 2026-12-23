package com.vasanth.TestPilotAI.risk.controller;

import com.vasanth.TestPilotAI.risk.model.RiskResponse;
import com.vasanth.TestPilotAI.risk.service.RiskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/risk")
public class RiskController {

    @Autowired
    private RiskService riskService;

    @GetMapping("/calculate")
    public List<RiskResponse> calculateRisk() {
        return riskService.calculateRisk();
    }
}