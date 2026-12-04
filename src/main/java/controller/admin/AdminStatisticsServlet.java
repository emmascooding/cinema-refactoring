package controller.admin;

import service.DashboardStats;
import service.FacilityStatsService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "AdminSeatClassServlet", urlPatterns = { "/admin/statistics" })
public class AdminStatisticsServlet extends HttpServlet {

  private FacilityStatsService facilityStatsService;

  public AdminStatisticsServlet() {}

  public AdminStatisticsServlet(FacilityStatsService facilityStatsService) {
    this.facilityStatsService = facilityStatsService;
  }

  @Override
  public void init() {
    if (this.facilityStatsService == null) {
      this.facilityStatsService = (FacilityStatsService) getServletContext().getAttribute("facilityStatsService");
    }
  }

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
          throws ServletException, IOException {
    DashboardStats stats = facilityStatsService.getDashboardStats();

    request.setAttribute("totalRevenue", stats.totalRevenue());
    request.setAttribute("totalTickets", stats.totalTickets());
    request.setAttribute("totalShowtimes", stats.totalShowtimes());
    request.setAttribute("totalMovies", stats.totalMovies());

    request.getRequestDispatcher("/admin/statistics.jsp").forward(request, response);
  }
}