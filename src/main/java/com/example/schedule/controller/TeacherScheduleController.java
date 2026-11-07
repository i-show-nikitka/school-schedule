package com.example.schedule.controller;

import com.example.schedule.entity.AppUser;
import com.example.schedule.entity.Teacher;
import com.example.schedule.repository.AppUserRepository;
import com.example.schedule.service.TeacherScheduleService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class TeacherScheduleController {

    private final AppUserRepository appUserRepository;
    private final TeacherScheduleService scheduleService;

    public TeacherScheduleController(AppUserRepository appUserRepository,
                                     TeacherScheduleService scheduleService) {
        this.appUserRepository = appUserRepository;
        this.scheduleService = scheduleService;
    }

    @GetMapping("/teacher/schedule")
    public String mySchedule(Authentication authentication, Model model) {
        AppUser user = appUserRepository.findByUsername(authentication.getName()).orElseThrow();
        Teacher teacher = user.getTeacher();

        model.addAttribute("teacher", teacher);
        model.addAttribute("days", List.of("Пн", "Вт", "Ср", "Чт", "Пт"));
        model.addAttribute("rows", scheduleService.buildGrid(teacher.getId()));
        return "teacher-schedule";
    }
}