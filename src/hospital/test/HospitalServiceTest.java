package hospital.test;

import hospital.model.Admission;
import hospital.model.AdmissionStatus;
import hospital.model.Bed;
import hospital.model.Doctor;
import hospital.model.Gender;
import hospital.model.Patient;
import hospital.model.PatientCondition;
import hospital.model.TreatmentRecord;
import hospital.model.Ward;
import hospital.service.HospitalService;

import java.time.LocalDate;

/**
 * Pure Java verification suite for all Hospital Inpatient Management System modules.
 */
public class HospitalServiceTest {
    private static int passed = 0;

    private static void check(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError("FAILED: " + label);
        }
        passed++;
        System.out.println("[PASS] " + label);
    }

    public static void main(String[] args) {
        HospitalService service = new HospitalService();

        // 1. Verify seeded dashboard metrics
        check(service.getTotalRegisteredPatients() == 7, "Seeded registered patients = 7");
        check(service.getTotalAdmittedPatients() == 5, "Seeded currently admitted = 5");
        check(service.getTotalDischargedPatients() == 1, "Seeded discharged patients = 1");
        check(service.getTotalWards() == 4, "Seeded wards = 4");
        check(service.getTotalBedCapacity() == 24, "Seeded total bed capacity = 24");
        check(service.getTotalOccupiedBeds() == 5, "Seeded occupied beds = 5");
        check(service.getTotalAvailableBeds() == 19, "Seeded available beds = 19");
        check(service.getCriticalPatientCount() == 2, "Seeded critical patients = 2");

        // 2. Patient registration & validation
        Patient newPatient = service.registerPatient(
                "Ritu Agarwal", 31, Gender.FEMALE, "9900112233",
                "15 Residency Road, Bengaluru", "Amit Agarwal", "9900112244");
        check("PAT-1008".equals(newPatient.getPatientId()), "Auto-generated Patient ID PAT-1008");
        check(service.getTotalRegisteredPatients() == 8, "Registered count incremented to 8");

        boolean rejectedInvalidAge = false;
        try {
            service.registerPatient("Bad Age", 160, Gender.MALE, "9900112233", "Addr", "Emg", "9900112244");
        } catch (IllegalArgumentException ex) {
            rejectedInvalidAge = true;
        }
        check(rejectedInvalidAge, "Validation rejects invalid age > 130");

        // 3. Ward creation & occupied bed prevention
        Ward newWard = service.addWard("W-301", "Cardiology Recovery", "Cardiology", 3);
        check(newWard.getTotalCapacity() == 3 && newWard.getAvailableBedsCount() == 3, "Created ward W-301 with 3 beds");

        Ward icu = service.getWards().get(2); // W-201 ICU
        Bed occupiedIcuBed = icu.getBeds().get(0); // Occupied by PAT-1001
        Doctor doc = service.getDoctors().get(0);

        boolean preventedOccupiedBed = false;
        try {
            service.admitPatient(
                    newPatient, icu, occupiedIcuBed, doc,
                    LocalDate.now(), "Observation", PatientCondition.STABLE);
        } catch (IllegalStateException ex) {
            preventedOccupiedBed = true;
        }
        check(preventedOccupiedBed, "Occupied bed cannot be assigned to another patient");

        // 4. Valid admission & double-admission prevention
        Bed freeBed = newWard.getBeds().get(0);
        Admission adm = service.admitPatient(
                newPatient, newWard, freeBed, doc,
                LocalDate.now(), "Post-arrhythmia monitoring", PatientCondition.STABLE);
        check(adm.isAdmitted() && freeBed.isOccupied(), "Patient admitted and bed marked occupied");

        boolean preventedDoubleAdmission = false;
        try {
            service.admitPatient(
                    newPatient, newWard, newWard.getBeds().get(1), doc,
                    LocalDate.now(), "Duplicate", PatientCondition.NORMAL);
        } catch (IllegalStateException ex) {
            preventedDoubleAdmission = true;
        }
        check(preventedDoubleAdmission, "Duplicate active admission prevented for already admitted patient");

        // 5. Doctor management & reassignment
        Doctor newDoc = service.addDoctor(null, "Dr. Nitin Joshi", "Electrophysiology", "9845099887");
        service.reassignDoctor(adm, newDoc);
        check(adm.getDoctor().getDoctorId().equals(newDoc.getDoctorId()), "Doctor reassigned to admitted patient");
        check(service.getActivePatientCountForDoctor(newDoc) == 1, "Doctor active patient count = 1");

        // 6. Condition monitoring & history
        int initialHistorySize = adm.getConditionHistory().size();
        service.updatePatientCondition(adm, PatientCondition.CRITICAL, "Sudden tachycardia", newDoc.getName());
        check(adm.getCurrentCondition() == PatientCondition.CRITICAL, "Condition updated to Critical");
        check(adm.getConditionHistory().size() == initialHistorySize + 1, "Condition history recorded");
        check(service.getCriticalPatientCount() == 3, "Critical count increased to 3");

        // 7. Treatment history
        TreatmentRecord trt = service.addTreatmentRecord(
                adm, newDoc, "Atrial Tachycardia",
                "Metoprolol 50mg PO, Continuous Telemetry", LocalDate.now(), "Monitor heart rate q2h");
        check(adm.getTreatmentHistory().size() == 1 && service.getAllTreatmentRecords().contains(trt),
                "Treatment record added to admission and global history");

        // 8. Discharge management & bed release
        service.dischargePatient(
                adm, LocalDate.now(), PatientCondition.RECOVERING,
                "Rhythm stabilized; discharged on oral beta-blocker with 1-week cardiology review.");
        check(adm.getStatus() == AdmissionStatus.DISCHARGED, "Admission status updated to Discharged");
        check(!freeBed.isOccupied() && newWard.getAvailableBedsCount() == 3,
                "Discharged bed released and available again");
        check(service.getCriticalPatientCount() == 2, "Critical count returned to 2 after discharge");

        System.out.println("ALL " + passed + " TESTS PASSED.");
    }
}
