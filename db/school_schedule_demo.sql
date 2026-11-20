--
-- PostgreSQL database dump
--


-- Dumped from database version 18.0
-- Dumped by pg_dump version 18.0

-- Started on 2026-11-04 01:37:19

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 232 (class 1259 OID 35408)
-- Name: bell_schedule; Type: TABLE; Schema: public; Owner: -
--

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


--
-- TOC entry 231 (class 1259 OID 35407)
-- Name: bell_schedule_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.bell_schedule_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 5122 (class 0 OID 0)
-- Dependencies: 231
-- Name: bell_schedule_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.bell_schedule_id_seq OWNED BY public.bell_schedule.id;


--
-- TOC entry 234 (class 1259 OID 35425)
-- Name: lessons; Type: TABLE; Schema: public; Owner: -
--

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


--
-- TOC entry 233 (class 1259 OID 35424)
-- Name: lessons_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.lessons_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 5123 (class 0 OID 0)
-- Dependencies: 233
-- Name: lessons_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.lessons_id_seq OWNED BY public.lessons.id;


--
-- TOC entry 224 (class 1259 OID 35332)
-- Name: rooms; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.rooms (
    id integer NOT NULL,
    number character varying(10) NOT NULL,
    floor integer NOT NULL,
    capacity integer NOT NULL,
    room_type character varying(30) DEFAULT 'Обычный'::character varying NOT NULL,
    CONSTRAINT rooms_capacity_check CHECK ((capacity > 0)),
    CONSTRAINT rooms_floor_check CHECK (((floor >= 1) AND (floor <= 5)))
);


--
-- TOC entry 223 (class 1259 OID 35331)
-- Name: rooms_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.rooms_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 5124 (class 0 OID 0)
-- Dependencies: 223
-- Name: rooms_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.rooms_id_seq OWNED BY public.rooms.id;


--
-- TOC entry 226 (class 1259 OID 35349)
-- Name: school_classes; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.school_classes (
    id integer NOT NULL,
    name character varying(10) NOT NULL,
    shift integer DEFAULT 1 NOT NULL,
    homeroom_teacher_id integer,
    CONSTRAINT school_classes_shift_check CHECK ((shift = ANY (ARRAY[1, 2])))
);


--
-- TOC entry 225 (class 1259 OID 35348)
-- Name: school_classes_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.school_classes_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 5125 (class 0 OID 0)
-- Dependencies: 225
-- Name: school_classes_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.school_classes_id_seq OWNED BY public.school_classes.id;


--
-- TOC entry 228 (class 1259 OID 35368)
-- Name: students; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.students (
    id integer NOT NULL,
    full_name character varying(120) NOT NULL,
    birth_date date,
    class_id integer NOT NULL
);


--
-- TOC entry 227 (class 1259 OID 35367)
-- Name: students_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.students_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 5126 (class 0 OID 0)
-- Dependencies: 227
-- Name: students_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.students_id_seq OWNED BY public.students.id;


--
-- TOC entry 222 (class 1259 OID 35321)
-- Name: subjects; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.subjects (
    id integer NOT NULL,
    name character varying(80) NOT NULL
);


--
-- TOC entry 221 (class 1259 OID 35320)
-- Name: subjects_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.subjects_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 5127 (class 0 OID 0)
-- Dependencies: 221
-- Name: subjects_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.subjects_id_seq OWNED BY public.subjects.id;


--
-- TOC entry 220 (class 1259 OID 35312)
-- Name: teachers; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.teachers (
    id integer NOT NULL,
    full_name character varying(120) NOT NULL,
    email character varying(120),
    phone character varying(30)
);


--
-- TOC entry 219 (class 1259 OID 35311)
-- Name: teachers_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.teachers_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 5128 (class 0 OID 0)
-- Dependencies: 219
-- Name: teachers_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.teachers_id_seq OWNED BY public.teachers.id;


--
-- TOC entry 230 (class 1259 OID 35383)
-- Name: users; Type: TABLE; Schema: public; Owner: -
--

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


