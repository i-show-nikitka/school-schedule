package com.example.schedule.service;

import com.example.schedule.dto.ClassForm;
import com.example.schedule.entity.SchoolClass;
import com.example.schedule.entity.Teacher;
import com.example.schedule.repository.SchoolClassAdminRepository;
import com.example.schedule.repository.TeacherRepository;
import org.springframework.data.domain.Sort;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class ClassAdminService {

    // Белый список полей сортировки: из адресной строки берём только эти ключи
    private static final Map<String, String> SORT_FIELDS = Map.of(
            "name", "name",
            "shift", "shift",
            "teacher", "homeroomTeacher.fullName");

    private final SchoolClassAdminRepository classes;
    private final TeacherRepository teachers;

    public ClassAdminService(SchoolClassAdminRepository classes, TeacherRepository teachers) {
        this.classes = classes;
        this.teachers = teachers;
    }

    @Transactional(readOnly = true)
    public List<SchoolClass> findAll(String search, String sort, String dir) {
        String field = SORT_FIELDS.getOrDefault(sort, "name");
        Sort order = "desc".equalsIgnoreCase(dir)
                ? Sort.by(field).descending() : Sort.by(field).ascending();
        String q = search == null ? "" : search.trim();
        return q.isEmpty() ? classes.findAll(order) : classes.findByNameContainingIgnoreCase(q, order);
    }

    @Transactional(readOnly = true)
    public List<Teacher> allTeachers() {
        return teachers.findAll(Sort.by("fullName"));
    }

    @Transactional(readOnly = true)
    public ClassForm getForm(Integer id) {
        SchoolClass c = classes.findById(id)
                .orElseThrow(() -> new ReferenceDataException("Класс не найден"));
        ClassForm form = new ClassForm();
        form.setName(c.getName());
        form.setShift(c.getShift());
        form.setHomeroomTeacherId(c.getHomeroomTeacher() == null ? null : c.getHomeroomTeacher().getId());
        return form;
    }

    @Transactional
    public SchoolClass save(Integer id, ClassForm form) {
        String name = form.getName().trim();
        boolean duplicate = (id == null)
                ? classes.existsByNameIgnoreCase(name)
                : classes.existsByNameIgnoreCaseAndIdNot(name, id);
        if (duplicate) {
            throw new ReferenceDataException("Класс «" + name + "» уже существует");
        }
        SchoolClass c = (id == null) ? new SchoolClass()
                : classes.findById(id).orElseThrow(() -> new ReferenceDataException("Класс не найден"));
        c.setName(name);
        c.setShift(form.getShift());
        if (form.getHomeroomTeacherId() == null) {
            c.setHomeroomTeacher(null);
        } else {
            c.setHomeroomTeacher(teachers.findById(form.getHomeroomTeacherId())
                    .orElseThrow(() -> new ReferenceDataException("Учитель не найден")));
        }
        try {
            return classes.saveAndFlush(c);
        } catch (DataIntegrityViolationException e) {
            throw new ReferenceDataException("Не удалось сохранить класс. Проверьте название и накладки уроков в выбранной смене.");
        }
    }

    @Transactional
    public void delete(Integer id) {
        long lessons = classes.countLessons(id);
        if (lessons > 0) {
            throw new ReferenceDataException("Нельзя удалить класс: у него есть уроки (" + lessons + ")");
        }
        long students = classes.countStudents(id);
        if (students > 0) {
            throw new ReferenceDataException("Нельзя удалить класс: в нём есть ученики (" + students + ")");
        }
        classes.deleteById(id);
    }
}
