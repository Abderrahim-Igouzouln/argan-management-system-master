package ma.argancoop.modules.produits.presentation.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.springframework.stereotype.Component;

@Component
public class ProduitCardComponent extends VBox {

    private final Text iconText = new Text("\uD83D\uDCE6");
    private final Label nomLabel = new Label();
    private final Label categorieLabel = new Label();
    private final Label stockLabel = new Label();
    private final Label prixLabel = new Label();
    private final StockBadgeComponent stockBadge = new StockBadgeComponent();

    public ProduitCardComponent() {
        getStyleClass().add("produit-card");
        setAlignment(Pos.CENTER);
        setSpacing(8);
        setPadding(new Insets(15));
        setPrefWidth(180);
        setPrefHeight(200);

        iconText.getStyleClass().add("card-icon");
        nomLabel.getStyleClass().add("card-title");
        categorieLabel.getStyleClass().add("card-category");
        stockLabel.getStyleClass().add("card-stock");
        prixLabel.getStyleClass().add("card-price");

        getChildren().addAll(iconText, nomLabel, categorieLabel, stockLabel, prixLabel, stockBadge);
    }

    public void configure(String nom, String categorie, int stock, String prix) {
        nomLabel.setText(nom);
        categorieLabel.setText(categorie);
        stockLabel.setText("Stock: " + stock);
        prixLabel.setText(prix);
        stockBadge.setStockLevel(stock);
    }

    public StockBadgeComponent getStockBadge() {
        return stockBadge;
    }
}
