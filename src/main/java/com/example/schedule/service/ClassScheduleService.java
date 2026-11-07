package com.example.schedule.service;

import com.example.schedule.dto.ScheduleCell;
import com.example.schedule.dto.ScheduleRow;
import com.example.schedule.entity.Lesson;
import com.example.schedule.repository.LessonRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ClassScheduleService {

    private static final int DAYS_COUNT = 5;
    private static final int MAX_LESSON_NUMBER = 6;

    private final LessonRepository lessonRepository;
    private final BellService bellService;

    public ClassScheduleService(LessonRepository lessonRepository, BellService bellService) {
        this.lessonRepository = lessonRepository;
        this.bellService = bellService;
    }

    public List<ScheduleRow> buildGrid(Integer classId) {
        List<Lesson> lessons = lessonRepository.findByClass(classId);
        Map<String, String> times = bellService.loadTimes();

        // день недели -> (номер урока -> урок)
        Map<Integer, Map<Integer, Lesson>> lessonsByDay = new HashMap<>();
        for (Lesson lesson : lessons) {
            lessonsByDay
                    .computeIfAbsent(lesson.getDayOfWeek(), day -> new HashMap<>())
                    .put(lesson.getLessonNumber(), lesson);
        }

        List<ScheduleRow> rows = new ArrayList<>();
        for (int number = 1; number <= MAX_LESSON_NUMBER; number++) {
            List<ScheduleCell> cells = new ArrayList<>();
            for (int day = 1; day <= DAYS_COUNT; day++) {
                Map<Integer, Lesson> dayLessons = lessonsByDay.getOrDefault(day, Map.of());
                Lesson lesson = dayLessons.get(number);
                String time = lesson == null ? null : times.get(
                        BellService.key(lesson.getSchoolClass().getShift(), lesson.getLessonNumber()));
                cells.add(new ScheduleCell(lesson, false, time));
            }
            rows.add(new ScheduleRow(number, cells));
        }
        return rows;
    }
}