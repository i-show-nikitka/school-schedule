package com.example.schedule;

import com.example.schedule.dto.ScheduleRow;
import com.example.schedule.repository.AppUserRepository;
import com.example.schedule.service.ClassScheduleService;
import com.example.schedule.service.TeacherScheduleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class LessonTimeTest {

    private static final String TIME_PATTERN = "\\d{2}:\\d{2}–\\d{2}:\\d{2}";

    @Autowired
    private TeacherScheduleService teacherScheduleService;

    @Autowired
    private ClassScheduleService classScheduleService;

    @Autowired
    private AppUserRepository appUserRepository;

    @Test
    void everyTeacherLessonHasTime() {
        Integer teacherId = appUserRepository.findByUsername("ivanova").orElseThrow()
                .getTeacher().getId();

        teacherScheduleService.buildGrid(teacherId).stream()
                .flatMap(row -> row.getCells().stream())
                .filter(cell -> cell.getLesson() != null)
                .forEach(cell -> {
                    assertNotNull(cell.getTime());
                    assertTrue(cell.getTime().matches(TIME_PATTERN));
                });
    }

    @Test
    void everyClassLessonHasTime() {
        Integer classId = appUserRepository.findByUsername("student1").orElseThrow()
                .getStudent().getSchoolClass().getId();

        classScheduleService.buildGrid(classId).stream()
                .flatMap(row -> row.getCells().stream())
                .filter(cell -> cell.getLesson() != null)
                .forEach(cell -> {
                    assertNotNull(cell.getTime());
                    assertTrue(cell.getTime().matches(TIME_PATTERN));
                });
    }

    @Test
    void firstLessonOfClassStartsAtHalfPastEight() {
        Integer classId = appUserRepository.findByUsername("student1").orElseThrow()
                .getStudent().getSchoolClass().getId();

        List<ScheduleRow> rows = classScheduleService.buildGrid(classId);

        // 1-й урок, вторник: у 5А в это время есть урок
        assertEquals("08:30–09:15", rows.get(0).getCells().get(1).getTime());
    }
}