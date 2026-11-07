package com.example.schedule.repository;

import com.example.schedule.entity.SchoolClass;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SchoolClassAdminRepository extends JpaRepository<SchoolClass, Integer> {

    List<SchoolClass> findByNameContainingIgnoreCase(String name, Sort sort);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Integer id);

    @Query("select count(l) from Lesson l where l.schoolClass.id = :classId")
    long countLessons(@Param("classId") Integer classId);

    @Query("select count(s) from Student s where s.schoolClass.id = :classId")
    long countStudents(@Param("classId") Integer classId);
}