package business;

import java.io.Serializable;

public class Ticket implements Serializable {

  private ShowTime showtime;

  private SeatClass seatClass;

  private Invoice invoice;

  private String ticketID;
  private int seatNumber;

  public String getTicketID() {
    return ticketID;
  }

  public void setTicketID(String ticketID) {
    this.ticketID = ticketID;
  }

  public ShowTime getShowtime() {
    return showtime;
  }

  public void setShowtime(ShowTime showtime) {
    this.showtime = showtime;
  }

  public SeatClass getSeatClass() {
    return seatClass;
  }

  public void setSeatClass(SeatClass seatClass) {
    this.seatClass = seatClass;
  }

  public Invoice getInvoice() {
    return invoice;
  }

  public void setInvoice(Invoice invoice) {
    this.invoice = invoice;
  }

  public int getSeatNumber() {
    return seatNumber;
  }

  public void setSeatNumber(int seatNumber) {
    this.seatNumber = seatNumber;
  }
}
