package com.example.schedule;

import com.example.schedule.dto.TeacherForm;
import com.example.schedule.entity.Teacher;
import com.example.schedule.service.ReferenceDataException;
import com.example.schedule.service.TeacherAdminService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional // изменения откатываются после каждого теста
class TeacherAdminServiceTest {

    @Autowired
    private TeacherAdminService service;

    private TeacherForm form(String name, String email, String phone) {
        TeacherForm f = new TeacherForm();
        f.setFullName(name);
        f.setEmail(email);
        f.setPhone(phone);
        return f;
    }

    @Test
    void searchFindsByPartOfName() {
        List<Teacher> found = service.find("Сидор", "fullName", "asc");
        assertEquals(1, found.size());
        assertEquals("Сидорова Елена Викторовна", found.get(0).getFullName());
    }

    @Test
    void emptySearchReturnsAllSevenTeachers() {
        assertEquals(7, service.find("", "fullName", "asc").size());
    }

    @Test
    void sortingByNameWorksBothWays() {
        List<Teacher> asc = service.find("", "fullName", "asc");
        List<Teacher> desc = service.find("", "fullName", "desc");
        assertEquals(asc.get(0).getId(), desc.get(desc.size() - 1).getId());
    }

    @Test
    void unknownSortFieldFallsBackToName() {
        // попытка подсунуть чужое поле не ломает запрос
        assertEquals("fullName", service.safeSortField("password; DROP TABLE teachers"));
    }

    @Test
    void newTeacherCanBeAddedAndDeleted() {
        Teacher t = service.save(null, form("Тестов Тест Тестович", "", ""));
        assertNull(t.getEmail()); // пустой email сохраняется как NULL
        assertEquals(1, service.find("Тестов", "fullName", "asc").size());

        service.delete(t.getId());
        assertEquals(0, service.find("Тестов", "fullName", "asc").size());
    }

    @Test
    void teacherWithLessonsCannotBeDeleted() {
        // Иванова (id = 1) ведёт уроки
        ReferenceDataException e = assertThrows(ReferenceDataException.class,
                () -> service.delete(1));
        assertTrue(e.getMessage().contains("расписании"));
    }
}