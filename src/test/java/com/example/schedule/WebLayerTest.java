package com.example.schedule;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Тесты веб-слоя: страницы открываются под нужными ролями, чужие роли получают 403,
 * а запросы с SQL-инъекцией и скриптами обрабатываются безопасно.
 * Каждый тест выполняется в транзакции и откатывается, поэтому база не меняется.
 */
@SpringBootTest
@Transactional
class WebLayerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    private final RequestPostProcessor admin = user("admin").roles("ADMIN");
    private final RequestPostProcessor dispatcher = user("dispatcher").roles("DISPATCHER");
    private final RequestPostProcessor teacher = user("ivanova").roles("TEACHER");
    private final RequestPostProcessor student = user("student1").roles("STUDENT");

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    /** Открывает страницу под пользователем и возвращает её HTML. */
    private String html(String url, RequestPostProcessor who) throws Exception {
        MvcResult r = mvc.perform(get(url).with(who)).andExpect(status().isOk()).andReturn();
        return r.getResponse().getContentAsString();
    }

    // ---------- Открытые страницы ----------

    @Test
    void loginPageIsOpenForEveryone() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk());
    }

    @Test
    void registerPageIsOpenForEveryone() throws Exception {
        mvc.perform(get("/register")).andExpect(status().isOk());
    }

    @Test
    void aboutPageIsOpenForEveryone() throws Exception {
        String page = mvc.perform(get("/about")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(page.contains("Лазарев Никита"));
    }

    @Test
    void styleSheetIsOpenWithoutLogin() throws Exception {
        mvc.perform(get("/css/style.css")).andExpect(status().isOk());
    }

    // ---------- Доступ по ролям ----------

    @Test
    void anonymousIsRedirectedToLogin() throws Exception {
        MvcResult r = mvc.perform(get("/dispatcher/rooms")).andExpect(status().is3xxRedirection()).andReturn();
        assertTrue(r.getResponse().getHeader("Location").contains("/login"));
    }

    @Test
    void studentCannotOpenDispatcherPages() throws Exception {
        mvc.perform(get("/dispatcher/rooms").with(student)).andExpect(status().isForbidden());
        mvc.perform(get("/dispatcher/stats").with(student)).andExpect(status().isForbidden());
    }

    @Test
    void studentCannotOpenAdminPages() throws Exception {
        mvc.perform(get("/admin/users").with(student)).andExpect(status().isForbidden());
    }

    @Test
    void teacherCannotOpenStudentSchedule() throws Exception {
        mvc.perform(get("/student/schedule").with(teacher)).andExpect(status().isForbidden());
    }

    @Test
    void dispatcherCannotOpenAdminPages() throws Exception {
        mvc.perform(get("/admin/users").with(dispatcher)).andExpect(status().isForbidden());
    }

    @Test
    void unknownPageGivesNotFound() throws Exception {
        mvc.perform(get("/takoy-stranicy-net").with(admin)).andExpect(status().isNotFound());
    }

    // ---------- Главная и шапка ----------

    @Test
    void homeShowsRussianRoleInHeader() throws Exception {
        assertTrue(html("/", student).contains("Ученик"));
        assertTrue(html("/", teacher).contains("Учитель"));
        assertTrue(html("/", dispatcher).contains("Диспетчер"));
        assertTrue(html("/", admin).contains("Администратор"));
    }

    @Test
    void homeDoesNotShowTechnicalRoleName() throws Exception {
        assertFalse(html("/", student).contains("ROLE_STUDENT"));
    }

    // ---------- Расписания ----------

    @Test
    void teacherSeesOwnSchedule() throws Exception {
        String page = html("/teacher/schedule", teacher);
        assertTrue(page.contains("каб."));
    }

    @Test
    void studentSeesClassSchedule() throws Exception {
        String page = html("/student/schedule", student);
        assertTrue(page.contains("Расписание класса"));
    }

    // ---------- Страницы диспетчера ----------

    @Test
    void dispatcherOpensAllListPages() throws Exception {
        for (String url : List.of("/dispatcher/rooms", "/dispatcher/teachers", "/dispatcher/subjects",
                "/dispatcher/classes", "/dispatcher/lessons", "/dispatcher/stats")) {
            mvc.perform(get(url).with(dispatcher)).andExpect(status().isOk());
        }
    }

    @Test
    void dispatcherOpensAddForms() throws Exception {
        for (String url : List.of("/dispatcher/rooms/new", "/dispatcher/teachers/new",
                "/dispatcher/subjects/new", "/dispatcher/classes/new", "/dispatcher/lessons/new")) {
            mvc.perform(get(url).with(dispatcher)).andExpect(status().isOk());
        }
    }

    @Test
    void adminOpensDispatcherPagesAndUsers() throws Exception {
        mvc.perform(get("/dispatcher/rooms").with(admin)).andExpect(status().isOk());
        mvc.perform(get("/admin/users").with(admin)).andExpect(status().isOk());
        mvc.perform(get("/admin/users/new").with(admin)).andExpect(status().isOk());
    }

    @Test
    void everyUserOpensPasswordChangePage() throws Exception {
        mvc.perform(get("/account/password").with(student)).andExpect(status().isOk());
    }

    // ---------- Формы: проверка полей и добавление ----------

    @Test
    void invalidRoomFormShowsErrorMessage() throws Exception {
        String page = mvc.perform(post("/dispatcher/rooms/new").with(dispatcher).with(csrf())
                        .param("number", "999").param("floor", "9")
                        .param("capacity", "30").param("roomType", "Обычный"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(page.contains("Этаж от 1 до 5"));
    }

    @Test
    void validSubjectIsAddedAndShownInList() throws Exception {
        mvc.perform(post("/dispatcher/subjects/new").with(dispatcher).with(csrf())
                        .param("name", "Тестовый предмет веб-слоя"))
                .andExpect(status().is3xxRedirection());

        String list = html("/dispatcher/subjects?q=Тестовый", dispatcher);
        assertTrue(list.contains("Тестовый предмет веб-слоя"));
    }

    @Test
    void emptySubjectNameIsRejected() throws Exception {
        String page = mvc.perform(post("/dispatcher/subjects/new").with(dispatcher).with(csrf())
                        .param("name", ""))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(page.contains("Введите название предмета"));
    }

    // ---------- Защита: CSRF, SQL-инъекции, XSS ----------

    @Test
    void postWithoutCsrfTokenIsForbidden() throws Exception {
        mvc.perform(post("/dispatcher/subjects/new").with(dispatcher).param("name", "Без токена"))
                .andExpect(status().isForbidden());
    }

    @Test
    void sqlInjectionInSearchFindsNothingAndDoesNotBreak() throws Exception {
        MvcResult r = mvc.perform(get("/dispatcher/rooms").with(dispatcher)
                        .param("q", "' OR '1'='1"))
                .andExpect(status().isOk()).andReturn();
        List<?> rooms = (List<?>) r.getModelAndView().getModel().get("rooms");
        assertNotNull(rooms);
        assertEquals(0, rooms.size(), "Строка с кавычками должна искаться как обычный текст");
    }

    @Test
    void sqlInjectionWithDropTableDoesNotDeleteData() throws Exception {
        mvc.perform(get("/dispatcher/rooms").with(dispatcher)
                .param("q", "'; DROP TABLE rooms; --")).andExpect(status().isOk());

        MvcResult r = mvc.perform(get("/dispatcher/rooms").with(dispatcher)).andExpect(status().isOk()).andReturn();
        List<?> rooms = (List<?>) r.getModelAndView().getModel().get("rooms");
        assertEquals(8, rooms.size(), "Таблица кабинетов должна остаться нетронутой");
    }

    @Test
    void sortParameterIsCheckedAgainstWhitelist() throws Exception {
        MvcResult r = mvc.perform(get("/dispatcher/rooms").with(dispatcher)
                        .param("sort", "number; DROP TABLE rooms").param("dir", "asc; --"))
                .andExpect(status().isOk()).andReturn();
        List<?> rooms = (List<?>) r.getModelAndView().getModel().get("rooms");
        assertEquals(8, rooms.size());
    }

    @Test
    void scriptInSubjectNameIsEscapedOnPage() throws Exception {
        mvc.perform(post("/dispatcher/subjects/new").with(dispatcher).with(csrf())
                        .param("name", "<script>alert(1)</script>"))
                .andExpect(status().is3xxRedirection());

        String list = html("/dispatcher/subjects?q=script", dispatcher);
        assertTrue(list.contains("&lt;script&gt;alert(1)&lt;/script&gt;"), "Скрипт должен выводиться как текст");
        assertFalse(list.contains("<script>alert(1)"), "Рабочего тега script на странице быть не должно");
    }

    @Test
    void scriptInSearchFieldIsEscapedOnPage() throws Exception {
        String list = html("/dispatcher/subjects?q=%3Cscript%3Ealert(2)%3C/script%3E", dispatcher);
        assertFalse(list.contains("<script>alert(2)"));
    }
}
