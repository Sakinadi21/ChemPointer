package ChemVa;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;

public class OrganicReactionsSimulator extends JFrame {
    // Professional color scheme
    private static final Color BACKGROUND_COLOR = new Color(15, 23, 42);
    private static final Color PANEL_COLOR = new Color(30, 41, 59);
    private static final Color ACCENT_COLOR = new Color(14, 165, 233);
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final Color BUTTON_COLOR = new Color(51, 65, 85);
    private static final Color BUTTON_HOVER = new Color(71, 85, 105);

    private JComboBox<String> reactionTypeBox, substrateBox;
    private JTextArea mechanismArea, productArea;
    private JPanel reactionDiagramPanel;
    private Map<String, String[]> reactionData;

    public OrganicReactionsSimulator() {
        setTitle("Organic Reactions Simulator - Professional Chemistry Suite");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);
        setLayout(new BorderLayout(20, 20));

        initializeReactionData();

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

    private void initializeReactionData() {
        reactionData = new HashMap<>();
        reactionData.put("SN1 Substitution", new String[]{
                "Tertiary alkyl halide", "Secondary alkyl halide", "Benzylic halide"
        });
        reactionData.put("SN2 Substitution", new String[]{
                "Primary alkyl halide", "Methyl halide", "Secondary alkyl halide"
        });
        reactionData.put("E1 Elimination", new String[]{
                "Tertiary alkyl halide", "Secondary alkyl halide"
        });
        reactionData.put("E2 Elimination", new String[]{
                "Primary alkyl halide", "Secondary alkyl halide", "Tertiary alkyl halide"
        });
        reactionData.put("Electrophilic Addition", new String[]{
                "Alkene", "Alkyne", "Conjugated diene"
        });
        reactionData.put("Electrophilic Aromatic Substitution", new String[]{
                "Benzene", "Toluene", "Aniline", "Phenol"
        });
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("Organic Reactions Simulator");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_COLOR);

        JLabel subtitleLabel = new JLabel("Explore organic reaction mechanisms and predict products");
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

        // Left panel - controls and mechanism
        JPanel leftPanel = createControlPanel();
        panel.add(leftPanel, BorderLayout.WEST);

