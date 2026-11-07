package com.example.schedule;

import com.example.schedule.entity.AppUser;
import com.example.schedule.entity.Role;
import com.example.schedule.repository.AppUserRepository;
import com.example.schedule.service.AppUserDetailsService;
import com.example.schedule.service.UserAdminService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тесты входа. Проверка паролей идёт на тестовом пользователе, который создаётся
 * внутри транзакции и откатывается, поэтому пароли демо-аккаунтов в базе не важны.
 */
@SpringBootTest
@Transactional
class AuthenticationTest {

    @Autowired
    private AppUserDetailsService userDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AppUserRepository users;

    @Autowired
    private UserAdminService userAdminService;

    private AppUser createTestUser(String username, String rawPassword) {
        AppUser u = new AppUser();
        u.setUsername(username);
        u.setPasswordHash(passwordEncoder.encode(rawPassword));
        u.setRole(Role.DISPATCHER);
        return users.saveAndFlush(u);
    }

    @Test
    void teacherIsLoadedWithTeacherRole() {
        UserDetails user = userDetailsService.loadUserByUsername("ivanova");

        assertEquals("ivanova", user.getUsername());
        assertTrue(user.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_TEACHER")));
    }

    @Test
    void adminIsLoadedWithAdminRole() {
        UserDetails user = userDetailsService.loadUserByUsername("admin");

        assertTrue(user.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void correctPasswordMatchesHash() {
        createTestUser("auth_test_user", "password123");

        UserDetails user = userDetailsService.loadUserByUsername("auth_test_user");

        assertTrue(passwordEncoder.matches("password123", user.getPassword()));
    }

    @Test
    void wrongPasswordDoesNotMatchHash() {
        createTestUser("auth_test_user", "password123");

        UserDetails user = userDetailsService.loadUserByUsername("auth_test_user");

        assertFalse(passwordEncoder.matches("wrong_password", user.getPassword()));
    }

    @Test
    void changedPasswordWorksAndOldOneStops() {
        AppUser created = createTestUser("auth_test_user", "password123");

        userAdminService.resetPassword(created.getId(), "newpassword1", "newpassword1");

        UserDetails user = userDetailsService.loadUserByUsername("auth_test_user");
        assertTrue(passwordEncoder.matches("newpassword1", user.getPassword()));
        assertFalse(passwordEncoder.matches("password123", user.getPassword()));
    }

    @Test
    void unknownUserThrowsException() {
        assertThrows(UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("no_such_user"));
    }
}