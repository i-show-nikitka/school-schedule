-- Initial PostgreSQL schema for the school schedule application.

CREATE TABLE public.bell_schedule (
    id integer NOT NULL,
    shift integer NOT NULL,
    lesson_number integer NOT NULL,
    start_time time without time zone NOT NULL,
    end_time time without time zone NOT NULL,
    CONSTRAINT bell_schedule_lesson_number_check CHECK (((lesson_number >= 1) AND (lesson_number <= 8))),
    CONSTRAINT bell_schedule_shift_check CHECK ((shift = ANY (ARRAY[1, 2]))),
    CONSTRAINT chk_bell_time CHECK ((end_time > start_time))
);

CREATE SEQUENCE public.bell_schedule_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.bell_schedule_id_seq OWNED BY public.bell_schedule.id;

CREATE TABLE public.lessons (
    id integer NOT NULL,
    day_of_week integer NOT NULL,
    lesson_number integer NOT NULL,
    class_id integer NOT NULL,
    subject_id integer NOT NULL,
    teacher_id integer NOT NULL,
    room_id integer NOT NULL,
    CONSTRAINT lessons_day_of_week_check CHECK (((day_of_week >= 1) AND (day_of_week <= 6))),
    CONSTRAINT lessons_lesson_number_check CHECK (((lesson_number >= 1) AND (lesson_number <= 8)))
);

CREATE SEQUENCE public.lessons_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.lessons_id_seq OWNED BY public.lessons.id;

CREATE TABLE public.rooms (
    id integer NOT NULL,
    number character varying(10) NOT NULL,
    floor integer NOT NULL,
    capacity integer NOT NULL,
    room_type character varying(30) DEFAULT 'Обычный'::character varying NOT NULL,
    CONSTRAINT rooms_capacity_check CHECK ((capacity > 0)),
    CONSTRAINT rooms_floor_check CHECK (((floor >= 1) AND (floor <= 5)))
);

CREATE SEQUENCE public.rooms_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.rooms_id_seq OWNED BY public.rooms.id;

CREATE TABLE public.school_classes (
    id integer NOT NULL,
    name character varying(10) NOT NULL,
    shift integer DEFAULT 1 NOT NULL,
    homeroom_teacher_id integer,
    CONSTRAINT school_classes_shift_check CHECK ((shift = ANY (ARRAY[1, 2])))
);

CREATE SEQUENCE public.school_classes_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.school_classes_id_seq OWNED BY public.school_classes.id;

CREATE TABLE public.students (
    id integer NOT NULL,
    full_name character varying(120) NOT NULL,
    birth_date date,
    class_id integer NOT NULL
);

CREATE SEQUENCE public.students_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.students_id_seq OWNED BY public.students.id;

CREATE TABLE public.subjects (
    id integer NOT NULL,
    name character varying(80) NOT NULL
);

CREATE SEQUENCE public.subjects_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.subjects_id_seq OWNED BY public.subjects.id;

CREATE TABLE public.teachers (
    id integer NOT NULL,
    full_name character varying(120) NOT NULL,
    email character varying(120),
    phone character varying(30)
);

CREATE SEQUENCE public.teachers_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.teachers_id_seq OWNED BY public.teachers.id;

CREATE TABLE public.users (
    id integer NOT NULL,
    username character varying(50) NOT NULL,
    password_hash character varying(100) NOT NULL,
    role character varying(20) NOT NULL,
    teacher_id integer,
    student_id integer,
    CONSTRAINT chk_user_role_ref CHECK (((((role)::text = 'TEACHER'::text) AND (teacher_id IS NOT NULL) AND (student_id IS NULL)) OR (((role)::text = 'STUDENT'::text) AND (student_id IS NOT NULL) AND (teacher_id IS NULL)) OR (((role)::text = ANY ((ARRAY['ADMIN'::character varying, 'DISPATCHER'::character varying])::text[])) AND (teacher_id IS NULL) AND (student_id IS NULL)))),
    CONSTRAINT users_role_check CHECK (((role)::text = ANY ((ARRAY['ADMIN'::character varying, 'DISPATCHER'::character varying, 'TEACHER'::character varying, 'STUDENT'::character varying])::text[])))
);

CREATE SEQUENCE public.users_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.users_id_seq OWNED BY public.users.id;

ALTER TABLE ONLY public.bell_schedule ALTER COLUMN id SET DEFAULT nextval('public.bell_schedule_id_seq'::regclass);

