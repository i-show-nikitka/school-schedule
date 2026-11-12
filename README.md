# Информационно-справочная система школьного расписания

Курсовая работа по дисциплине «Современные технологии программирования».
Автор: Лазарев Никита, группа ТРПО24-3, Финансовый университет при Правительстве РФ.

Веб-приложение для составления и просмотра школьного расписания. Роли: администратор, диспетчер (завуч), учитель, ученик. Система не даёт поставить два урока одному классу, учителю или кабинету в одно время.

## Стек
Java 25, Spring Boot 4.1.2 (MVC, Data JPA, Security), Thymeleaf, PostgreSQL, Maven, JUnit 5, JaCoCo.

## Запуск
1. Создать БД PostgreSQL `school_schedule` и загрузить схему с демо-данными из `db/school_schedule_demo.sql` (пароль всех демо-аккаунтов: `password123`, логины: `admin`, `dispatcher`, `ivanova`, `student1` и др.).
2. Проверить логин и пароль БД в `src/main/resources/application.properties`.
3. Запустить: `./mvnw spring-boot:run` (Windows: `.\mvnw.cmd spring-boot:run`) и открыть http://localhost:8080
4. Тесты и покрытие: `.\mvnw.cmd test` (отчёт JaCoCo: `target/site/jacoco/index.html`).

## Тесты
192 теста, покрытие JaCoCo: 89 % инструкций, 80 % ветвлений.
