package com.example.schedule;

import com.example.schedule.entity.AppUser;
import com.example.schedule.entity.Role;
import com.example.schedule.repository.AppUserRepository;
import com.example.schedule.service.AccountService;
import com.example.schedule.service.ReferenceDataException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class AccountServiceTest {

    @Autowired
    AccountService service;

    @Autowired
    AppUserRepository users;

    @Autowired
    PasswordEncoder encoder;

    private AppUser createUser() {
        AppUser u = new AppUser();
        u.setUsername("acc_test_user");
        u.setPasswordHash(encoder.encode("password123"));
        u.setRole(Role.DISPATCHER);
        return users.saveAndFlush(u);
    }

    @Test
    void wrongCurrentPasswordIsRejected() {
        createUser();
        assertThrows(ReferenceDataException.class,
                () -> service.changeOwnPassword("acc_test_user", "wrong_one", "newpassword1", "newpassword1"));
    }

    @Test
    void shortNewPasswordIsRejected() {
        createUser();
        assertThrows(ReferenceDataException.class,
                () -> service.changeOwnPassword("acc_test_user", "password123", "short", "short"));
    }

    @Test
    void differentConfirmationIsRejected() {
        createUser();
        assertThrows(ReferenceDataException.class,
                () -> service.changeOwnPassword("acc_test_user", "password123", "newpassword1", "newpassword2"));
    }

    @Test
    void sameAsCurrentPasswordIsRejected() {
        createUser();
        assertThrows(ReferenceDataException.class,
                () -> service.changeOwnPassword("acc_test_user", "password123", "password123", "password123"));
    }

    @Test
    void successfulChangeReplacesHash() {
        AppUser u = createUser();
        service.changeOwnPassword("acc_test_user", "password123", "newpassword1", "newpassword1");

        AppUser reloaded = users.findById(u.getId()).orElseThrow();
        assertTrue(encoder.matches("newpassword1", reloaded.getPasswordHash()));
        assertFalse(encoder.matches("password123", reloaded.getPasswordHash()));
    }

    @Test
    void unknownUserIsRejected() {
        assertThrows(ReferenceDataException.class,
                () -> service.changeOwnPassword("no_such_user", "a", "newpassword1", "newpassword1"));
    }
}