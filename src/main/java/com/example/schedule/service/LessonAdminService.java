package com.example.schedule.service;

import com.example.schedule.dto.LessonForm;
import com.example.schedule.entity.Lesson;
import com.example.schedule.entity.Room;
import com.example.schedule.entity.SchoolClass;
import com.example.schedule.entity.Subject;
import com.example.schedule.entity.Teacher;
import com.example.schedule.repository.LessonRepository;
import com.example.schedule.repository.RoomRepository;
import com.example.schedule.repository.SchoolClassRepository;
import com.example.schedule.repository.SubjectRepository;
import com.example.schedule.repository.TeacherRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Управление уроками для завуча: список, добавление, изменение, удаление, проверка конфликтов. */
@Service
public class LessonAdminService {

    private static final String[] DAY_NAMES = {"", "понедельник", "вторник", "среду", "четверг", "пятницу"};
    private static final int NEW_LESSON_ID = -1;

    private final LessonRepository lessons;
    private final SchoolClassRepository classes;
    private final SubjectRepository subjects;
    private final TeacherRepository teachers;
    private final RoomRepository rooms;

    public LessonAdminService(LessonRepository lessons,
                              SchoolClassRepository classes,
                              SubjectRepository subjects,
                              TeacherRepository teachers,
                              RoomRepository rooms) {
        this.lessons = lessons;
        this.classes = classes;
        this.subjects = subjects;
        this.teachers = teachers;
        this.rooms = rooms;
    }

    // ---------- справочники для выпадающих списков ----------

    public List<SchoolClass> allClasses() {
        return classes.findAll(Sort.by("name"));
    }

    public List<Subject> allSubjects() {
        return subjects.findAll(Sort.by("name"));
    }

    public List<Teacher> allTeachers() {
        return teachers.findAll(Sort.by("fullName"));
    }

    public List<Room> allRooms() {
        return rooms.findAll(Sort.by("number"));
    }

    // ---------- чтение ----------

    /** Список уроков; если classId задан, только уроки этого класса. */
    @Transactional(readOnly = true)
    public List<Lesson> findLessons(Integer classId) {
        if (classId == null) {
            return lessons.findAllWithDetails();
        }
        return lessons.findByClass(classId);
    }

    @Transactional(readOnly = true)
    public LessonForm getForm(Integer id) {
        Lesson l = lessons.findById(id)
                .orElseThrow(() -> new NotFoundException("Урок не найден: " + id));
        LessonForm f = new LessonForm();
        f.setClassId(l.getSchoolClass().getId());
        f.setDayOfWeek(l.getDayOfWeek());
        f.setLessonNumber(l.getLessonNumber());
        f.setSubjectId(l.getSubject().getId());
        f.setTeacherId(l.getTeacher().getId());
        f.setRoomId(l.getRoom().getId());
        return f;
    }

    // ---------- запись ----------

    /**
     * Создаёт урок (id == null) или меняет существующий.
     * Перед сохранением проверяет, что класс, учитель и кабинет в этот слот свободны.
     */
    @Transactional
    public Lesson save(Integer id, LessonForm f) {
        int excludeId = (id == null) ? NEW_LESSON_ID : id;
        Lesson lesson = (id == null)
                ? new Lesson()
                : lessons.findById(id).orElseThrow(() -> new NotFoundException("Урок не найден: " + id));

        SchoolClass schoolClass = classes.findById(f.getClassId())
                .orElseThrow(() -> new ReferenceDataException("Класс не найден. Выберите другой класс."));
        Subject subject = subjects.findById(f.getSubjectId())
                .orElseThrow(() -> new ReferenceDataException("Предмет не найден. Выберите другой предмет."));
        Teacher teacher = teachers.findById(f.getTeacherId())
                .orElseThrow(() -> new ReferenceDataException("Учитель не найден. Выберите другого учителя."));
        Room room = rooms.findById(f.getRoomId())
                .orElseThrow(() -> new ReferenceDataException("Кабинет не найден. Выберите другой кабинет."));
        checkConflicts(f, schoolClass, teacher, room, excludeId);

        lesson.setDayOfWeek(f.getDayOfWeek());
        lesson.setLessonNumber(f.getLessonNumber());
        lesson.setSchoolClass(schoolClass);
        lesson.setSubject(subject);
        lesson.setTeacher(teacher);
        lesson.setRoom(room);

        try {
            return lessons.saveAndFlush(lesson);
        } catch (DataIntegrityViolationException e) {
            // Страховка: сработали UNIQUE-ограничения БД (например, два завуча сохраняли одновременно).
            throw new ScheduleConflictException(
                    "Не удалось сохранить урок. Проверьте, что слот свободен, а выбранные записи ещё доступны.");
        }
    }

    @Transactional
    public void delete(Integer id) {
        lessons.deleteById(id);
    }


    private void checkConflicts(LessonForm f, SchoolClass schoolClass, Teacher teacher, Room room, int excludeId) {
        String when = DAY_NAMES[f.getDayOfWeek()] + ", " + f.getLessonNumber() + " урок";

        if (lessons.countClassBusy(f.getDayOfWeek(), f.getLessonNumber(), f.getClassId(), excludeId) > 0) {
            throw new ScheduleConflictException(
                    "У класса " + schoolClass.getName() + " в этот слот (" + when + ") уже есть другой урок.");
        }
        if (lessons.countTeacherBusy(f.getDayOfWeek(), f.getLessonNumber(), schoolClass.getShift(),
                f.getTeacherId(), excludeId) > 0) {
            throw new ScheduleConflictException(
                    "Учитель " + teacher.getFullName() + " в этот слот (" + when + ") уже ведёт другой урок.");
        }
        if (lessons.countRoomBusy(f.getDayOfWeek(), f.getLessonNumber(), schoolClass.getShift(),
                f.getRoomId(), excludeId) > 0) {
            throw new ScheduleConflictException(
                    "Кабинет " + room.getNumber() + " в этот слот (" + when + ") уже занят.");
        }
    }
}
