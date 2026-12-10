package hospital.ui;

import hospital.model.Admission;
import hospital.model.AdmissionStatus;
import hospital.model.Doctor;
import hospital.model.PatientCondition;
import hospital.service.HospitalService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

/**
 * Module 4: Doctor Management, doctor-patient assignments, and per-doctor patient listings.
 */
public class DoctorManagementView extends ScrollPane {
    private final HospitalService service;
    private final Runnable onDataChanged;

    private final TextField doctorIdField = new TextField();
    private final TextField doctorNameField = new TextField();
    private final TextField specializationField = new TextField();
    private final TextField contactField = new TextField();

    private final ComboBox<Admission> assignAdmissionCombo = new ComboBox<>();
    private final ComboBox<Doctor> assignDoctorCombo = new ComboBox<>();

    private final TextField searchField = new TextField();
    private final TableView<Doctor> doctorTable = new TableView<>();
    private final Label selectedDoctorLabel = new Label("Select a doctor to view assigned patients.");
    private final TableView<Admission> doctorPatientsTable = new TableView<>();

    public DoctorManagementView(HospitalService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        setFitToWidth(true);
        setBackground(UiTheme.solidBg(UiTheme.BG_APP, 0));
        setBorder(null);

        VBox root = new VBox(16);
        root.setPadding(new Insets(20));
        root.setBackground(UiTheme.solidBg(UiTheme.BG_APP, 0));

        VBox header = UiTheme.createSectionHeader(
                "Doctor Management",
                "Add doctors, assign or reassign doctors to admitted patients, and inspect each doctor's patient roster.");

        HBox topForms = new HBox(14, buildAddDoctorCard(), buildAssignDoctorCard());
        root.getChildren().addAll(header, topForms, buildDoctorsTableCard(), buildDoctorPatientsCard());
        setContent(root);
        refresh();
    }

    private VBox buildAddDoctorCard() {
        VBox card = UiTheme.createCard(16);
        HBox.setHgrow(card, Priority.ALWAYS);
        Label cardTitle = UiTheme.createCardTitle("Add Doctor Details");

        doctorIdField.setPromptText("Auto (" + service.previewNextDoctorId() + ") or custom ID");
        doctorNameField.setPromptText("e.g., Dr. Karthik Rao");
        specializationField.setPromptText("e.g., Neurology");
        contactField.setPromptText("10-digit contact number");

        HBox row1 = new HBox(10,
                UiTheme.createFormField("Doctor ID (Optional)", doctorIdField),
                UiTheme.createFormField("Doctor Name *", doctorNameField));

        HBox row2 = new HBox(10,
                UiTheme.createFormField("Specialization *", specializationField),
                UiTheme.createFormField("Contact Number *", contactField));

        Button addBtn = UiTheme.createPrimaryButton("Add Doctor");
        addBtn.setOnAction(e -> handleAddDoctor());

        HBox actions = new HBox(addBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(cardTitle, row1, row2, actions);
        return card;
    }

    private VBox buildAssignDoctorCard() {
        VBox card = UiTheme.createCard(16);
        HBox.setHgrow(card, Priority.ALWAYS);
        Label cardTitle = UiTheme.createCardTitle("Assign / Reassign Doctor to Admitted Patient");

        assignAdmissionCombo.setPromptText("Select currently admitted patient");
        assignDoctorCombo.setPromptText("Select doctor to assign");

        VBox admBox = UiTheme.createFormField("Admitted Patient *", assignAdmissionCombo);
        VBox docBox = UiTheme.createFormField("Assign Doctor *", assignDoctorCombo);

        Button assignBtn = UiTheme.createAccentButton("Assign Doctor");
        assignBtn.setOnAction(e -> handleAssignDoctor());

        HBox actions = new HBox(assignBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(cardTitle, admBox, docBox, actions);
        return card;
    }

    private VBox buildDoctorsTableCard() {
        VBox card = UiTheme.createCard(16);
        Label cardTitle = UiTheme.createCardTitle("Hospital Doctors Directory");

        searchField.setPromptText("Search by Doctor ID, name, or specialization...");
        searchField.setPrefWidth(280);
        searchField.textProperty().addListener((obs, o, n) -> applyDoctorFilter());

        HBox toolbar = new HBox(10, cardTitle, UiTheme.createSpacer(), searchField);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        TableColumn<Doctor, String> idCol = new TableColumn<>("Doctor ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDoctorId()));

        TableColumn<Doctor, String> nameCol = new TableColumn<>("Doctor Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));

        TableColumn<Doctor, String> specCol = new TableColumn<>("Specialization");
        specCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSpecialization()));

        TableColumn<Doctor, String> phoneCol = new TableColumn<>("Contact Info");
        phoneCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getContactNumber()));

        TableColumn<Doctor, Number> activeCol = new TableColumn<>("Active Patients");
        activeCol.setCellValueFactory(c -> new SimpleIntegerProperty(service.getActivePatientCountForDoctor(c.getValue())));

        doctorTable.getColumns().addAll(java.util.List.of(idCol, nameCol, specCol, phoneCol, activeCol));
        UiTheme.configureTable(doctorTable);
        doctorTable.setPrefHeight(190);
        doctorTable.getSelectionModel().selectedItemProperty().addListener((obs, o, doc) -> loadPatientsForDoctor(doc));

        card.getChildren().addAll(toolbar, doctorTable);
        return card;
    }

