package business;

import java.io.Serializable;
import java.util.List;

public class Room implements Serializable {

  private List<ShowTime> showTimes;

  private int roomNumber;
  private int maxSeats;
  private String screenQuality;

  public int getRoomNumber() {
    return roomNumber;
  }

  public void setRoomNumber(int roomNumber) {
    this.roomNumber = roomNumber;
  }

  public int getMaxSeats() {
    return maxSeats;
  }

  public void setMaxSeats(int maxSeats) {
    this.maxSeats = maxSeats;
  }

  public String getScreenQuality() {
    return screenQuality;
  }

  public void setScreenQuality(String screenQuality) {
    this.screenQuality = screenQuality;
  }

  public List<ShowTime> getShowTimes() {
    return showTimes;
  }

  public void setShowTimes(List<ShowTime> showTimes) {
    this.showTimes = showTimes;
  }
}
