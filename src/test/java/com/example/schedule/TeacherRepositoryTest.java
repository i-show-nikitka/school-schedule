package com.example.schedule;

import com.example.schedule.entity.Teacher;
import com.example.schedule.repository.TeacherRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class TeacherRepositoryTest {

    @Autowired
    private TeacherRepository teacherRepository;

    @Test
    void findAllReturnsSevenTeachers() {
        List<Teacher> teachers = teacherRepository.findAll();

        for (Teacher t : teachers) {
            System.out.println(t.getId() + " " + t.getFullName());
        }

        assertEquals(7, teachers.size());
    }
}
