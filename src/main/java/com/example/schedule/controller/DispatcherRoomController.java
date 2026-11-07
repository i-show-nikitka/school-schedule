package com.example.schedule.controller;

import com.example.schedule.dto.RoomForm;
import com.example.schedule.service.ReferenceDataException;
import com.example.schedule.service.RoomAdminService;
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

/** Справочник кабинетов. */
@Controller
@RequestMapping("/dispatcher/rooms")
public class DispatcherRoomController {

    private final RoomAdminService service;

    public DispatcherRoomController(RoomAdminService service) {
        this.service = service;
    }

    // ---------- список, поиск, сортировка ----------

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String q,
                       @RequestParam(defaultValue = "number") String sort,
                       @RequestParam(defaultValue = "asc") String dir,
                       Model model) {
        String safeSort = service.safeSortField(sort);
        String safeDir = "desc".equalsIgnoreCase(dir) ? "desc" : "asc";

        model.addAttribute("rooms", service.find(q, safeSort, safeDir));
        model.addAttribute("q", q);
        model.addAttribute("sort", safeSort);
        model.addAttribute("dir", safeDir);
        return "dispatcher-rooms";
    }

    // ---------- добавление ----------

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new RoomForm());
        prepareForm(model, "Добавить кабинет", "/dispatcher/rooms/new");
        return "dispatcher-room-form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("form") RoomForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                service.save(null, form);
                redirect.addFlashAttribute("message", "Кабинет добавлен");
                return "redirect:/dispatcher/rooms";
            } catch (ReferenceDataException e) {
                result.reject("duplicate", e.getMessage());
            }
        }
        prepareForm(model, "Добавить кабинет", "/dispatcher/rooms/new");
        return "dispatcher-room-form";
    }

    // ---------- изменение ----------

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model) {
        model.addAttribute("form", service.getForm(id));
        prepareForm(model, "Изменить кабинет", "/dispatcher/rooms/" + id + "/edit");
        return "dispatcher-room-form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("form") RoomForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                service.save(id, form);
                redirect.addFlashAttribute("message", "Кабинет сохранён");
                return "redirect:/dispatcher/rooms";
            } catch (ReferenceDataException e) {
                result.reject("duplicate", e.getMessage());
            }
        }
        prepareForm(model, "Изменить кабинет", "/dispatcher/rooms/" + id + "/edit");
        return "dispatcher-room-form";
    }

    // ---------- удаление ----------

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            service.delete(id);
            redirect.addFlashAttribute("message", "Кабинет удалён");
        } catch (ReferenceDataException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/dispatcher/rooms";
    }

    private void prepareForm(Model model, String title, String action) {
        model.addAttribute("title", title);
        model.addAttribute("action", action);
        model.addAttribute("roomTypes", service.roomTypes());
    }
}