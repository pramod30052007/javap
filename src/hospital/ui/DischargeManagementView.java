package hospital.ui;

import hospital.model.Admission;
import hospital.model.AdmissionStatus;
import hospital.model.PatientCondition;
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
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Module 7: Patient Discharge Management handling final condition, discharge summary, and releasing occupied beds.
 */
public class DischargeManagementView extends ScrollPane {
    private final HospitalService service;
    private final Runnable onDataChanged;

    private final ComboBox<Admission> activeAdmissionCombo = new ComboBox<>();
    private final Label admissionSummaryLabel = new Label("Select an admitted patient to review discharge details.");
    private final DatePicker dischargeDatePicker = new DatePicker(LocalDate.now());
    private final ComboBox<PatientCondition> finalConditionCombo = new ComboBox<>();
    private final TextArea summaryArea = new TextArea();

    private final TextField searchField = new TextField();
    private final TableView<Admission> dischargedTable = new TableView<>();

    public DischargeManagementView(HospitalService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        setFitToWidth(true);
        setBackground(UiTheme.solidBg(UiTheme.BG_APP, 0));
        setBorder(null);

        VBox root = new VBox(16);
        root.setPadding(new Insets(20));
        root.setBackground(UiTheme.solidBg(UiTheme.BG_APP, 0));

        VBox header = UiTheme.createSectionHeader(
                "Patient Discharge Management",
                "Finalize patient discharges, record final clinical outcomes and summaries, and release ward beds.");

        root.getChildren().addAll(header, buildDischargeFormCard(), buildDischargedHistoryCard());
        setContent(root);
        refresh();
    }

    private VBox buildDischargeFormCard() {
        VBox card = UiTheme.createCard(16);
        Label cardTitle = UiTheme.createCardTitle("Discharge Admitted Patient");

        activeAdmissionCombo.setPromptText("Select currently admitted patient");
        activeAdmissionCombo.valueProperty().addListener((obs, o, adm) -> updateAdmissionSummary(adm));

        finalConditionCombo.getItems().addAll(PatientCondition.values());
        finalConditionCombo.setValue(PatientCondition.NORMAL);

        admissionSummaryLabel.setFont(UiTheme.font(12, FontWeight.MEDIUM));
        admissionSummaryLabel.setTextFill(UiTheme.TEXT_DARK);
        admissionSummaryLabel.setPadding(new Insets(8, 12, 8, 12));
        admissionSummaryLabel.setMaxWidth(Double.MAX_VALUE);
        admissionSummaryLabel.setBackground(UiTheme.solidBg(Color.web("#F0FDFA"), 6));
        admissionSummaryLabel.setBorder(UiTheme.lineBorder(Color.web("#99F6E4"), 1, 6));
        admissionSummaryLabel.setWrapText(true);

        summaryArea.setPromptText("Enter discharge summary, recovery status, home medications, and follow-up plan...");
        summaryArea.setPrefRowCount(3);
        summaryArea.setWrapText(true);

        HBox row1 = new HBox(12,
                UiTheme.createFormField("Admitted Patient *", activeAdmissionCombo),
                UiTheme.createFormField("Discharge Date *", dischargeDatePicker),
                UiTheme.createFormField("Final Patient Condition *", finalConditionCombo));

        VBox summaryBox = UiTheme.createFormField("Discharge Summary *", summaryArea);

        Button dischargeBtn = UiTheme.createDangerButton("Discharge Patient & Release Bed");
        dischargeBtn.setOnAction(e -> handleDischarge());

        HBox actions = new HBox(dischargeBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(cardTitle, row1, admissionSummaryLabel, summaryBox, actions);
        return card;
    }

    private VBox buildDischargedHistoryCard() {
        VBox card = UiTheme.createCard(16);
        Label cardTitle = UiTheme.createCardTitle("Discharged Patients History");

        searchField.setPromptText("Search discharged records by patient, ID, ward, or summary...");
        searchField.setPrefWidth(320);
        searchField.textProperty().addListener((obs, o, n) -> applyFilter());

        HBox toolbar = new HBox(10, cardTitle, UiTheme.createSpacer(), searchField);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        TableColumn<Admission, String> admCol = new TableColumn<>("Admission ID");
        admCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAdmissionId()));

