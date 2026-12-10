package ma.argancoop.modules.matieres.presentation.screens;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import ma.argancoop.modules.matieres.presentation.components.MatiereTableComponent;
import org.springframework.stereotype.Component;

@Component
public class MatiereListScreen extends VBox {

    private final MatiereTableComponent matiereTable;

    public MatiereListScreen(MatiereTableComponent matiereTable) {
        this.matiereTable = matiereTable;
        init();
    }

    private void init() {
        getStyleClass().add("page-view");
        setSpacing(15);

        Label header = new Label("Mati\u00E8res Premi\u00E8res");
        header.getStyleClass().add("page-view-title");

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("action-bar");

        TextField searchField = new TextField();
        searchField.setPromptText("Rechercher une mati\u00E8re...");
        searchField.setPrefWidth(300);

        Button addBtn = new Button("+ Nouvelle Mati\u00E8re");
        addBtn.getStyleClass().addAll("action-button", "primary");

        Button refreshBtn = new Button("Actualiser");
        refreshBtn.getStyleClass().add("action-button");

        toolbar.getChildren().addAll(searchField, addBtn, refreshBtn);

        VBox.setVgrow(matiereTable, Priority.ALWAYS);

        HBox statusBar = new HBox();
        statusBar.getStyleClass().add("status-bar");
        Label statusLabel = new Label("Inventaire des mati\u00E8res premi\u00E8res");
        statusLabel.getStyleClass().add("status-label");
        statusBar.getChildren().add(statusLabel);

        getChildren().addAll(header, toolbar, matiereTable, statusBar);
        setPadding(new Insets(20));
    }
}