--
-- TOC entry 229 (class 1259 OID 35382)
-- Name: users_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.users_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 5129 (class 0 OID 0)
-- Dependencies: 229
-- Name: users_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.users_id_seq OWNED BY public.users.id;


--
-- TOC entry 4899 (class 2604 OID 35411)
-- Name: bell_schedule id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bell_schedule ALTER COLUMN id SET DEFAULT nextval('public.bell_schedule_id_seq'::regclass);


--
-- TOC entry 4900 (class 2604 OID 35428)
-- Name: lessons id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.lessons ALTER COLUMN id SET DEFAULT nextval('public.lessons_id_seq'::regclass);


--
-- TOC entry 4893 (class 2604 OID 35335)
-- Name: rooms id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.rooms ALTER COLUMN id SET DEFAULT nextval('public.rooms_id_seq'::regclass);


--
-- TOC entry 4895 (class 2604 OID 35352)
-- Name: school_classes id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.school_classes ALTER COLUMN id SET DEFAULT nextval('public.school_classes_id_seq'::regclass);


--
-- TOC entry 4897 (class 2604 OID 35371)
-- Name: students id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.students ALTER COLUMN id SET DEFAULT nextval('public.students_id_seq'::regclass);


--
-- TOC entry 4892 (class 2604 OID 35324)
-- Name: subjects id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.subjects ALTER COLUMN id SET DEFAULT nextval('public.subjects_id_seq'::regclass);


--
-- TOC entry 4891 (class 2604 OID 35315)
-- Name: teachers id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.teachers ALTER COLUMN id SET DEFAULT nextval('public.teachers_id_seq'::regclass);


--
-- TOC entry 4898 (class 2604 OID 35386)
-- Name: users id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users ALTER COLUMN id SET DEFAULT nextval('public.users_id_seq'::regclass);


--
-- TOC entry 5114 (class 0 OID 35408)
-- Dependencies: 232
-- Data for Name: bell_schedule; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.bell_schedule (id, shift, lesson_number, start_time, end_time) FROM stdin;
1	1	1	08:30:00	09:15:00
2	1	2	09:25:00	10:10:00
3	1	3	10:20:00	11:05:00
4	1	4	11:20:00	12:05:00
5	1	5	12:15:00	13:00:00
6	1	6	13:10:00	13:55:00
7	2	1	14:00:00	14:45:00
8	2	2	14:55:00	15:40:00
9	2	3	15:50:00	16:35:00
10	2	4	16:45:00	17:30:00
11	2	5	17:40:00	18:25:00
12	2	6	18:35:00	19:20:00
\.


