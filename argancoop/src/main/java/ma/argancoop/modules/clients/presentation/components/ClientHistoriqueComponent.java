package ma.argancoop.modules.clients.presentation.components;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.springframework.stereotype.Component;

@Component
public class ClientHistoriqueComponent extends VBox {

    private final ListView<HistoriqueEntry> historyList = new ListView<>();
    private final ObservableList<HistoriqueEntry> entries = FXCollections.observableArrayList();

    public ClientHistoriqueComponent() {
        getStyleClass().add("client-historique");
        setSpacing(10);
        setPadding(new Insets(10));

        Label title = new Label("Historique du Client");
        title.getStyleClass().add("section-title");

        historyList.setItems(entries);
        historyList.getStyleClass().add("history-list");
        historyList.setPrefHeight(300);
        historyList.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(HistoriqueEntry item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox cell = new HBox(10);
                    cell.setAlignment(Pos.CENTER_LEFT);
                    cell.setPadding(new Insets(8));
                    Text dateText = new Text(item.getDate());
                    dateText.getStyleClass().add("history-date");
                    Label descLabel = new Label(item.getDescription());
                    descLabel.getStyleClass().add("history-desc");
                    Text amountText = new Text(item.getMontant());
                    amountText.getStyleClass().add("history-amount");
                    cell.getChildren().addAll(dateText, descLabel, amountText);
                    setGraphic(cell);
                }
            }
        });

        getChildren().addAll(title, historyList);
    }

    public void setEntries(ObservableList<HistoriqueEntry> entries) {
        this.entries.setAll(entries);
    }

    public static class HistoriqueEntry {
        private final String date;
        private final String description;
        private final String montant;

        public HistoriqueEntry(String date, String description, String montant) {
            this.date = date;
            this.description = description;
            this.montant = montant;
        }

        public String getDate() { return date; }
        public String getDescription() { return description; }
        public String getMontant() { return montant; }
    }
}
