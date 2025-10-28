package ChemVa;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;

public class GasLawsCalculator extends JFrame implements ActionListener {

    private static final Color BACKGROUND_PRIMARY = new Color(15, 23, 42);
    private static final Color BACKGROUND_SECONDARY = new Color(30, 41, 59);
    private static final Color ACCENT_PRIMARY = new Color(34, 197, 94);
    private static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    private static final Color TEXT_SECONDARY = new Color(203, 213, 225);
    private static final Color BUTTON_HOVER = new Color(22, 163, 74);
    private static final Color BORDER_COLOR = new Color(71, 85, 105);

    private JPanel controlPanel, calculationPanel, visualPanel;
    private JComboBox<String> lawSelector;
    private JTextField[] inputFields;
    private JLabel[] inputLabels, resultLabels;
    private JButton calculateButton, clearButton, backButton;
    private GasVisualization gasViz;
    private DecimalFormat df = new DecimalFormat("#.###");

    private String[] gasLaws = {
            "Boyle's Law (P₁V₁ = P₂V₂)",
            "Charles's Law (V₁/T₁ = V₂/T₂)",
            "Gay-Lussac's Law (P₁/T₁ = P₂/T₂)",
            "Combined Gas Law",
            "Ideal Gas Law (PV = nRT)"
    };

    public GasLawsCalculator() {
        initializeFrame();
        createComponents();
        setupLayout();
        setVisible(true);
    }

