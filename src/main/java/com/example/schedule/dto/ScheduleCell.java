package com.example.schedule.dto;

import com.example.schedule.entity.Lesson;

public class ScheduleCell {

    private final Lesson lesson;
    private final boolean window;
    private final String time;

    public ScheduleCell(Lesson lesson, boolean window, String time) {
        this.lesson = lesson;
        this.window = window;
        this.time = time;
    }

    public Lesson getLesson() {
        return lesson;
    }

    public boolean isWindow() {
        return window;
    }

    public String getTime() {
        return time;
    }
}