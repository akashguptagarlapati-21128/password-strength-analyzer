import java.util.List;

/**
 * Data class holding the complete result of a password strength analysis.
 * Includes the overall score, strength level, per-criterion results,
 * and actionable improvement suggestions.
 */
public class AnalysisResult {

    private final int score;
    private final StrengthLevel level;
    private final List<CriteriaResult> criteria;
    private final List<String> suggestions;

    /**
     * Constructs an AnalysisResult.
     *
     * @param score       the overall strength score (0–100)
     * @param level       the classified strength level
     * @param criteria    list of individual criterion results
     * @param suggestions list of improvement suggestions for failed criteria
     */
    public AnalysisResult(int score, StrengthLevel level,
                          List<CriteriaResult> criteria,
                          List<String> suggestions) {
        this.score = score;
        this.level = level;
        this.criteria = criteria;
        this.suggestions = suggestions;
    }

    /** Returns the overall strength score (0–100). */
    public int getScore() {
        return score;
    }

    /** Returns the classified strength level. */
    public StrengthLevel getLevel() {
        return level;
    }

    /** Returns the list of per-criterion evaluation results. */
    public List<CriteriaResult> getCriteria() {
        return criteria;
    }

    /** Returns improvement suggestions for the user. */
    public List<String> getSuggestions() {
        return suggestions;
    }
}
