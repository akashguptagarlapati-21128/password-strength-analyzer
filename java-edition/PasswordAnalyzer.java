import java.util.ArrayList;
import java.util.List;

public class PasswordAnalyzer {
    public enum Strength {
        WEAK, MEDIUM, STRONG
    }

    public static class Result {
        public Strength strength;
        public List<String> suggestions;

        public Result(Strength strength, List<String> suggestions) {
            this.strength = strength;
            this.suggestions = suggestions;
        }
    }

    public static Result analyze(String password) {
        List<String> suggestions = new ArrayList<>();
        int score = 0;

        if (password == null || password.isEmpty()) {
            suggestions.add("Password cannot be empty.");
            return new Result(Strength.WEAK, suggestions);
        }

        if (password.length() >= 8) {
            score++;
        } else {
            suggestions.add("Use at least 8 characters.");
        }

        if (password.matches(".*[A-Z].*")) {
            score++;
        } else {
            suggestions.add("Add at least one uppercase letter.");
        }

        if (password.matches(".*[a-z].*")) {
            score++;
        } else {
            suggestions.add("Add at least one lowercase letter.");
        }

        if (password.matches(".*\\d.*")) {
            score++;
        } else {
            suggestions.add("Include at least one number.");
        }

        if (password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
            score++;
        } else {
            suggestions.add("Include at least one special character.");
        }

        Strength strength;
        if (score <= 2) {
            strength = Strength.WEAK;
        } else if (score <= 4) {
            strength = Strength.MEDIUM;
        } else {
            strength = Strength.STRONG;
        }

        if (strength == Strength.STRONG) {
            suggestions.add("Great job! This is a strong password.");
        }

        return new Result(strength, suggestions);
    }
}
