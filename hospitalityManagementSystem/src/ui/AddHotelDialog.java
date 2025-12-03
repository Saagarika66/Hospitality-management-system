package ui;

import model.Hotel;
import dao.HotelDAO;

import javax.swing.*;
import java.awt.*;

/**
 * Simple modal dialog to add a hotel.
 */
public class AddHotelDialog extends JDialog {

    private JTextField tfName = new JTextField(20);
    private JTextField tfLocation = new JTextField(20);
    private JTextField tfAmenities = new JTextField(20);

    public AddHotelDialog(Frame owner) {
        super(owner, "Add Hotel", true);
        initUI();
        pack();
        setLocationRelativeTo(owner);
    }

    private void initUI() {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("Name:"));
        form.add(tfName);
        form.add(new JLabel("Location:"));
        form.add(tfLocation);
        form.add(new JLabel("Amenities (comma):"));
        form.add(tfAmenities);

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
        String name = tfName.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Hotel h = new Hotel(name, tfLocation.getText().trim(), tfAmenities.getText().trim());
        try {
            new HotelDAO().addHotel(h);
            JOptionPane.showMessageDialog(this, "Hotel added (id=" + h.getHotelId() + ")");
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding hotel: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}