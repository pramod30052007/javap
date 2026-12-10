package hospital.ui;

import hospital.model.Admission;
import hospital.model.AdmissionStatus;
import hospital.model.Bed;
import hospital.model.Doctor;
import hospital.model.Patient;
import hospital.model.PatientCondition;
import hospital.model.Ward;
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
 * Module 2: Patient Admission Management with ward/bed assignment and admission status tracking.
 */
public class AdmissionView extends ScrollPane {
    private final HospitalService service;
    private final Runnable onDataChanged;

    private final TextField admissionIdField = new TextField();
    private final ComboBox<Patient> patientCombo = new ComboBox<>();
    private final DatePicker admissionDatePicker = new DatePicker(LocalDate.now());
    private final ComboBox<Ward> wardCombo = new ComboBox<>();
    private final ComboBox<Bed> bedCombo = new ComboBox<>();
    private final ComboBox<Doctor> doctorCombo = new ComboBox<>();
    private final ComboBox<PatientCondition> conditionCombo = new ComboBox<>();
    private final TextArea reasonArea = new TextArea();
    private final Label bedHintLabel = new Label();

    private final TextField searchField = new TextField();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final TableView<Admission> admissionsTable = new TableView<>();

    public AdmissionView(HospitalService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        setFitToWidth(true);
        setBackground(UiTheme.solidBg(UiTheme.BG_APP, 0));
        setBorder(null);

        VBox root = new VBox(16);
        root.setPadding(new Insets(20));
        root.setBackground(UiTheme.solidBg(UiTheme.BG_APP, 0));

        VBox header = UiTheme.createSectionHeader(
                "Patient Admission Management",
                "Admit registered patients to available ward beds, assign doctors, and monitor admission records.");

        root.getChildren().addAll(header, buildAdmissionForm(), buildAdmissionsTableCard());
        setContent(root);
        refresh();
    }

