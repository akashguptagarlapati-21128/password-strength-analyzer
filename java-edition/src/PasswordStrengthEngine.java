import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Core engine that evaluates password strength against 8 weighted criteria.
 * Returns an AnalysisResult containing the score (0–100), strength level,
 * per-criterion pass/fail details, and actionable improvement suggestions.
 */
public class PasswordStrengthEngine {

    // Common weak patterns to detect
    private static final List<String> COMMON_PATTERNS = Arrays.asList(
        "123456", "password", "qwerty", "abc123", "letmein", "admin",
        "welcome", "monkey", "master", "dragon", "login", "princess",
        "1234", "12345", "123456789", "abcdef", "111111", "000000",
        "iloveyou", "sunshine", "passw0rd", "shadow", "trustno1"
    );

    // Characters used for generating strong passwords
    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String SPECIAL = "!@#$%^&*()-_=+[]{}|;:',.<>?/~`";

    /**
     * Analyzes the given password against all strength criteria.
     *
     * @param password the password string to evaluate
     * @return an AnalysisResult with score, level, criteria details, and suggestions
     */
    public AnalysisResult analyze(String password) {
        List<CriteriaResult> criteria = new ArrayList<>();
        List<String> suggestions = new ArrayList<>();
        int totalScore = 0;

        if (password == null || password.isEmpty()) {
            // Return a zero-score result for empty input
            criteria.add(new CriteriaResult("length_min", "At least 8 characters", false, 15));
            criteria.add(new CriteriaResult("length_good", "At least 12 characters (bonus)", false, 10));
            criteria.add(new CriteriaResult("uppercase", "Contains uppercase letters (A-Z)", false, 15));
            criteria.add(new CriteriaResult("lowercase", "Contains lowercase letters (a-z)", false, 15));
            criteria.add(new CriteriaResult("digits", "Contains numeric digits (0-9)", false, 15));
            criteria.add(new CriteriaResult("special", "Contains special characters (!@#$%…)", false, 20));
            criteria.add(new CriteriaResult("no_common", "No common password patterns", false, 5));
            criteria.add(new CriteriaResult("no_repeat", "No excessive repeating characters", false, 5));
            suggestions.add("Enter a password to begin analysis.");
            return new AnalysisResult(0, StrengthLevel.VERY_WEAK, criteria, suggestions);
        }

        // --- Criterion 1: Minimum length (>= 8 chars) — 15 points ---
        boolean hasMinLength = password.length() >= 8;
        criteria.add(new CriteriaResult("length_min", "At least 8 characters", hasMinLength, 15));
        if (hasMinLength) {
            totalScore += 15;
        } else {
            suggestions.add("Make your password at least 8 characters long.");
        }

        // --- Criterion 2: Good length (>= 12 chars) — 10 points ---
        boolean hasGoodLength = password.length() >= 12;
        criteria.add(new CriteriaResult("length_good", "At least 12 characters (bonus)", hasGoodLength, 10));
        if (hasGoodLength) {
            totalScore += 10;
        } else if (hasMinLength) {
            suggestions.add("Consider making your password 12+ characters for extra security.");
        }

        // --- Criterion 3: Uppercase letters — 15 points ---
        boolean hasUpper = Pattern.compile("[A-Z]").matcher(password).find();
        criteria.add(new CriteriaResult("uppercase", "Contains uppercase letters (A-Z)", hasUpper, 15));
        if (hasUpper) {
            totalScore += 15;
        } else {
            suggestions.add("Add at least one uppercase letter (A-Z).");
        }

        // --- Criterion 4: Lowercase letters — 15 points ---
        boolean hasLower = Pattern.compile("[a-z]").matcher(password).find();
        criteria.add(new CriteriaResult("lowercase", "Contains lowercase letters (a-z)", hasLower, 15));
        if (hasLower) {
            totalScore += 15;
        } else {
            suggestions.add("Add at least one lowercase letter (a-z).");
        }

        // --- Criterion 5: Numeric digits — 15 points ---
        boolean hasDigit = Pattern.compile("[0-9]").matcher(password).find();
        criteria.add(new CriteriaResult("digits", "Contains numeric digits (0-9)", hasDigit, 15));
        if (hasDigit) {
            totalScore += 15;
        } else {
            suggestions.add("Include at least one numeric digit (0-9).");
        }

        // --- Criterion 6: Special characters — 20 points ---
        boolean hasSpecial = Pattern.compile("[^a-zA-Z0-9]").matcher(password).find();
        criteria.add(new CriteriaResult("special", "Contains special characters (!@#$%…)", hasSpecial, 20));
        if (hasSpecial) {
            totalScore += 20;
        } else {
            suggestions.add("Add special characters like !@#$%^&* for maximum strength.");
        }

        // --- Criterion 7: No common patterns — 5 points ---
        boolean noCommon = checkNoCommonPatterns(password);
        criteria.add(new CriteriaResult("no_common", "No common password patterns", noCommon, 5));
        if (noCommon) {
            totalScore += 5;
        } else {
            suggestions.add("Avoid common passwords and predictable patterns (e.g., '123456', 'password').");
        }

        // --- Criterion 8: No excessive repeating characters — 5 points ---
        boolean noRepeat = checkNoRepeatingChars(password);
        criteria.add(new CriteriaResult("no_repeat", "No excessive repeating characters", noRepeat, 5));
        if (noRepeat) {
            totalScore += 5;
        } else {
            suggestions.add("Avoid repeating the same character three or more times in a row (e.g., 'aaa').");
        }

        // Clamp score to 0–100
        totalScore = Math.max(0, Math.min(100, totalScore));

        // Determine strength level
        StrengthLevel level = StrengthLevel.fromScore(totalScore);

        // Add a congratulatory message for strong passwords
        if (suggestions.isEmpty()) {
            suggestions.add("Excellent! Your password meets all strength criteria. \uD83D\uDD12");
        }

        return new AnalysisResult(totalScore, level, criteria, suggestions);
    }

