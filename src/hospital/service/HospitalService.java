package hospital.service;

import hospital.model.Admission;
import hospital.model.AdmissionStatus;
import hospital.model.Bed;
import hospital.model.ConditionRecord;
import hospital.model.Doctor;
import hospital.model.DoctorPatientSummary;
import hospital.model.Gender;
import hospital.model.Patient;
import hospital.model.PatientCondition;
import hospital.model.TreatmentRecord;
import hospital.model.Ward;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * In-memory service managing patients, wards, beds, doctors, admissions, conditions, treatments, and discharges.
 */
public class HospitalService {
    private final ArrayList<Patient> patients = new ArrayList<>();
    private final ArrayList<Doctor> doctors = new ArrayList<>();
    private final ArrayList<Ward> wards = new ArrayList<>();
    private final ArrayList<Admission> admissions = new ArrayList<>();
    private final ArrayList<TreatmentRecord> allTreatmentRecords = new ArrayList<>();

    private int nextPatientSeq = 1001;
    private int nextDoctorSeq = 101;
    private int nextAdmissionSeq = 5001;
    private int nextConditionSeq = 1;
    private int nextTreatmentSeq = 1;

    public HospitalService() {
        seedSampleData();
    }

    public String previewNextPatientId() {
        return "PAT-" + nextPatientSeq;
    }

    public String previewNextDoctorId() {
        return "DOC-" + nextDoctorSeq;
    }

    public String previewNextAdmissionId() {
        return "ADM-" + nextAdmissionSeq;
    }

    public Patient registerPatient(
            String name,
            int age,
            Gender gender,
            String contactNumber,
            String address,
            String emergencyContactName,
            String emergencyContactNumber) {
        String cleanName = requireNonBlank(name, "Patient name is required.");
        if (age < 0 || age > 130) {
            throw new IllegalArgumentException("Age must be between 0 and 130.");
        }
        if (gender == null) {
            throw new IllegalArgumentException("Gender selection is required.");
        }
        String cleanPhone = requireValidPhone(contactNumber, "Contact number must contain 7 to 15 digits.");
        String cleanAddress = requireNonBlank(address, "Address is required.");
        String cleanEmgName = requireNonBlank(emergencyContactName, "Emergency contact name is required.");
        String cleanEmgPhone = requireValidPhone(
                emergencyContactNumber, "Emergency contact number must contain 7 to 15 digits.");

        String id = "PAT-" + nextPatientSeq++;
        Patient patient = new Patient(
                id,
                cleanName,
                age,
                gender,
                cleanPhone,
                cleanAddress,
                cleanEmgName,
                cleanEmgPhone,
                LocalDate.now());
        patients.add(patient);
        return patient;
    }

    public Ward addWard(String wardNumber, String wardName, String department, int capacity) {
        String cleanWardNo = requireNonBlank(wardNumber, "Ward number is required.").toUpperCase();
        for (Ward existing : wards) {
            if (existing.getWardNumber().equalsIgnoreCase(cleanWardNo)) {
                throw new IllegalArgumentException("Ward number " + cleanWardNo + " already exists.");
            }
        }
        String cleanWardName = requireNonBlank(wardName, "Ward name is required.");
        String cleanDept = requireNonBlank(department, "Department is required.");
        if (capacity < 1 || capacity > 50) {
            throw new IllegalArgumentException("Bed capacity must be between 1 and 50.");
        }
        Ward ward = new Ward(cleanWardNo, cleanWardName, cleanDept, capacity);
        wards.add(ward);
        return ward;
    }

    public Doctor addDoctor(String customDoctorId, String name, String specialization, String contactNumber) {
        String cleanName = requireNonBlank(name, "Doctor name is required.");
        String cleanSpec = requireNonBlank(specialization, "Specialization is required.");
        String cleanPhone = requireValidPhone(contactNumber, "Doctor contact number must contain 7 to 15 digits.");

        String doctorId;
        if (customDoctorId == null || customDoctorId.trim().isEmpty()) {
            doctorId = "DOC-" + nextDoctorSeq++;
        } else {
            doctorId = customDoctorId.trim().toUpperCase();
            for (Doctor existing : doctors) {
                if (existing.getDoctorId().equalsIgnoreCase(doctorId)) {
                    throw new IllegalArgumentException("Doctor ID " + doctorId + " already exists.");
                }
            }
        }

        Doctor doctor = new Doctor(doctorId, cleanName, cleanSpec, cleanPhone);
        doctors.add(doctor);
        return doctor;
    }

