package ma.argancoop.modules.dashboard.presentation.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.springframework.stereotype.Component;

@Component
public class StatCardComponent extends VBox {

    private final Text iconText = new Text();
    private final Label valueLabel = new Label("0");
    private final Label titleLabel = new Label();

    public StatCardComponent() {
        getStyleClass().add("stat-card");
        setAlignment(Pos.CENTER);
        setSpacing(8);
        setPadding(new Insets(20));
        setPrefWidth(200);
        setPrefHeight(140);

        iconText.getStyleClass().add("stat-icon");
        valueLabel.getStyleClass().add("stat-value");
        titleLabel.getStyleClass().add("stat-title");

        getChildren().addAll(iconText, valueLabel, titleLabel);
    }

    public void configure(String icon, String value, String title, String colorStyle) {
        iconText.setText(icon);
        valueLabel.setText(value);
        titleLabel.setText(title);
        getStyleClass().add(colorStyle);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }
}
