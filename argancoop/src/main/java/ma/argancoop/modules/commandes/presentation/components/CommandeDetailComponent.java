package ma.argancoop.modules.commandes.presentation.components;

import jakarta.annotation.PostConstruct;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.*;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import lombok.Getter;
import ma.argancoop.modules.commandes.data.entities.CommandeJpaEntity;
import ma.argancoop.modules.commandes.data.entities.LigneCommandeJpaEntity;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;

@Component
@Getter
public class CommandeDetailComponent extends VBox {

    private final Label numeroLabel = new Label();
    private final Label statutBadge = new Label();
    private final Label clientLabel = new Label();
    private final Label dateLabel = new Label();
    private final Label remiseLabel = new Label();
    private final Label fraisLabel = new Label();
    private final Label totalLabel = new Label();
    private final TableView<LigneCommandeJpaEntity> lignesTable = new TableView<>();

    @PostConstruct
    public void init() {
        getStyleClass().add("commande-detail");

        statutBadge.getStyleClass().add("statut-badge");

        GridPane infoGrid = new GridPane();
        infoGrid.setHgap(10);
        infoGrid.setVgap(8);
        infoGrid.getColumnConstraints().addAll(new ColumnConstraints(120), new ColumnConstraints(250));

        infoGrid.add(new Label("N\u00B0:"), 0, 0);
        infoGrid.add(numeroLabel, 1, 0);
        infoGrid.add(new Label("Statut:"), 0, 1);
        infoGrid.add(statutBadge, 1, 1);
        infoGrid.add(new Label("Client:"), 0, 2);
        infoGrid.add(clientLabel, 1, 2);
        infoGrid.add(new Label("Date:"), 0, 3);
        infoGrid.add(dateLabel, 1, 3);
        infoGrid.add(new Label("Remise:"), 0, 4);
        infoGrid.add(remiseLabel, 1, 4);
        infoGrid.add(new Label("Frais livraison:"), 0, 5);
        infoGrid.add(fraisLabel, 1, 5);

        TableColumn<LigneCommandeJpaEntity, String> colProduit = new TableColumn<>("Produit");
        colProduit.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().getNomProduitSnapshot()));
        TableColumn<LigneCommandeJpaEntity, Integer> colQte = new TableColumn<>("Qt\u00E9");
        colQte.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().getQuantite()));
        TableColumn<LigneCommandeJpaEntity, BigDecimal> colPU = new TableColumn<>("Prix unit.");
        colPU.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().getPrixUnitaire()));
        TableColumn<LigneCommandeJpaEntity, BigDecimal> colST = new TableColumn<>("Sous-total");
        colST.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().getSousTotal()));

        lignesTable.getColumns().addAll(colProduit, colQte, colPU, colST);
        lignesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        HBox totalBox = new HBox(10, new Label("Total:"), totalLabel);
        totalLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");

        getChildren().addAll(infoGrid, new Separator(), lignesTable, totalBox);
    }

    public void setCommande(CommandeJpaEntity commande) {
        numeroLabel.setText(commande.getNumero());
        statutBadge.setText(commande.getStatut().name());
        statutBadge.getStyleClass().setAll("statut-badge", commande.getStatut().name().toLowerCase());
        clientLabel.setText(commande.getClientId().toString());
        dateLabel.setText(commande.getDateCommande().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        remiseLabel.setText(commande.getRemise() != null ? commande.getRemise() + "%" : "0%");
        fraisLabel.setText(commande.getFraisLivraison() != null ? commande.getFraisLivraison().toString() : "0");
        lignesTable.getItems().setAll(commande.getLignes());
        BigDecimal sousTotal = commande.getLignes().stream()
                .map(LigneCommandeJpaEntity::getSousTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal remiseVal = commande.getRemise() != null
                ? sousTotal.multiply(commande.getRemise()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        BigDecimal frais = commande.getFraisLivraison() != null ? commande.getFraisLivraison() : BigDecimal.ZERO;
        BigDecimal total = sousTotal.subtract(remiseVal).add(frais).setScale(2, RoundingMode.HALF_UP);
        totalLabel.setText(total.toString() + " MAD");
    }
}
