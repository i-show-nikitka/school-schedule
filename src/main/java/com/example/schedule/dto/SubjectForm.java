package com.example.schedule.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Данные формы «Добавить / изменить предмет». */
public class SubjectForm {

    @NotBlank(message = "Введите название предмета")
    @Size(max = 80, message = "Название не длиннее 80 символов")
    private String name;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}