--
-- TOC entry 5116 (class 0 OID 35425)
-- Dependencies: 234
-- Data for Name: lessons; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.lessons (id, day_of_week, lesson_number, class_id, subject_id, teacher_id, room_id) FROM stdin;
1	1	1	1	6	5	6
2	1	1	2	8	7	8
3	1	1	3	2	2	3
4	1	1	4	4	3	4
5	1	2	1	8	7	8
6	1	2	2	2	2	3
7	1	2	3	4	3	4
8	1	2	4	6	5	6
9	1	3	1	2	2	3
10	1	3	2	4	3	4
11	1	3	3	6	5	6
12	1	4	1	4	3	4
13	1	4	2	6	5	6
14	1	4	3	8	7	8
15	1	4	4	2	2	3
16	1	5	1	6	5	6
17	1	5	2	8	7	8
18	1	5	3	2	2	3
19	1	5	4	4	3	4
20	2	1	1	1	1	1
21	2	1	2	3	3	4
22	2	1	3	5	4	5
23	2	1	4	7	6	7
24	2	2	1	3	3	4
25	2	2	2	5	4	5
26	2	2	3	7	6	7
27	2	2	4	1	1	1
28	2	3	1	5	4	5
29	2	3	2	7	6	7
30	2	3	4	3	3	4
31	2	4	1	7	6	7
32	2	4	2	1	1	1
33	2	4	3	3	3	4
34	2	4	4	5	4	5
35	2	5	1	1	1	1
36	2	5	2	3	3	4
37	2	5	3	5	4	5
38	2	5	4	7	6	7
39	3	1	1	4	3	4
40	3	1	2	6	5	6
41	3	1	3	8	7	8
42	3	1	4	2	2	3
43	3	2	1	6	5	6
44	3	2	2	8	7	8
45	3	2	3	2	2	3
46	3	2	4	4	3	4
47	3	3	1	8	7	8
48	3	3	2	2	2	3
49	3	3	3	4	3	4
50	3	3	4	6	5	6
51	3	4	1	2	2	3
52	3	4	2	4	3	4
53	3	4	3	6	5	6
54	3	4	4	8	7	8
55	3	5	1	4	3	4
56	3	5	2	6	5	6
57	3	5	3	8	7	8
58	3	5	4	2	2	3
59	4	1	1	7	6	7
60	4	1	2	1	1	1
61	4	1	3	3	3	4
62	4	1	4	5	4	5
63	4	2	1	1	1	1
64	4	2	2	3	3	4
65	4	2	3	5	4	5
66	4	2	4	7	6	7
67	4	3	1	3	3	4
68	4	3	2	5	4	5
69	4	3	3	7	6	7
70	4	3	4	1	1	1
71	4	4	1	5	4	5
72	4	4	2	7	6	7
73	4	4	3	1	1	1
74	4	4	4	3	3	4
75	4	5	1	7	6	7
76	4	5	2	1	1	1
77	4	5	3	3	3	4
78	4	5	4	5	4	5
79	5	1	1	2	2	3
80	5	1	2	4	3	4
81	5	1	3	6	5	6
82	5	1	4	8	7	8
83	5	2	1	4	3	4
84	5	2	2	6	5	6
85	5	2	3	8	7	8
86	5	2	4	2	2	3
87	5	3	1	6	5	6
88	5	3	2	8	7	8
89	5	3	3	2	2	3
90	5	3	4	4	3	4
91	5	4	1	8	7	8
92	5	4	2	2	2	3
93	5	4	3	4	3	4
94	5	4	4	6	5	6
95	5	5	1	2	2	3
96	5	5	2	4	3	4
97	5	5	3	6	5	6
98	5	5	4	8	7	8
99	1	6	1	2	2	3
100	1	6	2	1	1	1
101	2	6	3	4	3	4
102	3	6	1	5	4	5
103	3	6	4	1	1	1
104	4	6	2	6	5	6
105	2	3	3	6	5	6
106	1	3	4	7	6	7
\.


--
-- TOC entry 5106 (class 0 OID 35332)
-- Dependencies: 224
-- Data for Name: rooms; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.rooms (id, number, floor, capacity, room_type) FROM stdin;
1	101	1	30	Обычный
2	102	1	30	Обычный
3	214	2	28	Физический кабинет
4	215	2	30	Обычный
5	301	3	25	Компьютерный класс
6	302	3	30	Обычный
7	303	3	30	Обычный
8	СЗ	1	60	Спортзал
\.


--
-- TOC entry 5108 (class 0 OID 35349)
-- Dependencies: 226
-- Data for Name: school_classes; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.school_classes (id, name, shift, homeroom_teacher_id) FROM stdin;
1	5А	1	5
2	7Б	1	1
3	9Б	1	2
4	11А	1	3
\.


--
-- TOC entry 5110 (class 0 OID 35368)
-- Dependencies: 228
-- Data for Name: students; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.students (id, full_name, birth_date, class_id) FROM stdin;
1	Смирнов Артём Игоревич	2012-03-14	1
2	Козлова Дарья Андреевна	2012-07-02	1
3	Новиков Максим Олегович	2010-01-22	2
4	Попова Алиса Дмитриевна	2010-11-09	2
5	Фёдоров Кирилл Сергеевич	2008-05-30	3
6	Лебедева Полина Ильинична	2008-09-17	3
7	Соколов Роман Алексеевич	2006-02-11	4
8	Михайлова Вера Павловна	2006-12-25	4
\.


