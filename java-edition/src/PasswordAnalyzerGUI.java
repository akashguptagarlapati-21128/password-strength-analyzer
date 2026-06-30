import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/**
 * Modern dark-themed Swing GUI for the Password Strength Analyzer.
 * Features real-time analysis, animated strength bar, criteria checklist,
 * smart suggestions, password hashing, show/hide toggle, and password generation.
 */
public class PasswordAnalyzerGUI extends JFrame {

    // ── Color Palette ──────────────────────────────────────────────
    private static final Color BG_DARK       = new Color(22, 22, 30);
    private static final Color BG_CARD       = new Color(30, 31, 42);
    private static final Color BG_INPUT      = new Color(40, 42, 56);
    private static final Color TEXT_PRIMARY   = new Color(230, 232, 240);
    private static final Color TEXT_SECONDARY = new Color(140, 145, 165);
    private static final Color ACCENT_BLUE    = new Color(88, 130, 255);
    private static final Color ACCENT_PURPLE  = new Color(155, 100, 255);
    private static final Color BORDER_COLOR   = new Color(55, 58, 75);
    private static final Color PASS_GREEN     = new Color(80, 200, 120);
    private static final Color FAIL_RED       = new Color(220, 70, 80);

    // ── Fonts ──────────────────────────────────────────────────────
    private static final Font FONT_TITLE      = new Font("Segoe UI", Font.BOLD, 26);
    private static final Font FONT_SUBTITLE   = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_INPUT      = new Font("Consolas", Font.PLAIN, 16);
    private static final Font FONT_LABEL      = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_BODY       = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_STRENGTH   = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font FONT_HASH       = new Font("Consolas", Font.PLAIN, 10);
    private static final Font FONT_BUTTON     = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_SCORE      = new Font("Segoe UI", Font.BOLD, 36);

    // ── Components ─────────────────────────────────────────────────
    private JPasswordField passwordField;
    private JPanel strengthBarContainer;
    private JPanel strengthBarFill;
    private JLabel strengthLabel;
    private JLabel scoreLabel;
    private JPanel criteriaPanel;
    private JPanel suggestionsPanel;
    private JLabel hashLabel;
    private JToggleButton showHideButton;
    private boolean passwordVisible = false;

    // ── Engine ─────────────────────────────────────────────────────
    private final PasswordStrengthEngine engine = new PasswordStrengthEngine();

    // ── Animation ──────────────────────────────────────────────────
    private Timer animationTimer;
    private int currentBarWidth = 0;
    private int targetBarWidth = 0;
    private Color currentBarColor = FAIL_RED;
    private Color targetBarColor = FAIL_RED;

