package com.oebp.view;

import com.oebp.dao.BillDAO;
import com.oebp.dao.ConsumerDAO;
import com.oebp.dao.PaymentDAO;
import com.oebp.model.Bill;
import com.oebp.model.Consumer;
import com.oebp.model.Payment;
import com.oebp.model.User;
import com.oebp.util.StyleUtil;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.util.List;

public class AdminDashboardFrame extends JFrame {
    private User admin;
    private ConsumerDAO consumerDAO = new ConsumerDAO();
    private BillDAO billDAO = new BillDAO();
    private PaymentDAO paymentDAO = new PaymentDAO();

    public AdminDashboardFrame(User admin) {
        this.admin = admin;
        setTitle("OEBP Admin - " + admin.getName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        headerPanel.setBackground(StyleUtil.BACKGROUND_COLOR);

        JLabel titleLabel = new JLabel("OEBP Administration Panel");
        titleLabel.setFont(StyleUtil.TITLE_FONT);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userPanel.setOpaque(false);
        userPanel.add(new JLabel("Welcome, Admin (" + admin.getUsername() + ")"));
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });
        userPanel.add(logoutBtn);
        headerPanel.add(userPanel, BorderLayout.EAST);

        // Sidebar or Tabbed Pane
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Consumer Records", createConsumerPanel());
        tabbedPane.addTab("Bill Generation", createBillGenerationPanel());
        tabbedPane.addTab("Payment Transactions", createTransactionsPanel());

        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createConsumerPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = { "Consumer ID", "Meter No", "Address", "Tariff Type" };
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);
        refreshConsumerTable(model);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshBtn = new JButton("Refresh Table");
        refreshBtn.addActionListener(e -> refreshConsumerTable(model));

        JButton deleteBtn = new JButton("Delete Record");
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int id = (int) model.getValueAt(row, 0);
                if (consumerDAO.deleteConsumer(id)) {
                    JOptionPane.showMessageDialog(this, "Record Deleted Successfully");
                    refreshConsumerTable(model);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a row to delete");
            }
        });

        southPanel.add(refreshBtn);
        southPanel.add(deleteBtn);
        panel.add(southPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshConsumerTable(DefaultTableModel model) {
        model.setRowCount(0);
        List<Consumer> consumers = consumerDAO.getAllConsumers();
        for (Consumer c : consumers) {
            model.addRow(new Object[] { c.getConsumerId(), c.getMeterNumber(), c.getAddress(), c.getTariffType() });
        }
    }

    private JPanel createBillGenerationPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField cIdField = new JTextField(15);
        JTextField monthField = new JTextField(15);
        JTextField unitsField = new JTextField(15);
        JTextField rateField = new JTextField("10.0", 15);

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Consumer ID:"), gbc);
        gbc.gridx = 1;
        panel.add(cIdField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Billing Month:"), gbc);
        gbc.gridx = 1;
        panel.add(monthField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Units Consumed:"), gbc);
        gbc.gridx = 1;
        panel.add(unitsField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Rate per Unit:"), gbc);
        gbc.gridx = 1;
        panel.add(rateField, gbc);

        JButton submitBtn = new JButton("Generate Bill Now");
        submitBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(cIdField.getText());
                String month = monthField.getText();
                double units = Double.parseDouble(unitsField.getText());
                double rate = Double.parseDouble(rateField.getText());
                double amount = units * rate;

                Bill bill = new Bill(0, id, month, units, amount, new Date(System.currentTimeMillis() + 864000000L),
                        "PENDING");
                if (billDAO.generateBill(bill)) {
                    JOptionPane.showMessageDialog(this, "Bill for ₹" + amount + " generated successfully.");
                } else {
                    JOptionPane.showMessageDialog(this, "Error generating bill.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid numeric data.");
            }
        });
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(30, 10, 10, 10);
        panel.add(submitBtn, gbc);

        return panel;
    }

    private JPanel createTransactionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = { "ID", "Bill ID", "Transaction ID", "Amount", "Date", "Status" };
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);

        JButton refreshBtn = new JButton("Fetch All Payments");
        refreshBtn.addActionListener(e -> {
            model.setRowCount(0);
            List<Payment> payments = paymentDAO.getAllPayments();
            for (Payment p : payments) {
                model.addRow(new Object[] { p.getPaymentId(), p.getBillId(), p.getRazorpayPaymentId(), p.getAmount(),
                        p.getPaymentDate(), p.getPaymentStatus() });
            }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(refreshBtn, BorderLayout.SOUTH);
        return panel;
    }
}
