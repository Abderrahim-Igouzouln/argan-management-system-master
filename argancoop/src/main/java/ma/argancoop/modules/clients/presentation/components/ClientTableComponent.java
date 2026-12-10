package ma.argancoop.modules.clients.presentation.components;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import ma.argancoop.shared.presentation.components.SearchBarComponent;
import org.springframework.stereotype.Component;

@Component
public class ClientTableComponent extends VBox {

    private final TableView<ClientEntry> tableView = new TableView<>();
    private final ObservableList<ClientEntry> clients = FXCollections.observableArrayList();
    private final SearchBarComponent searchBar = new SearchBarComponent();

    public ClientTableComponent() {
        getStyleClass().add("client-table");
        setSpacing(10);
        setPadding(new Insets(10));

        Label title = new Label("Clients");
        title.getStyleClass().add("section-title");
        searchBar.getSearchField().setPromptText("Rechercher un client...");

        TableColumn<ClientEntry, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(60);

        TableColumn<ClientEntry, String> nameCol = new TableColumn<>("Nom");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("nom"));
        nameCol.setPrefWidth(200);

        TableColumn<ClientEntry, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(200);

        TableColumn<ClientEntry, String> phoneCol = new TableColumn<>("T\u00E9l\u00E9phone");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        phoneCol.setPrefWidth(150);

        TableColumn<ClientEntry, String> villeCol = new TableColumn<>("Ville");
        villeCol.setCellValueFactory(new PropertyValueFactory<>("ville"));
        villeCol.setPrefWidth(120);

        tableView.getColumns().addAll(idCol, nameCol, emailCol, phoneCol, villeCol);
        tableView.setItems(clients);
        tableView.getStyleClass().add("data-table");

        getChildren().addAll(title, searchBar, tableView);
    }

    public void setClients(ObservableList<ClientEntry> clients) {
        this.clients.setAll(clients);
    }

    public SearchBarComponent getSearchBar() { return searchBar; }

    public static class ClientEntry {
        private final Long id;
        private final String nom;
        private final String email;
        private final String telephone;
        private final String ville;

        public ClientEntry(Long id, String nom, String email, String telephone, String ville) {
            this.id = id;
            this.nom = nom;
            this.email = email;
            this.telephone = telephone;
            this.ville = ville;
        }

        public Long getId() { return id; }
        public String getNom() { return nom; }
        public String getEmail() { return email; }
        public String getTelephone() { return telephone; }
        public String getVille() { return ville; }
    }
}
