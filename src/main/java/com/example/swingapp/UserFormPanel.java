package com.example.swingapp;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * UserFormPanel — improved and styled UI for user CRUD.
 */
public class UserFormPanel extends JPanel {
    private final JTextField txtId = new JTextField(8);
    private final JTextField txtName = new JTextField(18);
    private final JTextField txtEmail = new JTextField(18);
    private final JTextField txtPhone = new JTextField(14);
    private final JTextField txtSearch = new JTextField(18);

    private final JButton btnAdd = new JButton("Add");
    private final JButton btnUpdate = new JButton("Update");
    private final JButton btnDelete = new JButton("Delete");
    private final JButton btnClear = new JButton("Clear");
    private final JButton btnSearch = new JButton("Search");

    private final DefaultTableModel tableModel =
            new DefaultTableModel(new String[]{"ID", "Name", "Email", "Phone"}, 0);
    private final JTable table = new JTable(tableModel);

    private final UserDAO dao = new UserDAO();

    public UserFormPanel() {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        // Top: form panel with card-like border
        JPanel topCard = new JPanel(new BorderLayout());
        topCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY, 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        topCard.add(buildFormPanel(), BorderLayout.CENTER);
        add(topCard, BorderLayout.NORTH);

        // Center: table inside scroll
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        JScrollPane sc = new JScrollPane(table);
        sc.setPreferredSize(new Dimension(760, 360));
        add(sc, BorderLayout.CENTER);

        // Bottom: search + actions
        add(buildBottomPanel(), BorderLayout.SOUTH);

        // initial load
        loadAllUsers();

        // listeners
        btnAdd.addActionListener(e -> onAdd());
        btnUpdate.addActionListener(e -> onUpdate());
        btnDelete.addActionListener(e -> onDelete());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> onSearch());

        table.getSelectionModel().addListSelectionListener((ListSelectionEvent e) -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                txtId.setText(table.getValueAt(row, 0).toString());
                txtName.setText((String) table.getValueAt(row, 1));
                txtEmail.setText((String) table.getValueAt(row, 2));
                txtPhone.setText((String) table.getValueAt(row, 3));
            }
        });

        // initial state
        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);

        // enable/disable update/delete based on id field
        txtId.getDocument().addDocumentListener(new SimpleDocumentListener(() -> {
            boolean has = !txtId.getText().trim().isEmpty();
            btnUpdate.setEnabled(has);
            btnDelete.setEnabled(has);
        }));

        // small UI polish
        table.getTableHeader().setReorderingAllowed(false);
    }

    private JComponent buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 4, 8);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0; form.add(new JLabel("ID:"), c);
        c.gridx = 1; form.add(txtId, c); txtId.setEditable(false);

        c.gridx = 0; c.gridy = 1; form.add(new JLabel("Name:"), c);
        c.gridx = 1; form.add(txtName, c);

        c.gridx = 2; c.gridy = 1; form.add(new JLabel("Email:"), c);
        c.gridx = 3; form.add(txtEmail, c);

        c.gridx = 0; c.gridy = 2; form.add(new JLabel("Phone:"), c);
        c.gridx = 1; form.add(txtPhone, c);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.add(btnAdd);
        actions.add(btnUpdate);
        actions.add(btnDelete);
        actions.add(btnClear);

        c.gridx = 0; c.gridy = 3; c.gridwidth = 4;
        c.insets = new Insets(12, 8, 8, 8);
        form.add(actions, c);

        return form;
    }

    private JComponent buildBottomPanel() {
        JPanel bottom = new JPanel(new BorderLayout());
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        search.add(new JLabel("Search by name:"));
        search.add(txtSearch);
        search.add(btnSearch);

        bottom.add(search, BorderLayout.WEST);
        return bottom;
    }

    private void onAdd() {
        String name = txtName.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name required", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        User u = new User(null, name, txtEmail.getText().trim(), txtPhone.getText().trim());
        try {
            // NOTE: For security we don't set password here. If you want to add password when creating from dashboard,
            // modify insert logic accordingly.
            dao.create(u);
            loadAllUsers();
            clearForm();
            JOptionPane.showMessageDialog(this, "User added (id=" + u.getId() + ")");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void onUpdate() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a user to update");
            return;
        }
        User u = new User(Integer.valueOf(txtId.getText()), txtName.getText().trim(),
                txtEmail.getText().trim(), txtPhone.getText().trim());
        try {
            dao.update(u);
            loadAllUsers();
            clearForm();
            JOptionPane.showMessageDialog(this, "User updated");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void onDelete() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select user to delete");
            return;
        }
        int id = Integer.parseInt(txtId.getText());
        int ch = JOptionPane.showConfirmDialog(this, "Delete user id=" + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (ch != JOptionPane.YES_OPTION) return;
        try {
            dao.delete(id);
            loadAllUsers();
            clearForm();
            JOptionPane.showMessageDialog(this, "User deleted");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void onSearch() {
        String q = txtSearch.getText().trim();
        try {
            List<User> results = q.isEmpty() ? dao.listAll() : dao.searchByName(q);
            populateTable(results);
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void loadAllUsers() {
        try {
            List<User> list = dao.listAll();
            populateTable(list);
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void populateTable(List<User> users) {
        tableModel.setRowCount(0);
        for (User u : users) {
            tableModel.addRow(new Object[]{u.getId(), u.getName(), u.getEmail(), u.getPhone()});
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtName.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
        table.clearSelection();
    }

    private void showError(Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
