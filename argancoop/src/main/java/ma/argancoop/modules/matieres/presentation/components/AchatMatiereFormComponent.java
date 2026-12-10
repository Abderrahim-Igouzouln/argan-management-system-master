package ma.argancoop.modules.matieres.presentation.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

@Component
public class AchatMatiereFormComponent extends VBox {

    private final ComboBox<String> matiereCombo = new ComboBox<>();
    private final TextField quantiteField = new TextField();
    private final TextField prixUnitaireField = new TextField();
    private final DatePicker datePicker = new DatePicker();
    private final TextField fournisseurField = new TextField();
    private final Button saveButton = new Button("Enregistrer");
    private final Button resetButton = new Button("R\u00E9initialiser");

    public AchatMatiereFormComponent() {
        getStyleClass().add("achat-matiere-form");
        setSpacing(15);
        setPadding(new Insets(20));

        Label title = new Label("Achat de Mati\u00E8re Premi\u00E8re");
        title.getStyleClass().add("section-title");

        GridPane formGrid = new GridPane();
        formGrid.setHgap(15);
        formGrid.setVgap(12);
        formGrid.setPadding(new Insets(10));

        matiereCombo.setPrefWidth(250);
        quantiteField.setPrefWidth(150);
        prixUnitaireField.setPrefWidth(150);
        datePicker.setPrefWidth(200);
        fournisseurField.setPrefWidth(250);

        formGrid.add(new Label("Mati\u00E8re:"), 0, 0);
        formGrid.add(matiereCombo, 1, 0);
        formGrid.add(new Label("Quantit\u00E9:"), 0, 1);
        formGrid.add(quantiteField, 1, 1);
        formGrid.add(new Label("Prix Unitaire:"), 0, 2);
        formGrid.add(prixUnitaireField, 1, 2);
        formGrid.add(new Label("Date:"), 0, 3);
        formGrid.add(datePicker, 1, 3);
        formGrid.add(new Label("Fournisseur:"), 0, 4);
        formGrid.add(fournisseurField, 1, 4);

        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_RIGHT);
        saveButton.getStyleClass().add("btn-primary");
        resetButton.getStyleClass().add("btn-secondary");
        actions.getChildren().addAll(resetButton, saveButton);

        getChildren().addAll(title, formGrid, actions);
    }

    public ComboBox<String> getMatiereCombo() { return matiereCombo; }
    public TextField getQuantiteField() { return quantiteField; }
    public TextField getPrixUnitaireField() { return prixUnitaireField; }
    public DatePicker getDatePicker() { return datePicker; }
    public TextField getFournisseurField() { return fournisseurField; }
    public Button getSaveButton() { return saveButton; }
    public Button getResetButton() { return resetButton; }
}
