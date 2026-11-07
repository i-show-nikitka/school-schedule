package com.example.schedule.controller;

import com.example.schedule.dto.SubjectForm;
import com.example.schedule.service.ReferenceDataException;
import com.example.schedule.service.SubjectAdminService;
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

/** Справочник предметов. */
@Controller
@RequestMapping("/dispatcher/subjects")
public class DispatcherSubjectController {

    private final SubjectAdminService service;

    public DispatcherSubjectController(SubjectAdminService service) {
        this.service = service;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String q,
                       @RequestParam(defaultValue = "asc") String dir,
                       Model model) {
        String safeDir = "desc".equalsIgnoreCase(dir) ? "desc" : "asc";
        model.addAttribute("subjects", service.find(q, safeDir));
        model.addAttribute("q", q);
        model.addAttribute("dir", safeDir);
        return "dispatcher-subjects";
    }

    // ---------- добавление ----------

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new SubjectForm());
        prepareForm(model, "Добавить предмет", "/dispatcher/subjects/new");
        return "dispatcher-subject-form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("form") SubjectForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                service.save(null, form);
                redirect.addFlashAttribute("message", "Предмет добавлен");
                return "redirect:/dispatcher/subjects";
            } catch (ReferenceDataException e) {
                result.reject("duplicate", e.getMessage());
            }
        }
        prepareForm(model, "Добавить предмет", "/dispatcher/subjects/new");
        return "dispatcher-subject-form";
    }

    // ---------- изменение ----------

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model) {
        model.addAttribute("form", service.getForm(id));
        prepareForm(model, "Изменить предмет", "/dispatcher/subjects/" + id + "/edit");
        return "dispatcher-subject-form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("form") SubjectForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                service.save(id, form);
                redirect.addFlashAttribute("message", "Предмет сохранён");
                return "redirect:/dispatcher/subjects";
            } catch (ReferenceDataException e) {
                result.reject("duplicate", e.getMessage());
            }
        }
        prepareForm(model, "Изменить предмет", "/dispatcher/subjects/" + id + "/edit");
        return "dispatcher-subject-form";
    }

    // ---------- удаление ----------

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            service.delete(id);
            redirect.addFlashAttribute("message", "Предмет удалён");
        } catch (ReferenceDataException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/dispatcher/subjects";
    }

    private void prepareForm(Model model, String title, String action) {
        model.addAttribute("title", title);
        model.addAttribute("action", action);
    }
}