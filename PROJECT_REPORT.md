# Hospital Inpatient Management System — Project Report & Documentation

**Project Type:** Desktop Application  
**Language & GUI:** Pure Java (JDK 27) & JavaFX (`javafx.controls`, `javafx.graphics`, `javafx.base`)  
**Storage:** In-Memory Java Collections (`ArrayList`)  
**Launcher:** `run.bat` (or `javac` / `java --enable-native-access=javafx.graphics --module-path javafx-lib --add-modules javafx.controls`)

---

## 1. Project Source Structure

All Java source files reside under `src/hospital/`:

### Domain Models (`hospital.model`)
- `src/hospital/model/Gender.java` — Patient gender enumeration (`Male`, `Female`, `Other`)
- `src/hospital/model/PatientCondition.java` — Clinical condition classification (`Normal`, `Stable`, `Critical`, `Recovering`)
- `src/hospital/model/AdmissionStatus.java` — Admission lifecycle status (`Admitted`, `Discharged`)
- `src/hospital/model/Patient.java` — Registered patient demographics & emergency contact details
- `src/hospital/model/Doctor.java` — Doctor ID, name, specialization, and contact information
- `src/hospital/model/Bed.java` — Individual bed state (`bedNumber`, `wardNumber`, `occupied`, `currentAdmissionId`)
- `src/hospital/model/Ward.java` — Ward container managing bed capacity and `ArrayList<Bed>` availability
- `src/hospital/model/ConditionRecord.java` — Timestamped clinical condition history entry
- `src/hospital/model/TreatmentRecord.java` — Diagnosis, prescribed medicines/treatment, date, and doctor remarks
- `src/hospital/model/Admission.java` — Links patient, ward, bed, doctor, condition history, treatments, and discharge summary
- `src/hospital/model/DoctorPatientSummary.java` — Aggregated doctor-wise active/discharged patient counts

### Service Layer (`hospital.service`)
- `src/hospital/service/HospitalService.java` — Central in-memory business logic, validation, ID generation, bed locking/release, dashboard analytics, and sample dataset seeding

### JavaFX GUI Views (`hospital.ui`)
- `src/hospital/ui/UiTheme.java` — Programmatic pure-JavaFX styling (`Background`, `Border`, `Color`, `Font`, `DropShadow`), KPI cards, badges, and `Alert` dialogs (zero CSS)
- `src/hospital/ui/HospitalLogo.java` — Custom programmatic vector hospital emblem using `Circle`, `Rectangle`, and `StackPane`
- `src/hospital/ui/DashboardView.java` — Module 8: Hospital Dashboard
- `src/hospital/ui/PatientRegistrationView.java` — Module 1: Patient Registration
- `src/hospital/ui/AdmissionView.java` — Module 2: Patient Admission Management
- `src/hospital/ui/WardManagementView.java` — Module 3: Ward & Bed Management
- `src/hospital/ui/DoctorManagementView.java` — Module 4: Doctor Management
- `src/hospital/ui/ConditionMonitoringView.java` — Module 5: Patient Condition Monitoring
- `src/hospital/ui/TreatmentHistoryView.java` — Module 6: Treatment History
- `src/hospital/ui/DischargeManagementView.java` — Module 7: Patient Discharge Management
- `src/hospital/ui/HospitalApp.java` — Main `Application` shell (`BorderPane` with header, sidebar navigation, content area, and live status footer)

### Verification Suite (`hospital.test`)
- `src/hospital/test/HospitalServiceTest.java` — Automated verification of all 8 functional modules (24 assertions)

---

## 2. Explanation of Each JavaFX Component Used

