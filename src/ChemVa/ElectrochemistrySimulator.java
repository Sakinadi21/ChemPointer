package ChemVa;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;

public class ElectrochemistrySimulator extends JFrame implements ActionListener {

    private static final Color BACKGROUND_PRIMARY = new Color(15, 23, 42);
    private static final Color BACKGROUND_SECONDARY = new Color(30, 41, 59);
    private static final Color ACCENT_PRIMARY = new Color(34, 197, 94);
    private static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    private static final Color TEXT_SECONDARY = new Color(203, 213, 225);
    private static final Color BUTTON_HOVER = new Color(22, 163, 74);
    private static final Color BORDER_COLOR = new Color(71, 85, 105);

    private JPanel controlPanel, cellPanel, calculationPanel;
    private JComboBox<String> cellSelector;
    private JButton calculateButton, backButton, animateButton;
    private JTextField currentField, timeField;
    private JLabel voltageLabel, chargeLabel, massLabel;
    private ElectrochemicalCell cellViz;
    private DecimalFormat df = new DecimalFormat("#.###");

    private String[] cellTypes = {
            "Galvanic Cell (Zn-Cu)",
            "Electrolytic Cell (NaCl)",
            "Lead-Acid Battery",
            "Lithium-Ion Battery"
    };

    public ElectrochemistrySimulator() {
        initializeFrame();
        createComponents();
        setupLayout();
        setVisible(true);
    }

