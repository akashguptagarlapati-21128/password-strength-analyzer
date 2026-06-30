import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        // Try to set System Look and Feel for better UI
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Failed to set system look and feel. Falling back to default.");
        }

        SwingUtilities.invokeLater(() -> {
            PasswordAnalyzerGUI gui = new PasswordAnalyzerGUI();
            gui.setVisible(true);
        });
    }
}
