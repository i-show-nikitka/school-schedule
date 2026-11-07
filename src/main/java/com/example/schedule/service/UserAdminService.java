package com.example.schedule.service;

import com.example.schedule.dto.UserForm;
import com.example.schedule.entity.AppUser;
import com.example.schedule.entity.Role;
import com.example.schedule.entity.Student;
import com.example.schedule.entity.Teacher;
import com.example.schedule.repository.AppUserRepository;
import com.example.schedule.repository.StudentRepository;
import com.example.schedule.repository.TeacherRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class UserAdminService {

    private static final int MIN_PASSWORD_LENGTH = 8;

    // Белый список полей сортировки
    private static final Map<String, String> SORT_FIELDS = Map.of(
            "username", "username",
            "role", "role");

    private final AppUserRepository users;
    private final TeacherRepository teachers;
    private final StudentRepository students;
    private final PasswordEncoder encoder;

    public UserAdminService(AppUserRepository users, TeacherRepository teachers,
                            StudentRepository students, PasswordEncoder encoder) {
        this.users = users;
        this.teachers = teachers;
        this.students = students;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public List<AppUser> findAll(String search, String sort, String dir) {
        String field = SORT_FIELDS.getOrDefault(sort, "username");
        Sort order = "desc".equalsIgnoreCase(dir)
                ? Sort.by(field).descending() : Sort.by(field).ascending();
        String q = search == null ? "" : search.trim();
        return q.isEmpty() ? users.findAll(order) : users.findByUsernameContainingIgnoreCase(q, order);
    }

    @Transactional(readOnly = true)
    public List<Teacher> allTeachers() {
        return teachers.findAll(Sort.by("fullName"));
    }

    @Transactional(readOnly = true)
    public List<Student> allStudents() {
        return students.findAll(Sort.by("fullName"));
    }

    @Transactional(readOnly = true)
    public UserForm getForm(Integer id) {
        AppUser u = find(id);
        UserForm form = new UserForm();
        form.setUsername(u.getUsername());
        form.setRole(u.getRole());
        form.setTeacherId(u.getTeacher() == null ? null : u.getTeacher().getId());
        form.setStudentId(u.getStudent() == null ? null : u.getStudent().getId());
        return form;
    }

    @Transactional(readOnly = true)
    public String usernameOf(Integer id) {
        return find(id).getUsername();
    }

    @Transactional
    public AppUser create(UserForm form) {
        String username = form.getUsername().trim();
        if (users.existsByUsernameIgnoreCase(username)) {
            throw new ReferenceDataException("Логин «" + username + "» уже занят");
        }
        checkPassword(form.getPassword());

        AppUser u = new AppUser();
        u.setUsername(username);
        u.setPasswordHash(encoder.encode(form.getPassword()));
        applyRole(u, form, -1);
        return users.save(u);
    }

    @Transactional
    public AppUser update(Integer id, UserForm form) {
        AppUser u = find(id);
        if (u.getRole() == Role.ADMIN && form.getRole() != Role.ADMIN
                && users.countByRole(Role.ADMIN) <= 1) {
            throw new ReferenceDataException("Нельзя снять роль с последнего администратора");
        }
        applyRole(u, form, id);
        return users.save(u);
    }

    @Transactional
    public void resetPassword(Integer id, String newPassword, String confirmPassword) {
        AppUser u = find(id);
        checkPassword(newPassword);
        if (!newPassword.equals(confirmPassword)) {
            throw new ReferenceDataException("Пароли не совпадают");
        }
        u.setPasswordHash(encoder.encode(newPassword));
        users.save(u);
    }

    @Transactional
    public void delete(Integer id, String currentUsername) {
        AppUser u = find(id);
        if (u.getUsername().equalsIgnoreCase(currentUsername)) {
            throw new ReferenceDataException("Нельзя удалить свой собственный аккаунт");
        }
        if (u.getRole() == Role.ADMIN && users.countByRole(Role.ADMIN) <= 1) {
            throw new ReferenceDataException("Нельзя удалить последнего администратора");
        }
        users.deleteById(id);
    }

    // ---------- вспомогательные ----------

    private AppUser find(Integer id) {
        return users.findById(id)
                .orElseThrow(() -> new ReferenceDataException("Пользователь не найден"));
    }

    private void checkPassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new ReferenceDataException("Пароль не короче " + MIN_PASSWORD_LENGTH + " символов");
        }
    }

    /** Роль и привязка должны соответствовать ограничению в БД (chk_user_role_ref). */
    private void applyRole(AppUser u, UserForm form, Integer excludeId) {
        Role role = form.getRole();
        Teacher teacher = null;
        Student student = null;

        if (role == Role.TEACHER) {
            if (form.getTeacherId() == null) {
                throw new ReferenceDataException("Для роли TEACHER выберите учителя");
            }
            teacher = teachers.findById(form.getTeacherId())
                    .orElseThrow(() -> new ReferenceDataException("Учитель не найден"));
            if (users.countByTeacher(teacher.getId(), excludeId) > 0) {
                throw new ReferenceDataException("У этого учителя уже есть аккаунт");
            }
        } else if (role == Role.STUDENT) {
            if (form.getStudentId() == null) {
                throw new ReferenceDataException("Для роли STUDENT выберите ученика");
            }
            student = students.findById(form.getStudentId())
                    .orElseThrow(() -> new ReferenceDataException("Ученик не найден"));
            if (users.countByStudent(student.getId(), excludeId) > 0) {
                throw new ReferenceDataException("У этого ученика уже есть аккаунт");
            }
        }

        u.setRole(role);
        u.setTeacher(teacher);
        u.setStudent(student);
    }
}