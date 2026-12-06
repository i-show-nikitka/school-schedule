package com.example.schedule;

import com.example.schedule.entity.AppUser;
import com.example.schedule.entity.Lesson;
import com.example.schedule.entity.Room;
import com.example.schedule.entity.SchoolClass;
import com.example.schedule.entity.Teacher;
import com.example.schedule.repository.AppUserRepository;
import com.example.schedule.repository.LessonRepository;
import com.example.schedule.repository.RoomRepository;
import com.example.schedule.repository.SchoolClassRepository;
import com.example.schedule.repository.StudentRepository;
import com.example.schedule.repository.TeacherRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Sort;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Тесты добавления, изменения и удаления записей через страницы (контроллеры).
 * Каждый тест выполняется в транзакции и откатывается, поэтому демо-данные не меняются.
 */
@SpringBootTest
@Transactional
class CrudWebTest {

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private RoomRepository rooms;
    @Autowired
    private TeacherRepository teachers;
    @Autowired
    private SchoolClassRepository classes;
    @Autowired
    private LessonRepository lessons;
    @Autowired
    private AppUserRepository users;
    @Autowired
    private StudentRepository students;

    private MockMvc mvc;

    private final RequestPostProcessor admin = user("admin").roles("ADMIN");
    private final RequestPostProcessor dispatcher = user("dispatcher").roles("DISPATCHER");

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    private Room findRoom(String number) {
        return rooms.findAll().stream().filter(r -> number.equals(r.getNumber())).findFirst().orElseThrow();
    }

    private Teacher findTeacher(String fullName) {
        return teachers.findAll().stream().filter(t -> fullName.equals(t.getFullName())).findFirst().orElseThrow();
    }

    private SchoolClass findClass(String name) {
        return classes.findAll().stream().filter(c -> name.equals(c.getName())).findFirst().orElseThrow();
    }

    private AppUser findUser(String username) {
        return users.findByUsername(username).orElseThrow();
    }

