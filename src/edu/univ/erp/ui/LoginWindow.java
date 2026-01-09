package edu.univ.erp.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Arrays;

import edu.univ.erp.dao.UserDao;
import edu.univ.erp.auth.SessionManager;
import edu.univ.erp.domain.*;

public class LoginWindow extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    public LoginWindow() {
        setTitle("University ERP IIITD");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 550);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainContainer = new JPanel(new GridBagLayout());
        mainContainer.setBackground(Theme.BACKGROUND);

        JPanel loginCard = new JPanel();
        loginCard.setLayout(new BoxLayout(loginCard, BoxLayout.Y_AXIS));
        loginCard.setBackground(Color.WHITE);

        loginCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(40, 40, 40, 40)));

        JLabel titleLabel = new JLabel("University ERP");
        titleLabel.setFont(Theme.FONT_TITLE);
        titleLabel.setForeground(Theme.PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Sign in to your account");
        subtitleLabel.setFont(Theme.FONT_REGULAR);
        subtitleLabel.setForeground(Theme.TEXT_MEDIUM);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 5, 0);
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        gbc.gridy = 0;
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(Theme.FONT_REGULAR);
        formPanel.add(userLabel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        usernameField = new JTextField();
        usernameField.setFont(Theme.FONT_REGULAR);
        usernameField.setPreferredSize(new Dimension(300, 40));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
                usernameField.getBorder(),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        formPanel.add(usernameField, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(15, 0, 5, 0);
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(Theme.FONT_REGULAR);
        formPanel.add(passLabel, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 0, 0);
        passwordField = new JPasswordField();
        passwordField.setFont(Theme.FONT_REGULAR);
        passwordField.setPreferredSize(new Dimension(300, 40));
        passwordField.setBorder(BorderFactory.createCompoundBorder(passwordField.getBorder(),BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        formPanel.add(passwordField, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(30, 0, 0, 0);

        loginButton = new JButton("Login");
        loginButton.setFont(Theme.FONT_BUTTON);
        loginButton.setBackground(Theme.PRIMARY);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setPreferredSize(new Dimension(300, 45));
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                attemptLogin();
            }
        });

        formPanel.add(loginButton, gbc);

        loginCard.add(titleLabel);
        loginCard.add(Box.createVerticalStrut(10));
        loginCard.add(subtitleLabel);
        loginCard.add(Box.createVerticalStrut(30));
        loginCard.add(formPanel);

        mainContainer.add(loginCard);
        add(mainContainer);

        getRootPane().setDefaultButton(loginButton);
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        char[] passwordChars = passwordField.getPassword();

        if (!username.matches("^[a-zA-Z0-9_-]+$")) {
            JOptionPane.showMessageDialog(this,
                    "Invalid username format.",
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (username.isEmpty() || passwordChars.length == 0) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both username and password",
                    "Login Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            loginButton.setText("Logging in...");
            loginButton.setEnabled(false);

            User user = UserDao.validateLogin(username, new String(passwordChars));

            if (user != null) {
                Student student = null;
                Instructor instructor = null;

                if (user.getRole().equals("STUDENT")) {
                    student = UserDao.getStudentProfile(user.getUserId());
                } else if (user.getRole().equals("INSTRUCTOR")) {
                    instructor = UserDao.getInstructorProfile(user.getUserId());
                }

                SessionManager.startSession(user, student, instructor);

                JOptionPane.showMessageDialog(this,
                        "Login Successful!\nWelcome, " + username,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                openDashboard(user.getRole());
            } else {
                JOptionPane.showMessageDialog(this,
                        "Invalid credentials",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } finally {
            Arrays.fill(passwordChars, '\0');
            passwordField.setText("");
            loginButton.setText("Login");
            loginButton.setEnabled(true);
        }
    }

    private void openDashboard(String role) {
        this.dispose();
        try {
            if (role.equals("ADMIN")) {
                new AdminDashboard().setVisible(true);
            } else if (role.equals("INSTRUCTOR")) {
                new InstructorDashboard().setVisible(true);
            } else if (role.equals("STUDENT")) {
                new StudentDashboard().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Unknown Role: " + role);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginWindow().setVisible(true);
            }
        });
    }
}