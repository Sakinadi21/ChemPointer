package ChemVa;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ThermochemistrySimulator extends JFrame {
    // Professional color scheme
    private static final Color BACKGROUND_COLOR = new Color(15, 23, 42);
    private static final Color PANEL_COLOR = new Color(30, 41, 59);
    private static final Color ACCENT_COLOR = new Color(14, 165, 233);
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final Color BUTTON_COLOR = new Color(51, 65, 85);
    private static final Color BUTTON_HOVER = new Color(71, 85, 105);

    private JTextField enthalpyField, entropyField, temperatureField;
    private JComboBox<String> reactionTypeBox;
    private JTextArea resultArea;
    private JPanel energyDiagramPanel;

    public ThermochemistrySimulator() {
        setTitle("Thermochemistry Simulator - Professional Chemistry Suite");
        setSize(1100, 800);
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

        JLabel titleLabel = new JLabel("Thermochemistry Simulator");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_COLOR);

        JLabel subtitleLabel = new JLabel("Calculate enthalpy, entropy, and Gibbs free energy changes");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(148, 163, 184));

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(subtitleLabel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createMainPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Left panel - inputs and calculations
        JPanel leftPanel = createInputPanel();
        panel.add(leftPanel, BorderLayout.WEST);

        // Right panel - energy diagram
        JPanel rightPanel = createEnergyDiagramPanel();
        panel.add(rightPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BACKGROUND_COLOR);
        panel.setPreferredSize(new Dimension(500, 600));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Reaction type
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createStyledLabel("Reaction Type:"), gbc);

        gbc.gridx = 1;
        String[] reactionTypes = {"Combustion", "Formation", "Fusion", "Vaporization", "Sublimation", "Custom"};
        reactionTypeBox = new JComboBox<>(reactionTypes);
        styleComboBox(reactionTypeBox);
        panel.add(reactionTypeBox, gbc);

        // Enthalpy input
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createStyledLabel("ΔH (kJ/mol):"), gbc);

        gbc.gridx = 1;
        enthalpyField = createStyledTextField("-285.8");
        panel.add(enthalpyField, gbc);

        // Entropy input
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(createStyledLabel("ΔS (J/mol·K):"), gbc);

        gbc.gridx = 1;
        entropyField = createStyledTextField("-163.2");
        panel.add(entropyField, gbc);

        // Temperature input
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(createStyledLabel("Temperature (K):"), gbc);

        gbc.gridx = 1;
        temperatureField = createStyledTextField("298.15");
        panel.add(temperatureField, gbc);

        // Calculate button
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        JButton calculateBtn = createStyledButton("Calculate Thermodynamic Properties");
        calculateBtn.addActionListener(e -> calculateThermodynamics());
        panel.add(calculateBtn, gbc);

        // Results area
        gbc.gridy = 5; gbc.fill = GridBagConstraints.BOTH; gbc.weighty = 1.0;
        resultArea = new JTextArea(20, 30);
        resultArea.setBackground(PANEL_COLOR);
        resultArea.setForeground(TEXT_COLOR);
        resultArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        resultArea.setEditable(false);
        resultArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setBackground(PANEL_COLOR);
        scrollPane.setBorder(BorderFactory.createLineBorder(BUTTON_COLOR, 2));
        panel.add(scrollPane, gbc);

        return panel;
    }

    private JPanel createEnergyDiagramPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL_COLOR);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BUTTON_COLOR, 2),
                "Energy Diagram",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 16),
                TEXT_COLOR
        ));

        energyDiagramPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawEnergyDiagram(g);
            }
        };
        energyDiagramPanel.setBackground(PANEL_COLOR);
        energyDiagramPanel.setPreferredSize(new Dimension(500, 400));

        panel.add(energyDiagramPanel, BorderLayout.CENTER);

        return panel;
    }

    private void drawEnergyDiagram(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = energyDiagramPanel.getWidth();
        int height = energyDiagramPanel.getHeight();

        if (width <= 0 || height <= 0) return;

        // Draw axes
        g2d.setColor(TEXT_COLOR);
        g2d.setStroke(new BasicStroke(2));

        int marginX = 50;
        int marginY = 50;
        int axisWidth = width - 2 * marginX;
        int axisHeight = height - 2 * marginY;

        // Y-axis (Energy)
        g2d.drawLine(marginX, marginY, marginX, height - marginY);
        // X-axis (Reaction Progress)
        g2d.drawLine(marginX, height - marginY, width - marginX, height - marginY);

        // Labels
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2d.drawString("Energy", 10, marginY - 10);
        g2d.drawString("Reaction Progress", width/2 - 50, height - 10);

        // Draw energy levels
        try {
            double deltaH = Double.parseDouble(enthalpyField.getText());

            int reactantLevel = height - marginY - 100;
            int productLevel = reactantLevel + (int)(deltaH * 2); // Scale factor

            // Reactants level
            g2d.setColor(ACCENT_COLOR);
            g2d.setStroke(new BasicStroke(3));
            g2d.drawLine(marginX + 50, reactantLevel, marginX + 150, reactantLevel);
            g2d.drawString("Reactants", marginX + 60, reactantLevel - 10);

            // Products level
            g2d.drawLine(width - marginX - 150, productLevel, width - marginX - 50, productLevel);
            g2d.drawString("Products", width - marginX - 140, productLevel - 10);

            // Activation energy curve (simplified)
            g2d.setColor(new Color(255, 165, 0)); // Orange
            int[] xPoints = {marginX + 150, marginX + 200, marginX + 250, marginX + 300, width - marginX - 150};
            int[] yPoints = {reactantLevel, reactantLevel - 80, reactantLevel - 100, reactantLevel - 80, productLevel};
            g2d.drawPolyline(xPoints, yPoints, 5);

            // ΔH arrow
            g2d.setColor(Color.RED);
            g2d.setStroke(new BasicStroke(2));
            int arrowX = width - marginX - 200;
            g2d.drawLine(arrowX, reactantLevel, arrowX, productLevel);

            // Arrow head
            if (deltaH > 0) { // Endothermic
                g2d.drawLine(arrowX, productLevel, arrowX - 5, productLevel - 10);
                g2d.drawLine(arrowX, productLevel, arrowX + 5, productLevel - 10);
                g2d.drawString("ΔH > 0", arrowX + 10, (reactantLevel + productLevel) / 2);
                g2d.drawString("Endothermic", arrowX + 10, (reactantLevel + productLevel) / 2 + 20);
            } else { // Exothermic
                g2d.drawLine(arrowX, reactantLevel, arrowX - 5, reactantLevel + 10);
                g2d.drawLine(arrowX, reactantLevel, arrowX + 5, reactantLevel + 10);
                g2d.drawString("ΔH < 0", arrowX + 10, (reactantLevel + productLevel) / 2);
                g2d.drawString("Exothermic", arrowX + 10, (reactantLevel + productLevel) / 2 + 20);
            }

        } catch (NumberFormatException e) {
            g2d.setColor(TEXT_COLOR);
            g2d.drawString("Enter valid ΔH value to see energy diagram", width/2 - 100, height/2);
        }
    }

    private void calculateThermodynamics() {
        try {
            double deltaH = Double.parseDouble(enthalpyField.getText()); // kJ/mol
            double deltaS = Double.parseDouble(entropyField.getText()); // J/mol·K
            double temperature = Double.parseDouble(temperatureField.getText()); // K
            String reactionType = (String) reactionTypeBox.getSelectedItem();

            // Convert ΔS to kJ/mol·K for consistency
            double deltaSInKJ = deltaS / 1000.0;

            // Calculate Gibbs free energy: ΔG = ΔH - TΔS
            double deltaG = deltaH - (temperature * deltaSInKJ);

            StringBuilder result = new StringBuilder();
            result.append("THERMOCHEMISTRY ANALYSIS\n");
            result.append("========================\n\n");
            result.append("Reaction Type: ").append(reactionType).append("\n");
            result.append("Temperature: ").append(temperature).append(" K (").append(String.format("%.1f", temperature - 273.15)).append(" °C)\n\n");

            result.append("THERMODYNAMIC PARAMETERS:\n");
            result.append("=========================\n");
            result.append("ΔH (Enthalpy): ").append(String.format("%.2f", deltaH)).append(" kJ/mol\n");
            result.append("ΔS (Entropy): ").append(String.format("%.2f", deltaS)).append(" J/mol·K\n");
            result.append("ΔG (Gibbs Free Energy): ").append(String.format("%.2f", deltaG)).append(" kJ/mol\n\n");

            // Thermodynamic analysis
            result.append("THERMODYNAMIC ANALYSIS:\n");
            result.append("=======================\n");

            // Enthalpy analysis
            if (deltaH > 0) {
                result.append("• Enthalpy: ENDOTHERMIC (ΔH > 0)\n");
                result.append("  Heat is absorbed from surroundings\n");
            } else {
                result.append("• Enthalpy: EXOTHERMIC (ΔH < 0)\n");
                result.append("  Heat is released to surroundings\n");
            }

            // Entropy analysis
            if (deltaS > 0) {
                result.append("• Entropy: INCREASES (ΔS > 0)\n");
                result.append("  System becomes more disordered\n");
            } else {
                result.append("• Entropy: DECREASES (ΔS < 0)\n");
                result.append("  System becomes more ordered\n");
            }

            // Gibbs free energy analysis
            if (deltaG < 0) {
                result.append("• Gibbs Free Energy: SPONTANEOUS (ΔG < 0)\n");
                result.append("  Reaction proceeds spontaneously\n");
            } else if (deltaG > 0) {
                result.append("• Gibbs Free Energy: NON-SPONTANEOUS (ΔG > 0)\n");
                result.append("  Reaction requires external energy\n");
            } else {
                result.append("• Gibbs Free Energy: AT EQUILIBRIUM (ΔG = 0)\n");
                result.append("  System is at equilibrium\n");
            }

            result.append("\nEQUILIBRIUM ANALYSIS:\n");
            result.append("=====================\n");

            // Calculate equilibrium constant
            double R = 8.314; // J/mol·K
            double deltaGInJ = deltaG * 1000; // Convert to J/mol
            double K = Math.exp(-deltaGInJ / (R * temperature));

            result.append("Equilibrium Constant (K): ").append(String.format("%.2e", K)).append("\n");

            if (K > 1) {
                result.append("K > 1: Products favored at equilibrium\n");
            } else if (K < 1) {
                result.append("K < 1: Reactants favored at equilibrium\n");
            } else {
                result.append("K ≈ 1: Equal concentrations at equilibrium\n");
            }

            // Temperature dependence
            result.append("\nTEMPERATURE EFFECTS:\n");
            result.append("====================\n");
            double deltaG25 = deltaH - (298.15 * deltaSInKJ);
            double deltaG100 = deltaH - (373.15 * deltaSInKJ);

            result.append("ΔG at 25°C: ").append(String.format("%.2f", deltaG25)).append(" kJ/mol\n");
            result.append("ΔG at 100°C: ").append(String.format("%.2f", deltaG100)).append(" kJ/mol\n");

            // Calculate temperature at which ΔG = 0
            if (Math.abs(deltaSInKJ) > 1e-6) {
                double equilibriumTemp = deltaH / deltaSInKJ;
                result.append("Temperature at ΔG = 0: ").append(String.format("%.1f", equilibriumTemp)).append(" K (").append(String.format("%.1f", equilibriumTemp - 273.15)).append(" °C)\n");
            }

            result.append("\nFUNDAMENTAL EQUATIONS:\n");
            result.append("======================\n");
            result.append("ΔG = ΔH - TΔS\n");
            result.append("ΔG = -RT ln(K)\n");
            result.append("K = e^(-ΔG/RT)\n");

            resultArea.setText(result.toString());

            // Repaint energy diagram
            energyDiagramPanel.repaint();

        } catch (NumberFormatException e) {
            resultArea.setText("Error: Please enter valid numerical values for all thermodynamic parameters.");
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
