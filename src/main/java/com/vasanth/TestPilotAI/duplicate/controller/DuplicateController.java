package com.vasanth.TestPilotAI.duplicate.controller;

import com.vasanth.TestPilotAI.duplicate.model.DuplicateResponse;
import com.vasanth.TestPilotAI.duplicate.service.DuplicateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/duplicate")
public class DuplicateController {

    @Autowired
    private DuplicateService duplicateService;

    @GetMapping("/check")
    public List<DuplicateResponse> checkDuplicates() {
        return duplicateService.checkDuplicates();
    }
}