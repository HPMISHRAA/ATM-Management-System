package com.atm.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import com.atm.dao.UserDAO;

public class MainMenuFrame extends JFrame {

	private String cardNumber;
	private UserDAO userDAO = new UserDAO();
	private Timer logoutTimer;
	private static final int TIMEOUT = 2 * 60 * 1000; // 2 minutes

	public MainMenuFrame(String cardNumber) {
		super("ATM Main Menu");
		this.cardNumber = cardNumber;

		// === Main Panel with padding ===
		JPanel mainPanel = new JPanel();
		mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
		mainPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
		mainPanel.setBackground(new Color(240, 248, 255)); // light blue

		JLabel welcomeLabel = new JLabel("Welcome, Hari Prasad! ");
		welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
		welcomeLabel.setForeground(new Color(33, 37, 41));

		mainPanel.add(welcomeLabel);
		mainPanel.add(Box.createVerticalStrut(20));

		// === Buttons ===
		String[] buttonLabels = { "Withdraw", "Deposit", "Check Balance", "Transaction History", "Change PIN",
				"Logout" };

		JButton[] buttons = new JButton[buttonLabels.length];

		for (int i = 0; i < buttonLabels.length; i++) {
			buttons[i] = new JButton(buttonLabels[i]);
			buttons[i].setAlignmentX(Component.CENTER_ALIGNMENT);
			buttons[i].setFont(new Font("Segoe UI", Font.PLAIN, 14));
			buttons[i].setBackground(new Color(0, 123, 255));
			buttons[i].setForeground(Color.WHITE);
			buttons[i].setFocusPainted(false);
			buttons[i].setPreferredSize(new Dimension(200, 40));
			buttons[i].setMaximumSize(new Dimension(200, 40));
			mainPanel.add(buttons[i]);
			mainPanel.add(Box.createVerticalStrut(10));
		}

		// === Actions ===
		JButton withdrawButton = buttons[0];
		JButton depositButton = buttons[1];
		JButton balanceButton = buttons[2];
		JButton transactionHistoryButton = buttons[3];
		JButton changePinButton = buttons[4];
		JButton logoutButton = buttons[5];

		balanceButton.addActionListener(e -> {
			double balance = userDAO.getBalance(cardNumber);
			String message = (balance >= 0) ? "Your balance is: ₹ " + balance : "Error retrieving balance.";
			JOptionPane.showMessageDialog(this, message);
			resetLogoutTimer();
		});

		withdrawButton.addActionListener(e -> {
			String input = JOptionPane.showInputDialog(this, "Enter amount to withdraw:");
			if (input != null) {
				try {
					double amount = Double.parseDouble(input);
					if (amount <= 0) {
						JOptionPane.showMessageDialog(this, "Please enter a positive amount.");
						return;
					}
					boolean success = userDAO.withdrawAmount(cardNumber, amount);
					JOptionPane.showMessageDialog(this, success ? "Withdrawal successful. Amount: ₹ " + amount
							: "Insufficient balance or error occurred.");
				} catch (NumberFormatException ex) {
					JOptionPane.showMessageDialog(this, "Invalid amount entered.");
				}
			}
			resetLogoutTimer();
		});

		depositButton.addActionListener(e -> {
			String input = JOptionPane.showInputDialog(this, "Enter amount to deposit:");
			if (input != null) {
				try {
					double amount = Double.parseDouble(input);
					if (amount <= 0) {
						JOptionPane.showMessageDialog(this, "Please enter a positive amount.");
						return;
					}
					boolean success = userDAO.depositAmount(cardNumber, amount);
					JOptionPane.showMessageDialog(this,
							success ? "Deposit successful. Amount: ₹ " + amount : "Error occurred during deposit.");
				} catch (NumberFormatException ex) {
					JOptionPane.showMessageDialog(this, "Invalid amount entered.");
				}
			}
			resetLogoutTimer();
		});

		transactionHistoryButton.addActionListener(e -> {
			new TransactionHistoryFrame(cardNumber);
			resetLogoutTimer();
		});

		changePinButton.addActionListener(e -> {
			new ChangePinFrame(cardNumber);
			resetLogoutTimer();
		});

		logoutButton.addActionListener(e -> {
			logout();
		});

		// === Logout timer ===
		logoutTimer = new Timer(TIMEOUT, e -> {
			JOptionPane.showMessageDialog(this, "Session timed out due to inactivity.");
			logout();
		});
		logoutTimer.setRepeats(false);
		logoutTimer.start();

		addUserActivityListeners();
		add(mainPanel);

		setSize(350, 450);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setVisible(true);
	}

	private void logout() {
		dispose();
		new LoginFrame();
	}

	private void resetLogoutTimer() {
		if (logoutTimer != null) {
			logoutTimer.restart();
		}
	}

	private void addUserActivityListeners() {
		for (Component comp : getContentPane().getComponents()) {
			if (comp instanceof JButton) {
				((JButton) comp).addActionListener(e -> resetLogoutTimer());
			}
		}
		this.addMouseMotionListener(new MouseMotionAdapter() {
			public void mouseMoved(MouseEvent e) {
				resetLogoutTimer();
			}
		});
		this.addKeyListener(new KeyAdapter() {
			public void keyPressed(KeyEvent e) {
				resetLogoutTimer();
			}
		});
		this.setFocusable(true);
		this.requestFocusInWindow();
	}
}
