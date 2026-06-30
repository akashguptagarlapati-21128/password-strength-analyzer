import java.awt.Color;

/**
 * Enum representing the strength level of a password.
 * Each level has a display name and an associated color for GUI rendering.
 */
public enum StrengthLevel {

    VERY_WEAK("Very Weak", new Color(220, 53, 69)),      // Red
    WEAK("Weak", new Color(255, 140, 50)),                // Orange
    MEDIUM("Medium", new Color(255, 205, 60)),            // Yellow
    STRONG("Strong", new Color(100, 200, 100)),           // Light Green
    VERY_STRONG("Very Strong", new Color(40, 185, 100));  // Green

    private final String displayName;
    private final Color color;

    StrengthLevel(String displayName, Color color) {
        this.displayName = displayName;
        this.color = color;
    }

    /**
     * Returns the human-readable display name for this strength level.
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the color associated with this strength level.
     */
    public Color getColor() {
        return color;
    }

    /**
     * Determines the strength level based on a numerical score (0–100).
     *
     * @param score the password strength score
     * @return the corresponding StrengthLevel
     */
    public static StrengthLevel fromScore(int score) {
        if (score <= 20) return VERY_WEAK;
        if (score <= 40) return WEAK;
        if (score <= 60) return MEDIUM;
        if (score <= 80) return STRONG;
        return VERY_STRONG;
    }
}
