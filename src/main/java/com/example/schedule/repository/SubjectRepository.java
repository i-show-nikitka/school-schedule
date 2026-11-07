package com.example.schedule.repository;

import com.example.schedule.entity.Subject;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, Integer> {

    // Поиск по части названия, без учёта регистра.
    List<Subject> findByNameContainingIgnoreCase(String part, Sort sort);

    // Проверки на дубликат: при добавлении и при изменении (себя исключаем по id).
    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Integer id);

    // Сколько уроков по этому предмету (для запрета удаления).
    @Query("select count(l) from Lesson l where l.subject.id = :id")
    long countLessons(@Param("id") Integer id);
}