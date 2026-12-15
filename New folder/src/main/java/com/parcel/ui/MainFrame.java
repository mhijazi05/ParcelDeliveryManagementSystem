
package com.parcel.ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {

        setTitle("Parcel & Delivery Management System");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        JLabel title = new JLabel(
                "Parcel & Delivery Management System",
                SwingConstants.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        title.setBackground(new Color(25, 45, 75));
        title.setOpaque(true);
        title.setPreferredSize(new Dimension(1000, 90));

        add(title, BorderLayout.NORTH);

        JPanel menu = new JPanel(new GridLayout(3, 2, 20, 20));

        menu.setBorder(
                BorderFactory.createEmptyBorder(40, 80, 40, 80));

        menu.setBackground(new Color(240, 244, 248));

        JButton createShipmentButton =
                createButton("Create Shipment");

        createShipmentButton.addActionListener(e ->
                new CreateShipmentFrame().setVisible(true));

        menu.add(createShipmentButton);
        JButton manageShipmentsButton =
                createButton("Manage Shipments");

        manageShipmentsButton.addActionListener(e ->
                new ManageShipmentsFrame().setVisible(true));

        menu.add(manageShipmentsButton);
        JButton trackShipmentButton =
                createButton("Track Shipment");

        trackShipmentButton.addActionListener(e ->
                new TrackShipmentFrame().setVisible(true));

        menu.add(trackShipmentButton);
        JButton manageDriversButton =
                createButton("Manage Drivers");

        manageDriversButton.addActionListener(e ->
                new ManageDriversFrame().setVisible(true));

        menu.add(manageDriversButton);
        JButton paymentButton =
                createButton("Payment");

        paymentButton.addActionListener(e ->
                new PaymentFrame().setVisible(true));

        menu.add(paymentButton);
        JButton reportsButton =
                createButton("Reports");

        reportsButton.addActionListener(e ->
                new ReportsFrame().setVisible(true));

        menu.add(reportsButton);

        add(menu, BorderLayout.CENTER);

        JLabel footer = new JLabel(
                "SE430 - Software Testing Project",
                SwingConstants.CENTER);

        footer.setPreferredSize(new Dimension(1000, 45));

        add(footer, BorderLayout.SOUTH);
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setBackground(new Color(35, 100, 170));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}

