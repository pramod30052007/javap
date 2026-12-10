package hospital.ui;

import hospital.service.HospitalService;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Main JavaFX desktop application shell for the Hospital Inpatient Management System.
 */
public class HospitalApp extends Application {
    private final HospitalService service = new HospitalService();

    private DashboardView dashboardView;
    private PatientRegistrationView patientView;
    private AdmissionView admissionView;
    private WardManagementView wardView;
    private DoctorManagementView doctorView;
    private ConditionMonitoringView conditionView;
    private TreatmentHistoryView treatmentView;
    private DischargeManagementView dischargeView;

    private final StackPane contentArea = new StackPane();
    private final ArrayList<Button> navButtons = new ArrayList<>();
    private Button activeNavButton;

    private final Label footerStatusLabel = new Label();

    @Override
    public void start(Stage primaryStage) {
        Runnable onDataChanged = this::refreshAllViews;

        dashboardView = new DashboardView(service);
        patientView = new PatientRegistrationView(service, onDataChanged);
        admissionView = new AdmissionView(service, onDataChanged);
        wardView = new WardManagementView(service, onDataChanged);
        doctorView = new DoctorManagementView(service, onDataChanged);
        conditionView = new ConditionMonitoringView(service, onDataChanged);
        treatmentView = new TreatmentHistoryView(service, onDataChanged);
        dischargeView = new DischargeManagementView(service, onDataChanged);

        BorderPane root = new BorderPane();
        root.setBackground(UiTheme.solidBg(UiTheme.BG_APP, 0));
        root.setLeft(buildSidebar());
        root.setTop(buildTopHeader());
        root.setCenter(contentArea);
        root.setBottom(buildFooter());

        switchView(navButtons.get(0), dashboardView);
        updateFooter();

        Scene scene = new Scene(root, 1280, 800);
        primaryStage.setTitle("CarePlus General Hospital - Inpatient Management System");
        primaryStage.setMinWidth(1080);
        primaryStage.setMinHeight(700);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private HBox buildTopHeader() {
        HospitalLogo logo = new HospitalLogo(false);

        Label dateBadge = new Label("Date: " + LocalDate.now());
        dateBadge.setFont(UiTheme.font(12, FontWeight.SEMI_BOLD));
        dateBadge.setTextFill(UiTheme.PRIMARY_DARK);
        dateBadge.setPadding(new Insets(6, 12, 6, 12));
        dateBadge.setBackground(UiTheme.solidBg(Color.web("#E6FFFA"), 16));
        dateBadge.setBorder(UiTheme.lineBorder(Color.web("#99F6E4"), 1, 16));

        Label modeBadge = new Label("JavaFX Desktop Edition (In-Memory)");
        modeBadge.setFont(UiTheme.font(11, FontWeight.MEDIUM));
        modeBadge.setTextFill(UiTheme.TEXT_MUTED);
        modeBadge.setPadding(new Insets(6, 12, 6, 12));
        modeBadge.setBackground(UiTheme.solidBg(UiTheme.BG_SUBTLE, 16));
        modeBadge.setBorder(UiTheme.lineBorder(UiTheme.BORDER_LIGHT, 1, 16));

        HBox header = new HBox(14, logo, UiTheme.createSpacer(), modeBadge, dateBadge);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12, 20, 12, 20));
        header.setBackground(UiTheme.solidBg(UiTheme.BG_HEADER, 0));
        header.setBorder(UiTheme.lineBorder(UiTheme.BORDER_LIGHT, 0, 0));
        return header;
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(6);
        sidebar.setPrefWidth(235);
        sidebar.setPadding(new Insets(18, 12, 18, 12));
        sidebar.setBackground(UiTheme.solidBg(UiTheme.BG_SIDEBAR, 0));

        Label navHeader = new Label("HOSPITAL MODULES");
        navHeader.setFont(UiTheme.font(11, FontWeight.BOLD));
        navHeader.setTextFill(Color.web("#94A3B8"));
        navHeader.setPadding(new Insets(0, 10, 8, 10));

