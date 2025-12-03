package ui;

import dao.GuestDAO;
import dao.HotelDAO;
import dao.ReservationDAO;
import dao.RoomDAO;
import model.Guest;
import model.Hotel;
import model.Reservation;
import model.Room;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

/**
 * Dialog to create a reservation. Simple date input (yyyy-MM-dd).
 */
public class AddReservationDialog extends JDialog {

    private JComboBox<Hotel> cbHotels;
    private JComboBox<Room> cbRooms;
    private JComboBox<Guest> cbGuests;
    private JTextField tfCheckin = new JTextField(10);
    private JTextField tfCheckout = new JTextField(10);

    private HotelDAO hotelDAO = new HotelDAO();
    private RoomDAO roomDAO = new RoomDAO();
    private GuestDAO guestDAO = new GuestDAO();
    private ReservationDAO reservationDAO = new ReservationDAO();

    public AddReservationDialog(Frame owner) {
        super(owner, "Add Reservation", true);
        initUI();
        pack();
        setLocationRelativeTo(owner);
    }

    private void initUI() {
        List<Hotel> hotels = hotelDAO.listHotels();
        if (hotels.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hotels found. Add a hotel first.", "Info", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            return;
        }
        cbHotels = new JComboBox<>(hotels.toArray(new Hotel[0]));
        cbHotels.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            return new JLabel(value.getName() + " (id:" + value.getHotelId() + ")");
        });

        cbHotels.addActionListener(e -> loadRoomsForSelectedHotel());

        // guests
        List<Guest> guests = guestDAO.listGuests();
        if (guests.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No guests found. Add a guest first.", "Info", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            return;
        }
        cbGuests = new JComboBox<>(guests.toArray(new Guest[0]));
        cbGuests.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            return new JLabel(value.getName() + " (id:" + value.getGuestId() + ")");
        });

        cbRooms = new JComboBox<>();
        loadRoomsForSelectedHotel(); // populate initial rooms

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("Hotel:"));
        form.add(cbHotels);
        form.add(new JLabel("Room:"));
        form.add(cbRooms);
        form.add(new JLabel("Guest:"));
        form.add(cbGuests);
        form.add(new JLabel("Check-in (yyyy-MM-dd):"));
        form.add(tfCheckin);
        form.add(new JLabel("Check-out (yyyy-MM-dd):"));
        form.add(tfCheckout);

        JButton bSave = new JButton("Book");
        JButton bCancel = new JButton("Cancel");
        bSave.addActionListener(e -> onBook());
        bCancel.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(bCancel);
        buttons.add(bSave);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);
    }

    private void loadRoomsForSelectedHotel() {
        Hotel h = (Hotel) cbHotels.getSelectedItem();
        if (h == null) return;
        List<Room> rooms = roomDAO.listRooms(h.getHotelId());
        cbRooms.setModel(new DefaultComboBoxModel<>(rooms.toArray(new Room[0])));
        cbRooms.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            if (value == null) return new JLabel("No rooms");
            String label = value.getRoomNumber() + " - " + value.getType() + " (₹" + value.getPricePerNight() + ")";
            return new JLabel(label);
        });
    }

    private void onBook() {
        try {
            Room room = (Room) cbRooms.getSelectedItem();
            Guest guest = (Guest) cbGuests.getSelectedItem();
            if (room == null || guest == null) {
                JOptionPane.showMessageDialog(this, "Room and Guest must be selected.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String in = tfCheckin.getText().trim();
            String out = tfCheckout.getText().trim();
            if (in.isEmpty() || out.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter both check-in and check-out dates.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Date checkin = Date.valueOf(in);
            Date checkout = Date.valueOf(out);
            if (!checkout.after(checkin)) {
                JOptionPane.showMessageDialog(this, "Check-out must be after check-in.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // check availability using RoomDAO
            boolean available = roomDAO.isRoomAvailable(room.getRoomId(), checkin, checkout);
            if (!available) {
                JOptionPane.showMessageDialog(this, "Room is not available for selected dates.", "Unavailable", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // create reservation object
            Reservation r = new Reservation();
            r.setGuestId(guest.getGuestId());
            r.setRoomId(room.getRoomId());
            r.setCheckinDate(checkin);
            r.setCheckoutDate(checkout);

            int resId = reservationDAO.createReservation(r);
            if (resId > 0) {
                JOptionPane.showMessageDialog(this, "Reservation created (id=" + resId + "). Total cost: ₹" + r.getTotalCost());
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to create reservation. See console.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalArgumentException iae) {
            JOptionPane.showMessageDialog(this, "Date format invalid. Use yyyy-MM-dd.", "Validation", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error booking reservation: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}
