package ChemVa;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;

public class AcidBaseTitrationSimulator extends JFrame implements ActionListener {

    private static final Color BACKGROUND_PRIMARY = new Color(15, 23, 42);
    private static final Color BACKGROUND_SECONDARY = new Color(30, 41, 59);
    private static final Color ACCENT_PRIMARY = new Color(34, 197, 94);
    private static final Color ACCENT_SECONDARY = new Color(16, 185, 129);
    private static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    private static final Color TEXT_SECONDARY = new Color(203, 213, 225);
    private static final Color BUTTON_HOVER = new Color(22, 163, 74);
    private static final Color BORDER_COLOR = new Color(71, 85, 105);

    private JPanel controlPanel, visualPanel, graphPanel;
    private JButton addTitrantButton, resetButton, backButton;
    private JSlider volumeSlider;
    private JLabel pHLabel, volumeLabel, equivalenceLabel;
    private JTextField acidConcField, baseConcField, acidVolumeField;
    private TitrationCanvas titrationCanvas;
    private GraphCanvas graphCanvas;

    private double acidConcentration = 0.1; // M
    private double baseConcentration = 0.1; // M
    private double acidVolume = 50.0; // mL
    private double titrantAdded = 0.0; // mL
    private double currentPH = 1.0;
    private List<Point2D.Double> titrationCurve;

    public AcidBaseTitrationSimulator() {
        titrationCurve = new ArrayList<>();
        initializeFrame();
        createComponents();
        setupLayout();
        calculateInitialPH();
        setVisible(true);
    }

    private void initializeFrame() {
        setTitle("Acid-Base Titration Simulator");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setResizable(true);
        getContentPane().setBackground(BACKGROUND_PRIMARY);
    }

    private void createComponents() {
        createControlPanel();
        createVisualPanel();
        createGraphPanel();
    }

    private void createControlPanel() {
        controlPanel = new JPanel();
        controlPanel.setLayout(new GridBagLayout());
        controlPanel.setBackground(BACKGROUND_SECONDARY);
        controlPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Title
        JLabel titleLabel = new JLabel("Titration Parameters");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_PRIMARY);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        controlPanel.add(titleLabel, gbc);

        // Acid concentration
        gbc.gridwidth = 1; gbc.gridy++;
        JLabel acidLabel = new JLabel("Acid Concentration (M):");
        acidLabel.setForeground(TEXT_SECONDARY);
        acidLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        controlPanel.add(acidLabel, gbc);

        gbc.gridx = 1;
        acidConcField = createStyledTextField("0.1");
        controlPanel.add(acidConcField, gbc);

        // Base concentration
        gbc.gridx = 0; gbc.gridy++;
        JLabel baseLabel = new JLabel("Base Concentration (M):");
        baseLabel.setForeground(TEXT_SECONDARY);
        baseLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        controlPanel.add(baseLabel, gbc);

        gbc.gridx = 1;
        baseConcField = createStyledTextField("0.1");
        controlPanel.add(baseConcField, gbc);

        // Acid volume
        gbc.gridx = 0; gbc.gridy++;
        JLabel volumeAcidLabel = new JLabel("Acid Volume (mL):");
        volumeAcidLabel.setForeground(TEXT_SECONDARY);
        volumeAcidLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        controlPanel.add(volumeAcidLabel, gbc);

        gbc.gridx = 1;
        acidVolumeField = createStyledTextField("50.0");
        controlPanel.add(acidVolumeField, gbc);

        // Volume slider
        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2;
        JLabel sliderLabel = new JLabel("Add Titrant (mL):");
        sliderLabel.setForeground(TEXT_SECONDARY);
        sliderLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        controlPanel.add(sliderLabel, gbc);

        gbc.gridy++;
        volumeSlider = new JSlider(0, 100, 0);
        volumeSlider.setBackground(BACKGROUND_SECONDARY);
        volumeSlider.setForeground(TEXT_SECONDARY);
        volumeSlider.addChangeListener(e -> updateTitration());
        controlPanel.add(volumeSlider, gbc);

        // Current values display
        gbc.gridy++;
        volumeLabel = new JLabel("Volume Added: 0.0 mL");
        volumeLabel.setForeground(ACCENT_PRIMARY);
        volumeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        controlPanel.add(volumeLabel, gbc);

        gbc.gridy++;
        pHLabel = new JLabel("Current pH: 1.00");
        pHLabel.setForeground(ACCENT_PRIMARY);
        pHLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        controlPanel.add(pHLabel, gbc);