    /**
     * Constructs and displays the Password Analyzer GUI.
     */
    public PasswordAnalyzerGUI() {
        setTitle("Password Strength Analyzer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(BG_DARK);

        initComponents();

        pack();
        setSize(520, 780);
        setLocationRelativeTo(null);
    }

    /**
     * Initializes and lays out all GUI components.
     */
    private void initComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(BG_DARK);
        mainPanel.setBorder(new EmptyBorder(30, 32, 30, 32));

        // ── Header ─────────────────────────────────────────────
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(BG_DARK);
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lockIcon = new JLabel("\uD83D\uDD10");
        lockIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        lockIcon.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel("Password Strength Analyzer");
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Evaluate and improve your password security");
        subtitleLabel.setFont(FONT_SUBTITLE);
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        headerPanel.add(lockIcon);
        headerPanel.add(Box.createVerticalStrut(6));
        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(subtitleLabel);

        mainPanel.add(headerPanel);
        mainPanel.add(Box.createVerticalStrut(24));

        // ── Password Input Card ────────────────────────────────
        JPanel inputCard = createCard();

        JLabel inputLabel = new JLabel("Enter Password");
        inputLabel.setFont(FONT_LABEL);
        inputLabel.setForeground(TEXT_SECONDARY);
        inputLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        inputCard.add(inputLabel);
        inputCard.add(Box.createVerticalStrut(8));

        // Input row with password field + show/hide button
        JPanel inputRow = new JPanel(new BorderLayout(8, 0));
        inputRow.setBackground(BG_INPUT);
        inputRow.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_COLOR, 1, true),
            new EmptyBorder(4, 12, 4, 6)
        ));
        inputRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        inputRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = new JPasswordField();
        passwordField.setFont(FONT_INPUT);
        passwordField.setForeground(TEXT_PRIMARY);
        passwordField.setBackground(BG_INPUT);
        passwordField.setBorder(null);
        passwordField.setCaretColor(ACCENT_BLUE);
        passwordField.setEchoChar('\u2022');

        showHideButton = new JToggleButton("\uD83D\uDC41");
        showHideButton.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        showHideButton.setForeground(TEXT_SECONDARY);
        showHideButton.setBackground(BG_INPUT);
        showHideButton.setBorder(new EmptyBorder(2, 6, 2, 6));
        showHideButton.setFocusPainted(false);
        showHideButton.setContentAreaFilled(false);
        showHideButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        showHideButton.setToolTipText("Show/Hide password");
        showHideButton.addActionListener(e -> togglePasswordVisibility());

        inputRow.add(passwordField, BorderLayout.CENTER);
        inputRow.add(showHideButton, BorderLayout.EAST);
        inputCard.add(inputRow);
        inputCard.add(Box.createVerticalStrut(14));

        // Generate Password button
        JButton generateButton = createStyledButton("\u2728  Generate Strong Password");
        generateButton.addActionListener(e -> {
            String generated = PasswordStrengthEngine.generateStrongPassword(16);
            passwordField.setText(generated);
            // Briefly show the generated password
            passwordField.setEchoChar((char) 0);
            passwordVisible = true;
            showHideButton.setSelected(true);
            onPasswordChanged();
        });
        inputCard.add(generateButton);

        mainPanel.add(inputCard);
        mainPanel.add(Box.createVerticalStrut(16));

        // ── Strength Meter Card ────────────────────────────────
        JPanel meterCard = createCard();

        JPanel meterHeader = new JPanel(new BorderLayout());
        meterHeader.setBackground(BG_CARD);
        meterHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        strengthLabel = new JLabel("Enter a password");
        strengthLabel.setFont(FONT_STRENGTH);
        strengthLabel.setForeground(TEXT_SECONDARY);

        scoreLabel = new JLabel("0 / 100");
        scoreLabel.setFont(FONT_SCORE);
        scoreLabel.setForeground(TEXT_SECONDARY);

        meterHeader.add(strengthLabel, BorderLayout.WEST);
        meterHeader.add(scoreLabel, BorderLayout.EAST);
        meterCard.add(meterHeader);
        meterCard.add(Box.createVerticalStrut(12));

        // Strength bar
        strengthBarContainer = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_INPUT);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
            }
        };
        strengthBarContainer.setPreferredSize(new Dimension(0, 14));
        strengthBarContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 14));
        strengthBarContainer.setBackground(BG_CARD);
        strengthBarContainer.setAlignmentX(Component.LEFT_ALIGNMENT);

        strengthBarFill = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(currentBarColor);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
            }
        };
        strengthBarFill.setBounds(0, 0, 0, 14);
        strengthBarFill.setOpaque(false);
        strengthBarContainer.add(strengthBarFill);

        meterCard.add(strengthBarContainer);

        mainPanel.add(meterCard);
        mainPanel.add(Box.createVerticalStrut(16));

        // ── Criteria Checklist Card ────────────────────────────
        JPanel criteriaCard = createCard();

        JLabel criteriaTitle = new JLabel("\uD83D\uDCCB  Criteria Checklist");
        criteriaTitle.setFont(FONT_LABEL);
        criteriaTitle.setForeground(TEXT_PRIMARY);
        criteriaTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        criteriaCard.add(criteriaTitle);
        criteriaCard.add(Box.createVerticalStrut(10));

        criteriaPanel = new JPanel();
        criteriaPanel.setLayout(new BoxLayout(criteriaPanel, BoxLayout.Y_AXIS));
        criteriaPanel.setBackground(BG_CARD);
        criteriaPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        criteriaCard.add(criteriaPanel);

        mainPanel.add(criteriaCard);
        mainPanel.add(Box.createVerticalStrut(16));

        // ── Suggestions Card ───────────────────────────────────
        JPanel suggestionsCard = createCard();

        JLabel suggestionsTitle = new JLabel("\uD83D\uDCA1  Suggestions");
        suggestionsTitle.setFont(FONT_LABEL);
        suggestionsTitle.setForeground(TEXT_PRIMARY);
        suggestionsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        suggestionsCard.add(suggestionsTitle);
        suggestionsCard.add(Box.createVerticalStrut(10));

        suggestionsPanel = new JPanel();
        suggestionsPanel.setLayout(new BoxLayout(suggestionsPanel, BoxLayout.Y_AXIS));
        suggestionsPanel.setBackground(BG_CARD);
        suggestionsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        suggestionsCard.add(suggestionsPanel);

        mainPanel.add(suggestionsCard);
        mainPanel.add(Box.createVerticalStrut(16));

        // ── Hash Display Card ──────────────────────────────────
        JPanel hashCard = createCard();

        JLabel hashTitle = new JLabel("\uD83D\uDD12  SHA-256 Hash");
        hashTitle.setFont(FONT_LABEL);
        hashTitle.setForeground(TEXT_PRIMARY);
        hashTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        hashCard.add(hashTitle);
        hashCard.add(Box.createVerticalStrut(8));

        hashLabel = new JLabel("—");
        hashLabel.setFont(FONT_HASH);
        hashLabel.setForeground(TEXT_SECONDARY);
        hashLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        hashCard.add(hashLabel);

        mainPanel.add(hashCard);

        // ── Wrap in scroll pane ────────────────────────────────
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getViewport().setBackground(BG_DARK);
        add(scrollPane);

        // ── Real-time document listener ────────────────────────
        passwordField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { onPasswordChanged(); }
            public void removeUpdate(DocumentEvent e)  { onPasswordChanged(); }
            public void changedUpdate(DocumentEvent e)  { onPasswordChanged(); }
        });

        // ── Animation timer (smooth bar transitions) ──────────
        animationTimer = new Timer(12, e -> {
            boolean changed = false;
            if (currentBarWidth < targetBarWidth) {
                currentBarWidth = Math.min(currentBarWidth + 4, targetBarWidth);
                changed = true;
            } else if (currentBarWidth > targetBarWidth) {
                currentBarWidth = Math.max(currentBarWidth - 4, targetBarWidth);
                changed = true;
            }
            // Interpolate color
            currentBarColor = interpolateColor(currentBarColor, targetBarColor, 0.15f);
            if (changed || !currentBarColor.equals(targetBarColor)) {
                strengthBarFill.setBounds(0, 0, currentBarWidth, 14);
                strengthBarFill.repaint();
                strengthBarContainer.repaint();
            }
            if (currentBarWidth == targetBarWidth) {
                currentBarColor = targetBarColor;
            }
        });
        animationTimer.start();

        // Run initial analysis (empty state)
        onPasswordChanged();
    }

    /**
     * Creates a styled dark card panel with rounded borders.
     */
    private JPanel createCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 16, 16));
                // Subtle border
                g2.setColor(BORDER_COLOR);
                g2.setStroke(new BasicStroke(1));
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 16, 16));
                g2.dispose();
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        return card;
    }

    /**
     * Creates a styled gradient button.
     */
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, ACCENT_BLUE, getWidth(), 0, ACCENT_PURPLE);
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(Color.WHITE);
                g2.setFont(FONT_BUTTON);
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        button.setFont(FONT_BUTTON);
        button.setForeground(Color.WHITE);
        button.setPreferredSize(new Dimension(0, 38));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.repaint();
            }
            @Override
            public void mouseExited(MouseEvent e) {
                button.repaint();
            }
        });

        return button;
    }

    /**
     * Toggles the password field between visible text and masked dots.
     */
    private void togglePasswordVisibility() {
        passwordVisible = !passwordVisible;
        passwordField.setEchoChar(passwordVisible ? (char) 0 : '\u2022');
    }

    /**
     * Called whenever the password text changes. Runs analysis and updates all UI elements.
     */
    private void onPasswordChanged() {
        String password = new String(passwordField.getPassword());
        AnalysisResult result = engine.analyze(password);

        // Update strength label & color
        strengthLabel.setText(result.getLevel().getDisplayName());
        strengthLabel.setForeground(result.getLevel().getColor());

        // Update score
        scoreLabel.setText(result.getScore() + " / 100");
        scoreLabel.setForeground(result.getLevel().getColor());

        // Update strength bar animation target
        int containerWidth = strengthBarContainer.getWidth();
        if (containerWidth <= 0) containerWidth = 440; // fallback before layout
        targetBarWidth = (int) (containerWidth * (result.getScore() / 100.0));
        targetBarColor = result.getLevel().getColor();

        // Update criteria checklist
        updateCriteria(result.getCriteria());

        // Update suggestions
        updateSuggestions(result.getSuggestions());

        // Update hash
        if (password.isEmpty()) {
            hashLabel.setText("—");
        } else {
            hashLabel.setText(PasswordHasher.hashSHA256(password));
        }
    }

    /**
     * Rebuilds the criteria checklist panel with pass/fail indicators.
     */
    private void updateCriteria(List<CriteriaResult> criteria) {
        criteriaPanel.removeAll();
        for (CriteriaResult cr : criteria) {
            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setBackground(BG_CARD);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);

            String icon = cr.isPassed() ? "  \u2705  " : "  \u274C  ";
            JLabel iconLabel = new JLabel(icon);
            iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));

            JLabel descLabel = new JLabel(cr.getDescription());
            descLabel.setFont(FONT_BODY);
            descLabel.setForeground(cr.isPassed() ? PASS_GREEN : TEXT_SECONDARY);

            JLabel pointsLabel = new JLabel("+" + cr.getPoints() + " pts");
            pointsLabel.setFont(FONT_BODY);
            pointsLabel.setForeground(cr.isPassed() ? PASS_GREEN : new Color(80, 82, 100));

            row.add(iconLabel, BorderLayout.WEST);
            row.add(descLabel, BorderLayout.CENTER);
            row.add(pointsLabel, BorderLayout.EAST);

            criteriaPanel.add(row);
            criteriaPanel.add(Box.createVerticalStrut(4));
        }
        criteriaPanel.revalidate();
        criteriaPanel.repaint();
    }

    /**
     * Rebuilds the suggestions panel with improvement tips.
     */
    private void updateSuggestions(List<String> suggestions) {
        suggestionsPanel.removeAll();
        for (String suggestion : suggestions) {
            JLabel label = new JLabel("  \u2192  " + suggestion);
            label.setFont(FONT_BODY);
            label.setForeground(new Color(200, 180, 100));
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            suggestionsPanel.add(label);
            suggestionsPanel.add(Box.createVerticalStrut(4));
        }
        suggestionsPanel.revalidate();
        suggestionsPanel.repaint();
    }

    /**
     * Linearly interpolates between two colors by the given factor.
     */
    private Color interpolateColor(Color from, Color to, float factor) {
        int r = (int) (from.getRed() + (to.getRed() - from.getRed()) * factor);
        int g = (int) (from.getGreen() + (to.getGreen() - from.getGreen()) * factor);
        int b = (int) (from.getBlue() + (to.getBlue() - from.getBlue()) * factor);
        return new Color(clamp(r), clamp(g), clamp(b));
    }

    private int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
