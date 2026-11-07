package com.example.schedule;

import com.example.schedule.service.BellService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class BellServiceTest {

    @Autowired
    private BellService bellService;

    @Test
    void timesForBothShiftsAreLoaded() {
        Map<String, String> times = bellService.loadTimes();

        assertEquals(12, times.size());
    }

    @Test
    void firstLessonOfFirstShiftStartsAtHalfPastEight() {
        Map<String, String> times = bellService.loadTimes();

        assertEquals("08:30–09:15", times.get(BellService.key(1, 1)));
    }
}