        gbc.gridy++;
        equivalenceLabel = new JLabel("Equivalence Point: Not Reached");
        equivalenceLabel.setForeground(TEXT_SECONDARY);
        equivalenceLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        controlPanel.add(equivalenceLabel, gbc);

        // Buttons
        gbc.gridy++; gbc.gridwidth = 1;
        resetButton = createStyledButton("Reset");
        resetButton.addActionListener(this);
        controlPanel.add(resetButton, gbc);

        gbc.gridx = 1;
        backButton = createStyledButton("Back");
        backButton.addActionListener(this);
        controlPanel.add(backButton, gbc);
    }

    private void createVisualPanel() {
        visualPanel = new JPanel(new BorderLayout());
        visualPanel.setBackground(BACKGROUND_PRIMARY);
        visualPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel visualTitle = new JLabel("Titration Setup", SwingConstants.CENTER);
        visualTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        visualTitle.setForeground(TEXT_PRIMARY);
        visualTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        titrationCanvas = new TitrationCanvas();

        visualPanel.add(visualTitle, BorderLayout.NORTH);
        visualPanel.add(titrationCanvas, BorderLayout.CENTER);
    }

    private void createGraphPanel() {
        graphPanel = new JPanel(new BorderLayout());
        graphPanel.setBackground(BACKGROUND_PRIMARY);
        graphPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel graphTitle = new JLabel("Titration Curve", SwingConstants.CENTER);
        graphTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        graphTitle.setForeground(TEXT_PRIMARY);
        graphTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        graphCanvas = new GraphCanvas();

        graphPanel.add(graphTitle, BorderLayout.NORTH);
        graphPanel.add(graphCanvas, BorderLayout.CENTER);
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

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(BUTTON_HOVER);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(BACKGROUND_SECONDARY);
            }
        });

        return button;
    }

    private void setupLayout() {
        setLayout(new BorderLayout(10, 10));

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(controlPanel, BorderLayout.NORTH);
        leftPanel.add(visualPanel, BorderLayout.CENTER);

        add(leftPanel, BorderLayout.WEST);
        add(graphPanel, BorderLayout.CENTER);
    }

    private void calculateInitialPH() {
        try {
            acidConcentration = Double.parseDouble(acidConcField.getText());
            currentPH = -Math.log10(acidConcentration);
            updateDisplay();
        } catch (NumberFormatException e) {
            currentPH = 1.0;
        }
    }

    private void updateTitration() {
        titrantAdded = volumeSlider.getValue();

        try {
            acidConcentration = Double.parseDouble(acidConcField.getText());
            baseConcentration = Double.parseDouble(baseConcField.getText());
            acidVolume = Double.parseDouble(acidVolumeField.getText());

            // Calculate pH using Henderson-Hasselbalch and neutralization
            double molesAcid = acidConcentration * acidVolume / 1000.0;
            double molesBase = baseConcentration * titrantAdded / 1000.0;
            double totalVolume = acidVolume + titrantAdded;

            if (molesBase < molesAcid) {
                // Before equivalence point
                double excessAcid = (molesAcid - molesBase) / (totalVolume / 1000.0);
                currentPH = -Math.log10(excessAcid);
            } else if (molesBase > molesAcid) {
                // After equivalence point
                double excessBase = (molesBase - molesAcid) / (totalVolume / 1000.0);
                double pOH = -Math.log10(excessBase);
                currentPH = 14.0 - pOH;
            } else {
                // At equivalence point
                currentPH = 7.0;
            }

            // Add point to curve
            titrationCurve.add(new Point2D.Double(titrantAdded, currentPH));

            updateDisplay();

        } catch (NumberFormatException e) {
            currentPH = 7.0;
        }
    }

    private void updateDisplay() {
        volumeLabel.setText(String.format("Volume Added: %.1f mL", titrantAdded));
        pHLabel.setText(String.format("Current pH: %.2f", currentPH));

        // Check for equivalence point
        try {
            double molesAcid = acidConcentration * acidVolume / 1000.0;
            double molesBase = baseConcentration * titrantAdded / 1000.0;
            double equivalenceVolume = (molesAcid * 1000.0) / baseConcentration;

            if (Math.abs(titrantAdded - equivalenceVolume) < 0.5) {
                equivalenceLabel.setText("Equivalence Point: REACHED!");
                equivalenceLabel.setForeground(ACCENT_PRIMARY);
            } else {
                equivalenceLabel.setText(String.format("Equivalence Point: %.1f mL", equivalenceVolume));
                equivalenceLabel.setForeground(TEXT_SECONDARY);
            }
        } catch (Exception e) {
            equivalenceLabel.setText("Equivalence Point: Not Calculated");
        }

        titrationCanvas.repaint();
        graphCanvas.repaint();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == resetButton) {
            volumeSlider.setValue(0);
            titrantAdded = 0.0;
            titrationCurve.clear();
            calculateInitialPH();
        } else if (e.getSource() == backButton) {
            new ChemistrySimulatorSelection();
            this.dispose();
        }
    }

    // Custom canvas for titration setup visualization
    class TitrationCanvas extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            setBackground(BACKGROUND_PRIMARY);

            int width = getWidth();
            int height = getHeight();

            // Draw burette
            g2d.setColor(TEXT_SECONDARY);
            g2d.setStroke(new BasicStroke(3));
            g2d.drawRect(width/2 - 15, 50, 30, 200);

            // Draw titrant level
            double fillLevel = (100 - titrantAdded) / 100.0 * 200;
            g2d.setColor(ACCENT_SECONDARY);
            g2d.fillRect(width/2 - 13, (int)(50 + fillLevel), 26, (int)(200 - fillLevel));

            // Draw flask
            g2d.setColor(TEXT_SECONDARY);
            g2d.setStroke(new BasicStroke(2));
            Ellipse2D flask = new Ellipse2D.Double(width/2 - 60, height - 150, 120, 80);
            g2d.draw(flask);

            // Draw solution color based on pH
            Color solutionColor;
            if (currentPH < 4) {
                solutionColor = new Color(255, 100, 100, 150); // Red (acidic)
            } else if (currentPH > 10) {
                solutionColor = new Color(100, 100, 255, 150); // Blue (basic)
            } else {
                solutionColor = new Color(200, 200, 100, 150); // Yellow (neutral)
            }
            g2d.setColor(solutionColor);
            g2d.fill(flask);

            // Draw drop
            if (titrantAdded > 0) {
                g2d.setColor(ACCENT_PRIMARY);
                g2d.fillOval(width/2 - 3, 250, 6, 8);
            }

            // Labels
            g2d.setColor(TEXT_PRIMARY);
            g2d.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2d.drawString("Burette", width/2 - 20, 40);
            g2d.drawString("Sample Flask", width/2 - 35, height - 50);
        }
    }

    // Custom canvas for titration curve
    class GraphCanvas extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            setBackground(BACKGROUND_PRIMARY);

            int width = getWidth();
            int height = getHeight();
            int margin = 50;

            // Draw axes
            g2d.setColor(TEXT_SECONDARY);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawLine(margin, height - margin, width - margin, height - margin); // X-axis
            g2d.drawLine(margin, margin, margin, height - margin); // Y-axis

            // Draw grid
            g2d.setStroke(new BasicStroke(1));
            g2d.setColor(BORDER_COLOR);
            for (int i = 1; i <= 10; i++) {
                int x = margin + (width - 2 * margin) * i / 10;
                int y = margin + (height - 2 * margin) * i / 14;
                g2d.drawLine(x, margin, x, height - margin);
                g2d.drawLine(margin, y, width - margin, y);
            }

            // Draw labels
            g2d.setColor(TEXT_PRIMARY);
            g2d.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2d.drawString("Volume (mL)", width/2 - 30, height - 10);

            // Rotate for Y-axis label
            AffineTransform orig = g2d.getTransform();
            g2d.rotate(-Math.PI/2);
            g2d.drawString("pH", -height/2 - 10, 20);
            g2d.setTransform(orig);

            // Draw curve
            if (titrationCurve.size() > 1) {
                g2d.setColor(ACCENT_PRIMARY);
                g2d.setStroke(new BasicStroke(3));

                for (int i = 1; i < titrationCurve.size(); i++) {
                    Point2D.Double p1 = titrationCurve.get(i-1);
                    Point2D.Double p2 = titrationCurve.get(i);

                    int x1 = margin + (int)((width - 2 * margin) * p1.x / 100);
                    int y1 = height - margin - (int)((height - 2 * margin) * p1.y / 14);
                    int x2 = margin + (int)((width - 2 * margin) * p2.x / 100);
                    int y2 = height - margin - (int)((height - 2 * margin) * p2.y / 14);

                    g2d.drawLine(x1, y1, x2, y2);
                }
            }
        }
    }
}
