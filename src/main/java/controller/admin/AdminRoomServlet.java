package controller.admin;

import service.FacilityStatsService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "AdminRoomServlet", urlPatterns = { "/admin/rooms" })
public class AdminRoomServlet extends HttpServlet {

  private FacilityStatsService facilityStatsService;

  public AdminRoomServlet() {}

  public AdminRoomServlet(FacilityStatsService facilityStatsService) {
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
    String url = "/admin/rooms.jsp";
    String action = request.getParameter("action");

    if ("update".equals(action)) {
      int roomNumber = Integer.parseInt(request.getParameter("roomNumber"));
      request.setAttribute("room", facilityStatsService.getRoomByNumber(roomNumber));
      request.setAttribute("action", "update");
    } else if ("add".equals(action)) {
      request.setAttribute("action", "add");
    } else {
      request.setAttribute("rooms", facilityStatsService.getAllRooms());
    }
    request.getRequestDispatcher(url).forward(request, response);
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
          throws ServletException, IOException {
    request.setCharacterEncoding("UTF-8");
    String action = request.getParameter("action");

    if ("add".equals(action)) {
      facilityStatsService.createRoom(
              Integer.parseInt(request.getParameter("maxSeats")),
              request.getParameter("screenQuality")
      );
    } else if ("update".equals(action)) {
      facilityStatsService.updateRoom(
              Integer.parseInt(request.getParameter("roomNumber")),
              Integer.parseInt(request.getParameter("maxSeats")),
              request.getParameter("screenQuality")
      );
    } else if ("delete".equals(action)) {
      facilityStatsService.deleteRoom(Integer.parseInt(request.getParameter("roomNumber")));
    }

    response.sendRedirect(request.getRequestURI());
  }
}