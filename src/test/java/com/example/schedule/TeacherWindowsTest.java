package com.example.schedule;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class TeacherWindowsTest {

    @Autowired
    private JdbcTemplate jdbc;

    // Окна считаем прямо в БД: внутри дня окно - это номер урока между
    // первым и последним уроком, на котором нет занятия.
    // %s подставляем: teacher_id или class_id.
    private static final String WINDOWS_SQL = """
            SELECT COALESCE(SUM(max_n - min_n + 1 - cnt), 0)
            FROM (
                SELECT MIN(lesson_number) AS min_n,
                       MAX(lesson_number) AS max_n,
                       COUNT(DISTINCT lesson_number) AS cnt
                FROM lessons
                WHERE %s = ?
                GROUP BY day_of_week
            ) t
            """;

    private long windowsOf(String column, int id) {
        Number n = jdbc.queryForObject(String.format(WINDOWS_SQL, column), Number.class, id);
        return n.longValue();
    }

    @Test
    void ivanovaHasWindow() {
        assertTrue(windowsOf("teacher_id", 1) >= 1, "У Ивановой должно быть окно");
    }

    @Test
    void volkovHasWindow() {
        assertTrue(windowsOf("teacher_id", 7) >= 1, "У Волкова должно быть окно");
    }

    @Test
    void classesHaveNoWindows() {
        for (int classId = 1; classId <= 4; classId++) {
            assertEquals(0, windowsOf("class_id", classId),
                    "У класса с id=" + classId + " не должно быть окон");
        }
    }
}