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
        setTitle("OEBP Administration Panel - Welcome, " + admin.getName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        headerPanel.setBackground(StyleUtil.PRIMARY_BLUE);

        JLabel titleLabel = new JLabel("Online Electricity Bill Payment System (OEBP)");
        titleLabel.setFont(StyleUtil.TITLE_FONT);
        titleLabel.setForeground(StyleUtil.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JPanel userPanel = new JPanel(new GridBagLayout());
        userPanel.setOpaque(false);
        GridBagConstraints uGbc = new GridBagConstraints();
        uGbc.insets = new Insets(0, 10, 0, 10);

        JLabel welcome = new JLabel("Logged in as: " + admin.getName());
        welcome.setForeground(StyleUtil.WHITE);
        userPanel.add(welcome, uGbc);

        JButton logoutBtn = new JButton("Logout");
        StyleUtil.styleSecondaryButton(logoutBtn);
        logoutBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });
        userPanel.add(logoutBtn, uGbc);
        headerPanel.add(userPanel, BorderLayout.EAST);

        // Tabs
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(StyleUtil.LABEL_FONT);
        tabbedPane.addTab("Consumer Records", createConsumerPanel());
        tabbedPane.addTab("Bill Generation", createBillGenerationPanel());
        tabbedPane.addTab("Payment Transactions", createTransactionsPanel());

        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createConsumerPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(StyleUtil.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] cols = { "Consumer ID", "Meter Number", "Consumer Name", "Address", "Tariff Type" };
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(StyleUtil.BODY_FONT);
        refreshConsumerTable(model);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new GridBagLayout());
        southPanel.setBackground(StyleUtil.WHITE);
        GridBagConstraints sGbc = new GridBagConstraints();
        sGbc.insets = new Insets(10, 10, 10, 10);

        JButton refreshBtn = new JButton("Refresh Records");
        StyleUtil.styleButton(refreshBtn);
        refreshBtn.addActionListener(e -> refreshConsumerTable(model));

        JButton deleteBtn = new JButton("Delete Consumer");
        StyleUtil.styleButton(deleteBtn);
        deleteBtn.setForeground(StyleUtil.FAILED_RED);
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int id = (int) model.getValueAt(row, 0);
                if (consumerDAO.deleteConsumer(id)) {
                    JOptionPane.showMessageDialog(this, "Consumer record deleted.");
                    refreshConsumerTable(model);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a consumer to delete.");
            }
        });

        southPanel.add(refreshBtn, sGbc);
        southPanel.add(deleteBtn, sGbc);
        panel.add(southPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshConsumerTable(DefaultTableModel model) {
        model.setRowCount(0);
        List<Consumer> consumers = consumerDAO.getAllConsumers();
        for (Consumer c : consumers) {
            model.addRow(new Object[] { c.getConsumerId(), c.getMeterNumber(), c.getConsumerName(), c.getAddress(),
                    c.getTariffType() });
        }
    }

    private JPanel createBillGenerationPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(StyleUtil.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField cidField = new JTextField(15);
        JTextField monthField = new JTextField(15);
        JTextField unitsField = new JTextField(15);
        JLabel rateLabel = new JLabel("Rate: ₹0.0 / unit");

        cidField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                try {
                    int id = Integer.parseInt(cidField.getText());
                    // We don't have a direct getConsumerById in DAO yet, but we'll manage or fetch
                    // list
                    List<Consumer> list = consumerDAO.getAllConsumers();
                    for (Consumer c : list) {
                        if (c.getConsumerId() == id) {
                            double rate = c.getTariffType().equals("DOMESTIC") ? 7.5 : 12.0;
                            rateLabel.setText("Rate: ₹" + rate + " / unit (" + c.getTariffType() + ")");
                            break;
                        }
                    }
                } catch (Exception ex) {
                }
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Consumer ID:"), gbc);
        gbc.gridx = 1;
        panel.add(cidField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Billing Month (e.g. Jan 2026):"), gbc);
        gbc.gridx = 1;
        panel.add(monthField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Units Consumed:"), gbc);
        gbc.gridx = 1;
        panel.add(unitsField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Tariff Calculation:"), gbc);
        gbc.gridx = 1;
        panel.add(rateLabel, gbc);

        JButton submitBtn = new JButton("Generate Bill");
        StyleUtil.styleButton(submitBtn);
        submitBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(cidField.getText());
                String month = monthField.getText();
                double units = Double.parseDouble(unitsField.getText());

                double rate = rateLabel.getText().contains("DOMESTIC") ? 7.5 : 12.0;
                double amount = units * rate;

                Bill bill = new Bill(0, id, month, units, amount, new Date(System.currentTimeMillis() + 864000000L),
                        "UNPAID");
                if (billDAO.generateBill(bill)) {
                    JOptionPane.showMessageDialog(this, "Bill Generated! Amount: ₹" + amount);
                } else {
                    JOptionPane.showMessageDialog(this, "Error: Consumer ID not valid.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Numeric input required for ID and Units.");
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
        panel.setBackground(StyleUtil.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] cols = { "Transaction ID", "Bill ID", "Consumer ID", "Amount Paid", "Payment Date", "Status" };
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);
        table.setRowHeight(25);

        JButton refreshBtn = new JButton("Fetch All Payments");
        StyleUtil.styleButton(refreshBtn);
        refreshBtn.addActionListener(e -> refreshTransactions(model));

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(refreshBtn, BorderLayout.SOUTH);
        refreshTransactions(model);
        return panel;
    }

    private void refreshTransactions(DefaultTableModel model) {
        model.setRowCount(0);
        List<Payment> list = paymentDAO.getAllPayments();
        for (Payment p : list) {
            // Fetching consumer_id manually or updating PaymentDAO if needed
            model.addRow(new Object[] {
                    p.getRazorpayPaymentId(), p.getBillId(), "Fetching..", p.getAmount(),
                    p.getPaymentDate(), p.getPaymentStatus()
            });
        }
    }
}
