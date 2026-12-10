package hospital.ui;

import hospital.model.Gender;
import hospital.model.Patient;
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
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

/**
 * Module 1: Patient Registration form and searchable patient directory.
 */
public class PatientRegistrationView extends ScrollPane {
    private final HospitalService service;
    private final Runnable onDataChanged;

    private final TextField patientIdField = new TextField();
    private final TextField nameField = new TextField();
    private final TextField ageField = new TextField();
    private final ComboBox<Gender> genderCombo = new ComboBox<>();
    private final TextField contactField = new TextField();
    private final TextArea addressArea = new TextArea();
    private final TextField emergencyNameField = new TextField();
    private final TextField emergencyPhoneField = new TextField();

    private final TextField searchField = new TextField();
    private final ComboBox<String> genderFilter = new ComboBox<>();
    private final TableView<Patient> patientTable = new TableView<>();

    public PatientRegistrationView(HospitalService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        setFitToWidth(true);
        setBackground(UiTheme.solidBg(UiTheme.BG_APP, 0));
        setBorder(null);

        VBox root = new VBox(16);
        root.setPadding(new Insets(20));
        root.setBackground(UiTheme.solidBg(UiTheme.BG_APP, 0));

        VBox header = UiTheme.createSectionHeader(
                "Patient Registration",
                "Register new patients with auto-generated unique IDs, demographics, and emergency contact details.");

        VBox formCard = buildRegistrationForm();
        VBox tableCard = buildPatientDirectoryCard();

        root.getChildren().addAll(header, formCard, tableCard);
        setContent(root);
        refresh();
    }

    private VBox buildRegistrationForm() {
        VBox card = UiTheme.createCard(16);
        Label cardTitle = UiTheme.createCardTitle("New Patient Registration Form");

        patientIdField.setEditable(false);
        patientIdField.setBackground(UiTheme.solidBg(UiTheme.BG_SUBTLE, 4));
        patientIdField.setBorder(UiTheme.lineBorder(UiTheme.BORDER_LIGHT, 1, 4));

        nameField.setPromptText("Enter full name");
        ageField.setPromptText("e.g., 42");
        genderCombo.getItems().addAll(Gender.values());
        genderCombo.setValue(Gender.MALE);
        contactField.setPromptText("10-digit mobile or phone number");

        addressArea.setPromptText("Enter residential address");
        addressArea.setPrefRowCount(2);
        addressArea.setWrapText(true);

        emergencyNameField.setPromptText("Emergency contact person");
        emergencyPhoneField.setPromptText("Emergency contact number");

        HBox row1 = new HBox(12,
                UiTheme.createFormField("Patient ID (Auto-Generated)", patientIdField),
                UiTheme.createFormField("Patient Full Name *", nameField),
                UiTheme.createFormField("Age (Years) *", ageField),
                UiTheme.createFormField("Gender *", genderCombo));

        HBox row2 = new HBox(12,
                UiTheme.createFormField("Contact Number *", contactField),
                UiTheme.createFormField("Emergency Contact Name *", emergencyNameField),
                UiTheme.createFormField("Emergency Contact Number *", emergencyPhoneField));

        VBox addressFieldBox = UiTheme.createFormField("Residential Address *", addressArea);

        Button registerBtn = UiTheme.createPrimaryButton("Register Patient");
        registerBtn.setOnAction(e -> handleRegisterPatient());

        Button clearBtn = UiTheme.createSecondaryButton("Clear Form");
        clearBtn.setOnAction(e -> clearForm());

        HBox actions = new HBox(10, registerBtn, clearBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(cardTitle, row1, row2, addressFieldBox, actions);
        return card;
    }

    private VBox buildPatientDirectoryCard() {
        VBox card = UiTheme.createCard(16);
        Label cardTitle = UiTheme.createCardTitle("Registered Patients Directory");

        searchField.setPromptText("Search by Patient ID, name, phone, or emergency contact...");
        searchField.setPrefWidth(300);
        searchField.textProperty().addListener((obs, o, n) -> applyFilter());

        genderFilter.getItems().addAll("All Genders", "Male", "Female", "Other");
        genderFilter.setValue("All Genders");
        genderFilter.valueProperty().addListener((obs, o, n) -> applyFilter());

        HBox toolbar = new HBox(10, cardTitle, UiTheme.createSpacer(), searchField, genderFilter);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        TableColumn<Patient, String> idCol = new TableColumn<>("Patient ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatientId()));

        TableColumn<Patient, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));

        TableColumn<Patient, Number> ageCol = new TableColumn<>("Age");
        ageCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getAge()));

        TableColumn<Patient, String> genderCol = new TableColumn<>("Gender");
        genderCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getGender().getLabel()));

        TableColumn<Patient, String> phoneCol = new TableColumn<>("Contact Number");
        phoneCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getContactNumber()));

        TableColumn<Patient, String> addrCol = new TableColumn<>("Address");
        addrCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAddress()));

        TableColumn<Patient, String> emgCol = new TableColumn<>("Emergency Contact");
        emgCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmergencyContactSummary()));

        TableColumn<Patient, String> statusCol = new TableColumn<>("Admission State");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(
                service.isPatientCurrentlyAdmitted(c.getValue()) ? "Currently Admitted" : "Not Admitted"));

        patientTable.getColumns().addAll(java.util.List.of(idCol, nameCol, ageCol, genderCol, phoneCol, addrCol, emgCol, statusCol));
        UiTheme.configureTable(patientTable);
        patientTable.setPrefHeight(270);
        VBox.setVgrow(patientTable, Priority.ALWAYS);

        card.getChildren().addAll(toolbar, patientTable);
        return card;
    }

    private void handleRegisterPatient() {
        try {
            int age;
            try {
                age = Integer.parseInt(ageField.getText().trim());
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Please enter a valid numeric age.");
            }

            Patient created = service.registerPatient(
                    nameField.getText(),
                    age,
                    genderCombo.getValue(),
                    contactField.getText(),
                    addressArea.getText(),
                    emergencyNameField.getText(),
                    emergencyPhoneField.getText());

            clearForm();
            refresh();
            onDataChanged.run();
            UiTheme.showInfo(
                    "Patient Registered",
                    "Patient registered successfully!\nAssigned Patient ID: " + created.getPatientId());
        } catch (IllegalArgumentException ex) {
            UiTheme.showError("Registration Validation Error", ex.getMessage());
        }
    }

    private void clearForm() {
        nameField.clear();
        ageField.clear();
        genderCombo.setValue(Gender.MALE);
        contactField.clear();
        addressArea.clear();
        emergencyNameField.clear();
        emergencyPhoneField.clear();
        patientIdField.setText(service.previewNextPatientId());
    }

    private void applyFilter() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String gFilter = genderFilter.getValue();

        ArrayList<Patient> filtered = new ArrayList<>();
        for (Patient p : service.getPatients()) {
            boolean matchesQuery = query.isEmpty()
                    || p.getPatientId().toLowerCase().contains(query)
                    || p.getName().toLowerCase().contains(query)
                    || p.getContactNumber().toLowerCase().contains(query)
                    || p.getEmergencyContactSummary().toLowerCase().contains(query);
            boolean matchesGender = gFilter == null
                    || "All Genders".equals(gFilter)
                    || p.getGender().getLabel().equalsIgnoreCase(gFilter);
            if (matchesQuery && matchesGender) {
                filtered.add(p);
            }
        }
        patientTable.setItems(FXCollections.observableArrayList(filtered));
    }

    public final void refresh() {
        patientIdField.setText(service.previewNextPatientId());
        applyFilter();
    }
}
