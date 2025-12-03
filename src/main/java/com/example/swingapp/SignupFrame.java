package com.example.swingapp;

import javax.swing.*;
import java.awt.*;

/**
 * SignupFrame — create account
 */
public class SignupFrame extends JFrame {

    private final JTextField txtName = new JTextField(22);
    private final JTextField txtEmail = new JTextField(22);
    private final JPasswordField txtPassword = new JPasswordField(22);

    private final JButton btnCreate = new JButton("Create Account");
    private final JButton btnBack = new JButton("Back to Sign In");

    private final AuthDAO authDAO = new AuthDAO();

    public SignupFrame() {
        setTitle("Sign Up");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 330);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildForm(), BorderLayout.CENTER);
        add(root);
    }

    private JComponent buildHeader() {
        JLabel lbl = new JLabel("Create a new account");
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

        c.gridx = 0; c.gridy = 0; p.add(new JLabel("Name:"), c);
        c.gridx = 1; p.add(txtName, c);

        c.gridx = 0; c.gridy = 1; p.add(new JLabel("Email:"), c);
        c.gridx = 1; p.add(txtEmail, c);

        c.gridx = 0; c.gridy = 2; p.add(new JLabel("Password:"), c);
        c.gridx = 1; p.add(txtPassword, c);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btns.add(btnCreate);
        btns.add(btnBack);

        c.gridx = 0; c.gridy = 3; c.gridwidth = 2;
        p.add(btns, c);

        btnCreate.addActionListener(e -> onCreate());
        btnBack.addActionListener(e -> backToLogin());

        return p;
    }

    private void onCreate() {
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();

        if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            authDAO.signup(name, email, pass);
            JOptionPane.showMessageDialog(this, "Account created. Please sign in.");
            backToLogin();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void backToLogin() {
        SwingUtilities.invokeLater(() -> {
            LoginFrame lf = new LoginFrame();
            lf.setVisible(true);
        });
        dispose();
    }
}
