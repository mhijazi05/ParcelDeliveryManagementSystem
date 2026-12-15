
package com.parcel.ui;

import com.parcel.model.Shipment;
import com.parcel.repository.PersistentShipmentRepository;
import com.parcel.service.ShipmentService;

import javax.swing.*;
import java.awt.*;

public class TrackShipmentFrame extends JFrame {

    private final ShipmentService service =
            new ShipmentService(
                    new PersistentShipmentRepository());

    private final JTextField trackingField =
            new JTextField(30);

    private final JTextArea resultArea =
            new JTextArea();

    public TrackShipmentFrame() {

        setTitle("Track Shipment");
        setSize(750, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        JLabel title = new JLabel(
                "Track Shipment",
                SwingConstants.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBackground(new Color(25, 45, 75));
        title.setForeground(Color.WHITE);
        title.setOpaque(true);
        title.setPreferredSize(new Dimension(750, 65));

        add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());

        JPanel searchPanel = new JPanel();

        JButton track = new JButton("Track");

        searchPanel.add(new JLabel("Tracking Number:"));
        searchPanel.add(trackingField);
        searchPanel.add(track);

        center.add(searchPanel, BorderLayout.NORTH);

        resultArea.setEditable(false);
        resultArea.setFont(
                new Font("Monospaced", Font.PLAIN, 15));

        resultArea.setMargin(
                new Insets(20, 20, 20, 20));

        center.add(new JScrollPane(resultArea),
                BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        JButton back = new JButton("Back");

        JPanel buttons = new JPanel();
        buttons.add(back);

        add(buttons, BorderLayout.SOUTH);

        track.addActionListener(e -> trackShipment());

        trackingField.addActionListener(e -> trackShipment());

        back.addActionListener(e -> dispose());
    }

    private void trackShipment() {

        String tracking = trackingField.getText().trim();

        resultArea.setText("");

        if (tracking.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please enter a tracking number.");

            return;
        }

        try {

            Shipment shipment =
                    service.trackShipment(tracking);

            if (shipment == null) {

                resultArea.setText("Shipment not found.");

                return;
            }

            resultArea.setText(
                    "SHIPMENT DETAILS\n"
                            + "--------------------------------\n\n"
                            + "Shipment ID: "
                            + shipment.getShipmentId() + "\n\n"

                            + "Tracking Number: "
                            + shipment.getTrackingNumber() + "\n\n"

                            + "Sender: "
                            + shipment.getSenderName() + "\n\n"

                            + "Receiver: "
                            + shipment.getReceiverName() + "\n\n"

                            + "Sender Address: "
                            + shipment.getSenderAddress() + "\n\n"

                            + "Receiver Address: "
                            + shipment.getReceiverAddress() + "\n\n"

                            + "Weight: "
                            + shipment.getWeight() + " kg\n\n"

                            + "Delivery Fee: "
                            + shipment.getDeliveryFee() + " JOD\n\n"

                            + "Status: "
                            + shipment.getStatus() + "\n\n"

                            + "Payment: "
                            + (shipment.isPaid() ? "Paid" : "Unpaid")
                            + "\n\n"

                            + "Driver: "
                            + (shipment.getDriver() == null
                            ? "Not assigned"
                            : shipment.getDriver().getName())
                            + "\n\n"

                            + "Pickup Date: "
                            + (shipment.getPickupDate() == null
                            ? "Not scheduled"
                            : shipment.getPickupDate())
                            + "\n\n"

                            + "Delivery Attempts: "
                            + shipment.getDeliveryAttempts()
            );

            resultArea.setCaretPosition(0);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