--
-- TOC entry 5104 (class 0 OID 35321)
-- Dependencies: 222
-- Data for Name: subjects; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.subjects (id, name) FROM stdin;
1	Математика
2	Физика
3	Русский язык
4	Литература
5	Информатика
6	Английский язык
7	История
8	Физкультура
\.


--
-- TOC entry 5102 (class 0 OID 35312)
-- Dependencies: 220
-- Data for Name: teachers; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.teachers (id, full_name, email, phone) FROM stdin;
1	Иванова Мария Сергеевна	ivanova@school.local	+7 900 000-00-01
2	Петров Алексей Николаевич	petrov@school.local	+7 900 000-00-02
3	Сидорова Елена Викторовна	sidorova@school.local	+7 900 000-00-03
4	Кузнецов Дмитрий Андреевич	kuznetsov@school.local	+7 900 000-00-04
5	Орлова Анна Павловна	orlova@school.local	+7 900 000-00-05
6	Морозов Игорь Олегович	morozov@school.local	+7 900 000-00-06
7	Волков Сергей Иванович	volkov@school.local	+7 900 000-00-07
\.


--
-- TOC entry 5112 (class 0 OID 35383)
-- Dependencies: 230
-- Data for Name: users; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.users (id, username, password_hash, role, teacher_id, student_id) FROM stdin;
2	dispatcher	$2a$10$yFtN0MizpwfpBY3Q17WJIe0p8cmZRJX.bLNhnLneKHpWWCByoIaM.	DISPATCHER	\N	\N
3	ivanova	$2a$10$yFtN0MizpwfpBY3Q17WJIe0p8cmZRJX.bLNhnLneKHpWWCByoIaM.	TEACHER	1	\N
4	petrov	$2a$10$yFtN0MizpwfpBY3Q17WJIe0p8cmZRJX.bLNhnLneKHpWWCByoIaM.	TEACHER	2	\N
5	sidorova	$2a$10$yFtN0MizpwfpBY3Q17WJIe0p8cmZRJX.bLNhnLneKHpWWCByoIaM.	TEACHER	3	\N
6	kuznetsov	$2a$10$yFtN0MizpwfpBY3Q17WJIe0p8cmZRJX.bLNhnLneKHpWWCByoIaM.	TEACHER	4	\N
7	orlova	$2a$10$yFtN0MizpwfpBY3Q17WJIe0p8cmZRJX.bLNhnLneKHpWWCByoIaM.	TEACHER	5	\N
8	morozov	$2a$10$yFtN0MizpwfpBY3Q17WJIe0p8cmZRJX.bLNhnLneKHpWWCByoIaM.	TEACHER	6	\N
9	volkov	$2a$10$yFtN0MizpwfpBY3Q17WJIe0p8cmZRJX.bLNhnLneKHpWWCByoIaM.	TEACHER	7	\N
10	student1	$2a$10$yFtN0MizpwfpBY3Q17WJIe0p8cmZRJX.bLNhnLneKHpWWCByoIaM.	STUDENT	\N	1
11	student2	$2a$10$yFtN0MizpwfpBY3Q17WJIe0p8cmZRJX.bLNhnLneKHpWWCByoIaM.	STUDENT	\N	2
12	student3	$2a$10$yFtN0MizpwfpBY3Q17WJIe0p8cmZRJX.bLNhnLneKHpWWCByoIaM.	STUDENT	\N	3
13	student4	$2a$10$yFtN0MizpwfpBY3Q17WJIe0p8cmZRJX.bLNhnLneKHpWWCByoIaM.	STUDENT	\N	4
14	student5	$2a$10$yFtN0MizpwfpBY3Q17WJIe0p8cmZRJX.bLNhnLneKHpWWCByoIaM.	STUDENT	\N	5
15	student6	$2a$10$yFtN0MizpwfpBY3Q17WJIe0p8cmZRJX.bLNhnLneKHpWWCByoIaM.	STUDENT	\N	6
16	student7	$2a$10$yFtN0MizpwfpBY3Q17WJIe0p8cmZRJX.bLNhnLneKHpWWCByoIaM.	STUDENT	\N	7
17	student8	$2a$10$yFtN0MizpwfpBY3Q17WJIe0p8cmZRJX.bLNhnLneKHpWWCByoIaM.	STUDENT	\N	8
1	admin	$2a$10$yFtN0MizpwfpBY3Q17WJIe0p8cmZRJX.bLNhnLneKHpWWCByoIaM.	ADMIN	\N	\N
\.