| JavaFX Component | Role in the Application |
|---|---|
| `Application` & `Stage` | Application lifecycle entry point (`HospitalApp.start(Stage)`) managing the primary desktop window (`1280x800`, minimum `1080x700`). |
| `Scene` | Hosts the root `BorderPane` layout tree inside the primary `Stage`. |
| `BorderPane` | Top-level window layout: Top (header & logo), Left (module navigation sidebar), Center (`StackPane` swapping module views), Bottom (live summary footer). |
| `VBox` & `HBox` | Vertical and horizontal container layouts for forms, KPI card rows, toolbars, and side-by-side split tables. |
| `ScrollPane` | Wraps each module screen (`fitToWidth = true`) so forms and tables remain accessible on smaller displays. |
| `StackPane` | Hosts the active module view in the center region and layers the `Circle` + `Rectangle` cross inside `HospitalLogo`. |
| `FlowPane` | Renders the responsive Ward Bed Allocation Map in `WardManagementView` as color-coded bed cards. |
| `Label` | Displays titles, field captions, KPI counts, critical watch banners, and color-coded condition/status pill badges. |
| `Button` | Triggers navigation switches and module actions (Register, Admit, Create Ward, Add/Assign Doctor, Update Condition, Save Treatment, Discharge & Release Bed, Clear/Reset). |
| `TextField` | Captures single-line inputs (names, ages, contact numbers, diagnosis, ward codes, live search queries, read-only auto-IDs). |
| `TextArea` | Captures multi-line text (addresses, admission reasons, clinical observation notes, prescriptions, doctor remarks, discharge summaries). |
| `ComboBox<T>` | Provides constrained drop-down selection for patients, wards, available beds, doctors, gender, conditions, and table filters. |
| `DatePicker` | Calendar widget for selecting admission dates, treatment dates, and discharge dates (`LocalDate`). |
| `TableView<T>` & `TableColumn<S, T>` | Displays structured directories and logs (patients, admissions, wards, doctors, condition history, treatment history, discharged records) with custom `TableCell` badge factories. |
| `Alert` | Modal `INFORMATION` and `ERROR` dialogs confirming operations and reporting validation or business-rule violations (such as occupied bed or invalid age/dates). |
| `Circle`, `Rectangle`, `Region`, `DropShadow` | Programmatic vector logo shapes, KPI accent bars, flexible spacers, and subtle card elevation without external CSS. |

---

## 3. Explanation of All Project Modules

1. **Module 1 — Patient Registration (`PatientRegistrationView`)**  
   Auto-generates sequential patient IDs (`PAT-1001`, `PAT-1002`, ...), validates name, age (`0–130`), gender, 7–15 digit phone numbers, address, and emergency contact details, and displays a searchable/gender-filterable directory indicating whether each patient is currently admitted.
2. **Module 2 — Patient Admission Management (`AdmissionView`)**  
   Allows admitting registered patients who are not already admitted, capturing admission date, ward, available bed (dynamically filtered per ward), responsible doctor, initial condition, and admission reason. Enforces single active admission per patient and prevents assigning occupied beds.
3. **Module 3 — Ward Management (`WardManagementView`)**  
   Displays all wards with total capacity, occupied beds, available beds, and occupancy status; supports creating new wards; and renders a visual bed-allocation grid showing each bed's status and current occupant.
4. **Module 4 — Doctor Management (`DoctorManagementView`)**  
   Supports adding doctors (auto-generated `DOC-101` or custom ID), viewing active patient counts, inspecting the patient roster under any selected doctor, and reassigning responsible doctors to currently admitted patients.
5. **Module 5 — Patient Condition Monitoring (`ConditionMonitoringView`)**  
   Tracks live inpatient condition (`Normal`, `Stable`, `Critical`, `Recovering`), lets staff log condition updates with clinical notes and recorder name, and displays a reverse-chronological `ConditionRecord` audit history.
6. **Module 6 — Treatment History (`TreatmentHistoryView`)**  
   Records diagnoses, prescribed medicines/treatments, treatment date (validated against admission date), and doctor remarks; provides searchable filtering across patients and a detailed preview pane for any selected record.
7. **Module 7 — Patient Discharge Management (`DischargeManagementView`)**  
   Displays the active admission summary, validates discharge date (`>= admissionDate`), records final condition and discharge summary, updates admission status to `Discharged`, and immediately releases the bed so it becomes available for future admissions.
8. **Module 8 — Hospital Dashboard (`DashboardView`)**  
   Presents 8 real-time KPI cards (Registered Patients, Currently Admitted, Discharged Patients, Critical Patients, Hospital Wards, Occupied Beds, Available Beds, Bed Occupancy Rate), a Critical Watch alert banner, a searchable active inpatient table, Doctor-Wise Patient Count table, and Ward Capacity table.

---

## 4. Class Diagram

