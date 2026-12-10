package ma.argancoop.modules.fournisseurs.presentation.components;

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
public class FournisseurTableComponent extends VBox {

    private final TableView<FournisseurEntry> tableView = new TableView<>();
    private final ObservableList<FournisseurEntry> fournisseurs = FXCollections.observableArrayList();
    private final SearchBarComponent searchBar = new SearchBarComponent();

    public FournisseurTableComponent() {
        getStyleClass().add("fournisseur-table");
        setSpacing(10);
        setPadding(new Insets(10));

        Label title = new Label("Fournisseurs");
        title.getStyleClass().add("section-title");
        searchBar.getSearchField().setPromptText("Rechercher un fournisseur...");

        TableColumn<FournisseurEntry, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(60);

        TableColumn<FournisseurEntry, String> nomCol = new TableColumn<>("Nom");
        nomCol.setCellValueFactory(new PropertyValueFactory<>("nom"));
        nomCol.setPrefWidth(200);

        TableColumn<FournisseurEntry, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(200);

        TableColumn<FournisseurEntry, String> telephoneCol = new TableColumn<>("T\u00E9l\u00E9phone");
        telephoneCol.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        telephoneCol.setPrefWidth(150);

        TableColumn<FournisseurEntry, String> villeCol = new TableColumn<>("Ville");
        villeCol.setCellValueFactory(new PropertyValueFactory<>("ville"));
        villeCol.setPrefWidth(120);

        tableView.getColumns().addAll(idCol, nomCol, emailCol, telephoneCol, villeCol);
        tableView.setItems(fournisseurs);
        tableView.getStyleClass().add("data-table");

        getChildren().addAll(title, searchBar, tableView);
    }

    public void setFournisseurs(ObservableList<FournisseurEntry> fournisseurs) {
        this.fournisseurs.setAll(fournisseurs);
    }

    public SearchBarComponent getSearchBar() { return searchBar; }

    public static class FournisseurEntry {
        private final Long id;
        private final String nom;
        private final String email;
        private final String telephone;
        private final String ville;

        public FournisseurEntry(Long id, String nom, String email, String telephone, String ville) {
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
