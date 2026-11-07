package com.example.schedule.controller;

import com.example.schedule.dto.ClassForm;
import com.example.schedule.service.ClassAdminService;
import com.example.schedule.service.ReferenceDataException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/dispatcher/classes")
public class DispatcherClassController {

    private final ClassAdminService service;

    public DispatcherClassController(ClassAdminService service) {
        this.service = service;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String search,
                       @RequestParam(defaultValue = "name") String sort,
                       @RequestParam(defaultValue = "asc") String dir,
                       Model model) {
        model.addAttribute("classes", service.findAll(search, sort, dir));
        model.addAttribute("search", search == null ? "" : search);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        model.addAttribute("nextDir", "asc".equals(dir) ? "desc" : "asc");
        return "dispatcher-classes";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("classForm", new ClassForm());
        fillForm(model, null);
        return "dispatcher-class-form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("classForm") ClassForm form, BindingResult result,
                         Model model, RedirectAttributes ra) {
        return saveAndRedirect(null, form, result, model, ra, "Класс добавлен");
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("classForm", service.getForm(id));
        } catch (ReferenceDataException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/dispatcher/classes";
        }
        fillForm(model, id);
        return "dispatcher-class-form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Integer id, @Valid @ModelAttribute("classForm") ClassForm form,
                         BindingResult result, Model model, RedirectAttributes ra) {
        return saveAndRedirect(id, form, result, model, ra, "Класс изменён");
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            service.delete(id);
            ra.addFlashAttribute("message", "Класс удалён");
        } catch (ReferenceDataException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/dispatcher/classes";
    }

    private String saveAndRedirect(Integer id, ClassForm form, BindingResult result, Model model,
                                   RedirectAttributes ra, String okMessage) {
        if (!result.hasErrors()) {
            try {
                service.save(id, form);
                ra.addFlashAttribute("message", okMessage);
                return "redirect:/dispatcher/classes";
            } catch (ReferenceDataException e) {
                result.reject("class.error", e.getMessage());
            }
        }
        fillForm(model, id);
        return "dispatcher-class-form";
    }

    private void fillForm(Model model, Integer id) {
        model.addAttribute("teachers", service.allTeachers());
        model.addAttribute("classId", id);
    }
}