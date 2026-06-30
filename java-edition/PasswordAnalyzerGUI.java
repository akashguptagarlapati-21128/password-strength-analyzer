import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

public class PasswordAnalyzerGUI extends JFrame {

    private JPasswordField passwordField;
    private JLabel strengthLabel;
    private JTextArea feedbackArea;
    private JProgressBar strengthBar;
    private JCheckBox toggleVisibilityCheckbox;

    public PasswordAnalyzerGUI() {
        setTitle("Password Strength Analyzer");
        setSize(450, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Input Panel
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        JLabel instructionLabel = new JLabel("Enter your password:");
        instructionLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        
        passwordField = new JPasswordField();
        passwordField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        
        toggleVisibilityCheckbox = new JCheckBox("Show Password");
        toggleVisibilityCheckbox.setFocusPainted(false);
        toggleVisibilityCheckbox.addActionListener(e -> {
            if (toggleVisibilityCheckbox.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar('•');
            }
        });

        inputPanel.add(instructionLabel, BorderLayout.NORTH);
        inputPanel.add(passwordField, BorderLayout.CENTER);
        inputPanel.add(toggleVisibilityCheckbox, BorderLayout.SOUTH);

        // Feedback Panel
        JPanel feedbackPanel = new JPanel();
        feedbackPanel.setLayout(new BoxLayout(feedbackPanel, BoxLayout.Y_AXIS));

        strengthLabel = new JLabel("Strength: None");
        strengthLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        strengthLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        strengthBar = new JProgressBar(0, 3);
        strengthBar.setValue(0);
        strengthBar.setStringPainted(false);
        strengthBar.setPreferredSize(new Dimension(400, 15));
        strengthBar.setMaximumSize(new Dimension(400, 15));
        strengthBar.setAlignmentX(Component.CENTER_ALIGNMENT);
        // Make sure it looks good on Windows
        UIManager.put("ProgressBar.selectionBackground", Color.BLACK);
        UIManager.put("ProgressBar.selectionForeground", Color.WHITE);

        feedbackArea = new JTextArea(8, 30);
        feedbackArea.setEditable(false);
        feedbackArea.setLineWrap(true);
        feedbackArea.setWrapStyleWord(true);
        feedbackArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        feedbackArea.setBackground(new Color(245, 245, 245));
        feedbackArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        
        JScrollPane scrollPane = new JScrollPane(feedbackArea);
        scrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);

        feedbackPanel.add(Box.createVerticalStrut(15));
        feedbackPanel.add(strengthLabel);
        feedbackPanel.add(Box.createVerticalStrut(10));
        feedbackPanel.add(strengthBar);
        feedbackPanel.add(Box.createVerticalStrut(15));
        feedbackPanel.add(scrollPane);

        mainPanel.add(inputPanel, BorderLayout.NORTH);
        mainPanel.add(feedbackPanel, BorderLayout.CENTER);

        add(mainPanel);

        // Set initial feedback
        feedbackArea.setText("Start typing to see password strength...");

        // Document Listener for real-time analysis
        passwordField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                analyzePassword();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                analyzePassword();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                analyzePassword();
            }
        });
    }

    private void analyzePassword() {
        String password = new String(passwordField.getPassword());
        if (password.isEmpty()) {
            strengthLabel.setText("Strength: None");
            strengthLabel.setForeground(Color.BLACK);
            strengthBar.setValue(0);
            strengthBar.setForeground(UIManager.getColor("ProgressBar.foreground"));
            feedbackArea.setText("Start typing to see password strength...");
            return;
        }

        PasswordAnalyzer.Result result = PasswordAnalyzer.analyze(password);
        updateUI(result);
    }

    private void updateUI(PasswordAnalyzer.Result result) {
        StringBuilder feedback = new StringBuilder();
        for (String suggestion : result.suggestions) {
            feedback.append("• ").append(suggestion).append("\n");
        }
        feedbackArea.setText(feedback.toString());

        switch (result.strength) {
            case WEAK:
                strengthLabel.setText("Strength: WEAK");
                strengthLabel.setForeground(new Color(220, 53, 69)); // Red
                strengthBar.setValue(1);
                strengthBar.setForeground(new Color(220, 53, 69));
                break;
            case MEDIUM:
                strengthLabel.setText("Strength: MEDIUM");
                strengthLabel.setForeground(new Color(253, 126, 20)); // Orange
                strengthBar.setValue(2);
                strengthBar.setForeground(new Color(253, 126, 20));
                break;
            case STRONG:
                strengthLabel.setText("Strength: STRONG");
                strengthLabel.setForeground(new Color(40, 167, 69)); // Green
                strengthBar.setValue(3);
                strengthBar.setForeground(new Color(40, 167, 69));
                break;
        }
    }
}
