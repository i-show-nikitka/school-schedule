package com.example.schedule.service;

import com.example.schedule.dto.RegisterForm;
import com.example.schedule.entity.AppUser;
import com.example.schedule.entity.Role;
import com.example.schedule.entity.Student;
import com.example.schedule.repository.AppUserRepository;
import com.example.schedule.repository.StudentRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Самостоятельная регистрация ученика. Учителей и диспетчеров создаёт только администратор. */
@Service
public class RegistrationService {

    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final String LOGIN_REGEX = "[A-Za-z0-9_.]{3,50}";

    private final AppUserRepository users;
    private final StudentRepository students;
    private final PasswordEncoder encoder;

    public RegistrationService(AppUserRepository users, StudentRepository students, PasswordEncoder encoder) {
        this.users = users;
        this.students = students;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public List<Student> studentsWithoutAccount() {
        return students.findWithoutAccount();
    }

    @Transactional
    public AppUser register(RegisterForm form) {
        String username = form.getUsername() == null ? "" : form.getUsername().trim();
        if (!username.matches(LOGIN_REGEX)) {
            throw new ReferenceDataException("Логин: от 3 до 50 символов, латинские буквы, цифры, точка и _");
        }
        if (form.getStudentId() == null) {
            throw new ReferenceDataException("Выберите себя из списка");
        }
        Student student = students.findById(form.getStudentId())
                .orElseThrow(() -> new ReferenceDataException("Ученик не найден"));

        // Подтверждение личности: дата рождения должна совпасть с данными школы
        if (student.getBirthDate() == null || !student.getBirthDate().equals(form.getBirthDate())) {
            throw new ReferenceDataException("Дата рождения не совпадает с данными школы");
        }
        if (users.countByStudent(student.getId(), -1) > 0) {
            throw new ReferenceDataException("У этого ученика уже есть аккаунт");
        }
        if (users.existsByUsernameIgnoreCase(username)) {
            throw new ReferenceDataException("Логин «" + username + "» уже занят");
        }
        String password = form.getPassword();
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new ReferenceDataException("Пароль не короче " + MIN_PASSWORD_LENGTH + " символов");
        }
        if (!password.equals(form.getConfirmPassword())) {
            throw new ReferenceDataException("Пароли не совпадают");
        }

        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPasswordHash(encoder.encode(password));
        user.setRole(Role.STUDENT);
        user.setStudent(student);
        return users.save(user);
    }
}