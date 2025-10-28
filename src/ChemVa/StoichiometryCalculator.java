package ChemVa;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;

public class StoichiometryCalculator extends JFrame {
    // Professional color scheme
    private static final Color BACKGROUND_COLOR = new Color(15, 23, 42);
    private static final Color PANEL_COLOR = new Color(30, 41, 59);
    private static final Color ACCENT_COLOR = new Color(14, 165, 233);
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final Color BUTTON_COLOR = new Color(51, 65, 85);
    private static final Color BUTTON_HOVER = new Color(71, 85, 105);

    private JTextField reactantField, productField, givenAmountField;
    private JComboBox<String> givenUnitBox, desiredUnitBox;
    private JTextArea resultArea;
    private JLabel equationLabel;

    public StoichiometryCalculator() {
        setTitle("Stoichiometry Calculator - Professional Chemistry Suite");
        setSize(900, 700);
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

        JLabel titleLabel = new JLabel("Stoichiometry Calculator");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_COLOR);

        JLabel subtitleLabel = new JLabel("Calculate molar relationships in chemical reactions");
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

        // Chemical equation input
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(createStyledLabel("Chemical Equation:"), gbc);

        gbc.gridy = 1;
        JPanel equationPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        equationPanel.setBackground(BACKGROUND_COLOR);

        equationPanel.add(createStyledLabel("Reactants:"));
        equationPanel.add(createStyledLabel("Products:"));

        reactantField = createStyledTextField("2H2 + O2");
        productField = createStyledTextField("2H2O");
        equationPanel.add(reactantField);
        equationPanel.add(productField);

        panel.add(equationPanel, gbc);

        // Balanced equation display
        gbc.gridy = 2;
        equationLabel = createStyledLabel("Balanced: 2H₂ + O₂ → 2H₂O");
        equationLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        equationLabel.setForeground(ACCENT_COLOR);
        panel.add(equationLabel, gbc);

        // Given amount input
        gbc.gridy = 3; gbc.gridwidth = 1;
        panel.add(createStyledLabel("Given Amount:"), gbc);

        gbc.gridx = 1;
        givenAmountField = createStyledTextField("2.5");
        panel.add(givenAmountField, gbc);

        // Unit selection
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(createStyledLabel("Given Unit:"), gbc);

        gbc.gridx = 1;
        String[] units = {"moles", "grams", "molecules", "liters (STP)"};
        givenUnitBox = new JComboBox<>(units);
        styleComboBox(givenUnitBox);
        panel.add(givenUnitBox, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(createStyledLabel("Desired Unit:"), gbc);

        gbc.gridx = 1;
        desiredUnitBox = new JComboBox<>(units);
        styleComboBox(desiredUnitBox);
        panel.add(desiredUnitBox, gbc);

        // Calculate button
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        JButton calculateBtn = createStyledButton("Calculate Stoichiometry");
        calculateBtn.addActionListener(e -> calculateStoichiometry());
        panel.add(calculateBtn, gbc);

        // Results area
        gbc.gridy = 7; gbc.fill = GridBagConstraints.BOTH; gbc.weighty = 1.0;
        resultArea = new JTextArea(10, 40);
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

    private void calculateStoichiometry() {
        try {
            double givenAmount = Double.parseDouble(givenAmountField.getText());
            String givenUnit = (String) givenUnitBox.getSelectedItem();
            String desiredUnit = (String) desiredUnitBox.getSelectedItem();

            // Sample calculation for H2 + O2 -> H2O
            double molarMassH2 = 2.016; // g/mol
            double molarMassO2 = 31.998; // g/mol
            double molarMassH2O = 18.015; // g/mol

            StringBuilder result = new StringBuilder();
            result.append("STOICHIOMETRY CALCULATION RESULTS\n");
            result.append("=====================================\n\n");
            result.append("Balanced Equation: 2H₂ + O₂ → 2H₂O\n\n");
            result.append("Given: ").append(givenAmount).append(" ").append(givenUnit).append(" of H₂\n\n");

            // Convert to moles first
            double molesGiven = givenAmount;
            if (givenUnit.equals("grams")) {
                molesGiven = givenAmount / molarMassH2;
            } else if (givenUnit.equals("molecules")) {
                molesGiven = givenAmount / 6.022e23;
            } else if (givenUnit.equals("liters (STP)")) {
                molesGiven = givenAmount / 22.4;
            }

            // Stoichiometric calculations
            double molesO2 = molesGiven * (1.0/2.0); // 1 mol O2 : 2 mol H2
            double molesH2O = molesGiven * (2.0/2.0); // 2 mol H2O : 2 mol H2

            result.append("Molar Relationships:\n");
            result.append("• H₂: ").append(String.format("%.4f", molesGiven)).append(" mol\n");
            result.append("• O₂: ").append(String.format("%.4f", molesO2)).append(" mol\n");
            result.append("• H₂O: ").append(String.format("%.4f", molesH2O)).append(" mol\n\n");

            // Convert to desired unit
            double finalAmount = molesH2O;
            if (desiredUnit.equals("grams")) {
                finalAmount = molesH2O * molarMassH2O;
            } else if (desiredUnit.equals("molecules")) {
                finalAmount = molesH2O * 6.022e23;
            } else if (desiredUnit.equals("liters (STP)")) {
                finalAmount = molesH2O * 22.4;
            }

            result.append("FINAL ANSWER:\n");
            result.append("H₂O produced: ").append(String.format("%.4f", finalAmount)).append(" ").append(desiredUnit).append("\n\n");

            result.append("Conversion Steps:\n");
            result.append("1. Convert given amount to moles\n");
            result.append("2. Use mole ratio from balanced equation\n");
            result.append("3. Convert to desired unit\n");

            resultArea.setText(result.toString());

        } catch (NumberFormatException e) {
            resultArea.setText("Error: Please enter valid numerical values.");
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
