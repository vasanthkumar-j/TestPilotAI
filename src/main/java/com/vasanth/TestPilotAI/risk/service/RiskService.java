package com.vasanth.TestPilotAI.risk.service;

import com.vasanth.TestPilotAI.risk.model.RiskResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RiskService {

    public List<RiskResponse> calculateRisk() {

        List<RiskResponse> riskList = new ArrayList<>();

        riskList.add(new RiskResponse("TC001", 95, "High"));
        riskList.add(new RiskResponse("TC002", 90, "High"));
        riskList.add(new RiskResponse("TC003", 70, "Medium"));
        riskList.add(new RiskResponse("TC004", 50, "Low"));

        return riskList;
    }
}