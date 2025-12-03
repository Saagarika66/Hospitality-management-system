package ui;

import dao.GuestDAO;
import model.Guest;

import javax.swing.*;
import java.awt.*;

/**
 * Simple dialog to add guest.
 */
public class AddGuestDialog extends JDialog {

    private JTextField tfName = new JTextField(20);
    private JTextField tfEmail = new JTextField(20);
    private JTextField tfPhone = new JTextField(15);

    public AddGuestDialog(Frame owner) {
        super(owner, "Add Guest", true);
        initUI();
        pack();
        setLocationRelativeTo(owner);
    }

    private void initUI() {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("Name:"));
        form.add(tfName);
        form.add(new JLabel("Email:"));
        form.add(tfEmail);
        form.add(new JLabel("Phone:"));
        form.add(tfPhone);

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
        Guest g = new Guest(name, tfEmail.getText().trim(), tfPhone.getText().trim());
        try {
            new GuestDAO().addGuest(g);
            JOptionPane.showMessageDialog(this, "Guest added (id=" + g.getGuestId() + ")");
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding guest: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}
