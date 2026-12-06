package com.example.schedule.controller;

import com.example.schedule.dto.StudentForm;
import com.example.schedule.entity.Student;
import com.example.schedule.service.ClassAdminService;
import com.example.schedule.service.ReferenceDataException;
import com.example.schedule.service.StudentAdminService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

@Controller
@RequestMapping("/dispatcher/students")
public class DispatcherStudentController {

    private static final Logger log =
            LoggerFactory.getLogger(DispatcherStudentController.class);

    private final StudentAdminService students;
    private final ClassAdminService classes;

    public DispatcherStudentController(StudentAdminService students, ClassAdminService classes) {
        this.students = students;
        this.classes = classes;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("students", students.find(q));
        model.addAttribute("q", q);
        return "dispatcher-students";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new StudentForm(null, null, null));
        return showForm(model);
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("form") StudentForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                Student student = students.create(form);
                log.info("Добавлен ученик: id={}", student.getId());
                redirect.addFlashAttribute("message", "Ученик добавлен и может зарегистрироваться");
                return "redirect:/dispatcher/students";
            } catch (ReferenceDataException e) {
                result.reject("student.create", e.getMessage());
            }
        }
        return showForm(model);
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            students.delete(id);
            redirect.addFlashAttribute("message", "Ученик удалён");
        } catch (ReferenceDataException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/dispatcher/students";
    }

    private String showForm(Model model) {
        model.addAttribute("classes", classes.findAll("", "name", "asc"));
        return "dispatcher-student-form";
    }
}
