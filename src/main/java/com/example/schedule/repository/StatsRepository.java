package com.example.schedule.repository;

import com.example.schedule.dto.StatRow;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Запросы для статистики. Все запросы фиксированные, пользовательский ввод в них не попадает. */
@Repository
public class StatsRepository {

    private final JdbcTemplate jdbc;

    public StatsRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public long countTeachers() { return one("SELECT COUNT(*) FROM teachers"); }
    public long countSubjects() { return one("SELECT COUNT(*) FROM subjects"); }
    public long countRooms()    { return one("SELECT COUNT(*) FROM rooms"); }
    public long countClasses()  { return one("SELECT COUNT(*) FROM school_classes"); }
    public long countStudents() { return one("SELECT COUNT(*) FROM students"); }
    public long countLessons()  { return one("SELECT COUNT(*) FROM lessons"); }

    public List<StatRow> usersByRole() {
        return rows("SELECT role AS item, COUNT(*) AS total FROM users GROUP BY role ORDER BY item");
    }

    public List<StatRow> teacherLoad() {
        return rows("SELECT t.full_name AS item, COUNT(l.id) AS total "
                + "FROM teachers t LEFT JOIN lessons l ON l.teacher_id = t.id "
                + "GROUP BY t.id, t.full_name ORDER BY total DESC, item");
    }

    public List<StatRow> roomLoad() {
        return rows("SELECT r.number AS item, COUNT(l.id) AS total "
                + "FROM rooms r LEFT JOIN lessons l ON l.room_id = r.id "
                + "GROUP BY r.id, r.number ORDER BY total DESC, item");
    }

    public List<StatRow> classLoad() {
        return rows("SELECT c.name AS item, COUNT(l.id) AS total "
                + "FROM school_classes c LEFT JOIN lessons l ON l.class_id = c.id "
                + "GROUP BY c.id, c.name ORDER BY item");
    }

    private long one(String sql) {
        Long value = jdbc.queryForObject(sql, Long.class);
        return value == null ? 0 : value;
    }

    private List<StatRow> rows(String sql) {
        return jdbc.query(sql, (rs, i) -> new StatRow(rs.getString("item"), rs.getLong("total"), 0));
    }
}