package business;

import java.io.Serializable;
import java.util.List;

import java.sql.Date;

public class Invoice implements Serializable {

  private List<Ticket> tickets;

  private Customer customer;

  private String invoiceID;
  private Date boughtDate;

  public List<Ticket> getTickets() {
    return tickets;
  }

  public void setTickets(List<Ticket> tickets) {
    this.tickets = tickets;
  }

  public double getTotalPrice() {
    double totalPrice = 0;
    for (Ticket ticket : tickets) {
      totalPrice += ticket.getShowtime().getPrice() * ticket.getSeatClass().getFactor();
    }
    return totalPrice;
  }

  public Customer getCustomer() {
    return customer;
  }

  public void setCustomer(Customer customer) {
    this.customer = customer;
  }

  public String getInvoiceID() {
    return invoiceID;
  }

  public void setInvoiceID(String invoiceID) {
    this.invoiceID = invoiceID;
  }

  public Date getboughtDate() {
    return boughtDate;
  }

  public void setboughtDate(Date boughtDate) {
    this.boughtDate = boughtDate;
  }

  public String getStandardSeats() {
    String standardSeat = "";
    String SeatName = "ABCDEFGHIJ";
    for (Ticket ticket : tickets) {
      if (ticket.getSeatClass().getId() == 2) {
        standardSeat += String.valueOf(SeatName.charAt((ticket.getSeatNumber() - 1) / 10))
            + String.valueOf((ticket.getSeatNumber() - 1) % 10 + 1) + "-";
      }
    }
    if (standardSeat.length() > 0) {
      standardSeat = standardSeat.substring(0, standardSeat.length() - 1);
    }
    return standardSeat;
  }

  public String getVipSeats() {
    String VipSeat = "";
    String SeatName = "ABCDEFGHIJ";
    for (Ticket ticket : tickets) {
      if (ticket.getSeatClass().getId() == 3) {
        VipSeat += String.valueOf(SeatName.charAt((ticket.getSeatNumber() - 1) / 10))
            + String.valueOf((ticket.getSeatNumber() - 1) % 10 + 1) + "-";
      }
    }
    if (VipSeat.length() > 0) {
      VipSeat = VipSeat.substring(0, VipSeat.length() - 1);
    }
    return VipSeat;
  }

  public int getStandardTotalPrice() {
    int totalPrice = 0;
    for (Ticket ticket : tickets) {
      if (ticket.getSeatClass().getId() == 2) {
        totalPrice += ticket.getShowtime().getPrice() * ticket.getSeatClass().getFactor();
      }
    }
    return totalPrice;
  }

  public int getVipTotalPrice() {
    int totalPrice = 0;
    for (Ticket ticket : tickets) {
      if (ticket.getSeatClass().getId() == 3) {
        totalPrice += ticket.getShowtime().getPrice() * ticket.getSeatClass().getFactor();
      }
    }
    return totalPrice;
  }
}
