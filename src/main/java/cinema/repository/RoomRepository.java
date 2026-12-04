package cinema.repository;

import cinema.business.Room;
import java.util.List;
import java.util.Optional;

public interface RoomRepository {
    List<Room> findAll();
    Optional<Room> findByNumber(int roomNumber);
    Room save(Room room);
    Room update(Room room);
    void delete(Room room);
}