--
-- TOC entry 5130 (class 0 OID 0)
-- Dependencies: 231
-- Name: bell_schedule_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.bell_schedule_id_seq', 12, true);


--
-- TOC entry 5131 (class 0 OID 0)
-- Dependencies: 233
-- Name: lessons_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.lessons_id_seq', 134, true);


--
-- TOC entry 5132 (class 0 OID 0)
-- Dependencies: 223
-- Name: rooms_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.rooms_id_seq', 18, true);


--
-- TOC entry 5133 (class 0 OID 0)
-- Dependencies: 225
-- Name: school_classes_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.school_classes_id_seq', 19, true);


--
-- TOC entry 5134 (class 0 OID 0)
-- Dependencies: 227
-- Name: students_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.students_id_seq', 16, true);


--
-- TOC entry 5135 (class 0 OID 0)
-- Dependencies: 221
-- Name: subjects_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.subjects_id_seq', 20, true);


--
-- TOC entry 5136 (class 0 OID 0)
-- Dependencies: 219
-- Name: teachers_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.teachers_id_seq', 19, true);


--
-- TOC entry 5137 (class 0 OID 0)
-- Dependencies: 229
-- Name: users_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.users_id_seq', 58, true);


--
-- TOC entry 4932 (class 2606 OID 35421)
-- Name: bell_schedule bell_schedule_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bell_schedule
    ADD CONSTRAINT bell_schedule_pkey PRIMARY KEY (id);


--
-- TOC entry 4939 (class 2606 OID 35439)
-- Name: lessons lessons_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.lessons
    ADD CONSTRAINT lessons_pkey PRIMARY KEY (id);


--
-- TOC entry 4918 (class 2606 OID 35347)
-- Name: rooms rooms_number_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.rooms
    ADD CONSTRAINT rooms_number_key UNIQUE (number);


--
-- TOC entry 4920 (class 2606 OID 35345)
-- Name: rooms rooms_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.rooms
    ADD CONSTRAINT rooms_pkey PRIMARY KEY (id);


--
-- TOC entry 4922 (class 2606 OID 35361)
-- Name: school_classes school_classes_name_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.school_classes
    ADD CONSTRAINT school_classes_name_key UNIQUE (name);


--
-- TOC entry 4924 (class 2606 OID 35359)
-- Name: school_classes school_classes_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.school_classes
    ADD CONSTRAINT school_classes_pkey PRIMARY KEY (id);


--
-- TOC entry 4926 (class 2606 OID 35376)
-- Name: students students_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.students
    ADD CONSTRAINT students_pkey PRIMARY KEY (id);


--
-- TOC entry 4914 (class 2606 OID 35330)
-- Name: subjects subjects_name_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.subjects
    ADD CONSTRAINT subjects_name_key UNIQUE (name);


--
-- TOC entry 4916 (class 2606 OID 35328)
-- Name: subjects subjects_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.subjects
    ADD CONSTRAINT subjects_pkey PRIMARY KEY (id);


--
-- TOC entry 4912 (class 2606 OID 35319)
-- Name: teachers teachers_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.teachers
    ADD CONSTRAINT teachers_pkey PRIMARY KEY (id);


--
-- TOC entry 4934 (class 2606 OID 35423)
-- Name: bell_schedule uq_bell_slot; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bell_schedule
    ADD CONSTRAINT uq_bell_slot UNIQUE (shift, lesson_number);


