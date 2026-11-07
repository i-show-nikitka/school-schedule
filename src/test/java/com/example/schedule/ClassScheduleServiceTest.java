package com.example.schedule;

import com.example.schedule.dto.ScheduleRow;
import com.example.schedule.repository.AppUserRepository;
import com.example.schedule.repository.LessonRepository;
import com.example.schedule.service.ClassScheduleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class ClassScheduleServiceTest {

    @Autowired
    private ClassScheduleService scheduleService;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private AppUserRepository appUserRepository;

    private Integer student1ClassId() {
        return appUserRepository.findByUsername("student1").orElseThrow()
                .getStudent().getSchoolClass().getId();
    }

    @Test
    void student1BelongsToClass5A() {
        String className = appUserRepository.findByUsername("student1").orElseThrow()
                .getStudent().getSchoolClass().getName();

        assertEquals("5А", className);
    }

    @Test
    void gridHasSixRowsAndFiveColumns() {
        List<ScheduleRow> rows = scheduleService.buildGrid(student1ClassId());

        assertEquals(6, rows.size());
        for (ScheduleRow row : rows) {
            assertEquals(5, row.getCells().size());
        }
    }

    @Test
    void gridContainsAllClassLessons() {
        Integer classId = student1ClassId();
        long lessonsInGrid = scheduleService.buildGrid(classId).stream()
                .flatMap(row -> row.getCells().stream())
                .filter(cell -> cell.getLesson() != null)
                .count();

        assertEquals(lessonRepository.findByClass(classId).size(), lessonsInGrid);
        assertTrue(lessonsInGrid > 0);
    }

    @Test
    void everyLessonCellHasSubjectTeacherAndRoom() {
        scheduleService.buildGrid(student1ClassId()).stream()
                .flatMap(row -> row.getCells().stream())
                .filter(cell -> cell.getLesson() != null)
                .forEach(cell -> {
                    assertNotNull(cell.getLesson().getSubject().getName());
                    assertNotNull(cell.getLesson().getTeacher().getFullName());
                    assertNotNull(cell.getLesson().getRoom().getNumber());
                });
    }

    @Test
    void classScheduleHasNoWindows() {
        scheduleService.buildGrid(student1ClassId()).stream()
                .flatMap(row -> row.getCells().stream())
                .forEach(cell -> assertFalse(cell.isWindow()));
    }
}