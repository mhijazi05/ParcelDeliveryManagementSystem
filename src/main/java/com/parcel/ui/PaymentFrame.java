
package com.parcel.ui;

import com.parcel.model.Shipment;
import com.parcel.repository.PersistentShipmentRepository;
import com.parcel.service.ShipmentService;

import javax.swing.*;
import java.awt.*;

public class PaymentFrame extends JFrame {

    private final ShipmentService service =
            new ShipmentService(
                    new PersistentShipmentRepository());

    private final JTextField trackingField =
            new JTextField();

    private final JTextField amountField =
            new JTextField();

    private final JLabel feeLabel =
            new JLabel("-");

    private final JLabel statusLabel =
            new JLabel("-");

    public PaymentFrame() {

        setTitle("Payment");
        setSize(650, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        JLabel title = new JLabel(
                "Shipment Payment",
                SwingConstants.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBackground(new Color(25, 45, 75));
        title.setForeground(Color.WHITE);
        title.setOpaque(true);
        title.setPreferredSize(new Dimension(650, 65));

        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(
                new GridLayout(4, 2, 15, 15));

        form.setBorder(
                BorderFactory.createEmptyBorder(25, 30, 25, 30));

        form.add(new JLabel("Tracking Number:"));
        form.add(trackingField);

        form.add(new JLabel("Delivery Fee:"));
        form.add(feeLabel);

        form.add(new JLabel("Payment Status:"));
        form.add(statusLabel);

        form.add(new JLabel("Payment Amount (JOD):"));
        form.add(amountField);

        add(form, BorderLayout.CENTER);

        JButton search = new JButton("Find Shipment");
        JButton pay = new JButton("Record Payment");
        JButton back = new JButton("Back");

        pay.setBackground(new Color(35, 100, 170));
        pay.setForeground(Color.WHITE);

        JPanel buttons = new JPanel();

        buttons.add(search);
        buttons.add(pay);
        buttons.add(back);

        add(buttons, BorderLayout.SOUTH);

        search.addActionListener(e -> findShipment());

        pay.addActionListener(e -> recordPayment());

        back.addActionListener(e -> dispose());
    }

    private void findShipment() {

        feeLabel.setText("-");
        statusLabel.setText("-");
        amountField.setText("");

        try {

            Shipment shipment = service.trackShipment(
                    trackingField.getText().trim());

            if (shipment == null) {

                JOptionPane.showMessageDialog(this,
                        "Shipment not found.");

                return;
            }

            feeLabel.setText(
                    shipment.getDeliveryFee() + " JOD");

            statusLabel.setText(
                    shipment.isPaid() ? "Paid" : "Unpaid");

            if (!shipment.isPaid()) {

                amountField.setText(
                        String.valueOf(
                                shipment.getDeliveryFee()));
            }

        } catch (Exception e) {

            showError(e);
        }
    }

    private void recordPayment() {

        try {

            String tracking =
                    trackingField.getText().trim();

            double amount = Double.parseDouble(
                    amountField.getText().trim());

            boolean success =
                    service.recordPayment(tracking, amount);

            if (success) {

                JOptionPane.showMessageDialog(this,
                        "Payment recorded successfully!");

                findShipment();

            } else {

                JOptionPane.showMessageDialog(this,
                        "Payment failed. Check shipment, "
                                + "amount and payment status.");
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(this,
                    "Please enter a valid payment amount.");

        } catch (Exception e) {

            showError(e);
        }
    }

    private void showError(Exception e) {

        JOptionPane.showMessageDialog(this,
                e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
