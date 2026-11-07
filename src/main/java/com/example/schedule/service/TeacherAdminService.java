package com.example.schedule.service;

import com.example.schedule.dto.TeacherForm;
import com.example.schedule.entity.Teacher;
import com.example.schedule.repository.TeacherRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/** Справочник учителей: поиск, сортировка, добавление, изменение, удаление. */
@Service
public class TeacherAdminService {

    // Белый список полей сортировки: из адресной строки принимаем только эти значения.
    private static final Set<String> SORT_FIELDS = Set.of("fullName", "email", "phone");
    private static final String DEFAULT_SORT = "fullName";

    private final TeacherRepository teachers;

    public TeacherAdminService(TeacherRepository teachers) {
        this.teachers = teachers;
    }

    /** Нормализует поле сортировки: неизвестное значение заменяем на ФИО. */
    public String safeSortField(String sortBy) {
        return SORT_FIELDS.contains(sortBy) ? sortBy : DEFAULT_SORT;
    }

    @Transactional(readOnly = true)
    public List<Teacher> find(String query, String sortBy, String direction) {
        String field = safeSortField(sortBy);
        Sort sort = "desc".equalsIgnoreCase(direction)
                ? Sort.by(field).descending()
                : Sort.by(field).ascending();

        String part = (query == null) ? "" : query.trim();
        if (part.isEmpty()) {
            return teachers.findAll(sort);
        }
        return teachers.findByFullNameContainingIgnoreCase(part, sort);
    }

    @Transactional(readOnly = true)
    public TeacherForm getForm(Integer id) {
        Teacher t = teachers.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Учитель не найден: " + id));
        TeacherForm f = new TeacherForm();
        f.setFullName(t.getFullName());
        f.setEmail(t.getEmail());
        f.setPhone(t.getPhone());
        return f;
    }

    @Transactional
    public Teacher save(Integer id, TeacherForm f) {
        Teacher t = (id == null)
                ? new Teacher()
                : teachers.findById(id).orElseThrow(() -> new IllegalArgumentException("Учитель не найден: " + id));
        t.setFullName(f.getFullName().trim());
        t.setEmail(blankToNull(f.getEmail()));
        t.setPhone(blankToNull(f.getPhone()));
        return teachers.save(t);
    }

    @Transactional
    public void delete(Integer id) {
        long lessonCount = teachers.countLessons(id);
        if (lessonCount > 0) {
            throw new ReferenceDataException(
                    "Нельзя удалить учителя: в расписании у него уроков: " + lessonCount
                            + ". Сначала удалите или переназначьте эти уроки.");
        }
        long classCount = teachers.countHomeroomClasses(id);
        if (classCount > 0) {
            throw new ReferenceDataException(
                    "Нельзя удалить учителя: он классный руководитель (классов: " + classCount
                            + "). Сначала назначьте классу другого руководителя.");
        }
        try {
            teachers.deleteById(id);
            teachers.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ReferenceDataException(
                    "Нельзя удалить учителя: на него ссылаются другие данные.");
        }
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}