package ma.argancoop.modules.produits.presentation.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

@Component
public class ProduitFormComponent extends VBox {

    private final TextField nomField = new TextField();
    private final ComboBox<String> categorieCombo = new ComboBox<>();
    private final TextField prixField = new TextField();
    private final TextField stockField = new TextField();
    private final ComboBox<String> uniteCombo = new ComboBox<>();
    private final TextField seuilField = new TextField();
    private final Button saveButton = new Button("Enregistrer");
    private final Button cancelButton = new Button("Annuler");

    public ProduitFormComponent() {
        getStyleClass().add("produit-form");
        setSpacing(15);
        setPadding(new Insets(20));

        Label title = new Label("Fiche Produit");
        title.getStyleClass().add("section-title");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        nomField.setPrefWidth(300);
        categorieCombo.setPrefWidth(200);
        prixField.setPrefWidth(150);
        stockField.setPrefWidth(150);
        uniteCombo.setPrefWidth(150);
        seuilField.setPrefWidth(150);

        grid.add(new Label("Nom:"), 0, 0);
        grid.add(nomField, 1, 0);
        grid.add(new Label("Cat\u00E9gorie:"), 0, 1);
        grid.add(categorieCombo, 1, 1);
        grid.add(new Label("Prix:"), 0, 2);
        grid.add(prixField, 1, 2);
        grid.add(new Label("Stock:"), 0, 3);
        grid.add(stockField, 1, 3);
        grid.add(new Label("Unit\u00E9:"), 0, 4);
        grid.add(uniteCombo, 1, 4);
        grid.add(new Label("Seuil d'alerte:"), 0, 5);
        grid.add(seuilField, 1, 5);

        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_RIGHT);
        saveButton.getStyleClass().add("btn-primary");
        cancelButton.getStyleClass().add("btn-secondary");
        actions.getChildren().addAll(cancelButton, saveButton);

        getChildren().addAll(title, grid, actions);
    }

    public void populate(String nom, String categorie, String prix, int stock, String unite, int seuil) {
        nomField.setText(nom);
        categorieCombo.setValue(categorie);
        prixField.setText(prix);
        stockField.setText(String.valueOf(stock));
        uniteCombo.setValue(unite);
        seuilField.setText(String.valueOf(seuil));
    }

    public void clear() {
        nomField.clear();
        categorieCombo.setValue(null);
        prixField.clear();
        stockField.clear();
        uniteCombo.setValue(null);
        seuilField.clear();
    }

    public TextField getNomField() { return nomField; }
    public ComboBox<String> getCategorieCombo() { return categorieCombo; }
    public TextField getPrixField() { return prixField; }
    public TextField getStockField() { return stockField; }
    public ComboBox<String> getUniteCombo() { return uniteCombo; }
    public TextField getSeuilField() { return seuilField; }
    public Button getSaveButton() { return saveButton; }
    public Button getCancelButton() { return cancelButton; }
}
