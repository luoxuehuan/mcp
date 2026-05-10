package com.example.mcp.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;

class TimeServiceTest {

    @Test
    void getCurrentTime_shouldReturnFormattedTime() {
        TimeService service = new TimeService();
        String result = service.getCurrentTime();

        assertNotNull(result);
        assertTrue(result.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));
    }

    @Test
    void getCurrentDate_shouldReturnFormattedDate() {
        TimeService service = new TimeService();
        String result = service.getCurrentDate();

        assertNotNull(result);
        assertTrue(result.matches("\\d{4}-\\d{2}-\\d{2}"));
    }
}