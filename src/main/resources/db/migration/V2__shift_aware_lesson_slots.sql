ALTER TABLE public.lessons ADD COLUMN shift integer;

UPDATE public.lessons AS lesson
SET shift = school_class.shift
FROM public.school_classes AS school_class
WHERE school_class.id = lesson.class_id;

ALTER TABLE public.school_classes
    ADD CONSTRAINT uq_class_id_shift UNIQUE (id, shift);

ALTER TABLE public.lessons1
    ALTER COLUMN shift SET NOT NULL,
    ADD CONSTRAINT fk_lesson_class_shift FOREIGN KEY (class_id, shift)
        REFERENCES public.school_classes (id, shift) ON UPDATE CASCADE,
    DROP CONSTRAINT uq_teacher_slot,
    DROP CONSTRAINT uq_room_slot,
    ADD CONSTRAINT uq_teacher_slot UNIQUE (day_of_week, shift, lesson_number, teacher_id),
    ADD CONSTRAINT uq_room_slot UNIQUE (day_of_week, shift, lesson_number, room_id);

CREATE FUNCTION public.set_lesson_shift() RETURNS trigger
LANGUAGE plpgsql AS $$
BEGIN
    SELECT shift INTO NEW.shift FROM public.school_classes WHERE id = NEW.class_id;
    RETURN NEW;
END;
$$;

CREATE TRIGGER lesson_shift_from_class
    BEFORE INSERT OR UPDATE OF class_id ON public.lessons
    FOR EACH ROW EXECUTE FUNCTION public.set_lesson_shift();
