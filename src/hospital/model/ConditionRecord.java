package hospital.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Stores a timestamped clinical condition observation for an admitted patient.
 */
public class ConditionRecord {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final String recordId;
    private final String admissionId;
    private final String patientId;
    private final PatientCondition condition;
    private final LocalDateTime recordedAt;
    private final String notes;
    private final String recordedBy;

    public ConditionRecord(
            String recordId,
            String admissionId,
            String patientId,
            PatientCondition condition,
            LocalDateTime recordedAt,
            String notes,
            String recordedBy) {
        this.recordId = recordId;
        this.admissionId = admissionId;
        this.patientId = patientId;
        this.condition = condition;
        this.recordedAt = recordedAt;
        this.notes = notes;
        this.recordedBy = recordedBy;
    }

    public String getRecordId() {
        return recordId;
    }

    public String getAdmissionId() {
        return admissionId;
    }

    public String getPatientId() {
        return patientId;
    }

    public PatientCondition getCondition() {
        return condition;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public String getFormattedTimestamp() {
        return recordedAt.format(FORMATTER);
    }

    public String getNotes() {
        return notes;
    }

    public String getRecordedBy() {
        return recordedBy;
    }
}
