package com.atm.gui;

import com.atm.dao.UserDAO;
import javax.swing.*;
import java.awt.*;

public class ChangePinFrame extends JFrame {

    private String cardNumber;
    private UserDAO userDAO = new UserDAO();

    public ChangePinFrame(String cardNumber) {
        super("Change PIN");
        this.cardNumber = cardNumber;

        JLabel currentPinLabel = new JLabel("Current PIN:");
        JPasswordField currentPinField = new JPasswordField();

        JLabel newPinLabel = new JLabel("New PIN:");
        JPasswordField newPinField = new JPasswordField();

        JLabel confirmPinLabel = new JLabel("Confirm New PIN:");
        JPasswordField confirmPinField = new JPasswordField();

        JButton changePinButton = new JButton("Change PIN");

        setLayout(new GridLayout(5, 2, 10, 10));
        add(currentPinLabel);
        add(currentPinField);
        add(newPinLabel);
        add(newPinField);
        add(confirmPinLabel);
        add(confirmPinField);
        add(new JLabel()); // empty placeholder
        add(changePinButton);

        changePinButton.addActionListener(e -> {
            String currentPin = new String(currentPinField.getPassword());
            String newPin = new String(newPinField.getPassword());
            String confirmPin = new String(confirmPinField.getPassword());

            if (newPin.isEmpty() || confirmPin.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter all fields.");
                return;
            }

            if (!newPin.equals(confirmPin)) {
                JOptionPane.showMessageDialog(this, "New PIN and Confirm PIN do not match.");
                return;
            }

            // Optional: verify current PIN correctness if you store it securely
            // boolean validCurrentPin = userDAO.verifyPin(cardNumber, currentPin);
            // if (!validCurrentPin) {
            //     JOptionPane.showMessageDialog(this, "Current PIN is incorrect.");
            //     return;
            // }

            boolean success = userDAO.changePin(cardNumber, newPin);
            if (success) {
                JOptionPane.showMessageDialog(this, "PIN changed successfully!");
                dispose(); // Close this window after success
            } else {
                JOptionPane.showMessageDialog(this, "Error changing PIN. Try again.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        setSize(350, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setVisible(true);
    }
}
