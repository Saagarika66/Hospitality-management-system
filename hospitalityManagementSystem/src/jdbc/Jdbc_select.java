package jdbc;

import dao.HotelDAO;
import dao.RoomDAO;
import dao.GuestDAO;
import dao.ReservationDAO;
import model.Hotel;
import model.Room;
import model.Guest;
import model.Reservation;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

public class Jdbc_select {
    public static void main(String[] args) {
        HotelDAO hotelDAO = new HotelDAO();
        RoomDAO roomDAO = new RoomDAO();
        GuestDAO guestDAO = new GuestDAO();
        ReservationDAO resDAO = new ReservationDAO();

        // 1) Ensure at least one hotel exists; if none, create one.
        List<Hotel> hotels = hotelDAO.listHotels();
        Hotel hotel;
        if (hotels.isEmpty()) {
            hotel = new Hotel("Demo Hotel", "Demo City", "Pool");
            hotelDAO.addHotel(hotel);
            System.out.println("Created hotel id: " + hotel.getHotelId());
        } else {
            hotel = hotels.get(0);
            System.out.println("Using existing hotel id: " + hotel.getHotelId());
        }

        // 2) Add a room to that hotel
        Room room = new Room(hotel.getHotelId(), "101", "Deluxe", new BigDecimal("2500.00"));
        roomDAO.addRoom(room);
        System.out.println("Added room id: " + room.getRoomId());

        // 3) Add a guest
        Guest guest = new Guest("Alex Johnson", "alex@example.com", "+911234567890");
        guestDAO.addGuest(guest);
        System.out.println("Added guest id: " + guest.getGuestId());

        // 4) Make a reservation (checkin: 2025-12-10, checkout: 2025-12-12)
        Date checkin = Date.valueOf("2025-12-10");
        Date checkout = Date.valueOf("2025-12-12");
        Reservation r = new Reservation();
        r.setGuestId(guest.getGuestId());
        r.setRoomId(room.getRoomId());
        r.setCheckinDate(checkin);
        r.setCheckoutDate(checkout);

        int resId = resDAO.createReservation(r);
        if (resId > 0) System.out.println("Reservation created with id: " + resId + ", total cost: " + r.getTotalCost());
        else System.out.println("Failed to create reservation.");

        // 5) Try overlapping reservation (should fail)
        Reservation r2 = new Reservation();
        r2.setGuestId(guest.getGuestId());
        r2.setRoomId(room.getRoomId());
        // This overlaps (checkin inside previous reservation)
        r2.setCheckinDate(Date.valueOf("2025-12-11"));
        r2.setCheckoutDate(Date.valueOf("2025-12-13"));

        int resId2 = resDAO.createReservation(r2);
        if (resId2 > 0) System.out.println("Overlapping reservation created unexpectedly: " + resId2);
        else System.out.println("Overlapping reservation correctly blocked.");

        // 6) List reservations
        System.out.println("Current reservations:");
        resDAO.listReservations();
    }
}
