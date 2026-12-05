package config;

import adapter.FastApiRecommendationAdapter;
import org.postgresql.ds.PGSimpleDataSource;
import persistence.PostgresBookingRepository;
import persistence.PostgresCustomerRepository;
import persistence.PostgresMovieRepository;
import persistence.PostgresRoomRepository;
import persistence.PostgresShowTimeRepository;
import persistence.PostgresTicketRepository;
import pricing.StandardPricing;
import pricing.StudentPricing;
import pricing.TicketPricing;
import pricing.VipPricing;
import pricing.WeekendPricing;
import repository.BookingRepository;
import repository.CustomerRepository;
import repository.MovieRepository;
import repository.RoomRepository;
import repository.ShowTimeRepository;
import repository.TicketRepository;
import service.BookingService;
import service.BookingServiceImpl;
import service.CustomerAccountService;
import service.CustomerAccountServiceImpl;
import service.FacilityStatsService;
import service.FacilityStatsServiceImpl;
import service.MovieService;
import service.MovieServiceImpl;
import service.port.RecommendationProvider;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import javax.sql.DataSource;
import java.net.http.HttpClient;

/** Composition root: wires repositories, pricing, adapters and services (constructor injection). */
@WebListener
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        DataSource dataSource = createDataSource();

        BookingRepository bookingRepository = new PostgresBookingRepository(dataSource);
        TicketRepository ticketRepository = new PostgresTicketRepository(dataSource);
        MovieRepository movieRepository = new PostgresMovieRepository(dataSource);
        ShowTimeRepository showTimeRepository = new PostgresShowTimeRepository(dataSource);
        RoomRepository roomRepository = new PostgresRoomRepository(dataSource);
        CustomerRepository customerRepository = new PostgresCustomerRepository(dataSource);

        TicketPricing standardPricing = new StandardPricing();
        TicketPricing vipPricing = new VipPricing();
        TicketPricing studentPricing = new StudentPricing();
        TicketPricing weekendPricing = new WeekendPricing();

        String fastApiUrl = System.getenv().getOrDefault("FASTAPI_BASE_URL", "http://localhost:8000");
        RecommendationProvider recommendationProvider =
                new FastApiRecommendationAdapter(HttpClient.newHttpClient(), fastApiUrl);

        BookingService bookingService = new BookingServiceImpl(bookingRepository, ticketRepository,
                showTimeRepository, customerRepository,
                standardPricing, vipPricing, studentPricing, weekendPricing);
        MovieService movieService = new MovieServiceImpl(
                movieRepository, showTimeRepository, roomRepository, recommendationProvider);
        FacilityStatsService facilityStatsService = new FacilityStatsServiceImpl(
                roomRepository, ticketRepository, showTimeRepository, movieRepository);
        CustomerAccountService accountService = new CustomerAccountServiceImpl(customerRepository);

        ctx.setAttribute("bookingService", bookingService);
        ctx.setAttribute("movieService", movieService);
        ctx.setAttribute("facilityStatsService", facilityStatsService);
        ctx.setAttribute("accountService", accountService);
    }

    /**
     * DB_URL / DB_USER / DB_PASSWORD environment variables win (used by Docker Compose);
     * otherwise the container-managed JNDI resource {@code jdbc/cinema} from META-INF/context.xml is used.
     */
    private DataSource createDataSource() {
        String url = System.getenv("DB_URL");
        if (url != null && !url.isBlank()) {
            PGSimpleDataSource ds = new PGSimpleDataSource();
            ds.setURL(url);
            ds.setUser(System.getenv().getOrDefault("DB_USER", "postgres"));
            ds.setPassword(System.getenv().getOrDefault("DB_PASSWORD", ""));
            return ds;
        }
        try {
            return (DataSource) new InitialContext().lookup("java:comp/env/jdbc/cinema");
        } catch (NamingException e) {
            throw new IllegalStateException(
                    "No database configured: set DB_URL/DB_USER/DB_PASSWORD or define jdbc/cinema in context.xml", e);
        }
    }
}
