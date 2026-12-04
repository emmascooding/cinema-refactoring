package service;

import business.Movie;
import business.Room;
import business.ShowTime;
import repository.MovieRepository;
import repository.RoomRepository;
import repository.ShowTimeRepository;
import service.port.MovieRecommendation;
import service.port.RecommendationProvider;

import java.sql.Date;
import java.sql.Time;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;
    private final ShowTimeRepository showTimeRepository;
    private final RoomRepository roomRepository;
    private final RecommendationProvider recommendationProvider;

    public MovieServiceImpl(MovieRepository movieRepository,
                            ShowTimeRepository showTimeRepository,
                            RoomRepository roomRepository,
                            RecommendationProvider recommendationProvider) {
        this.movieRepository = Objects.requireNonNull(movieRepository);
        this.showTimeRepository = Objects.requireNonNull(showTimeRepository);
        this.roomRepository = Objects.requireNonNull(roomRepository);
        this.recommendationProvider = Objects.requireNonNull(recommendationProvider);
    }

    @Override
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    @Override
    public List<Movie> searchMoviesByName(String name) {
        if (name == null || name.isBlank()) {
            return movieRepository.findAll();
        }
        return movieRepository.findByName(name);
    }

    @Override
    public List<Movie> getComingMovies(String optionalNameFilter) {
        if (optionalNameFilter != null && !optionalNameFilter.isBlank()) {
            return movieRepository.findComingMoviesByName(optionalNameFilter);
        }
        return movieRepository.findComingMovies();
    }

    @Override
    public List<Movie> getTop8Movies() {
        return movieRepository.findTop8Movies();
    }

    @Override
    public Movie getMovieById(String movieId) {
        return movieRepository.findById(movieId);
    }

    @Override
    public void createMovie(String title, String director, String mainActor, String genre,
                            int durationMinutes, String description, String img) {
        Movie movie = new Movie();
        movie.setTitle(title);
        movie.setDirector(director);
        movie.setMainActor(mainActor);
        movie.setGenre(genre);
        movie.setDuration(toSqlTime(durationMinutes));
        movie.setDescription(description);
        movie.setImg(img);

        movieRepository.save(movie);
    }

    @Override
    public void updateMovie(String movieId, String title, String director, String mainActor, String genre,
                            int durationMinutes, String description, String img) {
        Movie movie = movieRepository.findById(movieId);
        if (movie == null) {
            throw new IllegalArgumentException("Movie not found: " + movieId);
        }
        movie.setTitle(title);
        movie.setDirector(director);
        movie.setMainActor(mainActor);
        movie.setGenre(genre);
        movie.setDuration(toSqlTime(durationMinutes));
        movie.setDescription(description);
        movie.setImg(img);

        movieRepository.update(movie);
    }

    @Override
    public void deleteMovie(String movieId) {
        Movie movie = movieRepository.findById(movieId);
        if (movie != null) {
            movieRepository.delete(movie);
        }
    }

    @Override
    public List<ShowTime> getAllShowTimes() {
        return showTimeRepository.findAll();
    }

    @Override
    public List<ShowTime> searchShowTimesByMovieName(String movieName) {
        if (movieName == null || movieName.isBlank()) {
            return showTimeRepository.findAll();
        }
        return showTimeRepository.findByMovieName(movieName);
    }

    @Override
    public List<Date> getComingDatesByMovie(String movieId) {
        return showTimeRepository.findComingDatesByMovieId(movieId);
    }

    @Override
    public List<ShowTime> getComingShowTimesByMovie(String movieId) {
        return showTimeRepository.findComingShowTimesByMovieId(movieId);
    }

    @Override
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    @Override
    public void createShowTime(String movieId, int roomNumber, Date date, Time startTime, int price) {
        Movie movie = movieRepository.findById(movieId);
        Room room = roomRepository.findByNumber(roomNumber);
        if (movie == null || room == null) {
            throw new IllegalArgumentException("Invalid movie or room specified for showtime.");
        }

        ShowTime showTime = new ShowTime();
        showTime.setMovie(movie);
        showTime.setRoom(room);
        showTime.setDate(date);
        showTime.setStartTime(startTime);
        showTime.setPrice(price);

        showTimeRepository.save(showTime);
    }

    @Override
    public void deleteShowTime(String showTimeId) {
        ShowTime showTime = showTimeRepository.findById(showTimeId);
        if (showTime != null) {
            showTimeRepository.delete(showTime);
        }
    }

    @Override
    public List<MovieRecommendation> getRecommendationsForUser(int userId) {
        return recommendationProvider.getRecommendationsForUser(userId);
    }

    private Time toSqlTime(int totalMinutes) {
        if (totalMinutes < 0) {
            throw new IllegalArgumentException("Duration must be non-negative.");
        }
        return Time.valueOf(LocalTime.of(totalMinutes / 60, totalMinutes % 60));
    }
}
