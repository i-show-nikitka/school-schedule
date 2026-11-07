package com.example.schedule;

import com.example.schedule.entity.SchoolClass;
import com.example.schedule.repository.SchoolClassRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class SchoolClassTest {

    @Autowired
    private SchoolClassRepository schoolClassRepository;

    @Test
    void fourClassesAreLoaded() {
        assertEquals(4, schoolClassRepository.count());
    }

    @Test
    void classHasHomeroomTeacher() {
        SchoolClass cls = schoolClassRepository.findByName("9Б").orElseThrow();

        assertEquals(1, cls.getShift());
        assertTrue(cls.getHomeroomTeacher().getFullName().contains("Петров"));
    }

    @Test
    void unknownClassIsNotFound() {
        assertTrue(schoolClassRepository.findByName("99Z").isEmpty());
    }
}