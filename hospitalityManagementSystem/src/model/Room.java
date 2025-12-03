package model;

import java.math.BigDecimal;

public class Room {
    private int roomId;
    private int hotelId;
    private String roomNumber;
    private String type;
    private BigDecimal pricePerNight;
    private String status;

    public Room() {}

    public Room(int hotelId, String roomNumber, String type, BigDecimal pricePerNight) {
        this.hotelId = hotelId;
        this.roomNumber = roomNumber;
        this.type = type;
        this.pricePerNight = pricePerNight;
        this.status = "AVAILABLE";
    }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }
    public int getHotelId() { return hotelId; }
    public void setHotelId(int hotelId) { this.hotelId = hotelId; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public BigDecimal getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(BigDecimal pricePerNight) { this.pricePerNight = pricePerNight; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "Room{" + roomId + ", hotel=" + hotelId + ", number=" + roomNumber +
               ", type=" + type + ", price=" + pricePerNight + ", status=" + status + "}";
    }
}