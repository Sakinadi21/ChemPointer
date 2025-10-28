package ChemVa;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;

public class MolecularStructureViewer extends JFrame implements ActionListener {

    private static final Color BACKGROUND_PRIMARY = new Color(15, 23, 42);
    private static final Color BACKGROUND_SECONDARY = new Color(30, 41, 59);
    private static final Color ACCENT_PRIMARY = new Color(34, 197, 94);
    private static final Color ACCENT_SECONDARY = new Color(16, 185, 129);
    private static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    private static final Color TEXT_SECONDARY = new Color(203, 213, 225);
    private static final Color BUTTON_HOVER = new Color(22, 163, 74);
    private static final Color BORDER_COLOR = new Color(71, 85, 105);

    private JPanel controlPanel, infoPanel;
    private JComboBox<String> moleculeSelector;
    private JButton resetViewButton, backButton;
    private JLabel formulaLabel, weightLabel, nameLabel;
    private MoleculeCanvas moleculeCanvas;
    private JSlider rotationXSlider, rotationYSlider, zoomSlider;

    private Map<String, Molecule> molecules;
    private Molecule currentMolecule;
    private double rotationX = 0, rotationY = 0, zoom = 1.0;

    public MolecularStructureViewer() {
        initializeMolecules();
        initializeFrame();
        createComponents();
        setupLayout();
        loadMolecule("Water (H₂O)");
        setVisible(true);
    }

    private void initializeFrame() {
        setTitle("Molecular Structure Viewer");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setResizable(true);
        getContentPane().setBackground(BACKGROUND_PRIMARY);
    }

    private void initializeMolecules() {
        molecules = new HashMap<>();

        // Water molecule
        Molecule water = new Molecule("Water", "H₂O", 18.015);
        water.addAtom(new Atom("O", 0, 0, 0, Color.RED, 1.4));
        water.addAtom(new Atom("H", 0.96, 0, 0, Color.WHITE, 0.8));
        water.addAtom(new Atom("H", -0.24, 0.93, 0, Color.WHITE, 0.8));
        water.addBond(new Bond(0, 1));
        water.addBond(new Bond(0, 2));
        molecules.put("Water (H₂O)", water);

        // Methane molecule
        Molecule methane = new Molecule("Methane", "CH₄", 16.043);
        methane.addAtom(new Atom("C", 0, 0, 0, Color.DARK_GRAY, 1.2));
        methane.addAtom(new Atom("H", 1.09, 1.09, 1.09, Color.WHITE, 0.8));
        methane.addAtom(new Atom("H", -1.09, -1.09, 1.09, Color.WHITE, 0.8));
        methane.addAtom(new Atom("H", -1.09, 1.09, -1.09, Color.WHITE, 0.8));
        methane.addAtom(new Atom("H", 1.09, -1.09, -1.09, Color.WHITE, 0.8));
        for (int i = 1; i <= 4; i++) {
            methane.addBond(new Bond(0, i));
        }
        molecules.put("Methane (CH₄)", methane);

        // Ammonia molecule
        Molecule ammonia = new Molecule("Ammonia", "NH₃", 17.031);
        ammonia.addAtom(new Atom("N", 0, 0, 0, Color.BLUE, 1.3));
        ammonia.addAtom(new Atom("H", 0.94, 0.33, 0, Color.WHITE, 0.8));
        ammonia.addAtom(new Atom("H", -0.47, 0.33, 0.82, Color.WHITE, 0.8));
        ammonia.addAtom(new Atom("H", -0.47, 0.33, -0.82, Color.WHITE, 0.8));
        for (int i = 1; i <= 3; i++) {
            ammonia.addBond(new Bond(0, i));
        }
        molecules.put("Ammonia (NH₃)", ammonia);

        // Carbon dioxide molecule
        Molecule co2 = new Molecule("Carbon Dioxide", "CO₂", 44.009);
        co2.addAtom(new Atom("C", 0, 0, 0, Color.DARK_GRAY, 1.2));
        co2.addAtom(new Atom("O", 1.16, 0, 0, Color.RED, 1.4));
        co2.addAtom(new Atom("O", -1.16, 0, 0, Color.RED, 1.4));
        co2.addBond(new Bond(0, 1, 2)); // Double bond
        co2.addBond(new Bond(0, 2, 2)); // Double bond
        molecules.put("Carbon Dioxide (CO₂)", co2);

        // Benzene molecule
        Molecule benzene = new Molecule("Benzene", "C₆H₆", 78.114);
        double angle = 0;
        for (int i = 0; i < 6; i++) {
            double x = 1.4 * Math.cos(angle);
            double y = 1.4 * Math.sin(angle);
            benzene.addAtom(new Atom("C", x, y, 0, Color.DARK_GRAY, 1.2));
            angle += Math.PI / 3;
        }
        for (int i = 0; i < 6; i++) {
            double x = 2.5 * Math.cos(i * Math.PI / 3);
            double y = 2.5 * Math.sin(i * Math.PI / 3);
            benzene.addAtom(new Atom("H", x, y, 0, Color.WHITE, 0.8));
        }
        // Carbon ring bonds
        for (int i = 0; i < 6; i++) {
            benzene.addBond(new Bond(i, (i + 1) % 6));
        }
        // C-H bonds
        for (int i = 0; i < 6; i++) {
            benzene.addBond(new Bond(i, i + 6));
        }
        molecules.put("Benzene (C₆H₆)", benzene);
    }

