package expensetracker.ui;

import expensetracker.dao.UserDAO;
import expensetracker.model.User;

import javax.swing.*;
import java.awt.*;

public class RegisterForm extends JFrame {

    private JTextField txtFullName, txtUsername, txtEmail, txtPhone;
    private JPasswordField txtPassword, txtConfirmPassword;
    private JButton btnRegister, btnBack;

    public RegisterForm() {
        setTitle("Personal Expense Tracker - Register");
        setSize(420, 380);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel lblTitle = new JLabel("Register New User");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setBounds(110, 10, 250, 30);
        add(lblTitle);

        int y = 50;
        JLabel lblFullName = new JLabel("Full Name:");
        lblFullName.setBounds(40, y, 100, 25);
        add(lblFullName);
        txtFullName = new JTextField();
        txtFullName.setBounds(160, y, 200, 25);
        add(txtFullName);

        y += 35;
        JLabel lblUsername = new JLabel("Username:");
        lblUsername.setBounds(40, y, 100, 25);
        add(lblUsername);
        txtUsername = new JTextField();
        txtUsername.setBounds(160, y, 200, 25);
        add(txtUsername);

        y += 35;
        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setBounds(40, y, 100, 25);
        add(lblPassword);
        txtPassword = new JPasswordField();
        txtPassword.setBounds(160, y, 200, 25);
        add(txtPassword);

        y += 35;
        JLabel lblConfirm = new JLabel("Confirm Password:");
        lblConfirm.setBounds(40, y, 120, 25);
        add(lblConfirm);
        txtConfirmPassword = new JPasswordField();
        txtConfirmPassword.setBounds(160, y, 200, 25);
        add(txtConfirmPassword);

        y += 35;
        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setBounds(40, y, 100, 25);
        add(lblEmail);
        txtEmail = new JTextField();
        txtEmail.setBounds(160, y, 200, 25);
        add(txtEmail);

        y += 35;
        JLabel lblPhone = new JLabel("Phone:");
        lblPhone.setBounds(40, y, 100, 25);
        add(lblPhone);
        txtPhone = new JTextField();
        txtPhone.setBounds(160, y, 200, 25);
        add(txtPhone);

        y += 45;
        btnRegister = new JButton("Register");
        btnRegister.setBounds(80, y, 100, 30);
        add(btnRegister);

        btnBack = new JButton("Back to Login");
        btnBack.setBounds(210, y, 130, 30);
        add(btnBack);

        btnRegister.addActionListener(e -> handleRegister());
        btnBack.addActionListener(e -> {
            new LoginForm();
            dispose();
        });

        setVisible(true);
    }

    private void handleRegister() {
        String fullName = txtFullName.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String confirmPassword = new String(txtConfirmPassword.getPassword()).trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();

        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all required fields");
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match");
            return;
        }

        UserDAO userDAO = new UserDAO();
        if (userDAO.isUsernameExists(username)) {
            JOptionPane.showMessageDialog(this, "Username already exists. Choose another.");
            return;
        }

        User user = new User();
        user.setFullName(fullName);
        user.setUsername(username);
        user.setPassword(password);
        user.setEmail(email);
        user.setPhone(phone);

        boolean success = userDAO.registerUser(user);
        if (success) {
            JOptionPane.showMessageDialog(this, "Registration Successful! Please login.");
            new LoginForm();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Registration Failed", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}