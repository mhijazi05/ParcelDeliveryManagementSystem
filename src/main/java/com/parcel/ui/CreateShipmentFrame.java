
package com.parcel.ui;

import com.parcel.model.Shipment;
import com.parcel.service.ShipmentService;
import com.parcel.repository.PersistentShipmentRepository;

import javax.swing.*;
import java.awt.*;

public class CreateShipmentFrame extends JFrame {

    private final ShipmentService service =
            new ShipmentService(
                    new PersistentShipmentRepository());

    private final JTextField id = new JTextField();
    private final JTextField sender = new JTextField();
    private final JTextField receiver = new JTextField();
    private final JTextField senderAddress = new JTextField();
    private final JTextField receiverAddress = new JTextField();
    private final JTextField weight = new JTextField();
    private final JTextField length = new JTextField();
    private final JTextField width = new JTextField();
    private final JTextField height = new JTextField();

    public CreateShipmentFrame() {

        setTitle("Create Shipment");
        setSize(600, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        JLabel title = new JLabel(
                "Create New Shipment",
                SwingConstants.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBackground(new Color(25, 45, 75));
        title.setForeground(Color.WHITE);
        title.setOpaque(true);
        title.setPreferredSize(new Dimension(600, 65));

        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(
                new GridLayout(9, 2, 10, 10));

        form.setBorder(
                BorderFactory.createEmptyBorder(20, 30, 20, 30));

        form.add(new JLabel("Shipment ID:"));
        form.add(id);

        form.add(new JLabel("Sender Name:"));
        form.add(sender);

        form.add(new JLabel("Receiver Name:"));
        form.add(receiver);

        form.add(new JLabel("Sender Address:"));
        form.add(senderAddress);

        form.add(new JLabel("Receiver Address:"));
        form.add(receiverAddress);

        form.add(new JLabel("Weight (kg):"));
        form.add(weight);

        form.add(new JLabel("Length (cm):"));
        form.add(length);

        form.add(new JLabel("Width (cm):"));
        form.add(width);

        form.add(new JLabel("Height (cm):"));
        form.add(height);

        add(form, BorderLayout.CENTER);

        JButton save = new JButton("Create Shipment");

        save.setBackground(new Color(35, 100, 170));
        save.setForeground(Color.WHITE);
        save.setFont(new Font("Arial", Font.BOLD, 16));

        save.addActionListener(e -> createShipment());

        JButton back = new JButton("Back");
        back.addActionListener(e -> dispose());

        JPanel buttons = new JPanel();
        buttons.add(save);
        buttons.add(back);

        add(buttons, BorderLayout.SOUTH);
    }

    private void createShipment() {

        try {

            Shipment shipment = service.createShipment(
                    Integer.parseInt(id.getText().trim()),
                    sender.getText(),
                    receiver.getText(),
                    senderAddress.getText(),
                    receiverAddress.getText(),
                    Double.parseDouble(weight.getText()),
                    Double.parseDouble(length.getText()),
                    Double.parseDouble(width.getText()),
                    Double.parseDouble(height.getText())
            );

            JOptionPane.showMessageDialog(this,
                    "Shipment created successfully!"
                            + "\nTracking Number: "
                            + shipment.getTrackingNumber()
                            + "\nDelivery Fee: "
                            + shipment.getDeliveryFee() + " JOD");

            dispose();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(this,
                    "Please enter valid numeric values.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}

