package hospital.ui;

import hospital.model.Admission;
import hospital.model.Bed;
import hospital.model.Ward;
import hospital.service.HospitalService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;

/**
 * Module 3: Ward Management displaying ward bed capacity, availability, and interactive bed status map.
 */
public class WardManagementView extends ScrollPane {
    private final HospitalService service;
    private final Runnable onDataChanged;

    private final TextField wardNumberField = new TextField();
    private final TextField wardNameField = new TextField();
    private final TextField departmentField = new TextField();
    private final TextField capacityField = new TextField();

    private final TableView<Ward> wardTable = new TableView<>();
    private final Label selectedWardLabel = new Label("Select a ward above to inspect individual beds.");
    private final FlowPane bedMatrixPane = new FlowPane(10, 10);

    public WardManagementView(HospitalService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        setFitToWidth(true);
        setBackground(UiTheme.solidBg(UiTheme.BG_APP, 0));
        setBorder(null);

        VBox root = new VBox(16);
        root.setPadding(new Insets(20));
        root.setBackground(UiTheme.solidBg(UiTheme.BG_APP, 0));

        VBox header = UiTheme.createSectionHeader(
                "Ward & Bed Management",
                "Monitor ward capacity, track occupied and available beds, and create new hospital wards.");

        root.getChildren().addAll(header, buildAddWardCard(), buildWardsTableCard(), buildBedMatrixCard());
        setContent(root);
        refresh();
    }

    private VBox buildAddWardCard() {
        VBox card = UiTheme.createCard(16);
        Label cardTitle = UiTheme.createCardTitle("Add New Hospital Ward");

        wardNumberField.setPromptText("e.g., W-301");
        wardNameField.setPromptText("e.g., Cardiology Step-Down Ward");
        departmentField.setPromptText("e.g., Cardiology");
        capacityField.setPromptText("e.g., 8");

        HBox row = new HBox(12,
                UiTheme.createFormField("Ward Number *", wardNumberField),
                UiTheme.createFormField("Ward Name *", wardNameField),
                UiTheme.createFormField("Department *", departmentField),
                UiTheme.createFormField("Bed Capacity *", capacityField));

        Button addBtn = UiTheme.createPrimaryButton("Create Ward");
        addBtn.setOnAction(e -> handleAddWard());

        HBox actions = new HBox(addBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(cardTitle, row, actions);
        return card;
    }

    private VBox buildWardsTableCard() {
        VBox card = UiTheme.createCard(16);
        Label cardTitle = UiTheme.createCardTitle("Hospital Wards Overview");

        TableColumn<Ward, String> noCol = new TableColumn<>("Ward Number");
        noCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getWardNumber()));