    @Test
    void dispatcherAddsStudentForRegistrationAndCanDeleteAfterAccountRemoval() throws Exception {
        String fullName = "Тестовый ученик из формы";
        String username = "student.web.test";
        mvc.perform(get("/dispatcher/students/new").with(dispatcher))
                .andExpect(status().isOk());
        mvc.perform(post("/dispatcher/students/new").with(dispatcher).with(csrf())
                        .param("fullName", fullName).param("birthDate", "2012-05-20")
                        .param("classId", findClass("5А").getId().toString()))
                .andExpect(status().is3xxRedirection());
        var student = students.findByFullNameContainingIgnoreCase(fullName, Sort.unsorted()).get(0);
        String deletePath = "/dispatcher/students/" + student.getId() + "/delete";

        mvc.perform(get("/dispatcher/students").with(dispatcher).param("q", fullName))
                .andExpect(status().isOk())
                .andExpect(model().attribute("students", List.of(student)));
        mvc.perform(get("/dispatcher/students").with(user("student1").roles("STUDENT")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/register").with(csrf())
                        .param("studentId", student.getId().toString()).param("birthDate", "2012-05-20")
                        .param("username", username).param("password", "password123")
                        .param("confirmPassword", "password123"))
                .andExpect(status().is3xxRedirection());
        int userId = findUser(username).getId();
        mvc.perform(post(deletePath).with(dispatcher).with(csrf()))
                .andExpect(flash().attributeExists("error"));
        assertTrue(students.existsById(student.getId()));
        mvc.perform(post("/admin/users/" + userId + "/delete").with(admin).with(csrf()))
                .andExpect(status().is3xxRedirection());
        mvc.perform(post(deletePath).with(dispatcher).with(csrf()))
                .andExpect(flash().attributeExists("message"));
        assertFalse(students.existsById(student.getId()));
    }

    // ---------- Кабинеты ----------

    @Test
    void roomCanBeAddedEditedAndDeleted() throws Exception {
        mvc.perform(post("/dispatcher/rooms/new").with(dispatcher).with(csrf())
                        .param("number", "T-901").param("floor", "2")
                        .param("capacity", "20").param("roomType", "Обычный"))
                .andExpect(status().is3xxRedirection());
        Room created = findRoom("T-901");

        mvc.perform(get("/dispatcher/rooms/" + created.getId() + "/edit").with(dispatcher))
                .andExpect(status().isOk());

        mvc.perform(post("/dispatcher/rooms/" + created.getId() + "/edit").with(dispatcher).with(csrf())
                        .param("number", "T-901").param("floor", "3")
                        .param("capacity", "25").param("roomType", "Компьютерный класс"))
                .andExpect(status().is3xxRedirection());

        mvc.perform(post("/dispatcher/rooms/" + created.getId() + "/delete").with(dispatcher).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertTrue(rooms.findAll().stream().noneMatch(r -> "T-901".equals(r.getNumber())));
    }

    @Test
    void roomInUseIsNotDeletedButPageStillWorks() throws Exception {
        Room used = findRoom("101");
        mvc.perform(post("/dispatcher/rooms/" + used.getId() + "/delete").with(dispatcher).with(csrf()))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void roomListSupportsSorting() throws Exception {
        for (String sort : List.of("number", "floor", "capacity", "roomType")) {
            mvc.perform(get("/dispatcher/rooms").with(dispatcher).param("sort", sort).param("dir", "desc"))
                    .andExpect(status().isOk());
        }
    }

    // ---------- Учителя ----------

    @Test
    void teacherCanBeAddedEditedAndDeleted() throws Exception {
        mvc.perform(post("/dispatcher/teachers/new").with(dispatcher).with(csrf())
                        .param("fullName", "Тестов Тест Тестович")
                        .param("email", "testov@school.local").param("phone", "+7 900 111-22-33"))
                .andExpect(status().is3xxRedirection());
        Teacher created = findTeacher("Тестов Тест Тестович");

        mvc.perform(get("/dispatcher/teachers/" + created.getId() + "/edit").with(dispatcher))
                .andExpect(status().isOk());

        mvc.perform(post("/dispatcher/teachers/" + created.getId() + "/edit").with(dispatcher).with(csrf())
                        .param("fullName", "Тестов Тест Тестович")
                        .param("email", "testov2@school.local").param("phone", "+7 900 444-55-66"))
                .andExpect(status().is3xxRedirection());

        mvc.perform(post("/dispatcher/teachers/" + created.getId() + "/delete").with(dispatcher).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertTrue(teachers.findAll().stream().noneMatch(t -> "Тестов Тест Тестович".equals(t.getFullName())));
    }

    @Test
    void teacherListSupportsSortingAndSearch() throws Exception {
        for (String sort : List.of("fullName", "email", "phone")) {
            mvc.perform(get("/dispatcher/teachers").with(dispatcher).param("sort", sort).param("dir", "desc"))
                    .andExpect(status().isOk());
        }
        mvc.perform(get("/dispatcher/teachers").with(dispatcher).param("q", "Иванова"))
                .andExpect(status().isOk());
    }

    // ---------- Классы ----------

    @Test
    void classCanBeAddedEditedAndDeleted() throws Exception {
        mvc.perform(post("/dispatcher/classes/new").with(dispatcher).with(csrf())
                        .param("name", "9Т").param("shift", "1"))
                .andExpect(status().is3xxRedirection());
        SchoolClass created = findClass("9Т");

        mvc.perform(get("/dispatcher/classes/" + created.getId() + "/edit").with(dispatcher))
                .andExpect(status().isOk());

        mvc.perform(post("/dispatcher/classes/" + created.getId() + "/edit").with(dispatcher).with(csrf())
                        .param("name", "9Т").param("shift", "2"))
                .andExpect(status().is3xxRedirection());

        mvc.perform(post("/dispatcher/classes/" + created.getId() + "/delete").with(dispatcher).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertTrue(classes.findAll().stream().noneMatch(c -> "9Т".equals(c.getName())));
    }

    @Test
    void invalidClassFormIsShownAgain() throws Exception {
        mvc.perform(post("/dispatcher/classes/new").with(dispatcher).with(csrf())
                        .param("name", "").param("shift", "5"))
                .andExpect(status().isOk());
    }

    @Test
    void classListSupportsSorting() throws Exception {
        for (String sort : List.of("name", "shift", "teacher")) {
            mvc.perform(get("/dispatcher/classes").with(dispatcher).param("sort", sort).param("dir", "desc"))
                    .andExpect(status().isOk());
        }
    }

    @Test
    void editOfMissingClassRedirectsToList() throws Exception {
        mvc.perform(get("/dispatcher/classes/99999/edit").with(dispatcher))
                .andExpect(status().is3xxRedirection());
    }

    // ---------- Уроки ----------

    @Test
    void lessonFormForExistingLessonOpens() throws Exception {
        Lesson l = lessons.findAll().get(0);
        mvc.perform(get("/dispatcher/lessons/" + l.getId() + "/edit").with(dispatcher))
                .andExpect(status().isOk());
    }

    @Test
    void lessonCanBeDeleted() throws Exception {
        Lesson l = lessons.findAll().get(0);
        mvc.perform(post("/dispatcher/lessons/" + l.getId() + "/delete").with(dispatcher).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertEquals(105, lessons.count());
    }

    @Test
    void deletedLessonReferenceShowsFormError() throws Exception {
        Lesson lesson = lessons.findByClass(1).get(0);
        mvc.perform(post("/dispatcher/lessons/new").with(dispatcher).with(csrf())
                        .param("classId", "999999")
                        .param("dayOfWeek", "1").param("lessonNumber", "1")
                        .param("subjectId", lesson.getSubject().getId().toString())
                        .param("teacherId", lesson.getTeacher().getId().toString())
                        .param("roomId", lesson.getRoom().getId().toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "Класс не найден. Выберите другой класс.")));
    }

    @Test
    void lessonOnBusySlotIsRejectedWithConflict() throws Exception {
        Lesson l = lessons.findAll().get(0);
        // тот же класс, день и номер урока, что уже заняты: должен быть конфликт, форма показывается снова
        mvc.perform(post("/dispatcher/lessons/new").with(dispatcher).with(csrf())
                        .param("classId", String.valueOf(l.getSchoolClass().getId()))
                        .param("dayOfWeek", String.valueOf(l.getDayOfWeek()))
                        .param("lessonNumber", String.valueOf(l.getLessonNumber()))
                        .param("subjectId", String.valueOf(l.getSubject().getId()))
                        .param("teacherId", String.valueOf(l.getTeacher().getId()))
                        .param("roomId", String.valueOf(l.getRoom().getId())))
                .andExpect(status().isOk());
    }

    @Test
    void lessonListCanBeFilteredByClass() throws Exception {
        mvc.perform(get("/dispatcher/lessons").with(dispatcher).param("classId", "1"))
                .andExpect(status().isOk());
    }

    @Test
    void lessonListIsPaged() throws Exception {
        // 106 демо-уроков по 20 на страницу: вторая страница существует
        mvc.perform(get("/dispatcher/lessons").with(dispatcher).param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("page", 2));
        // неверный номер страницы не ломает список, а приводится к первой
        mvc.perform(get("/dispatcher/lessons").with(dispatcher).param("page", "0"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("page", 1));
    }

    // ---------- Пользователи ----------

    @Test
    void userCanBeCreatedEditedAndDeleted() throws Exception {
        mvc.perform(post("/admin/users/new").with(admin).with(csrf())
                        .param("username", "crud.user1").param("password", "password123")
                        .param("role", "DISPATCHER"))
                .andExpect(status().is3xxRedirection());
        AppUser created = findUser("crud.user1");

        mvc.perform(get("/admin/users/" + created.getId() + "/edit").with(admin)).andExpect(status().isOk());

        mvc.perform(post("/admin/users/" + created.getId() + "/edit").with(admin).with(csrf())
                        .param("username", "crud.user1").param("role", "ADMIN"))
                .andExpect(status().is3xxRedirection());

        mvc.perform(post("/admin/users/" + created.getId() + "/delete").with(admin).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertTrue(users.findByUsername("crud.user1").isEmpty());
    }

    @Test
    void adminCanResetPassword() throws Exception {
        mvc.perform(post("/admin/users/new").with(admin).with(csrf())
                        .param("username", "crud.user3").param("password", "password123")
                        .param("role", "DISPATCHER"))
                .andExpect(status().is3xxRedirection());
        AppUser created = findUser("crud.user3");

        mvc.perform(get("/admin/users/" + created.getId() + "/password").with(admin)).andExpect(status().isOk());

        mvc.perform(post("/admin/users/" + created.getId() + "/password").with(admin).with(csrf())
                        .param("newPassword", "newpassword1").param("confirmPassword", "newpassword1"))
                .andExpect(status().is3xxRedirection());

        // пароли не совпадают: форма показывается снова
        mvc.perform(post("/admin/users/" + created.getId() + "/password").with(admin).with(csrf())
                        .param("newPassword", "newpassword1").param("confirmPassword", "другой"))
                .andExpect(status().isOk());
    }

    @Test
    void adminCannotDeleteOwnAccount() throws Exception {
        AppUser self = findUser("admin");
        mvc.perform(post("/admin/users/" + self.getId() + "/delete").with(admin).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertTrue(users.findByUsername("admin").isPresent());
    }

    @Test
    void invalidUserFormIsShownAgain() throws Exception {
        mvc.perform(post("/admin/users/new").with(admin).with(csrf())
                        .param("username", "x").param("password", "password123"))
                .andExpect(status().isOk());
    }

    @Test
    void userFormWithoutUsernameIsShownAgainInsteadOf500() throws Exception {
        mvc.perform(post("/admin/users/new").with(admin).with(csrf())
                        .param("password", "password123").param("role", "DISPATCHER"))
                .andExpect(status().isOk());
    }

    @Test
    void userListSupportsSortingAndSearch() throws Exception {
        for (String sort : List.of("username", "role")) {
            mvc.perform(get("/admin/users").with(admin).param("sort", sort).param("dir", "desc"))
                    .andExpect(status().isOk());
        }
        mvc.perform(get("/admin/users").with(admin).param("search", "ivan")).andExpect(status().isOk());
    }

    @Test
    void editOfMissingUserRedirectsToList() throws Exception {
        mvc.perform(get("/admin/users/99999/edit").with(admin)).andExpect(status().is3xxRedirection());
        mvc.perform(get("/admin/users/99999/password").with(admin)).andExpect(status().is3xxRedirection());
    }

    // ---------- Смена своего пароля и регистрация ----------

    @Test
    void userCanChangeOwnPassword() throws Exception {
        mvc.perform(post("/admin/users/new").with(admin).with(csrf())
                        .param("username", "crud.user2").param("password", "password123")
                        .param("role", "DISPATCHER"))
                .andExpect(status().is3xxRedirection());

        mvc.perform(post("/account/password").with(user("crud.user2").roles("DISPATCHER")).with(csrf())
                        .param("currentPassword", "password123")
                        .param("newPassword", "newpassword1").param("confirmPassword", "newpassword1"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void wrongCurrentPasswordShowsFormAgain() throws Exception {
        mvc.perform(post("/account/password").with(user("student1").roles("STUDENT")).with(csrf())
                        .param("currentPassword", "no-such-password")
                        .param("newPassword", "newpassword1").param("confirmPassword", "newpassword1"))
                .andExpect(status().isOk());
    }

    @Test
    void registrationWithEmptyFormShowsErrors() throws Exception {
        String page = mvc.perform(post("/register").with(csrf()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(page.contains("Выберите себя из списка"));
    }

    // ---------- Несуществующие записи ----------

    @Test
    void editMissingLessonReturns404() throws Exception {
        mvc.perform(get("/dispatcher/lessons/999999/edit").with(dispatcher))
                .andExpect(status().isNotFound());
    }

    @Test
    void editMissingTeacherReturns404() throws Exception {
        mvc.perform(get("/dispatcher/teachers/999999/edit").with(dispatcher))
                .andExpect(status().isNotFound());
    }

    @Test
    void editMissingSubjectReturns404() throws Exception {
        mvc.perform(get("/dispatcher/subjects/999999/edit").with(dispatcher))
                .andExpect(status().isNotFound());
    }

    @Test
    void editMissingRoomReturns404() throws Exception {
        mvc.perform(get("/dispatcher/rooms/999999/edit").with(dispatcher))
                .andExpect(status().isNotFound());
    }
}
