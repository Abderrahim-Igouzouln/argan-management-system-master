package ma.argancoop.modules.rapports.presentation.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

@Component
public class FiltresRapportComponent extends VBox {

    private final ComboBox<String> typeRapportCombo = new ComboBox<>();
    private final DatePicker dateDebutPicker = new DatePicker();
    private final DatePicker dateFinPicker = new DatePicker();
    private final ComboBox<String> categorieCombo = new ComboBox<>();
    private final Button applyButton = new Button("Appliquer");
    private final Button resetButton = new Button("R\u00E9initialiser");

    public FiltresRapportComponent() {
        getStyleClass().add("filtres-rapport");
        setSpacing(12);
        setPadding(new Insets(15));

        Label title = new Label("Filtres");
        title.getStyleClass().add("section-title");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);

        typeRapportCombo.setPrefWidth(200);
        dateDebutPicker.setPrefWidth(180);
        dateFinPicker.setPrefWidth(180);
        categorieCombo.setPrefWidth(200);

        typeRapportCombo.getItems().addAll("Ventes", "Stocks", "Commandes", "Clients", "Production");
        categorieCombo.getItems().addAll("Toutes", "Huile d'Argan", "Cosm\u00E9tiques", "Emballages");

        grid.add(new Label("Type de rapport:"), 0, 0);
        grid.add(typeRapportCombo, 1, 0);
        grid.add(new Label("Date d\u00E9but:"), 0, 1);
        grid.add(dateDebutPicker, 1, 1);
        grid.add(new Label("Date fin:"), 0, 2);
        grid.add(dateFinPicker, 1, 2);
        grid.add(new Label("Cat\u00E9gorie:"), 0, 3);
        grid.add(categorieCombo, 1, 3);

        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_RIGHT);
        applyButton.getStyleClass().add("btn-primary");
        resetButton.getStyleClass().add("btn-secondary");
        actions.getChildren().addAll(resetButton, applyButton);

        getChildren().addAll(title, grid, actions);
    }

    public ComboBox<String> getTypeRapportCombo() { return typeRapportCombo; }
    public DatePicker getDateDebutPicker() { return dateDebutPicker; }
    public DatePicker getDateFinPicker() { return dateFinPicker; }
    public ComboBox<String> getCategorieCombo() { return categorieCombo; }
    public Button getApplyButton() { return applyButton; }
    public Button getResetButton() { return resetButton; }
}
