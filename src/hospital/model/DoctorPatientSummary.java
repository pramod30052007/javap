package hospital.model;

/**
 * Aggregated patient counts per doctor for dashboard and reporting tables.
 */
public class DoctorPatientSummary {
    private final String doctorId;
    private final String doctorName;
    private final String specialization;
    private final int activePatients;
    private final int dischargedPatients;

    public DoctorPatientSummary(
            String doctorId,
            String doctorName,
            String specialization,
            int activePatients,
            int dischargedPatients) {
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.specialization = specialization;
        this.activePatients = activePatients;
        this.dischargedPatients = dischargedPatients;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public String getSpecialization() {
        return specialization;
    }

    public int getActivePatients() {
        return activePatients;
    }

    public int getDischargedPatients() {
        return dischargedPatients;
    }

    public int getTotalPatients() {
        return activePatients + dischargedPatients;
    }
}
