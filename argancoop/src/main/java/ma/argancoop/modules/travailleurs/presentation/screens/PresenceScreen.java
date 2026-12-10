package ma.argancoop.modules.travailleurs.presentation.screens;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import ma.argancoop.modules.travailleurs.presentation.components.FeuillePresenceComponent;
import org.springframework.stereotype.Component;

@Component
public class PresenceScreen extends VBox {

    private final FeuillePresenceComponent feuillePresence;

    public PresenceScreen(FeuillePresenceComponent feuillePresence) {
        this.feuillePresence = feuillePresence;
        init();
    }

    private void init() {
        getStyleClass().add("page-view");
        setSpacing(15);

        Label header = new Label("Gestion des Pr\u00E9sences");
        header.getStyleClass().add("page-view-title");

        HBox controls = new HBox(10);
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.getStyleClass().add("action-bar");

        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText("S\u00E9lectionner une date");

        Button markAllBtn = new Button("Tout pr\u00E9sent");
        markAllBtn.getStyleClass().addAll("action-button", "primary");

        Button saveBtn = new Button("Enregistrer");
        saveBtn.getStyleClass().addAll("action-button", "success");

        controls.getChildren().addAll(new Label("Date:"), datePicker, markAllBtn, saveBtn);

        VBox.setVgrow(feuillePresence, Priority.ALWAYS);

        HBox statusBar = new HBox();
        statusBar.getStyleClass().add("status-bar");
        Label statusLabel = new Label("Feuille de pr\u00E9sence");
        statusLabel.getStyleClass().add("status-label");
        statusBar.getChildren().add(statusLabel);

        getChildren().addAll(header, controls, feuillePresence, statusBar);
        setPadding(new Insets(20));
    }
}
