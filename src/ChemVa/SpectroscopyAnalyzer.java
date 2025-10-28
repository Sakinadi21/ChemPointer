package ChemVa;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Random;

public class SpectroscopyAnalyzer extends JFrame {
    // Professional color scheme
    private static final Color BACKGROUND_COLOR = new Color(15, 23, 42);
    private static final Color PANEL_COLOR = new Color(30, 41, 59);
    private static final Color ACCENT_COLOR = new Color(14, 165, 233);
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final Color BUTTON_COLOR = new Color(51, 65, 85);
    private static final Color BUTTON_HOVER = new Color(71, 85, 105);

    private JComboBox<String> spectroscopyTypeBox, compoundBox;
    private JTextArea analysisArea;
    private SpectrumPanel spectrumPanel;
    private JSlider frequencySlider;
    private Random random = new Random();

    public SpectroscopyAnalyzer() {
        setTitle("Spectroscopy Analyzer - Professional Chemistry Suite");
        setSize(1200, 800);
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

        JLabel titleLabel = new JLabel("Spectroscopy Analyzer");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_COLOR);

        JLabel subtitleLabel = new JLabel("Analyze IR, NMR, and UV-Vis spectra for molecular identification");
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

        // Left panel - controls and analysis
        JPanel leftPanel = createControlPanel();
        panel.add(leftPanel, BorderLayout.WEST);

