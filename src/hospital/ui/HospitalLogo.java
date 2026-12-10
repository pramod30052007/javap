package hospital.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;

/**
 * Custom programmatic JavaFX vector hospital logo and title banner.
 */
public class HospitalLogo extends HBox {

    public HospitalLogo(boolean darkBackground) {
        setSpacing(12);
        setAlignment(Pos.CENTER_LEFT);

        Circle outerCircle = new Circle(20, UiTheme.PRIMARY);
        outerCircle.setStroke(Color.web("#5EEAD4"));
        outerCircle.setStrokeWidth(2);

        Rectangle verticalCross = new Rectangle(6, 20, Color.WHITE);
        verticalCross.setArcWidth(2);
        verticalCross.setArcHeight(2);

        Rectangle horizontalCross = new Rectangle(20, 6, Color.WHITE);
        horizontalCross.setArcWidth(2);
        horizontalCross.setArcHeight(2);

        StackPane emblem = new StackPane(outerCircle, verticalCross, horizontalCross);

        Label hospitalName = new Label("CarePlus General Hospital");
        hospitalName.setFont(UiTheme.font(16, FontWeight.BOLD));
        hospitalName.setTextFill(darkBackground ? Color.WHITE : UiTheme.TEXT_DARK);

        Label systemTag = new Label("Inpatient Management System");
        systemTag.setFont(UiTheme.font(11, FontWeight.MEDIUM));
        systemTag.setTextFill(darkBackground ? Color.web("#94A3B8") : UiTheme.TEXT_MUTED);

        VBox textGroup = new VBox(1, hospitalName, systemTag);
        textGroup.setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(emblem, textGroup);
    }
}