        TableColumn<Admission, String> patCol = new TableColumn<>("Patient");
        patCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getPatientName() + " (" + c.getValue().getPatientId() + ")"));

        TableColumn<Admission, String> wardBedCol = new TableColumn<>("Released Bed");
        wardBedCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getWardNumber() + " / " + c.getValue().getBedNumber()));

        TableColumn<Admission, String> admDateCol = new TableColumn<>("Admitted");
        admDateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAdmissionDate().toString()));

        TableColumn<Admission, String> disDateCol = new TableColumn<>("Discharged");
        disDateCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDischargeDate() != null ? c.getValue().getDischargeDate().toString() : "-"));

        TableColumn<Admission, PatientCondition> finalCondCol = new TableColumn<>("Final Condition");
        finalCondCol.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(
                c.getValue().getFinalCondition()));
        UiTheme.setConditionCellFactory(finalCondCol);

        TableColumn<Admission, AdmissionStatus> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(
                c.getValue().getStatus()));
        UiTheme.setStatusCellFactory(statusCol);

        TableColumn<Admission, String> summaryCol = new TableColumn<>("Discharge Summary");
        summaryCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDischargeSummary() != null ? c.getValue().getDischargeSummary() : ""));

        dischargedTable.getColumns().addAll(java.util.List.of(
                admCol, patCol, wardBedCol, admDateCol, disDateCol, finalCondCol, statusCol, summaryCol));
        UiTheme.configureTable(dischargedTable);
        dischargedTable.setPrefHeight(250);
        VBox.setVgrow(dischargedTable, Priority.ALWAYS);

        card.getChildren().addAll(toolbar, dischargedTable);
        return card;
    }

    private void updateAdmissionSummary(Admission adm) {
        if (adm == null) {
            admissionSummaryLabel.setText("No admitted patient selected.");
            return;
        }
        admissionSummaryLabel.setText(
                "Ward: " + adm.getWardNumber() + " (" + adm.getWard().getWardName() + ")"
                        + "   |   Bed to Release: " + adm.getBedNumber()
                        + "   |   Doctor: " + adm.getDoctorName()
                        + "   |   Admitted On: " + adm.getAdmissionDate()
                        + "   |   Current Condition: " + adm.getCurrentCondition().getLabel());
    }

    private void handleDischarge() {
        try {
            Admission adm = activeAdmissionCombo.getValue();
            if (adm == null) {
                throw new IllegalArgumentException("Please select an admitted patient to discharge.");
            }
            String releasedBed = adm.getWardNumber() + " / " + adm.getBedNumber();
            String patName = adm.getPatientName();

            service.dischargePatient(
                    adm,
                    dischargeDatePicker.getValue(),
                    finalConditionCombo.getValue(),
                    summaryArea.getText());

            summaryArea.clear();
            dischargeDatePicker.setValue(LocalDate.now());
            finalConditionCombo.setValue(PatientCondition.NORMAL);
            refresh();
            onDataChanged.run();
            UiTheme.showInfo(
                    "Patient Discharged",
                    patName + " has been discharged.\nStatus updated to Discharged and bed "
                            + releasedBed + " is now available.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            UiTheme.showError("Discharge Error", ex.getMessage());
        }
    }

    private void applyFilter() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        ArrayList<Admission> filtered = new ArrayList<>();
        for (Admission adm : service.getDischargedAdmissions()) {
            boolean matches = query.isEmpty()
                    || adm.getAdmissionId().toLowerCase().contains(query)
                    || adm.getPatientId().toLowerCase().contains(query)
                    || adm.getPatientName().toLowerCase().contains(query)
                    || adm.getWardNumber().toLowerCase().contains(query)
                    || (adm.getDischargeSummary() != null
                    && adm.getDischargeSummary().toLowerCase().contains(query));
            if (matches) {
                filtered.add(adm);
            }
        }
        dischargedTable.setItems(FXCollections.observableArrayList(filtered));
    }

    public final void refresh() {
        ArrayList<Admission> active = service.getActiveAdmissions();
        activeAdmissionCombo.setItems(FXCollections.observableArrayList(active));
        if (!active.isEmpty()) {
            activeAdmissionCombo.setValue(active.get(0));
            updateAdmissionSummary(active.get(0));
        } else {
            activeAdmissionCombo.getSelectionModel().clearSelection();
            updateAdmissionSummary(null);
        }
        applyFilter();
    }
}
