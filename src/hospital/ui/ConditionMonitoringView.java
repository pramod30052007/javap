package hospital.ui;

import hospital.model.Admission;
import hospital.model.ConditionRecord;
import hospital.model.PatientCondition;
import hospital.service.HospitalService;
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
 * Module 5: Patient Condition Monitoring with live status updates and clinical condition history log.
 */
public class ConditionMonitoringView extends ScrollPane {
    private final HospitalService service;
    private final Runnable onDataChanged;

    private final ComboBox<Admission> admissionCombo = new ComboBox<>();
    private final ComboBox<PatientCondition> newConditionCombo = new ComboBox<>();
    private final TextField recordedByField = new TextField();
    private final TextArea notesArea = new TextArea();
    private final HBox currentConditionBadgeHolder = new HBox(8);

    private final TableView<Admission> liveConditionTable = new TableView<>();
    private final TableView<ConditionRecord> historyTable = new TableView<>();
    private final Label historyTitleLabel = new Label("Condition Update History");

    public ConditionMonitoringView(HospitalService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        setFitToWidth(true);
        setBackground(UiTheme.solidBg(UiTheme.BG_APP, 0));
        setBorder(null);

        VBox root = new VBox(16);
        root.setPadding(new Insets(20));
        root.setBackground(UiTheme.solidBg(UiTheme.BG_APP, 0));

        VBox header = UiTheme.createSectionHeader(
                "Patient Condition Monitoring",
                "Track and update inpatient clinical conditions (Normal, Stable, Critical, Recovering) with full audit history.");

        HBox tablesRow = new HBox(14, buildLiveInpatientsCard(), buildHistoryCard());
        root.getChildren().addAll(header, buildUpdateCard(), tablesRow);
        setContent(root);
        refresh();
    }

    private VBox buildUpdateCard() {
        VBox card = UiTheme.createCard(16);
        Label cardTitle = UiTheme.createCardTitle("Record Condition Update");

        admissionCombo.setPromptText("Select currently admitted patient");
        admissionCombo.valueProperty().addListener((obs, o, selected) -> onAdmissionSelected(selected));

        newConditionCombo.getItems().addAll(PatientCondition.values());
        newConditionCombo.setValue(PatientCondition.STABLE);

        recordedByField.setPromptText("Doctor / Nurse name");

        notesArea.setPromptText("Enter clinical vitals, observations, or status notes...");
        notesArea.setPrefRowCount(2);
        notesArea.setWrapText(true);

        currentConditionBadgeHolder.setAlignment(Pos.CENTER_LEFT);
        Label badgeLabel = UiTheme.createFieldLabel("Current Condition:");
        currentConditionBadgeHolder.getChildren().addAll(badgeLabel, UiTheme.createConditionBadge(null));

        HBox row1 = new HBox(12,
                UiTheme.createFormField("Admitted Patient *", admissionCombo),
                UiTheme.createFormField("New Condition *", newConditionCombo),
                UiTheme.createFormField("Recorded By", recordedByField));

        VBox notesBox = UiTheme.createFormField("Clinical Observation Notes", notesArea);

        Button updateBtn = UiTheme.createPrimaryButton("Update Patient Condition");
        updateBtn.setOnAction(e -> handleUpdateCondition());

        HBox bottomRow = new HBox(12, currentConditionBadgeHolder, UiTheme.createSpacer(), updateBtn);
        bottomRow.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(cardTitle, row1, notesBox, bottomRow);
        return card;
    }