    private void initializeFrame() {
        setTitle("Electrochemistry Simulator");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_PRIMARY);
    }

    private void createComponents() {
        createControlPanel();
        createCellPanel();
        createCalculationPanel();
    }

    private void createControlPanel() {
        controlPanel = new JPanel(new GridBagLayout());
        controlPanel.setBackground(BACKGROUND_SECONDARY);
        controlPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel titleLabel = new JLabel("Electrochemistry");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_PRIMARY);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        controlPanel.add(titleLabel, gbc);

        gbc.gridy++; gbc.gridwidth = 1;
        JLabel selectorLabel = new JLabel("Select Cell Type:");
        selectorLabel.setForeground(TEXT_SECONDARY);
        controlPanel.add(selectorLabel, gbc);

        gbc.gridy++; gbc.gridwidth = 2;
        cellSelector = new JComboBox<>(cellTypes);
        cellSelector.setBackground(BACKGROUND_PRIMARY);
        cellSelector.setForeground(TEXT_PRIMARY);
        cellSelector.addActionListener(this);
        controlPanel.add(cellSelector, gbc);

        gbc.gridy++; gbc.gridwidth = 1;
        JLabel currentLabel = new JLabel("Current (A):");
        currentLabel.setForeground(TEXT_SECONDARY);
        controlPanel.add(currentLabel, gbc);

        gbc.gridx = 1;
        currentField = createStyledTextField("1.0");
        controlPanel.add(currentField, gbc);

        gbc.gridx = 0; gbc.gridy++;
        JLabel timeLabel = new JLabel("Time (s):");
        timeLabel.setForeground(TEXT_SECONDARY);
        controlPanel.add(timeLabel, gbc);

        gbc.gridx = 1;
        timeField = createStyledTextField("3600");
        controlPanel.add(timeField, gbc);

        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 1;
        calculateButton = createStyledButton("Calculate");
        calculateButton.addActionListener(this);
        controlPanel.add(calculateButton, gbc);

        gbc.gridx = 1;
        animateButton = createStyledButton("Animate");
        animateButton.addActionListener(this);
        controlPanel.add(animateButton, gbc);

        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2;
        backButton = createStyledButton("Back");
        backButton.addActionListener(this);
        controlPanel.add(backButton, gbc);
    }

    private void createCellPanel() {
        cellPanel = new JPanel(new BorderLayout());
        cellPanel.setBackground(BACKGROUND_PRIMARY);
        cellPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel titleLabel = new JLabel("Electrochemical Cell", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(TEXT_PRIMARY);

        cellViz = new ElectrochemicalCell();

        cellPanel.add(titleLabel, BorderLayout.NORTH);
        cellPanel.add(cellViz, BorderLayout.CENTER);
    }

    private void createCalculationPanel() {
        calculationPanel = new JPanel(new GridBagLayout());
        calculationPanel.setBackground(BACKGROUND_SECONDARY);
        calculationPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel titleLabel = new JLabel("Calculations");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(TEXT_PRIMARY);
        gbc.gridx = 0; gbc.gridy = 0;
        calculationPanel.add(titleLabel, gbc);

        gbc.gridy++;
        voltageLabel = new JLabel("Cell Voltage: 1.10 V");
        voltageLabel.setForeground(ACCENT_PRIMARY);
        voltageLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        calculationPanel.add(voltageLabel, gbc);

        gbc.gridy++;
        chargeLabel = new JLabel("Charge Transferred: 0 C");
        chargeLabel.setForeground(TEXT_SECONDARY);
        calculationPanel.add(chargeLabel, gbc);

        gbc.gridy++;
        massLabel = new JLabel("Mass Deposited: 0 g");
        massLabel.setForeground(TEXT_SECONDARY);
        calculationPanel.add(massLabel, gbc);

        gbc.gridy++;
        JTextArea equationsArea = new JTextArea(
                "Key Equations:\n" +
                        "Q = I × t (Charge)\n" +
                        "m = (Q × M) / (n × F)\n" +
                        "F = 96,485 C/mol\n" +
                        "E°cell = E°cathode - E°anode"
        );
        equationsArea.setBackground(BACKGROUND_PRIMARY);
        equationsArea.setForeground(TEXT_SECONDARY);
        equationsArea.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        equationsArea.setEditable(false);
        equationsArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        calculationPanel.add(equationsArea, gbc);
    }

    private JTextField createStyledTextField(String text) {
        JTextField field = new JTextField(text, 10);
        field.setBackground(BACKGROUND_PRIMARY);
        field.setForeground(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return field;
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(BACKGROUND_SECONDARY);
        button.setForeground(TEXT_PRIMARY);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                button.setBackground(BUTTON_HOVER);
            }
            public void mouseExited(MouseEvent evt) {
                button.setBackground(BACKGROUND_SECONDARY);
            }
        });

        return button;
    }

    private void setupLayout() {
        setLayout(new BorderLayout(10, 10));

        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.add(controlPanel, BorderLayout.NORTH);
        leftPanel.add(calculationPanel, BorderLayout.CENTER);

        add(leftPanel, BorderLayout.WEST);
        add(cellPanel, BorderLayout.CENTER);
    }

    private void performCalculations() {
        try {
            double current = Double.parseDouble(currentField.getText());
            double time = Double.parseDouble(timeField.getText());

            // Calculate charge transferred
            double charge = current * time;
            chargeLabel.setText("Charge Transferred: " + df.format(charge) + " C");

            // Calculate mass deposited (assuming Cu deposition)
            double faraday = 96485; // C/mol
            double molarMass = 63.546; // Cu molar mass
            int electrons = 2; // Cu2+ + 2e- -> Cu

            double mass = (charge * molarMass) / (electrons * faraday);
            massLabel.setText("Mass Deposited: " + df.format(mass) + " g");

            cellViz.updateCell(current, charge);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == cellSelector) {
            String selected = (String) cellSelector.getSelectedItem();
            if (selected.contains("Zn-Cu")) {
                voltageLabel.setText("Cell Voltage: 1.10 V");
            } else if (selected.contains("NaCl")) {
                voltageLabel.setText("Cell Voltage: 4.07 V");
            }
            cellViz.repaint();
        } else if (e.getSource() == calculateButton) {
            performCalculations();
        } else if (e.getSource() == animateButton) {
            JOptionPane.showMessageDialog(this,
                    "Animation showing electron flow and ion movement\n" +
                            "would be displayed here with real-time visualization.",
                    "Cell Animation", JOptionPane.INFORMATION_MESSAGE);
        } else if (e.getSource() == backButton) {
            new ChemistrySimulatorSelection();
            this.dispose();
        }
    }

    class ElectrochemicalCell extends JPanel {
        private double current = 0;
        private double charge = 0;

        public void updateCell(double current, double charge) {
            this.current = current;
            this.charge = charge;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            setBackground(BACKGROUND_PRIMARY);

            int width = getWidth();
            int height = getHeight();
            int centerY = height / 2;

            // Draw electrodes
            g2d.setColor(Color.GRAY);
            g2d.setStroke(new BasicStroke(8));
            g2d.drawLine(width/4, centerY - 100, width/4, centerY + 100); // Anode
            g2d.drawLine(3*width/4, centerY - 100, 3*width/4, centerY + 100); // Cathode

            // Draw solution
            g2d.setColor(new Color(100, 150, 255, 100));
            g2d.fillRect(width/4 - 50, centerY - 80, width/2 + 100, 160);

            // Draw wire
            g2d.setColor(Color.ORANGE);
            g2d.setStroke(new BasicStroke(4));
            g2d.drawLine(width/4, centerY - 120, 3*width/4, centerY - 120);

            // Draw current flow
            if (current > 0) {
                g2d.setColor(Color.RED);
                for (int i = 0; i < 5; i++) {
                    int x = width/4 + 20 + i * 80;
                    g2d.fillOval(x, centerY - 125, 8, 8);
                }
            }

            // Labels
            g2d.setColor(TEXT_PRIMARY);
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2d.drawString("Anode (-)", width/4 - 30, centerY + 130);
            g2d.drawString("Cathode (+)", 3*width/4 - 40, centerY + 130);

            // Reactions
            g2d.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2d.drawString("Zn → Zn²⁺ + 2e⁻", width/4 - 50, centerY + 150);
            g2d.drawString("Cu²⁺ + 2e⁻ → Cu", 3*width/4 - 60, centerY + 150);

            // Current indicator
            if (current > 0) {
                g2d.setColor(ACCENT_PRIMARY);
                g2d.drawString("Current: " + df.format(current) + " A", width/2 - 40, 50);
            }
        }
    }
}
