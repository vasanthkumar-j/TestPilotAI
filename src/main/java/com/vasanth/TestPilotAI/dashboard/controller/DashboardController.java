package com.vasanth.TestPilotAI.dashboard.controller;

import com.vasanth.TestPilotAI.dashboard.model.DashboardResponse;
import com.vasanth.TestPilotAI.dashboard.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/dashboard")
    public DashboardResponse getDashboard() {
        return dashboardService.getDashboardData();
    }
}