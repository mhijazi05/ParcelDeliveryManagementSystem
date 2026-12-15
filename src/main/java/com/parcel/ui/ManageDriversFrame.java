
package com.parcel.ui;

import com.parcel.model.Driver;
import com.parcel.service.DriverService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ManageDriversFrame extends JFrame {

    private final DriverService service =
            new DriverService();

    private final JTextField id = new JTextField();
    private final JTextField name = new JTextField();
    private final JTextField phone = new JTextField();

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new String[]{
                            "Driver ID", "Name",
                            "Phone Number", "Available"
                    }, 0) {

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable table = new JTable(model);

    public ManageDriversFrame() {

        setTitle("Manage Drivers");
        setSize(850, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        JLabel title = new JLabel(
                "Manage Drivers",
                SwingConstants.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBackground(new Color(25, 45, 75));
        title.setForeground(Color.WHITE);
        title.setOpaque(true);
        title.setPreferredSize(new Dimension(850, 65));

        add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());

        JPanel form = new JPanel(
                new GridLayout(3, 2, 10, 10));

        form.setBorder(
                BorderFactory.createEmptyBorder(15, 30, 15, 30));

        form.add(new JLabel("Driver ID:"));
        form.add(id);

        form.add(new JLabel("Driver Name:"));
        form.add(name);

        form.add(new JLabel("Phone Number:"));
        form.add(phone);

        center.add(form, BorderLayout.NORTH);

        table.setRowHeight(28);

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        center.add(new JScrollPane(table),
                BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        JButton register = new JButton("Register Driver");
        JButton update = new JButton("Update Driver");
        JButton refresh = new JButton("Refresh");
        JButton clear = new JButton("Clear");
        JButton back = new JButton("Back");

        JPanel buttons = new JPanel();

        buttons.add(register);
        buttons.add(update);
        buttons.add(refresh);
        buttons.add(clear);
        buttons.add(back);

        add(buttons, BorderLayout.SOUTH);

        register.addActionListener(e -> registerDriver());

        update.addActionListener(e -> updateDriver());

        refresh.addActionListener(e -> loadDrivers());

        clear.addActionListener(e -> clearFields());

        back.addActionListener(e -> dispose());

        table.getSelectionModel().addListSelectionListener(e -> {

            int row = table.getSelectedRow();

            if (!e.getValueIsAdjusting() && row >= 0) {

                id.setText(model.getValueAt(row, 0).toString());

                name.setText(model.getValueAt(row, 1).toString());

                phone.setText(model.getValueAt(row, 2).toString());

                id.setEditable(false);
            }
        });

        loadDrivers();
    }

    private void registerDriver() {

        try {

            if (!id.isEditable()) {
                JOptionPane.showMessageDialog(this,
                        "Press Clear before registering a new driver.");
                return;
            }

            service.registerDriverInDatabase(
                    Integer.parseInt(id.getText().trim()),
                    name.getText(),
                    phone.getText()
            );

            JOptionPane.showMessageDialog(this,
                    "Driver registered successfully!");

            clearFields();
            loadDrivers();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(this,
                    "Please enter a valid Driver ID.");

        } catch (Exception e) {

            showError(e);
        }
    }

    private void updateDriver() {

        int row = table.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(this,
                    "Please select a driver.");

            return;
        }

        try {

            int driverId =
                    Integer.parseInt(
                            model.getValueAt(row, 0).toString());

            Driver selected = null;

            for (Driver driver : service.getAllDrivers()) {

                if (driver.getDriverId() == driverId) {

                    selected = driver;
                    break;
                }
            }

            boolean success = service.updateDriverInDatabase(
                    selected,
                    name.getText(),
                    phone.getText()
            );

            JOptionPane.showMessageDialog(this,
                    success
                            ? "Driver updated successfully!"
                            : "Driver update failed.");

            if (success) {
                clearFields();
                loadDrivers();
            }

        } catch (Exception e) {

            showError(e);
        }
    }

    private void loadDrivers() {

        try {

            java.util.List<Driver> drivers =
                    service.getAllDrivers();

            model.setRowCount(0);

            for (Driver driver : drivers) {

                model.addRow(new Object[]{
                        driver.getDriverId(),
                        driver.getName(),
                        driver.getPhoneNumber(),
                        driver.isAvailable() ? "Yes" : "No"
                });
            }

            clearFields();

        } catch (Exception e) {

            showError(e);
        }
    }

    private void clearFields() {

        table.clearSelection();

        id.setText("");
        name.setText("");
        phone.setText("");

        id.setEditable(true);
    }

    private void showError(Exception e) {

        JOptionPane.showMessageDialog(this,
                e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
