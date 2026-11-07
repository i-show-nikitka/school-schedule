package com.example.schedule;

import com.example.schedule.entity.Lesson;
import com.example.schedule.entity.Teacher;
import com.example.schedule.repository.LessonRepository;
import com.example.schedule.repository.TeacherRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class LessonRepositoryTest {

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Test
    void allLessonsAreLoaded() {
        assertEquals(106, lessonRepository.count());
    }

    @Test
    void everyTeacherHasLessonsWithClassAndRoom() {
        List<Teacher> teachers = teacherRepository.findAll();

        for (Teacher teacher : teachers) {
            List<Lesson> lessons = lessonRepository.findByTeacher(teacher.getId());

            assertFalse(lessons.isEmpty(), "У учителя нет уроков: " + teacher.getFullName());

            for (Lesson lesson : lessons) {
                assertNotNull(lesson.getSchoolClass().getName(), "У урока нет класса");
                assertNotNull(lesson.getRoom().getNumber(), "У урока нет кабинета");
            }
        }
    }
}