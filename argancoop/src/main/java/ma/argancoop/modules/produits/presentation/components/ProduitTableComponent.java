package ma.argancoop.modules.produits.presentation.components;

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
public class ProduitTableComponent extends VBox {

    private final TableView<ProduitEntry> tableView = new TableView<>();
    private final ObservableList<ProduitEntry> produits = FXCollections.observableArrayList();
    private final SearchBarComponent searchBar = new SearchBarComponent();

    public ProduitTableComponent() {
        getStyleClass().add("produit-table");
        setSpacing(10);
        setPadding(new Insets(10));

        Label title = new Label("Produits");
        title.getStyleClass().add("section-title");
        searchBar.getSearchField().setPromptText("Rechercher un produit...");

        TableColumn<ProduitEntry, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(60);

        TableColumn<ProduitEntry, String> nomCol = new TableColumn<>("Nom");
        nomCol.setCellValueFactory(new PropertyValueFactory<>("nom"));
        nomCol.setPrefWidth(200);

        TableColumn<ProduitEntry, String> categorieCol = new TableColumn<>("Cat\u00E9gorie");
        categorieCol.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        categorieCol.setPrefWidth(130);

        TableColumn<ProduitEntry, String> prixCol = new TableColumn<>("Prix");
        prixCol.setCellValueFactory(new PropertyValueFactory<>("prix"));
        prixCol.setPrefWidth(100);

        TableColumn<ProduitEntry, Integer> stockCol = new TableColumn<>("Stock");
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stock"));
        stockCol.setPrefWidth(80);

        TableColumn<ProduitEntry, String> uniteCol = new TableColumn<>("Unit\u00E9");
        uniteCol.setCellValueFactory(new PropertyValueFactory<>("unite"));
        uniteCol.setPrefWidth(80);

        tableView.getColumns().addAll(idCol, nomCol, categorieCol, prixCol, stockCol, uniteCol);
        tableView.setItems(produits);
        tableView.getStyleClass().add("data-table");

        getChildren().addAll(title, searchBar, tableView);
    }

    public void setProduits(ObservableList<ProduitEntry> produits) {
        this.produits.setAll(produits);
    }

    public SearchBarComponent getSearchBar() { return searchBar; }

    public static class ProduitEntry {
        private final Long id;
        private final String nom;
        private final String categorie;
        private final String prix;
        private final int stock;
        private final String unite;

        public ProduitEntry(Long id, String nom, String categorie, String prix, int stock, String unite) {
            this.id = id;
            this.nom = nom;
            this.categorie = categorie;
            this.prix = prix;
            this.stock = stock;
            this.unite = unite;
        }

        public Long getId() { return id; }
        public String getNom() { return nom; }
        public String getCategorie() { return categorie; }
        public String getPrix() { return prix; }
        public int getStock() { return stock; }
        public String getUnite() { return unite; }
    }
}
