package service;

import business.Room;
import repository.MovieRepository;
import repository.RoomRepository;
import repository.ShowTimeRepository;
import repository.TicketRepository;

import java.util.List;
import java.util.Objects;

public class FacilityStatsServiceImpl implements FacilityStatsService {

    private final RoomRepository roomRepository;
    private final TicketRepository ticketRepository;
    private final ShowTimeRepository showTimeRepository;
    private final MovieRepository movieRepository;

    public FacilityStatsServiceImpl(RoomRepository roomRepository,
                                    TicketRepository ticketRepository,
                                    ShowTimeRepository showTimeRepository,
                                    MovieRepository movieRepository) {
        this.roomRepository = Objects.requireNonNull(roomRepository);
        this.ticketRepository = Objects.requireNonNull(ticketRepository);
        this.showTimeRepository = Objects.requireNonNull(showTimeRepository);
        this.movieRepository = Objects.requireNonNull(movieRepository);
    }

    @Override
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    @Override
    public Room getRoomByNumber(int roomNumber) {
        return roomRepository.findByNumber(roomNumber);
    }

    @Override
    public void createRoom(int maxSeats, String screenQuality) {
        if (maxSeats <= 0) {
            throw new IllegalArgumentException("Max seats must be positive.");
        }
        Room room = new Room();
        room.setMaxSeats(maxSeats);
        room.setScreenQuality(screenQuality);
        roomRepository.save(room);
    }

    @Override
    public void updateRoom(int roomNumber, int maxSeats, String screenQuality) {
        Room room = roomRepository.findByNumber(roomNumber);
        if (room == null) {
            throw new IllegalArgumentException("Room not found: " + roomNumber);
        }
        room.setMaxSeats(maxSeats);
        room.setScreenQuality(screenQuality);
        roomRepository.update(room);
    }

    @Override
    public void deleteRoom(int roomNumber) {
        Room room = roomRepository.findByNumber(roomNumber);
        if (room != null) {
            roomRepository.delete(room);
        }
    }

    @Override
    public DashboardStats getDashboardStats() {
        return new DashboardStats(
                ticketRepository.countTotalRevenue(),
                ticketRepository.countTotalTickets(),
                showTimeRepository.countTotalShowtimes(),
                movieRepository.countTotalMovies()
        );
    }
}
