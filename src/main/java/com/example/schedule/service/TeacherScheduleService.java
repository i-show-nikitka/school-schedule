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
public class TeacherScheduleService {

    private static final int DAYS_COUNT = 5;
    private static final int MAX_LESSON_NUMBER = 6;

    private final LessonRepository lessonRepository;
    private final BellService bellService;

    public TeacherScheduleService(LessonRepository lessonRepository, BellService bellService) {
        this.lessonRepository = lessonRepository;
        this.bellService = bellService;
    }

    public List<ScheduleRow> buildGrid(Integer teacherId) {
        List<Lesson> lessons = lessonRepository.findByTeacher(teacherId);
        Map<String, String> times = bellService.loadTimes();

        List<Integer> shifts = lessons.stream()
                .map(lesson -> lesson.getSchoolClass().getShift())
                .distinct().sorted().toList();
        if (shifts.isEmpty()) {
            shifts = List.of(1);
        }
        List<ScheduleRow> rows = new ArrayList<>();
        for (Integer shift : shifts) {
            List<Lesson> shiftLessons = lessons.stream()
                    .filter(lesson -> shift.equals(lesson.getSchoolClass().getShift()))
                    .toList();
            addShiftRows(rows, shiftLessons, times, shift);
        }
        return rows;
    }

    private void addShiftRows(List<ScheduleRow> rows, List<Lesson> lessons,
                              Map<String, String> times, int shift) {
        Map<Integer, Map<Integer, Lesson>> lessonsByDay = new HashMap<>();
        for (Lesson lesson : lessons) {
            lessonsByDay
                    .computeIfAbsent(lesson.getDayOfWeek(), day -> new HashMap<>())
                    .put(lesson.getLessonNumber(), lesson);
        }

        for (int number = 1; number <= MAX_LESSON_NUMBER; number++) {
            List<ScheduleCell> cells = new ArrayList<>();
            for (int day = 1; day <= DAYS_COUNT; day++) {
                Map<Integer, Lesson> dayLessons = lessonsByDay.getOrDefault(day, Map.of());
                Lesson lesson = dayLessons.get(number);
                boolean window = lesson == null
                        && WindowCalculator.findWindows(dayLessons.keySet()).contains(number);
                String time = lesson == null ? null : times.get(
                        BellService.key(shift, number));
                cells.add(new ScheduleCell(lesson, window, time));
            }
            rows.add(new ScheduleRow(number, shift, cells));
        }
    }
}