```mermaid
classDiagram
    class HospitalApp {
        -HospitalService service
        +start(Stage primaryStage)
        -switchView(Button, Node)
        -refreshAllViews()
    }

    class HospitalService {
        -ArrayList~Patient~ patients
        -ArrayList~Doctor~ doctors
        -ArrayList~Ward~ wards
        -ArrayList~Admission~ admissions
        -ArrayList~TreatmentRecord~ allTreatmentRecords
        +registerPatient(...) Patient
        +addWard(...) Ward
        +addDoctor(...) Doctor
        +admitPatient(...) Admission
        +reassignDoctor(Admission, Doctor)
        +updatePatientCondition(...) ConditionRecord
        +addTreatmentRecord(...) TreatmentRecord
        +dischargePatient(...)
        +getDoctorPatientSummaries() ArrayList~DoctorPatientSummary~
    }

    class Patient {
        -String patientId
        -String name
        -int age
        -Gender gender
        -String contactNumber
        -String address
        -String emergencyContactName
        -String emergencyContactNumber
        -LocalDate registrationDate
    }

    class Doctor {
        -String doctorId
        -String name
        -String specialization
        -String contactNumber
    }

    class Ward {
        -String wardNumber
        -String wardName
        -String department
        -ArrayList~Bed~ beds
        +getTotalCapacity() int
        +getOccupiedBeds() int
        +getAvailableBedsCount() int
        +getAvailableBeds() ArrayList~Bed~
    }

    class Bed {
        -String bedNumber
        -String wardNumber
        -boolean occupied
        -String currentAdmissionId
        +assignAdmission(String)
        +release()
    }

    class Admission {
        -String admissionId
        -Patient patient
        -Ward ward
        -Bed bed
        -Doctor doctor
        -LocalDate admissionDate
        -String reasonForAdmission
        -AdmissionStatus status
        -PatientCondition currentCondition
        -LocalDate dischargeDate
        -PatientCondition finalCondition
        -String dischargeSummary
        -ArrayList~ConditionRecord~ conditionHistory
        -ArrayList~TreatmentRecord~ treatmentHistory
    }

    class ConditionRecord {
        -String recordId
        -String admissionId
        -PatientCondition condition
        -LocalDateTime recordedAt
        -String notes
        -String recordedBy
    }

    class TreatmentRecord {
        -String treatmentId
        -String admissionId
        -String diagnosis
        -String medicinesAndTreatment
        -LocalDate treatmentDate
        -String doctorRemarks
    }

    HospitalApp --> HospitalService
    HospitalService o-- Patient
    HospitalService o-- Doctor
    HospitalService o-- Ward
    HospitalService o-- Admission
    Ward "1" *-- "many" Bed
    Admission --> Patient
    Admission --> Ward
    Admission --> Bed
    Admission --> Doctor
    Admission "1" *-- "many" ConditionRecord
    Admission "1" *-- "many" TreatmentRecord
```

---

## 5. Application Workflow

1. **Launch & Seed:** `HospitalApp` initializes `HospitalService`, which populates 4 wards (24 beds), 4 doctors, 7 registered patients, 5 active admissions, 1 discharged admission, and clinical/treatment logs, then displays the **Dashboard**.
2. **Registration:** Staff open **Patient Registration**, enter demographics and emergency contacts, and click **Register Patient** -> system assigns `PAT-1008` and updates the directory and KPI counts.
3. **Admission & Bed Assignment:** Staff open **Patient Admission**, select a non-admitted patient, choose a Ward (which dynamically populates only unoccupied `Bed` objects), choose a Doctor, set admission date, initial condition, and reason -> system creates `ADM-5007` and marks the bed occupied.
4. **Monitoring & Treatment:** Doctors/nurses update patient conditions in **Condition Monitoring** (logging `ConditionRecord` entries) and add diagnoses/prescriptions in **Treatment History** (`TreatmentRecord` entries). Critical patients immediately surface on the Dashboard's Critical Watch banner.
5. **Doctor Workload & Reassignment:** In **Doctor Management**, administrators inspect patients under each doctor or reassign an active inpatient to another specialist.
6. **Discharge & Bed Release:** In **Discharge Management**, staff select an active admission, record discharge date, final condition, and summary, and click **Discharge Patient & Release Bed** -> status becomes `Discharged` and the bed returns to `Available` in Ward Management and Admission forms.

---

## 6. Sample Patient Records (Pre-Loaded in Application)

