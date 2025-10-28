package ChemVa;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ChemistrySimulatorSelection extends JFrame implements ActionListener {

    private static final Color BACKGROUND_PRIMARY = new Color(15, 23, 42);      // Dark slate
    private static final Color BACKGROUND_SECONDARY = new Color(30, 41, 59);    // Slate 700
    private static final Color ACCENT_PRIMARY = new Color(34, 197, 94);         // Green 500 (chemistry theme)
    private static final Color ACCENT_SECONDARY = new Color(16, 185, 129);      // Emerald 500
    private static final Color TEXT_PRIMARY = new Color(248, 250, 252);         // Slate 50
    private static final Color TEXT_SECONDARY = new Color(203, 213, 225);       // Slate 300
    private static final Color BUTTON_HOVER = new Color(22, 163, 74);           // Green 600
    private static final Color BORDER_COLOR = new Color(71, 85, 105);           // Slate 600

    private JPanel selectionPanel;
    private JButton[] simulationButtons;
    private String[] simulationNames = {
            "Acid-Base Titration", "Molecular Structure Viewer", "Periodic Table Interactive",
            "Chemical Reactions", "Gas Laws Calculator", "Electrochemistry",
            "Stoichiometry Calculator", "pH & Buffer Solutions", "Thermochemistry",
            "Organic Reactions", "Crystal Structure", "Spectroscopy Analysis"
    };

    private String[] simulationDescriptions = {
            "Interactive titration curves and calculations",
            "3D molecular modeling and visualization",
            "Interactive periodic table with properties",
            "Balance equations and reaction mechanisms",
            "Ideal and real gas behavior calculations",
            "Redox reactions and electrochemical cells",
            "Mole calculations and conversions",
            "pH calculations and buffer systems",
            "Enthalpy and energy change calculations",
            "Organic reaction mechanisms and synthesis",
            "Crystal lattice structures and properties",
            "IR, NMR, and mass spectrometry analysis"
    };

    public ChemistrySimulatorSelection() {
        initializeFrame();
        setupLayout(); // Move layout setup before creating components
        createComponents();
        setVisible(true);
    }

    private void initializeFrame() {
        setTitle("Professional Chemistry Simulation Suite");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setResizable(true);

        getContentPane().setBackground(BACKGROUND_PRIMARY);
    }

    private void createComponents() {
        JPanel headerPanel = createHeaderPanel();

        selectionPanel = new JPanel();
        selectionPanel.setLayout(new GridLayout(4, 3, 20, 20));
        selectionPanel.setBackground(BACKGROUND_PRIMARY);
        selectionPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        simulationButtons = new JButton[simulationNames.length];
        for (int i = 0; i < simulationNames.length; i++) {
            simulationButtons[i] = createProfessionalButton(simulationNames[i], simulationDescriptions[i]);
            simulationButtons[i].addActionListener(this);
            selectionPanel.add(simulationButtons[i]);
        }

        add(headerPanel, BorderLayout.NORTH);
        add(selectionPanel, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BACKGROUND_SECONDARY);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JLabel titleLabel = new JLabel("Chemistry Simulation Laboratory");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel subtitleLabel = new JLabel("Interactive Chemistry Learning Platform");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 5));
        titlePanel.setBackground(BACKGROUND_SECONDARY);
        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);

        headerPanel.add(titlePanel, BorderLayout.CENTER);

        return headerPanel;
    }

    private JButton createProfessionalButton(String name, String description) {
        JButton button = new JButton();
        button.setLayout(new BorderLayout());
        button.setBackground(BACKGROUND_SECONDARY);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel titleLabel = new JLabel(name);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel descLabel = new JLabel("<html><center>" + description + "</center></html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        descLabel.setForeground(TEXT_SECONDARY);
        descLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel contentPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        contentPanel.setBackground(BACKGROUND_SECONDARY);
        contentPanel.add(titleLabel);
        contentPanel.add(descLabel);

        button.add(contentPanel, BorderLayout.CENTER);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(BUTTON_HOVER);
                contentPanel.setBackground(BUTTON_HOVER);
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ACCENT_PRIMARY, 2),
                        BorderFactory.createEmptyBorder(14, 14, 14, 14)
                ));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(BACKGROUND_SECONDARY);
                contentPanel.setBackground(BACKGROUND_SECONDARY);
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR, 1),
                        BorderFactory.createEmptyBorder(15, 15, 15, 15)
                ));
            }
        });

        return button;
    }

    private void setupLayout() {
        setLayout(new BorderLayout()); // Set layout before adding components
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        JButton clickedButton = (JButton) e.getSource();
        String buttonText = "";

        for (int i = 0; i < simulationButtons.length; i++) {
            if (simulationButtons[i] == clickedButton) {
                buttonText = simulationNames[i];
                break;
            }
        }

        switch (buttonText) {
            case "Acid-Base Titration":
                new AcidBaseTitrationSimulator();
                break;
            case "Molecular Structure Viewer":
                new MolecularStructureViewer();
                break;
            case "Periodic Table Interactive":
                new PeriodicTableInteractive();
                break;
            case "Chemical Reactions":
                new ChemicalReactionsSimulator();
                break;
            case "Gas Laws Calculator":
                new GasLawsCalculator();
                break;
            case "Electrochemistry":
                new ElectrochemistrySimulator();
                break;
            case "Stoichiometry Calculator":
                new StoichiometryCalculator();
                break;
            case "pH & Buffer Solutions":
                new PHBufferSimulator();
                break;
            case "Thermochemistry":
                new ThermochemistrySimulator();
                break;
            case "Organic Reactions":
                new OrganicReactionsSimulator();
                break;
            case "Crystal Structure":
                new CrystalStructureViewer();
                break;
            case "Spectroscopy Analysis":
                new SpectroscopyAnalyzer();
                break;
        }

        this.setVisible(false);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ChemistrySimulatorSelection();
        });
    }
}
