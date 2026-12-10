package ma.argancoop.modules.travailleurs.presentation.components;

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
public class TravailleurTableComponent extends VBox {

    private final TableView<TravailleurEntry> tableView = new TableView<>();
    private final ObservableList<TravailleurEntry> travailleurs = FXCollections.observableArrayList();
    private final SearchBarComponent searchBar = new SearchBarComponent();

    public TravailleurTableComponent() {
        getStyleClass().add("travailleur-table");
        setSpacing(10);
        setPadding(new Insets(10));

        Label title = new Label("Travailleurs");
        title.getStyleClass().add("section-title");
        searchBar.getSearchField().setPromptText("Rechercher un travailleur...");

        TableColumn<TravailleurEntry, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(60);

        TableColumn<TravailleurEntry, String> nomCol = new TableColumn<>("Nom");
        nomCol.setCellValueFactory(new PropertyValueFactory<>("nom"));
        nomCol.setPrefWidth(180);

        TableColumn<TravailleurEntry, String> fonctionCol = new TableColumn<>("Fonction");
        fonctionCol.setCellValueFactory(new PropertyValueFactory<>("fonction"));
        fonctionCol.setPrefWidth(180);

        TableColumn<TravailleurEntry, String> telephoneCol = new TableColumn<>("T\u00E9l\u00E9phone");
        telephoneCol.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        telephoneCol.setPrefWidth(150);

        TableColumn<TravailleurEntry, String> statutCol = new TableColumn<>("Statut");
        statutCol.setCellValueFactory(new PropertyValueFactory<>("statut"));
        statutCol.setPrefWidth(100);

        tableView.getColumns().addAll(idCol, nomCol, fonctionCol, telephoneCol, statutCol);
        tableView.setItems(travailleurs);
        tableView.getStyleClass().add("data-table");

        getChildren().addAll(title, searchBar, tableView);
    }

    public void setTravailleurs(ObservableList<TravailleurEntry> travailleurs) {
        this.travailleurs.setAll(travailleurs);
    }

    public SearchBarComponent getSearchBar() { return searchBar; }

    public static class TravailleurEntry {
        private final Long id;
        private final String nom;
        private final String fonction;
        private final String telephone;
        private final String statut;

        public TravailleurEntry(Long id, String nom, String fonction, String telephone, String statut) {
            this.id = id;
            this.nom = nom;
            this.fonction = fonction;
            this.telephone = telephone;
            this.statut = statut;
        }

        public Long getId() { return id; }
        public String getNom() { return nom; }
        public String getFonction() { return fonction; }
        public String getTelephone() { return telephone; }
        public String getStatut() { return statut; }
    }
}
