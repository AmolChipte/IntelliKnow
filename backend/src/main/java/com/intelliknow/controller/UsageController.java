package com.intelliknow.controller;

import com.intelliknow.dto.UsageResponse;
import com.intelliknow.service.UsageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/usage")
public class UsageController {

    private final UsageService usageService;

    // Spring gives the UsageService object here
    public UsageController(UsageService usageService) {
        this.usageService = usageService;
    }

    // Gets the total tokens used by Gemini and Ollama
    @GetMapping
    public List<UsageResponse> getTotals() {
        return usageService.getTotals();
    }
}
