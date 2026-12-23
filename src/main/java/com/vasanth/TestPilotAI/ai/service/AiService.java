package com.vasanth.TestPilotAI.ai.service;

import com.vasanth.TestPilotAI.ai.model.AiResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AiService {

    public List<AiResponse> generateTestCases(String requirement) {

        List<AiResponse> testCases = new ArrayList<>();

        // Positive Test Case
        testCases.add(new AiResponse(
                "TC001",
                "Positive",
                "High",
                95,
                "Unique",
                "Valid Login",
                "1. Open Application\n2. Enter valid email and password\n3. Click Login",
                "User should login successfully"
        ));

        // Negative Test Case
        testCases.add(new AiResponse(
                "TC002",
                "Negative",
                "High",
                90,
                "Unique",
                "Invalid Password",
                "1. Open Application\n2. Enter valid email and wrong password\n3. Click Login",
                "System should display 'Invalid Credentials'"
        ));

        // Duplicate Test Case
        testCases.add(new AiResponse(
                "TC003",
                "Validation",
                "Medium",
                70,
                "Duplicate",
                "Empty Fields",
                "1. Leave email and password empty\n2. Click Login",
                "Validation message should be displayed"
        ));

        // Boundary Test Case
        testCases.add(new AiResponse(
                "TC004",
                "Boundary",
                "Low",
                50,
                "Unique",
                "Minimum Password Length",
                "1. Enter minimum allowed password length\n2. Click Login",
                "System should validate according to password policy"
        ));

        return testCases;
    }
}