    public Admission admitPatient(
            Patient patient,
            Ward ward,
            Bed bed,
            Doctor doctor,
            LocalDate admissionDate,
            String reasonForAdmission,
            PatientCondition initialCondition) {
        if (patient == null) {
            throw new IllegalArgumentException("Please select a registered patient.");
        }
        if (isPatientCurrentlyAdmitted(patient)) {
            throw new IllegalStateException(
                    "Patient " + patient.getName() + " (" + patient.getPatientId() + ") is already admitted.");
        }
        if (ward == null) {
            throw new IllegalArgumentException("Please select a ward.");
        }
        if (bed == null) {
            throw new IllegalArgumentException("Please select a bed.");
        }
        if (!ward.getBeds().contains(bed)) {
            throw new IllegalArgumentException("Selected bed does not belong to ward " + ward.getWardNumber() + ".");
        }
        if (bed.isOccupied()) {
            throw new IllegalStateException(
                    "Bed " + bed.getBedNumber() + " in ward " + ward.getWardNumber() + " is already occupied.");
        }
        if (doctor == null) {
            throw new IllegalArgumentException("Please select a responsible doctor.");
        }
        if (admissionDate == null) {
            throw new IllegalArgumentException("Admission date is required.");
        }
        String cleanReason = requireNonBlank(reasonForAdmission, "Reason for admission is required.");
        PatientCondition condition = initialCondition != null ? initialCondition : PatientCondition.STABLE;

        String admissionId = "ADM-" + nextAdmissionSeq++;
        Admission admission = new Admission(
                admissionId, patient, ward, bed, doctor, admissionDate, cleanReason, condition);
        bed.assignAdmission(admissionId);

        ConditionRecord initialRecord = new ConditionRecord(
                "CND-" + nextConditionSeq++,
                admissionId,
                patient.getPatientId(),
                condition,
                admissionDate.atTime(9, 30),
                "Initial assessment on admission: " + cleanReason,
                doctor.getName());
        admission.getConditionHistory().add(initialRecord);
        admissions.add(admission);
        return admission;
    }

    public void reassignDoctor(Admission admission, Doctor newDoctor) {
        if (admission == null) {
            throw new IllegalArgumentException("Please select an admission record.");
        }
        if (!admission.isAdmitted()) {
            throw new IllegalStateException("Cannot reassign doctor for a discharged patient.");
        }
        if (newDoctor == null) {
            throw new IllegalArgumentException("Please select a doctor to assign.");
        }
        admission.setDoctor(newDoctor);
    }

    public ConditionRecord updatePatientCondition(
            Admission admission,
            PatientCondition newCondition,
            String notes,
            String recordedBy) {
        return updatePatientConditionAt(admission, newCondition, notes, recordedBy, LocalDateTime.now());
    }

    private ConditionRecord updatePatientConditionAt(
            Admission admission,
            PatientCondition newCondition,
            String notes,
            String recordedBy,
            LocalDateTime timestamp) {
        if (admission == null) {
            throw new IllegalArgumentException("Please select an admitted patient.");
        }
        if (!admission.isAdmitted()) {
            throw new IllegalStateException("Condition can only be updated for currently admitted patients.");
        }
        if (newCondition == null) {
            throw new IllegalArgumentException("Please select the new patient condition.");
        }
        String cleanNotes = (notes == null || notes.trim().isEmpty())
                ? "Routine clinical observation updated to " + newCondition.getLabel()
                : notes.trim();
        String staff = (recordedBy == null || recordedBy.trim().isEmpty())
                ? admission.getDoctorName()
                : recordedBy.trim();

        admission.setCurrentCondition(newCondition);
        ConditionRecord record = new ConditionRecord(
                "CND-" + nextConditionSeq++,
                admission.getAdmissionId(),
                admission.getPatientId(),
                newCondition,
                timestamp,
                cleanNotes,
                staff);
        admission.getConditionHistory().add(record);
        return record;
    }

