import javax.swing.*;

/**
 * Entry point for the Password Strength Analyzer application.
 * Sets the Swing look-and-feel and launches the GUI on the Event Dispatch Thread.
 */
public class PasswordAnalyzerApp {

    public static void main(String[] args) {
        // Use the system look and feel for native integration
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default L&F if system L&F is unavailable
        }

        // Enable anti-aliased text rendering
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // Launch GUI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            PasswordAnalyzerGUI gui = new PasswordAnalyzerGUI();
            gui.setVisible(true);
        });
    }
}
