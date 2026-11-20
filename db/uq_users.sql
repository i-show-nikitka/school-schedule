-- Один аккаунт на одного учителя и одного ученика.
-- Выполнить один раз в pgAdmin в базе school_schedule.
-- NULL в UNIQUE не считаются одинаковыми, поэтому у админа и диспетчера (без привязки) ошибки не будет.
ALTER TABLE users ADD CONSTRAINT uq_users_teacher UNIQUE (teacher_id);
ALTER TABLE users ADD CONSTRAINT uq_users_student UNIQUE (student_id);