    private void createComponents() {
        createControlPanel();
        createInfoPanel();
        createMoleculeCanvas();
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
        JLabel titleLabel = new JLabel("Molecule Selection");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_PRIMARY);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        controlPanel.add(titleLabel, gbc);

        // Molecule selector
        gbc.gridwidth = 1; gbc.gridy++;
        JLabel selectorLabel = new JLabel("Choose Molecule:");
        selectorLabel.setForeground(TEXT_SECONDARY);
        selectorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        controlPanel.add(selectorLabel, gbc);

        gbc.gridy++; gbc.gridwidth = 2;
        String[] moleculeNames = molecules.keySet().toArray(new String[0]);
        moleculeSelector = new JComboBox<>(moleculeNames);
        moleculeSelector.setBackground(BACKGROUND_PRIMARY);
        moleculeSelector.setForeground(TEXT_PRIMARY);
        moleculeSelector.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        moleculeSelector.addActionListener(this);
        controlPanel.add(moleculeSelector, gbc);

        // Rotation controls
        gbc.gridy++; gbc.gridwidth = 1;
        JLabel rotationLabel = new JLabel("Rotation Controls:");
        rotationLabel.setForeground(TEXT_SECONDARY);
        rotationLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        gbc.gridwidth = 2;
        controlPanel.add(rotationLabel, gbc);

        gbc.gridy++; gbc.gridwidth = 1;
        JLabel xRotLabel = new JLabel("X-Axis:");
        xRotLabel.setForeground(TEXT_SECONDARY);
        controlPanel.add(xRotLabel, gbc);

        gbc.gridx = 1;
        rotationXSlider = new JSlider(-180, 180, 0);
        rotationXSlider.setBackground(BACKGROUND_SECONDARY);
        rotationXSlider.setForeground(TEXT_SECONDARY);
        rotationXSlider.addChangeListener(e -> updateRotation());
        controlPanel.add(rotationXSlider, gbc);

        gbc.gridx = 0; gbc.gridy++;
        JLabel yRotLabel = new JLabel("Y-Axis:");
        yRotLabel.setForeground(TEXT_SECONDARY);
        controlPanel.add(yRotLabel, gbc);

        gbc.gridx = 1;
        rotationYSlider = new JSlider(-180, 180, 0);
        rotationYSlider.setBackground(BACKGROUND_SECONDARY);
        rotationYSlider.setForeground(TEXT_SECONDARY);
        rotationYSlider.addChangeListener(e -> updateRotation());
        controlPanel.add(rotationYSlider, gbc);

        gbc.gridx = 0; gbc.gridy++;
        JLabel zoomLabel = new JLabel("Zoom:");
        zoomLabel.setForeground(TEXT_SECONDARY);
        controlPanel.add(zoomLabel, gbc);