    private VBox buildAdmissionForm() {
        VBox card = UiTheme.createCard(16);
        Label cardTitle = UiTheme.createCardTitle("New Inpatient Admission");

        admissionIdField.setEditable(false);
        admissionIdField.setBackground(UiTheme.solidBg(UiTheme.BG_SUBTLE, 4));
        admissionIdField.setBorder(UiTheme.lineBorder(UiTheme.BORDER_LIGHT, 1, 4));

        patientCombo.setPromptText("Select eligible registered patient");
        wardCombo.setPromptText("Select ward");
        bedCombo.setPromptText("Select available bed");
        doctorCombo.setPromptText("Select responsible doctor");

        conditionCombo.getItems().addAll(PatientCondition.values());
        conditionCombo.setValue(PatientCondition.STABLE);

        reasonArea.setPromptText("Enter primary reason / symptoms for admission...");
        reasonArea.setPrefRowCount(2);
        reasonArea.setWrapText(true);

        wardCombo.valueProperty().addListener((obs, oldWard, newWard) -> populateBedsForWard(newWard));

        bedHintLabel.setFont(UiTheme.font(11, javafx.scene.text.FontWeight.NORMAL));
        bedHintLabel.setTextFill(UiTheme.TEXT_MUTED);

        HBox row1 = new HBox(12,
                UiTheme.createFormField("Admission ID", admissionIdField),
                UiTheme.createFormField("Registered Patient *", patientCombo),
                UiTheme.createFormField("Admission Date *", admissionDatePicker));

        VBox bedBox = UiTheme.createFormField("Available Bed Number *", bedCombo);
        bedBox.getChildren().add(bedHintLabel);

        HBox row2 = new HBox(12,
                UiTheme.createFormField("Assign Ward *", wardCombo),
                bedBox,
                UiTheme.createFormField("Responsible Doctor *", doctorCombo),
                UiTheme.createFormField("Initial Condition *", conditionCombo));

        VBox reasonBox = UiTheme.createFormField("Reason for Admission *", reasonArea);

        Button admitBtn = UiTheme.createPrimaryButton("Admit Patient");
        admitBtn.setOnAction(e -> handleAdmitPatient());

        Button clearBtn = UiTheme.createSecondaryButton("Reset Form");
        clearBtn.setOnAction(e -> resetForm());

        HBox actions = new HBox(10, admitBtn, clearBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(cardTitle, row1, row2, reasonBox, actions);
        return card;
    }

    private VBox buildAdmissionsTableCard() {
        VBox card = UiTheme.createCard(16);
        Label cardTitle = UiTheme.createCardTitle("Admission Records & Status");

        searchField.setPromptText("Search by Admission ID, patient, ward, bed, or doctor...");
        searchField.setPrefWidth(300);
        searchField.textProperty().addListener((obs, o, n) -> applyFilter());

        statusFilter.getItems().addAll("All Statuses", "Admitted", "Discharged");
        statusFilter.setValue("All Statuses");
        statusFilter.valueProperty().addListener((obs, o, n) -> applyFilter());

        HBox toolbar = new HBox(10, cardTitle, UiTheme.createSpacer(), searchField, statusFilter);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        TableColumn<Admission, String> idCol = new TableColumn<>("Admission ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAdmissionId()));

        TableColumn<Admission, String> patCol = new TableColumn<>("Patient");
        patCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getPatientName() + " (" + c.getValue().getPatientId() + ")"));

        TableColumn<Admission, String> wardCol = new TableColumn<>("Ward");
        wardCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getWardNumber()));

        TableColumn<Admission, String> bedCol = new TableColumn<>("Bed");
        bedCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBedNumber()));

        TableColumn<Admission, String> docCol = new TableColumn<>("Doctor");
        docCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDoctorName()));

        TableColumn<Admission, String> dateCol = new TableColumn<>("Admission Date");
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAdmissionDate().toString()));

        TableColumn<Admission, String> reasonCol = new TableColumn<>("Reason");
        reasonCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getReasonForAdmission()));

        TableColumn<Admission, PatientCondition> condCol = new TableColumn<>("Condition");
        condCol.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(
                c.getValue().getCurrentCondition()));
        UiTheme.setConditionCellFactory(condCol);

        TableColumn<Admission, AdmissionStatus> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(
                c.getValue().getStatus()));
        UiTheme.setStatusCellFactory(statusCol);

        admissionsTable.getColumns().addAll(java.util.List.of(
                idCol, patCol, wardCol, bedCol, docCol, dateCol, reasonCol, condCol, statusCol));
        UiTheme.configureTable(admissionsTable);
        admissionsTable.setPrefHeight(270);
        VBox.setVgrow(admissionsTable, Priority.ALWAYS);

        card.getChildren().addAll(toolbar, admissionsTable);
        return card;
    }

    private void populateBedsForWard(Ward ward) {
        bedCombo.getItems().clear();
        if (ward == null) {
            bedHintLabel.setText("Select a ward to view free beds.");
            bedHintLabel.setTextFill(UiTheme.TEXT_MUTED);
            return;
        }
        ArrayList<Bed> availableBeds = ward.getAvailableBeds();
        bedCombo.setItems(FXCollections.observableArrayList(availableBeds));
        if (availableBeds.isEmpty()) {
            bedHintLabel.setText("Ward " + ward.getWardNumber() + " is full (0 beds available).");
            bedHintLabel.setTextFill(UiTheme.DANGER);
        } else {
            bedCombo.setValue(availableBeds.get(0));
            bedHintLabel.setText(availableBeds.size() + " of " + ward.getTotalCapacity()
                    + " beds available (occupied beds cannot be assigned).");
            bedHintLabel.setTextFill(UiTheme.SUCCESS);
        }
    }

    private void handleAdmitPatient() {
        try {
            Admission created = service.admitPatient(
                    patientCombo.getValue(),
                    wardCombo.getValue(),
                    bedCombo.getValue(),
                    doctorCombo.getValue(),
                    admissionDatePicker.getValue(),
                    reasonArea.getText(),
                    conditionCombo.getValue());

            resetForm();
            refresh();
            onDataChanged.run();
            UiTheme.showInfo(
                    "Admission Confirmed",
                    "Patient admitted successfully!\nAdmission ID: " + created.getAdmissionId()
                            + "\nAssigned Bed: " + created.getWardNumber() + " / " + created.getBedNumber());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            UiTheme.showError("Admission Error", ex.getMessage());
        }
    }

    private void resetForm() {
        admissionDatePicker.setValue(LocalDate.now());
        conditionCombo.setValue(PatientCondition.STABLE);
        reasonArea.clear();
        patientCombo.getSelectionModel().clearSelection();
        wardCombo.getSelectionModel().clearSelection();
        bedCombo.getItems().clear();
        doctorCombo.getSelectionModel().clearSelection();
        bedHintLabel.setText("Select a ward to view free beds.");
        bedHintLabel.setTextFill(UiTheme.TEXT_MUTED);
        admissionIdField.setText(service.previewNextAdmissionId());
    }

    private void applyFilter() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String statusSelection = statusFilter.getValue();

        ArrayList<Admission> filtered = new ArrayList<>();
        for (Admission adm : service.getAdmissions()) {
            boolean matchesQuery = query.isEmpty()
                    || adm.getAdmissionId().toLowerCase().contains(query)
                    || adm.getPatientId().toLowerCase().contains(query)
                    || adm.getPatientName().toLowerCase().contains(query)
                    || adm.getWardNumber().toLowerCase().contains(query)
                    || adm.getBedNumber().toLowerCase().contains(query)
                    || adm.getDoctorName().toLowerCase().contains(query);
            boolean matchesStatus = statusSelection == null
                    || "All Statuses".equals(statusSelection)
                    || adm.getStatus().getLabel().equalsIgnoreCase(statusSelection);
            if (matchesQuery && matchesStatus) {
                filtered.add(adm);
            }
        }
        admissionsTable.setItems(FXCollections.observableArrayList(filtered));
    }

    public final void refresh() {
        admissionIdField.setText(service.previewNextAdmissionId());
        patientCombo.setItems(FXCollections.observableArrayList(service.getEligiblePatientsForAdmission()));
        wardCombo.setItems(FXCollections.observableArrayList(service.getWards()));
        doctorCombo.setItems(FXCollections.observableArrayList(service.getDoctors()));
        if (wardCombo.getValue() != null) {
            populateBedsForWard(wardCombo.getValue());
        }
        applyFilter();
    }
}
