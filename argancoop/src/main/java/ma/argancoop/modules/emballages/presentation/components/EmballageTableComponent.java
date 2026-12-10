package ma.argancoop.modules.emballages.presentation.components;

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
public class EmballageTableComponent extends VBox {

    private final TableView<EmballageEntry> tableView = new TableView<>();
    private final ObservableList<EmballageEntry> emballages = FXCollections.observableArrayList();
    private final SearchBarComponent searchBar = new SearchBarComponent();

    public EmballageTableComponent() {
        getStyleClass().add("emballage-table");
        setSpacing(10);
        setPadding(new Insets(10));

        Label title = new Label("Emballages");
        title.getStyleClass().add("section-title");
        searchBar.getSearchField().setPromptText("Rechercher un emballage...");

        TableColumn<EmballageEntry, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(60);

        TableColumn<EmballageEntry, String> nomCol = new TableColumn<>("Nom");
        nomCol.setCellValueFactory(new PropertyValueFactory<>("nom"));
        nomCol.setPrefWidth(200);

        TableColumn<EmballageEntry, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        typeCol.setPrefWidth(150);

        TableColumn<EmballageEntry, Integer> stockCol = new TableColumn<>("Stock");
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stock"));
        stockCol.setPrefWidth(100);

        tableView.getColumns().addAll(idCol, nomCol, typeCol, stockCol);
        tableView.setItems(emballages);
        tableView.getStyleClass().add("data-table");

        getChildren().addAll(title, searchBar, tableView);
    }

    public void setEmballages(ObservableList<EmballageEntry> emballages) {
        this.emballages.setAll(emballages);
    }

    public SearchBarComponent getSearchBar() { return searchBar; }

    public static class EmballageEntry {
        private final Long id;
        private final String nom;
        private final String type;
        private final int stock;

        public EmballageEntry(Long id, String nom, String type, int stock) {
            this.id = id;
            this.nom = nom;
            this.type = type;
            this.stock = stock;
        }

        public Long getId() { return id; }
        public String getNom() { return nom; }
        public String getType() { return type; }
        public int getStock() { return stock; }
    }
}
