package com.example.schedule;

import com.example.schedule.dto.ClassForm;
import com.example.schedule.entity.SchoolClass;
import com.example.schedule.service.ClassAdminService;
import com.example.schedule.service.ReferenceDataException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ClassAdminServiceTest {

    @Autowired
    ClassAdminService service;

    private ClassForm form(String name, int shift) {
        ClassForm f = new ClassForm();
        f.setName(name);
        f.setShift(shift);
        return f;
    }

    @Test
    void listsAllFourDemoClasses() {
        assertEquals(4, service.findAll(null, "name", "asc").size());
    }

    @Test
    void searchFindsClassByName() {
        List<SchoolClass> found = service.findAll("5", "name", "asc");
        assertEquals(1, found.size());
        assertEquals("5А", found.get(0).getName());
    }

    @Test
    void sortDescendingPutsLastNameFirst() {
        List<SchoolClass> list = service.findAll(null, "name", "desc");
        assertEquals("9Б", list.get(0).getName());
    }

    @Test
    void unknownSortFieldFallsBackToName() {
        assertEquals(4, service.findAll(null, "id; drop table", "asc").size());
    }

    @Test
    void createsNewClass() {
        SchoolClass c = service.save(null, form("8В", 2));
        assertNotNull(c.getId());
        assertEquals(5, service.findAll(null, "name", "asc").size());
    }

    @Test
    void duplicateNameIsRejected() {
        assertThrows(ReferenceDataException.class, () -> service.save(null, form("5А", 1)));
    }

    @Test
    void classWithLessonsCannotBeDeletedButEmptyOneCan() {
        Integer busyId = service.findAll("5А", "name", "asc").get(0).getId();
        assertThrows(ReferenceDataException.class, () -> service.delete(busyId));

        SchoolClass empty = service.save(null, form("10Г", 1));
        service.delete(empty.getId());
        assertEquals(4, service.findAll(null, "name", "asc").size());
    }
}