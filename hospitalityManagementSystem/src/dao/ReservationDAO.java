package dao;

import model.Reservation;
import java.sql.*;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.time.LocalDate;

public class ReservationDAO {

    // Create a reservation with transaction and availability check
    // Returns generated reservation id on success, or -1 on failure.
    public int createReservation(Reservation r) {
        String checkSql = "SELECT COUNT(*) FROM Reservation WHERE room_id = ? " +
                          "AND NOT (checkout_date <= ? OR checkin_date >= ?)";
        String insertSql = "INSERT INTO Reservation (guest_id, room_id, checkin_date, checkout_date, total_cost) VALUES (?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = databaseConnector.getConnection();
            if (conn == null) throw new SQLException("Connection is null");

            conn.setAutoCommit(false); // begin transaction

            // 1) double-check availability (inside transaction)
            try (PreparedStatement psCheck = conn.prepareStatement(checkSql)) {
                psCheck.setInt(1, r.getRoomId());
                psCheck.setDate(2, r.getCheckinDate());
                psCheck.setDate(3, r.getCheckoutDate());
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        conn.rollback();
                        System.out.println("Room is not available for the chosen dates.");
                        return -1;
                    }
                }
            }

            // 2) compute total cost based on price per night (get from RoomDAO)
            RoomDAO roomDAO = new RoomDAO();
            BigDecimal price = roomDAO.getPricePerNight(r.getRoomId());
            BigDecimal total = calculateTotalCost(price, r.getCheckinDate(), r.getCheckoutDate());
            r.setTotalCost(total);

            // 3) insert reservation
            try (PreparedStatement psIns = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                psIns.setInt(1, r.getGuestId());
                psIns.setInt(2, r.getRoomId());
                psIns.setDate(3, r.getCheckinDate());
                psIns.setDate(4, r.getCheckoutDate());
                psIns.setBigDecimal(5, r.getTotalCost());
                psIns.executeUpdate();
                try (ResultSet keys = psIns.getGeneratedKeys()) {
                    if (keys.next()) {
                        int id = keys.getInt(1);
                        conn.commit();
                        return id;
                    } else {
                        conn.rollback();
                        return -1;
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (Exception ex) {}
            return -1;
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); if (conn != null) conn.close(); } catch (Exception ignore) {}
        }
    }

    // Calculate nights * price. Treat same-day checkout (0 days) as 1 night.
    public BigDecimal calculateTotalCost(BigDecimal nightlyPrice, Date checkin, Date checkout) {
        long millisPerDay = 24L * 60 * 60 * 1000;
        long diff = checkout.getTime() - checkin.getTime();
        long days = diff / millisPerDay;
        if (days <= 0) days = 1;
        return nightlyPrice.multiply(BigDecimal.valueOf(days));
    }

    // Optional: list reservations
    public void listReservations() {
        String sql = "SELECT r.reservation_id, r.guest_id, g.name as guest_name, r.room_id, r.checkin_date, r.checkout_date, r.total_cost " +
                     "FROM Reservation r JOIN Guest g ON r.guest_id = g.guest_id";
        try (Connection conn = databaseConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                System.out.println("ResId: " + rs.getInt("reservation_id") +
                                   ", Guest: " + rs.getString("guest_name") +
                                   ", Room: " + rs.getInt("room_id") +
                                   ", " + rs.getDate("checkin_date") + " -> " + rs.getDate("checkout_date") +
                                   ", Cost: " + rs.getBigDecimal("total_cost"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
