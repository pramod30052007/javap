package hospital.model;

import java.time.LocalDate;

/**
 * Represents a medical treatment entry recorded for an inpatient admission.
 */
public class TreatmentRecord {
    private final String treatmentId;
    private final String admissionId;
    private final String patientId;
    private final String patientName;
    private final String doctorId;
    private final String doctorName;
    private final String diagnosis;
    private final String medicinesAndTreatment;
    private final LocalDate treatmentDate;
    private final String doctorRemarks;

    public TreatmentRecord(
            String treatmentId,
            String admissionId,
            String patientId,
            String patientName,
            String doctorId,
            String doctorName,
            String diagnosis,
            String medicinesAndTreatment,
            LocalDate treatmentDate,
            String doctorRemarks) {
        this.treatmentId = treatmentId;
        this.admissionId = admissionId;
        this.patientId = patientId;
        this.patientName = patientName;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.diagnosis = diagnosis;
        this.medicinesAndTreatment = medicinesAndTreatment;
        this.treatmentDate = treatmentDate;
        this.doctorRemarks = doctorRemarks;
    }

    public String getTreatmentId() {
        return treatmentId;
    }

    public String getAdmissionId() {
        return admissionId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public String getMedicinesAndTreatment() {
        return medicinesAndTreatment;
    }

    public LocalDate getTreatmentDate() {
        return treatmentDate;
    }

    public String getDoctorRemarks() {
        return doctorRemarks;
    }
}
