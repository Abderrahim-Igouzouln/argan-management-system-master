package ma.argancoop.modules.travailleurs.presentation.screens;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import ma.argancoop.modules.travailleurs.presentation.components.TravailleurTableComponent;
import org.springframework.stereotype.Component;

@Component
public class TravailleurListScreen extends VBox {

    private final TravailleurTableComponent travailleurTable;

    public TravailleurListScreen(TravailleurTableComponent travailleurTable) {
        this.travailleurTable = travailleurTable;
        init();
    }

    private void init() {
        getStyleClass().add("page-view");
        setSpacing(15);

        Label header = new Label("Travailleurs");
        header.getStyleClass().add("page-view-title");

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("action-bar");

        TextField searchField = new TextField();
        searchField.setPromptText("Rechercher un travailleur...");
        searchField.setPrefWidth(300);

        Button addBtn = new Button("+ Nouveau Travailleur");
        addBtn.getStyleClass().addAll("action-button", "primary");

        Button presenceBtn = new Button("Pointer la pr\u00E9sence");
        presenceBtn.getStyleClass().addAll("action-button", "secondary");

        Button refreshBtn = new Button("Actualiser");
        refreshBtn.getStyleClass().add("action-button");

        toolbar.getChildren().addAll(searchField, addBtn, presenceBtn, refreshBtn);

        VBox.setVgrow(travailleurTable, Priority.ALWAYS);

        HBox statusBar = new HBox();
        statusBar.getStyleClass().add("status-bar");
        Label statusLabel = new Label("Registre des travailleurs");
        statusLabel.getStyleClass().add("status-label");
        statusBar.getChildren().add(statusLabel);

        getChildren().addAll(header, toolbar, travailleurTable, statusBar);
        setPadding(new Insets(20));
    }
}
