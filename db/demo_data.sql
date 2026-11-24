-- Load once after V1 on an empty database using psql.

BEGIN;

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

COPY public.teachers (id, full_name, email, phone) FROM stdin;
1	Иванова Мария Сергеевна	ivanova@school.local	+7 900 000-00-01
2	Петров Алексей Николаевич	petrov@school.local	+7 900 000-00-02
3	Сидорова Елена Викторовна	sidorova@school.local	+7 900 000-00-03
4	Кузнецов Дмитрий Андреевич	kuznetsov@school.local	+7 900 000-00-04
5	Орлова Анна Павловна	orlova@school.local	+7 900 000-00-05
6	Морозов Игорь Олегович	morozov@school.local	+7 900 000-00-06
7	Волков Сергей Иванович	volkov@school.local	+7 900 000-00-07
\.

COPY public.school_classes (id, name, shift, homeroom_teacher_id) FROM stdin;
1	5А	1	5
2	7Б	1	1
3	9Б	1	2
4	11А	1	3
\.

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

SELECT pg_catalog.setval('public.bell_schedule_id_seq', 12, true);

SELECT pg_catalog.setval('public.lessons_id_seq', 134, true);

SELECT pg_catalog.setval('public.rooms_id_seq', 18, true);

SELECT pg_catalog.setval('public.school_classes_id_seq', 19, true);

SELECT pg_catalog.setval('public.students_id_seq', 16, true);

SELECT pg_catalog.setval('public.subjects_id_seq', 20, true);

SELECT pg_catalog.setval('public.teachers_id_seq', 19, true);

SELECT pg_catalog.setval('public.users_id_seq', 58, true);

COMMIT;
