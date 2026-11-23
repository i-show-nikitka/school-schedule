package com.example.schedule.repository;

import com.example.schedule.entity.Student;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Integer> {

    List<Student> findByFullNameContainingIgnoreCase(String fullName, Sort sort);

    // Ученики, у которых ещё нет аккаунта (их список показывается при регистрации)
    @Query("select s from Student s "
            + "where not exists (select 1 from AppUser u where u.student.id = s.id) "
            + "order by s.fullName")
    List<Student> findWithoutAccount();
}
