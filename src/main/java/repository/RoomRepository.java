package repository;

import business.Room;

import java.util.List;

/** {@link #findByNumber(int)} returns {@code null} when the room does not exist. */
public interface RoomRepository {
    List<Room> findAll();
    Room findByNumber(int roomNumber);
    void save(Room room);
    void update(Room room);
    void delete(Room room);
}
