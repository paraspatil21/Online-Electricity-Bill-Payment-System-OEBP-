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
import java.util.List;

public class CustomerDashboardFrame extends JFrame {
    private User user;
    private Consumer consumer;
    private ConsumerDAO consumerDAO = new ConsumerDAO();
    private BillDAO billDAO = new BillDAO();
    private PaymentDAO paymentDAO = new PaymentDAO();

    private JPanel mainContent;

    public CustomerDashboardFrame(User user) {
        this.user = user;
        this.consumer = consumerDAO.getConsumerByUserId(user.getUserId());

        setTitle("Electricity Pay - Home");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 700);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        if (consumer == null) {
            showProfileSetup();
        } else {
            initDashboard();
        }
    }

    private void showProfileSetup() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(StyleUtil.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel msg = new JLabel("Complete Consumer Profile");
        msg.setFont(StyleUtil.SUBTITLE_FONT);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(msg, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        panel.add(new JLabel("Meter No:"), gbc);
        JTextField mField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(mField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Address:"), gbc);
        JTextField aField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(aField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Plan:"), gbc);
        JComboBox<String> tCombo = new JComboBox<>(new String[] { "DOMESTIC", "COMMERCIAL" });
        gbc.gridx = 1;
        panel.add(tCombo, gbc);

        JButton saveBtn = new JButton("Save Profile");
        StyleUtil.styleButton(saveBtn);
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        panel.add(saveBtn, gbc);

        saveBtn.addActionListener(e -> {
            Consumer c = new Consumer(0, user.getUserId(), mField.getText(), aField.getText(),
                    (String) tCombo.getSelectedItem());
            if (consumerDAO.addConsumer(c)) {
                this.consumer = consumerDAO.getConsumerByUserId(user.getUserId());
                initDashboard();
            }
        });

        getContentPane().removeAll();
        add(panel, BorderLayout.CENTER);
        revalidate();
    }

    private void initDashboard() {
        getContentPane().removeAll();

        // 1. Blue Header
        JPanel header = new JPanel(new GridBagLayout());
        header.setBackground(StyleUtil.PRIMARY_BLUE);
        header.setPreferredSize(new Dimension(500, 70));
        JLabel title = new JLabel("Electricity Pay");
        title.setForeground(StyleUtil.WHITE);
        title.setFont(StyleUtil.TITLE_FONT);
        header.add(title);
        add(header, BorderLayout.NORTH);

        // 2. Main Content
        mainContent = new JPanel(new CardLayout());
        mainContent.setBackground(StyleUtil.WHITE);

        mainContent.add(createHomeScreen(), "HOME");
        mainContent.add(createBillsScreen(), "BILLS");
        mainContent.add(createHistoryScreen(), "HISTORY");
        mainContent.add(createProfileScreen(), "PROFILE");

        add(mainContent, BorderLayout.CENTER);

        // 3. Bottom Navigation
        JPanel bottomNav = new JPanel(new GridLayout(1, 4));
        bottomNav.setBackground(StyleUtil.WHITE);
        bottomNav.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, StyleUtil.BORDER_GRAY));

        bottomNav.add(createNavButton("Home", "HOME"));
        bottomNav.add(createNavButton("Bills", "BILLS"));
        bottomNav.add(createNavButton("History", "HISTORY"));
        bottomNav.add(createNavButton("Profile", "PROFILE"));

        add(bottomNav, BorderLayout.SOUTH);

        revalidate();
        repaint();
    }

    private JButton createNavButton(String label, String cardName) {
        JButton btn = new JButton(label);
        btn.setFont(StyleUtil.BODY_FONT);
        btn.setBackground(StyleUtil.WHITE);
        btn.setBorder(null);
        btn.setFocusPainted(false);
        btn.addActionListener(e -> {
            CardLayout cl = (CardLayout) mainContent.getLayout();
            cl.show(mainContent, cardName);
        });
        return btn;
    }

    private JPanel createHomeScreen() {
        JPanel home = new JPanel();
        home.setLayout(new BoxLayout(home, BoxLayout.Y_AXIS));
        home.setBackground(StyleUtil.WHITE);
        home.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel hello = new JLabel("Hello, " + user.getName());
        hello.setFont(StyleUtil.SUBTITLE_FONT);
        hello.setAlignmentX(Component.CENTER_ALIGNMENT);
        home.add(hello);
        home.add(Box.createRigidArea(new Dimension(0, 40)));

        // 2x2 Grid of Main Buttons
        JPanel grid = new JPanel(new GridLayout(2, 2, 20, 20));
        grid.setBackground(StyleUtil.WHITE);
        grid.setMaximumSize(new Dimension(400, 400));

        JButton payBtn = createGridButton("Pay Electricity Bill");
        payBtn.addActionListener(e -> showPendingBillDetails());

        JButton viewBtn = createGridButton("View Bills");
        viewBtn.addActionListener(e -> ((CardLayout) mainContent.getLayout()).show(mainContent, "BILLS"));

        JButton historyBtn = createGridButton("Payment History");
        historyBtn.addActionListener(e -> ((CardLayout) mainContent.getLayout()).show(mainContent, "HISTORY"));

        JButton profileBtn = createGridButton("Profile");
        profileBtn.addActionListener(e -> ((CardLayout) mainContent.getLayout()).show(mainContent, "PROFILE"));

        grid.add(payBtn);
        grid.add(viewBtn);
        grid.add(historyBtn);
        grid.add(profileBtn);

        home.add(grid);
        return home;
    }

    private JButton createGridButton(String text) {
        JButton btn = new JButton("<html><center>" + text + "</center></html>");
        StyleUtil.styleButton(btn);
        btn.setPreferredSize(new Dimension(150, 150));
        return btn;
    }

    private void showPendingBillDetails() {
        List<Bill> bills = billDAO.getBillsByConsumerId(consumer.getConsumerId());
        Bill pending = null;
        for (Bill b : bills) {
            if (b.getStatus().equals("PENDING")) {
                pending = b;
                break;
            }
        }

        if (pending == null) {
            JOptionPane.showMessageDialog(this, "No pending bills found.");
            return;
        }

        // Show Details Dialog
        JDialog dialog = new JDialog(this, "Bill Details", true);
        dialog.setSize(400, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel header = new JPanel();
        header.setBackground(StyleUtil.PRIMARY_BLUE);
        JLabel title = new JLabel("Bill Details");
        title.setForeground(StyleUtil.WHITE);
        header.add(title);

        JPanel details = new JPanel(new GridLayout(7, 1, 10, 10));
        details.setBackground(StyleUtil.LIGHT_GRAY);
        details.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        details.add(createRow("Consumer Number", "XXXX" + consumer.getConsumerId()));
        details.add(createRow("Meter Number", consumer.getMeterNumber()));
        details.add(createRow("Billing Month", pending.getMonth()));
        details.add(createRow("Units Consumed", pending.getUnitsConsumed() + " Units"));

        JLabel amt = new JLabel("₹" + pending.getBillAmount());
        amt.setFont(StyleUtil.SUBTITLE_FONT);
        amt.setForeground(StyleUtil.PRIMARY_BLUE);
        details.add(createRow("Amount Payable", amt));

        JLabel due = new JLabel(pending.getDueDate().toString());
        due.setForeground(StyleUtil.PENDING_ORANGE);
        details.add(createRow("Due Date", due));

        details.add(createRow("Status", "DUE"));

        JButton payNow = new JButton("Pay Now");
        StyleUtil.styleButton(payNow);
        Bill finalPending = pending;
        payNow.addActionListener(e -> {
            dialog.dispose();
            showRazorpayMock(finalPending);
        });

        dialog.add(header, BorderLayout.NORTH);
        dialog.add(details, BorderLayout.CENTER);
        dialog.add(payNow, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private JPanel createRow(String label, String value) {
        return createRow(label, new JLabel(value));
    }

    private JPanel createRow(String label, JLabel valueLabel) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(new JLabel(label + " :"), BorderLayout.WEST);
        valueLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        p.add(valueLabel, BorderLayout.CENTER);
        return p;
    }

    private void showRazorpayMock(Bill bill) {
        JDialog pay = new JDialog(this, "Razorpay Checkout", true);
        pay.setSize(350, 400);
        pay.setLocationRelativeTo(this);
        pay.setLayout(new GridBagLayout());
        pay.getContentPane().setBackground(StyleUtil.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;
        gbc.gridy = 0;

        JLabel title = new JLabel("You are paying ₹" + bill.getBillAmount());
        title.setFont(StyleUtil.SUBTITLE_FONT);
        pay.add(title, gbc);

        gbc.gridy = 1;
        JLabel sub = new JLabel("Secure Payment via Razorpay");
        sub.setForeground(Color.GRAY);
        pay.add(sub, gbc);

        gbc.gridy = 2;
        JButton simulatedSuccess = new JButton("Simulate Payment Success");
        StyleUtil.styleButton(simulatedSuccess);
        simulatedSuccess.addActionListener(e -> {
            Payment p = new Payment(0, bill.getBillId(), "order_" + System.currentTimeMillis(),
                    "pay_" + System.currentTimeMillis(), bill.getBillAmount(), null, "SUCCESS");
            if (paymentDAO.processPaymentTransaction(p)) {
                JOptionPane.showMessageDialog(pay, "Payment Successful!");
                pay.dispose();
                initDashboard();
            }
        });
        pay.add(simulatedSuccess, gbc);

        pay.setVisible(true);
    }

    private JPanel createBillsScreen() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(StyleUtil.WHITE);
        p.add(new JLabel("All My Bills", SwingConstants.CENTER), BorderLayout.NORTH);

        String[] cols = { "Month", "Units", "Amount", "Status" };
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);

        List<Bill> list = billDAO.getBillsByConsumerId(consumer.getConsumerId());
        for (Bill b : list)
            model.addRow(new Object[] { b.getMonth(), b.getUnitsConsumed(), b.getBillAmount(), b.getStatus() });

        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    private JPanel createHistoryScreen() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(StyleUtil.WHITE);
        p.add(new JLabel("Transaction History", SwingConstants.CENTER), BorderLayout.NORTH);

        String[] cols = { "Date", "Trans ID", "Amount" };
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);

        List<Payment> list = paymentDAO.getPaymentsByConsumer(consumer.getConsumerId());
        for (Payment pay : list)
            model.addRow(new Object[] { pay.getPaymentDate(), pay.getRazorpayPaymentId(), pay.getAmount() });

        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    private JPanel createProfileScreen() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(StyleUtil.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0;
        gbc.gridy = 0;
        p.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        p.add(new JLabel(user.getName()), gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        p.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        p.add(new JLabel(user.getUsername()), gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        JButton logout = new JButton("Logout");
        logout.setForeground(Color.RED);
        logout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });
        p.add(logout, gbc);

        return p;
    }
}
