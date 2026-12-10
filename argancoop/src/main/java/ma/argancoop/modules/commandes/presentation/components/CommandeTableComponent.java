package ma.argancoop.modules.commandes.presentation.components;

import jakarta.annotation.PostConstruct;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.commandes.data.entities.CommandeJpaEntity;
import ma.argancoop.modules.commandes.data.entities.LigneCommandeJpaEntity;
import ma.argancoop.modules.commandes.presentation.viewmodels.CommandeViewModel;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;

@Component
@RequiredArgsConstructor
public class CommandeTableComponent extends VBox {

    private final CommandeViewModel viewModel;
    private final TableView<CommandeJpaEntity> tableView = new TableView<>();

    @PostConstruct
    public void init() {
        getStyleClass().add("commande-table");

        TableColumn<CommandeJpaEntity, String> colNumero = new TableColumn<>("N\u00B0");
        colNumero.setCellValueFactory(new PropertyValueFactory<>("numero"));

        TableColumn<CommandeJpaEntity, String> colClient = new TableColumn<>("Client");
        colClient.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().getClientId().toString().substring(0, 8)));

        TableColumn<CommandeJpaEntity, String> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().getDateCommande()
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));

        TableColumn<CommandeJpaEntity, String> colStatut = new TableColumn<>("Statut");
        colStatut.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().getStatut().name()));

        TableColumn<CommandeJpaEntity, BigDecimal> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(cellData -> {
            CommandeJpaEntity c = cellData.getValue();
            BigDecimal sousTotal = c.getLignes().stream()
                    .map(LigneCommandeJpaEntity::getSousTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal remiseVal = c.getRemise() != null
                    ? sousTotal.multiply(c.getRemise()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            BigDecimal frais = c.getFraisLivraison() != null ? c.getFraisLivraison() : BigDecimal.ZERO;
            BigDecimal total = sousTotal.subtract(remiseVal).add(frais).setScale(2, RoundingMode.HALF_UP);
            return new ReadOnlyObjectWrapper<>(total);
        });

        TableColumn<CommandeJpaEntity, String> colActions = new TableColumn<>("Actions");
        colActions.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>("..."));

        tableView.getColumns().addAll(colNumero, colClient, colDate, colStatut, colTotal, colActions);
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        getChildren().add(tableView);
    }

    public TableView<CommandeJpaEntity> getTableView() {
        return tableView;
    }
}
