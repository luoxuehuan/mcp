package com.example.mcp.controller;

import com.example.mcp.service.TimeService;
import org.springframework.stereotype.Component;

@Component
public class TimeController {

    private final TimeService timeService;

    public TimeController(TimeService timeService) {
        this.timeService = timeService;
    }

    public String getCurrentTime() {
        return timeService.getCurrentTime();
    }

    public String getCurrentDate() {
        return timeService.getCurrentDate();
    }
}