    /**
     * Checks if the password contains any common weak patterns.
     */
    private boolean checkNoCommonPatterns(String password) {
        String lower = password.toLowerCase();
        for (String pattern : COMMON_PATTERNS) {
            if (lower.contains(pattern)) {
                return false;
            }
        }
        // Check for sequential characters (e.g., abcd, 1234)
        if (hasSequentialChars(lower, 4)) {
            return false;
        }
        return true;
    }

    /**
     * Checks if the string contains a sequential run of characters of the given length.
     */
    private boolean hasSequentialChars(String str, int length) {
        if (str.length() < length) return false;
        for (int i = 0; i <= str.length() - length; i++) {
            boolean ascending = true;
            boolean descending = true;
            for (int j = 1; j < length; j++) {
                if (str.charAt(i + j) != str.charAt(i + j - 1) + 1) ascending = false;
                if (str.charAt(i + j) != str.charAt(i + j - 1) - 1) descending = false;
            }
            if (ascending || descending) return true;
        }
        return false;
    }

    /**
     * Checks that no character is repeated 3 or more times consecutively.
     */
    private boolean checkNoRepeatingChars(String password) {
        for (int i = 0; i < password.length() - 2; i++) {
            if (password.charAt(i) == password.charAt(i + 1)
                && password.charAt(i) == password.charAt(i + 2)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Generates a cryptographically secure random password of the given length.
     * Guarantees at least one character from each category (upper, lower, digit, special).
     *
     * @param length desired password length (minimum 8)
     * @return a randomly generated strong password
     */
    public static String generateStrongPassword(int length) {
        length = Math.max(length, 8);
        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder(length);
        String allChars = UPPER + LOWER + DIGITS + SPECIAL;

        // Ensure at least one from each category
        password.append(UPPER.charAt(random.nextInt(UPPER.length())));
        password.append(LOWER.charAt(random.nextInt(LOWER.length())));
        password.append(DIGITS.charAt(random.nextInt(DIGITS.length())));
        password.append(SPECIAL.charAt(random.nextInt(SPECIAL.length())));

        // Fill the rest randomly
        for (int i = 4; i < length; i++) {
            password.append(allChars.charAt(random.nextInt(allChars.length())));
        }

        // Shuffle the characters using Fisher-Yates
        char[] chars = password.toString().toCharArray();
        for (int i = chars.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            char temp = chars[i];
            chars[i] = chars[j];
            chars[j] = temp;
        }

        return new String(chars);
    }
}
