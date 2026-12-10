package hospital.ui;

import hospital.model.Admission;
import hospital.model.AdmissionStatus;
import hospital.model.DoctorPatientSummary;
import hospital.model.PatientCondition;
import hospital.model.Ward;
import hospital.service.HospitalService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;

/**
 * Module 8: Hospital Dashboard displaying KPI summary cards, critical alerts, ward capacity, and doctor workload.
 */
public class DashboardView extends ScrollPane {
    private final HospitalService service;

    private final Label totalRegisteredValue = new Label("0");
    private final Label totalAdmittedValue = new Label("0");
    private final Label totalDischargedValue = new Label("0");
    private final Label totalWardsValue = new Label("0");
    private final Label totalOccupiedValue = new Label("0");
    private final Label totalAvailableValue = new Label("0");
    private final Label criticalPatientsValue = new Label("0");
    private final Label bedUtilizationValue = new Label("0%");

    private final Label criticalBannerLabel = new Label();
    private final HBox criticalBanner = new HBox(10);

    private final TableView<Admission> activeInpatientsTable = new TableView<>();
    private final TableView<DoctorPatientSummary> doctorCountTable = new TableView<>();
    private final TableView<Ward> wardSummaryTable = new TableView<>();

    private final TextField searchField = new TextField();
    private final ComboBox<String> conditionFilter = new ComboBox<>();

    public DashboardView(HospitalService service) {
        this.service = service;
        setFitToWidth(true);
        setBackground(UiTheme.solidBg(UiTheme.BG_APP, 0));
        setBorder(null);

        VBox root = new VBox(16);
        root.setPadding(new Insets(20));
        root.setBackground(UiTheme.solidBg(UiTheme.BG_APP, 0));

        VBox header = UiTheme.createSectionHeader(
                "Hospital Executive Dashboard",
                "Real-time overview of inpatient admissions, bed availability, critical alerts, and doctor workload.");

        HBox row1 = new HBox(12,
                UiTheme.createKpiCard("Registered Patients", totalRegisteredValue, "Total patient profiles", UiTheme.ACCENT_BLUE),
                UiTheme.createKpiCard("Currently Admitted", totalAdmittedValue, "Active inpatients", UiTheme.PRIMARY),
                UiTheme.createKpiCard("Discharged Patients", totalDischargedValue, "Completed admissions", UiTheme.SUCCESS),
                UiTheme.createKpiCard("Critical Patients", criticalPatientsValue, "Immediate monitoring", UiTheme.DANGER));

        HBox row2 = new HBox(12,
                UiTheme.createKpiCard("Hospital Wards", totalWardsValue, "Operational wards", UiTheme.INFO),
                UiTheme.createKpiCard("Occupied Beds", totalOccupiedValue, "Currently in use", UiTheme.WARNING),
                UiTheme.createKpiCard("Available Beds", totalAvailableValue, "Ready for admission", UiTheme.SUCCESS),
                UiTheme.createKpiCard("Bed Occupancy Rate", bedUtilizationValue, "Occupied / Total beds", UiTheme.NEUTRAL));

        configureCriticalBanner();

        VBox inpatientsCard = buildActiveInpatientsCard();
        VBox doctorCard = buildDoctorWorkloadCard();
        VBox wardCard = buildWardSummaryCard();

        HBox lowerSplit = new HBox(14, doctorCard, wardCard);
        HBox.setHgrow(doctorCard, Priority.ALWAYS);
        HBox.setHgrow(wardCard, Priority.ALWAYS);

        root.getChildren().addAll(header, row1, row2, criticalBanner, inpatientsCard, lowerSplit);
        setContent(root);
        refresh();
    }