--
-- TOC entry 4941 (class 2606 OID 35441)
-- Name: lessons uq_class_slot; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.lessons
    ADD CONSTRAINT uq_class_slot UNIQUE (day_of_week, lesson_number, class_id);


--
-- TOC entry 4943 (class 2606 OID 35445)
-- Name: lessons uq_room_slot; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.lessons
    ADD CONSTRAINT uq_room_slot UNIQUE (day_of_week, lesson_number, room_id);


--
-- TOC entry 4945 (class 2606 OID 35443)
-- Name: lessons uq_teacher_slot; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.lessons
    ADD CONSTRAINT uq_teacher_slot UNIQUE (day_of_week, lesson_number, teacher_id);


--
-- TOC entry 4928 (class 2606 OID 35394)
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- TOC entry 4930 (class 2606 OID 35396)
-- Name: users users_username_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_username_key UNIQUE (username);


--
-- Name: users uq_users_teacher; Type: CONSTRAINT; Schema: public; Owner: -
-- Один аккаунт на одного учителя
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT uq_users_teacher UNIQUE (teacher_id);


--
-- Name: users uq_users_student; Type: CONSTRAINT; Schema: public; Owner: -
-- Один аккаунт на одного ученика
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT uq_users_student UNIQUE (student_id);


--
-- TOC entry 4935 (class 1259 OID 35468)
-- Name: idx_lessons_class; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_lessons_class ON public.lessons USING btree (class_id);


--
-- TOC entry 4936 (class 1259 OID 35467)
-- Name: idx_lessons_room; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_lessons_room ON public.lessons USING btree (room_id);


--
-- TOC entry 4937 (class 1259 OID 35466)
-- Name: idx_lessons_teacher; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_lessons_teacher ON public.lessons USING btree (teacher_id);


--
-- TOC entry 4950 (class 2606 OID 35446)
-- Name: lessons lessons_class_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.lessons
    ADD CONSTRAINT lessons_class_id_fkey FOREIGN KEY (class_id) REFERENCES public.school_classes(id) ON DELETE CASCADE;


--
-- TOC entry 4951 (class 2606 OID 35461)
-- Name: lessons lessons_room_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.lessons
    ADD CONSTRAINT lessons_room_id_fkey FOREIGN KEY (room_id) REFERENCES public.rooms(id);


--
-- TOC entry 4952 (class 2606 OID 35451)
-- Name: lessons lessons_subject_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.lessons
    ADD CONSTRAINT lessons_subject_id_fkey FOREIGN KEY (subject_id) REFERENCES public.subjects(id);


--
-- TOC entry 4953 (class 2606 OID 35456)
-- Name: lessons lessons_teacher_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.lessons
    ADD CONSTRAINT lessons_teacher_id_fkey FOREIGN KEY (teacher_id) REFERENCES public.teachers(id);


--
-- TOC entry 4946 (class 2606 OID 35362)
-- Name: school_classes school_classes_homeroom_teacher_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.school_classes
    ADD CONSTRAINT school_classes_homeroom_teacher_id_fkey FOREIGN KEY (homeroom_teacher_id) REFERENCES public.teachers(id) ON DELETE SET NULL;


--
-- TOC entry 4947 (class 2606 OID 35377)
-- Name: students students_class_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.students
    ADD CONSTRAINT students_class_id_fkey FOREIGN KEY (class_id) REFERENCES public.school_classes(id) ON DELETE RESTRICT;


--
-- TOC entry 4948 (class 2606 OID 35402)
-- Name: users users_student_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_student_id_fkey FOREIGN KEY (student_id) REFERENCES public.students(id) ON DELETE SET NULL;


--
-- TOC entry 4949 (class 2606 OID 35397)
-- Name: users users_teacher_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_teacher_id_fkey FOREIGN KEY (teacher_id) REFERENCES public.teachers(id) ON DELETE SET NULL;


-- Completed on 2026-11-04 01:37:20

--
-- PostgreSQL database dump complete
--


