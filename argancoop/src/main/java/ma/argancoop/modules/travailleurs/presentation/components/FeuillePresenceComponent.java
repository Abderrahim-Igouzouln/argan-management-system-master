package ma.argancoop.modules.travailleurs.presentation.components;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

@Component
public class FeuillePresenceComponent extends VBox {

    private final TableView<PresenceEntry> tableView = new TableView<>();
    private final ObservableList<PresenceEntry> presences = FXCollections.observableArrayList();
    private final DatePicker datePicker = new DatePicker();
    private final Button addPresenceBtn = new Button("+ Ajouter");
    private final Button validerBtn = new Button("Valider");

    public FeuillePresenceComponent() {
        getStyleClass().add("feuille-presence");
        setSpacing(10);
        setPadding(new Insets(15));

        Label title = new Label("Feuille de Pr\u00E9sence");
        title.getStyleClass().add("section-title");

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        datePicker.setPrefWidth(180);
        addPresenceBtn.getStyleClass().add("btn-primary");
        validerBtn.getStyleClass().add("btn-success");
        toolbar.getChildren().addAll(new Label("Date:"), datePicker, addPresenceBtn, validerBtn);

        TableColumn<PresenceEntry, String> nomCol = new TableColumn<>("Travailleur");
        nomCol.setCellValueFactory(new PropertyValueFactory<>("nomTravailleur"));
        nomCol.setPrefWidth(200);

        TableColumn<PresenceEntry, String> statutCol = new TableColumn<>("Statut");
        statutCol.setCellValueFactory(new PropertyValueFactory<>("statut"));
        statutCol.setPrefWidth(120);

        TableColumn<PresenceEntry, String> heureArriveeCol = new TableColumn<>("Arriv\u00E9e");
        heureArriveeCol.setCellValueFactory(new PropertyValueFactory<>("heureArrivee"));
        heureArriveeCol.setPrefWidth(100);

        TableColumn<PresenceEntry, String> heureDepartCol = new TableColumn<>("D\u00E9part");
        heureDepartCol.setCellValueFactory(new PropertyValueFactory<>("heureDepart"));
        heureDepartCol.setPrefWidth(100);

        TableColumn<PresenceEntry, String> remarquesCol = new TableColumn<>("Remarques");
        remarquesCol.setCellValueFactory(new PropertyValueFactory<>("remarques"));
        remarquesCol.setPrefWidth(200);

        tableView.getColumns().addAll(nomCol, statutCol, heureArriveeCol, heureDepartCol, remarquesCol);
        tableView.setItems(presences);
        tableView.getStyleClass().add("data-table");

        getChildren().addAll(title, toolbar, tableView);
    }

    public void setPresences(ObservableList<PresenceEntry> presences) {
        this.presences.setAll(presences);
    }

    public DatePicker getDatePicker() { return datePicker; }
    public Button getAddPresenceBtn() { return addPresenceBtn; }
    public Button getValiderBtn() { return validerBtn; }

    public static class PresenceEntry {
        private final String nomTravailleur;
        private final String statut;
        private final String heureArrivee;
        private final String heureDepart;
        private final String remarques;

        public PresenceEntry(String nomTravailleur, String statut, String heureArrivee, String heureDepart, String remarques) {
            this.nomTravailleur = nomTravailleur;
            this.statut = statut;
            this.heureArrivee = heureArrivee;
            this.heureDepart = heureDepart;
            this.remarques = remarques;
        }

        public String getNomTravailleur() { return nomTravailleur; }
        public String getStatut() { return statut; }
        public String getHeureArrivee() { return heureArrivee; }
        public String getHeureDepart() { return heureDepart; }
        public String getRemarques() { return remarques; }
    }
}
