package ma.argancoop.modules.produits.presentation.components;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

@Component
public class StockBadgeComponent extends VBox {

    private final Label badgeLabel = new Label();

    public StockBadgeComponent() {
        getStyleClass().add("stock-badge");
        setAlignment(Pos.CENTER);
        badgeLabel.getStyleClass().add("stock-badge-label");
        getChildren().add(badgeLabel);
    }

    public void setStockLevel(int stock) {
        badgeLabel.setText(stock + " unit\u00E9s");
        badgeLabel.getStyleClass().removeAll("stock-ok", "stock-low", "stock-critical", "stock-out");
        if (stock <= 0) {
            badgeLabel.getStyleClass().add("stock-out");
            badgeLabel.setText("Rupture");
        } else if (stock <= 5) {
            badgeLabel.getStyleClass().add("stock-critical");
        } else if (stock <= 20) {
            badgeLabel.getStyleClass().add("stock-low");
        } else {
            badgeLabel.getStyleClass().add("stock-ok");
        }
    }

    public void setText(String text) {
        badgeLabel.setText(text);
    }
}
