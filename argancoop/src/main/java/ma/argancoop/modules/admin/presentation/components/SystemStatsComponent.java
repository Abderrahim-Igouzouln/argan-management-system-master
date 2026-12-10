package ma.argancoop.modules.admin.presentation.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

@Component
public class SystemStatsComponent extends VBox {

    private final Label totalUsersLabel = new Label("0");
    private final Label activeSessionsLabel = new Label("0");
    private final Label totalProduitsLabel = new Label("0");
    private final Label totalCommandesLabel = new Label("0");

    public SystemStatsComponent() {
        getStyleClass().add("system-stats");
        setSpacing(15);
        setPadding(new Insets(15));

        Label title = new Label("Statistiques Syst\u00E8me");
        title.getStyleClass().add("section-title");
        getChildren().add(title);

        HBox statsRow = new HBox(20);
        statsRow.setAlignment(Pos.CENTER);

        statsRow.getChildren().addAll(
                createStatCard("Utilisateurs", totalUsersLabel, "stat-users"),
                createStatCard("Sessions Actives", activeSessionsLabel, "stat-sessions"),
                createStatCard("Produits", totalProduitsLabel, "stat-produits"),
                createStatCard("Commandes", totalCommandesLabel, "stat-commandes")
        );
        getChildren().add(statsRow);
    }

    private VBox createStatCard(String labelText, Label valueLabel, String styleClass) {
        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(15));
        card.getStyleClass().addAll("stat-card", styleClass);
        valueLabel.getStyleClass().add("stat-value");
        Label desc = new Label(labelText);
        desc.getStyleClass().add("stat-label");
        card.getChildren().addAll(valueLabel, desc);
        return card;
    }

    public void setTotalUsers(int count) { totalUsersLabel.setText(String.valueOf(count)); }
    public void setActiveSessions(int count) { activeSessionsLabel.setText(String.valueOf(count)); }
    public void setTotalProduits(int count) { totalProduitsLabel.setText(String.valueOf(count)); }
    public void setTotalCommandes(int count) { totalCommandesLabel.setText(String.valueOf(count)); }
}
