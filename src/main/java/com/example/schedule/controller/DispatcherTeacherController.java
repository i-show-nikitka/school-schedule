package com.example.schedule.controller;

import com.example.schedule.dto.TeacherForm;
import com.example.schedule.service.ReferenceDataException;
import com.example.schedule.service.TeacherAdminService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Справочник учителей: список с поиском и сортировкой, добавление, изменение, удаление. */
@Controller
@RequestMapping("/dispatcher/teachers")
public class DispatcherTeacherController {

    private final TeacherAdminService service;

    public DispatcherTeacherController(TeacherAdminService service) {
        this.service = service;
    }

    // ---------- список, поиск, сортировка ----------

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String q,
                       @RequestParam(defaultValue = "fullName") String sort,
                       @RequestParam(defaultValue = "asc") String dir,
                       Model model) {
        String safeSort = service.safeSortField(sort);
        String safeDir = "desc".equalsIgnoreCase(dir) ? "desc" : "asc";

        model.addAttribute("teachers", service.find(q, safeSort, safeDir));
        model.addAttribute("q", q);
        model.addAttribute("sort", safeSort);
        model.addAttribute("dir", safeDir);
        return "dispatcher-teachers";
    }

    // ---------- добавление ----------

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new TeacherForm());
        prepareForm(model, "Добавить учителя", "/dispatcher/teachers/new");
        return "dispatcher-teacher-form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("form") TeacherForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            prepareForm(model, "Добавить учителя", "/dispatcher/teachers/new");
            return "dispatcher-teacher-form";
        }
        service.save(null, form);
        redirect.addFlashAttribute("message", "Учитель добавлен");
        return "redirect:/dispatcher/teachers";
    }

    // ---------- изменение ----------

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model) {
        model.addAttribute("form", service.getForm(id));
        prepareForm(model, "Изменить учителя", "/dispatcher/teachers/" + id + "/edit");
        return "dispatcher-teacher-form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("form") TeacherForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            prepareForm(model, "Изменить учителя", "/dispatcher/teachers/" + id + "/edit");
            return "dispatcher-teacher-form";
        }
        service.save(id, form);
        redirect.addFlashAttribute("message", "Данные учителя сохранены");
        return "redirect:/dispatcher/teachers";
    }

    // ---------- удаление ----------

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            service.delete(id);
            redirect.addFlashAttribute("message", "Учитель удалён");
        } catch (ReferenceDataException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/dispatcher/teachers";
    }

    private void prepareForm(Model model, String title, String action) {
        model.addAttribute("title", title);
        model.addAttribute("action", action);
    }
}