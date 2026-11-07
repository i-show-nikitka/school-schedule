package com.example.schedule;

import com.example.schedule.dto.SubjectForm;
import com.example.schedule.entity.Subject;
import com.example.schedule.service.ReferenceDataException;
import com.example.schedule.service.SubjectAdminService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional // изменения откатываются после каждого теста
class SubjectAdminServiceTest {

    @Autowired
    private SubjectAdminService service;

    private SubjectForm form(String name) {
        SubjectForm f = new SubjectForm();
        f.setName(name);
        return f;
    }

    @Test
    void searchFindsByPartOfName() {
        List<Subject> found = service.find("матем", "asc");
        assertEquals(1, found.size());
        assertEquals("Математика", found.get(0).getName());
    }

    @Test
    void emptySearchReturnsAllEightSubjects() {
        assertEquals(8, service.find("", "asc").size());
    }

    @Test
    void sortingWorksBothWays() {
        List<Subject> asc = service.find("", "asc");
        List<Subject> desc = service.find("", "desc");
        assertEquals(asc.get(0).getId(), desc.get(desc.size() - 1).getId());
    }

    @Test
    void duplicateNameIsRejectedIgnoringCase() {
        ReferenceDataException e = assertThrows(ReferenceDataException.class,
                () -> service.save(null, form("ФИЗИКА")));
        assertTrue(e.getMessage().contains("уже есть"));
    }

    @Test
    void newSubjectCanBeAddedAndDeleted() {
        Subject s = service.save(null, form("Астрономия"));
        assertEquals(1, service.find("Астроном", "asc").size());

        service.delete(s.getId());
        assertEquals(0, service.find("Астроном", "asc").size());
    }

    @Test
    void subjectWithLessonsCannotBeDeleted() {
        // Математика (id = 1) стоит в расписании
        ReferenceDataException e = assertThrows(ReferenceDataException.class,
                () -> service.delete(1));
        assertTrue(e.getMessage().contains("расписании"));
    }
}

