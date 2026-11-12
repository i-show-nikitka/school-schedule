package com.example.schedule.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Запись с указанным идентификатором не существует (например, пользователь открыл
 * адрес /dispatcher/lessons/999999/edit). Благодаря аннотации Spring MVC отвечает
 * кодом 404 и показывает страницу error/404.html вместо общей ошибки 500.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
