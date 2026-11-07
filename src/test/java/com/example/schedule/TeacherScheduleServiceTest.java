package com.example.schedule;

import com.example.schedule.dto.ScheduleCell;
import com.example.schedule.dto.ScheduleRow;
import com.example.schedule.repository.AppUserRepository;
import com.example.schedule.repository.LessonRepository;
import com.example.schedule.service.TeacherScheduleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.assertNull;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class TeacherScheduleServiceTest {

    @Autowired
    private TeacherScheduleService scheduleService;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private AppUserRepository appUserRepository;

    private Integer ivanovaId() {
        return appUserRepository.findByUsername("ivanova").orElseThrow().getTeacher().getId();
    }

    @Test
    void gridHasSixRowsAndFiveColumns() {
        List<ScheduleRow> rows = scheduleService.buildGrid(ivanovaId());

        assertEquals(6, rows.size());
        for (ScheduleRow row : rows) {
            assertEquals(5, row.getCells().size());
        }
    }

    @Test
    void gridContainsAllTeacherLessons() {
        Integer teacherId = ivanovaId();
        long lessonsInGrid = scheduleService.buildGrid(teacherId).stream()
                .flatMap(row -> row.getCells().stream())
                .filter(cell -> cell.getLesson() != null)
                .count();

        assertEquals(lessonRepository.findByTeacher(teacherId).size(), lessonsInGrid);
        assertTrue(lessonsInGrid > 0);
    }

    @Test
    void everyLessonCellHasClassAndRoom() {
        scheduleService.buildGrid(ivanovaId()).stream()
                .flatMap(row -> row.getCells().stream())
                .filter(cell -> cell.getLesson() != null)
                .forEach(cell -> {
                    assertNotNull(cell.getLesson().getSchoolClass().getName());
                    assertNotNull(cell.getLesson().getRoom().getNumber());
                });
    }

    @Test
    void ivanovaHasWindowOnTuesdayThirdLesson() {
        List<ScheduleRow> rows = scheduleService.buildGrid(ivanovaId());

        ScheduleCell cell = rows.get(2).getCells().get(1); // 3-й урок, вторник

        assertNull(cell.getLesson());
        assertTrue(cell.isWindow());
    }

    @Test
    void lessonCellIsNeverWindow() {
        scheduleService.buildGrid(ivanovaId()).stream()
                .flatMap(row -> row.getCells().stream())
                .filter(cell -> cell.getLesson() != null)
                .forEach(cell -> assertFalse(cell.isWindow()));
    }
}