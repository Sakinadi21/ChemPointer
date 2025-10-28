package ChemVa;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class PHBufferSimulator extends JFrame {
    // Professional color scheme
    private static final Color BACKGROUND_COLOR = new Color(15, 23, 42);
    private static final Color PANEL_COLOR = new Color(30, 41, 59);
    private static final Color ACCENT_COLOR = new Color(14, 165, 233);
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final Color BUTTON_COLOR = new Color(51, 65, 85);
    private static final Color BUTTON_HOVER = new Color(71, 85, 105);

    private JTextField acidConcField, baseConcField, volumeField;
    private JComboBox<String> bufferTypeBox;
    private JTextArea resultArea;
    private JSlider pHSlider;
    private JLabel pHValueLabel;

    public PHBufferSimulator() {
        setTitle("pH & Buffer Solutions - Professional Chemistry Suite");
        setSize(1000, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);
        setLayout(new BorderLayout(20, 20));

        // Header
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Main content
        JPanel mainPanel = createMainPanel();
        add(mainPanel, BorderLayout.CENTER);

        // Back button
        JPanel bottomPanel = createBottomPanel();
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("pH & Buffer Solutions Simulator");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_COLOR);

        JLabel subtitleLabel = new JLabel("Calculate pH, buffer capacity, and acid-base equilibria");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(148, 163, 184));

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(subtitleLabel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createMainPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Buffer type selection
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createStyledLabel("Buffer System:"), gbc);

        gbc.gridx = 1;
        String[] bufferTypes = {"Acetic Acid/Acetate", "Phosphate Buffer", "Ammonia/Ammonium", "Carbonic Acid/Bicarbonate"};
        bufferTypeBox = new JComboBox<>(bufferTypes);
        styleComboBox(bufferTypeBox);
        panel.add(bufferTypeBox, gbc);

        // Concentration inputs
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createStyledLabel("Acid Concentration (M):"), gbc);

        gbc.gridx = 1;
        acidConcField = createStyledTextField("0.1");
        panel.add(acidConcField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(createStyledLabel("Base Concentration (M):"), gbc);

        gbc.gridx = 1;
        baseConcField = createStyledTextField("0.1");
        panel.add(baseConcField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(createStyledLabel("Volume (L):"), gbc);

        gbc.gridx = 1;
        volumeField = createStyledTextField("1.0");
        panel.add(volumeField, gbc);

        // pH slider
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        JPanel pHPanel = new JPanel(new BorderLayout());
        pHPanel.setBackground(BACKGROUND_COLOR);

        JLabel pHLabel = createStyledLabel("Target pH:");
        pHValueLabel = createStyledLabel("7.0");
        pHValueLabel.setForeground(ACCENT_COLOR);
        pHValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        pHSlider = new JSlider(0, 140, 70); // 0-14 pH scale (multiplied by 10)
        pHSlider.setBackground(BACKGROUND_COLOR);
        pHSlider.setForeground(TEXT_COLOR);
        pHSlider.addChangeListener(e -> {
            double pH = pHSlider.getValue() / 10.0;
            pHValueLabel.setText(String.format("%.1f", pH));
        });

        JPanel pHTopPanel = new JPanel(new BorderLayout());
        pHTopPanel.setBackground(BACKGROUND_COLOR);
        pHTopPanel.add(pHLabel, BorderLayout.WEST);
        pHTopPanel.add(pHValueLabel, BorderLayout.EAST);

        pHPanel.add(pHTopPanel, BorderLayout.NORTH);
        pHPanel.add(pHSlider, BorderLayout.CENTER);
        panel.add(pHPanel, gbc);

        // Calculate button
        gbc.gridy = 5; gbc.gridwidth = 2;
        JButton calculateBtn = createStyledButton("Calculate Buffer Properties");
        calculateBtn.addActionListener(e -> calculateBuffer());
        panel.add(calculateBtn, gbc);

        // Results area
        gbc.gridy = 6; gbc.fill = GridBagConstraints.BOTH; gbc.weighty = 1.0;
        resultArea = new JTextArea(15, 50);
        resultArea.setBackground(PANEL_COLOR);
        resultArea.setForeground(TEXT_COLOR);
        resultArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        resultArea.setEditable(false);
        resultArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setBackground(PANEL_COLOR);
        scrollPane.setBorder(BorderFactory.createLineBorder(BUTTON_COLOR, 2));
        panel.add(scrollPane, gbc);

        return panel;
    }

    private void calculateBuffer() {
        try {
            double acidConc = Double.parseDouble(acidConcField.getText());
            double baseConc = Double.parseDouble(baseConcField.getText());
            double volume = Double.parseDouble(volumeField.getText());
            double targetPH = pHSlider.getValue() / 10.0;
            String bufferType = (String) bufferTypeBox.getSelectedItem();

            StringBuilder result = new StringBuilder();
            result.append("BUFFER SOLUTION ANALYSIS\n");
            result.append("========================\n\n");
            result.append("Buffer System: ").append(bufferType).append("\n");
            result.append("Acid Concentration: ").append(acidConc).append(" M\n");
            result.append("Base Concentration: ").append(baseConc).append(" M\n");
            result.append("Volume: ").append(volume).append(" L\n");
            result.append("Target pH: ").append(String.format("%.1f", targetPH)).append("\n\n");

            // Calculate buffer properties based on Henderson-Hasselbalch equation
            double pKa = getPKa(bufferType);
            double calculatedPH = pKa + Math.log10(baseConc / acidConc);

            result.append("CALCULATED PROPERTIES:\n");
            result.append("======================\n");
            result.append("pKa of acid: ").append(String.format("%.2f", pKa)).append("\n");
            result.append("Calculated pH: ").append(String.format("%.2f", calculatedPH)).append("\n");
            result.append("pH difference from target: ").append(String.format("%.2f", Math.abs(calculatedPH - targetPH))).append("\n\n");

            // Buffer capacity calculation
            double bufferCapacity = 2.3 * acidConc * baseConc / Math.pow(acidConc + baseConc, 2);
            result.append("Buffer Capacity (β): ").append(String.format("%.4f", bufferCapacity)).append(" mol/L/pH\n\n");

            // Moles of components
            double molesAcid = acidConc * volume;
            double molesBase = baseConc * volume;

            result.append("BUFFER COMPOSITION:\n");
            result.append("===================\n");
            result.append("Moles of acid: ").append(String.format("%.4f", molesAcid)).append(" mol\n");
            result.append("Moles of base: ").append(String.format("%.4f", molesBase)).append(" mol\n");
            result.append("Acid/Base ratio: ").append(String.format("%.3f", acidConc/baseConc)).append("\n\n");

            // Buffer range
            double lowerRange = pKa - 1;
            double upperRange = pKa + 1;
            result.append("EFFECTIVE BUFFER RANGE:\n");
            result.append("=======================\n");
            result.append("pH Range: ").append(String.format("%.1f", lowerRange)).append(" - ").append(String.format("%.1f", upperRange)).append("\n");

            if (calculatedPH >= lowerRange && calculatedPH <= upperRange) {
                result.append("✓ Buffer is effective at calculated pH\n");
            } else {
                result.append("⚠ Buffer may not be effective at calculated pH\n");
            }

            result.append("\nHenderson-Hasselbalch Equation:\n");
            result.append("pH = pKa + log([A⁻]/[HA])\n");
            result.append("pH = ").append(String.format("%.2f", pKa)).append(" + log(").append(String.format("%.3f", baseConc/acidConc)).append(")\n");
            result.append("pH = ").append(String.format("%.2f", calculatedPH)).append("\n");

            resultArea.setText(result.toString());

        } catch (NumberFormatException e) {
            resultArea.setText("Error: Please enter valid numerical values for all concentrations and volume.");
        }
    }

    private double getPKa(String bufferType) {
        switch (bufferType) {
            case "Acetic Acid/Acetate": return 4.76;
            case "Phosphate Buffer": return 7.21;
            case "Ammonia/Ammonium": return 9.25;
            case "Carbonic Acid/Bicarbonate": return 6.37;
            default: return 7.0;
        }
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JButton backBtn = createStyledButton("← Back to Chemistry Suite");
        backBtn.addActionListener(e -> {
            dispose();
            new ChemistrySimulatorSelection();
        });

        panel.add(backBtn);
        return panel;
    }

    // Utility methods for consistent styling
    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(TEXT_COLOR);
        return label;
    }

    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField(placeholder);
        field.setBackground(PANEL_COLOR);
        field.setForeground(TEXT_COLOR);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BUTTON_COLOR, 2),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        return field;
    }

    private void styleComboBox(JComboBox<String> comboBox) {
        comboBox.setBackground(PANEL_COLOR);
        comboBox.setForeground(TEXT_COLOR);
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        comboBox.setBorder(BorderFactory.createLineBorder(BUTTON_COLOR, 2));
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(BUTTON_COLOR);
        button.setForeground(TEXT_COLOR);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(BUTTON_HOVER);
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(BUTTON_COLOR);
            }
        });

        return button;
    }
}
