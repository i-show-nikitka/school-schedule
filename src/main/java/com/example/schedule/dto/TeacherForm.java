package com.example.schedule.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Данные формы «Добавить / изменить учителя». Размеры совпадают со столбцами таблицы teachers. */
public class TeacherForm {

    @NotBlank(message = "Введите ФИО")
    @Size(max = 120, message = "ФИО не длиннее 120 символов")
    private String fullName;

    @Email(message = "Введите корректный email")
    @Size(max = 120, message = "Email не длиннее 120 символов")
    private String email;

    @Size(max = 30, message = "Телефон не длиннее 30 символов")
    private String phone;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}