    private void configureCriticalBanner() {
        criticalBanner.setPadding(new Insets(10, 14, 10, 14));
        criticalBanner.setAlignment(Pos.CENTER_LEFT);
        criticalBanner.setBackground(UiTheme.solidBg(Color.web("#FEF2F2"), 8));
        criticalBanner.setBorder(UiTheme.lineBorder(Color.web("#FCA5A5"), 1, 8));

        Label tag = new Label("CRITICAL WATCH");
        tag.setFont(UiTheme.font(11, FontWeight.BOLD));
        tag.setTextFill(Color.WHITE);
        tag.setPadding(new Insets(3, 8, 3, 8));
        tag.setBackground(UiTheme.solidBg(UiTheme.DANGER, 4));

        criticalBannerLabel.setFont(UiTheme.font(13, FontWeight.SEMI_BOLD));
        criticalBannerLabel.setTextFill(Color.web("#991B1B"));
        criticalBannerLabel.setWrapText(true);

        criticalBanner.getChildren().addAll(tag, criticalBannerLabel);
    }

    private VBox buildActiveInpatientsCard() {
        VBox card = UiTheme.createCard(14);
        Label title = UiTheme.createCardTitle("Currently Admitted Inpatients");

        searchField.setPromptText("Search by patient ID, name, ward, or doctor...");
        searchField.setPrefWidth(280);
        searchField.textProperty().addListener((obs, o, n) -> applyInpatientFilter());

        conditionFilter.getItems().addAll("All Conditions", "Critical", "Recovering", "Stable", "Normal");
        conditionFilter.setValue("All Conditions");
        conditionFilter.valueProperty().addListener((obs, o, n) -> applyInpatientFilter());

        HBox toolbar = new HBox(10, title, UiTheme.createSpacer(), searchField, conditionFilter);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        TableColumn<Admission, String> admIdCol = new TableColumn<>("Admission ID");
        admIdCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAdmissionId()));

        TableColumn<Admission, String> patIdCol = new TableColumn<>("Patient ID");
        patIdCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatientId()));

        TableColumn<Admission, String> nameCol = new TableColumn<>("Patient Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatientName()));

        TableColumn<Admission, String> wardBedCol = new TableColumn<>("Ward / Bed");
        wardBedCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getWardNumber() + " (" + c.getValue().getBedNumber() + ")"));

        TableColumn<Admission, String> doctorCol = new TableColumn<>("Responsible Doctor");
        doctorCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDoctorName()));

        TableColumn<Admission, String> dateCol = new TableColumn<>("Admitted On");
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAdmissionDate().toString()));

        TableColumn<Admission, PatientCondition> condCol = new TableColumn<>("Condition");
        condCol.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(
                c.getValue().getCurrentCondition()));
        UiTheme.setConditionCellFactory(condCol);

        TableColumn<Admission, AdmissionStatus> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(
                c.getValue().getStatus()));
        UiTheme.setStatusCellFactory(statusCol);

        activeInpatientsTable.getColumns().addAll(java.util.List.of(
                admIdCol, patIdCol, nameCol, wardBedCol, doctorCol, dateCol, condCol, statusCol));
        UiTheme.configureTable(activeInpatientsTable);
        activeInpatientsTable.setPrefHeight(230);

        card.getChildren().addAll(toolbar, activeInpatientsTable);
        return card;
    }

    private VBox buildDoctorWorkloadCard() {
        VBox card = UiTheme.createCard(14);
        Label title = UiTheme.createCardTitle("Doctor-Wise Patient Count");

        TableColumn<DoctorPatientSummary, String> idCol = new TableColumn<>("Doctor ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDoctorId()));

        TableColumn<DoctorPatientSummary, String> nameCol = new TableColumn<>("Doctor Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDoctorName()));

        TableColumn<DoctorPatientSummary, String> specCol = new TableColumn<>("Specialization");
        specCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSpecialization()));

        TableColumn<DoctorPatientSummary, Number> activeCol = new TableColumn<>("Active");
        activeCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getActivePatients()));

        TableColumn<DoctorPatientSummary, Number> dischCol = new TableColumn<>("Discharged");
        dischCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getDischargedPatients()));

        TableColumn<DoctorPatientSummary, Number> totalCol = new TableColumn<>("Total");
        totalCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getTotalPatients()));

        doctorCountTable.getColumns().addAll(java.util.List.of(idCol, nameCol, specCol, activeCol, dischCol, totalCol));
        UiTheme.configureTable(doctorCountTable);
        doctorCountTable.setPrefHeight(210);

        card.getChildren().addAll(title, doctorCountTable);
        return card;
    }

    private VBox buildWardSummaryCard() {
        VBox card = UiTheme.createCard(14);
        Label title = UiTheme.createCardTitle("Ward & Bed Capacity Summary");

        TableColumn<Ward, String> noCol = new TableColumn<>("Ward");
        noCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getWardNumber()));

        TableColumn<Ward, String> nameCol = new TableColumn<>("Ward Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getWardName()));

        TableColumn<Ward, Number> capCol = new TableColumn<>("Capacity");
        capCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getTotalCapacity()));

        TableColumn<Ward, Number> occCol = new TableColumn<>("Occupied");
        occCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getOccupiedBeds()));

        TableColumn<Ward, Number> availCol = new TableColumn<>("Available");
        availCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getAvailableBedsCount()));

        wardSummaryTable.getColumns().addAll(java.util.List.of(noCol, nameCol, capCol, occCol, availCol));
        UiTheme.configureTable(wardSummaryTable);
        wardSummaryTable.setPrefHeight(210);

        card.getChildren().addAll(title, wardSummaryTable);
        return card;
    }

    private void applyInpatientFilter() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String condSelection = conditionFilter.getValue();

        ArrayList<Admission> filtered = new ArrayList<>();
        for (Admission adm : service.getActiveAdmissions()) {
            boolean matchesQuery = query.isEmpty()
                    || adm.getAdmissionId().toLowerCase().contains(query)
                    || adm.getPatientId().toLowerCase().contains(query)
                    || adm.getPatientName().toLowerCase().contains(query)
                    || adm.getWardNumber().toLowerCase().contains(query)
                    || adm.getDoctorName().toLowerCase().contains(query);
            boolean matchesCond = condSelection == null
                    || "All Conditions".equals(condSelection)
                    || adm.getCurrentCondition().getLabel().equalsIgnoreCase(condSelection);
            if (matchesQuery && matchesCond) {
                filtered.add(adm);
            }
        }
        activeInpatientsTable.setItems(FXCollections.observableArrayList(filtered));
    }

    public final void refresh() {
        totalRegisteredValue.setText(String.valueOf(service.getTotalRegisteredPatients()));
        totalAdmittedValue.setText(String.valueOf(service.getTotalAdmittedPatients()));
        totalDischargedValue.setText(String.valueOf(service.getTotalDischargedPatients()));
        totalWardsValue.setText(String.valueOf(service.getTotalWards()));
        totalOccupiedValue.setText(String.valueOf(service.getTotalOccupiedBeds()));
        totalAvailableValue.setText(String.valueOf(service.getTotalAvailableBeds()));

        int criticalCount = service.getCriticalPatientCount();
        criticalPatientsValue.setText(String.valueOf(criticalCount));

        int totalBeds = service.getTotalBedCapacity();
        int pct = totalBeds == 0 ? 0 : (int) Math.round((service.getTotalOccupiedBeds() * 100.0) / totalBeds);
        bedUtilizationValue.setText(pct + "%");

        if (criticalCount > 0) {
            StringBuilder names = new StringBuilder();
            for (Admission adm : service.getActiveAdmissions()) {
                if (adm.getCurrentCondition() == PatientCondition.CRITICAL) {
                    if (!names.isEmpty()) {
                        names.append(", ");
                    }
                    names.append(adm.getPatientName())
                            .append(" (")
                            .append(adm.getWardNumber())
                            .append("/")
                            .append(adm.getBedNumber())
                            .append(")");
                }
            }
            criticalBannerLabel.setText(criticalCount + " critical inpatient(s) require immediate attention: " + names);
            criticalBanner.setVisible(true);
            criticalBanner.setManaged(true);
        } else {
            criticalBanner.setVisible(false);
            criticalBanner.setManaged(false);
        }

        applyInpatientFilter();
        doctorCountTable.setItems(FXCollections.observableArrayList(service.getDoctorPatientSummaries()));
        wardSummaryTable.setItems(FXCollections.observableArrayList(service.getWards()));
    }
}
