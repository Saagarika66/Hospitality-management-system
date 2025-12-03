package dao;

import model.Hotel;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HotelDAO {

    // Insert a hotel
    public void addHotel(Hotel h) {
        String sql = "INSERT INTO Hotel (name, location, amenities) VALUES (?, ?, ?)";
        try (Connection conn = databaseConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, h.getName());
            ps.setString(2, h.getLocation());
            ps.setString(3, h.getAmenities());
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                h.setHotelId(keys.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // List all hotels
    public List<Hotel> listHotels() {
        List<Hotel> list = new ArrayList<>();
        String sql = "SELECT hotel_id, name, location, amenities FROM Hotel";
        try (Connection conn = databaseConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Hotel h = new Hotel();
                h.setHotelId(rs.getInt("hotel_id"));
                h.setName(rs.getString("name"));
                h.setLocation(rs.getString("location"));
                h.setAmenities(rs.getString("amenities"));
                list.add(h);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}