ALTER TABLE ONLY public.lessons ALTER COLUMN id SET DEFAULT nextval('public.lessons_id_seq'::regclass);

ALTER TABLE ONLY public.rooms ALTER COLUMN id SET DEFAULT nextval('public.rooms_id_seq'::regclass);

ALTER TABLE ONLY public.school_classes ALTER COLUMN id SET DEFAULT nextval('public.school_classes_id_seq'::regclass);

ALTER TABLE ONLY public.students ALTER COLUMN id SET DEFAULT nextval('public.students_id_seq'::regclass);

ALTER TABLE ONLY public.subjects ALTER COLUMN id SET DEFAULT nextval('public.subjects_id_seq'::regclass);

ALTER TABLE ONLY public.teachers ALTER COLUMN id SET DEFAULT nextval('public.teachers_id_seq'::regclass);

ALTER TABLE ONLY public.users ALTER COLUMN id SET DEFAULT nextval('public.users_id_seq'::regclass);

ALTER TABLE ONLY public.bell_schedule
    ADD CONSTRAINT bell_schedule_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.lessons
    ADD CONSTRAINT lessons_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.rooms
    ADD CONSTRAINT rooms_number_key UNIQUE (number);

ALTER TABLE ONLY public.rooms
    ADD CONSTRAINT rooms_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.school_classes
    ADD CONSTRAINT school_classes_name_key UNIQUE (name);

ALTER TABLE ONLY public.school_classes
    ADD CONSTRAINT school_classes_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.students
    ADD CONSTRAINT students_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.subjects
    ADD CONSTRAINT subjects_name_key UNIQUE (name);

ALTER TABLE ONLY public.subjects
    ADD CONSTRAINT subjects_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.teachers
    ADD CONSTRAINT teachers_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.bell_schedule
    ADD CONSTRAINT uq_bell_slot UNIQUE (shift, lesson_number);

ALTER TABLE ONLY public.lessons
    ADD CONSTRAINT uq_class_slot UNIQUE (day_of_week, lesson_number, class_id);

ALTER TABLE ONLY public.lessons
    ADD CONSTRAINT uq_room_slot UNIQUE (day_of_week, lesson_number, room_id);

ALTER TABLE ONLY public.lessons
    ADD CONSTRAINT uq_teacher_slot UNIQUE (day_of_week, lesson_number, teacher_id);

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_username_key UNIQUE (username);

ALTER TABLE ONLY public.users
    ADD CONSTRAINT uq_users_teacher UNIQUE (teacher_id);

ALTER TABLE ONLY public.users
    ADD CONSTRAINT uq_users_student UNIQUE (student_id);

CREATE INDEX idx_lessons_class ON public.lessons USING btree (class_id);

CREATE INDEX idx_lessons_room ON public.lessons USING btree (room_id);

CREATE INDEX idx_lessons_teacher ON public.lessons USING btree (teacher_id);

ALTER TABLE ONLY public.lessons
    ADD CONSTRAINT lessons_class_id_fkey FOREIGN KEY (class_id) REFERENCES public.school_classes(id) ON DELETE CASCADE;

ALTER TABLE ONLY public.lessons
    ADD CONSTRAINT lessons_room_id_fkey FOREIGN KEY (room_id) REFERENCES public.rooms(id);

ALTER TABLE ONLY public.lessons
    ADD CONSTRAINT lessons_subject_id_fkey FOREIGN KEY (subject_id) REFERENCES public.subjects(id);

ALTER TABLE ONLY public.lessons
    ADD CONSTRAINT lessons_teacher_id_fkey FOREIGN KEY (teacher_id) REFERENCES public.teachers(id);

ALTER TABLE ONLY public.school_classes
    ADD CONSTRAINT school_classes_homeroom_teacher_id_fkey FOREIGN KEY (homeroom_teacher_id) REFERENCES public.teachers(id) ON DELETE SET NULL;

ALTER TABLE ONLY public.students
    ADD CONSTRAINT students_class_id_fkey FOREIGN KEY (class_id) REFERENCES public.school_classes(id) ON DELETE RESTRICT;

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_student_id_fkey FOREIGN KEY (student_id) REFERENCES public.students(id) ON DELETE SET NULL;

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_teacher_id_fkey FOREIGN KEY (teacher_id) REFERENCES public.teachers(id) ON DELETE SET NULL;
