# CarePlus General Hospital — Inpatient Management System

A complete **Hospital Inpatient Management System** featuring:
1. **Pure Java & JavaFX Desktop Application** (`src/hospital/`) — uses only Java, JavaFX controls/layouts, and `ArrayList` in-memory collections.
2. **Interactive Web Edition (`docs/`)** — ready for **GitHub Pages** deployment directly from the `/docs` folder.

## Desktop App Quick Start (Java + JavaFX)
1. Ensure JDK 21+ (tested on JDK 27) and OpenJFX (`javafx-lib/`) are present.
2. Run:
   ```bat
   run.bat
   ```
   Or compile & run manually:
   ```bat
   javac --module-path javafx-lib --add-modules javafx.controls -d out src\hospital\model\*.java src\hospital\service\*.java src\hospital\ui\*.java
   java --enable-native-access=javafx.graphics --module-path javafx-lib --add-modules javafx.controls -cp out hospital.ui.HospitalApp
   ```

## Modules Included
- **Hospital Dashboard**: KPI summary cards, critical patient watch banner, doctor-wise patient counts, ward capacity table, and searchable inpatient table.
- **Patient Registration**: Auto-generated IDs (`PAT-1001+`), demographics, and emergency contacts.
- **Patient Admission**: Dynamic ward & unoccupied-bed assignment with occupied-bed prevention.
- **Ward & Bed Management**: Ward creation, capacity tracking, and visual color-coded bed map.
- **Doctor Management**: Add doctors, view per-doctor patient rosters, and reassign doctors.
- **Patient Condition Monitoring**: Live `Normal`, `Stable`, `Critical`, `Recovering` updates with timestamped audit logs.
- **Treatment History**: Record diagnoses, medicines/treatment descriptions, dates, and doctor remarks.
- **Discharge Management**: Finalize discharges, save summaries, and release occupied beds.

See [PROJECT_REPORT.md](PROJECT_REPORT.md) for the complete documentation, class diagram, workflow, sample records, and viva Q&A.
