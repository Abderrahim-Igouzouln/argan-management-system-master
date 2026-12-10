package ma.argancoop.modules.employes.presentation.screens;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import ma.argancoop.modules.employes.presentation.components.EmployeTableComponent;
import org.springframework.stereotype.Component;

@Component
public class EmployeListScreen extends VBox {

    private final EmployeTableComponent employeTable;

    public EmployeListScreen(EmployeTableComponent employeTable) {
        this.employeTable = employeTable;
        init();
    }

    private void init() {
        getStyleClass().add("page-view");
        setSpacing(15);

        Label header = new Label("Employ\u00E9s");
        header.getStyleClass().add("page-view-title");

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("action-bar");

        TextField searchField = new TextField();
        searchField.setPromptText("Rechercher un employ\u00E9...");
        searchField.setPrefWidth(300);

        Button addBtn = new Button("+ Nouvel Employ\u00E9");
        addBtn.getStyleClass().addAll("action-button", "primary");

        Button refreshBtn = new Button("Actualiser");
        refreshBtn.getStyleClass().add("action-button");

        toolbar.getChildren().addAll(searchField, addBtn, refreshBtn);

        VBox.setVgrow(employeTable, Priority.ALWAYS);

        HBox statusBar = new HBox();
        statusBar.getStyleClass().add("status-bar");
        Label statusLabel = new Label("Liste des employ\u00E9s");
        statusLabel.getStyleClass().add("status-label");
        statusBar.getChildren().add(statusLabel);

        getChildren().addAll(header, toolbar, employeTable, statusBar);
        setPadding(new Insets(20));
    }
}
