package com.example.schedule.controller;

import com.example.schedule.dto.LessonForm;
import com.example.schedule.entity.Lesson;
import com.example.schedule.service.LessonAdminService;
import com.example.schedule.service.ReferenceDataException;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;


@Controller
@RequestMapping("/dispatcher/lessons")
public class DispatcherLessonController {
    private static final Logger log =
            LoggerFactory.getLogger(DispatcherLessonController.class);

    private static final int PAGE_SIZE = 20;

    private static final List<String> DAY_SHORT = List.of("", "Пн", "Вт", "Ср", "Чт", "Пт");

    private final LessonAdminService service;

    public DispatcherLessonController(LessonAdminService service) {
        this.service = service;
    }


    @GetMapping
    public String list(@RequestParam(required = false) Integer classId,
                       @RequestParam(defaultValue = "1") int page, Model model) {
        List<Lesson> all = service.findLessons(classId);
        // Постраничный вывод: по PAGE_SIZE уроков на страницу.
        // Номер страницы приводится к допустимому диапазону, чтобы ?page=0 или ?page=999 не ломали страницу.
        int totalPages = Math.max(1, (all.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        int current = Math.min(Math.max(page, 1), totalPages);
        int from = (current - 1) * PAGE_SIZE;
        int to = Math.min(from + PAGE_SIZE, all.size());
        model.addAttribute("lessons", all.subList(from, to));
        model.addAttribute("page", current);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("total", all.size());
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
                Lesson lesson = service.save(null, form);
                log.info("Создан урок: id={}", lesson.getId());
                redirect.addFlashAttribute("message", "Урок добавлен");
                return "redirect:/dispatcher/lessons";
            } catch (ScheduleConflictException | ReferenceDataException e) {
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
                log.info("Изменён урок: id={}", id);
                redirect.addFlashAttribute("message", "Урок изменён");
                return "redirect:/dispatcher/lessons";
            } catch (ScheduleConflictException | ReferenceDataException e) {
                result.reject("conflict", e.getMessage());
            }
        }
        prepareForm(model, "Изменить урок", "/dispatcher/lessons/" + id + "/edit");
        return "dispatcher-lesson-form";
    }


    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirect) {
        service.delete(id);
        log.info("Удалён урок: id={}", id);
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
