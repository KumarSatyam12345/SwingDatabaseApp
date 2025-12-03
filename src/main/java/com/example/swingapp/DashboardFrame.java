package com.example.swingapp;

import javax.swing.*;

/**
 * Dashboard holds the UserFormPanel after sign in.
 */
public class DashboardFrame extends JFrame {

    public DashboardFrame() {
        setTitle("User Dashboard");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        UserFormPanel panel = new UserFormPanel();
        add(panel);
    }
}
