package ma.argancoop.modules.commandes.presentation.screens;

import jakarta.annotation.PostConstruct;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.commandes.presentation.components.CommandeDetailComponent;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CommandeDetailScreen extends VBox {

    private final CommandeDetailComponent commandeDetail;

    @PostConstruct
    public void init() {
        getStyleClass().add("commande-detail-screen");

        Label header = new Label("D\u00E9tail Commande");
        header.getStyleClass().add("screen-header");

        Button btnConfirmer = new Button("Confirmer");
        Button btnPreparer = new Button("Pr\u00E9parer");
        Button btnPrete = new Button("Pr\u00EAte");
        Button btnLivrer = new Button("Livrer");
        Button btnAnnuler = new Button("Annuler");

        btnConfirmer.getStyleClass().addAll("btn-action", "btn-confirmer");
        btnPreparer.getStyleClass().addAll("btn-action", "btn-preparer");
        btnPrete.getStyleClass().addAll("btn-action", "btn-prete");
        btnPrete.setDisable(true);
        btnLivrer.getStyleClass().addAll("btn-action", "btn-livrer");
        btnAnnuler.getStyleClass().addAll("btn-action", "btn-annuler");

        HBox actions = new HBox(10, btnConfirmer, btnPreparer, btnPrete, btnLivrer, btnAnnuler);

        getChildren().addAll(header, commandeDetail, actions);
    }
}