        TableColumn<Ward, String> nameCol = new TableColumn<>("Ward Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getWardName()));

        TableColumn<Ward, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDepartment()));

        TableColumn<Ward, Number> capCol = new TableColumn<>("Total Capacity");
        capCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getTotalCapacity()));

        TableColumn<Ward, Number> occCol = new TableColumn<>("Occupied Beds");
        occCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getOccupiedBeds()));

        TableColumn<Ward, Number> availCol = new TableColumn<>("Available Beds");
        availCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getAvailableBedsCount()));

        TableColumn<Ward, String> statusCol = new TableColumn<>("Availability Status");
        statusCol.setCellValueFactory(c -> {
            int avail = c.getValue().getAvailableBedsCount();
            return new SimpleStringProperty(avail == 0 ? "FULL" : avail + " Beds Open");
        });

        wardTable.getColumns().addAll(java.util.List.of(noCol, nameCol, deptCol, capCol, occCol, availCol, statusCol));
        UiTheme.configureTable(wardTable);
        wardTable.setPrefHeight(200);
        wardTable.getSelectionModel().selectedItemProperty().addListener((obs, o, selected) -> renderBedMatrix(selected));

        card.getChildren().addAll(cardTitle, wardTable);
        return card;
    }

    private VBox buildBedMatrixCard() {
        VBox card = UiTheme.createCard(16);
        Label cardTitle = UiTheme.createCardTitle("Ward Bed Allocation Map");
        selectedWardLabel.setFont(UiTheme.font(12, FontWeight.MEDIUM));
        selectedWardLabel.setTextFill(UiTheme.TEXT_MUTED);

        bedMatrixPane.setPadding(new Insets(6, 0, 4, 0));

        card.getChildren().addAll(cardTitle, selectedWardLabel, bedMatrixPane);
        return card;
    }

    private void renderBedMatrix(Ward ward) {
        bedMatrixPane.getChildren().clear();
        if (ward == null) {
            selectedWardLabel.setText("Select a ward above to inspect individual beds.");
            return;
        }
        selectedWardLabel.setText(
                ward.getWardNumber() + " - " + ward.getWardName() + " (" + ward.getOccupiedBeds()
                        + " occupied, " + ward.getAvailableBedsCount() + " available)");

        for (Bed bed : ward.getBeds()) {
            VBox bedCard = new VBox(5);
            bedCard.setPadding(new Insets(10, 12, 10, 12));
            bedCard.setPrefWidth(175);

            Label bedTitle = new Label(bed.getBedNumber());
            bedTitle.setFont(UiTheme.font(13, FontWeight.BOLD));

            Label stateBadge = new Label(bed.isOccupied() ? "OCCUPIED" : "AVAILABLE");
            stateBadge.setFont(UiTheme.font(10, FontWeight.BOLD));
            stateBadge.setPadding(new Insets(2, 7, 2, 7));

            Label occupantInfo = new Label();
            occupantInfo.setFont(UiTheme.font(11, FontWeight.NORMAL));
            occupantInfo.setWrapText(true);

            if (bed.isOccupied()) {
                bedCard.setBackground(UiTheme.solidBg(Color.web("#FEF2F2"), 8));
                bedCard.setBorder(UiTheme.lineBorder(Color.web("#FCA5A5"), 1.2, 8));
                bedTitle.setTextFill(Color.web("#991B1B"));
                stateBadge.setTextFill(Color.WHITE);
                stateBadge.setBackground(UiTheme.solidBg(UiTheme.DANGER, 10));

                Admission adm = service.findAdmissionById(bed.getCurrentAdmissionId());
                String text = adm != null
                        ? adm.getPatientName() + "\n(" + adm.getPatientId() + " | " + adm.getCurrentCondition().getLabel() + ")"
                        : "Assigned: " + bed.getCurrentAdmissionId();
                occupantInfo.setText(text);
                occupantInfo.setTextFill(Color.web("#7F1D1D"));
            } else {
                bedCard.setBackground(UiTheme.solidBg(Color.web("#F0FDF4"), 8));
                bedCard.setBorder(UiTheme.lineBorder(Color.web("#86EFAC"), 1.2, 8));
                bedTitle.setTextFill(Color.web("#166534"));
                stateBadge.setTextFill(Color.WHITE);
                stateBadge.setBackground(UiTheme.solidBg(UiTheme.SUCCESS, 10));
                occupantInfo.setText("Ready for patient assignment");
                occupantInfo.setTextFill(Color.web("#15803D"));
            }

            bedCard.getChildren().addAll(bedTitle, stateBadge, occupantInfo);
            bedMatrixPane.getChildren().add(bedCard);
        }
    }

    private void handleAddWard() {
        try {
            int capacity;
            try {
                capacity = Integer.parseInt(capacityField.getText().trim());
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Please enter a valid numeric bed capacity.");
            }
            Ward ward = service.addWard(
                    wardNumberField.getText(),
                    wardNameField.getText(),
                    departmentField.getText(),
                    capacity);

            wardNumberField.clear();
            wardNameField.clear();
            departmentField.clear();
            capacityField.clear();
            refresh();
            wardTable.getSelectionModel().select(ward);
            onDataChanged.run();
            UiTheme.showInfo("Ward Added", "Ward " + ward.getWardNumber() + " (" + ward.getTotalCapacity() + " beds) created.");
        } catch (IllegalArgumentException ex) {
            UiTheme.showError("Ward Creation Error", ex.getMessage());
        }
    }

    public final void refresh() {
        Ward previouslySelected = wardTable.getSelectionModel().getSelectedItem();
        wardTable.setItems(FXCollections.observableArrayList(service.getWards()));
        if (previouslySelected != null && service.getWards().contains(previouslySelected)) {
            wardTable.getSelectionModel().select(previouslySelected);
            renderBedMatrix(previouslySelected);
        } else if (!service.getWards().isEmpty()) {
            wardTable.getSelectionModel().selectFirst();
            renderBedMatrix(wardTable.getSelectionModel().getSelectedItem());
        }
    }
}
