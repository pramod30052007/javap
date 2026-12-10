package hospital.model;

/**
 * Clinical condition classifications for admitted and discharged patients.
 */
public enum PatientCondition {
    NORMAL("Normal"),
    STABLE("Stable"),
    CRITICAL("Critical"),
    RECOVERING("Recovering");

    private final String label;

    PatientCondition(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
