package hospital.ui;

import hospital.model.Admission;
import hospital.model.Doctor;
import hospital.model.TreatmentRecord;
import hospital.service.HospitalService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Module 6: Treatment History management for recording diagnoses, prescriptions, and doctor remarks.
 */
public class TreatmentHistoryView extends ScrollPane {
    private final HospitalService service;
    private final Runnable onDataChanged;

    private final ComboBox<Admission> admissionCombo = new ComboBox<>();
    private final ComboBox<Doctor> doctorCombo = new ComboBox<>();
    private final DatePicker treatmentDatePicker = new DatePicker(LocalDate.now());
    private final TextField diagnosisField = new TextField();
    private final TextArea medicinesArea = new TextArea();
    private final TextArea remarksArea = new TextArea();

    private final TextField searchField = new TextField();
    private final ComboBox<String> admissionFilterCombo = new ComboBox<>();
    private final TableView<TreatmentRecord> treatmentTable = new TableView<>();
    private final TextArea detailPreviewArea = new TextArea();

    public TreatmentHistoryView(HospitalService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        setFitToWidth(true);
        setBackground(UiTheme.solidBg(UiTheme.BG_APP, 0));
        setBorder(null);

        VBox root = new VBox(16);
        root.setPadding(new Insets(20));
        root.setBackground(UiTheme.solidBg(UiTheme.BG_APP, 0));

        VBox header = UiTheme.createSectionHeader(
                "Treatment History & Clinical Notes",
                "Record diagnoses, medicines, treatment procedures, and doctor remarks, and review past treatment logs.");

        root.getChildren().addAll(header, buildTreatmentFormCard(), buildHistoryTableCard());
        setContent(root);
        refresh();
    }

