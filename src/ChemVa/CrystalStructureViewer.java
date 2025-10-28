package ChemVa;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.List;

public class CrystalStructureViewer extends JFrame {
    // Professional color scheme
    private static final Color BACKGROUND_COLOR = new Color(15, 23, 42);
    private static final Color PANEL_COLOR = new Color(30, 41, 59);
    private static final Color ACCENT_COLOR = new Color(14, 165, 233);
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final Color BUTTON_COLOR = new Color(51, 65, 85);
    private static final Color BUTTON_HOVER = new Color(71, 85, 105);

    private JComboBox<String> crystalSystemBox, latticeTypeBox;
    private JTextArea propertiesArea;
    private CrystalPanel crystalPanel;
    private JSlider rotationXSlider, rotationYSlider, rotationZSlider;
    private double rotX = 0, rotY = 0, rotZ = 0;

    public CrystalStructureViewer() {
        setTitle("Crystal Structure Viewer - Professional Chemistry Suite");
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

        JLabel titleLabel = new JLabel("Crystal Structure Viewer");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_COLOR);

        JLabel subtitleLabel = new JLabel("Visualize and analyze crystal lattice structures");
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

        // Left panel - controls
        JPanel leftPanel = createControlPanel();
        panel.add(leftPanel, BorderLayout.WEST);

