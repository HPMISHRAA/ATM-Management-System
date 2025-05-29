package com.atm.gui;

import com.atm.dao.UserDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TransactionHistoryFrame extends JFrame {

    private String cardNumber;
    private UserDAO userDAO = new UserDAO();

    public TransactionHistoryFrame(String cardNumber) {
        super("Transaction History");
        this.cardNumber = cardNumber;

        // Table columns
        String[] columns = {"Transaction Type", "Amount (₹)", "Date & Time"};

        // Table model (non-editable cells)
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        // Fetch transaction data and add to model
        try (ResultSet rs = userDAO.getTransactionHistory(cardNumber)) {
            while (rs != null && rs.next()) {
                String type = rs.getString("transaction_type");
                double amount = rs.getDouble("amount");
                String date = rs.getString("transaction_date");

                model.addRow(new Object[]{type, amount, date});
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching transaction history.", "Error", JOptionPane.ERROR_MESSAGE);
        }

        setLayout(new BorderLayout());
        add(scrollPane, BorderLayout.CENTER);

        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setVisible(true);
    }
}
