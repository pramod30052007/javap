package hospital.ui;

import hospital.model.AdmissionStatus;
import hospital.model.PatientCondition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Pure JavaFX programmatic styling, reusable layout builders, badges, and alert helpers.
 */
public final class UiTheme {

    public static final Color BG_APP = Color.web("#F3F6FA");
    public static final Color BG_WHITE = Color.WHITE;
    public static final Color BG_SIDEBAR = Color.web("#0F2942");
    public static final Color BG_SIDEBAR_HOVER = Color.web("#183B5E");
    public static final Color BG_SIDEBAR_ACTIVE = Color.web("#0D7377");
    public static final Color BG_HEADER = Color.WHITE;
    public static final Color BG_SUBTLE = Color.web("#F8FAFC");

    public static final Color PRIMARY = Color.web("#0D7377");
    public static final Color PRIMARY_DARK = Color.web("#095659");
    public static final Color ACCENT_BLUE = Color.web("#1D4ED8");
    public static final Color DANGER = Color.web("#DC2626");
    public static final Color DANGER_DARK = Color.web("#B91C1C");
    public static final Color WARNING = Color.web("#D97706");
    public static final Color SUCCESS = Color.web("#15803D");
    public static final Color INFO = Color.web("#0284C7");
    public static final Color NEUTRAL = Color.web("#475569");

    public static final Color TEXT_DARK = Color.web("#0F172A");
    public static final Color TEXT_MUTED = Color.web("#64748B");
    public static final Color BORDER_LIGHT = Color.web("#DCE4EE");

    private static final String FONT_FAMILY = "Segoe UI";

    private UiTheme() {
    }

    public static Font font(double size, FontWeight weight) {
        return Font.font(FONT_FAMILY, weight, size);
    }

    public static Background solidBg(Color color, double radius) {
        return new Background(new BackgroundFill(color, new CornerRadii(radius), Insets.EMPTY));
    }

    public static Border lineBorder(Color color, double width, double radius) {
        return new Border(new BorderStroke(
                color, BorderStrokeStyle.SOLID, new CornerRadii(radius), new BorderWidths(width)));
    }

