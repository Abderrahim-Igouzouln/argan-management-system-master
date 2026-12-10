package ma.argancoop.modules.admin.presentation.components;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

@Component
public class UserManagementTableComponent extends VBox {

    private final TableView<UserEntry> tableView = new TableView<>();
    private final ObservableList<UserEntry> users = FXCollections.observableArrayList();
    private final Button addUserBtn = new Button("+ Ajouter");

    public UserManagementTableComponent() {
        getStyleClass().add("user-management-table");
        setSpacing(10);
        setPadding(new Insets(10));

        Label title = new Label("Gestion des Utilisateurs");
        title.getStyleClass().add("section-title");

        HBox toolbar = new HBox(10);
        toolbar.getStyleClass().add("toolbar");
        addUserBtn.getStyleClass().add("btn-primary");
        toolbar.getChildren().add(addUserBtn);

        TableColumn<UserEntry, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(60);

        TableColumn<UserEntry, String> usernameCol = new TableColumn<>("Nom d'utilisateur");
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        usernameCol.setPrefWidth(180);

        TableColumn<UserEntry, String> roleCol = new TableColumn<>("R\u00F4le");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        roleCol.setPrefWidth(120);

        TableColumn<UserEntry, Boolean> enabledCol = new TableColumn<>("Actif");
        enabledCol.setCellValueFactory(new PropertyValueFactory<>("enabled"));
        enabledCol.setPrefWidth(80);

        TableColumn<UserEntry, String> actionsCol = new TableColumn<>("Actions");
        actionsCol.setCellValueFactory(new PropertyValueFactory<>("actionsPlaceholder"));
        actionsCol.setPrefWidth(150);

        tableView.getColumns().addAll(idCol, usernameCol, roleCol, enabledCol, actionsCol);
        tableView.setItems(users);
        tableView.getStyleClass().add("data-table");

        getChildren().addAll(title, toolbar, tableView);
    }

    public void setUsers(ObservableList<UserEntry> users) {
        this.users.setAll(users);
    }

    public Button getAddUserBtn() {
        return addUserBtn;
    }

    public static class UserEntry {
        private final Long id;
        private final String username;
        private final String role;
        private final boolean enabled;
        private final String actionsPlaceholder;

        public UserEntry(Long id, String username, String role, boolean enabled) {
            this.id = id;
            this.username = username;
            this.role = role;
            this.enabled = enabled;
            this.actionsPlaceholder = "\u270F\uFE0F \uD83D\uDDD1\uFE0F";
        }

        public Long getId() { return id; }
        public String getUsername() { return username; }
        public String getRole() { return role; }
        public boolean isEnabled() { return enabled; }
        public String getActionsPlaceholder() { return actionsPlaceholder; }
    }
}