    public TreatmentRecord addTreatmentRecord(
            Admission admission,
            Doctor doctor,
            String diagnosis,
            String medicinesAndTreatment,
            LocalDate treatmentDate,
            String doctorRemarks) {
        if (admission == null) {
            throw new IllegalArgumentException("Please select an inpatient admission.");
        }
        Doctor responsible = doctor != null ? doctor : admission.getDoctor();
        String cleanDiagnosis = requireNonBlank(diagnosis, "Diagnosis is required.");
        String cleanMedicines = requireNonBlank(medicinesAndTreatment, "Medicines and treatment details are required.");
        if (treatmentDate == null) {
            throw new IllegalArgumentException("Treatment date is required.");
        }
        if (treatmentDate.isBefore(admission.getAdmissionDate())) {
            throw new IllegalArgumentException("Treatment date cannot be earlier than the admission date.");
        }
        String cleanRemarks = (doctorRemarks == null || doctorRemarks.trim().isEmpty())
                ? "No additional remarks."
                : doctorRemarks.trim();

        TreatmentRecord record = new TreatmentRecord(
                "TRT-" + nextTreatmentSeq++,
                admission.getAdmissionId(),
                admission.getPatientId(),
                admission.getPatientName(),
                responsible.getDoctorId(),
                responsible.getName(),
                cleanDiagnosis,
                cleanMedicines,
                treatmentDate,
                cleanRemarks);
        admission.getTreatmentHistory().add(record);
        allTreatmentRecords.add(record);
        return record;
    }

    public void dischargePatient(
            Admission admission,
            LocalDate dischargeDate,
            PatientCondition finalCondition,
            String dischargeSummary) {
        if (admission == null) {
            throw new IllegalArgumentException("Please select a currently admitted patient to discharge.");
        }
        if (!admission.isAdmitted()) {
            throw new IllegalStateException("This admission is already marked as Discharged.");
        }
        if (dischargeDate == null) {
            throw new IllegalArgumentException("Discharge date is required.");
        }
        if (dischargeDate.isBefore(admission.getAdmissionDate())) {
            throw new IllegalArgumentException("Discharge date cannot be before admission date ("
                    + admission.getAdmissionDate() + ").");
        }
        if (finalCondition == null) {
            throw new IllegalArgumentException("Final patient condition is required.");
        }
        String cleanSummary = requireNonBlank(dischargeSummary, "Discharge summary is required.");

        ConditionRecord finalNote = new ConditionRecord(
                "CND-" + nextConditionSeq++,
                admission.getAdmissionId(),
                admission.getPatientId(),
                finalCondition,
                dischargeDate.atTime(11, 0),
                "Discharge evaluation: " + cleanSummary,
                admission.getDoctorName());
        admission.getConditionHistory().add(finalNote);

        admission.setDischargeDate(dischargeDate);
        admission.setFinalCondition(finalCondition);
        admission.setCurrentCondition(finalCondition);
        admission.setDischargeSummary(cleanSummary);
        admission.setStatus(AdmissionStatus.DISCHARGED);
        admission.getBed().release();
    }

    public boolean isPatientCurrentlyAdmitted(Patient patient) {
        if (patient == null) {
            return false;
        }
        for (Admission admission : admissions) {
            if (admission.isAdmitted() && admission.getPatientId().equals(patient.getPatientId())) {
                return true;
            }
        }
        return false;
    }

    public Admission findAdmissionById(String admissionId) {
        if (admissionId == null) {
            return null;
        }
        for (Admission admission : admissions) {
            if (admission.getAdmissionId().equals(admissionId)) {
                return admission;
            }
        }
        return null;
    }

    public ArrayList<Patient> getPatients() {
        return patients;
    }

    public ArrayList<Patient> getEligiblePatientsForAdmission() {
        ArrayList<Patient> eligible = new ArrayList<>();
        for (Patient patient : patients) {
            if (!isPatientCurrentlyAdmitted(patient)) {
                eligible.add(patient);
            }
        }
        return eligible;
    }

    public ArrayList<Doctor> getDoctors() {
        return doctors;
    }

    public ArrayList<Ward> getWards() {
        return wards;
    }

    public ArrayList<Admission> getAdmissions() {
        return admissions;
    }

    public ArrayList<Admission> getActiveAdmissions() {
        ArrayList<Admission> active = new ArrayList<>();
        for (Admission admission : admissions) {
            if (admission.isAdmitted()) {
                active.add(admission);
            }
        }
        return active;
    }

    public ArrayList<Admission> getDischargedAdmissions() {
        ArrayList<Admission> discharged = new ArrayList<>();
        for (Admission admission : admissions) {
            if (!admission.isAdmitted()) {
                discharged.add(admission);
            }
        }
        return discharged;
    }

    public ArrayList<Admission> getAdmissionsByDoctor(Doctor doctor) {
        ArrayList<Admission> result = new ArrayList<>();
        if (doctor == null) {
            return result;
        }
        for (Admission admission : admissions) {
            if (admission.getDoctor().getDoctorId().equals(doctor.getDoctorId())) {
                result.add(admission);
            }
        }
        return result;
    }

