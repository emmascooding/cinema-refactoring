package config;

import adapter.FastApiCinemaAdapter;
import repository.*;
import repository.jdbc.*;
import service.*;
import service.port.RecommendationProvider;
import service.pricing.*;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import javax.sql.DataSource;
import java.net.http.HttpClient;

@WebListener
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        DataSource dataSource = lookupDataSource();

        // JDBC Repositories (backed by javax.sql.DataSource)
        BookingRepository bookingRepository = new JdbcBookingRepository(dataSource);
        TicketRepository ticketRepository = new JdbcTicketRepository(dataSource);
        MovieRepository movieRepository = new JdbcMovieRepository(dataSource);
        ShowTimeRepository showTimeRepository = new JdbcShowTimeRepository(dataSource);
        RoomRepository roomRepository = new JdbcRoomRepository(dataSource);
        CustomerRepository customerRepository = new JdbcCustomerRepository(dataSource);

        // Pricing Strategies (OCP / LSP)
        PricingStrategy standardPricing = new StandardPricing();
        PricingStrategy vipPricing = new VipPricing();
        PricingStrategy studentPricing = new StudentPricing();
        PricingStrategy weekendPricing = new WeekendPricing();

        // FastAPI Adapter (DIP + Structural Adapter)
        String fastApiUrl = System.getenv().getOrDefault("FASTAPI_BASE_URL", "http://localhost:8000");
        RecommendationProvider recommendationProvider =
                new FastApiCinemaAdapter(HttpClient.newHttpClient(), fastApiUrl);

        // 4. Shared Services via Constructor Injection (DIP)
        BookingService bookingService = new BookingServiceImpl(bookingRepository, ticketRepository, showTimeRepository, customerRepository, standardPricing, vipPricing, studentPricing, weekendPricing);

        MovieService movieService = new MovieServiceImpl(
                movieRepository,
                showTimeRepository,
                roomRepository,
                recommendationProvider
        );

        FacilityStatsService facilityStatsService = new FacilityStatsServiceImpl(
                roomRepository,
                ticketRepository,
                showTimeRepository,
                movieRepository
        );

        CustomerAccountService accountService = new CustomerAccountServiceImpl(
                customerRepository
        );

        // 5. Register abstractions for Presentation Layer Servlets
        ctx.setAttribute("bookingService", bookingService);
        ctx.setAttribute("movieService", movieService);
        ctx.setAttribute("facilityStatsService", facilityStatsService);
        ctx.setAttribute("accountService", accountService);
    }

    private DataSource lookupDataSource() {
        try {
            return (DataSource) new InitialContext().lookup("java:comp/env/jdbc/cinema");
        } catch (NamingException e) {
            throw new IllegalStateException("Failed to look up JDBC DataSource", e);
        }
    }
}
