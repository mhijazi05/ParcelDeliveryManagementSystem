
package com.parcel.ui;

import com.parcel.repository.PersistentShipmentRepository;
import com.parcel.service.ShipmentService;

import javax.swing.*;
import java.awt.*;

public class ReportsFrame extends JFrame {

    private final ShipmentService service =
            new ShipmentService(
                    new PersistentShipmentRepository());

    private final JTextArea reportArea =
            new JTextArea();

    public ReportsFrame() {

        setTitle("Delivery Reports");
        setSize(650, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        JLabel title = new JLabel(
                "Delivery Reports",
                SwingConstants.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBackground(new Color(25, 45, 75));
        title.setForeground(Color.WHITE);
        title.setOpaque(true);
        title.setPreferredSize(new Dimension(650, 65));

        add(title, BorderLayout.NORTH);

        reportArea.setEditable(false);

        reportArea.setFont(
                new Font("Monospaced", Font.PLAIN, 20));

        reportArea.setMargin(
                new Insets(25, 25, 25, 25));

        add(new JScrollPane(reportArea),
                BorderLayout.CENTER);

        JButton generate = new JButton("Generate Report");
        JButton back = new JButton("Back");

        generate.setBackground(new Color(35, 100, 170));
        generate.setForeground(Color.WHITE);

        JPanel buttons = new JPanel();

        buttons.add(generate);
        buttons.add(back);

        add(buttons, BorderLayout.SOUTH);

        generate.addActionListener(e -> generateReport());

        back.addActionListener(e -> dispose());

        generateReport();
    }

    private void generateReport() {

        try {

            String report = service.generateDeliveryReport();

            reportArea.setText(
                    "DELIVERY SUMMARY\n"
                            + "--------------------------\n\n"
                            + report
            );

            reportArea.setCaretPosition(0);

        } catch (Exception e) {

            reportArea.setText("");

            JOptionPane.showMessageDialog(this,
                    e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
