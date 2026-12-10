package hospital.model;

/**
 * Represents the lifecycle status of a hospital inpatient admission.
 */
public enum AdmissionStatus {
    ADMITTED("Admitted"),
    DISCHARGED("Discharged");

    private final String label;

    AdmissionStatus(String label) {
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