        Button dashBtn = createNavButton("Dashboard Overview", () -> dashboardView);
        Button patBtn = createNavButton("Patient Registration", () -> patientView);
        Button admBtn = createNavButton("Patient Admission", () -> admissionView);
        Button wardBtn = createNavButton("Ward & Bed Management", () -> wardView);
        Button docBtn = createNavButton("Doctor Management", () -> doctorView);
        Button condBtn = createNavButton("Condition Monitoring", () -> conditionView);
        Button trtBtn = createNavButton("Treatment History", () -> treatmentView);
        Button disBtn = createNavButton("Discharge Management", () -> dischargeView);

        Label infoBox = new Label("CarePlus Inpatient Suite\nPure Java & JavaFX\nArrayList In-Memory Store");
        infoBox.setFont(UiTheme.font(11, FontWeight.NORMAL));
        infoBox.setTextFill(Color.web("#94A3B8"));
        infoBox.setPadding(new Insets(10));
        infoBox.setMaxWidth(Double.MAX_VALUE);
        infoBox.setBackground(UiTheme.solidBg(Color.web("#0A1D30"), 8));

        VBox spacer = new VBox();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        sidebar.getChildren().addAll(
                navHeader, dashBtn, patBtn, admBtn, wardBtn, docBtn, condBtn, trtBtn, disBtn, spacer, infoBox);
        return sidebar;
    }

    private Button createNavButton(String title, java.util.function.Supplier<Node> viewSupplier) {
        Button btn = new Button(title);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(10, 14, 10, 14));
        btn.setFont(UiTheme.font(13, FontWeight.SEMI_BOLD));
        btn.setTextFill(Color.web("#E2E8F0"));
        btn.setBackground(UiTheme.solidBg(Color.TRANSPARENT, 8));
        btn.setCursor(javafx.scene.Cursor.HAND);

        btn.setOnMouseEntered(e -> {
            if (btn != activeNavButton) {
                btn.setBackground(UiTheme.solidBg(UiTheme.BG_SIDEBAR_HOVER, 8));
            }
        });
        btn.setOnMouseExited(e -> {
            if (btn != activeNavButton) {
                btn.setBackground(UiTheme.solidBg(Color.TRANSPARENT, 8));
            }
        });
        btn.setOnAction(e -> switchView(btn, viewSupplier.get()));
        navButtons.add(btn);
        return btn;
    }

    private HBox buildFooter() {
        footerStatusLabel.setFont(UiTheme.font(12, FontWeight.MEDIUM));
        footerStatusLabel.setTextFill(UiTheme.TEXT_MUTED);

        HBox footer = new HBox(footerStatusLabel);
        footer.setPadding(new Insets(8, 20, 8, 20));
        footer.setBackground(UiTheme.solidBg(UiTheme.BG_WHITE, 0));
        footer.setBorder(UiTheme.lineBorder(UiTheme.BORDER_LIGHT, 1, 0));
        return footer;
    }

    private void switchView(Button button, Node view) {
        if (activeNavButton != null) {
            activeNavButton.setBackground(UiTheme.solidBg(Color.TRANSPARENT, 8));
            activeNavButton.setTextFill(Color.web("#E2E8F0"));
        }
        activeNavButton = button;
        activeNavButton.setBackground(UiTheme.solidBg(UiTheme.BG_SIDEBAR_ACTIVE, 8));
        activeNavButton.setTextFill(Color.WHITE);
        contentArea.getChildren().setAll(view);
        refreshAllViews();
    }

    private void refreshAllViews() {
        dashboardView.refresh();
        patientView.refresh();
        admissionView.refresh();
        wardView.refresh();
        doctorView.refresh();
        conditionView.refresh();
        treatmentView.refresh();
        dischargeView.refresh();
        updateFooter();
    }

    private void updateFooter() {
        footerStatusLabel.setText(
                "Registered: " + service.getTotalRegisteredPatients()
                        + "  |  Currently Admitted: " + service.getTotalAdmittedPatients()
                        + "  |  Discharged: " + service.getTotalDischargedPatients()
                        + "  |  Beds Available: " + service.getTotalAvailableBeds()
                        + "/" + service.getTotalBedCapacity()
                        + "  |  Critical Patients: " + service.getCriticalPatientCount());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
