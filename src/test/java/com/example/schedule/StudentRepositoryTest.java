package com.example.schedule;

import com.example.schedule.entity.Student;
import com.example.schedule.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class StudentRepositoryTest {

    @Autowired
    private StudentRepository studentRepository;

    @Test
    void eightStudentsAreLoaded() {
        assertEquals(8, studentRepository.count());
    }

    @Test
    void everyStudentHasClass() {
        for (Student student : studentRepository.findAll()) {
            assertNotNull(student.getSchoolClass(), "У ученика нет класса: " + student.getFullName());
        }
    }
}