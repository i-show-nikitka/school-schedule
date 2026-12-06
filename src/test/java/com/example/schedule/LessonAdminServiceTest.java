package com.example.schedule;

import com.example.schedule.dto.LessonForm;
import com.example.schedule.entity.Lesson;
import com.example.schedule.entity.SchoolClass;
import com.example.schedule.repository.LessonRepository;
import com.example.schedule.repository.SchoolClassRepository;
import com.example.schedule.service.TeacherScheduleService;
import com.example.schedule.service.LessonAdminService;
import com.example.schedule.service.ScheduleConflictException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional // после каждого теста изменения откатываются, база остаётся прежней
class LessonAdminServiceTest {

    @Autowired
    private LessonAdminService service;

    @Autowired
    private LessonRepository lessons;

    @Autowired
    private SchoolClassRepository classes;

    @Autowired
    private TeacherScheduleService teacherSchedule;

    @Test
    void sameTeacherAndRoomCanBeUsedInBothShiftsWithoutHidingEitherLesson() {
        Lesson morning = lessons.findByClass(1).get(0);
        SchoolClass afternoonClass = new SchoolClass();
        afternoonClass.setName("Тест смены");
        afternoonClass.setShift(2);
        classes.saveAndFlush(afternoonClass);

        Lesson afternoon = service.save(null, form(afternoonClass.getId(), morning.getDayOfWeek(),
                morning.getLessonNumber(), morning.getSubject().getId(),
                morning.getTeacher().getId(), morning.getRoom().getId()));

        var rows = teacherSchedule.buildGrid(morning.getTeacher().getId());
        assertTrue(rows.stream().anyMatch(row -> row.getShift() == 1 && row.getCells().stream()
                .anyMatch(cell -> cell.getLesson() != null && cell.getLesson().getId().equals(morning.getId()))));
        assertTrue(rows.stream().anyMatch(row -> row.getShift() == 2 && row.getCells().stream()
                .anyMatch(cell -> cell.getLesson() != null && cell.getLesson().getId().equals(afternoon.getId()))));
    }

    // id из демо-данных: класс 1 = 5А, предмет 1 = Математика, учитель 1 = Иванова,
    // учитель 3 = Сидорова, кабинет 1 = 101, кабинет 4 = 215.
    private LessonForm form(int classId, int day, int num, int subjectId, int teacherId, int roomId) {
        LessonForm f = new LessonForm();
        f.setClassId(classId);
        f.setDayOfWeek(day);
        f.setLessonNumber(num);
        f.setSubjectId(subjectId);
        f.setTeacherId(teacherId);
        f.setRoomId(roomId);
        return f;
    }

    @Test
    void freeSlotCanBeAdded() {
        int before = lessons.findByClass(1).size();
        // 5А, вторник, 6 урок - свободен; Иванова и каб. 101 в это время тоже свободны
        service.save(null, form(1, 2, 6, 1, 1, 1));
        assertEquals(before + 1, lessons.findByClass(1).size());
    }

    @Test
    void busyClassIsRejected() {
        // у 5А в понедельник 1-й урок уже есть
        ScheduleConflictException e = assertThrows(ScheduleConflictException.class,
                () -> service.save(null, form(1, 1, 1, 1, 1, 1)));
        assertTrue(e.getMessage().contains("5А"));
    }

    @Test
    void busyTeacherIsRejected() {
        // вторник, 6 урок: класс 5А свободен, но Сидорова ведёт урок у 9Б
        ScheduleConflictException e = assertThrows(ScheduleConflictException.class,
                () -> service.save(null, form(1, 2, 6, 3, 3, 1)));
        assertTrue(e.getMessage().contains("Сидорова"));
    }

    @Test
    void busyRoomIsRejected() {
        // вторник, 6 урок: класс и Иванова свободны, но каб. 215 занят
        ScheduleConflictException e = assertThrows(ScheduleConflictException.class,
                () -> service.save(null, form(1, 2, 6, 1, 1, 4)));
        assertTrue(e.getMessage().contains("215"));
    }

    @Test
    void lessonDoesNotConflictWithItself() {
        // сохраняем существующий урок без изменений - это не конфликт
        Lesson first = lessons.findByClass(1).get(0);
        LessonForm f = service.getForm(first.getId());
        service.save(first.getId(), f);
    }

    @Test
    void deletedLessonDisappears() {
        Lesson added = service.save(null, form(1, 2, 6, 1, 1, 1));
        Integer id = added.getId();
        service.delete(id);
        assertFalse(lessons.existsById(id));
    }

    @Test
    void listCanBeFilteredByClass() {
        int all = service.findLessons(null).size();
        int onlyFirst = service.findLessons(1).size();
        assertTrue(onlyFirst > 0 && onlyFirst < all);
    }
}
