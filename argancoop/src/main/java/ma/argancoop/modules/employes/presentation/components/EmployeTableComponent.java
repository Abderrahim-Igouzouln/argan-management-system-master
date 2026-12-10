package ma.argancoop.modules.employes.presentation.components;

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
public class EmployeTableComponent extends VBox {

    private final TableView<EmployeEntry> tableView = new TableView<>();
    private final ObservableList<EmployeEntry> employes = FXCollections.observableArrayList();
    private final SearchBarComponent searchBar = new SearchBarComponent();

    public EmployeTableComponent() {
        getStyleClass().add("employe-table");
        setSpacing(10);
        setPadding(new Insets(10));

        Label title = new Label("Employ\u00E9s");
        title.getStyleClass().add("section-title");
        searchBar.getSearchField().setPromptText("Rechercher un employ\u00E9...");

        TableColumn<EmployeEntry, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(60);

        TableColumn<EmployeEntry, String> nomCol = new TableColumn<>("Nom");
        nomCol.setCellValueFactory(new PropertyValueFactory<>("nom"));
        nomCol.setPrefWidth(180);

        TableColumn<EmployeEntry, String> posteCol = new TableColumn<>("Poste");
        posteCol.setCellValueFactory(new PropertyValueFactory<>("poste"));
        posteCol.setPrefWidth(180);

        TableColumn<EmployeEntry, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(200);

        TableColumn<EmployeEntry, String> telephoneCol = new TableColumn<>("T\u00E9l\u00E9phone");
        telephoneCol.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        telephoneCol.setPrefWidth(130);

        tableView.getColumns().addAll(idCol, nomCol, posteCol, emailCol, telephoneCol);
        tableView.setItems(employes);
        tableView.getStyleClass().add("data-table");

        getChildren().addAll(title, searchBar, tableView);
    }

    public void setEmployes(ObservableList<EmployeEntry> employes) {
        this.employes.setAll(employes);
    }

    public SearchBarComponent getSearchBar() { return searchBar; }

    public static class EmployeEntry {
        private final Long id;
        private final String nom;
        private final String poste;
        private final String email;
        private final String telephone;

        public EmployeEntry(Long id, String nom, String poste, String email, String telephone) {
            this.id = id;
            this.nom = nom;
            this.poste = poste;
            this.email = email;
            this.telephone = telephone;
        }

        public Long getId() { return id; }
        public String getNom() { return nom; }
        public String getPoste() { return poste; }
        public String getEmail() { return email; }
        public String getTelephone() { return telephone; }
    }
}
