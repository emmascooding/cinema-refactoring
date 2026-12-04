package service;

import business.Room;
import java.util.List;

public interface FacilityStatsService {
    List<Room> getAllRooms();
    Room getRoomByNumber(int roomNumber);
    void createRoom(int maxSeats, String screenQuality);
    void updateRoom(int roomNumber, int maxSeats, String screenQuality);
    void deleteRoom(int roomNumber);
    DashboardStats getDashboardStats();
}
