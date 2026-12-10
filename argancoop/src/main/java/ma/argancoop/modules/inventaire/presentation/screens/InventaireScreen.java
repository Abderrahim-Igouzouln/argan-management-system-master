package ma.argancoop.modules.inventaire.presentation.screens;

import jakarta.annotation.PostConstruct;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.inventaire.presentation.viewmodels.InventaireViewModel;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InventaireScreen extends VBox {

    private final InventaireViewModel viewModel;

    @PostConstruct
    public void init() {
        getStyleClass().add("inventaire-screen");

        Label header = new Label("Gestion des Inventaires");
        header.getStyleClass().add("screen-header");

        TextField searchBar = new TextField();
        searchBar.setPromptText("Rechercher dans les inventaires...");

        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("Tous", "EN_COURS", "TERMINE", "VALIDE");
        statusFilter.getSelectionModel().selectFirst();

        Button btnNouveau = new Button("Nouvel inventaire");
        btnNouveau.getStyleClass().add("btn-primary");
        Button btnRafraichir = new Button("Rafraîchir");
        btnRafraichir.getStyleClass().add("btn-secondary");

        HBox toolbar = new HBox(10, searchBar, statusFilter, btnNouveau, btnRafraichir);

        getChildren().addAll(header, toolbar);
    }
}
