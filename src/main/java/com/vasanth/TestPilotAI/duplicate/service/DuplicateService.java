package com.vasanth.TestPilotAI.duplicate.service;

import com.vasanth.TestPilotAI.duplicate.model.DuplicateResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DuplicateService {

    public List<DuplicateResponse> checkDuplicates() {

        List<DuplicateResponse> duplicateList = new ArrayList<>();

        duplicateList.add(new DuplicateResponse(
                "TC001",
                "Valid Login",
                "Unique"
        ));

        duplicateList.add(new DuplicateResponse(
                "TC002",
                "Invalid Password",
                "Unique"
        ));

        duplicateList.add(new DuplicateResponse(
                "TC003",
                "Empty Fields",
                "Duplicate"
        ));

        duplicateList.add(new DuplicateResponse(
                "TC004",
                "Minimum Password Length",
                "Unique"
        ));

        return duplicateList;
    }
}