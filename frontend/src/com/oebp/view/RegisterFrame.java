package com.oebp.view;

import com.oebp.dao.UserDAO;
import com.oebp.model.User;
import com.oebp.util.StyleUtil;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class RegisterFrame extends JFrame {
    private JTextField nameField, usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> sectionCombo;
    private UserDAO userDAO = new UserDAO();

    public RegisterFrame() {
        setTitle("OEBP - User Registration");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel(new GridBagLayout());
        JLabel headerLabel = new JLabel("Create New Account");
        headerLabel.setFont(StyleUtil.TITLE_FONT);
        headerLabel.setForeground(StyleUtil.PRIMARY_BLUE);
        headerPanel.add(headerLabel);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        mainPanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        nameField = new JTextField(20);
        mainPanel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        mainPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        usernameField = new JTextField(20);
        mainPanel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        mainPanel.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        mainPanel.add(new JLabel("Select Section:"), gbc);
        gbc.gridx = 1;
        sectionCombo = new JComboBox<>(new String[] { "CUSTOMER", "ADMIN" });
        mainPanel.add(sectionCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(40, 10, 10, 10);
        JButton registerBtn = new JButton("Register Now");
        StyleUtil.styleButton(registerBtn);
        registerBtn.addActionListener(this::handleRegister);
        mainPanel.add(registerBtn, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(10, 10, 10, 10);
        JButton backBtn = new JButton("Back to Login");
        backBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });
        mainPanel.add(backBtn, gbc);

        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
    }

    private void handleRegister(ActionEvent e) {
        String name = nameField.getText();
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        String section = (String) sectionCombo.getSelectedItem();

        if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are mandatory", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (userDAO.getUserByUsername(username) != null) {
            JOptionPane.showMessageDialog(this, "Username already taken", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        User user = new User(0, name, username, password, section);
        if (userDAO.register(user)) {
            JOptionPane.showMessageDialog(this, "User Registered Successfully!");
            new LoginFrame().setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Registration Failed", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
