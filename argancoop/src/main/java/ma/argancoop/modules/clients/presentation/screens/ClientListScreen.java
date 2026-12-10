package ma.argancoop.modules.clients.presentation.screens;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import ma.argancoop.modules.clients.presentation.components.ClientTableComponent;
import org.springframework.stereotype.Component;

@Component
public class ClientListScreen extends VBox {

    private final ClientTableComponent clientTable;

    public ClientListScreen(ClientTableComponent clientTable) {
        this.clientTable = clientTable;
        init();
    }

    private void init() {
        getStyleClass().add("page-view");
        setSpacing(15);

        Label header = new Label("Clients");
        header.getStyleClass().add("page-view-title");

        HBox searchBar = new HBox(10);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        searchBar.getStyleClass().add("filter-bar");

        TextField searchField = new TextField();
        searchField.setPromptText("Rechercher un client...");
        searchField.getStyleClass().add("search-bar");
        searchField.setPrefWidth(300);

        Button addBtn = new Button("+ Nouveau Client");
        addBtn.getStyleClass().addAll("action-button", "primary");

        Button exportBtn = new Button("Exporter");
        exportBtn.getStyleClass().addAll("action-button", "export");

        searchBar.getChildren().addAll(searchField, addBtn, exportBtn);

        VBox.setVgrow(clientTable, Priority.ALWAYS);

        Label statusBar = new Label("Liste des clients");
        statusBar.getStyleClass().add("status-label");
        HBox statusBox = new HBox(statusBar);
        statusBox.getStyleClass().add("status-bar");

        getChildren().addAll(header, searchBar, clientTable, statusBox);
        setPadding(new Insets(20));
    }
}
