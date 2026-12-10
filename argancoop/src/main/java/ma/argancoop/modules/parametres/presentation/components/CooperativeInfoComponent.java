package ma.argancoop.modules.parametres.presentation.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

@Component
public class CooperativeInfoComponent extends VBox {

    private final TextField nomField = new TextField();
    private final TextField adresseField = new TextField();
    private final TextField villeField = new TextField();
    private final TextField telephoneField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField siteWebField = new TextField();
    private final TextField iceField = new TextField();
    private final Button saveButton = new Button("Enregistrer");

    public CooperativeInfoComponent() {
        getStyleClass().add("cooperative-info");
        setSpacing(15);
        setPadding(new Insets(20));

        Label title = new Label("Informations de la Coop\u00E9rative");
        title.getStyleClass().add("section-title");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        nomField.setPrefWidth(300);
        adresseField.setPrefWidth(300);
        villeField.setPrefWidth(200);
        telephoneField.setPrefWidth(200);
        emailField.setPrefWidth(300);
        siteWebField.setPrefWidth(300);
        iceField.setPrefWidth(200);

        grid.add(new Label("Nom:"), 0, 0);
        grid.add(nomField, 1, 0);
        grid.add(new Label("Adresse:"), 0, 1);
        grid.add(adresseField, 1, 1);
        grid.add(new Label("Ville:"), 0, 2);
        grid.add(villeField, 1, 2);
        grid.add(new Label("T\u00E9l\u00E9phone:"), 0, 3);
        grid.add(telephoneField, 1, 3);
        grid.add(new Label("Email:"), 0, 4);
        grid.add(emailField, 1, 4);
        grid.add(new Label("Site Web:"), 0, 5);
        grid.add(siteWebField, 1, 5);
        grid.add(new Label("ICE:"), 0, 6);
        grid.add(iceField, 1, 6);

        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_RIGHT);
        saveButton.getStyleClass().add("btn-primary");
        actions.getChildren().add(saveButton);

        getChildren().addAll(title, grid, actions);
    }

    public void populate(String nom, String adresse, String ville, String telephone, String email, String siteWeb, String ice) {
        nomField.setText(nom);
        adresseField.setText(adresse);
        villeField.setText(ville);
        telephoneField.setText(telephone);
        emailField.setText(email);
        siteWebField.setText(siteWeb);
        iceField.setText(ice);
    }

    public Button getSaveButton() { return saveButton; }
    public TextField getNomField() { return nomField; }
    public TextField getAdresseField() { return adresseField; }
    public TextField getVilleField() { return villeField; }
}
