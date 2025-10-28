package ChemVa;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class PeriodicTableInteractive extends JFrame implements ActionListener {

    private static final Color BACKGROUND_PRIMARY = new Color(15, 23, 42);
    private static final Color BACKGROUND_SECONDARY = new Color(30, 41, 59);
    private static final Color ACCENT_PRIMARY = new Color(34, 197, 94);
    private static final Color ACCENT_SECONDARY = new Color(16, 185, 129);
    private static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    private static final Color TEXT_SECONDARY = new Color(203, 213, 225);
    private static final Color BUTTON_HOVER = new Color(22, 163, 74);
    private static final Color BORDER_COLOR = new Color(71, 85, 105);

    // Element group colors
    private static final Color ALKALI_METALS = new Color(255, 102, 102);
    private static final Color ALKALINE_EARTH = new Color(255, 178, 102);
    private static final Color TRANSITION_METALS = new Color(255, 255, 102);
    private static final Color POST_TRANSITION = new Color(178, 255, 102);
    private static final Color METALLOIDS = new Color(102, 255, 178);
    private static final Color NONMETALS = new Color(102, 178, 255);
    private static final Color HALOGENS = new Color(178, 102, 255);
    private static final Color NOBLE_GASES = new Color(255, 102, 255);
    private static final Color LANTHANIDES = new Color(255, 204, 153);
    private static final Color ACTINIDES = new Color(204, 153, 255);

    private JPanel tablePanel, infoPanel, controlPanel;
    private JButton backButton, searchButton;
    private JTextField searchField;
    private JLabel elementNameLabel, atomicNumberLabel, atomicMassLabel, electronConfigLabel;
    private JLabel groupLabel, periodLabel, categoryLabel;
    private JTextArea propertiesArea;
    private Map<String, Element> elements;
    private JButton[][] elementButtons;
    private Element selectedElement;

    public PeriodicTableInteractive() {
        initializeElements();
        initializeFrame();
        createComponents();
        setupLayout();
        selectElement("H");
        setVisible(true);
    }

    private void initializeFrame() {
        setTitle("Interactive Periodic Table");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1400, 900);
        setLocationRelativeTo(null);
        setResizable(true);
        getContentPane().setBackground(BACKGROUND_PRIMARY);
    }

    private void initializeElements() {
        elements = new HashMap<>();

        // First 20 elements with detailed information
        elements.put("H", new Element("H", "Hydrogen", 1, 1.008, "1s¹", 1, 1, "Nonmetal", NONMETALS,
                "Lightest element, most abundant in universe"));
        elements.put("He", new Element("He", "Helium", 2, 4.003, "1s²", 18, 1, "Noble Gas", NOBLE_GASES,
                "Second lightest element, inert gas"));
        elements.put("Li", new Element("Li", "Lithium", 3, 6.941, "[He] 2s¹", 1, 2, "Alkali Metal", ALKALI_METALS,
                "Lightest metal, used in batteries"));
        elements.put("Be", new Element("Be", "Beryllium", 4, 9.012, "[He] 2s²", 2, 2, "Alkaline Earth", ALKALINE_EARTH,
                "Light, strong metal, toxic"));
        elements.put("B", new Element("B", "Boron", 5, 10.811, "[He] 2s² 2p¹", 13, 2, "Metalloid", METALLOIDS,
                "Semiconductor, used in glass"));
        elements.put("C", new Element("C", "Carbon", 6, 12.011, "[He] 2s² 2p²", 14, 2, "Nonmetal", NONMETALS,
                "Basis of organic chemistry"));
        elements.put("N", new Element("N", "Nitrogen", 7, 14.007, "[He] 2s² 2p³", 15, 2, "Nonmetal", NONMETALS,
                "78% of Earth's atmosphere"));
        elements.put("O", new Element("O", "Oxygen", 8, 15.999, "[He] 2s² 2p⁴", 16, 2, "Nonmetal", NONMETALS,
                "Essential for life, 21% of air"));
        elements.put("F", new Element("F", "Fluorine", 9, 18.998, "[He] 2s² 2p⁵", 17, 2, "Halogen", HALOGENS,
                "Most electronegative element"));
        elements.put("Ne", new Element("Ne", "Neon", 10, 20.180, "[He] 2s² 2p⁶", 18, 2, "Noble Gas", NOBLE_GASES,
                "Used in neon signs"));
        elements.put("Na", new Element("Na", "Sodium", 11, 22.990, "[Ne] 3s¹", 1, 3, "Alkali Metal", ALKALI_METALS,
                "Essential electrolyte"));
        elements.put("Mg", new Element("Mg", "Magnesium", 12, 24.305, "[Ne] 3s²", 2, 3, "Alkaline Earth", ALKALINE_EARTH,
                "Lightweight structural metal"));
        elements.put("Al", new Element("Al", "Aluminum", 13, 26.982, "[Ne] 3s² 3p¹", 13, 3, "Post-transition", POST_TRANSITION,
                "Most abundant metal in crust"));
        elements.put("Si", new Element("Si", "Silicon", 14, 28.086, "[Ne] 3s² 3p²", 14, 3, "Metalloid", METALLOIDS,
                "Semiconductor, computer chips"));
        elements.put("P", new Element("P", "Phosphorus", 15, 30.974, "[Ne] 3s² 3p³", 15, 3, "Nonmetal", NONMETALS,
                "Essential for DNA and ATP"));
        elements.put("S", new Element("S", "Sulfur", 16, 32.065, "[Ne] 3s² 3p⁴", 16, 3, "Nonmetal", NONMETALS,
                "Used in vulcanizing rubber"));
        elements.put("Cl", new Element("Cl", "Chlorine", 17, 35.453, "[Ne] 3s² 3p⁵", 17, 3, "Halogen", HALOGENS,
                "Disinfectant, table salt"));
        elements.put("Ar", new Element("Ar", "Argon", 18, 39.948, "[Ne] 3s² 3p⁶", 18, 3, "Noble Gas", NOBLE_GASES,
                "Inert atmosphere for welding"));
        elements.put("K", new Element("K", "Potassium", 19, 39.098, "[Ar] 4s¹", 1, 4, "Alkali Metal", ALKALI_METALS,
                "Essential electrolyte"));
        elements.put("Ca", new Element("Ca", "Calcium", 20, 40.078, "[Ar] 4s²", 2, 4, "Alkaline Earth", ALKALINE_EARTH,
                "Bones and teeth"));

        // Add some transition metals
        elements.put("Fe", new Element("Fe", "Iron", 26, 55.845, "[Ar] 3d⁶ 4s²", 8, 4, "Transition Metal", TRANSITION_METALS,
                "Most used metal, steel production"));
        elements.put("Cu", new Element("Cu", "Copper", 29, 63.546, "[Ar] 3d¹⁰ 4s¹", 11, 4, "Transition Metal", TRANSITION_METALS,
                "Excellent conductor"));
        elements.put("Zn", new Element("Zn", "Zinc", 30, 65.38, "[Ar] 3d¹⁰ 4s²", 12, 4, "Transition Metal", TRANSITION_METALS,
                "Galvanizing, essential nutrient"));
        elements.put("Ag", new Element("Ag", "Silver", 47, 107.868, "[Kr] 4d¹⁰ 5s¹", 11, 5, "Transition Metal", TRANSITION_METALS,
                "Best conductor, jewelry"));
        elements.put("Au", new Element("Au", "Gold", 79, 196.967, "[Xe] 4f¹⁴ 5d¹⁰ 6s¹", 11, 6, "Transition Metal", TRANSITION_METALS,
                "Precious metal, electronics"));
    }

    private void createComponents() {
        createControlPanel();
        createTablePanel();
        createInfoPanel();
    }

    private void createControlPanel() {
        controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controlPanel.setBackground(BACKGROUND_SECONDARY);
        controlPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        JLabel titleLabel = new JLabel("Interactive Periodic Table");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(TEXT_PRIMARY);
        controlPanel.add(titleLabel);

        controlPanel.add(Box.createHorizontalStrut(50));

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setForeground(TEXT_SECONDARY);
        searchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        controlPanel.add(searchLabel);

        searchField = new JTextField(10);
        searchField.setBackground(BACKGROUND_PRIMARY);
        searchField.setForeground(TEXT_PRIMARY);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        controlPanel.add(searchField);

        searchButton = createStyledButton("Search");
        searchButton.addActionListener(this);
        controlPanel.add(searchButton);

        controlPanel.add(Box.createHorizontalStrut(30));

        backButton = createStyledButton("Back");
        backButton.addActionListener(this);
        controlPanel.add(backButton);
    }

    private void createTablePanel() {
        tablePanel = new JPanel();
        tablePanel.setLayout(new GridBagLayout());
        tablePanel.setBackground(BACKGROUND_PRIMARY);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        elementButtons = new JButton[18][7]; // 18 groups, 7 periods
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(1, 1, 1, 1);

        // Create element buttons based on their positions
        createElementButton("H", 0, 0);
        createElementButton("He", 17, 0);

        createElementButton("Li", 0, 1);
        createElementButton("Be", 1, 1);
        createElementButton("B", 12, 1);
        createElementButton("C", 13, 1);
        createElementButton("N", 14, 1);
        createElementButton("O", 15, 1);
        createElementButton("F", 16, 1);
        createElementButton("Ne", 17, 1);

        createElementButton("Na", 0, 2);
        createElementButton("Mg", 1, 2);
        createElementButton("Al", 12, 2);
        createElementButton("Si", 13, 2);
        createElementButton("P", 14, 2);
        createElementButton("S", 15, 2);
        createElementButton("Cl", 16, 2);
        createElementButton("Ar", 17, 2);

        createElementButton("K", 0, 3);
        createElementButton("Ca", 1, 3);
        createElementButton("Fe", 7, 3);
        createElementButton("Cu", 10, 3);
        createElementButton("Zn", 11, 3);

        createElementButton("Ag", 10, 4);
        createElementButton("Au", 10, 5);

        // Add legend
        createLegend();
    }

    private void createElementButton(String symbol, int group, int period) {
        Element element = elements.get(symbol);
        if (element == null) return;

        JButton button = new JButton();
        button.setLayout(new BorderLayout());
        button.setBackground(element.groupColor);
        button.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        button.setPreferredSize(new Dimension(60, 60));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);

        JLabel symbolLabel = new JLabel(symbol, SwingConstants.CENTER);
        symbolLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        symbolLabel.setForeground(Color.BLACK);

        JLabel numberLabel = new JLabel(String.valueOf(element.atomicNumber), SwingConstants.CENTER);
        numberLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        numberLabel.setForeground(Color.BLACK);

        button.add(numberLabel, BorderLayout.NORTH);
        button.add(symbolLabel, BorderLayout.CENTER);

        button.addActionListener(e -> selectElement(symbol));

        button.addMouseListener(new MouseAdapter() {
            Color originalColor = element.groupColor;

            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(originalColor.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(originalColor);
            }
        });

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = group;
        gbc.gridy = period;
        gbc.insets = new Insets(1, 1, 1, 1);

        tablePanel.add(button, gbc);
        elementButtons[group][period] = button;
    }

    private void createLegend() {
        JPanel legendPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        legendPanel.setBackground(BACKGROUND_PRIMARY);
        legendPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                "Element Groups",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 12),
                TEXT_PRIMARY
        ));

        addLegendItem(legendPanel, "Alkali Metals", ALKALI_METALS);
        addLegendItem(legendPanel, "Alkaline Earth", ALKALINE_EARTH);
        addLegendItem(legendPanel, "Transition Metals", TRANSITION_METALS);
        addLegendItem(legendPanel, "Post-transition", POST_TRANSITION);
        addLegendItem(legendPanel, "Metalloids", METALLOIDS);
        addLegendItem(legendPanel, "Nonmetals", NONMETALS);
        addLegendItem(legendPanel, "Halogens", HALOGENS);
        addLegendItem(legendPanel, "Noble Gases", NOBLE_GASES);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 18;
        gbc.insets = new Insets(20, 0, 0, 0);

        tablePanel.add(legendPanel, gbc);
    }

    private void addLegendItem(JPanel parent, String name, Color color) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        item.setBackground(BACKGROUND_PRIMARY);

        JPanel colorBox = new JPanel();
        colorBox.setBackground(color);
        colorBox.setPreferredSize(new Dimension(15, 15));
        colorBox.setBorder(BorderFactory.createLineBorder(Color.BLACK));

        JLabel label = new JLabel(name);
        label.setForeground(TEXT_SECONDARY);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 10));

        item.add(colorBox);
        item.add(label);
        parent.add(item);
    }

    private void createInfoPanel() {
        infoPanel = new JPanel();
        infoPanel.setLayout(new GridBagLayout());
        infoPanel.setBackground(BACKGROUND_SECONDARY);
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        infoPanel.setPreferredSize(new Dimension(350, 600));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Title
        JLabel titleLabel = new JLabel("Element Information");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_PRIMARY);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        infoPanel.add(titleLabel, gbc);

        // Element details
        gbc.gridwidth = 1; gbc.gridy++;
        elementNameLabel = createInfoLabel("Name: ", ACCENT_PRIMARY, 16, true);
        gbc.gridwidth = 2;
        infoPanel.add(elementNameLabel, gbc);

        gbc.gridy++;
        atomicNumberLabel = createInfoLabel("Atomic Number: ", TEXT_SECONDARY, 12, false);
        infoPanel.add(atomicNumberLabel, gbc);

        gbc.gridy++;
        atomicMassLabel = createInfoLabel("Atomic Mass: ", TEXT_SECONDARY, 12, false);
        infoPanel.add(atomicMassLabel, gbc);

        gbc.gridy++;
        electronConfigLabel = createInfoLabel("Electron Config: ", TEXT_SECONDARY, 12, false);
        infoPanel.add(electronConfigLabel, gbc);

        gbc.gridy++;
        groupLabel = createInfoLabel("Group: ", TEXT_SECONDARY, 12, false);
        infoPanel.add(groupLabel, gbc);

        gbc.gridy++;
        periodLabel = createInfoLabel("Period: ", TEXT_SECONDARY, 12, false);
        infoPanel.add(periodLabel, gbc);

        gbc.gridy++;
        categoryLabel = createInfoLabel("Category: ", TEXT_SECONDARY, 12, false);
        infoPanel.add(categoryLabel, gbc);

        gbc.gridy++;
        JLabel propertiesTitle = new JLabel("Properties & Uses:");
        propertiesTitle.setForeground(TEXT_PRIMARY);
        propertiesTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        infoPanel.add(propertiesTitle, gbc);

        gbc.gridy++;
        propertiesArea = new JTextArea(8, 25);
        propertiesArea.setBackground(BACKGROUND_PRIMARY);
        propertiesArea.setForeground(TEXT_SECONDARY);
        propertiesArea.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        propertiesArea.setLineWrap(true);
        propertiesArea.setWrapStyleWord(true);
        propertiesArea.setEditable(false);
        propertiesArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        JScrollPane scrollPane = new JScrollPane(propertiesArea);
        scrollPane.setPreferredSize(new Dimension(300, 150));
        infoPanel.add(scrollPane, gbc);
    }

    private JLabel createInfoLabel(String prefix, Color color, int fontSize, boolean bold) {
        JLabel label = new JLabel(prefix);
        label.setForeground(color);
        label.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, fontSize));
        return label;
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

        add(controlPanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
        add(infoPanel, BorderLayout.EAST);
    }

    private void selectElement(String symbol) {
        selectedElement = elements.get(symbol);
        if (selectedElement != null) {
            elementNameLabel.setText("Name: " + selectedElement.name);
            atomicNumberLabel.setText("Atomic Number: " + selectedElement.atomicNumber);
            atomicMassLabel.setText("Atomic Mass: " + selectedElement.atomicMass + " u");
            electronConfigLabel.setText("Electron Config: " + selectedElement.electronConfig);
            groupLabel.setText("Group: " + selectedElement.group);
            periodLabel.setText("Period: " + selectedElement.period);
            categoryLabel.setText("Category: " + selectedElement.category);
            propertiesArea.setText(selectedElement.properties);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == searchButton) {
            String searchTerm = searchField.getText().trim().toLowerCase();
            for (String symbol : elements.keySet()) {
                Element element = elements.get(symbol);
                if (element.name.toLowerCase().contains(searchTerm) ||
                        element.symbol.toLowerCase().contains(searchTerm)) {
                    selectElement(symbol);
                    break;
                }
            }
        } else if (e.getSource() == backButton) {
            new ChemistrySimulatorSelection();
            this.dispose();
        }
    }

    // Element data class
    class Element {
        String symbol, name, electronConfig, category, properties;
        int atomicNumber, group, period;
        double atomicMass;
        Color groupColor;

        public Element(String symbol, String name, int atomicNumber, double atomicMass,
                       String electronConfig, int group, int period, String category,
                       Color groupColor, String properties) {
            this.symbol = symbol;
            this.name = name;
            this.atomicNumber = atomicNumber;
            this.atomicMass = atomicMass;
            this.electronConfig = electronConfig;
            this.group = group;
            this.period = period;
            this.category = category;
            this.groupColor = groupColor;
            this.properties = properties;
        }
    }
}
