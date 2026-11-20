package com.example.schedule.dto;

import com.example.schedule.entity.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class UserForm {

    @NotBlank(message = "Введите логин")
    @Pattern(regexp = "[A-Za-z0-9_.]{3,50}",
            message = "Логин: от 3 до 50 символов, латинские буквы, цифры, точка и _")
    private String username;

    // Пароль проверяется в сервисе (нужен только при создании)
    private String password;

    @NotNull(message = "Выберите роль")
    private Role role;

    private Integer teacherId;

    private Integer studentId;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public Integer getTeacherId() { return teacherId; }
    public void setTeacherId(Integer teacherId) { this.teacherId = teacherId; }
    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }
}