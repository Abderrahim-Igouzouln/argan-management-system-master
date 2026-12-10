package ma.argancoop.application.controllers;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import lombok.RequiredArgsConstructor;
import ma.argancoop.application.navigation.NavigationManager;
import ma.argancoop.application.navigation.Route;
import ma.argancoop.application.session.SessionManager;
import ma.argancoop.application.session.UserSession;
import ma.argancoop.modules.clients.data.repositories.ClientJpaRepository;
import ma.argancoop.modules.commandes.data.entities.CommandeJpaEntity;
import ma.argancoop.modules.commandes.data.repositories.CommandeJpaRepository;
import ma.argancoop.modules.commandes.domain.entities.StatutCommande;
import ma.argancoop.modules.employes.data.repositories.EmployeJpaRepository;
import ma.argancoop.modules.matieres.data.entities.MatiereJpaEntity;
import ma.argancoop.modules.matieres.data.repositories.MatiereJpaRepository;
import ma.argancoop.modules.produits.data.entities.ProduitJpaEntity;
import ma.argancoop.modules.produits.data.repositories.ProduitJpaRepository;
import ma.argancoop.modules.travailleurs.data.repositories.TravailleurJpaRepository;
import ma.argancoop.core.async.BackgroundExecutor;
import ma.argancoop.core.async.FxTask;
import ma.argancoop.shared.constants.Roles;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class DashboardController {

    private final SessionManager sessionManager;
    private final UserSession userSession;
    private final NavigationManager navigationManager;
    private final ProduitJpaRepository produitRepository;
    private final CommandeJpaRepository commandeRepository;
    private final ClientJpaRepository clientRepository;
    private final EmployeJpaRepository employeRepository;
    private final TravailleurJpaRepository travailleurRepository;
    private final MatiereJpaRepository matiereRepository;
    private final BackgroundExecutor executor;

    @FXML private Label greetingLabel;
    @FXML private Label userRoleLabel;
    @FXML private Label dateLabel;
    @FXML private Label kpiProduits;
    @FXML private Label kpiProduitsAlert;
    @FXML private Label kpiCommandes;
    @FXML private Label kpiCommandesEnAttente;
    @FXML private Label kpiClients;
    @FXML private Label kpiClientsNew;
    @FXML private Label kpiEmployes;
    @FXML private Label kpiRevenu;
    @FXML private Label kpiMatieresAlert;
    @FXML private Label alertCountLabel;
    @FXML private VBox alertsContainer;
    @FXML private BarChart<String, Number> revenueChart;

    @FXML private TableView<CommandeJpaEntity> recentOrdersTable;
    @FXML private TableColumn<CommandeJpaEntity, String>   colOrderNum;
    @FXML private TableColumn<CommandeJpaEntity, String>   colOrderClient;
    @FXML private TableColumn<CommandeJpaEntity, LocalDateTime> colOrderDate;
    @FXML private TableColumn<CommandeJpaEntity, BigDecimal> colOrderTotal;
    @FXML private TableColumn<CommandeJpaEntity, StatutCommande> colOrderStatus;

    @FXML
    public void initialize() {
        setupGreeting();
        setupDate();
        setupRecentOrdersTable();
        adaptToRole();
        loadData();
    }

    private void adaptToRole() {
        switch (userSession.getRole()) {
            case SUPER_ADMIN -> setupForSuperAdmin();
            case ADMIN       -> setupForAdmin();
            case MANAGER     -> setupForManager();
            case AGENT       -> setupForAgent();
            case LECTEUR     -> setupForLecteur();
        }
    }

    private void setVisible(Label label, boolean visible) {
        label.setVisible(visible);
        label.getParent().setVisible(visible);
        label.getParent().setManaged(visible);
    }

    private void setupForSuperAdmin() {
        setVisible(kpiEmployes, true);
        setVisible(kpiRevenu, true);
        setVisible(kpiMatieresAlert, true);
        setVisible(kpiClients, true);
        kpiClientsNew.getParent().setVisible(true);
        kpiClientsNew.getParent().setManaged(true);
    }

    private void setupForAdmin() {
        setupForSuperAdmin();
    }

    private void setupForManager() {
        setVisible(kpiEmployes, false);
        setVisible(kpiRevenu, true);
        setVisible(kpiMatieresAlert, true);
        setVisible(kpiClients, true);
        kpiClientsNew.getParent().setVisible(true);
        kpiClientsNew.getParent().setManaged(true);
    }

    private void setupForAgent() {
        setVisible(kpiEmployes, false);
        setVisible(kpiRevenu, true);
        setVisible(kpiMatieresAlert, true);
        setVisible(kpiClients, false);
        kpiClientsNew.getParent().setVisible(false);
        kpiClientsNew.getParent().setManaged(false);
    }

    private void setupForLecteur() {
        setVisible(kpiEmployes, false);
        setVisible(kpiRevenu, false);
        setVisible(kpiMatieresAlert, false);
        setVisible(kpiClients, false);
        kpiClientsNew.getParent().setVisible(false);
        kpiClientsNew.getParent().setManaged(false);
    }

    private void setupGreeting() {
        String name = userSession.getUsername();
        greetingLabel.setText("Bonjour, " + name + " 👋");
        String roleName = switch (userSession.getRole()) {
            case SUPER_ADMIN -> "Super Administrateur";
            case ADMIN       -> "Administrateur";
            case MANAGER     -> "Gestionnaire";
            case AGENT       -> "Agent";
            case LECTEUR     -> "Lecteur";
        };
        userRoleLabel.setText(roleName);
        userRoleLabel.getStyleClass().removeIf(c -> c.startsWith("role-badge-"));
        userRoleLabel.getStyleClass().add("role-badge-" + userSession.getRole().name().toLowerCase());
    }

    private void setupDate() {
        LocalDate today = LocalDate.now();
        String dayName = today.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.FRENCH);
        String formatted = dayName.substring(0, 1).toUpperCase() + dayName.substring(1)
                + " " + today.format(DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.FRENCH));
        dateLabel.setText(formatted);
    }

    @SuppressWarnings("unchecked")
    private void setupRecentOrdersTable() {
        if (recentOrdersTable == null) return;

        colOrderNum.setCellValueFactory(new PropertyValueFactory<>("numero"));

        colOrderClient.setCellValueFactory(cd -> {
            var clientId = cd.getValue().getClientId();
            if (clientId == null) return new javafx.beans.property.SimpleStringProperty("—");
            return clientRepository.findById(clientId)
                    .map(c -> new javafx.beans.property.SimpleStringProperty(
                            c.getNom() + (c.getPrenom() != null ? " " + c.getPrenom() : "")))
                    .orElse(new javafx.beans.property.SimpleStringProperty("Inconnu"));
        });

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yy HH:mm");
        colOrderDate.setCellValueFactory(new PropertyValueFactory<>("dateCommande"));
        colOrderDate.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.format(fmt));
            }
        });

        colOrderTotal.setCellValueFactory(cd -> {
            BigDecimal total = cd.getValue().getLignes().stream()
                    .map(l -> l.getPrixUnitaire().multiply(BigDecimal.valueOf(l.getQuantite())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal remise = cd.getValue().getRemise();
            if (remise != null) total = total.subtract(remise);
            return new javafx.beans.property.SimpleObjectProperty<>(total);
        });
        colOrderTotal.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : String.format("%.2f MAD", item));
            }
        });

        colOrderStatus.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colOrderStatus.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(StatutCommande item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setGraphic(null); return; }
                Label badge = new Label(formatStatut(item));
                badge.getStyleClass().addAll("status-badge", item.name().toLowerCase());
                setGraphic(badge);
                setText(null);
            }
        });
    }

    private static class DashboardStats {
        long totalProduits;
        long produitAlerts;
        long totalCommandes;
        long enAttente;
        long totalClients;
        long totalEmp;
        BigDecimal revenu;
        long matiereAlerts;
        List<ProduitJpaEntity> alerts;
        List<CommandeJpaEntity> recent;
    }

    private void loadData() {
        executor.submit(new FxTask<>(
            () -> {
                DashboardStats s = new DashboardStats();
                s.totalProduits = produitRepository.count();
                List<ProduitJpaEntity> allProducts = produitRepository.findAll();
                List<ProduitJpaEntity> allAlerts = allProducts.stream()
                    .filter(p -> p.getStockActuel() <= p.getStockMinimum())
                    .toList();
                s.produitAlerts = allAlerts.size();
                s.alerts = allAlerts.stream().limit(8).toList();
                s.totalCommandes = commandeRepository.count();
                s.enAttente = commandeRepository.countByStatut(StatutCommande.EN_ATTENTE);
                s.totalClients = clientRepository.count();
                s.totalEmp = employeRepository.count() + travailleurRepository.count();
                List<MatiereJpaEntity> allMatieres = matiereRepository.findAll();
                s.matiereAlerts = allMatieres.stream()
                    .filter(m -> m.getStockActuel().compareTo(m.getStockMinimum()) <= 0)
                    .count();
                List<CommandeJpaEntity> all = commandeRepository.findAllWithLignes();
                s.revenu = all.stream()
                    .filter(c -> c.getStatut() == StatutCommande.LIVREE)
                    .flatMap(c -> c.getLignes().stream())
                    .map(l -> l.getPrixUnitaire().multiply(BigDecimal.valueOf(l.getQuantite())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                s.recent = all.stream()
                    .sorted((a, b) -> b.getDateCommande().compareTo(a.getDateCommande()))
                    .limit(10)
                    .toList();
                return s;
            },
            s -> {
                kpiProduits.setText(String.valueOf(s.totalProduits));
                kpiProduitsAlert.setText(s.produitAlerts > 0 ? s.produitAlerts + " en alerte" : "Stock OK");
                kpiCommandes.setText(String.valueOf(s.totalCommandes));
                kpiCommandesEnAttente.setText(s.enAttente > 0 ? s.enAttente + " en attente" : "Aucune en attente");
                kpiClients.setText(String.valueOf(s.totalClients));
                kpiClientsNew.setText("Actifs");
                kpiEmployes.setText(String.valueOf(s.totalEmp));
                kpiRevenu.setText(String.format("%.0f", s.revenu));
                kpiMatieresAlert.setText(String.valueOf(s.matiereAlerts));
                recentOrdersTable.setItems(FXCollections.observableArrayList(s.recent));
                buildAlertsPanel(s.alerts);
                loadRevenueChart();
            },
            error -> {
                System.err.println("Dashboard load error: " + error.getMessage());
            }
        ));
    }

    private void buildAlertsPanel(List<ProduitJpaEntity> alerts) {
        if (alertsContainer == null) return;
        alertsContainer.getChildren().clear();
        alertCountLabel.setText(alerts.size() > 0 ? String.valueOf(alerts.size()) : "");
        alertCountLabel.setVisible(alerts.size() > 0);

        if (alerts.isEmpty()) {
            Label ok = new Label("✅ Aucune alerte de stock");
            ok.getStyleClass().add("alert-ok-label");
            alertsContainer.getChildren().add(ok);
            return;
        }

        for (ProduitJpaEntity p : alerts) {
            VBox row = new VBox(2);
            row.getStyleClass().add("alert-row");
            if (p.getStockActuel() == 0) row.getStyleClass().add("alert-row-critical");

            Label nameLabel = new Label(p.getNomFr());
            nameLabel.getStyleClass().add("alert-product-name");
            Label stockLabel = new Label("Stock: " + p.getStockActuel() + " / min " + p.getStockMinimum());
            stockLabel.getStyleClass().add(p.getStockActuel() == 0 ? "alert-stock-zero" : "alert-stock-low");
            row.getChildren().addAll(nameLabel, stockLabel);
            alertsContainer.getChildren().add(row);
        }
    }

    private void loadRevenueChart() {
        if (revenueChart == null) return;
        executor.submit(new FxTask<>(
            () -> {
                XYChart.Series<String, Number> series = new XYChart.Series<>();
                series.setName("Chiffre d'Affaires");
                DateTimeFormatter monthFmt = DateTimeFormatter.ofPattern("MMM yy", Locale.FRENCH);
                LocalDateTime now = LocalDateTime.now();
                for (int i = 5; i >= 0; i--) {
                    LocalDateTime debut = now.minusMonths(i).withDayOfMonth(1).withHour(0);
                    LocalDateTime fin = debut.plusMonths(1).minusSeconds(1);
                    BigDecimal ca = commandeRepository
                        .findByDateCommandeBetween(debut, fin).stream()
                        .filter(c -> c.getStatut() == StatutCommande.LIVREE)
                        .flatMap(c -> c.getLignes().stream())
                        .map(l -> l.getSousTotal() != null ? l.getSousTotal() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                    series.getData().add(new XYChart.Data<>(debut.format(monthFmt), ca));
                }
                return series;
            },
            series -> revenueChart.getData().setAll(series),
            error -> System.err.println("Revenue chart error: " + error.getMessage())
        ));
    }

    private String formatStatut(StatutCommande s) {
        return switch (s) {
            case EN_ATTENTE     -> "En attente";
            case CONFIRMEE      -> "Confirmée";
            case EN_PREPARATION -> "En préparation";
            case PRETE          -> "Prête";
            case LIVREE         -> "Livrée";
            case ANNULEE        -> "Annulée";
        };
    }

    @FXML public void handleRefresh()       { loadData(); }
    @FXML public void handleNewOrder()      { navigationManager.navigateTo(Route.COMMANDES_LIST); }
    @FXML public void handleNewProduct()    { navigationManager.navigateTo(Route.PRODUITS_LIST); }
    @FXML public void handleNewClient()     { navigationManager.navigateTo(Route.CLIENTS_LIST); }
    @FXML public void handleQuickReport()   { navigationManager.navigateTo(Route.RAPPORTS); }
    @FXML public void handleViewAllOrders() { navigationManager.navigateTo(Route.COMMANDES_LIST); }
}
