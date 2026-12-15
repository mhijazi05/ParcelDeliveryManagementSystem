
package com.parcel.ui;

import com.parcel.model.Shipment;
import com.parcel.model.ShipmentStatus;
import com.parcel.repository.PersistentShipmentRepository;
import com.parcel.service.ShipmentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import com.parcel.model.Driver;
import com.parcel.service.DriverService;
import java.time.LocalDate;

public class ManageShipmentsFrame extends JFrame {

    private final ShipmentService service =
            new ShipmentService(
                    new PersistentShipmentRepository());

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new String[]{
                            "ID", "Tracking Number",
                            "Sender", "Receiver",
                            "Weight", "Fee",
                            "Status", "Paid"
                    }, 0) {

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable table = new JTable(model);

    private final JTextField searchField =
            new JTextField(20);

    public ManageShipmentsFrame() {

        setTitle("Manage Shipments");
        setSize(1100, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        JLabel title = new JLabel(
                "Manage Shipments",
                SwingConstants.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBackground(new Color(25, 45, 75));
        title.setForeground(Color.WHITE);
        title.setOpaque(true);
        title.setPreferredSize(new Dimension(1100, 65));

        add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());

        JPanel searchPanel = new JPanel();

        JButton search = new JButton("Search");
        JButton refresh = new JButton("Refresh");

        JComboBox<ShipmentStatus> statusFilter =
                new JComboBox<>(ShipmentStatus.values());

        JButton filter = new JButton("Filter");

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(search);
        searchPanel.add(statusFilter);
        searchPanel.add(filter);
        searchPanel.add(refresh);

        center.add(searchPanel, BorderLayout.NORTH);

        table.setRowHeight(28);
        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        center.add(new JScrollPane(table),
                BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        JButton cancel = new JButton("Cancel Shipment");
        JButton assign = new JButton("Assign Driver");
        JButton pickup = new JButton("Schedule Pickup");
        JButton attempt = new JButton("Delivery Attempt");
        JButton confirm = new JButton("Confirm Delivery");
        JButton update = new JButton("Update Status");
        JButton back = new JButton("Back");

        JPanel buttons = new JPanel();

        buttons.add(update);
        buttons.add(assign);
        buttons.add(pickup);
        buttons.add(attempt);
        buttons.add(confirm);
        buttons.add(cancel);
        buttons.add(back);

        add(buttons, BorderLayout.SOUTH);

        search.addActionListener(e -> execute(() ->
                showShipments(service.searchShipments(
                        searchField.getText()))));

        refresh.addActionListener(e -> loadShipments());

        filter.addActionListener(e -> execute(() ->
                showShipments(
                        service.filterShipmentsByStatus(
                                (ShipmentStatus)
                                        statusFilter.getSelectedItem()))));

        cancel.addActionListener(e -> cancelShipment());

        update.addActionListener(e -> updateStatus());
        assign.addActionListener(e -> assignDriver());
        pickup.addActionListener(e -> schedulePickup());
        attempt.addActionListener(e -> recordAttempt());
        confirm.addActionListener(e -> confirmDelivery());
        assign.addActionListener(e -> assignDriver());
        pickup.addActionListener(e -> schedulePickup());
        attempt.addActionListener(e -> recordAttempt());
        confirm.addActionListener(e -> confirmDelivery());

        back.addActionListener(e -> dispose());

        loadShipments();
    }

    private void showShipments(List<Shipment> shipments) {

        model.setRowCount(0);

        for (Shipment shipment : shipments) {

            model.addRow(new Object[]{
                    shipment.getShipmentId(),
                    shipment.getTrackingNumber(),
                    shipment.getSenderName(),
                    shipment.getReceiverName(),
                    shipment.getWeight(),
                    shipment.getDeliveryFee(),
                    shipment.getStatus(),
                    shipment.isPaid() ? "Yes" : "No"
            });
        }
    }

    private void loadShipments() {

        execute(() -> showShipments(
                service.getAllShipmentsFromDatabase()));
    }

    private String selectedTrackingNumber() {

        int row = table.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(this,
                    "Please select a shipment.");

            return null;
        }

        return model.getValueAt(
                table.convertRowIndexToModel(row), 1).toString();
    }

    private void cancelShipment() {

        String tracking = selectedTrackingNumber();

        if (tracking == null) {
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Cancel this shipment?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION);

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        execute(() -> {

            boolean success = service.cancelShipment(tracking);

            JOptionPane.showMessageDialog(this,
                    success
                            ? "Shipment cancelled successfully!"
                            : "Shipment cannot be cancelled.");

            loadShipments();
        });
    }

    private void updateStatus() {

        String tracking = selectedTrackingNumber();

        if (tracking == null) {
            return;
        }

        ShipmentStatus[] statuses = {
                ShipmentStatus.PICKED_UP,
                ShipmentStatus.IN_TRANSIT,
                ShipmentStatus.OUT_FOR_DELIVERY
        };

        ShipmentStatus status =
                (ShipmentStatus) JOptionPane.showInputDialog(
                        this,
                        "Select new status:",
                        "Update Status",
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        statuses,
                        statuses[0]);

        if (status == null) {
            return;
        }

        execute(() -> {

            boolean success =
                    service.updateShipmentStatus(
                            tracking, status);

            JOptionPane.showMessageDialog(this,
                    success
                            ? "Status updated successfully!"
                            : "Status update failed.");

            loadShipments();
        });
    }

    private void assignDriver() {

        String tracking = selectedTrackingNumber();

        if (tracking == null) {
            return;
        }

        execute(() -> {

            DriverService driverService = new DriverService();

            List<Driver> availableDrivers =
                    driverService.getAllDrivers()
                            .stream()
                            .filter(Driver::isAvailable)
                            .toList();

            if (availableDrivers.isEmpty()) {

                JOptionPane.showMessageDialog(this,
                        "No available drivers.");

                return;
            }

            String[] options = availableDrivers.stream()
                    .map(d -> d.getDriverId()
                            + " - " + d.getName())
                    .toArray(String[]::new);

            String selected =
                    (String) JOptionPane.showInputDialog(
                            this,
                            "Select a driver:",
                            "Assign Driver",
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            options,
                            options[0]);

            if (selected == null) {
                return;
            }

            int index = java.util.Arrays.asList(options)
                    .indexOf(selected);

            boolean success = service.assignDriver(
                    tracking, availableDrivers.get(index));

            JOptionPane.showMessageDialog(this,
                    success
                            ? "Driver assigned successfully!"
                            : "Driver assignment failed.");

            loadShipments();
        });
    }

    private void schedulePickup() {

        String tracking = selectedTrackingNumber();

        if (tracking == null) {
            return;
        }

        String input = JOptionPane.showInputDialog(
                this,
                "Enter pickup date (YYYY-MM-DD):",
                LocalDate.now().plusDays(1).toString());

        if (input == null) {
            return;
        }

        execute(() -> {

            LocalDate date = LocalDate.parse(input.trim());

            boolean success =
                    service.schedulePickup(tracking, date);

            JOptionPane.showMessageDialog(this,
                    success
                            ? "Pickup scheduled successfully!"
                            : "Pickup scheduling failed.");

            loadShipments();
        });
    }

    private void recordAttempt() {

        String tracking = selectedTrackingNumber();

        if (tracking == null) {
            return;
        }

        execute(() -> {

            boolean success =
                    service.recordDeliveryAttempt(tracking);

            JOptionPane.showMessageDialog(this,
                    success
                            ? "Delivery attempt recorded!"
                            : "Delivery attempt failed.");

            loadShipments();
        });
    }

    private void confirmDelivery() {

        String tracking = selectedTrackingNumber();

        if (tracking == null) {
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Confirm shipment delivery?",
                "Confirm Delivery",
                JOptionPane.YES_NO_OPTION);

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        execute(() -> {

            boolean success =
                    service.confirmDelivery(tracking);

            JOptionPane.showMessageDialog(this,
                    success
                            ? "Delivery confirmed successfully!"
                            : "Delivery failed. Check status and payment.");

            loadShipments();
        });
    }


    private void execute(DatabaseAction action) {

        try {

            action.run();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    @FunctionalInterface
    private interface DatabaseAction {

        void run() throws Exception;
    }
}

