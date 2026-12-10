package ma.argancoop.modules.commandes.presentation.screens;

import jakarta.annotation.PostConstruct;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.commandes.domain.entities.StatutCommande;
import ma.argancoop.modules.commandes.presentation.components.CommandeTableComponent;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CommandeListScreen extends VBox {

    private final CommandeTableComponent commandeTable;

    @PostConstruct
    public void init() {
        getStyleClass().add("commande-list-screen");

        Label header = new Label("Gestion des Commandes");
        header.getStyleClass().add("screen-header");

        TextField searchBar = new TextField();
        searchBar.setPromptText("Rechercher par num\u00E9ro ou client...");

        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("Tous",
                StatutCommande.EN_ATTENTE.name(),
                StatutCommande.CONFIRMEE.name(),
                StatutCommande.EN_PREPARATION.name(),
                StatutCommande.PRETE.name(),
                StatutCommande.LIVREE.name(),
                StatutCommande.ANNULEE.name());
        statusFilter.getSelectionModel().selectFirst();

        Button btnNouveau = new Button("Nouveau");
        Button btnRafraichir = new Button("Rafra\u00EEchir");

        HBox toolbar = new HBox(10, searchBar, statusFilter, btnNouveau, btnRafraichir);

        getChildren().addAll(header, toolbar, commandeTable);
    }
}