        // Right panel - spectrum display
        spectrumPanel = new SpectrumPanel();
        spectrumPanel.setPreferredSize(new Dimension(700, 500));
        spectrumPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BUTTON_COLOR, 2),
                "Spectrum Display",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 16),
                TEXT_COLOR
        ));
        panel.add(spectrumPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BACKGROUND_COLOR);
        panel.setPreferredSize(new Dimension(400, 600));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Spectroscopy type selection
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createStyledLabel("Spectroscopy Type:"), gbc);

        gbc.gridy = 1;
        String[] spectroscopyTypes = {"IR (Infrared)", "¹H NMR", "¹³C NMR", "UV-Vis", "Mass Spectrometry"};
        spectroscopyTypeBox = new JComboBox<>(spectroscopyTypes);
        styleComboBox(spectroscopyTypeBox);
        spectroscopyTypeBox.addActionListener(e -> updateCompoundOptions());
        panel.add(spectroscopyTypeBox, gbc);

        // Compound selection
        gbc.gridy = 2;
        panel.add(createStyledLabel("Sample Compound:"), gbc);

        gbc.gridy = 3;
        compoundBox = new JComboBox<>();
        styleComboBox(compoundBox);
        compoundBox.addActionListener(e -> analyzeSpectrum());
        panel.add(compoundBox, gbc);

        // Frequency/wavelength control
        gbc.gridy = 4;
        panel.add(createStyledLabel("Frequency Range:"), gbc);

        gbc.gridy = 5;
        frequencySlider = new JSlider(0, 100, 50);
        frequencySlider.setBackground(BACKGROUND_COLOR);
        frequencySlider.setForeground(TEXT_COLOR);
        frequencySlider.addChangeListener(e -> spectrumPanel.repaint());
        panel.add(frequencySlider, gbc);

        // Analyze button
        gbc.gridy = 6;
        JButton analyzeBtn = createStyledButton("Analyze Spectrum");
        analyzeBtn.addActionListener(e -> analyzeSpectrum());
        panel.add(analyzeBtn, gbc);

        // Analysis results
        gbc.gridy = 7; gbc.fill = GridBagConstraints.BOTH; gbc.weighty = 1.0;
        JPanel analysisPanel = new JPanel(new BorderLayout());
        analysisPanel.setBackground(BACKGROUND_COLOR);
        analysisPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BUTTON_COLOR, 2),
                "Spectral Analysis",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 14),
                TEXT_COLOR
        ));

        analysisArea = new JTextArea(20, 30);
        analysisArea.setBackground(PANEL_COLOR);
        analysisArea.setForeground(TEXT_COLOR);
        analysisArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        analysisArea.setEditable(false);
        analysisArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane analysisScroll = new JScrollPane(analysisArea);
        analysisScroll.setBackground(PANEL_COLOR);
        analysisPanel.add(analysisScroll, BorderLayout.CENTER);
        panel.add(analysisPanel, gbc);

        // Initialize
        updateCompoundOptions();
        analyzeSpectrum();

        return panel;
    }

    private void updateCompoundOptions() {
        String spectroscopyType = (String) spectroscopyTypeBox.getSelectedItem();
        compoundBox.removeAllItems();

        // Common organic compounds for analysis
        String[] compounds = {
                "Ethanol (C₂H₅OH)",
                "Acetone (CH₃COCH₃)",
                "Benzene (C₆H₆)",
                "Acetic Acid (CH₃COOH)",
                "Methanol (CH₃OH)",
                "Toluene (C₇H₈)",
                "Cyclohexane (C₆H₁₂)",
                "Phenol (C₆H₅OH)"
        };

        for (String compound : compounds) {
            compoundBox.addItem(compound);
        }
    }

    private void analyzeSpectrum() {
        String spectroscopyType = (String) spectroscopyTypeBox.getSelectedItem();
        String compound = (String) compoundBox.getSelectedItem();

        if (spectroscopyType == null || compound == null) return;

        StringBuilder analysis = new StringBuilder();
        analysis.append("SPECTROSCOPIC ANALYSIS\n");
        analysis.append("======================\n\n");
        analysis.append("Technique: ").append(spectroscopyType).append("\n");
        analysis.append("Sample: ").append(compound).append("\n\n");

        // Generate analysis based on spectroscopy type and compound
        switch (spectroscopyType) {
            case "IR (Infrared)":
                generateIRAnalysis(analysis, compound);
                break;
            case "¹H NMR":
                generateHNMRAnalysis(analysis, compound);
                break;
            case "¹³C NMR":
                generateCNMRAnalysis(analysis, compound);
                break;
            case "UV-Vis":
                generateUVVisAnalysis(analysis, compound);
                break;
            case "Mass Spectrometry":
                generateMSAnalysis(analysis, compound);
                break;
        }

        analysisArea.setText(analysis.toString());
        spectrumPanel.setSpectrumType(spectroscopyType);
        spectrumPanel.repaint();
    }

    private void generateIRAnalysis(StringBuilder analysis, String compound) {
        analysis.append("INFRARED SPECTROSCOPY ANALYSIS\n");
        analysis.append("==============================\n\n");

        analysis.append("Key Absorption Bands:\n");
        analysis.append("---------------------\n");

        if (compound.contains("Ethanol") || compound.contains("Methanol")) {
            analysis.append("• 3200-3600 cm⁻¹: O-H stretch (broad)\n");
            analysis.append("• 2850-3000 cm⁻¹: C-H stretch\n");
            analysis.append("• 1050-1150 cm⁻¹: C-O stretch\n");
            analysis.append("• 1350-1480 cm⁻¹: C-H bend\n\n");

            analysis.append("Functional Groups Identified:\n");
            analysis.append("• Primary alcohol (-OH)\n");
            analysis.append("• Alkyl groups (C-H)\n");
        } else if (compound.contains("Acetone")) {
            analysis.append("• 1715 cm⁻¹: C=O stretch (strong)\n");
            analysis.append("• 2850-3000 cm⁻¹: C-H stretch\n");
            analysis.append("• 1350-1480 cm⁻¹: C-H bend\n");
            analysis.append("• 1100-1300 cm⁻¹: C-C stretch\n\n");

            analysis.append("Functional Groups Identified:\n");
            analysis.append("• Ketone (C=O)\n");
            analysis.append("• Methyl groups (CH₃)\n");
        } else if (compound.contains("Benzene") || compound.contains("Toluene")) {
            analysis.append("• 3000-3100 cm⁻¹: Aromatic C-H stretch\n");
            analysis.append("• 1450-1600 cm⁻¹: Aromatic C=C stretch\n");
            analysis.append("• 675-900 cm⁻¹: Aromatic C-H bend\n");
            if (compound.contains("Toluene")) {
                analysis.append("• 2850-3000 cm⁻¹: Aliphatic C-H stretch\n");
            }
            analysis.append("\nFunctional Groups Identified:\n");
            analysis.append("• Aromatic ring (benzene)\n");
            if (compound.contains("Toluene")) {
                analysis.append("• Methyl substituent\n");
            }
        } else if (compound.contains("Acetic Acid")) {
            analysis.append("• 2500-3300 cm⁻¹: O-H stretch (very broad)\n");
            analysis.append("• 1700-1725 cm⁻¹: C=O stretch\n");
            analysis.append("• 2850-3000 cm⁻¹: C-H stretch\n");
            analysis.append("• 1200-1320 cm⁻¹: C-O stretch\n\n");

            analysis.append("Functional Groups Identified:\n");
            analysis.append("• Carboxylic acid (-COOH)\n");
            analysis.append("• Methyl group (CH₃)\n");
        }

        analysis.append("\nInterpretation Guidelines:\n");
        analysis.append("• Strong, sharp peaks: C=O, C=C stretches\n");
        analysis.append("• Broad peaks: O-H, N-H stretches\n");
        analysis.append("• Fingerprint region: 600-1500 cm⁻¹\n");
        analysis.append("• Functional group region: 1500-4000 cm⁻¹\n");
    }

    private void generateHNMRAnalysis(StringBuilder analysis, String compound) {
        analysis.append("¹H NMR SPECTROSCOPY ANALYSIS\n");
        analysis.append("============================\n\n");

        analysis.append("Chemical Shifts (δ ppm):\n");
        analysis.append("------------------------\n");

        if (compound.contains("Ethanol")) {
            analysis.append("• δ 1.25: CH₃ (triplet, 3H)\n");
            analysis.append("• δ 3.70: CH₂ (quartet, 2H)\n");
            analysis.append("• δ 2.30: OH (singlet, 1H, exchangeable)\n\n");

            analysis.append("Coupling Patterns:\n");
            analysis.append("• CH₃: triplet (J = 7 Hz)\n");
            analysis.append("• CH₂: quartet (J = 7 Hz)\n");
            analysis.append("• OH: singlet (no coupling)\n");
        } else if (compound.contains("Acetone")) {
            analysis.append("• δ 2.17: CH₃ (singlet, 6H)\n\n");

            analysis.append("Coupling Patterns:\n");
            analysis.append("• CH₃: singlet (equivalent protons)\n");
            analysis.append("• No coupling due to symmetry\n");
        } else if (compound.contains("Benzene")) {
            analysis.append("• δ 7.37: Aromatic H (singlet, 6H)\n\n");

            analysis.append("Coupling Patterns:\n");
            analysis.append("• All protons equivalent\n");
            analysis.append("• Single peak due to symmetry\n");
        } else if (compound.contains("Toluene")) {
            analysis.append("• δ 2.35: CH₃ (singlet, 3H)\n");
            analysis.append("• δ 7.15-7.30: Aromatic H (multiplet, 5H)\n\n");

            analysis.append("Coupling Patterns:\n");
            analysis.append("• CH₃: singlet (no adjacent protons)\n");
            analysis.append("• Aromatic: complex multiplet\n");
        }

        analysis.append("\nIntegration Ratios:\n");
        analysis.append("• Peak areas proportional to H count\n");
        analysis.append("• Use for structural confirmation\n\n");

        analysis.append("Chemical Shift Ranges:\n");
        analysis.append("• 0.8-1.0 ppm: CH₃ (alkyl)\n");
        analysis.append("• 1.2-1.4 ppm: CH₂ (alkyl)\n");
        analysis.append("• 2.0-2.5 ppm: CH₃ (adjacent to C=O)\n");
        analysis.append("• 3.3-3.7 ppm: CH₂ (adjacent to O)\n");
        analysis.append("• 7.0-8.0 ppm: Aromatic H\n");
        analysis.append("• 10-12 ppm: COOH, CHO\n");
    }

    private void generateCNMRAnalysis(StringBuilder analysis, String compound) {
        analysis.append("¹³C NMR SPECTROSCOPY ANALYSIS\n");
        analysis.append("=============================\n\n");

        analysis.append("Carbon Chemical Shifts (δ ppm):\n");
        analysis.append("-------------------------------\n");

        if (compound.contains("Ethanol")) {
            analysis.append("• δ 18.7: CH₃\n");
            analysis.append("• δ 58.4: CH₂\n\n");
        } else if (compound.contains("Acetone")) {
            analysis.append("• δ 29.1: CH₃ (2C)\n");
            analysis.append("• δ 206.7: C=O\n\n");
        } else if (compound.contains("Benzene")) {
            analysis.append("• δ 128.4: Aromatic C (6C)\n\n");
        } else if (compound.contains("Toluene")) {
            analysis.append("• δ 21.4: CH₃\n");
            analysis.append("• δ 125.2: Aromatic C (meta)\n");
            analysis.append("• δ 128.3: Aromatic C (ortho)\n");
            analysis.append("• δ 129.2: Aromatic C (para)\n");
            analysis.append("• δ 137.8: Aromatic C (ipso)\n\n");
        }

        analysis.append("Carbon Environment Analysis:\n");
        analysis.append("• Primary C (CH₃): 10-30 ppm\n");
        analysis.append("• Secondary C (CH₂): 20-50 ppm\n");
        analysis.append("• Tertiary C (CH): 30-80 ppm\n");
        analysis.append("• Aromatic C: 120-140 ppm\n");
        analysis.append("• Carbonyl C (C=O): 160-220 ppm\n\n");

        analysis.append("DEPT Information:\n");
        analysis.append("• DEPT-135: CH₃ up, CH₂ down, CH up\n");
        analysis.append("• DEPT-90: Only CH carbons\n");
        analysis.append("• Quaternary carbons: absent in DEPT\n");
    }

    private void generateUVVisAnalysis(StringBuilder analysis, String compound) {
        analysis.append("UV-VISIBLE SPECTROSCOPY ANALYSIS\n");
        analysis.append("================================\n\n");

        analysis.append("Electronic Transitions:\n");
        analysis.append("----------------------\n");

        if (compound.contains("Benzene") || compound.contains("Toluene")) {
            analysis.append("• λmax ≈ 254 nm: π → π* transition\n");
            analysis.append("• λmax ≈ 204 nm: π → π* transition\n");
            analysis.append("• Fine structure due to vibronic coupling\n\n");

            analysis.append("Chromophore: Benzene ring\n");
            analysis.append("• Extended π-conjugation\n");
            analysis.append("• Aromatic character\n");
        } else if (compound.contains("Acetone")) {
            analysis.append("• λmax ≈ 280 nm: n → π* transition\n");
            analysis.append("• λmax ≈ 190 nm: π → π* transition\n");
            analysis.append("• Weak n → π* absorption\n\n");

            analysis.append("Chromophore: Carbonyl group (C=O)\n");
            analysis.append("• Non-bonding electrons on oxygen\n");
        } else if (compound.contains("Ethanol") || compound.contains("Methanol")) {
            analysis.append("• No significant UV absorption above 200 nm\n");
            analysis.append("• Saturated aliphatic compound\n");
            analysis.append("• Only σ → σ* transitions (high energy)\n\n");

            analysis.append("No chromophore present\n");
            analysis.append("• Only C-H, C-C, C-O bonds\n");
        }

        analysis.append("\nUV-Vis Principles:\n");
        analysis.append("• π → π*: conjugated systems\n");
        analysis.append("• n → π*: carbonyl, nitro groups\n");
        analysis.append("• Longer conjugation → longer λmax\n");
        analysis.append("• Auxochromes shift absorption\n");
    }

    private void generateMSAnalysis(StringBuilder analysis, String compound) {
        analysis.append("MASS SPECTROMETRY ANALYSIS\n");
        analysis.append("==========================\n\n");

        analysis.append("Molecular Ion and Fragmentation:\n");
        analysis.append("-------------------------------\n");

        if (compound.contains("Ethanol")) {
            analysis.append("• M⁺• = 46 (molecular ion)\n");
            analysis.append("• m/z 31: [CH₂OH]⁺ (base peak)\n");
            analysis.append("• m/z 29: [CHO]⁺\n");
            analysis.append("• m/z 15: [CH₃]⁺\n\n");

            analysis.append("Fragmentation Pattern:\n");
            analysis.append("• Loss of CH₃ (15): α-cleavage\n");
            analysis.append("• Formation of oxonium ion\n");
        } else if (compound.contains("Acetone")) {
            analysis.append("• M⁺• = 58 (molecular ion)\n");
            analysis.append("• m/z 43: [CH₃CO]⁺ (base peak)\n");
            analysis.append("• m/z 15: [CH₃]⁺\n\n");

            analysis.append("Fragmentation Pattern:\n");
            analysis.append("• Loss of CH₃ (15): α-cleavage\n");
            analysis.append("• Acylium ion formation\n");
        } else if (compound.contains("Benzene")) {
            analysis.append("• M⁺• = 78 (molecular ion, base peak)\n");
            analysis.append("• Very stable molecular ion\n");
            analysis.append("• Minimal fragmentation\n\n");

            analysis.append("Fragmentation Pattern:\n");
            analysis.append("• Aromatic stability\n");
            analysis.append("• Resonance stabilization\n");
        }

        analysis.append("\nMS Interpretation Rules:\n");
        analysis.append("• Molecular ion gives molecular weight\n");
        analysis.append("• Base peak = most abundant fragment\n");
        analysis.append("• α-cleavage common in alcohols, ketones\n");
        analysis.append("• Aromatic compounds show stable M⁺•\n");
    }

    private class SpectrumPanel extends JPanel {
        private String spectrumType = "IR (Infrared)";

        public SpectrumPanel() {
            setBackground(PANEL_COLOR);
        }

        public void setSpectrumType(String type) {
            this.spectrumType = type;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int marginX = 50;
            int marginY = 50;

            if (width <= marginX * 2 || height <= marginY * 2) return;

            // Draw axes
            g2d.setColor(TEXT_COLOR);
            g2d.setStroke(new BasicStroke(2));

            // Y-axis
            g2d.drawLine(marginX, marginY, marginX, height - marginY);
            // X-axis
            g2d.drawLine(marginX, height - marginY, width - marginX, height - marginY);

            // Draw spectrum based on type
            g2d.setColor(ACCENT_COLOR);
            g2d.setStroke(new BasicStroke(2));

            int spectrumWidth = width - 2 * marginX;
            int spectrumHeight = height - 2 * marginY;

            if (spectrumType.contains("IR")) {
                drawIRSpectrum(g2d, marginX, marginY, spectrumWidth, spectrumHeight);

                // Labels
                g2d.setColor(TEXT_COLOR);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g2d.drawString("Wavenumber (cm⁻¹)", width/2 - 50, height - 10);

                // Rotate for Y-axis label
                Graphics2D g2dRotated = (Graphics2D) g2d.create();
                g2dRotated.rotate(-Math.PI/2, 20, height/2);
                g2dRotated.drawString("Transmittance (%)", 20, height/2);
                g2dRotated.dispose();

            } else if (spectrumType.contains("NMR")) {
                drawNMRSpectrum(g2d, marginX, marginY, spectrumWidth, spectrumHeight);

                g2d.setColor(TEXT_COLOR);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g2d.drawString("Chemical Shift (δ ppm)", width/2 - 50, height - 10);

                Graphics2D g2dRotated = (Graphics2D) g2d.create();
                g2dRotated.rotate(-Math.PI/2, 20, height/2);
                g2dRotated.drawString("Intensity", 20, height/2);
                g2dRotated.dispose();

            } else if (spectrumType.contains("UV")) {
                drawUVSpectrum(g2d, marginX, marginY, spectrumWidth, spectrumHeight);

                g2d.setColor(TEXT_COLOR);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g2d.drawString("Wavelength (nm)", width/2 - 50, height - 10);

                Graphics2D g2dRotated = (Graphics2D) g2d.create();
                g2dRotated.rotate(-Math.PI/2, 20, height/2);
                g2dRotated.drawString("Absorbance", 20, height/2);
                g2dRotated.dispose();
            }
        }

        private void drawIRSpectrum(Graphics2D g2d, int marginX, int marginY, int width, int height) {
            // Simulate IR spectrum with characteristic peaks
            int baselineY = marginY + height - 50;

            // Draw baseline
            g2d.drawLine(marginX, baselineY, marginX + width, baselineY);

            // Simulate peaks at characteristic frequencies
            int[] peakPositions = {width/6, width/3, width/2, 2*width/3, 5*width/6};
            int[] peakHeights = {80, 120, 60, 100, 40};

            for (int i = 0; i < peakPositions.length; i++) {
                int x = marginX + peakPositions[i];
                int peakTop = baselineY - peakHeights[i];

                // Draw peak as inverted (absorption)
                g2d.drawLine(x - 10, baselineY, x, peakTop);
                g2d.drawLine(x, peakTop, x + 10, baselineY);
            }
        }

        private void drawNMRSpectrum(Graphics2D g2d, int marginX, int marginY, int width, int height) {
            // Simulate NMR spectrum
            int baselineY = marginY + height - 50;

            // Draw baseline
            g2d.drawLine(marginX, baselineY, marginX + width, baselineY);

            // Simulate peaks
            int[] peakPositions = {width/8, width/4, 3*width/4};
            int[] peakHeights = {60, 100, 80};

            for (int i = 0; i < peakPositions.length; i++) {
                int x = marginX + peakPositions[i];
                int peakTop = baselineY - peakHeights[i];

                // Draw peak
                g2d.drawLine(x - 5, baselineY, x, peakTop);
                g2d.drawLine(x, peakTop, x + 5, baselineY);
            }
        }

        private void drawUVSpectrum(Graphics2D g2d, int marginX, int marginY, int width, int height) {
            // Simulate UV-Vis spectrum
            int baselineY = marginY + height - 50;

            // Draw baseline
            g2d.drawLine(marginX, baselineY, marginX + width, baselineY);

            // Draw broad absorption band
            int centerX = marginX + width/2;
            int bandWidth = width/4;

            for (int i = -bandWidth/2; i <= bandWidth/2; i++) {
                int x = centerX + i;
                double gaussian = Math.exp(-(i*i)/(2.0*Math.pow(bandWidth/6, 2)));
                int y = (int)(baselineY - 80 * gaussian);
                g2d.drawLine(x, baselineY, x, y);
            }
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
