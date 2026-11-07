package com.example.schedule.controller;

import com.example.schedule.entity.AppUser;
import com.example.schedule.entity.SchoolClass;
import com.example.schedule.repository.AppUserRepository;
import com.example.schedule.service.ClassScheduleService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class StudentScheduleController {

    private final AppUserRepository appUserRepository;
    private final ClassScheduleService scheduleService;

    public StudentScheduleController(AppUserRepository appUserRepository,
                                     ClassScheduleService scheduleService) {
        this.appUserRepository = appUserRepository;
        this.scheduleService = scheduleService;
    }

    @GetMapping("/student/schedule")
    public String mySchedule(Authentication authentication, Model model) {
        AppUser user = appUserRepository.findByUsername(authentication.getName()).orElseThrow();
        SchoolClass schoolClass = user.getStudent().getSchoolClass();

        model.addAttribute("schoolClass", schoolClass);
        model.addAttribute("days", List.of("Пн", "Вт", "Ср", "Чт", "Пт"));
        model.addAttribute("rows", scheduleService.buildGrid(schoolClass.getId()));
        return "student-schedule";
    }
}