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

        setTitle("Electricity Pay - Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(550, 750);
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

        JLabel title = new JLabel("Setup Utility Profile");
        title.setFont(StyleUtil.TITLE_FONT);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        panel.add(new JLabel("Meter Number:"), gbc);
        JTextField mField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(mField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("House Address:"), gbc);
        JTextField aField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(aField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Tariff Type:"), gbc);
        JComboBox<String> tCombo = new JComboBox<>(new String[] { "DOMESTIC", "COMMERCIAL" });
        gbc.gridx = 1;
        panel.add(tCombo, gbc);

        JButton saveBtn = new JButton("Complete Setup");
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

        // 1. Header (BorderLayout)
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(StyleUtil.PRIMARY_BLUE);
        header.setPreferredSize(new Dimension(550, 80));
        header.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel title = new JLabel("Electricity Pay");
        title.setForeground(StyleUtil.WHITE);
        title.setFont(StyleUtil.TITLE_FONT);
        header.add(title, BorderLayout.WEST);

        JLabel greet = new JLabel("Hello, " + user.getName());
        greet.setForeground(StyleUtil.WHITE);
        greet.setFont(StyleUtil.BODY_FONT);
        header.add(greet, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // 2. Main Content (BorderLayout container)
        mainContent = new JPanel(new BorderLayout());
        mainContent.setBackground(StyleUtil.WHITE);
        switchView("HOME");
        add(mainContent, BorderLayout.CENTER);

        // 3. Navigation (GridLayout)
        JPanel nav = new JPanel(new GridLayout(1, 4));
        nav.setBackground(StyleUtil.WHITE);
        nav.setPreferredSize(new Dimension(550, 60));
        nav.add(createNavBtn("Home", "HOME"));
        nav.add(createNavBtn("Bills", "BILLS"));
        nav.add(createNavBtn("History", "HISTORY"));
        nav.add(createNavBtn("Profile", "PROFILE"));
        add(nav, BorderLayout.SOUTH);

        revalidate();
        repaint();
    }

    private void switchView(String view) {
        mainContent.removeAll();
        if (view.equals("HOME"))
            mainContent.add(createHomeScreen(), BorderLayout.CENTER);
        else if (view.equals("BILLS"))
            mainContent.add(createBillsScreen(), BorderLayout.CENTER);
        else if (view.equals("HISTORY"))
            mainContent.add(createHistoryScreen(), BorderLayout.CENTER);
        else if (view.equals("PROFILE"))
            mainContent.add(createProfileScreen(), BorderLayout.CENTER);
        mainContent.revalidate();
        mainContent.repaint();
    }

    private JButton createNavBtn(String label, String view) {
        JButton b = new JButton(label);
        b.setFont(StyleUtil.LABEL_FONT);
        b.setFocusPainted(false);
        b.addActionListener(e -> switchView(view));
        return b;
    }

    private JPanel createHomeScreen() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(StyleUtil.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);

        JButton b1 = createBigBtn("Pay Electricity Bill");
        b1.addActionListener(e -> showBillDetails());
        JButton b2 = createBigBtn("View All Bills");
        b2.addActionListener(e -> switchView("BILLS"));
        JButton b3 = createBigBtn("Payment History");
        b3.addActionListener(e -> switchView("HISTORY"));
        JButton b4 = createBigBtn("My Profile");
        b4.addActionListener(e -> switchView("PROFILE"));

        gbc.gridx = 0;
        gbc.gridy = 0;
        p.add(b1, gbc);
        gbc.gridx = 1;
        p.add(b2, gbc);
        gbc.gridx = 0;
        gbc.gridy = 1;
        p.add(b3, gbc);
        gbc.gridx = 1;
        p.add(b4, gbc);

        return p;
    }

    private JButton createBigBtn(String text) {
        JButton b = new JButton("<html><center>" + text + "</center></html>");
        StyleUtil.styleButton(b);
        b.setPreferredSize(new Dimension(180, 180));
        return b;
    }

    private void showBillDetails() {
        List<Bill> bills = billDAO.getBillsByConsumerId(consumer.getConsumerId());
        Bill active = null;
        for (Bill b : bills)
            if (b.getStatus().equals("UNPAID")) {
                active = b;
                break;
            }

        if (active == null) {
            JOptionPane.showMessageDialog(this, "No outstanding bills.");
            return;
        }

        JDialog details = new JDialog(this, "Bill Information", true);
        details.setSize(450, 550);
        details.setLocationRelativeTo(this);
        details.setLayout(new BorderLayout());

        JPanel p = new JPanel(new GridLayout(8, 1, 10, 10));
        p.setBackground(StyleUtil.LIGHT_GRAY);
        p.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        p.add(row("Consumer ID", "XXXX" + consumer.getConsumerId()));
        p.add(row("Meter Number", consumer.getMeterNumber()));
        p.add(row("Billing Month", active.getMonth()));
        p.add(row("Units Consumed", active.getUnitsConsumed() + " units"));

        JLabel amt = new JLabel("₹" + active.getBillAmount());
        amt.setFont(StyleUtil.SUBTITLE_FONT);
        amt.setForeground(StyleUtil.PRIMARY_BLUE);
        p.add(row("Total Amount", amt));

        JLabel due = new JLabel(active.getDueDate().toString());
        due.setForeground(StyleUtil.PENDING_ORANGE);
        p.add(row("Due Date", due));

        JLabel status = new JLabel("UNPAID");
        status.setForeground(StyleUtil.PENDING_ORANGE);
        p.add(row("Bill Status", status));

        JButton pay = new JButton("Pay Now");
        StyleUtil.styleButton(pay);
        Bill finalBill = active;
        pay.addActionListener(e -> {
            details.dispose();
            popRazorpay(finalBill);
        });

        details.add(p, BorderLayout.CENTER);
        details.add(pay, BorderLayout.SOUTH);
        details.setVisible(true);
    }

    private JPanel row(String label, String value) {
        return row(label, new JLabel(value));
    }

    private JPanel row(String label, JLabel val) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(new JLabel(label + " :"), BorderLayout.WEST);
        val.setHorizontalAlignment(SwingConstants.RIGHT);
        p.add(val, BorderLayout.CENTER);
        return p;
    }

    private void popRazorpay(Bill bill) {
        JDialog r = new JDialog(this, "Razorpay Payment", true);
        r.setSize(400, 450);
        r.setLocationRelativeTo(this);
        r.setLayout(new GridBagLayout());
        r.getContentPane().setBackground(StyleUtil.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;
        gbc.gridy = 0;

        JLabel title = new JLabel("You are paying ₹" + bill.getBillAmount());
        title.setFont(StyleUtil.SUBTITLE_FONT);
        r.add(title, gbc);

        gbc.gridy = 1;
        r.add(new JLabel("Secure Gateway Transaction"), gbc);

        gbc.gridy = 2;
        r.add(new JLabel("Receipt: " + System.currentTimeMillis()), gbc);

        gbc.gridy = 3;
        JButton payBtn = new JButton("Pay via Razorpay");
        StyleUtil.styleButton(payBtn);
        payBtn.addActionListener(e -> {
            Payment p = new Payment(0, bill.getBillId(), "ORD_RZP_" + System.currentTimeMillis(),
                    "PAY_RZP_" + System.currentTimeMillis(), bill.getBillAmount(), null, "SUCCESS");
            if (paymentDAO.processPaymentTransaction(p)) {
                JOptionPane.showMessageDialog(r, "Payment Successful!");
                r.dispose();
                initDashboard();
            }
        });
        r.add(payBtn, gbc);
        r.setVisible(true);
    }

    private JPanel createBillsScreen() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(StyleUtil.WHITE);
        String[] cols = { "Month", "Units", "Amount", "Status" };
        DefaultTableModel m = new DefaultTableModel(cols, 0);
        List<Bill> list = billDAO.getBillsByConsumerId(consumer.getConsumerId());
        for (Bill b : list)
            m.addRow(new Object[] { b.getMonth(), b.getUnitsConsumed(), b.getBillAmount(), b.getStatus() });
        p.add(new JScrollPane(new JTable(m)), BorderLayout.CENTER);
        return p;
    }

    private JPanel createHistoryScreen() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(StyleUtil.WHITE);
        String[] cols = { "Date", "Trans ID", "Amount" };
        DefaultTableModel m = new DefaultTableModel(cols, 0);
        List<Payment> list = paymentDAO.getPaymentsByConsumer(consumer.getConsumerId());
        for (Payment pay : list)
            m.addRow(new Object[] { pay.getPaymentDate(), pay.getRazorpayPaymentId(), pay.getAmount() });
        p.add(new JScrollPane(new JTable(m)), BorderLayout.CENTER);
        return p;
    }

    private JPanel createProfileScreen() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(StyleUtil.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.gridx = 0;
        gbc.gridy = 0;
        p.add(new JLabel("Consumer Name:"), gbc);
        gbc.gridx = 1;
        p.add(new JLabel(user.getName()), gbc);
        gbc.gridx = 0;
        gbc.gridy = 1;
        p.add(new JLabel("Meter Number:"), gbc);
        gbc.gridx = 1;
        p.add(new JLabel(consumer.getMeterNumber()), gbc);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        JButton logout = new JButton("Logout from Portal");
        logout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });
        p.add(logout, gbc);
        return p;
    }
}