| Patient ID | Name | Age / Gender | Ward / Bed | Doctor | Condition | Status |
|---|---|---|---|---|---|---|
| `PAT-1001` | Aarav Kulkarni | 58 / Male | `W-201` / `W-201-B01` | Dr. Ananya Sharma | Critical | Admitted |
| `PAT-1002` | Priya Deshmukh | 34 / Female | `W-102` / `W-102-B01` | Dr. Vikram Patel | Recovering | Admitted |
| `PAT-1003` | Mohammed Irfan | 67 / Male | `W-201` / `W-201-B02` | Dr. Ananya Sharma | Critical | Admitted |
| `PAT-1004` | Kavya Menon | 9 / Female | `W-202` / `W-202-B01` | Dr. Meera Krishnan | Recovering | Admitted |
| `PAT-1005` | Sandeep Verma | 45 / Male | `W-101` / `W-101-B01` | Dr. Rajesh Nair | Normal | Admitted |
| `PAT-1006` | Lakshmi Narayanan | 51 / Female | `W-101` / `W-101-B02` (Released) | Dr. Rajesh Nair | Normal (Final) | Discharged |
| `PAT-1007` | Devansh Rao | 29 / Male | Not Admitted | — | — | Registered |

---

## 7. Sample Output (Verified Compilation, Tests & Runtime)

**Compilation & Automated Service Verification (`HospitalServiceTest`):**
```text
ZERO_WARNING_COMPILE_OK
[PASS] Seeded registered patients = 7
[PASS] Seeded currently admitted = 5
[PASS] Seeded discharged patients = 1
[PASS] Seeded wards = 4
[PASS] Seeded total bed capacity = 24
[PASS] Seeded occupied beds = 5
[PASS] Seeded available beds = 19
[PASS] Seeded critical patients = 2
[PASS] Auto-generated Patient ID PAT-1008
[PASS] Registered count incremented to 8
[PASS] Validation rejects invalid age > 130
[PASS] Created ward W-301 with 3 beds
[PASS] Occupied bed cannot be assigned to another patient
[PASS] Patient admitted and bed marked occupied
[PASS] Duplicate active admission prevented for already admitted patient
[PASS] Doctor reassigned to admitted patient
[PASS] Doctor active patient count = 1
[PASS] Condition updated to Critical
[PASS] Condition history recorded
[PASS] Critical count increased to 3
[PASS] Treatment record added to admission and global history
[PASS] Admission status updated to Discharged
[PASS] Discharged bed released and available again
[PASS] Critical count returned to 2 after discharge
ALL 24 TESTS PASSED.
```

**GUI Startup Verification (`HospitalApp`):**
- Launched via `java --enable-native-access=javafx.graphics --module-path javafx-lib --add-modules javafx.controls -cp out hospital.ui.HospitalApp`: `APP_ALIVE_AFTER_3S=True`, `ERR_LINES=0`.
- Live Dashboard displays KPI summary cards (`Registered: 7`, `Admitted: 5`, `Discharged: 1`, `Wards: 4`, `Occupied Beds: 5`, `Available Beds: 19`, `Critical Patients: 2`), Critical Watch banner listing `Aarav Kulkarni (W-201/W-201-B01)` and `Mohammed Irfan (W-201/W-201-B02)`, Doctor-Wise Patient Count table, and Ward Capacity table.

---

## 8. Project Abstract

The **Hospital Inpatient Management System** is a standalone Java and JavaFX desktop application designed to streamline inpatient operations inside a hospital. It centralizes patient registration, ward and bed allocation, doctor assignment, live clinical condition tracking, treatment history logging, and patient discharge processing within a single cohesive graphical interface. Backed by object-oriented domain models and in-memory `ArrayList` collections, the system enforces operational integrity—such as preventing double admission of active patients and blocking assignment of occupied beds—while giving administrators real-time visibility through an executive dashboard.

---

## 9. Project Objectives

1. Automate patient registration with unique auto-generated identifiers and emergency contact capture.
2. Simplify inpatient admission workflows with dynamic ward and available-bed assignment.
3. Prevent bed conflicts by tracking bed occupancy states and automatically releasing beds upon discharge.
4. Manage doctor profiles, doctor-to-patient assignments, and per-doctor workload visibility.
5. Maintain timestamped condition monitoring histories (`Normal`, `Stable`, `Critical`, `Recovering`) and structured treatment logs.
6. Provide an intuitive, responsive JavaFX dashboard with search, filtering, `TableView` reporting, and validation `Alert` dialogs using only Java and JavaFX.

---

## 10. Advantages and Limitations

### Advantages
- **Zero External Dependencies:** Runs strictly on Java and JavaFX without requiring external database servers, ORMs, web servers, or third-party frameworks.
- **Data Integrity Guards:** Prevents assigning occupied beds, prevents duplicate active admissions, and validates dates, ages, and phone numbers.
- **Immediate Cross-Module Synchronization:** Changes in any module (admission, condition update, doctor reassignment, discharge) immediately refresh all views, bed maps, and dashboard KPIs.
- **Clean Modular Architecture:** Separation into `hospital.model`, `hospital.service`, and `hospital.ui` makes maintenance and testing straightforward.

