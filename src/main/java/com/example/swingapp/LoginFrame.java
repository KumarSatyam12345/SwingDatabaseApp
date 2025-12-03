package com.example.swingapp;

import javax.swing.*;
import java.awt.*;

/**
 * LoginFrame — sign in screen
 */
public class LoginFrame extends JFrame {

    private final JTextField txtEmail = new JTextField(22);
    private final JPasswordField txtPassword = new JPasswordField(22);
    private final JButton btnLogin = new JButton("Sign In");
    private final JButton btnSignup = new JButton("Sign Up");

    private final AuthDAO authDAO = new AuthDAO();

    public LoginFrame() {
        setTitle("Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 280);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildForm(), BorderLayout.CENTER);
        add(root);
    }

    private JComponent buildHeader() {
        JLabel lbl = new JLabel("Welcome — Please sign in");
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 16f));
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(lbl);
        return p;
    }

    private JComponent buildForm() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8,8,8,8);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0;
        p.add(new JLabel("Email:"), c);
        c.gridx = 1;
        p.add(txtEmail, c);

        c.gridx = 0; c.gridy = 1;
        p.add(new JLabel("Password:"), c);
        c.gridx = 1;
        p.add(txtPassword, c);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btns.add(btnLogin);
        btns.add(btnSignup);

        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        p.add(btns, c);

        btnLogin.addActionListener(e -> onLogin());
        btnSignup.addActionListener(e -> openSignup());

        return p;
    }

    private void onLogin() {
        String email = txtEmail.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();

        if (email.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Email and password are required", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User u = authDAO.login(email, pass);
            if (u != null) {
                SwingUtilities.invokeLater(() -> {
                    DashboardFrame dash = new DashboardFrame();
                    dash.setVisible(true);
                });
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials", "Authentication failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openSignup() {
        SwingUtilities.invokeLater(() -> {
            SignupFrame s = new SignupFrame();
            s.setVisible(true);
        });
        dispose();
    }
}
