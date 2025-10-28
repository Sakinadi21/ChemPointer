package ChemVa;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class ChemicalReactionsSimulator extends JFrame implements ActionListener {

    private static final Color BACKGROUND_PRIMARY = new Color(15, 23, 42);
    private static final Color BACKGROUND_SECONDARY = new Color(30, 41, 59);
    private static final Color ACCENT_PRIMARY = new Color(34, 197, 94);
    private static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    private static final Color TEXT_SECONDARY = new Color(203, 213, 225);
    private static final Color BUTTON_HOVER = new Color(22, 163, 74);
    private static final Color BORDER_COLOR = new Color(71, 85, 105);

    private JPanel controlPanel, reactionPanel;
    private JComboBox<String> reactionSelector;
    private JButton balanceButton, backButton, animateButton;
    private JTextArea reactionArea, balancedArea, mechanismArea;
    private Map<String, ChemicalReaction> reactions;

    public ChemicalReactionsSimulator() {
        initializeReactions();
        initializeFrame();
        createComponents();
        setupLayout();
        setVisible(true);
    }

    private void initializeFrame() {
        setTitle("Chemical Reactions Simulator");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_PRIMARY);
    }

    private void initializeReactions() {
        reactions = new HashMap<>();

        reactions.put("Combustion of Methane", new ChemicalReaction(
                "CH₄ + O₂ → CO₂ + H₂O",
                "CH₄ + 2O₂ → CO₂ + 2H₂O",
                "Complete combustion reaction releasing energy"
        ));

        reactions.put("Synthesis of Ammonia", new ChemicalReaction(
                "N₂ + H₂ → NH₃",
                "N₂ + 3H₂ → 2NH₃",
                "Haber process for ammonia production"
        ));

        reactions.put("Acid-Base Neutralization", new ChemicalReaction(
                "HCl + NaOH → NaCl + H₂O",
                "HCl + NaOH → NaCl + H₂O",
                "Strong acid neutralizes strong base"
        ));

        reactions.put("Photosynthesis", new ChemicalReaction(
                "CO₂ + H₂O → C₆H₁₂O₆ + O₂",
                "6CO₂ + 6H₂O → C₆H₁₂O₆ + 6O₂",
                "Plants convert CO₂ and water to glucose"
        ));
    }

    private void createComponents() {
        createControlPanel();
        createReactionPanel();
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

        JLabel titleLabel = new JLabel("Chemical Reactions");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_PRIMARY);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        controlPanel.add(titleLabel, gbc);

        gbc.gridy++; gbc.gridwidth = 1;
        JLabel selectorLabel = new JLabel("Select Reaction:");
        selectorLabel.setForeground(TEXT_SECONDARY);
        controlPanel.add(selectorLabel, gbc);

        gbc.gridy++; gbc.gridwidth = 2;
        reactionSelector = new JComboBox<>(reactions.keySet().toArray(new String[0]));
        reactionSelector.setBackground(BACKGROUND_PRIMARY);
        reactionSelector.setForeground(TEXT_PRIMARY);
        reactionSelector.addActionListener(this);
        controlPanel.add(reactionSelector, gbc);

        gbc.gridy++; gbc.gridwidth = 1;
        balanceButton = createStyledButton("Balance Equation");
        balanceButton.addActionListener(this);
        controlPanel.add(balanceButton, gbc);

        gbc.gridx = 1;
        animateButton = createStyledButton("Show Mechanism");
        animateButton.addActionListener(this);
        controlPanel.add(animateButton, gbc);

        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2;
        backButton = createStyledButton("Back");
        backButton.addActionListener(this);
        controlPanel.add(backButton, gbc);
    }

    private void createReactionPanel() {
        reactionPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        reactionPanel.setBackground(BACKGROUND_PRIMARY);
        reactionPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Unbalanced equation
        JPanel unbalancedPanel = createTextPanel("Unbalanced Equation:", "Select a reaction to begin");
        reactionArea = (JTextArea) ((JScrollPane) unbalancedPanel.getComponent(1)).getViewport().getView();

        // Balanced equation
        JPanel balancedPanel = createTextPanel("Balanced Equation:", "Click 'Balance Equation' to see result");
        balancedArea = (JTextArea) ((JScrollPane) balancedPanel.getComponent(1)).getViewport().getView();

        // Mechanism
        JPanel mechanismPanel = createTextPanel("Reaction Information:", "Additional details will appear here");
        mechanismArea = (JTextArea) ((JScrollPane) mechanismPanel.getComponent(1)).getViewport().getView();

        reactionPanel.add(unbalancedPanel);
        reactionPanel.add(balancedPanel);
        reactionPanel.add(mechanismPanel);
    }

    private JPanel createTextPanel(String title, String initialText) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND_SECONDARY);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JTextArea textArea = new JTextArea(initialText);
        textArea.setBackground(BACKGROUND_PRIMARY);
        textArea.setForeground(TEXT_SECONDARY);
        textArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setEditable(false);
        textArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 100));

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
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
        add(controlPanel, BorderLayout.WEST);
        add(reactionPanel, BorderLayout.CENTER);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == reactionSelector) {
            String selected = (String) reactionSelector.getSelectedItem();
            ChemicalReaction reaction = reactions.get(selected);
            if (reaction != null) {
                reactionArea.setText(reaction.unbalanced);
                balancedArea.setText("Click 'Balance Equation' to see result");
                mechanismArea.setText(reaction.mechanism);
            }
        } else if (e.getSource() == balanceButton) {
            String selected = (String) reactionSelector.getSelectedItem();
            ChemicalReaction reaction = reactions.get(selected);
            if (reaction != null) {
                balancedArea.setText(reaction.balanced);
            }
        } else if (e.getSource() == animateButton) {
            JOptionPane.showMessageDialog(this,
                    "Reaction mechanism animation would be displayed here.\n" +
                            "This feature shows step-by-step molecular interactions.",
                    "Reaction Mechanism", JOptionPane.INFORMATION_MESSAGE);
        } else if (e.getSource() == backButton) {
            new ChemistrySimulatorSelection();
            this.dispose();
        }
    }

    class ChemicalReaction {
        String unbalanced, balanced, mechanism;

        public ChemicalReaction(String unbalanced, String balanced, String mechanism) {
            this.unbalanced = unbalanced;
            this.balanced = balanced;
            this.mechanism = mechanism;
        }
    }
}
