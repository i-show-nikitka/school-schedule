package com.example.schedule;

import com.example.schedule.entity.AppUser;
import com.example.schedule.entity.Role;
import com.example.schedule.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class AppUserRepositoryTest {

    @Autowired
    private AppUserRepository appUserRepository;

    @Test
    void teacherUserIsLinkedToTeacher() {
        AppUser user = appUserRepository.findByUsername("ivanova").orElseThrow();

        assertEquals(Role.TEACHER, user.getRole());
        assertNotNull(user.getTeacher());
        assertTrue(user.getTeacher().getFullName().contains("Иванова"));
    }

    @Test
    void studentUserIsLinkedToStudent() {
        AppUser user = appUserRepository.findByUsername("student1").orElseThrow();

        assertEquals(Role.STUDENT, user.getRole());
        assertNotNull(user.getStudent());
    }

    @Test
    void adminHasNoTeacherOrStudent() {
        AppUser admin = appUserRepository.findByUsername("admin").orElseThrow();

        assertEquals(Role.ADMIN, admin.getRole());
        assertNull(admin.getTeacher());
        assertNull(admin.getStudent());
    }

    @Test
    void passwordsAreStoredAsBcryptHash() {
        for (AppUser user : appUserRepository.findAll()) {
            assertTrue(user.getPasswordHash().startsWith("$2a$"),
                    "Пароль хранится не в виде BCrypt-хэша: " + user.getUsername());
        }
    }

    @Test
    void unknownUserIsNotFound() {
        assertTrue(appUserRepository.findByUsername("no_such_user").isEmpty());
    }

    @Test
    void databaseForbidsSecondAccountForSameTeacher() {
        // у Ивановой уже есть аккаунт ivanova; ограничение uq_users_teacher не даст создать второй
        AppUser existing = appUserRepository.findByUsername("ivanova").orElseThrow();
        AppUser copy = new AppUser();
        copy.setUsername("ivanova_copy");
        copy.setPasswordHash(existing.getPasswordHash());
        copy.setRole(Role.TEACHER);
        copy.setTeacher(existing.getTeacher());

        assertThrows(DataIntegrityViolationException.class, () -> appUserRepository.saveAndFlush(copy));
        assertTrue(appUserRepository.findByUsername("ivanova_copy").isEmpty());
    }

    @Test
    void databaseForbidsSecondAccountForSameStudent() {
        AppUser existing = appUserRepository.findByUsername("student1").orElseThrow();
        AppUser copy = new AppUser();
        copy.setUsername("student1_copy");
        copy.setPasswordHash(existing.getPasswordHash());
        copy.setRole(Role.STUDENT);
        copy.setStudent(existing.getStudent());

        assertThrows(DataIntegrityViolationException.class, () -> appUserRepository.saveAndFlush(copy));
        assertTrue(appUserRepository.findByUsername("student1_copy").isEmpty());
    }
}