    public ArrayList<TreatmentRecord> getAllTreatmentRecords() {
        return allTreatmentRecords;
    }

    public int getTotalRegisteredPatients() {
        return patients.size();
    }

    public int getTotalAdmittedPatients() {
        return getActiveAdmissions().size();
    }

    public int getTotalDischargedPatients() {
        return getDischargedAdmissions().size();
    }

    public int getTotalWards() {
        return wards.size();
    }

    public int getTotalBedCapacity() {
        int total = 0;
        for (Ward ward : wards) {
            total += ward.getTotalCapacity();
        }
        return total;
    }

    public int getTotalOccupiedBeds() {
        int total = 0;
        for (Ward ward : wards) {
            total += ward.getOccupiedBeds();
        }
        return total;
    }

    public int getTotalAvailableBeds() {
        int total = 0;
        for (Ward ward : wards) {
            total += ward.getAvailableBedsCount();
        }
        return total;
    }

    public int getCriticalPatientCount() {
        int count = 0;
        for (Admission admission : admissions) {
            if (admission.isAdmitted() && admission.getCurrentCondition() == PatientCondition.CRITICAL) {
                count++;
            }
        }
        return count;
    }

    public int getActivePatientCountForDoctor(Doctor doctor) {
        int count = 0;
        for (Admission admission : admissions) {
            if (admission.isAdmitted() && admission.getDoctor().getDoctorId().equals(doctor.getDoctorId())) {
                count++;
            }
        }
        return count;
    }

    public ArrayList<DoctorPatientSummary> getDoctorPatientSummaries() {
        ArrayList<DoctorPatientSummary> summaries = new ArrayList<>();
        for (Doctor doctor : doctors) {
            int active = 0;
            int discharged = 0;
            for (Admission admission : admissions) {
                if (admission.getDoctor().getDoctorId().equals(doctor.getDoctorId())) {
                    if (admission.isAdmitted()) {
                        active++;
                    } else {
                        discharged++;
                    }
                }
            }
            summaries.add(new DoctorPatientSummary(
                    doctor.getDoctorId(),
                    doctor.getName(),
                    doctor.getSpecialization(),
                    active,
                    discharged));
        }
        return summaries;
    }

