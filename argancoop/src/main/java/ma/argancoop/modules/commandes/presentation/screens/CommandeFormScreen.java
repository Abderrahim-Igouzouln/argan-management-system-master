package ma.argancoop.modules.commandes.presentation.screens;

import jakarta.annotation.PostConstruct;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.commandes.presentation.components.CommandeFormComponent;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CommandeFormScreen extends VBox {

    private final CommandeFormComponent commandeForm;

    @PostConstruct
    public void init() {
        getStyleClass().add("commande-form-screen");

        Label header = new Label("Nouvelle Commande");
        header.getStyleClass().add("screen-header");

        Button btnSauvegarder = new Button("Sauvegarder");
        btnSauvegarder.getStyleClass().add("btn-primary");
        Button btnAnnuler = new Button("Annuler");
        btnAnnuler.getStyleClass().add("btn-secondary");

        HBox actions = new HBox(10, btnSauvegarder, btnAnnuler);

        getChildren().addAll(header, commandeForm, actions);
    }
}
