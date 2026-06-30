/**
 * Data class representing the evaluation result of a single password criterion.
 * Each criterion has a name, description, pass/fail status, and point value.
 */
public class CriteriaResult {

    private final String name;
    private final String description;
    private final boolean passed;
    private final int points;

    /**
     * Constructs a CriteriaResult.
     *
     * @param name        short identifier for the criterion
     * @param description human-readable description of the criterion
     * @param passed      whether the password satisfies this criterion
     * @param points      point value awarded when the criterion is met
     */
    public CriteriaResult(String name, String description, boolean passed, int points) {
        this.name = name;
        this.description = description;
        this.passed = passed;
        this.points = points;
    }

    /** Returns the criterion name. */
    public String getName() {
        return name;
    }

    /** Returns the criterion description. */
    public String getDescription() {
        return description;
    }

    /** Returns whether this criterion was satisfied. */
    public boolean isPassed() {
        return passed;
    }

    /** Returns the point value for this criterion. */
    public int getPoints() {
        return points;
    }
}
