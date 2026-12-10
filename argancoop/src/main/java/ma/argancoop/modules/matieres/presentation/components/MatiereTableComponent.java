package ma.argancoop.modules.matieres.presentation.components;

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
public class MatiereTableComponent extends VBox {

    private final TableView<MatiereEntry> tableView = new TableView<>();
    private final ObservableList<MatiereEntry> matieres = FXCollections.observableArrayList();
    private final SearchBarComponent searchBar = new SearchBarComponent();

    public MatiereTableComponent() {
        getStyleClass().add("matiere-table");
        setSpacing(10);
        setPadding(new Insets(10));

        Label title = new Label("Mati\u00E8res Premi\u00E8res");
        title.getStyleClass().add("section-title");
        searchBar.getSearchField().setPromptText("Rechercher une mati\u00E8re...");

        TableColumn<MatiereEntry, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(60);

        TableColumn<MatiereEntry, String> nomCol = new TableColumn<>("Nom");
        nomCol.setCellValueFactory(new PropertyValueFactory<>("nom"));
        nomCol.setPrefWidth(200);

        TableColumn<MatiereEntry, String> uniteCol = new TableColumn<>("Unit\u00E9");
        uniteCol.setCellValueFactory(new PropertyValueFactory<>("unite"));
        uniteCol.setPrefWidth(100);

        TableColumn<MatiereEntry, Double> stockCol = new TableColumn<>("Stock");
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stock"));
        stockCol.setPrefWidth(100);

        TableColumn<MatiereEntry, String> seuilCol = new TableColumn<>("Seuil");
        seuilCol.setCellValueFactory(new PropertyValueFactory<>("seuilAlerte"));
        seuilCol.setPrefWidth(100);

        tableView.getColumns().addAll(idCol, nomCol, uniteCol, stockCol, seuilCol);
        tableView.setItems(matieres);
        tableView.getStyleClass().add("data-table");

        getChildren().addAll(title, searchBar, tableView);
    }

    public void setMatieres(ObservableList<MatiereEntry> matieres) {
        this.matieres.setAll(matieres);
    }

    public SearchBarComponent getSearchBar() { return searchBar; }

    public static class MatiereEntry {
        private final Long id;
        private final String nom;
        private final String unite;
        private final double stock;
        private final String seuilAlerte;

        public MatiereEntry(Long id, String nom, String unite, double stock, String seuilAlerte) {
            this.id = id;
            this.nom = nom;
            this.unite = unite;
            this.stock = stock;
            this.seuilAlerte = seuilAlerte;
        }

        public Long getId() { return id; }
        public String getNom() { return nom; }
        public String getUnite() { return unite; }
        public double getStock() { return stock; }
        public String getSeuilAlerte() { return seuilAlerte; }
    }
}
