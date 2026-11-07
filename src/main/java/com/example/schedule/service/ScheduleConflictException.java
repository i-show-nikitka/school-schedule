package com.example.schedule.service;

/** Урок нельзя сохранить: класс, учитель или кабинет в это время заняты. */
public class ScheduleConflictException extends RuntimeException {

    public ScheduleConflictException(String message) {
        super(message);
    }
}