package ma.argancoop.modules.admin.presentation.components;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

@Component
public class AuditLogTableComponent extends VBox {

    private final TableView<AuditLogEntry> tableView = new TableView<>();
    private final ObservableList<AuditLogEntry> entries = FXCollections.observableArrayList();

    public AuditLogTableComponent() {
        getStyleClass().add("audit-log-table");
        setSpacing(10);
        setPadding(new Insets(10));

        Label title = new Label("Journal d'Audit");
        title.getStyleClass().add("section-title");

        TableColumn<AuditLogEntry, String> actionCol = new TableColumn<>("Action");
        actionCol.setCellValueFactory(new PropertyValueFactory<>("action"));
        actionCol.setPrefWidth(150);

        TableColumn<AuditLogEntry, String> userCol = new TableColumn<>("Utilisateur");
        userCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        userCol.setPrefWidth(150);

        TableColumn<AuditLogEntry, String> detailsCol = new TableColumn<>("D\u00E9tails");
        detailsCol.setCellValueFactory(new PropertyValueFactory<>("details"));
        detailsCol.setPrefWidth(300);

        TableColumn<AuditLogEntry, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        dateCol.setPrefWidth(180);

        tableView.getColumns().addAll(actionCol, userCol, detailsCol, dateCol);
        tableView.setItems(entries);
        tableView.getStyleClass().add("data-table");

        getChildren().addAll(title, tableView);
    }

    public void setEntries(ObservableList<AuditLogEntry> entries) {
        this.entries.setAll(entries);
    }

    public static class AuditLogEntry {
        private final String action;
        private final String username;
        private final String details;
        private final String timestamp;

        public AuditLogEntry(String action, String username, String details, String timestamp) {
            this.action = action;
            this.username = username;
            this.details = details;
            this.timestamp = timestamp;
        }

        public String getAction() { return action; }
        public String getUsername() { return username; }
        public String getDetails() { return details; }
        public String getTimestamp() { return timestamp; }
    }
}
