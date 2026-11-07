package com.example.schedule.controller;

import com.example.schedule.service.StatsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/** Статистика. Адрес под /dispatcher/**, поэтому доступна диспетчеру и администратору. */
@Controller
@RequestMapping("/dispatcher/stats")
public class StatsController {

    private final StatsService service;

    public StatsController(StatsService service) {
        this.service = service;
    }

    @GetMapping
    public String stats(Model model) {
        model.addAttribute("totals", service.totals());
        model.addAttribute("usersByRole", service.usersByRole());
        model.addAttribute("teacherLoad", service.teacherLoad());
        model.addAttribute("roomLoad", service.roomLoad());
        model.addAttribute("classLoad", service.classLoad());
        return "stats";
    }
}