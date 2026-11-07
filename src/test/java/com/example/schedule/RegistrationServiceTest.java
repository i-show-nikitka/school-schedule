package com.example.schedule;

import com.example.schedule.dto.RegisterForm;
import com.example.schedule.entity.AppUser;
import com.example.schedule.entity.Role;
import com.example.schedule.entity.Student;
import com.example.schedule.repository.AppUserRepository;
import com.example.schedule.repository.SchoolClassRepository;
import com.example.schedule.repository.StudentRepository;
import com.example.schedule.service.ReferenceDataException;
import com.example.schedule.service.RegistrationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class RegistrationServiceTest {

    private static final LocalDate BIRTH = LocalDate.of(2012, 5, 20);

    @Autowired
    RegistrationService service;

    @Autowired
    StudentRepository students;

    @Autowired
    SchoolClassRepository classes;

    @Autowired
    AppUserRepository users;

    @Autowired
    PasswordEncoder encoder;

    /** Новый ученик без аккаунта; создаётся внутри транзакции и откатывается после теста. */
    private Student newStudent() {
        Student s = new Student();
        s.setFullName("Тест Тестович Тестов");
        s.setBirthDate(BIRTH);
        s.setSchoolClass(classes.findAll().get(0));
        return students.saveAndFlush(s);
    }

    private RegisterForm form(Student s, LocalDate birth, String username, String password, String confirm) {
        RegisterForm f = new RegisterForm();
        f.setStudentId(s.getId());
        f.setBirthDate(birth);
        f.setUsername(username);
        f.setPassword(password);
        f.setConfirmPassword(confirm);
        return f;
    }

    @Test
    void newStudentIsInListAndStudentWithAccountIsNot() {
        Student s = newStudent();
        assertTrue(service.studentsWithoutAccount().stream().anyMatch(x -> x.getId().equals(s.getId())));

        Student withAccount = users.findByUsername("student1").orElseThrow().getStudent();
        assertFalse(service.studentsWithoutAccount().stream()
                .anyMatch(x -> x.getId().equals(withAccount.getId())));
    }

    @Test
    void registersStudentWithHashedPassword() {
        Student s = newStudent();
        AppUser u = service.register(form(s, BIRTH, "new_student", "password123", "password123"));

        assertEquals(Role.STUDENT, u.getRole());
        assertEquals(s.getId(), u.getStudent().getId());
        assertNotEquals("password123", u.getPasswordHash());
        assertTrue(encoder.matches("password123", u.getPasswordHash()));
    }

    @Test
    void registeredStudentDisappearsFromList() {
        Student s = newStudent();
        service.register(form(s, BIRTH, "new_student", "password123", "password123"));
        assertFalse(service.studentsWithoutAccount().stream().anyMatch(x -> x.getId().equals(s.getId())));
    }

    @Test
    void wrongBirthDateIsRejected() {
        Student s = newStudent();
        assertThrows(ReferenceDataException.class,
                () -> service.register(form(s, LocalDate.of(2000, 1, 1), "new_student", "password123", "password123")));
    }

    @Test
    void studentWhoAlreadyHasAccountIsRejected() {
        Student withAccount = users.findByUsername("student1").orElseThrow().getStudent();
        assertThrows(ReferenceDataException.class,
                () -> service.register(form(withAccount, withAccount.getBirthDate(),
                        "another_login", "password123", "password123")));
    }

    @Test
    void duplicateUsernameIsRejected() {
        Student s = newStudent();
        assertThrows(ReferenceDataException.class,
                () -> service.register(form(s, BIRTH, "admin", "password123", "password123")));
    }

    @Test
    void shortPasswordIsRejected() {
        Student s = newStudent();
        assertThrows(ReferenceDataException.class,
                () -> service.register(form(s, BIRTH, "new_student", "short", "short")));
    }

    @Test
    void differentPasswordsAreRejected() {
        Student s = newStudent();
        assertThrows(ReferenceDataException.class,
                () -> service.register(form(s, BIRTH, "new_student", "password123", "password456")));
    }
}