    public static DropShadow cardShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(10);
        shadow.setOffsetY(2);
        shadow.setColor(Color.rgb(15, 23, 42, 0.06));
        return shadow;
    }

    public static VBox createCard(double padding) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(padding));
        card.setBackground(solidBg(BG_WHITE, 10));
        card.setBorder(lineBorder(BORDER_LIGHT, 1, 10));
        card.setEffect(cardShadow());
        return card;
    }

    public static Label createPageTitle(String title, String subtitle) {
        Label label = new Label(title);
        label.setFont(font(22, FontWeight.BOLD));
        label.setTextFill(TEXT_DARK);
        return label;
    }

    public static VBox createSectionHeader(String title, String subtitle) {
        Label titleLabel = new Label(title);
        titleLabel.setFont(font(22, FontWeight.BOLD));
        titleLabel.setTextFill(TEXT_DARK);

        Label subLabel = new Label(subtitle);
        subLabel.setFont(font(13, FontWeight.NORMAL));
        subLabel.setTextFill(TEXT_MUTED);
        subLabel.setWrapText(true);

        VBox box = new VBox(3, titleLabel, subLabel);
        return box;
    }

    public static Label createCardTitle(String title) {
        Label label = new Label(title);
        label.setFont(font(15, FontWeight.BOLD));
        label.setTextFill(TEXT_DARK);
        return label;
    }

    public static Label createFieldLabel(String text) {
        Label label = new Label(text);
        label.setFont(font(12, FontWeight.SEMI_BOLD));
        label.setTextFill(TEXT_DARK);
        return label;
    }

    public static VBox createFormField(String labelText, Control control) {
        control.setMaxWidth(Double.MAX_VALUE);
        VBox box = new VBox(4, createFieldLabel(labelText), control);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    public static Button createPrimaryButton(String text) {
        return createStyledButton(text, PRIMARY, PRIMARY_DARK, Color.WHITE);
    }

    public static Button createSecondaryButton(String text) {
        return createStyledButton(text, Color.web("#E2E8F0"), Color.web("#CBD5E1"), TEXT_DARK);
    }

    public static Button createDangerButton(String text) {
        return createStyledButton(text, DANGER, DANGER_DARK, Color.WHITE);
    }

    public static Button createAccentButton(String text) {
        return createStyledButton(text, ACCENT_BLUE, Color.web("#1E40AF"), Color.WHITE);
    }

    public static Button createStyledButton(String text, Color base, Color hover, Color textColor) {
        Button button = new Button(text);
        button.setFont(font(13, FontWeight.SEMI_BOLD));
        button.setTextFill(textColor);
        button.setPadding(new Insets(8, 16, 8, 16));
        button.setCursor(Cursor.HAND);
        button.setBackground(solidBg(base, 6));
        button.setOnMouseEntered(e -> button.setBackground(solidBg(hover, 6)));
        button.setOnMouseExited(e -> button.setBackground(solidBg(base, 6)));
        return button;
    }

    public static VBox createKpiCard(String title, Label valueLabel, String caption, Color accentColor) {
        Region topBar = new Region();
        topBar.setPrefHeight(4);
        topBar.setMaxWidth(Double.MAX_VALUE);
        topBar.setBackground(solidBg(accentColor, 2));

        Label titleLabel = new Label(title);
        titleLabel.setFont(font(12, FontWeight.SEMI_BOLD));
        titleLabel.setTextFill(TEXT_MUTED);

        valueLabel.setFont(font(26, FontWeight.BOLD));
        valueLabel.setTextFill(TEXT_DARK);

        Label captionLabel = new Label(caption);
        captionLabel.setFont(font(11, FontWeight.NORMAL));
        captionLabel.setTextFill(accentColor);
        captionLabel.setWrapText(true);

        VBox card = new VBox(6, topBar, titleLabel, valueLabel, captionLabel);
        card.setPadding(new Insets(12, 14, 14, 14));
        card.setBackground(solidBg(BG_WHITE, 10));
        card.setBorder(lineBorder(BORDER_LIGHT, 1, 10));
        card.setEffect(cardShadow());
        card.setMinWidth(185);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    public static <T> void configureTable(TableView<T> table) {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setBorder(lineBorder(BORDER_LIGHT, 1, 6));
        table.setBackground(solidBg(BG_WHITE, 6));
        table.setPlaceholder(new Label("No matching records found."));
    }

    public static Label createConditionBadge(PatientCondition condition) {
        Label badge = new Label(condition == null ? "-" : condition.getLabel());
        badge.setFont(font(11, FontWeight.BOLD));
        badge.setPadding(new Insets(3, 9, 3, 9));
        badge.setAlignment(Pos.CENTER);

        if (condition == null) {
            badge.setTextFill(NEUTRAL);
            badge.setBackground(solidBg(Color.web("#E2E8F0"), 12));
            return badge;
        }

        switch (condition) {
            case CRITICAL -> {
                badge.setTextFill(Color.web("#991B1B"));
                badge.setBackground(solidBg(Color.web("#FEE2E2"), 12));
            }
            case STABLE -> {
                badge.setTextFill(Color.web("#1E40AF"));
                badge.setBackground(solidBg(Color.web("#DBEAFE"), 12));
            }
            case RECOVERING -> {
                badge.setTextFill(Color.web("#92400E"));
                badge.setBackground(solidBg(Color.web("#FEF3C7"), 12));
            }
            case NORMAL -> {
                badge.setTextFill(Color.web("#166534"));
                badge.setBackground(solidBg(Color.web("#DCFCE7"), 12));
            }
        }
        return badge;
    }

    public static Label createStatusBadge(AdmissionStatus status) {
        Label badge = new Label(status == null ? "-" : status.getLabel());
        badge.setFont(font(11, FontWeight.BOLD));
        badge.setPadding(new Insets(3, 9, 3, 9));
        if (status == AdmissionStatus.ADMITTED) {
            badge.setTextFill(Color.web("#0F766E"));
            badge.setBackground(solidBg(Color.web("#CCFBF1"), 12));
        } else {
            badge.setTextFill(Color.web("#475569"));
            badge.setBackground(solidBg(Color.web("#E2E8F0"), 12));
        }
        return badge;
    }

    public static <S> void setConditionCellFactory(TableColumn<S, PatientCondition> column) {
        column.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(PatientCondition item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    setGraphic(createConditionBadge(item));
                    setText(null);
                    setAlignment(Pos.CENTER_LEFT);
                }
            }
        });
    }

    public static <S> void setStatusCellFactory(TableColumn<S, AdmissionStatus> column) {
        column.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(AdmissionStatus item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    setGraphic(createStatusBadge(item));
                    setText(null);
                    setAlignment(Pos.CENTER_LEFT);
                }
            }
        });
    }

    public static void showInfo(String title, String message) {
        showAlert(Alert.AlertType.INFORMATION, title, message);
    }

    public static void showError(String title, String message) {
        showAlert(Alert.AlertType.ERROR, title, message);
    }

    public static void showWarning(String title, String message) {
        showAlert(Alert.AlertType.WARNING, title, message);
    }

    private static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static Node createSpacer() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return spacer;
    }
}
