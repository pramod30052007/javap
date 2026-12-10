package hospital.model;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Links a patient to a ward bed, responsible doctor, clinical conditions, treatments, and discharge details.
 */
public class Admission {
    private final String admissionId;
    private final Patient patient;
    private final Ward ward;
    private final Bed bed;
    private Doctor doctor;
    private final LocalDate admissionDate;
    private final String reasonForAdmission;
    private AdmissionStatus status;
    private PatientCondition currentCondition;
    private LocalDate dischargeDate;
    private PatientCondition finalCondition;
    private String dischargeSummary;
    private final ArrayList<ConditionRecord> conditionHistory;
    private final ArrayList<TreatmentRecord> treatmentHistory;

    public Admission(
            String admissionId,
            Patient patient,
            Ward ward,
            Bed bed,
            Doctor doctor,
            LocalDate admissionDate,
            String reasonForAdmission,
            PatientCondition initialCondition) {
        this.admissionId = admissionId;
        this.patient = patient;
        this.ward = ward;
        this.bed = bed;
        this.doctor = doctor;
        this.admissionDate = admissionDate;
        this.reasonForAdmission = reasonForAdmission;
        this.status = AdmissionStatus.ADMITTED;
        this.currentCondition = initialCondition;
        this.conditionHistory = new ArrayList<>();
        this.treatmentHistory = new ArrayList<>();
    }

    public String getAdmissionId() {
        return admissionId;
    }

    public Patient getPatient() {
        return patient;
    }

    public String getPatientId() {
        return patient.getPatientId();
    }

    public String getPatientName() {
        return patient.getName();
    }

    public Ward getWard() {
        return ward;
    }

    public String getWardNumber() {
        return ward.getWardNumber();
    }

    public Bed getBed() {
        return bed;
    }

    public String getBedNumber() {
        return bed.getBedNumber();
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public void setDoctor(Doctor doctor) {
        this.doctor = doctor;
    }

    public String getDoctorName() {
        return doctor.getName();
    }

    public LocalDate getAdmissionDate() {
        return admissionDate;
    }

    public String getReasonForAdmission() {
        return reasonForAdmission;
    }

    public AdmissionStatus getStatus() {
        return status;
    }

    public void setStatus(AdmissionStatus status) {
        this.status = status;
    }

    public PatientCondition getCurrentCondition() {
        return currentCondition;
    }

    public void setCurrentCondition(PatientCondition currentCondition) {
        this.currentCondition = currentCondition;
    }

    public LocalDate getDischargeDate() {
        return dischargeDate;
    }

    public void setDischargeDate(LocalDate dischargeDate) {
        this.dischargeDate = dischargeDate;
    }

    public PatientCondition getFinalCondition() {
        return finalCondition;
    }

    public void setFinalCondition(PatientCondition finalCondition) {
        this.finalCondition = finalCondition;
    }

    public String getDischargeSummary() {
        return dischargeSummary;
    }

    public void setDischargeSummary(String dischargeSummary) {
        this.dischargeSummary = dischargeSummary;
    }

    public ArrayList<ConditionRecord> getConditionHistory() {
        return conditionHistory;
    }

    public ArrayList<TreatmentRecord> getTreatmentHistory() {
        return treatmentHistory;
    }

    public boolean isAdmitted() {
        return status == AdmissionStatus.ADMITTED;
    }

    @Override
    public String toString() {
        return admissionId + " | " + patient.getName() + " (" + patient.getPatientId() + ") - "
                + ward.getWardNumber() + "/" + bed.getBedNumber() + " [" + status.getLabel() + "]";
    }
}
