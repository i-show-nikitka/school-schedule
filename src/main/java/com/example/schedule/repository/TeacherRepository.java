package com.example.schedule.repository;

import com.example.schedule.entity.Teacher;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TeacherRepository extends JpaRepository<Teacher, Integer> {

    // Поиск по части ФИО. Название метода = готовый запрос:
    // FullName + Containing (LIKE %q%) + IgnoreCase (без учёта регистра).
    List<Teacher> findByFullNameContainingIgnoreCase(String part, Sort sort);

    // Сколько уроков ведёт учитель (нужно, чтобы запретить удаление).
    @Query("select count(l) from Lesson l where l.teacher.id = :id")
    long countLessons(@Param("id") Integer id);

    // Сколько классов у учителя в классном руководстве.
    @Query("select count(c) from SchoolClass c where c.homeroomTeacher.id = :id")
    long countHomeroomClasses(@Param("id") Integer id);
}