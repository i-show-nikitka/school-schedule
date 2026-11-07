package com.example.schedule;

import com.example.schedule.service.WindowCalculator;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WindowCalculatorTest {

    @Test
    void gapBetweenLessonsIsWindow() {
        assertEquals(Set.of(3, 4), WindowCalculator.findWindows(List.of(1, 2, 5)));
    }

    @Test
    void noGapsMeansNoWindows() {
        assertTrue(WindowCalculator.findWindows(List.of(1, 2, 3)).isEmpty());
    }

    @Test
    void noLessonsMeansNoWindows() {
        assertTrue(WindowCalculator.findWindows(List.of()).isEmpty());
    }

    @Test
    void singleLessonMeansNoWindows() {
        assertTrue(WindowCalculator.findWindows(List.of(4)).isEmpty());
    }

    @Test
    void severalSeparateWindows() {
        assertEquals(Set.of(3, 5), WindowCalculator.findWindows(List.of(2, 4, 6)));
    }
}