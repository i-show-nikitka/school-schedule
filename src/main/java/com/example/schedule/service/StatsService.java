package com.example.schedule.service;

import com.example.schedule.dto.StatRow;
import com.example.schedule.repository.StatsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatsService {

    private static final Map<String, String> ROLE_NAMES = Map.of(
            "ADMIN", "Администратор",
            "DISPATCHER", "Диспетчер (завуч)",
            "TEACHER", "Учитель",
            "STUDENT", "Ученик");

    private final StatsRepository repository;

    public StatsService(StatsRepository repository) {
        this.repository = repository;
    }

    /** Общие итоги: сколько чего в системе. */
    @Transactional(readOnly = true)
    public Map<String, Long> totals() {
        Map<String, Long> totals = new LinkedHashMap<>();
        totals.put("Учителей", repository.countTeachers());
        totals.put("Предметов", repository.countSubjects());
        totals.put("Кабинетов", repository.countRooms());
        totals.put("Классов", repository.countClasses());
        totals.put("Учеников", repository.countStudents());
        totals.put("Уроков", repository.countLessons());
        return totals;
    }

    @Transactional(readOnly = true)
    public List<StatRow> usersByRole() {
        List<StatRow> translated = repository.usersByRole().stream()
                .map(r -> new StatRow(ROLE_NAMES.getOrDefault(r.getLabel(), r.getLabel()), r.getValue(), 0))
                .toList();
        return withPercent(translated);
    }

    @Transactional(readOnly = true)
    public List<StatRow> teacherLoad() {
        return withPercent(repository.teacherLoad());
    }

    @Transactional(readOnly = true)
    public List<StatRow> roomLoad() {
        return withPercent(repository.roomLoad());
    }

    @Transactional(readOnly = true)
    public List<StatRow> classLoad() {
        return withPercent(repository.classLoad());
    }

    /** Длина полоски: наибольшее значение занимает 100%, остальные пропорционально. */
    private List<StatRow> withPercent(List<StatRow> rows) {
        long max = rows.stream().mapToLong(StatRow::getValue).max().orElse(0);
        return rows.stream()
                .map(r -> new StatRow(r.getLabel(), r.getValue(),
                        max == 0 ? 0 : (int) Math.round(r.getValue() * 100.0 / max)))
                .toList();
    }
}