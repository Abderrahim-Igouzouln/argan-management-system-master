package ma.argancoop.modules.emballages.presentation.screens;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import ma.argancoop.modules.emballages.presentation.components.EmballageTableComponent;
import org.springframework.stereotype.Component;

@Component
public class EmballageListScreen extends VBox {

    private final EmballageTableComponent emballageTable;

    public EmballageListScreen(EmballageTableComponent emballageTable) {
        this.emballageTable = emballageTable;
        init();
    }

    private void init() {
        getStyleClass().add("page-view");
        setSpacing(15);

        Label header = new Label("Emballages");
        header.getStyleClass().add("page-view-title");

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("action-bar");

        TextField searchField = new TextField();
        searchField.setPromptText("Rechercher un emballage...");
        searchField.setPrefWidth(300);

        Button addBtn = new Button("+ Nouvel Emballage");
        addBtn.getStyleClass().addAll("action-button", "primary");

        Button refreshBtn = new Button("Actualiser");
        refreshBtn.getStyleClass().add("action-button");

        toolbar.getChildren().addAll(searchField, addBtn, refreshBtn);

        VBox.setVgrow(emballageTable, Priority.ALWAYS);

        HBox statusBar = new HBox();
        statusBar.getStyleClass().add("status-bar");
        Label statusLabel = new Label("Gestion des emballages");
        statusLabel.getStyleClass().add("status-label");
        statusBar.getChildren().add(statusLabel);

        getChildren().addAll(header, toolbar, emballageTable, statusBar);
        setPadding(new Insets(20));
    }
}
