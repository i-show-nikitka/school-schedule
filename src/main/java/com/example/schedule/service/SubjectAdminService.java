package com.example.schedule.service;

import com.example.schedule.dto.SubjectForm;
import com.example.schedule.entity.Subject;
import com.example.schedule.repository.SubjectRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Справочник предметов: поиск, сортировка, добавление, изменение, удаление. */
@Service
public class SubjectAdminService {

    private final SubjectRepository subjects;

    public SubjectAdminService(SubjectRepository subjects) {
        this.subjects = subjects;
    }

    @Transactional(readOnly = true)
    public List<Subject> find(String query, String direction) {
        Sort sort = "desc".equalsIgnoreCase(direction)
                ? Sort.by("name").descending()
                : Sort.by("name").ascending();

        String part = (query == null) ? "" : query.trim();
        if (part.isEmpty()) {
            return subjects.findAll(sort);
        }
        return subjects.findByNameContainingIgnoreCase(part, sort);
    }

    @Transactional(readOnly = true)
    public SubjectForm getForm(Integer id) {
        Subject s = subjects.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Предмет не найден: " + id));
        SubjectForm f = new SubjectForm();
        f.setName(s.getName());
        return f;
    }

    @Transactional
    public Subject save(Integer id, SubjectForm f) {
        String name = f.getName().trim();

        boolean duplicate = (id == null)
                ? subjects.existsByNameIgnoreCase(name)
                : subjects.existsByNameIgnoreCaseAndIdNot(name, id);
        if (duplicate) {
            throw new ReferenceDataException("Предмет «" + name + "» уже есть в справочнике.");
        }

        Subject s = (id == null)
                ? new Subject()
                : subjects.findById(id).orElseThrow(() -> new IllegalArgumentException("Предмет не найден: " + id));
        s.setName(name);
        return subjects.save(s);
    }

    @Transactional
    public void delete(Integer id) {
        long lessonCount = subjects.countLessons(id);
        if (lessonCount > 0) {
            throw new ReferenceDataException(
                    "Нельзя удалить предмет: по нему в расписании уроков: " + lessonCount
                            + ". Сначала удалите или замените эти уроки.");
        }
        try {
            subjects.deleteById(id);
            subjects.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ReferenceDataException("Нельзя удалить предмет: на него ссылаются другие данные.");
        }
    }
}