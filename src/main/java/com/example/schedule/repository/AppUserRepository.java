package com.example.schedule.repository;

import com.example.schedule.entity.AppUser;
import com.example.schedule.entity.Role;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Integer> {

    Optional<AppUser> findByUsername(String username);

    List<AppUser> findByUsernameContainingIgnoreCase(String username, Sort sort);

    boolean existsByUsernameIgnoreCase(String username);

    long countByRole(Role role);

    // Сколько аккаунтов уже привязано к учителю (кроме аккаунта excludeId; для нового передаём -1)
    @Query("select count(u) from AppUser u where u.teacher.id = :teacherId and u.id <> :excludeId")
    long countByTeacher(@Param("teacherId") Integer teacherId, @Param("excludeId") Integer excludeId);

    @Query("select count(u) from AppUser u where u.student.id = :studentId and u.id <> :excludeId")
    long countByStudent(@Param("studentId") Integer studentId, @Param("excludeId") Integer excludeId);
}