        gbc.gridx = 1;
        zoomSlider = new JSlider(50, 300, 100);
        zoomSlider.setBackground(BACKGROUND_SECONDARY);
        zoomSlider.setForeground(TEXT_SECONDARY);
        zoomSlider.addChangeListener(e -> updateZoom());
        controlPanel.add(zoomSlider, gbc);

        // Buttons
        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 1;
        resetViewButton = createStyledButton("Reset View");
        resetViewButton.addActionListener(this);
        controlPanel.add(resetViewButton, gbc);

        gbc.gridx = 1;
        backButton = createStyledButton("Back");
        backButton.addActionListener(this);
        controlPanel.add(backButton, gbc);
    }

    private void createInfoPanel() {
        infoPanel = new JPanel();
        infoPanel.setLayout(new GridBagLayout());
        infoPanel.setBackground(BACKGROUND_SECONDARY);
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Title
        JLabel titleLabel = new JLabel("Molecule Information");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_PRIMARY);
        gbc.gridx = 0; gbc.gridy = 0;
        infoPanel.add(titleLabel, gbc);

        // Molecule info
        gbc.gridy++;
        nameLabel = new JLabel("Name: ");
        nameLabel.setForeground(ACCENT_PRIMARY);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        infoPanel.add(nameLabel, gbc);

        gbc.gridy++;
        formulaLabel = new JLabel("Formula: ");
        formulaLabel.setForeground(TEXT_SECONDARY);
        formulaLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoPanel.add(formulaLabel, gbc);

        gbc.gridy++;
        weightLabel = new JLabel("Molecular Weight: ");
        weightLabel.setForeground(TEXT_SECONDARY);
        weightLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoPanel.add(weightLabel, gbc);

        // Instructions
        gbc.gridy++;
        JLabel instructionsLabel = new JLabel("<html><b>Instructions:</b><br>" +
                "• Use sliders to rotate molecule<br>" +
                "• Adjust zoom for better view<br>" +
                "• Select different molecules<br>" +
                "• Reset view to center</html>");
        instructionsLabel.setForeground(TEXT_SECONDARY);
        instructionsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        infoPanel.add(instructionsLabel, gbc);
    }

    private void createMoleculeCanvas() {
        moleculeCanvas = new MoleculeCanvas();
        moleculeCanvas.setBackground(BACKGROUND_PRIMARY);
        moleculeCanvas.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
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
        leftPanel.add(infoPanel, BorderLayout.CENTER);

        add(leftPanel, BorderLayout.WEST);
        add(moleculeCanvas, BorderLayout.CENTER);
    }

    private void loadMolecule(String moleculeName) {
        currentMolecule = molecules.get(moleculeName);
        if (currentMolecule != null) {
            nameLabel.setText("Name: " + currentMolecule.name);
            formulaLabel.setText("Formula: " + currentMolecule.formula);
            weightLabel.setText("Molecular Weight: " + currentMolecule.molecularWeight + " g/mol");
            moleculeCanvas.repaint();
        }
    }

    private void updateRotation() {
        rotationX = Math.toRadians(rotationXSlider.getValue());
        rotationY = Math.toRadians(rotationYSlider.getValue());
        moleculeCanvas.repaint();
    }

    private void updateZoom() {
        zoom = zoomSlider.getValue() / 100.0;
        moleculeCanvas.repaint();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == moleculeSelector) {
            String selectedMolecule = (String) moleculeSelector.getSelectedItem();
            loadMolecule(selectedMolecule);
        } else if (e.getSource() == resetViewButton) {
            rotationXSlider.setValue(0);
            rotationYSlider.setValue(0);
            zoomSlider.setValue(100);
            rotationX = 0;
            rotationY = 0;
            zoom = 1.0;
            moleculeCanvas.repaint();
        } else if (e.getSource() == backButton) {
            new ChemistrySimulatorSelection();
            this.dispose();
        }
    }

    // Molecule data classes
    class Molecule {
        String name, formula;
        double molecularWeight;
        List<Atom> atoms;
        List<Bond> bonds;

        public Molecule(String name, String formula, double weight) {
            this.name = name;
            this.formula = formula;
            this.molecularWeight = weight;
            this.atoms = new ArrayList<>();
            this.bonds = new ArrayList<>();
        }

        public void addAtom(Atom atom) { atoms.add(atom); }
        public void addBond(Bond bond) { bonds.add(bond); }
    }

    class Atom {
        String element;
        double x, y, z;
        Color color;
        double radius;

        public Atom(String element, double x, double y, double z, Color color, double radius) {
            this.element = element;
            this.x = x; this.y = y; this.z = z;
            this.color = color;
            this.radius = radius;
        }
    }

    class Bond {
        int atom1, atom2;
        int bondOrder;

        public Bond(int atom1, int atom2) {
            this(atom1, atom2, 1);
        }

        public Bond(int atom1, int atom2, int bondOrder) {
            this.atom1 = atom1;
            this.atom2 = atom2;
            this.bondOrder = bondOrder;
        }
    }

    // Custom canvas for 3D molecule rendering
    class MoleculeCanvas extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (currentMolecule == null) return;

            int width = getWidth();
            int height = getHeight();
            int centerX = width / 2;
            int centerY = height / 2;

            // Transform and draw bonds first
            g2d.setStroke(new BasicStroke(3));
            for (Bond bond : currentMolecule.bonds) {
                Atom atom1 = currentMolecule.atoms.get(bond.atom1);
                Atom atom2 = currentMolecule.atoms.get(bond.atom2);

                Point2D p1 = transform3DTo2D(atom1.x, atom1.y, atom1.z, centerX, centerY);
                Point2D p2 = transform3DTo2D(atom2.x, atom2.y, atom2.z, centerX, centerY);

                g2d.setColor(TEXT_SECONDARY);
                g2d.drawLine((int)p1.getX(), (int)p1.getY(), (int)p2.getX(), (int)p2.getY());

                // Draw multiple lines for double/triple bonds
                if (bond.bondOrder > 1) {
                    double dx = p2.getX() - p1.getX();
                    double dy = p2.getY() - p1.getY();
                    double length = Math.sqrt(dx*dx + dy*dy);
                    double offsetX = -dy / length * 3;
                    double offsetY = dx / length * 3;

                    g2d.drawLine((int)(p1.getX() + offsetX), (int)(p1.getY() + offsetY),
                            (int)(p2.getX() + offsetX), (int)(p2.getY() + offsetY));
                }
            }

            // Transform and draw atoms
            for (Atom atom : currentMolecule.atoms) {
                Point2D p = transform3DTo2D(atom.x, atom.y, atom.z, centerX, centerY);

                int atomSize = (int)(atom.radius * 20 * zoom);
                g2d.setColor(atom.color);
                g2d.fillOval((int)p.getX() - atomSize/2, (int)p.getY() - atomSize/2, atomSize, atomSize);

                g2d.setColor(Color.BLACK);
                g2d.setStroke(new BasicStroke(1));
                g2d.drawOval((int)p.getX() - atomSize/2, (int)p.getY() - atomSize/2, atomSize, atomSize);

                // Draw element label
                g2d.setColor(TEXT_PRIMARY);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fm = g2d.getFontMetrics();
                int textWidth = fm.stringWidth(atom.element);
                g2d.drawString(atom.element, (int)p.getX() - textWidth/2, (int)p.getY() + 4);
            }
        }

        private Point2D transform3DTo2D(double x, double y, double z, int centerX, int centerY) {
            // Apply rotations
            double cosX = Math.cos(rotationX), sinX = Math.sin(rotationX);
            double cosY = Math.cos(rotationY), sinY = Math.sin(rotationY);

            // Rotate around X-axis
            double y1 = y * cosX - z * sinX;
            double z1 = y * sinX + z * cosX;

            // Rotate around Y-axis
            double x2 = x * cosY + z1 * sinY;
            double z2 = -x * sinY + z1 * cosY;

            // Project to 2D with perspective
            double scale = 100 * zoom;
            double perspective = 1.0 / (1.0 + z2 * 0.1);

            return new Point2D.Double(
                    centerX + x2 * scale * perspective,
                    centerY + y1 * scale * perspective
            );
        }
    }
}
