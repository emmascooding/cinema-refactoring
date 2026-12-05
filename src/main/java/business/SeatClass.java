package business;

import java.io.Serializable;
import java.util.List;

public class SeatClass implements Serializable {

  private List<Ticket> tickets;
  private int id;

  private String category;
  private double factor;

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public String getCategory() {
    return category;
  }

  public void setCategory(String category) {
    this.category = category;
  }

  public double getFactor() {
    return factor;
  }

  public void setFactor(double factor) {
    this.factor = factor;
  }

  public List<Ticket> getTickets() {
    return tickets;
  }

  public void setTickets(List<Ticket> tickets) {
    this.tickets = tickets;
  }

  public boolean isEmpty() {
    throw new UnsupportedOperationException("Not supported yet.");
  }
}
