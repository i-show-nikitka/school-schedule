package com.example.schedule;

import com.example.schedule.dto.UserForm;
import com.example.schedule.entity.AppUser;
import com.example.schedule.entity.Role;
import com.example.schedule.repository.AppUserRepository;
import com.example.schedule.service.ReferenceDataException;
import com.example.schedule.service.UserAdminService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class UserAdminServiceTest {

    @Autowired
    UserAdminService service;

    @Autowired
    AppUserRepository users;

    @Autowired
    PasswordEncoder encoder;

    private UserForm form(String username, String password, Role role) {
        UserForm f = new UserForm();
        f.setUsername(username);
        f.setPassword(password);
        f.setRole(role);
        return f;
    }

    @Test
    void listsAllSeventeenDemoUsers() {
        assertEquals(17, service.findAll(null, "username", "asc").size());
    }

    @Test
    void searchFindsEightStudents() {
        assertEquals(8, service.findAll("student", "username", "asc").size());
    }

    @Test
    void unknownSortFieldFallsBackToUsername() {
        assertEquals(17, service.findAll(null, "id; drop table", "asc").size());
    }

    @Test
    void createsDispatcherWithHashedPassword() {
        AppUser u = service.create(form("zavuch2", "password123", Role.DISPATCHER));
        assertNotNull(u.getId());
        assertNotEquals("password123", u.getPasswordHash());
        assertTrue(encoder.matches("password123", u.getPasswordHash()));
        assertEquals(18, service.findAll(null, "username", "asc").size());
    }

    @Test
    void duplicateUsernameIsRejected() {
        assertThrows(ReferenceDataException.class,
                () -> service.create(form("admin", "password123", Role.DISPATCHER)));
    }

    @Test
    void shortPasswordIsRejected() {
        assertThrows(ReferenceDataException.class,
                () -> service.create(form("newuser", "short", Role.DISPATCHER)));
    }

    @Test
    void teacherRoleRequiresTeacher() {
        assertThrows(ReferenceDataException.class,
                () -> service.create(form("newteacher", "password123", Role.TEACHER)));
    }

    @Test
    void teacherWhoAlreadyHasAccountIsRejected() {
        UserForm f = form("ivanova2", "password123", Role.TEACHER);
        f.setTeacherId(1); // Иванова уже имеет аккаунт ivanova
        assertThrows(ReferenceDataException.class, () -> service.create(f));
    }

    @Test
    void resetPasswordChangesHash() {
        AppUser u = service.create(form("temp_user", "password123", Role.DISPATCHER));
        service.resetPassword(u.getId(), "newpassword1", "newpassword1");
        AppUser reloaded = users.findById(u.getId()).orElseThrow();
        assertTrue(encoder.matches("newpassword1", reloaded.getPasswordHash()));
    }

    @Test
    void cannotDeleteOwnAccountOrLastAdmin() {
        Integer adminId = users.findByUsername("admin").orElseThrow().getId();
        assertThrows(ReferenceDataException.class, () -> service.delete(adminId, "admin"));
        assertThrows(ReferenceDataException.class, () -> service.delete(adminId, "dispatcher"));
    }

    @Test
    void createdUserCanBeDeleted() {
        AppUser u = service.create(form("to_delete", "password123", Role.DISPATCHER));
        service.delete(u.getId(), "admin");
        assertEquals(17, service.findAll(null, "username", "asc").size());
    }
}