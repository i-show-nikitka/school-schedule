package com.example.schedule.controller;

import com.example.schedule.dto.LessonForm;
import com.example.schedule.service.LessonAdminService;
import com.example.schedule.service.ScheduleConflictException;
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

import java.util.List;


@Controller
@RequestMapping("/dispatcher/lessons")
public class DispatcherLessonController {

    private static final List<String> DAY_SHORT = List.of("", "Пн", "Вт", "Ср", "Чт", "Пт");

    private final LessonAdminService service;

    public DispatcherLessonController(LessonAdminService service) {
        this.service = service;
    }


    @GetMapping
    public String list(@RequestParam(required = false) Integer classId, Model model) {
        model.addAttribute("lessons", service.findLessons(classId));
        model.addAttribute("classes", service.allClasses());
        model.addAttribute("selectedClassId", classId);
        model.addAttribute("dayNames", DAY_SHORT);
        return "dispatcher-lessons";
    }


    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new LessonForm());
        prepareForm(model, "Добавить урок", "/dispatcher/lessons/new");
        return "dispatcher-lesson-form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("form") LessonForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                service.save(null, form);
                redirect.addFlashAttribute("message", "Урок добавлен");
                return "redirect:/dispatcher/lessons";
            } catch (ScheduleConflictException e) {
                result.reject("conflict", e.getMessage());
            }
        }
        prepareForm(model, "Добавить урок", "/dispatcher/lessons/new");
        return "dispatcher-lesson-form";
    }


    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model) {
        model.addAttribute("form", service.getForm(id));
        prepareForm(model, "Изменить урок", "/dispatcher/lessons/" + id + "/edit");
        return "dispatcher-lesson-form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("form") LessonForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                service.save(id, form);
                redirect.addFlashAttribute("message", "Урок изменён");
                return "redirect:/dispatcher/lessons";
            } catch (ScheduleConflictException e) {
                result.reject("conflict", e.getMessage());
            }
        }
        prepareForm(model, "Изменить урок", "/dispatcher/lessons/" + id + "/edit");
        return "dispatcher-lesson-form";
    }


    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirect) {
        service.delete(id);
        redirect.addFlashAttribute("message", "Урок удалён");
        return "redirect:/dispatcher/lessons";
    }


    private void prepareForm(Model model, String title, String action) {
        model.addAttribute("title", title);
        model.addAttribute("action", action);
        model.addAttribute("classes", service.allClasses());
        model.addAttribute("subjects", service.allSubjects());
        model.addAttribute("teachers", service.allTeachers());
        model.addAttribute("rooms", service.allRooms());
    }
}