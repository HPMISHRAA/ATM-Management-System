package com.atm.gui;

import javax.swing.*;
import java.awt.*;
import com.atm.dao.UserDAO;

public class LoginFrame extends JFrame {

	private JTextField cardNumberField;
	private JPasswordField pinField;
	private JButton loginButton;
	private UserDAO userDAO;

	public LoginFrame() {
		super("ATM Login");
		userDAO = new UserDAO();

		setLayout(new GridLayout(3, 2, 10, 10));

		JLabel cardNumberLabel = new JLabel("Card Number:");
		cardNumberField = new JTextField();

		JLabel pinLabel = new JLabel("PIN:");
		pinField = new JPasswordField();

		loginButton = new JButton("Login");

		add(cardNumberLabel);
		add(cardNumberField);
		add(pinLabel);
		add(pinField);
		add(new JLabel()); // empty placeholder
		add(loginButton);

		loginButton.addActionListener(e -> {
			String cardNumber = cardNumberField.getText();
			String pin = new String(pinField.getPassword());

			if (userDAO.validateUser(cardNumber, pin)) {
				JOptionPane.showMessageDialog(LoginFrame.this, "Login successful!");
				new MainMenuFrame(cardNumber); // open main menu
				dispose(); // close login frame
			} else {
				JOptionPane.showMessageDialog(LoginFrame.this, "Invalid card number or PIN.", "Error",
						JOptionPane.ERROR_MESSAGE);
			}
		});

		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(300, 150);
		setLocationRelativeTo(null);
		setVisible(true);
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(LoginFrame::new);
	}
}
