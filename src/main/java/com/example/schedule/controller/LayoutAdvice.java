package com.example.schedule.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Добавляет во все страницы имя вошедшего пользователя и его роль по-русски.
 * Эти данные использует общая шапка (templates/fragments.html).
 */
@ControllerAdvice
public class LayoutAdvice {

    private boolean loggedIn(Authentication a) {
        return a != null && a.isAuthenticated() && !(a instanceof AnonymousAuthenticationToken);
    }

    @ModelAttribute("currentUser")
    public String currentUser(Authentication authentication) {
        return loggedIn(authentication) ? authentication.getName() : null;
    }

    @ModelAttribute("currentRole")
    public String currentRole(Authentication authentication) {
        if (!loggedIn(authentication)) {
            return null;
        }
        Set<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
        if (roles.contains("ROLE_ADMIN")) {
            return "Администратор";
        }
        if (roles.contains("ROLE_DISPATCHER")) {
            return "Диспетчер";
        }
        if (roles.contains("ROLE_TEACHER")) {
            return "Учитель";
        }
        if (roles.contains("ROLE_STUDENT")) {
            return "Ученик";
        }
        return "Пользователь";
    }
}
