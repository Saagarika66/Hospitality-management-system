package ui;

import dao.HotelDAO;
import dao.RoomDAO;
import model.Hotel;
import model.Room;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * Modal dialog to add a room. Provides a hotel dropdown populated from DB.
 */
public class AddRoomDialog extends JDialog {

    private JComboBox<Hotel> cbHotels;
    private JTextField tfNumber = new JTextField(10);
    private JTextField tfType = new JTextField(10);
    private JTextField tfPrice = new JTextField(10);

    public AddRoomDialog(Frame owner) {
        super(owner, "Add Room", true);
        initUI();
        pack();
        setLocationRelativeTo(owner);
    }

    private void initUI() {
        // load hotels
        List<Hotel> hotels = new HotelDAO().listHotels();
        if (hotels.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hotels found. Please add a hotel first.", "Info", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            return;
        }

        cbHotels = new JComboBox<>(hotels.toArray(new Hotel[0]));
        cbHotels.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            return new JLabel(value.getName() + " (id:" + value.getHotelId() + ")");
        });

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("Hotel:"));
        form.add(cbHotels);
        form.add(new JLabel("Room Number:"));
        form.add(tfNumber);
        form.add(new JLabel("Type:"));
        form.add(tfType);
        form.add(new JLabel("Price per night:"));
        form.add(tfPrice);

        JButton bSave = new JButton("Save");
        JButton bCancel = new JButton("Cancel");
        bSave.addActionListener(e -> onSave());
        bCancel.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(bCancel);
        buttons.add(bSave);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);
    }

    private void onSave() {
        try {
            Hotel selected = (Hotel) cbHotels.getSelectedItem();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Select a hotel.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String number = tfNumber.getText().trim();
            String type = tfType.getText().trim();
            String priceStr = tfPrice.getText().trim();
            if (number.isEmpty() || priceStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Room number and price are required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            BigDecimal price = new BigDecimal(priceStr);

            Room r = new Room(selected.getHotelId(), number, type, price);
            new RoomDAO().addRoom(r);
            JOptionPane.showMessageDialog(this, "Room added (id=" + r.getRoomId() + ")");
            dispose();
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Price must be a number.", "Validation", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding room: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}
