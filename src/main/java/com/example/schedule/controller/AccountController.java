package com.example.schedule.controller;

import com.example.schedule.dto.ChangePasswordForm;
import com.example.schedule.service.AccountService;
import com.example.schedule.service.ReferenceDataException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/account/password")
public class AccountController {

    private final AccountService service;

    public AccountController(AccountService service) {
        this.service = service;
    }

    @GetMapping
    public String form(Authentication authentication, Model model) {
        model.addAttribute("passwordForm", new ChangePasswordForm());
        model.addAttribute("username", authentication.getName());
        return "account-password";
    }

    @PostMapping
    public String change(@ModelAttribute("passwordForm") ChangePasswordForm form,
                         BindingResult result, Authentication authentication,
                         Model model, RedirectAttributes ra) {
        // Меняем пароль только того, кто вошёл: имя берём из аутентификации, а не из запроса
        try {
            service.changeOwnPassword(authentication.getName(), form.getCurrentPassword(),
                    form.getNewPassword(), form.getConfirmPassword());
            ra.addFlashAttribute("message", "Пароль изменён");
            return "redirect:/account/password";
        } catch (ReferenceDataException e) {
            result.reject("password.error", e.getMessage());
        }
        model.addAttribute("username", authentication.getName());
        return "account-password";
    }
}