package model;

import java.math.BigDecimal;
import java.sql.Date;

public class Reservation {
    private int reservationId;
    private int guestId;
    private int roomId;
    private Date checkinDate;
    private Date checkoutDate;
    private BigDecimal totalCost;

    public Reservation() {}

    public int getReservationId() { return reservationId; }
    public void setReservationId(int reservationId) { this.reservationId = reservationId; }
    public int getGuestId() { return guestId; }
    public void setGuestId(int guestId) { this.guestId = guestId; }
    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }
    public Date getCheckinDate() { return checkinDate; }
    public void setCheckinDate(Date checkinDate) { this.checkinDate = checkinDate; }
    public Date getCheckoutDate() { return checkoutDate; }
    public void setCheckoutDate(Date checkoutDate) { this.checkoutDate = checkoutDate; }
    public BigDecimal getTotalCost() { return totalCost; }
    public void setTotalCost(BigDecimal totalCost) { this.totalCost = totalCost; }

    @Override
    public String toString() {
        return "Reservation{" + reservationId + ", guest=" + guestId + ", room=" + roomId +
               ", " + checkinDate + "->" + checkoutDate + ", cost=" + totalCost + "}";
    }
}