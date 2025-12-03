package ui;

import javax.swing.*;
import java.awt.*;

/**
 * MainFrame - simple launcher window with buttons to open dialogs.
 */
public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Hospitality Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 320);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel p = new JPanel();
        p.setLayout(new GridLayout(5, 1, 8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JButton bAddHotel = new JButton("Add Hotel");
        JButton bAddRoom = new JButton("Add Room");
        JButton bAddGuest = new JButton("Add Guest");
        JButton bAddReservation = new JButton("Add Reservation");
        JButton bViewReservations = new JButton("View Reservations (Console)");

        bAddHotel.addActionListener(e -> new AddHotelDialog(this).setVisible(true));
        bAddRoom.addActionListener(e -> new AddRoomDialog(this).setVisible(true));
        bAddGuest.addActionListener(e -> new AddGuestDialog(this).setVisible(true));
        bAddReservation.addActionListener(e -> new AddReservationDialog(this).setVisible(true));
        bViewReservations.addActionListener(e -> {
            // simple list to console - ReservationDAO.listReservations() prints to console
            new dao.ReservationDAO().listReservations();
            JOptionPane.showMessageDialog(this, "Reservations printed to console.");
        });

        p.add(bAddHotel);
        p.add(bAddRoom);
        p.add(bAddGuest);
        p.add(bAddReservation);
        p.add(bViewReservations);

        add(p);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame f = new MainFrame();
            f.setVisible(true);
        });
    }
}