    private VBox buildTreatmentFormCard() {
        VBox card = UiTheme.createCard(16);
        Label cardTitle = UiTheme.createCardTitle("Record New Treatment Entry");

        admissionCombo.setPromptText("Select inpatient admission");
        admissionCombo.valueProperty().addListener((obs, o, adm) -> {
            if (adm != null) {
                doctorCombo.setValue(adm.getDoctor());
            }
        });

        doctorCombo.setPromptText("Select attending doctor");
        diagnosisField.setPromptText("Enter clinical diagnosis");

        medicinesArea.setPromptText("Enter prescribed medicines, dosages, and treatment description...");
        medicinesArea.setPrefRowCount(2);
        medicinesArea.setWrapText(true);

        remarksArea.setPromptText("Enter doctor's clinical remarks and follow-up instructions...");
        remarksArea.setPrefRowCount(2);
        remarksArea.setWrapText(true);

        HBox row1 = new HBox(12,
                UiTheme.createFormField("Patient Admission *", admissionCombo),
                UiTheme.createFormField("Attending Doctor *", doctorCombo),
                UiTheme.createFormField("Treatment Date *", treatmentDatePicker));

        VBox diagBox = UiTheme.createFormField("Diagnosis *", diagnosisField);
        HBox row2 = new HBox(12,
                UiTheme.createFormField("Medicines & Treatment Description *", medicinesArea),
                UiTheme.createFormField("Doctor's Remarks", remarksArea));

        Button saveBtn = UiTheme.createPrimaryButton("Save Treatment Record");
        saveBtn.setOnAction(e -> handleSaveTreatment());

        Button clearBtn = UiTheme.createSecondaryButton("Clear");
        clearBtn.setOnAction(e -> clearForm());

        HBox actions = new HBox(10, saveBtn, clearBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(cardTitle, row1, diagBox, row2, actions);
        return card;
    }

    private VBox buildHistoryTableCard() {
        VBox card = UiTheme.createCard(16);
        Label cardTitle = UiTheme.createCardTitle("Previous Treatment Records");

        searchField.setPromptText("Search by patient, diagnosis, medicine, or doctor...");
        searchField.setPrefWidth(280);
        searchField.textProperty().addListener((obs, o, n) -> applyFilter());

        admissionFilterCombo.valueProperty().addListener((obs, o, n) -> applyFilter());

        HBox toolbar = new HBox(10, cardTitle, UiTheme.createSpacer(), searchField, admissionFilterCombo);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        TableColumn<TreatmentRecord, String> idCol = new TableColumn<>("Treatment ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTreatmentId()));

        TableColumn<TreatmentRecord, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTreatmentDate().toString()));

        TableColumn<TreatmentRecord, String> patCol = new TableColumn<>("Patient");
        patCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getPatientName() + " (" + c.getValue().getPatientId() + ")"));

        TableColumn<TreatmentRecord, String> docCol = new TableColumn<>("Doctor");
        docCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDoctorName()));

        TableColumn<TreatmentRecord, String> diagCol = new TableColumn<>("Diagnosis");
        diagCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDiagnosis()));

        TableColumn<TreatmentRecord, String> medCol = new TableColumn<>("Medicines & Treatment");
        medCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMedicinesAndTreatment()));

        TableColumn<TreatmentRecord, String> remCol = new TableColumn<>("Doctor's Remarks");
        remCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDoctorRemarks()));

        treatmentTable.getColumns().addAll(java.util.List.of(idCol, dateCol, patCol, docCol, diagCol, medCol, remCol));
        UiTheme.configureTable(treatmentTable);
        treatmentTable.setPrefHeight(220);
        treatmentTable.getSelectionModel().selectedItemProperty().addListener((obs, o, rec) -> showRecordDetails(rec));

        detailPreviewArea.setEditable(false);
        detailPreviewArea.setPrefRowCount(3);
        detailPreviewArea.setWrapText(true);
        detailPreviewArea.setPromptText("Select a treatment record above to view full details...");
        detailPreviewArea.setBackground(UiTheme.solidBg(UiTheme.BG_SUBTLE, 6));

        card.getChildren().addAll(toolbar, treatmentTable, UiTheme.createFieldLabel("Selected Record Summary"), detailPreviewArea);
        return card;
    }

    private void showRecordDetails(TreatmentRecord rec) {
        if (rec == null) {
            detailPreviewArea.clear();
            return;
        }
        detailPreviewArea.setText(
                "Treatment ID: " + rec.getTreatmentId()
                        + "  |  Admission: " + rec.getAdmissionId()
                        + "  |  Date: " + rec.getTreatmentDate()
                        + "\nPatient: " + rec.getPatientName() + " (" + rec.getPatientId() + ")"
                        + "  |  Doctor: " + rec.getDoctorName()
                        + "\nDiagnosis: " + rec.getDiagnosis()
                        + "\nMedicines & Treatment: " + rec.getMedicinesAndTreatment()
                        + "\nDoctor's Remarks: " + rec.getDoctorRemarks());
    }

    private void handleSaveTreatment() {
        try {
            TreatmentRecord rec = service.addTreatmentRecord(
                    admissionCombo.getValue(),
                    doctorCombo.getValue(),
                    diagnosisField.getText(),
                    medicinesArea.getText(),
                    treatmentDatePicker.getValue(),
                    remarksArea.getText());
            clearForm();
            refresh();
            onDataChanged.run();
            UiTheme.showInfo(
                    "Treatment Recorded",
                    "Treatment record " + rec.getTreatmentId() + " saved for " + rec.getPatientName() + ".");
        } catch (IllegalArgumentException ex) {
            UiTheme.showError("Treatment Validation Error", ex.getMessage());
        }
    }

    private void clearForm() {
        diagnosisField.clear();
        medicinesArea.clear();
        remarksArea.clear();
        treatmentDatePicker.setValue(LocalDate.now());
    }

    private void applyFilter() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String admFilter = admissionFilterCombo.getValue();

        ArrayList<TreatmentRecord> filtered = new ArrayList<>();
        ArrayList<TreatmentRecord> all = service.getAllTreatmentRecords();
        for (int i = all.size() - 1; i >= 0; i--) {
            TreatmentRecord rec = all.get(i);
            boolean matchesQuery = query.isEmpty()
                    || rec.getTreatmentId().toLowerCase().contains(query)
                    || rec.getPatientName().toLowerCase().contains(query)
                    || rec.getPatientId().toLowerCase().contains(query)
                    || rec.getDiagnosis().toLowerCase().contains(query)
                    || rec.getMedicinesAndTreatment().toLowerCase().contains(query)
                    || rec.getDoctorName().toLowerCase().contains(query);
            boolean matchesAdm = admFilter == null
                    || "All Patients".equals(admFilter)
                    || admFilter.startsWith(rec.getAdmissionId());
            if (matchesQuery && matchesAdm) {
                filtered.add(rec);
            }
        }
        treatmentTable.setItems(FXCollections.observableArrayList(filtered));
    }

    public final void refresh() {
        Admission previousAdm = admissionCombo.getValue();
        ArrayList<Admission> active = service.getActiveAdmissions();
        admissionCombo.setItems(FXCollections.observableArrayList(active));
        doctorCombo.setItems(FXCollections.observableArrayList(service.getDoctors()));

        if (previousAdm != null && active.contains(previousAdm)) {
            admissionCombo.setValue(previousAdm);
        } else if (!active.isEmpty()) {
            admissionCombo.setValue(active.get(0));
        }

        String prevFilter = admissionFilterCombo.getValue();
        ArrayList<String> filterOptions = new ArrayList<>();
        filterOptions.add("All Patients");
        for (Admission adm : service.getAdmissions()) {
            filterOptions.add(adm.getAdmissionId() + " - " + adm.getPatientName());
        }
        admissionFilterCombo.setItems(FXCollections.observableArrayList(filterOptions));
        if (prevFilter != null && filterOptions.contains(prevFilter)) {
            admissionFilterCombo.setValue(prevFilter);
        } else {
            admissionFilterCombo.setValue("All Patients");
        }
        applyFilter();
    }
}