    private VBox buildLiveInpatientsCard() {
        VBox card = UiTheme.createCard(14);
        HBox.setHgrow(card, Priority.ALWAYS);
        Label title = UiTheme.createCardTitle("Active Inpatients Status (Click to Inspect)");

        TableColumn<Admission, String> patCol = new TableColumn<>("Patient");
        patCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getPatientName() + " (" + c.getValue().getPatientId() + ")"));

        TableColumn<Admission, String> wardCol = new TableColumn<>("Ward / Bed");
        wardCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getWardNumber() + "/" + c.getValue().getBedNumber()));

        TableColumn<Admission, PatientCondition> condCol = new TableColumn<>("Condition");
        condCol.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(
                c.getValue().getCurrentCondition()));
        UiTheme.setConditionCellFactory(condCol);

        liveConditionTable.getColumns().addAll(java.util.List.of(patCol, wardCol, condCol));
        UiTheme.configureTable(liveConditionTable);
        liveConditionTable.setPrefHeight(260);
        liveConditionTable.getSelectionModel().selectedItemProperty().addListener((obs, o, selected) -> {
            if (selected != null) {
                admissionCombo.setValue(selected);
            }
        });

        card.getChildren().addAll(title, liveConditionTable);
        return card;
    }

    private VBox buildHistoryCard() {
        VBox card = UiTheme.createCard(14);
        HBox.setHgrow(card, Priority.ALWAYS);
        historyTitleLabel.setFont(UiTheme.font(15, javafx.scene.text.FontWeight.BOLD));
        historyTitleLabel.setTextFill(UiTheme.TEXT_DARK);

        TableColumn<ConditionRecord, String> timeCol = new TableColumn<>("Recorded At");
        timeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFormattedTimestamp()));

        TableColumn<ConditionRecord, PatientCondition> condCol = new TableColumn<>("Condition");
        condCol.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(
                c.getValue().getCondition()));
        UiTheme.setConditionCellFactory(condCol);

        TableColumn<ConditionRecord, String> byCol = new TableColumn<>("Recorded By");
        byCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRecordedBy()));

        TableColumn<ConditionRecord, String> noteCol = new TableColumn<>("Clinical Notes");
        noteCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNotes()));

        historyTable.getColumns().addAll(java.util.List.of(timeCol, condCol, byCol, noteCol));
        UiTheme.configureTable(historyTable);
        historyTable.setPrefHeight(260);

        card.getChildren().addAll(historyTitleLabel, historyTable);
        return card;
    }

    private void onAdmissionSelected(Admission admission) {
        currentConditionBadgeHolder.getChildren().set(1,
                UiTheme.createConditionBadge(admission == null ? null : admission.getCurrentCondition()));

        if (admission == null) {
            historyTitleLabel.setText("Condition Update History");
            historyTable.setItems(FXCollections.observableArrayList());
            return;
        }
        newConditionCombo.setValue(admission.getCurrentCondition());
        recordedByField.setText(admission.getDoctorName());
        historyTitleLabel.setText("Condition History: " + admission.getPatientName()
                + " (" + admission.getAdmissionId() + ")");
        ArrayList<ConditionRecord> reversed = new ArrayList<>(admission.getConditionHistory());
        java.util.Collections.reverse(reversed);
        historyTable.setItems(FXCollections.observableArrayList(reversed));
    }

    private void handleUpdateCondition() {
        try {
            Admission selected = admissionCombo.getValue();
            ConditionRecord record = service.updatePatientCondition(
                    selected,
                    newConditionCombo.getValue(),
                    notesArea.getText(),
                    recordedByField.getText());

            notesArea.clear();
            refresh();
            admissionCombo.setValue(selected);
            onAdmissionSelected(selected);
            onDataChanged.run();
            UiTheme.showInfo(
                    "Condition Updated",
                    selected.getPatientName() + "'s condition updated to " + record.getCondition().getLabel() + ".");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            UiTheme.showError("Condition Update Error", ex.getMessage());
        }
    }

    public final void refresh() {
        Admission previous = admissionCombo.getValue();
        ArrayList<Admission> active = service.getActiveAdmissions();
        admissionCombo.setItems(FXCollections.observableArrayList(active));
        liveConditionTable.setItems(FXCollections.observableArrayList(active));

        if (previous != null && active.contains(previous)) {
            admissionCombo.setValue(previous);
            onAdmissionSelected(previous);
        } else if (!active.isEmpty()) {
            admissionCombo.setValue(active.get(0));
            onAdmissionSelected(active.get(0));
        } else {
            onAdmissionSelected(null);
        }
    }
}