        // Right panel - reaction diagram
        JPanel rightPanel = createReactionDiagramPanel();
        panel.add(rightPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BACKGROUND_COLOR);
        panel.setPreferredSize(new Dimension(500, 600));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Reaction type selection
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createStyledLabel("Reaction Type:"), gbc);

        gbc.gridx = 1;
        reactionTypeBox = new JComboBox<>(reactionData.keySet().toArray(new String[0]));
        styleComboBox(reactionTypeBox);
        reactionTypeBox.addActionListener(e -> updateSubstrateOptions());
        panel.add(reactionTypeBox, gbc);

        // Substrate selection
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createStyledLabel("Substrate:"), gbc);

        gbc.gridx = 1;
        substrateBox = new JComboBox<>();
        styleComboBox(substrateBox);
        panel.add(substrateBox, gbc);

        // Simulate button
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        JButton simulateBtn = createStyledButton("Simulate Reaction");
        simulateBtn.addActionListener(e -> simulateReaction());
        panel.add(simulateBtn, gbc);

        // Mechanism display
        gbc.gridy = 3; gbc.fill = GridBagConstraints.BOTH; gbc.weighty = 0.5;
        JPanel mechanismPanel = new JPanel(new BorderLayout());
        mechanismPanel.setBackground(BACKGROUND_COLOR);
        mechanismPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BUTTON_COLOR, 2),
                "Reaction Mechanism",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 14),
                TEXT_COLOR
        ));

        mechanismArea = new JTextArea(10, 30);
        mechanismArea.setBackground(PANEL_COLOR);
        mechanismArea.setForeground(TEXT_COLOR);
        mechanismArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        mechanismArea.setEditable(false);
        mechanismArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane mechanismScroll = new JScrollPane(mechanismArea);
        mechanismScroll.setBackground(PANEL_COLOR);
        mechanismPanel.add(mechanismScroll, BorderLayout.CENTER);
        panel.add(mechanismPanel, gbc);

        // Product prediction
        gbc.gridy = 4; gbc.weighty = 0.3;
        JPanel productPanel = new JPanel(new BorderLayout());
        productPanel.setBackground(BACKGROUND_COLOR);
        productPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BUTTON_COLOR, 2),
                "Product Prediction",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 14),
                TEXT_COLOR
        ));

        productArea = new JTextArea(6, 30);
        productArea.setBackground(PANEL_COLOR);
        productArea.setForeground(TEXT_COLOR);
        productArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        productArea.setEditable(false);
        productArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane productScroll = new JScrollPane(productArea);
        productScroll.setBackground(PANEL_COLOR);
        productPanel.add(productScroll, BorderLayout.CENTER);
        panel.add(productPanel, gbc);

        // Initialize with first reaction type
        updateSubstrateOptions();

        return panel;
    }

    private JPanel createReactionDiagramPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL_COLOR);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BUTTON_COLOR, 2),
                "Reaction Energy Diagram",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 16),
                TEXT_COLOR
        ));

        reactionDiagramPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawReactionDiagram(g);
            }
        };
        reactionDiagramPanel.setBackground(PANEL_COLOR);

        panel.add(reactionDiagramPanel, BorderLayout.CENTER);

        return panel;
    }

    private void updateSubstrateOptions() {
        String selectedReaction = (String) reactionTypeBox.getSelectedItem();
        substrateBox.removeAllItems();

        if (selectedReaction != null && reactionData.containsKey(selectedReaction)) {
            for (String substrate : reactionData.get(selectedReaction)) {
                substrateBox.addItem(substrate);
            }
        }
    }

    private void simulateReaction() {
        String reactionType = (String) reactionTypeBox.getSelectedItem();
        String substrate = (String) substrateBox.getSelectedItem();

        if (reactionType == null || substrate == null) return;

        // Generate mechanism based on reaction type
        String mechanism = generateMechanism(reactionType, substrate);
        mechanismArea.setText(mechanism);

        // Generate product prediction
        String products = predictProducts(reactionType, substrate);
        productArea.setText(products);

        // Repaint reaction diagram
        reactionDiagramPanel.repaint();
    }

    private String generateMechanism(String reactionType, String substrate) {
        StringBuilder mechanism = new StringBuilder();
        mechanism.append("REACTION MECHANISM: ").append(reactionType).append("\n");
        mechanism.append("SUBSTRATE: ").append(substrate).append("\n");
        mechanism.append("=" .repeat(50)).append("\n\n");

        switch (reactionType) {
            case "SN1 Substitution":
                mechanism.append("Step 1: Ionization (Rate-determining step)\n");
                mechanism.append("R-X → R⁺ + X⁻\n");
                mechanism.append("• Carbocation formation\n");
                mechanism.append("• Heterolytic bond cleavage\n\n");

                mechanism.append("Step 2: Nucleophilic Attack\n");
                mechanism.append("R⁺ + Nu⁻ → R-Nu\n");
                mechanism.append("• Fast step\n");
                mechanism.append("• Racemization possible\n\n");

                mechanism.append("Characteristics:\n");
                mechanism.append("• First-order kinetics\n");
                mechanism.append("• Carbocation intermediate\n");
                mechanism.append("• Favored by polar protic solvents\n");
                break;

            case "SN2 Substitution":
                mechanism.append("Single Step: Concerted Mechanism\n");
                mechanism.append("Nu⁻ + R-X → Nu-R + X⁻\n");
                mechanism.append("• Backside attack\n");
                mechanism.append("• Transition state formation\n");
                mechanism.append("• Inversion of configuration\n\n");

                mechanism.append("Characteristics:\n");
                mechanism.append("• Second-order kinetics\n");
                mechanism.append("• No intermediate\n");
                mechanism.append("• Favored by polar aprotic solvents\n");
                mechanism.append("• Steric hindrance important\n");
                break;

            case "E1 Elimination":
                mechanism.append("Step 1: Ionization (Rate-determining step)\n");
                mechanism.append("R-CH₂-CH₂-X → R-CH₂-CH₂⁺ + X⁻\n");
                mechanism.append("• Carbocation formation\n\n");

                mechanism.append("Step 2: Deprotonation\n");
                mechanism.append("Base + R-CH₂-CH₂⁺ → R-CH=CH₂ + BH⁺\n");
                mechanism.append("• β-hydrogen elimination\n");
                mechanism.append("• Zaitsev's rule applies\n\n");

                mechanism.append("Characteristics:\n");
                mechanism.append("• First-order kinetics\n");
                mechanism.append("• Competes with SN1\n");
                mechanism.append("• Major product: more substituted alkene\n");
                break;

            case "E2 Elimination":
                mechanism.append("Single Step: Concerted Mechanism\n");
                mechanism.append("Base + R-CH₂-CH₂-X → R-CH=CH₂ + BH⁺ + X⁻\n");
                mechanism.append("• Anti-periplanar geometry required\n");
                mechanism.append("• Simultaneous bond breaking/forming\n\n");

                mechanism.append("Characteristics:\n");
                mechanism.append("• Second-order kinetics\n");
                mechanism.append("• Competes with SN2\n");
                mechanism.append("• Stereospecific (anti-elimination)\n");
                mechanism.append("• Strong base favors E2\n");
                break;

            case "Electrophilic Addition":
                mechanism.append("Step 1: Electrophilic Attack\n");
                mechanism.append("R-CH=CH₂ + E⁺ → R-CH⁺-CH₂-E\n");
                mechanism.append("• Carbocation intermediate\n");
                mechanism.append("• Markovnikov's rule\n\n");

                mechanism.append("Step 2: Nucleophilic Attack\n");
                mechanism.append("R-CH⁺-CH₂-E + Nu⁻ → R-CH(Nu)-CH₂-E\n");
                mechanism.append("• Addition to carbocation\n\n");

                mechanism.append("Characteristics:\n");
                mechanism.append("• Regioselective (Markovnikov)\n");
                mechanism.append("• Carbocation rearrangements possible\n");
                break;

            case "Electrophilic Aromatic Substitution":
                mechanism.append("Step 1: Electrophilic Attack\n");
                mechanism.append("Ar-H + E⁺ → Ar-H-E⁺ (σ-complex)\n");
                mechanism.append("• Arenium ion formation\n");
                mechanism.append("• Loss of aromaticity\n\n");

                mechanism.append("Step 2: Deprotonation\n");
                mechanism.append("Ar-H-E⁺ + Base → Ar-E + BH⁺\n");
                mechanism.append("• Aromaticity restored\n\n");

                mechanism.append("Characteristics:\n");
                mechanism.append("• Substitution pattern depends on substituents\n");
                mechanism.append("• Activating/deactivating groups\n");
                mechanism.append("• Ortho/meta/para directing effects\n");
                break;
        }

        return mechanism.toString();
    }

    private String predictProducts(String reactionType, String substrate) {
        StringBuilder products = new StringBuilder();
        products.append("PRODUCT PREDICTION\n");
        products.append("==================\n\n");

        switch (reactionType) {
            case "SN1 Substitution":
                products.append("Major Product: R-Nu (substitution)\n");
                products.append("Minor Product: Alkene (elimination)\n\n");
                products.append("Stereochemistry: Racemization\n");
                products.append("Regioselectivity: Not applicable\n");
                break;

            case "SN2 Substitution":
                products.append("Major Product: R-Nu (substitution)\n");
                products.append("Side Products: Minimal elimination\n\n");
                products.append("Stereochemistry: Inversion\n");
                products.append("Regioselectivity: Backside attack only\n");
                break;

            case "E1 Elimination":
                products.append("Major Product: More substituted alkene\n");
                products.append("Minor Product: Less substituted alkene\n\n");
                products.append("Regioselectivity: Zaitsev's rule\n");
                products.append("Stereochemistry: E and Z isomers\n");
                break;

            case "E2 Elimination":
                products.append("Major Product: More substituted alkene\n");
                products.append("Minor Product: Less substituted alkene\n\n");
                products.append("Regioselectivity: Zaitsev's rule\n");
                products.append("Stereochemistry: Anti-elimination\n");
                break;

            case "Electrophilic Addition":
                products.append("Major Product: Markovnikov addition\n");
                products.append("Minor Product: Anti-Markovnikov (if peroxides)\n\n");
                products.append("Regioselectivity: H to less substituted C\n");
                products.append("Stereochemistry: Syn or anti addition\n");
                break;

            case "Electrophilic Aromatic Substitution":
                products.append("Product: Substituted aromatic compound\n\n");
                products.append("Regioselectivity depends on substituents:\n");
                products.append("• Activating: ortho/para directing\n");
                products.append("• Deactivating: meta directing\n");
                products.append("• Halogens: deactivating but ortho/para\n");
                break;
        }

        return products.toString();
    }

    private void drawReactionDiagram(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = reactionDiagramPanel.getWidth();
        int height = reactionDiagramPanel.getHeight();

        if (width <= 0 || height <= 0) return;

        // Draw axes
        g2d.setColor(TEXT_COLOR);
        g2d.setStroke(new BasicStroke(2));

        int marginX = 50;
        int marginY = 50;

        // Y-axis (Energy)
        g2d.drawLine(marginX, marginY, marginX, height - marginY);
        // X-axis (Reaction Progress)
        g2d.drawLine(marginX, height - marginY, width - marginX, height - marginY);

        // Labels
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2d.drawString("Energy", 10, marginY - 10);
        g2d.drawString("Reaction Progress", width/2 - 50, height - 10);

        String reactionType = (String) reactionTypeBox.getSelectedItem();
        if (reactionType == null) return;

        // Draw energy profile based on reaction type
        g2d.setColor(ACCENT_COLOR);
        g2d.setStroke(new BasicStroke(3));

        int baseLevel = height - marginY - 100;

        switch (reactionType) {
            case "SN1 Substitution":
            case "E1 Elimination":
                // Two-step mechanism
                drawTwoStepProfile(g2d, width, height, marginX, marginY, baseLevel);
                break;

            case "SN2 Substitution":
            case "E2 Elimination":
                // One-step mechanism
                drawOneStepProfile(g2d, width, height, marginX, marginY, baseLevel);
                break;

            case "Electrophilic Addition":
                // Two-step with carbocation
                drawTwoStepProfile(g2d, width, height, marginX, marginY, baseLevel);
                break;

            case "Electrophilic Aromatic Substitution":
                // Two-step with σ-complex
                drawAromaticProfile(g2d, width, height, marginX, marginY, baseLevel);
                break;
        }
    }

    private void drawOneStepProfile(Graphics2D g2d, int width, int height, int marginX, int marginY, int baseLevel) {
        int[] xPoints = {
                marginX + 50,
                marginX + 100,
                width/2,
                width - marginX - 100,
                width - marginX - 50
        };
        int[] yPoints = {
                baseLevel,
                baseLevel - 20,
                baseLevel - 120, // Transition state
                baseLevel - 80,
                baseLevel - 60   // Products
        };

        g2d.drawPolyline(xPoints, yPoints, 5);

        // Labels
        g2d.setColor(TEXT_COLOR);
        g2d.drawString("Reactants", marginX + 30, baseLevel + 20);
        g2d.drawString("TS", width/2 - 10, baseLevel - 130);
        g2d.drawString("Products", width - marginX - 80, baseLevel - 40);
    }

    private void drawTwoStepProfile(Graphics2D g2d, int width, int height, int marginX, int marginY, int baseLevel) {
        int[] xPoints = {
                marginX + 50,
                marginX + 100,
                width/3,
                width/3 + 50,
                2*width/3 - 50,
                2*width/3,
                width - marginX - 100,
                width - marginX - 50
        };
        int[] yPoints = {
                baseLevel,
                baseLevel - 20,
                baseLevel - 100, // First TS
                baseLevel - 60,  // Intermediate
                baseLevel - 60,  // Intermediate
                baseLevel - 80,  // Second TS
                baseLevel - 70,
                baseLevel - 50   // Products
        };

        g2d.drawPolyline(xPoints, yPoints, 8);

        // Labels
        g2d.setColor(TEXT_COLOR);
        g2d.drawString("Reactants", marginX + 30, baseLevel + 20);
        g2d.drawString("TS1", width/3 - 15, baseLevel - 110);
        g2d.drawString("Intermediate", width/3 + 20, baseLevel - 40);
        g2d.drawString("TS2", 2*width/3 - 15, baseLevel - 90);
        g2d.drawString("Products", width - marginX - 80, baseLevel - 30);
    }

    private void drawAromaticProfile(Graphics2D g2d, int width, int height, int marginX, int marginY, int baseLevel) {
        int[] xPoints = {
                marginX + 50,
                marginX + 100,
                width/3,
                width/3 + 50,
                2*width/3 - 50,
                2*width/3,
                width - marginX - 100,
                width - marginX - 50
        };
        int[] yPoints = {
                baseLevel,
                baseLevel - 10,
                baseLevel - 80,  // First TS
                baseLevel - 40,  // σ-complex
                baseLevel - 40,  // σ-complex
                baseLevel - 60,  // Second TS
                baseLevel - 30,
                baseLevel - 20   // Products (lower than reactants - exothermic)
        };

        g2d.drawPolyline(xPoints, yPoints, 8);

        // Labels
        g2d.setColor(TEXT_COLOR);
        g2d.drawString("Benzene", marginX + 30, baseLevel + 20);
        g2d.drawString("TS1", width/3 - 15, baseLevel - 90);
        g2d.drawString("σ-complex", width/3 + 20, baseLevel - 20);
        g2d.drawString("TS2", 2*width/3 - 15, baseLevel - 70);
        g2d.drawString("Product", width - marginX - 80, baseLevel);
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
