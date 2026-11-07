package com.example.schedule.controller;

import com.example.schedule.dto.RegisterForm;
import com.example.schedule.service.ReferenceDataException;
import com.example.schedule.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/register")
public class RegisterController {

    private final RegistrationService service;

    public RegisterController(RegistrationService service) {
        this.service = service;
    }

    @GetMapping
    public String form(Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        model.addAttribute("students", service.studentsWithoutAccount());
        return "register";
    }

    @PostMapping
    public String register(@Valid @ModelAttribute("registerForm") RegisterForm form,
                           BindingResult result, Model model, RedirectAttributes ra) {
        if (!result.hasErrors()) {
            try {
                service.register(form);
                ra.addFlashAttribute("message", "Регистрация прошла успешно. Теперь войдите.");
                return "redirect:/login";
            } catch (ReferenceDataException e) {
                result.reject("register.error", e.getMessage());
            }
        }
        model.addAttribute("students", service.studentsWithoutAccount());
        return "register";
    }
}