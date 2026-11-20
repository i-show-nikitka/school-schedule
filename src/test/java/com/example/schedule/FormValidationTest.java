package com.example.schedule;

import com.example.schedule.dto.ClassForm;
import com.example.schedule.dto.LessonForm;
import com.example.schedule.dto.RegisterForm;
import com.example.schedule.dto.RoomForm;
import com.example.schedule.dto.SubjectForm;
import com.example.schedule.dto.TeacherForm;
import com.example.schedule.dto.UserForm;
import com.example.schedule.entity.Role;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Проверка правил валидации полей форм (аннотации @NotBlank, @Size, @Min, @Max, @Pattern, @Email).
 * Тест не запускает Spring и базу данных: он создаёт проверяющий объект Validator
 * и сразу проверяет формы, поэтому работает быстро.
 */
class FormValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void start() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void stop() {
        factory.close();
    }

    /** Есть ли ошибка у поля с таким именем. */
    private static <T> boolean hasErrorOn(Set<ConstraintViolation<T>> errors, String field) {
        return errors.stream().anyMatch(e -> e.getPropertyPath().toString().equals(field));
    }

    // ---------- Кабинет ----------

    private RoomForm validRoom() {
        RoomForm f = new RoomForm();
        f.setNumber("101");
        f.setFloor(1);
        f.setCapacity(30);
        f.setRoomType("Обычный");
        return f;
    }

    @Test
    void roomForm_validData_noErrors() {
        assertTrue(validator.validate(validRoom()).isEmpty());
    }

    @Test
    void roomForm_blankNumber_error() {
        RoomForm f = validRoom();
        f.setNumber("   ");
        assertTrue(hasErrorOn(validator.validate(f), "number"));
    }

    @Test
    void roomForm_tooLongNumber_error() {
        RoomForm f = validRoom();
        f.setNumber("12345678901");
        assertTrue(hasErrorOn(validator.validate(f), "number"));
    }

    @Test
    void roomForm_floorOutOfRange_error() {
        RoomForm f = validRoom();
        f.setFloor(0);
        assertTrue(hasErrorOn(validator.validate(f), "floor"));
        f.setFloor(6);
        assertTrue(hasErrorOn(validator.validate(f), "floor"));
        f.setFloor(null);
        assertTrue(hasErrorOn(validator.validate(f), "floor"));
    }

    @Test
    void roomForm_floorBounds_ok() {
        RoomForm f = validRoom();
        f.setFloor(1);
        assertFalse(hasErrorOn(validator.validate(f), "floor"));
        f.setFloor(5);
        assertFalse(hasErrorOn(validator.validate(f), "floor"));
    }

    @Test
    void roomForm_capacityOutOfRange_error() {
        RoomForm f = validRoom();
        f.setCapacity(0);
        assertTrue(hasErrorOn(validator.validate(f), "capacity"));
        f.setCapacity(201);
        assertTrue(hasErrorOn(validator.validate(f), "capacity"));
    }

    @Test
    void roomForm_unknownType_error() {
        RoomForm f = validRoom();
        f.setRoomType("Космодром");
        assertTrue(hasErrorOn(validator.validate(f), "roomType"));
    }

    @Test
    void roomForm_emptyType_error() {
        RoomForm f = validRoom();
        f.setRoomType("");
        assertTrue(hasErrorOn(validator.validate(f), "roomType"));
    }

    // ---------- Класс ----------

    private ClassForm validClass() {
        ClassForm f = new ClassForm();
        f.setName("5А");
        f.setShift(1);
        return f;
    }

    @Test
    void classForm_validData_noErrors() {
        assertTrue(validator.validate(validClass()).isEmpty());
    }

    @Test
    void classForm_blankName_error() {
        ClassForm f = validClass();
        f.setName("");
        assertTrue(hasErrorOn(validator.validate(f), "name"));
    }

    @Test
    void classForm_tooLongName_error() {
        ClassForm f = validClass();
        f.setName("12345678901");
        assertTrue(hasErrorOn(validator.validate(f), "name"));
    }

    @Test
    void classForm_shiftOutOfRange_error() {
        ClassForm f = validClass();
        f.setShift(0);
        assertTrue(hasErrorOn(validator.validate(f), "shift"));
        f.setShift(3);
        assertTrue(hasErrorOn(validator.validate(f), "shift"));
        f.setShift(null);
        assertTrue(hasErrorOn(validator.validate(f), "shift"));
    }

    // ---------- Учитель ----------

    private TeacherForm validTeacher() {
        TeacherForm f = new TeacherForm();
        f.setFullName("Иванова Мария Сергеевна");
        f.setEmail("ivanova@school.local");
        f.setPhone("+7 900 000-00-01");
        return f;
    }

    @Test
    void teacherForm_validData_noErrors() {
        assertTrue(validator.validate(validTeacher()).isEmpty());
    }

    @Test
    void teacherForm_blankName_error() {
        TeacherForm f = validTeacher();
        f.setFullName(" ");
        assertTrue(hasErrorOn(validator.validate(f), "fullName"));
    }

    @Test
    void teacherForm_badEmail_error() {
        TeacherForm f = validTeacher();
        f.setEmail("это-не-почта");
        assertTrue(hasErrorOn(validator.validate(f), "email"));
    }

    @Test
    void teacherForm_emptyEmailAndPhone_allowed() {
        TeacherForm f = validTeacher();
        f.setEmail(null);
        f.setPhone(null);
        assertTrue(validator.validate(f).isEmpty());
    }

    @Test
    void teacherForm_tooLongPhone_error() {
        TeacherForm f = validTeacher();
        f.setPhone("1".repeat(31));
        assertTrue(hasErrorOn(validator.validate(f), "phone"));
    }

    // ---------- Предмет ----------

    @Test
    void subjectForm_blankName_error() {
        SubjectForm f = new SubjectForm();
        f.setName("");
        assertTrue(hasErrorOn(validator.validate(f), "name"));
    }

    @Test
    void subjectForm_tooLongName_error() {
        SubjectForm f = new SubjectForm();
        f.setName("а".repeat(81));
        assertTrue(hasErrorOn(validator.validate(f), "name"));
    }

    @Test
    void subjectForm_validName_noErrors() {
        SubjectForm f = new SubjectForm();
        f.setName("Математика");
        assertTrue(validator.validate(f).isEmpty());
    }

    // ---------- Урок ----------

    private LessonForm validLesson() {
        LessonForm f = new LessonForm();
        f.setClassId(1);
        f.setDayOfWeek(1);
        f.setLessonNumber(1);
        f.setSubjectId(1);
        f.setTeacherId(1);
        f.setRoomId(1);
        return f;
    }

    @Test
    void lessonForm_validData_noErrors() {
        assertTrue(validator.validate(validLesson()).isEmpty());
    }

    @Test
    void lessonForm_emptyChoices_errors() {
        LessonForm f = new LessonForm();
        Set<ConstraintViolation<LessonForm>> errors = validator.validate(f);
        assertTrue(hasErrorOn(errors, "classId"));
        assertTrue(hasErrorOn(errors, "dayOfWeek"));
        assertTrue(hasErrorOn(errors, "lessonNumber"));
        assertTrue(hasErrorOn(errors, "subjectId"));
        assertTrue(hasErrorOn(errors, "teacherId"));
        assertTrue(hasErrorOn(errors, "roomId"));
    }

    @Test
    void lessonForm_dayAndNumberOutOfRange_errors() {
        LessonForm f = validLesson();
        f.setDayOfWeek(6);
        f.setLessonNumber(7);
        Set<ConstraintViolation<LessonForm>> errors = validator.validate(f);
        assertTrue(hasErrorOn(errors, "dayOfWeek"));
        assertTrue(hasErrorOn(errors, "lessonNumber"));
    }

    // ---------- Регистрация ----------

    private RegisterForm validRegister() {
        RegisterForm f = new RegisterForm();
        f.setStudentId(1);
        f.setBirthDate(LocalDate.of(2014, 5, 17));
        f.setUsername("student.new_1");
        f.setPassword("password123");
        f.setConfirmPassword("password123");
        return f;
    }

    @Test
    void registerForm_validData_noErrors() {
        assertTrue(validator.validate(validRegister()).isEmpty());
    }

    @Test
    void registerForm_missingStudentAndBirthDate_errors() {
        RegisterForm f = validRegister();
        f.setStudentId(null);
        f.setBirthDate(null);
        Set<ConstraintViolation<RegisterForm>> errors = validator.validate(f);
        assertTrue(hasErrorOn(errors, "studentId"));
        assertTrue(hasErrorOn(errors, "birthDate"));
    }

    @Test
    void registerForm_badUsername_error() {
        RegisterForm f = validRegister();
        for (String bad : new String[]{"ab", "имя", "with space", "a;b", "<script>"}) {
            f.setUsername(bad);
            assertTrue(hasErrorOn(validator.validate(f), "username"), "Логин должен быть отклонён: " + bad);
        }
    }

    // ---------- Пользователь (админ) ----------

    @Test
    void userForm_validData_noErrors() {
        UserForm f = new UserForm();
        f.setUsername("teacher.new");
        f.setRole(Role.TEACHER);
        assertTrue(validator.validate(f).isEmpty());
    }

    @Test
    void userForm_noRoleAndBadUsername_errors() {
        UserForm f = new UserForm();
        f.setUsername("x");
        Set<ConstraintViolation<UserForm>> errors = validator.validate(f);
        assertTrue(hasErrorOn(errors, "role"));
        assertTrue(hasErrorOn(errors, "username"));
    }

    @Test
    void userForm_missingUsername_error() {
        // запрос без поля логина: раньше это приводило к NullPointerException в сервисе
        UserForm f = new UserForm();
        f.setRole(Role.DISPATCHER);
        assertTrue(hasErrorOn(validator.validate(f), "username"));
    }
}
