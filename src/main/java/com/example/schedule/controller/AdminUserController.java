package com.example.schedule.controller;

import com.example.schedule.dto.PasswordForm;
import com.example.schedule.dto.UserForm;
import com.example.schedule.entity.Role;
import com.example.schedule.service.ReferenceDataException;
import com.example.schedule.service.UserAdminService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserAdminService service;

    public AdminUserController(UserAdminService service) {
        this.service = service;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String search,
                       @RequestParam(defaultValue = "username") String sort,
                       @RequestParam(defaultValue = "asc") String dir,
                       Model model) {
        model.addAttribute("users", service.findAll(search, sort, dir));
        model.addAttribute("search", search == null ? "" : search);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        model.addAttribute("nextDir", "asc".equals(dir) ? "desc" : "asc");
        return "admin-users";
    }

    // ---------- создание ----------

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("userForm", new UserForm());
        fillForm(model, null);
        return "admin-user-form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("userForm") UserForm form, BindingResult result,
                         Model model, RedirectAttributes ra) {
        if (!result.hasErrors()) {
            try {
                service.create(form);
                ra.addFlashAttribute("message", "Пользователь создан");
                return "redirect:/admin/users";
            } catch (ReferenceDataException e) {
                result.reject("user.error", e.getMessage());
            }
        }
        fillForm(model, null);
        return "admin-user-form";
    }

    // ---------- изменение роли ----------

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("userForm", service.getForm(id));
        } catch (ReferenceDataException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/users";
        }
        fillForm(model, id);
        return "admin-user-form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Integer id, @Valid @ModelAttribute("userForm") UserForm form,
                         BindingResult result, Model model, RedirectAttributes ra) {
        if (!result.hasErrors()) {
            try {
                service.update(id, form);
                ra.addFlashAttribute("message", "Пользователь изменён");
                return "redirect:/admin/users";
            } catch (ReferenceDataException e) {
                result.reject("user.error", e.getMessage());
            }
        }
        fillForm(model, id);
        return "admin-user-form";
    }

    // ---------- сброс пароля ----------

    @GetMapping("/{id}/password")
    public String passwordForm(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("username", service.usernameOf(id));
        } catch (ReferenceDataException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/users";
        }
        model.addAttribute("passwordForm", new PasswordForm());
        model.addAttribute("userId", id);
        return "admin-user-password";
    }

    @PostMapping("/{id}/password")
    public String resetPassword(@PathVariable Integer id,
                                @ModelAttribute("passwordForm") PasswordForm form,
                                BindingResult result, Model model, RedirectAttributes ra) {
        try {
            service.resetPassword(id, form.getNewPassword(), form.getConfirmPassword());
            ra.addFlashAttribute("message", "Пароль изменён");
            return "redirect:/admin/users";
        } catch (ReferenceDataException e) {
            result.reject("password.error", e.getMessage());
        }
        model.addAttribute("username", service.usernameOf(id));
        model.addAttribute("userId", id);
        return "admin-user-password";
    }

    // ---------- удаление ----------

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, Authentication authentication, RedirectAttributes ra) {
        try {
            service.delete(id, authentication.getName());
            ra.addFlashAttribute("message", "Пользователь удалён");
        } catch (ReferenceDataException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    private void fillForm(Model model, Integer id) {
        model.addAttribute("roles", Role.values());
        model.addAttribute("teachers", service.allTeachers());
        model.addAttribute("students", service.allStudents());
        model.addAttribute("userId", id);
    }
}