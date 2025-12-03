package dao;

import model.Room;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class RoomDAO {

    // Insert a room and set generated id on the object
    public void addRoom(Room r) {
        String sql = "INSERT INTO Room (hotel_id, room_number, type, price_per_night, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = databaseConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getHotelId());
            ps.setString(2, r.getRoomNumber());
            ps.setString(3, r.getType());
            ps.setBigDecimal(4, r.getPricePerNight());
            ps.setString(5, r.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) r.setRoomId(keys.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // List rooms for a hotel (or all rooms if hotelId == 0)
    public List<Room> listRooms(int hotelId) {
        List<Room> list = new ArrayList<>();
        String sql = (hotelId > 0) ?
            "SELECT * FROM Room WHERE hotel_id = ?" :
            "SELECT * FROM Room";
        try (Connection conn = databaseConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (hotelId > 0) ps.setInt(1, hotelId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Room r = new Room();
                    r.setRoomId(rs.getInt("room_id"));
                    r.setHotelId(rs.getInt("hotel_id"));
                    r.setRoomNumber(rs.getString("room_number"));
                    r.setType(rs.getString("type"));
                    r.setPricePerNight(rs.getBigDecimal("price_per_night"));
                    r.setStatus(rs.getString("status"));
                    list.add(r);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Check availability for a room between checkin (inclusive) and checkout (exclusive).
     * Returns true if no conflicting reservations exist.
     *
     * SQL logic: find reservations that overlap new range.
     * Overlap exists unless (existing.checkout_date <= new.checkin OR existing.checkin_date >= new.checkout)
     */
    public boolean isRoomAvailable(int roomId, Date checkin, Date checkout) {
        String sql = "SELECT COUNT(*) FROM Reservation WHERE room_id = ? " +
                     "AND NOT (checkout_date <= ? OR checkin_date >= ?)";
        try (Connection conn = databaseConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            ps.setDate(2, checkin);   // existing checkout <= new checkin -> no overlap
            ps.setDate(3, checkout);  // existing checkin >= new checkout -> no overlap
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt(1);
                    return count == 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false; // conservative: if error, treat as not available
    }

    // Utility: get price per night for a room
    public BigDecimal getPricePerNight(int roomId) {
        String sql = "SELECT price_per_night FROM Room WHERE room_id = ?";
        try (Connection conn = databaseConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal("price_per_night");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }
}
