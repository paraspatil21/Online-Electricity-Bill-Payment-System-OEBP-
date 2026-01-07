package com.oebp.view;

import com.oebp.dao.UserDAO;
import com.oebp.model.User;
import com.oebp.util.StyleUtil;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> sectionCombo;
    private UserDAO userDAO = new UserDAO();

    public LoginFrame() {
        setTitle("OEBP - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 500);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        // Header Panel (Simple Title)
        JPanel headerPanel = new JPanel(new GridBagLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        JLabel headerLabel = new JLabel("Online Electricity Bill Payment");
        headerLabel.setFont(StyleUtil.TITLE_FONT);
        headerLabel.setForeground(StyleUtil.PRIMARY_BLUE);
        headerPanel.add(headerLabel);

        // Main Login Panel
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 40, 40, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(StyleUtil.LABEL_FONT);
        mainPanel.add(userLabel, gbc);

        gbc.gridx = 1;
        usernameField = new JTextField(15);
        mainPanel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(StyleUtil.LABEL_FONT);
        mainPanel.add(passLabel, gbc);

        gbc.gridx = 1;
        passwordField = new JPasswordField(15);
        mainPanel.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel secLabel = new JLabel("Section:");
        secLabel.setFont(StyleUtil.LABEL_FONT);
        mainPanel.add(secLabel, gbc);

        gbc.gridx = 1;
        sectionCombo = new JComboBox<>(new String[] { "CUSTOMER", "ADMIN" });
        mainPanel.add(sectionCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(30, 5, 10, 5);
        JButton loginBtn = new JButton("LOGIN");
        StyleUtil.styleButton(loginBtn);
        loginBtn.addActionListener(this::handleLogin);
        mainPanel.add(loginBtn, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(10, 5, 10, 5);
        JButton registerBtn = new JButton("New User? Register Here");
        registerBtn.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            this.dispose();
        });
        mainPanel.add(registerBtn, gbc);

        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
    }

    private void handleLogin(ActionEvent e) {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        String section = (String) sectionCombo.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Username and Password", "Incomplete Data",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = userDAO.login(username, password);
            if (user != null && user.getSection().equals(section)) {
                JOptionPane.showMessageDialog(this, "Welcome " + user.getName() + "!", "Login Success",
                        JOptionPane.INFORMATION_MESSAGE);
                if (section.equals("ADMIN")) {
                    new AdminDashboardFrame(user).setVisible(true);
                } else {
                    new CustomerDashboardFrame(user).setVisible(true);
                }
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Username, Password or Section", "Login Failed",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error connecting to Database: " + ex.getMessage(), "DB Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
