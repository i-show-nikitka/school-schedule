package com.example.schedule.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Authentication authentication, Model model) {
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .toList();

        model.addAttribute("username", authentication.getName());
        model.addAttribute("roles", roles);
        model.addAttribute("isTeacher", roles.contains("ROLE_TEACHER"));
        model.addAttribute("isStudent", roles.contains("ROLE_STUDENT"));
        model.addAttribute("isDispatcher",
                roles.contains("ROLE_DISPATCHER") || roles.contains("ROLE_ADMIN"));
        model.addAttribute("isAdmin", roles.contains("ROLE_ADMIN"));
        return "home";
    }
}