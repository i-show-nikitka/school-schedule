package com.example.schedule.service;

import com.example.schedule.dto.RoomForm;
import com.example.schedule.entity.Room;
import com.example.schedule.repository.RoomRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/** Справочник кабинетов: поиск, сортировка, добавление, изменение, удаление. */
@Service
public class RoomAdminService {

    private static final Set<String> SORT_FIELDS = Set.of("number", "floor", "capacity", "roomType");
    private static final String DEFAULT_SORT = "number";

    private static final List<String> ROOM_TYPES =
            List.of("Обычный", "Физический кабинет", "Компьютерный класс", "Спортзал");

    private final RoomRepository rooms;

    public RoomAdminService(RoomRepository rooms) {
        this.rooms = rooms;
    }

    public List<String> roomTypes() {
        return ROOM_TYPES;
    }

    /** Неизвестное поле сортировки заменяем на номер кабинета. */
    public String safeSortField(String sortBy) {
        return SORT_FIELDS.contains(sortBy) ? sortBy : DEFAULT_SORT;
    }

    @Transactional(readOnly = true)
    public List<Room> find(String query, String sortBy, String direction) {
        String field = safeSortField(sortBy);
        Sort sort = "desc".equalsIgnoreCase(direction)
                ? Sort.by(field).descending()
                : Sort.by(field).ascending();

        String part = (query == null) ? "" : query.trim();
        if (part.isEmpty()) {
            return rooms.findAll(sort);
        }
        return rooms.findByNumberContainingIgnoreCase(part, sort);
    }

    @Transactional(readOnly = true)
    public RoomForm getForm(Integer id) {
        Room r = rooms.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Кабинет не найден: " + id));
        RoomForm f = new RoomForm();
        f.setNumber(r.getNumber());
        f.setFloor(r.getFloor());
        f.setCapacity(r.getCapacity());
        f.setRoomType(r.getRoomType());
        return f;
    }

    @Transactional
    public Room save(Integer id, RoomForm f) {
        String number = f.getNumber().trim();

        boolean duplicate = (id == null)
                ? rooms.existsByNumberIgnoreCase(number)
                : rooms.existsByNumberIgnoreCaseAndIdNot(number, id);
        if (duplicate) {
            throw new ReferenceDataException("Кабинет " + number + " уже есть в справочнике.");
        }

        Room r = (id == null)
                ? new Room()
                : rooms.findById(id).orElseThrow(() -> new IllegalArgumentException("Кабинет не найден: " + id));
        r.setNumber(number);
        r.setFloor(f.getFloor());
        r.setCapacity(f.getCapacity());
        r.setRoomType(f.getRoomType());
        return rooms.save(r);
    }

    @Transactional
    public void delete(Integer id) {
        long lessonCount = rooms.countLessons(id);
        if (lessonCount > 0) {
            throw new ReferenceDataException(
                    "Нельзя удалить кабинет: в нём в расписании уроков: " + lessonCount
                            + ". Сначала удалите или перенесите эти уроки.");
        }
        try {
            rooms.deleteById(id);
            rooms.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ReferenceDataException("Нельзя удалить кабинет: на него ссылаются другие данные.");
        }
    }
}