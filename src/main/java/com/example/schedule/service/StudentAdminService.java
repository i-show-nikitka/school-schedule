package com.example.schedule.service;

import com.example.schedule.dto.StudentForm;
import com.example.schedule.entity.Student;
import com.example.schedule.repository.AppUserRepository;
import com.example.schedule.repository.SchoolClassRepository;
import com.example.schedule.repository.StudentRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentAdminService {

    private static final String ACCOUNT_EXISTS =
            "У ученика есть аккаунт. Сначала администратор должен удалить его.";

    private final StudentRepository students;
    private final SchoolClassRepository classes;
    private final AppUserRepository users;

    public StudentAdminService(StudentRepository students, SchoolClassRepository classes,
                               AppUserRepository users) {
        this.students = students;
        this.classes = classes;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<Student> find(String query) {
        return students.findByFullNameContainingIgnoreCase(query.strip(), Sort.by("fullName", "id"));
    }

    @Transactional
    public Student create(StudentForm form) {
        Student student = new Student();
        student.setFullName(form.fullName().strip());
        student.setBirthDate(form.birthDate());
        student.setSchoolClass(classes.findById(form.classId())
                .orElseThrow(() -> new ReferenceDataException("Выбранный класс не найден")));
        try {
            return students.saveAndFlush(student);
        } catch (DataIntegrityViolationException e) {
            throw new ReferenceDataException("Не удалось добавить ученика. Проверьте, что выбранный класс существует.");
        }
    }

    @Transactional
    public void delete(Integer id) {
        Student student = students.findById(id)
                .orElseThrow(() -> new ReferenceDataException("Ученик не найден"));
        if (users.countByStudent(id, -1) > 0) {
            throw new ReferenceDataException(ACCOUNT_EXISTS);
        }
        try {
            students.delete(student);
            students.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ReferenceDataException(ACCOUNT_EXISTS);
        }
    }
}