    private String requireNonBlank(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private String requireValidPhone(String phone, String message) {
        String trimmed = requireNonBlank(phone, message);
        String digitsOnly = trimmed.replaceAll("[^0-9]", "");
        if (digitsOnly.length() < 7 || digitsOnly.length() > 15) {
            throw new IllegalArgumentException(message);
        }
        return trimmed;
    }

    private void seedSampleData() {
        Ward w101 = addWard("W-101", "General Medical Ward", "Internal Medicine", 8);
        Ward w102 = addWard("W-102", "Surgical & Ortho Ward", "General Surgery", 6);
        Ward w201 = addWard("W-201", "Intensive Care Unit (ICU)", "Critical Care", 4);
        Ward w202 = addWard("W-202", "Pediatrics Ward", "Pediatrics", 6);

        Doctor d101 = addDoctor(null, "Dr. Ananya Sharma", "Cardiology & Critical Care", "9845011223");
        Doctor d102 = addDoctor(null, "Dr. Rajesh Nair", "General Medicine", "9845022334");
        Doctor d103 = addDoctor(null, "Dr. Vikram Patel", "Orthopedic Surgery", "9845033445");
        Doctor d104 = addDoctor(null, "Dr. Meera Krishnan", "Pediatrics", "9845044556");

        Patient p1 = registerPatient(
                "Aarav Kulkarni", 58, Gender.MALE, "9880112233",
                "42 MG Road, Indiranagar, Bengaluru", "Sunita Kulkarni", "9880112244");
        Patient p2 = registerPatient(
                "Priya Deshmukh", 34, Gender.FEMALE, "9880223344",
                "18 Jayanagar 4th Block, Bengaluru", "Rohan Deshmukh", "9880223355");
        Patient p3 = registerPatient(
                "Mohammed Irfan", 67, Gender.MALE, "9880334455",
                "77 Frazer Town, Bengaluru", "Ayesha Begum", "9880334466");
        Patient p4 = registerPatient(
                "Kavya Menon", 9, Gender.FEMALE, "9880445566",
                "12 Koramangala 6th Block, Bengaluru", "Suresh Menon", "9880445577");
        Patient p5 = registerPatient(
                "Sandeep Verma", 45, Gender.MALE, "9880556677",
                "90 Whitefield Main Rd, Bengaluru", "Neha Verma", "9880556688");
        Patient p6 = registerPatient(
                "Lakshmi Narayanan", 51, Gender.FEMALE, "9880667788",
                "5 Malleshwaram 8th Cross, Bengaluru", "Karthik Narayanan", "9880667799");
        registerPatient(
                "Devansh Rao", 29, Gender.MALE, "9880778899",
                "31 HSR Layout Sector 2, Bengaluru", "Anjali Rao", "9880778800");

        LocalDate today = LocalDate.now();

        Admission a1 = admitPatient(
                p1, w201, w201.getBeds().get(0), d101,
                today.minusDays(4), "Acute coronary syndrome & chest pain", PatientCondition.CRITICAL);
        updatePatientConditionAt(
                a1, PatientCondition.CRITICAL,
                "Continuous ECG and troponin monitoring in ICU; on IV nitroglycerin.",
                d101.getName(), today.minusDays(2).atTime(14, 15));
        addTreatmentRecord(
                a1, d101, "Acute Myocardial Ischemia",
                "Aspirin 150mg, Clopidogrel 75mg, IV Heparin, Oxygen 4L/min",
                today.minusDays(4), "Strict bed rest; repeat echocardiogram scheduled.");
        addTreatmentRecord(
                a1, d101, "Stabilizing Cardiac Rhythm",
                "Atorvastatin 40mg OD, Metoprolol 25mg BD, Cardiac Monitoring",
                today.minusDays(1), "Hemodynamics improving; remain in ICU 24 more hours.");

        Admission a2 = admitPatient(
                p2, w102, w102.getBeds().get(0), d103,
                today.minusDays(5), "Right tibia fracture post-road accident", PatientCondition.STABLE);
        updatePatientConditionAt(
                a2, PatientCondition.RECOVERING,
                "Post-operative ORIF recovery satisfactory; minimal swelling.",
                d103.getName(), today.minusDays(1).atTime(10, 45));
        addTreatmentRecord(
                a2, d103, "Closed Fracture Right Tibia",
                "Cefuroxime 1.5g IV BD, Paracetamol 650mg TDS, Limb Elevation",
                today.minusDays(4), "Physiotherapy consultation initiated.");

        Admission a3 = admitPatient(
                p3, w201, w201.getBeds().get(1), d101,
                today.minusDays(2), "Severe respiratory distress & COPD exacerbation", PatientCondition.CRITICAL);
        addTreatmentRecord(
                a3, d101, "Acute COPD Exacerbation",
                "BiPAP Support, Nebulized Salbutamol + Ipratropium q4h, Hydrocortisone 100mg IV",
                today.minusDays(2), "Close ABG monitoring every 6 hours.");

        Admission a4 = admitPatient(
                p4, w202, w202.getBeds().get(0), d104,
                today.minusDays(3), "High-grade dengue fever with dehydration", PatientCondition.STABLE);
        updatePatientConditionAt(
                a4, PatientCondition.RECOVERING,
                "Platelet count rising from 68,000 to 112,000; afebrile for 18 hours.",
                d104.getName(), today.atTime(8, 30));
        addTreatmentRecord(
                a4, d104, "Dengue Fever without Warning Signs",
                "IV Ringer Lactate maintenance, Oral Hydration, Paracetamol PRN",
                today.minusDays(2), "Continue daily CBC monitoring.");

        Admission a5 = admitPatient(
                p5, w101, w101.getBeds().get(0), d102,
                today.minusDays(3), "Uncontrolled hyperglycemia and urinary tract infection", PatientCondition.NORMAL);
        addTreatmentRecord(
                a5, d102, "Type 2 Diabetes Mellitus with UTI",
                "Inj. Insulin Actrapid sliding scale, Ceftriaxone 1g IV BD",
                today.minusDays(2), "Fasting blood sugar trending down to 132 mg/dL.");

        Admission a6 = admitPatient(
                p6, w101, w101.getBeds().get(1), d102,
                today.minusDays(7), "Community-acquired pneumonia", PatientCondition.STABLE);
        addTreatmentRecord(
                a6, d102, "Right Lower Lobe Pneumonia",
                "Amoxicillin-Clavulanate 1.2g IV BD, Azithromycin 500mg OD",
                today.minusDays(6), "Good response to antibiotic therapy.");
        dischargePatient(
                a6, today.minusDays(1), PatientCondition.NORMAL,
                "Afebrile for 48 hours, SpO2 98% on room air. Advised oral antibiotics for 5 days and follow-up in 1 week.");
    }
}