### Limitations
- **Volatile In-Memory Storage:** Because data is stored in `ArrayList` collections without an external database or file persistence, newly entered records reset when the application closes.
- **Single-User Desktop Scope:** Designed for single-terminal operation without multi-user network concurrency or role-based authentication.
- **No Billing/Pharmacy Integration:** Focuses exclusively on clinical and bed-management inpatient workflows.

---

## 11. Conclusion

The Hospital Inpatient Management System successfully fulfills all functional and technical requirements using pure Java and JavaFX. Every inpatient lifecycle stage—from registration and bed allocation to clinical monitoring, treatment documentation, and bed-releasing discharge—works seamlessly in an integrated desktop interface, demonstrating strong object-oriented design, clean separation of concerns, and reliable JavaFX event-driven UI engineering.

---

## 12. Viva Questions and Answers

1. **Q: Why is `ObservableList` (`FXCollections.observableArrayList`) used with JavaFX `TableView` when data is stored in `ArrayList`?**  
   **A:** `ArrayList` is used in `HospitalService` for in-memory domain storage, while `FXCollections.observableArrayList(...)` wraps filtered or refreshed snapshots for `TableView` and `ComboBox` so JavaFX UI controls automatically detect and render updates.

2. **Q: How does the application prevent assigning an already occupied bed?**  
   **A:** At two levels: first, `Ward.getAvailableBeds()` filters out occupied beds so the Admission `ComboBox<Bed>` only offers free beds; second, `HospitalService.admitPatient()` explicitly checks `if (bed.isOccupied())` and throws an `IllegalStateException`, triggering an error `Alert`.

3. **Q: What happens internally when a patient is discharged?**  
   **A:** `HospitalService.dischargePatient()` validates the discharge date (`>= admissionDate`), logs a final `ConditionRecord`, sets `status = AdmissionStatus.DISCHARGED`, stores `dischargeDate`, `finalCondition`, and `dischargeSummary`, and calls `admission.getBed().release()` so `occupied` becomes `false` and the bed becomes available again.

4. **Q: How are the JavaFX components styled without external CSS files?**  
   **A:** All visual styling is implemented programmatically in `UiTheme.java` using native JavaFX classes such as `Background`, `BackgroundFill`, `Border`, `BorderStroke`, `CornerRadii`, `Color`, `Font`, `Insets`, and `DropShadow`.

5. **Q: Explain the relationship between `Patient`, `Admission`, `Ward`, `Bed`, and `Doctor`.**  
   **A:** A `Patient` can have zero or more historical `Admission` records (at most one active `ADMITTED` record at a time). Each `Admission` links one `Patient`, one `Ward`, one `Bed` inside that `Ward`, and one responsible `Doctor`, while owning lists of `ConditionRecord` and `TreatmentRecord` objects.

6. **Q: How does the Dashboard compute Doctor-Wise Patient Count?**  
   **A:** `HospitalService.getDoctorPatientSummaries()` iterates over `doctors` and `admissions` `ArrayList` collections, counting active (`ADMITTED`) and completed (`DISCHARGED`) admissions per doctor ID into `DoctorPatientSummary` objects displayed in the Dashboard's `TableView`.

7. **Q: How are `TableView` condition and status badges rendered?**  
   **A:** Custom `TableCell` factories in `UiTheme.setConditionCellFactory` and `UiTheme.setStatusCellFactory` return styled `Label` pills with semantic colors (e.g., red for `Critical`, blue for `Stable`, amber for `Recovering`, green for `Normal`).

8. **Q: What validation checks are enforced during Patient Registration and Treatment Recording?**  
   **A:** Registration checks non-blank name/address/emergency contact, age in `[0, 130]`, non-null `Gender`, and 7–15 digit phone numbers. Treatment recording validates non-blank diagnosis/medicines and ensures `treatmentDate` is not earlier than `admissionDate`.

9. **Q: Why is `BorderPane` chosen as the root layout in `HospitalApp`?**  
   **A:** `BorderPane` naturally divides the desktop window into persistent regions: top hospital header/logo, left navigation sidebar, bottom status bar, and a central `StackPane` that swaps module views cleanly.

10. **Q: How could this project be extended in the future without changing its core model/service design?**  
    **A:** Because business logic is decoupled inside `HospitalService`, persistence (such as serialization or JDBC) or user authentication could be plugged into `HospitalService` without rewriting the JavaFX UI views.
