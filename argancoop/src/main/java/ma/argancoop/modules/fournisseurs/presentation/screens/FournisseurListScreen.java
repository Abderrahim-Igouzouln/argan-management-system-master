package ma.argancoop.modules.fournisseurs.presentation.screens;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import ma.argancoop.modules.fournisseurs.presentation.components.FournisseurTableComponent;
import org.springframework.stereotype.Component;

@Component
public class FournisseurListScreen extends VBox {

    private final FournisseurTableComponent fournisseurTable;

    public FournisseurListScreen(FournisseurTableComponent fournisseurTable) {
        this.fournisseurTable = fournisseurTable;
        init();
    }

    private void init() {
        getStyleClass().add("page-view");
        setSpacing(15);

        Label header = new Label("Fournisseurs");
        header.getStyleClass().add("page-view-title");

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("action-bar");

        TextField searchField = new TextField();
        searchField.setPromptText("Rechercher un fournisseur...");
        searchField.setPrefWidth(300);

        Button addBtn = new Button("+ Nouveau Fournisseur");
        addBtn.getStyleClass().addAll("action-button", "primary");

        Button refreshBtn = new Button("Actualiser");
        refreshBtn.getStyleClass().add("action-button");

        toolbar.getChildren().addAll(searchField, addBtn, refreshBtn);

        VBox.setVgrow(fournisseurTable, Priority.ALWAYS);

        HBox statusBar = new HBox();
        statusBar.getStyleClass().add("status-bar");
        Label statusLabel = new Label("Liste des fournisseurs");
        statusLabel.getStyleClass().add("status-label");
        statusBar.getChildren().add(statusLabel);

        getChildren().addAll(header, toolbar, fournisseurTable, statusBar);
        setPadding(new Insets(20));
    }
}
