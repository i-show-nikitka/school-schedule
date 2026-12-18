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
Тесты приложения используют PostgreSQL с загруженными демоданными.

## Миграции PostgreSQL

Flyway применяет миграции из `src/main/resources/db/migration` при запуске приложения с `SPRING_FLYWAY_ENABLED=true`. Миграция `V1__initial_schema.sql` создаёт таблицы, ограничения, индексы и последовательности. Миграция `V2__shift_aware_lesson_slots.sql` заполняет смену у существующих уроков и добавляет её в ограничения занятости учителя и кабинета. После миграций Hibernate проверяет схему в режиме `validate`.

Для запуска на чистой базе создайте пустую базу `school_schedule_migration` в PostgreSQL и выполните в PowerShell из папки проекта:

```powershell
$env:SPRING_DATASOURCE_URL = 'jdbc:postgresql://localhost:5432/school_schedule_migration'
$env:SPRING_FLYWAY_ENABLED = 'true'
.\mvnw.cmd spring-boot:run
```

При необходимости задайте `SPRING_DATASOURCE_USERNAME` и `SPRING_DATASOURCE_PASSWORD` для этой базы. После запуска выполните в PostgreSQL:

```sql
SELECT version, description, success FROM public.flyway_schema_history;
```

Для демонстрации и тестов один раз загрузите данные в пустые таблицы после применения миграции:

```powershell
psql -h localhost -U postgres -d school_schedule_migration -v ON_ERROR_STOP=1 -f db/demo_data.sql
```

В той же сессии PowerShell с переменными окружения можно запустить `.\mvnw.cmd test`. Для возврата к обычному локальному запуску откройте новую сессию терминала.

Для существующей базы обычный запуск оставляет Flyway выключенным. Чтобы включить поддержку двух смен, примените `V2` к этой базе. Если в ней ещё нет истории Flyway, сделайте резервную копию, сверите схему с `V1` и зафиксируйте исходную версию командой Flyway `baseline` с версией `1`. Затем запустите приложение с `SPRING_FLYWAY_ENABLED=true`. Полный дамп `db/school_schedule_demo.sql` восстанавливает схему версии `V1` вместе с данными.

## Запуск через Docker Compose

Откройте Docker Desktop, затем в терминале из папки schedule выполните:

```powershell
docker compose up -d --build
docker compose ps -a
```

Приложение доступно по адресу http://localhost:8081. PostgreSQL доступен из pgAdmin на localhost:5433 (база school_schedule, пользователь и пароль postgres). Это отдельная контейнерная база.

Compose запускает PostgreSQL, затем Spring Boot с включённым Flyway. После миграций V1 и V2 и успешной проверки доступности страницы входа сервис demo-data однократно загружает демонстрационные записи в пустую базу. Дождитесь, пока demo-data завершится с кодом 0. Для проверки используйте аккаунт admin или student1 с демонстрационным паролем password123.

```powershell
docker compose logs backend
docker compose logs demo-data
docker compose exec db psql -U postgres -d school_schedule -c "SELECT version, success FROM public.flyway_schema_history ORDER BY installed_rank;"
docker compose down
```

Команда down останавливает контейнеры, данные хранятся в именованном томе postgres_data и сохраняются между запусками.