    private void initializeFrame() {
        setTitle("Gas Laws Calculator");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_PRIMARY);
    }

    private void createComponents() {
        createControlPanel();
        createCalculationPanel();
        createVisualizationPanel();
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

        JLabel titleLabel = new JLabel("Gas Laws Calculator");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_PRIMARY);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        controlPanel.add(titleLabel, gbc);

        gbc.gridy++; gbc.gridwidth = 1;
        JLabel selectorLabel = new JLabel("Select Gas Law:");
        selectorLabel.setForeground(TEXT_SECONDARY);
        controlPanel.add(selectorLabel, gbc);

        gbc.gridy++; gbc.gridwidth = 2;
        lawSelector = new JComboBox<>(gasLaws);
        lawSelector.setBackground(BACKGROUND_PRIMARY);
        lawSelector.setForeground(TEXT_PRIMARY);
        lawSelector.addActionListener(this);
        controlPanel.add(lawSelector, gbc);

        gbc.gridy++; gbc.gridwidth = 1;
        calculateButton = createStyledButton("Calculate");
        calculateButton.addActionListener(this);
        controlPanel.add(calculateButton, gbc);

        gbc.gridx = 1;
        clearButton = createStyledButton("Clear");
        clearButton.addActionListener(this);
        controlPanel.add(clearButton, gbc);

        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2;
        backButton = createStyledButton("Back");
        backButton.addActionListener(this);
        controlPanel.add(backButton, gbc);
    }

    private void createCalculationPanel() {
        calculationPanel = new JPanel(new GridBagLayout());
        calculationPanel.setBackground(BACKGROUND_SECONDARY);
        calculationPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        setupBoyleFields(); // Default to Boyle's Law
    }

    private void setupBoyleFields() {
        calculationPanel.removeAll();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel titleLabel = new JLabel("Boyle's Law: P₁V₁ = P₂V₂");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(ACCENT_PRIMARY);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        calculationPanel.add(titleLabel, gbc);

        String[] labels = {"Initial Pressure (P₁):", "Initial Volume (V₁):",
                "Final Pressure (P₂):", "Final Volume (V₂):"};
        String[] units = {"atm", "L", "atm", "L"};

        inputFields = new JTextField[4];
        inputLabels = new JLabel[4];
        resultLabels = new JLabel[4];

        for (int i = 0; i < 4; i++) {
            gbc.gridwidth = 1; gbc.gridy++;
            inputLabels[i] = new JLabel(labels[i]);
            inputLabels[i].setForeground(TEXT_SECONDARY);
            gbc.gridx = 0;
            calculationPanel.add(inputLabels[i], gbc);

            inputFields[i] = createStyledTextField();
            gbc.gridx = 1;
            calculationPanel.add(inputFields[i], gbc);

            JLabel unitLabel = new JLabel(units[i]);
            unitLabel.setForeground(TEXT_SECONDARY);
            gbc.gridx = 2;
            calculationPanel.add(unitLabel, gbc);
        }

        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 3;
        JLabel instructionLabel = new JLabel("Leave one field empty to calculate it");
        instructionLabel.setForeground(TEXT_SECONDARY);
        instructionLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        calculationPanel.add(instructionLabel, gbc);

        calculationPanel.revalidate();
        calculationPanel.repaint();
    }

    private void createVisualizationPanel() {
        visualPanel = new JPanel(new BorderLayout());
        visualPanel.setBackground(BACKGROUND_PRIMARY);
        visualPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel titleLabel = new JLabel("Gas Behavior Visualization", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(TEXT_PRIMARY);

        gasViz = new GasVisualization();

        visualPanel.add(titleLabel, BorderLayout.NORTH);
        visualPanel.add(gasViz, BorderLayout.CENTER);
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField(10);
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
        add(visualPanel, BorderLayout.CENTER);
    }

    private void calculateBoyle() {
        try {
            double p1 = 0, v1 = 0, p2 = 0, v2 = 0;
            int emptyField = -1;

            for (int i = 0; i < 4; i++) {
                if (inputFields[i].getText().trim().isEmpty()) {
                    if (emptyField == -1) {
                        emptyField = i;
                    } else {
                        JOptionPane.showMessageDialog(this, "Please leave exactly one field empty");
                        return;
                    }
                }
            }

            if (emptyField == -1) {
                JOptionPane.showMessageDialog(this, "Please leave one field empty to calculate");
                return;
            }

            // Parse known values
            if (emptyField != 0) p1 = Double.parseDouble(inputFields[0].getText());
            if (emptyField != 1) v1 = Double.parseDouble(inputFields[1].getText());
            if (emptyField != 2) p2 = Double.parseDouble(inputFields[2].getText());
            if (emptyField != 3) v2 = Double.parseDouble(inputFields[3].getText());

            // Calculate missing value
            switch (emptyField) {
                case 0: // Calculate P1
                    p1 = (p2 * v2) / v1;
                    inputFields[0].setText(df.format(p1));
                    break;
                case 1: // Calculate V1
                    v1 = (p2 * v2) / p1;
                    inputFields[1].setText(df.format(v1));
                    break;
                case 2: // Calculate P2
                    p2 = (p1 * v1) / v2;
                    inputFields[2].setText(df.format(p2));
                    break;
                case 3: // Calculate V2
                    v2 = (p1 * v1) / p2;
                    inputFields[3].setText(df.format(v2));
                    break;
            }

            gasViz.updateVisualization(p1, v1, p2, v2);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == lawSelector) {
            String selected = (String) lawSelector.getSelectedItem();
            if (selected.contains("Boyle")) {
                setupBoyleFields();
            }
            // Add other gas laws setup here
        } else if (e.getSource() == calculateButton) {
            String selected = (String) lawSelector.getSelectedItem();
            if (selected.contains("Boyle")) {
                calculateBoyle();
            }
        } else if (e.getSource() == clearButton) {
            for (JTextField field : inputFields) {
                field.setText("");
            }
        } else if (e.getSource() == backButton) {
            new ChemistrySimulatorSelection();
            this.dispose();
        }
    }

    class GasVisualization extends JPanel {
        private double p1 = 1, v1 = 1, p2 = 1, v2 = 1;

        public void updateVisualization(double p1, double v1, double p2, double v2) {
            this.p1 = p1; this.v1 = v1; this.p2 = p2; this.v2 = v2;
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

            // Draw initial state
            g2d.setColor(TEXT_SECONDARY);
            g2d.setStroke(new BasicStroke(2));
            int container1Width = (int)(100 * v1);
            int container1Height = 150;
            g2d.drawRect(50, height/2 - 100, container1Width, container1Height);

            g2d.setColor(TEXT_PRIMARY);
            g2d.drawString("Initial State", 50, height/2 - 110);
            g2d.drawString("P = " + df.format(p1) + " atm", 50, height/2 + 70);
            g2d.drawString("V = " + df.format(v1) + " L", 50, height/2 + 85);

            // Draw gas particles
            g2d.setColor(ACCENT_PRIMARY);
            int particles1 = (int)(p1 * 10);
            for (int i = 0; i < particles1 && i < 50; i++) {
                int x = 55 + (i % 10) * (container1Width / 10);
                int y = height/2 - 95 + (i / 10) * 15;
                g2d.fillOval(x, y, 6, 6);
            }

            // Draw final state
            g2d.setColor(TEXT_SECONDARY);
            int container2Width = (int)(100 * v2);
            g2d.drawRect(width - 50 - container2Width, height/2 - 100, container2Width, container1Height);

            g2d.setColor(TEXT_PRIMARY);
            g2d.drawString("Final State", width - 150, height/2 - 110);
            g2d.drawString("P = " + df.format(p2) + " atm", width - 150, height/2 + 70);
            g2d.drawString("V = " + df.format(v2) + " L", width - 150, height/2 + 85);

            // Draw gas particles
            g2d.setColor(ACCENT_PRIMARY);
            int particles2 = (int)(p2 * 10);
            for (int i = 0; i < particles2 && i < 50; i++) {
                int x = width - 45 - container2Width + (i % 10) * (container2Width / 10);
                int y = height/2 - 95 + (i / 10) * 15;
                g2d.fillOval(x, y, 6, 6);
            }

            // Draw arrow
            g2d.setColor(TEXT_PRIMARY);
            g2d.setStroke(new BasicStroke(3));
            int arrowStart = 50 + container1Width + 20;
            int arrowEnd = width - 50 - container2Width - 20;
            g2d.drawLine(arrowStart, height/2, arrowEnd, height/2);
            g2d.drawLine(arrowEnd - 10, height/2 - 5, arrowEnd, height/2);
            g2d.drawLine(arrowEnd - 10, height/2 + 5, arrowEnd, height/2);
        }
    }
}