        // Center panel - 3D viewer
        crystalPanel = new CrystalPanel();
        crystalPanel.setPreferredSize(new Dimension(600, 500));
        crystalPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BUTTON_COLOR, 2),
                "3D Crystal Structure",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 16),
                TEXT_COLOR
        ));
        panel.add(crystalPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BACKGROUND_COLOR);
        panel.setPreferredSize(new Dimension(350, 600));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Crystal system selection
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createStyledLabel("Crystal System:"), gbc);

        gbc.gridy = 1;
        String[] crystalSystems = {"Cubic", "Tetragonal", "Orthorhombic", "Hexagonal", "Trigonal", "Monoclinic", "Triclinic"};
        crystalSystemBox = new JComboBox<>(crystalSystems);
        styleComboBox(crystalSystemBox);
        crystalSystemBox.addActionListener(e -> updateLatticeTypes());
        panel.add(crystalSystemBox, gbc);

        // Lattice type selection
        gbc.gridy = 2;
        panel.add(createStyledLabel("Lattice Type:"), gbc);

        gbc.gridy = 3;
        latticeTypeBox = new JComboBox<>();
        styleComboBox(latticeTypeBox);
        latticeTypeBox.addActionListener(e -> updateCrystalView());
        panel.add(latticeTypeBox, gbc);

        // Rotation controls
        gbc.gridy = 4;
        panel.add(createStyledLabel("Rotation Controls:"), gbc);

        gbc.gridy = 5;
        JPanel rotationPanel = createRotationPanel();
        panel.add(rotationPanel, gbc);

        // View button
        gbc.gridy = 6;
        JButton viewBtn = createStyledButton("Update Crystal View");
        viewBtn.addActionListener(e -> updateCrystalView());
        panel.add(viewBtn, gbc);

        // Properties display
        gbc.gridy = 7; gbc.fill = GridBagConstraints.BOTH; gbc.weighty = 1.0;
        JPanel propertiesPanel = new JPanel(new BorderLayout());
        propertiesPanel.setBackground(BACKGROUND_COLOR);
        propertiesPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BUTTON_COLOR, 2),
                "Crystal Properties",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 14),
                TEXT_COLOR
        ));

        propertiesArea = new JTextArea(15, 25);
        propertiesArea.setBackground(PANEL_COLOR);
        propertiesArea.setForeground(TEXT_COLOR);
        propertiesArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        propertiesArea.setEditable(false);
        propertiesArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane propertiesScroll = new JScrollPane(propertiesArea);
        propertiesScroll.setBackground(PANEL_COLOR);
        propertiesPanel.add(propertiesScroll, BorderLayout.CENTER);
        panel.add(propertiesPanel, gbc);

        // Initialize
        updateLatticeTypes();
        updateCrystalView();

        return panel;
    }

    private JPanel createRotationPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.setBackground(BACKGROUND_COLOR);

        // X rotation
        panel.add(createStyledLabel("X:"));
        rotationXSlider = new JSlider(0, 360, 0);
        rotationXSlider.setBackground(BACKGROUND_COLOR);
        rotationXSlider.setForeground(TEXT_COLOR);
        rotationXSlider.addChangeListener(e -> {
            rotX = Math.toRadians(rotationXSlider.getValue());
            crystalPanel.repaint();
        });
        panel.add(rotationXSlider);

        // Y rotation
        panel.add(createStyledLabel("Y:"));
        rotationYSlider = new JSlider(0, 360, 0);
        rotationYSlider.setBackground(BACKGROUND_COLOR);
        rotationYSlider.setForeground(TEXT_COLOR);
        rotationYSlider.addChangeListener(e -> {
            rotY = Math.toRadians(rotationYSlider.getValue());
            crystalPanel.repaint();
        });
        panel.add(rotationYSlider);

        // Z rotation
        panel.add(createStyledLabel("Z:"));
        rotationZSlider = new JSlider(0, 360, 0);
        rotationZSlider.setBackground(BACKGROUND_COLOR);
        rotationZSlider.setForeground(TEXT_COLOR);
        rotationZSlider.addChangeListener(e -> {
            rotZ = Math.toRadians(rotationZSlider.getValue());
            crystalPanel.repaint();
        });
        panel.add(rotationZSlider);

        return panel;
    }

    private void updateLatticeTypes() {
        String crystalSystem = (String) crystalSystemBox.getSelectedItem();
        latticeTypeBox.removeAllItems();

        switch (crystalSystem) {
            case "Cubic":
                latticeTypeBox.addItem("Simple Cubic (P)");
                latticeTypeBox.addItem("Body-Centered Cubic (I)");
                latticeTypeBox.addItem("Face-Centered Cubic (F)");
                break;
            case "Tetragonal":
                latticeTypeBox.addItem("Simple Tetragonal (P)");
                latticeTypeBox.addItem("Body-Centered Tetragonal (I)");
                break;
            case "Orthorhombic":
                latticeTypeBox.addItem("Simple Orthorhombic (P)");
                latticeTypeBox.addItem("Body-Centered Orthorhombic (I)");
                latticeTypeBox.addItem("Face-Centered Orthorhombic (F)");
                latticeTypeBox.addItem("Base-Centered Orthorhombic (C)");
                break;
            case "Hexagonal":
                latticeTypeBox.addItem("Hexagonal (P)");
                break;
            case "Trigonal":
                latticeTypeBox.addItem("Rhombohedral (R)");
                break;
            case "Monoclinic":
                latticeTypeBox.addItem("Simple Monoclinic (P)");
                latticeTypeBox.addItem("Base-Centered Monoclinic (C)");
                break;
            case "Triclinic":
                latticeTypeBox.addItem("Triclinic (P)");
                break;
        }
    }

    private void updateCrystalView() {
        String crystalSystem = (String) crystalSystemBox.getSelectedItem();
        String latticeType = (String) latticeTypeBox.getSelectedItem();

        if (crystalSystem == null || latticeType == null) return;

        // Update properties display
        updatePropertiesDisplay(crystalSystem, latticeType);

        // Update crystal visualization
        crystalPanel.setCrystalStructure(crystalSystem, latticeType);
        crystalPanel.repaint();
    }

    private void updatePropertiesDisplay(String crystalSystem, String latticeType) {
        StringBuilder properties = new StringBuilder();
        properties.append("CRYSTAL STRUCTURE ANALYSIS\n");
        properties.append("==========================\n\n");
        properties.append("Crystal System: ").append(crystalSystem).append("\n");
        properties.append("Lattice Type: ").append(latticeType).append("\n\n");

        // Add system-specific properties
        switch (crystalSystem) {
            case "Cubic":
                properties.append("CUBIC SYSTEM PROPERTIES:\n");
                properties.append("• a = b = c\n");
                properties.append("• α = β = γ = 90°\n");
                properties.append("• Highest symmetry\n");
                properties.append("• 3 four-fold rotation axes\n\n");

                if (latticeType.contains("Simple")) {
                    properties.append("Simple Cubic (P):\n");
                    properties.append("• Coordination number: 6\n");
                    properties.append("• Packing efficiency: 52.4%\n");
                    properties.append("• Atoms per unit cell: 1\n");
                } else if (latticeType.contains("Body-Centered")) {
                    properties.append("Body-Centered Cubic (I):\n");
                    properties.append("• Coordination number: 8\n");
                    properties.append("• Packing efficiency: 68.0%\n");
                    properties.append("• Atoms per unit cell: 2\n");
                } else if (latticeType.contains("Face-Centered")) {
                    properties.append("Face-Centered Cubic (F):\n");
                    properties.append("• Coordination number: 12\n");
                    properties.append("• Packing efficiency: 74.0%\n");
                    properties.append("• Atoms per unit cell: 4\n");
                }
                break;

            case "Tetragonal":
                properties.append("TETRAGONAL SYSTEM PROPERTIES:\n");
                properties.append("• a = b ≠ c\n");
                properties.append("• α = β = γ = 90°\n");
                properties.append("• One four-fold rotation axis\n");
                properties.append("• Elongated or compressed cubic\n\n");
                break;

            case "Orthorhombic":
                properties.append("ORTHORHOMBIC SYSTEM PROPERTIES:\n");
                properties.append("• a ≠ b ≠ c\n");
                properties.append("• α = β = γ = 90°\n");
                properties.append("• Three two-fold rotation axes\n");
                properties.append("• Rectangular unit cell\n\n");
                break;

            case "Hexagonal":
                properties.append("HEXAGONAL SYSTEM PROPERTIES:\n");
                properties.append("• a = b ≠ c\n");
                properties.append("• α = β = 90°, γ = 120°\n");
                properties.append("• One six-fold rotation axis\n");
                properties.append("• Hexagonal prism unit cell\n\n");
                break;

            case "Trigonal":
                properties.append("TRIGONAL SYSTEM PROPERTIES:\n");
                properties.append("• a = b = c\n");
                properties.append("• α = β = γ ≠ 90°\n");
                properties.append("• One three-fold rotation axis\n");
                properties.append("• Rhombohedral unit cell\n\n");
                break;

            case "Monoclinic":
                properties.append("MONOCLINIC SYSTEM PROPERTIES:\n");
                properties.append("• a ≠ b ≠ c\n");
                properties.append("• α = γ = 90°, β ≠ 90°\n");
                properties.append("• One two-fold rotation axis\n");
                properties.append("• Skewed rectangular unit cell\n\n");
                break;

            case "Triclinic":
                properties.append("TRICLINIC SYSTEM PROPERTIES:\n");
                properties.append("• a ≠ b ≠ c\n");
                properties.append("• α ≠ β ≠ γ ≠ 90°\n");
                properties.append("• Lowest symmetry\n");
                properties.append("• No rotation axes\n\n");
                break;
        }

        properties.append("COMMON EXAMPLES:\n");
        properties.append("================\n");

        switch (crystalSystem) {
            case "Cubic":
                if (latticeType.contains("Simple")) {
                    properties.append("• Polonium (Po)\n");
                    properties.append("• CsCl structure type\n");
                } else if (latticeType.contains("Body-Centered")) {
                    properties.append("• Iron (α-Fe)\n");
                    properties.append("• Chromium (Cr)\n");
                    properties.append("• Tungsten (W)\n");
                } else if (latticeType.contains("Face-Centered")) {
                    properties.append("• Aluminum (Al)\n");
                    properties.append("• Copper (Cu)\n");
                    properties.append("• Gold (Au)\n");
                    properties.append("• NaCl structure type\n");
                }
                break;
            case "Hexagonal":
                properties.append("• Zinc (Zn)\n");
                properties.append("• Magnesium (Mg)\n");
                properties.append("• Graphite (C)\n");
                break;
            case "Tetragonal":
                properties.append("• Tin (β-Sn)\n");
                properties.append("• TiO₂ (rutile)\n");
                break;
        }

        propertiesArea.setText(properties.toString());
    }

    private class CrystalPanel extends JPanel {
        private String currentSystem = "Cubic";
        private String currentLattice = "Simple Cubic (P)";
        private List<Atom> atoms = new ArrayList<>();

        public CrystalPanel() {
            setBackground(PANEL_COLOR);
            setCrystalStructure("Cubic", "Simple Cubic (P)");
        }

        public void setCrystalStructure(String system, String lattice) {
            this.currentSystem = system;
            this.currentLattice = lattice;
            generateAtoms();
        }

        private void generateAtoms() {
            atoms.clear();

            // Generate atoms based on crystal structure
            if (currentSystem.equals("Cubic")) {
                if (currentLattice.contains("Simple")) {
                    // Simple cubic: atoms at corners only
                    atoms.add(new Atom(0, 0, 0, Color.CYAN));
                    atoms.add(new Atom(1, 0, 0, Color.CYAN));
                    atoms.add(new Atom(0, 1, 0, Color.CYAN));
                    atoms.add(new Atom(0, 0, 1, Color.CYAN));
                    atoms.add(new Atom(1, 1, 0, Color.CYAN));
                    atoms.add(new Atom(1, 0, 1, Color.CYAN));
                    atoms.add(new Atom(0, 1, 1, Color.CYAN));
                    atoms.add(new Atom(1, 1, 1, Color.CYAN));
                } else if (currentLattice.contains("Body-Centered")) {
                    // BCC: corners + center
                    atoms.add(new Atom(0, 0, 0, Color.CYAN));
                    atoms.add(new Atom(1, 0, 0, Color.CYAN));
                    atoms.add(new Atom(0, 1, 0, Color.CYAN));
                    atoms.add(new Atom(0, 0, 1, Color.CYAN));
                    atoms.add(new Atom(1, 1, 0, Color.CYAN));
                    atoms.add(new Atom(1, 0, 1, Color.CYAN));
                    atoms.add(new Atom(0, 1, 1, Color.CYAN));
                    atoms.add(new Atom(1, 1, 1, Color.CYAN));
                    atoms.add(new Atom(0.5, 0.5, 0.5, Color.YELLOW)); // Body center
                } else if (currentLattice.contains("Face-Centered")) {
                    // FCC: corners + face centers
                    atoms.add(new Atom(0, 0, 0, Color.CYAN));
                    atoms.add(new Atom(1, 0, 0, Color.CYAN));
                    atoms.add(new Atom(0, 1, 0, Color.CYAN));
                    atoms.add(new Atom(0, 0, 1, Color.CYAN));
                    atoms.add(new Atom(1, 1, 0, Color.CYAN));
                    atoms.add(new Atom(1, 0, 1, Color.CYAN));
                    atoms.add(new Atom(0, 1, 1, Color.CYAN));
                    atoms.add(new Atom(1, 1, 1, Color.CYAN));
                    // Face centers
                    atoms.add(new Atom(0.5, 0.5, 0, Color.YELLOW));
                    atoms.add(new Atom(0.5, 0, 0.5, Color.YELLOW));
                    atoms.add(new Atom(0, 0.5, 0.5, Color.YELLOW));
                    atoms.add(new Atom(0.5, 0.5, 1, Color.YELLOW));
                    atoms.add(new Atom(0.5, 1, 0.5, Color.YELLOW));
                    atoms.add(new Atom(1, 0.5, 0.5, Color.YELLOW));
                }
            }
            // Add more crystal systems as needed
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int centerX = width / 2;
            int centerY = height / 2;
            int scale = 100;

            // Draw unit cell edges
            g2d.setColor(TEXT_COLOR);
            g2d.setStroke(new BasicStroke(1));

            // Draw cube edges (simplified 3D projection)
            int[][] edges = {
                    {0, 0, 0, 1, 0, 0}, {1, 0, 0, 1, 1, 0}, {1, 1, 0, 0, 1, 0}, {0, 1, 0, 0, 0, 0},
                    {0, 0, 1, 1, 0, 1}, {1, 0, 1, 1, 1, 1}, {1, 1, 1, 0, 1, 1}, {0, 1, 1, 0, 0, 1},
                    {0, 0, 0, 0, 0, 1}, {1, 0, 0, 1, 0, 1}, {1, 1, 0, 1, 1, 1}, {0, 1, 0, 0, 1, 1}
            };

            for (int[] edge : edges) {
                Point3D p1 = project3D(edge[0], edge[1], edge[2], centerX, centerY, scale);
                Point3D p2 = project3D(edge[3], edge[4], edge[5], centerX, centerY, scale);
                g2d.drawLine((int)p1.x, (int)p1.y, (int)p2.x, (int)p2.y);
            }

            // Draw atoms
            for (Atom atom : atoms) {
                Point3D projected = project3D(atom.x, atom.y, atom.z, centerX, centerY, scale);
                g2d.setColor(atom.color);
                int atomSize = 12;
                g2d.fillOval((int)projected.x - atomSize/2, (int)projected.y - atomSize/2, atomSize, atomSize);
                g2d.setColor(Color.BLACK);
                g2d.drawOval((int)projected.x - atomSize/2, (int)projected.y - atomSize/2, atomSize, atomSize);
            }

            // Draw legend
            g2d.setColor(TEXT_COLOR);
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2d.drawString("Legend:", 20, height - 60);
            g2d.setColor(Color.CYAN);
            g2d.fillOval(20, height - 45, 10, 10);
            g2d.setColor(TEXT_COLOR);
            g2d.drawString("Corner atoms", 35, height - 37);
            g2d.setColor(Color.YELLOW);
            g2d.fillOval(20, height - 25, 10, 10);
            g2d.setColor(TEXT_COLOR);
            g2d.drawString("Interior atoms", 35, height - 17);
        }

        private Point3D project3D(double x, double y, double z, int centerX, int centerY, int scale) {
            // Apply rotations
            double[] point = rotatePoint(x - 0.5, y - 0.5, z - 0.5);

            // Simple orthographic projection
            double projX = centerX + point[0] * scale;
            double projY = centerY - point[1] * scale;

            return new Point3D(projX, projY, point[2]);
        }

        private double[] rotatePoint(double x, double y, double z) {
            // Rotate around X axis
            double y1 = y * Math.cos(rotX) - z * Math.sin(rotX);
            double z1 = y * Math.sin(rotX) + z * Math.cos(rotX);

            // Rotate around Y axis
            double x2 = x * Math.cos(rotY) + z1 * Math.sin(rotY);
            double z2 = -x * Math.sin(rotY) + z1 * Math.cos(rotY);

            // Rotate around Z axis
            double x3 = x2 * Math.cos(rotZ) - y1 * Math.sin(rotZ);
            double y3 = x2 * Math.sin(rotZ) + y1 * Math.cos(rotZ);

            return new double[]{x3, y3, z2};
        }
    }

    private static class Atom {
        double x, y, z;
        Color color;

        Atom(double x, double y, double z, Color color) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.color = color;
        }
    }

    private static class Point3D {
        double x, y, z;

        Point3D(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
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