    private VBox buildDoctorPatientsCard() {
        VBox card = UiTheme.createCard(16);
        Label cardTitle = UiTheme.createCardTitle("Patients Under Selected Doctor");
        selectedDoctorLabel.setFont(UiTheme.font(12, javafx.scene.text.FontWeight.MEDIUM));
        selectedDoctorLabel.setTextFill(UiTheme.TEXT_MUTED);

        TableColumn<Admission, String> admCol = new TableColumn<>("Admission ID");
        admCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAdmissionId()));

        TableColumn<Admission, String> patCol = new TableColumn<>("Patient");
        patCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getPatientName() + " (" + c.getValue().getPatientId() + ")"));

        TableColumn<Admission, String> wardBedCol = new TableColumn<>("Ward / Bed");
        wardBedCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getWardNumber() + " / " + c.getValue().getBedNumber()));

        TableColumn<Admission, String> dateCol = new TableColumn<>("Admission Date");
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAdmissionDate().toString()));

        TableColumn<Admission, PatientCondition> condCol = new TableColumn<>("Condition");
        condCol.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(
                c.getValue().getCurrentCondition()));
        UiTheme.setConditionCellFactory(condCol);

        TableColumn<Admission, AdmissionStatus> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(
                c.getValue().getStatus()));
        UiTheme.setStatusCellFactory(statusCol);

        doctorPatientsTable.getColumns().addAll(java.util.List.of(admCol, patCol, wardBedCol, dateCol, condCol, statusCol));
        UiTheme.configureTable(doctorPatientsTable);
        doctorPatientsTable.setPrefHeight(190);

        card.getChildren().addAll(cardTitle, selectedDoctorLabel, doctorPatientsTable);
        return card;
    }

    private void handleAddDoctor() {
        try {
            Doctor doc = service.addDoctor(
                    doctorIdField.getText(),
                    doctorNameField.getText(),
                    specializationField.getText(),
                    contactField.getText());
            doctorIdField.clear();
            doctorNameField.clear();
            specializationField.clear();
            contactField.clear();
            refresh();
            doctorTable.getSelectionModel().select(doc);
            onDataChanged.run();
            UiTheme.showInfo("Doctor Added", doc.getName() + " (" + doc.getDoctorId() + ") added successfully.");
        } catch (IllegalArgumentException ex) {
            UiTheme.showError("Doctor Validation Error", ex.getMessage());
        }
    }

    private void handleAssignDoctor() {
        try {
            Admission adm = assignAdmissionCombo.getValue();
            Doctor doc = assignDoctorCombo.getValue();
            service.reassignDoctor(adm, doc);
            refresh();
            doctorTable.getSelectionModel().select(doc);
            onDataChanged.run();
            UiTheme.showInfo(
                    "Doctor Assigned",
                    doc.getName() + " is now assigned to " + adm.getPatientName() + " (" + adm.getAdmissionId() + ").");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            UiTheme.showError("Assignment Error", ex.getMessage());
        }
    }

    private void loadPatientsForDoctor(Doctor doctor) {
        if (doctor == null) {
            selectedDoctorLabel.setText("Select a doctor above to view assigned patients.");
            doctorPatientsTable.setItems(FXCollections.observableArrayList());
            return;
        }
        ArrayList<Admission> assigned = service.getAdmissionsByDoctor(doctor);
        selectedDoctorLabel.setText("Showing " + assigned.size() + " total patient admission(s) under "
                + doctor.getName() + " (" + doctor.getSpecialization() + ")");
        doctorPatientsTable.setItems(FXCollections.observableArrayList(assigned));
    }

    private void applyDoctorFilter() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        ArrayList<Doctor> filtered = new ArrayList<>();
        for (Doctor d : service.getDoctors()) {
            if (query.isEmpty()
                    || d.getDoctorId().toLowerCase().contains(query)
                    || d.getName().toLowerCase().contains(query)
                    || d.getSpecialization().toLowerCase().contains(query)) {
                filtered.add(d);
            }
        }
        doctorTable.setItems(FXCollections.observableArrayList(filtered));
    }

    public final void refresh() {
        doctorIdField.setPromptText("Auto (" + service.previewNextDoctorId() + ") or custom ID");
        Doctor previouslySelected = doctorTable.getSelectionModel().getSelectedItem();
        applyDoctorFilter();
        assignAdmissionCombo.setItems(FXCollections.observableArrayList(service.getActiveAdmissions()));
        assignDoctorCombo.setItems(FXCollections.observableArrayList(service.getDoctors()));

        if (previouslySelected != null && service.getDoctors().contains(previouslySelected)) {
            doctorTable.getSelectionModel().select(previouslySelected);
            loadPatientsForDoctor(previouslySelected);
        } else if (!service.getDoctors().isEmpty()) {
            doctorTable.getSelectionModel().selectFirst();
            loadPatientsForDoctor(doctorTable.getSelectionModel().getSelectedItem());
        }
    }
}
