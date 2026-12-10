package ma.argancoop.application.controllers;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.HorizontalAlignment;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import lombok.RequiredArgsConstructor;
import ma.argancoop.application.navigation.NavigationManager;
import ma.argancoop.application.navigation.Route;
import ma.argancoop.core.async.BackgroundExecutor;
import ma.argancoop.core.async.FxTask;
import ma.argancoop.core.utils.DebounceUtils;
import ma.argancoop.modules.clients.data.repositories.ClientJpaRepository;
import ma.argancoop.modules.commandes.data.repositories.CommandeJpaRepository;
import ma.argancoop.modules.commandes.domain.entities.StatutCommande;
import ma.argancoop.modules.emballages.data.repositories.AchatEmballageJpaRepository;
import ma.argancoop.modules.emballages.data.repositories.EmballageJpaRepository;
import ma.argancoop.modules.employes.data.repositories.EmployeJpaRepository;
import ma.argancoop.modules.matieres.data.repositories.AchatMatiereJpaRepository;
import ma.argancoop.modules.matieres.data.repositories.MatiereJpaRepository;
import ma.argancoop.modules.produits.data.repositories.ProduitJpaRepository;
import ma.argancoop.modules.travailleurs.data.repositories.TravailleurJpaRepository;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
public class RapportController {

    private final NavigationManager navigationManager;
    private final BackgroundExecutor executor;
    private final CommandeJpaRepository commandeRepository;
    private final ProduitJpaRepository produitRepository;
    private final MatiereJpaRepository matiereRepository;
    private final EmballageJpaRepository emballageRepository;
    private final TravailleurJpaRepository travailleurRepository;
    private final EmployeJpaRepository employeRepository;
    private final ClientJpaRepository clientRepository;
    private final AchatMatiereJpaRepository achatMatiereRepository;
    private final AchatEmballageJpaRepository achatEmballageRepository;

    private final DebounceUtils debounce = new DebounceUtils();

    @FXML private ComboBox<String> reportTypeCombo;
    @FXML private DatePicker dateFromPicker;
    @FXML private DatePicker dateToPicker;
    @FXML private TableView<Object[]> reportTable;
    @FXML private Label totalLabel;
    @FXML private Label countLabel;
    @FXML private Label averageLabel;

    private String lastReportType;

    private record ReportData(ObservableList<Object[]> rows, String totalText, String countText, String averageText) {}

    @FXML
    public void initialize() {
        if (reportTypeCombo != null) {
            reportTypeCombo.setItems(FXCollections.observableArrayList(
                "Commandes / Ventes", "Produits / Stocks", "Matières Premières",
                "Emballages", "Travailleurs / Salaires", "Employés / Paie",
                "Clients", "Financier Général"));
            reportTypeCombo.getSelectionModel().selectFirst();
            lastReportType = reportTypeCombo.getValue();
        }
        if (dateFromPicker != null) dateFromPicker.setValue(LocalDate.now().withDayOfMonth(1));
        if (dateToPicker != null) dateToPicker.setValue(LocalDate.now());
    }

    @FXML
    public void handleGenerateReport() {
        loadData();
    }

    @FXML
    public void handleEmailReport() {
        showInfo("Email Rapport", "Le rapport sera envoyé par email.\n(Intégrer JavaMail + template HTML ici)");
    }

    public void loadData() {
        String type = reportTypeCombo != null ? reportTypeCombo.getValue() : null;
        if (type == null) { showAlert(Alert.AlertType.WARNING, "Type requis", "Sélectionnez un type de rapport."); return; }
        lastReportType = type;
        LocalDate from = dateFromPicker != null ? dateFromPicker.getValue() : null;
        LocalDate to = dateToPicker != null ? dateToPicker.getValue() : null;
        String period = (from != null ? from.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "—")
                + " → " + (to != null ? to.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "—");

        if (reportTable != null) {
            reportTable.getColumns().clear();
            reportTable.getItems().clear();
            reportTable.setPlaceholder(new ProgressIndicator());
        }

        executor.submit(new FxTask<>(
            () -> {
                try {
                    return switch (type) {
                        case "Commandes / Ventes" -> loadOrdersData(from, to);
                        case "Produits / Stocks" -> loadStockData();
                        case "Matières Premières" -> loadMatieresData();
                        case "Emballages" -> loadEmballagesData();
                        case "Travailleurs / Salaires" -> loadTravailleursData();
                        case "Employés / Paie" -> loadEmployesData();
                        case "Clients" -> loadClientsData();
                        case "Financier Général" -> loadFinancierData(from, to);
                        default -> null;
                    };
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            },
            result -> {
                if (result != null) {
                    applyReportData(type, period, result);
                }
                if (reportTable != null && reportTable.getItems().isEmpty()) {
                    reportTable.setPlaceholder(new Label("Aucun résultat"));
                }
            },
            error -> {
                if (reportTable != null) reportTable.setPlaceholder(new Label("Erreur : " + error.getMessage()));
                showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la génération du rapport : " + error.getMessage());
            }
        ));
    }

    private void applyReportData(String type, String period, ReportData data) {
        switch (type) {
            case "Commandes / Ventes" -> applyOrdersData(period, data);
            case "Produits / Stocks" -> applyStockData(period, data);
            case "Matières Premières" -> applyMatieresData(period, data);
            case "Emballages" -> applyEmballagesData(period, data);
            case "Travailleurs / Salaires" -> applyTravailleursData(period, data);
            case "Employés / Paie" -> applyEmployesData(period, data);
            case "Clients" -> applyClientsData(period, data);
            case "Financier Général" -> applyFinancierData(period, data);
        }
    }

    // ---- Commandes / Ventes ----

    @SuppressWarnings("unchecked")
    private ReportData loadOrdersData(LocalDate from, LocalDate to) {
        var all = commandeRepository.findAll();
        var filtered = all.stream().filter(c -> {
            LocalDate d = c.getDateCommande().toLocalDate();
            return (from == null || !d.isBefore(from)) && (to == null || !d.isAfter(to));
        }).toList();

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        ObservableList<Object[]> rows = FXCollections.observableArrayList();
        for (var c : filtered) {
            BigDecimal total = c.getLignes().stream()
                    .map(l -> l.getSousTotal() != null ? l.getSousTotal()
                            : l.getPrixUnitaire().multiply(BigDecimal.valueOf(l.getQuantite())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            rows.add(new Object[]{
                c.getNumero(),
                c.getClientId() != null ? c.getClientId().toString().substring(0, 8) + "…" : "—",
                c.getStatut().name(),
                String.format("%.2f", total),
                c.getDateCommande().format(fmt)
            });
        }

        BigDecimal totalRev = filtered.stream()
                .filter(c -> c.getStatut() == StatutCommande.LIVREE)
                .flatMap(c -> c.getLignes().stream())
                .map(l -> l.getSousTotal() != null ? l.getSousTotal()
                        : l.getPrixUnitaire().multiply(BigDecimal.valueOf(l.getQuantite())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long livrees = filtered.stream().filter(c -> c.getStatut() == StatutCommande.LIVREE).count();

        return new ReportData(rows,
                String.format("%.2f MAD", totalRev),
                filtered.size() + " commandes (" + livrees + " livrées)",
                null);
    }

    @SuppressWarnings("unchecked")
    private void applyOrdersData(String period, ReportData data) {
        if (reportTable != null) {
            Stream.of(
                createColumn("N° Commande", 0, 150),
                createColumn("Client", 1, 200),
                createColumn("Statut", 2, 130),
                createColumn("Total (MAD)", 3, 130),
                createColumn("Date", 4, 120)
            ).forEach(col -> reportTable.getColumns().add(col));
            reportTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
            reportTable.setItems(data.rows());
        }
        if (totalLabel != null) totalLabel.setText(data.totalText());
        if (countLabel != null) countLabel.setText(data.countText());
        if (averageLabel != null) averageLabel.setText(period);
    }

    // ---- Produits / Stocks ----

    @SuppressWarnings("unchecked")
    private ReportData loadStockData() {
        var produits = produitRepository.findAll();
        ObservableList<Object[]> rows = FXCollections.observableArrayList();
        for (var p : produits) {
            BigDecimal valeur = p.getPrixRevient() != null
                    ? p.getPrixRevient().multiply(BigDecimal.valueOf(p.getStockActuel()))
                    : p.getPrixVente().multiply(BigDecimal.valueOf(p.getStockActuel()));
            String alerte = p.getStockActuel() <= p.getStockMinimum() ? "\u26A0 " : "";
            rows.add(new Object[]{
                p.getReference(),
                p.getNomFr(),
                p.getCategorie(),
                alerte + p.getStockActuel() + " / " + p.getStockMinimum(),
                String.format("%.2f MAD", valeur)
            });
        }
        BigDecimal valeurTotale = produits.stream()
                .map(p -> (p.getPrixRevient() != null ? p.getPrixRevient() : p.getPrixVente())
                        .multiply(BigDecimal.valueOf(p.getStockActuel())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long alertes = produits.stream().filter(p -> p.getStockActuel() <= p.getStockMinimum()).count();
        return new ReportData(rows,
                String.format("%.2f MAD", valeurTotale),
                produits.size() + " produits (" + alertes + " alertes)",
                null);
    }

    @SuppressWarnings("unchecked")
    private void applyStockData(String period, ReportData data) {
        if (reportTable != null) {
            Stream.of(
                createColumn("Référence", 0, 130),
                createColumn("Nom", 1, 220),
                createColumn("Catégorie", 2, 130),
                createColumn("Stock", 3, 100),
                createColumn("Valeur", 4, 130)
            ).forEach(col -> reportTable.getColumns().add(col));
            reportTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
            reportTable.setItems(data.rows());
        }
        if (totalLabel != null) totalLabel.setText(data.totalText());
        if (countLabel != null) countLabel.setText(data.countText());
        if (averageLabel != null) averageLabel.setText(period);
    }

    // ---- Matières Premières ----

    @SuppressWarnings("unchecked")
    private ReportData loadMatieresData() {
        var matieres = matiereRepository.findAll();
        ObservableList<Object[]> rows = FXCollections.observableArrayList();
        for (var m : matieres) {
            String alerte = m.getStockActuel().compareTo(m.getStockMinimum()) <= 0 ? "\u26A0 " : "";
            rows.add(new Object[]{
                m.getNomFr(),
                m.getTypeMatiere().name(),
                alerte + m.getStockActuel() + " " + m.getUnite(),
                m.getStockMinimum() + " " + m.getUnite(),
                m.getPrixUnitaireMoyen() != null ? String.format("%.2f MAD", m.getPrixUnitaireMoyen()) : "—"
            });
        }
        BigDecimal valeurMatiere = matieres.stream()
                .filter(m -> m.getPrixUnitaireMoyen() != null)
                .map(m -> m.getPrixUnitaireMoyen().multiply(m.getStockActuel()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long alertesM = matieres.stream().filter(m -> m.getStockActuel().compareTo(m.getStockMinimum()) <= 0).count();
        return new ReportData(rows,
                String.format("%.2f MAD", valeurMatiere),
                matieres.size() + " matières (" + alertesM + " alertes)",
                null);
    }

    @SuppressWarnings("unchecked")
    private void applyMatieresData(String period, ReportData data) {
        if (reportTable != null) {
            Stream.of(
                createColumn("Nom", 0, 220),
                createColumn("Type", 1, 160),
                createColumn("Stock", 2, 130),
                createColumn("Stock Min", 3, 100),
                createColumn("Prix Unit. Moyen", 4, 150)
            ).forEach(col -> reportTable.getColumns().add(col));
            reportTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
            reportTable.setItems(data.rows());
        }
        if (totalLabel != null) totalLabel.setText(data.totalText());
        if (countLabel != null) countLabel.setText(data.countText());
        if (averageLabel != null) averageLabel.setText(period);
    }

    // ---- Emballages ----

    @SuppressWarnings("unchecked")
    private ReportData loadEmballagesData() {
        var emballages = emballageRepository.findAll();
        ObservableList<Object[]> rows = FXCollections.observableArrayList();
        for (var e : emballages) {
            String alerte = e.getStockActuel() <= e.getStockMinimum() ? "\u26A0 " : "";
            rows.add(new Object[]{
                e.getNomFr(),
                e.getTypeEmballage().name(),
                alerte + e.getStockActuel() + " " + e.getUnite(),
                e.getStockMinimum() + " " + e.getUnite(),
                e.getPrixUnitaireMoyen() != null ? String.format("%.2f MAD", e.getPrixUnitaireMoyen()) : "—"
            });
        }
        BigDecimal valeurEmb = emballages.stream()
                .filter(e -> e.getPrixUnitaireMoyen() != null)
                .map(e -> e.getPrixUnitaireMoyen().multiply(BigDecimal.valueOf(e.getStockActuel())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long alertesE = emballages.stream().filter(e -> e.getStockActuel() <= e.getStockMinimum()).count();
        return new ReportData(rows,
                String.format("%.2f MAD", valeurEmb),
                emballages.size() + " emballages (" + alertesE + " alertes)",
                null);
    }

    @SuppressWarnings("unchecked")
    private void applyEmballagesData(String period, ReportData data) {
        if (reportTable != null) {
            Stream.of(
                createColumn("Nom", 0, 220),
                createColumn("Type", 1, 160),
                createColumn("Stock", 2, 100),
                createColumn("Stock Min", 3, 100),
                createColumn("Prix Unit.", 4, 130)
            ).forEach(col -> reportTable.getColumns().add(col));
            reportTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
            reportTable.setItems(data.rows());
        }
        if (totalLabel != null) totalLabel.setText(data.totalText());
        if (countLabel != null) countLabel.setText(data.countText());
        if (averageLabel != null) averageLabel.setText(period);
    }

    // ---- Travailleurs / Salaires ----

    @SuppressWarnings("unchecked")
    private ReportData loadTravailleursData() {
        var travailleurs = travailleurRepository.findAll();
        ObservableList<Object[]> rows = FXCollections.observableArrayList();
        for (var t : travailleurs) {
            rows.add(new Object[]{
                t.getNom(),
                t.getPrenom(),
                t.getTachePrincipale() != null ? t.getTachePrincipale() : "—",
                String.format("%.2f MAD", t.getTauxJournalier()),
                t.isActif() ? "Oui" : "Non"
            });
        }
        BigDecimal totalSalaires = travailleurs.stream()
                .map(t -> t.getTauxJournalier().multiply(BigDecimal.valueOf(26)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long actifs = travailleurs.stream().filter(t -> t.isActif()).count();
        return new ReportData(rows,
                String.format("%.2f MAD/mois", totalSalaires),
                travailleurs.size() + " travailleurs (" + actifs + " actifs)",
                null);
    }

    @SuppressWarnings("unchecked")
    private void applyTravailleursData(String period, ReportData data) {
        if (reportTable != null) {
            Stream.of(
                createColumn("Nom", 0, 180),
                createColumn("Prénom", 1, 180),
                createColumn("Tâche", 2, 150),
                createColumn("Taux Journalier", 3, 150),
                createColumn("Actif", 4, 100)
            ).forEach(col -> reportTable.getColumns().add(col));
            reportTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
            reportTable.setItems(data.rows());
        }
        if (totalLabel != null) totalLabel.setText(data.totalText());
        if (countLabel != null) countLabel.setText(data.countText());
        if (averageLabel != null) averageLabel.setText(period);
    }

    // ---- Employés / Paie ----

    @SuppressWarnings("unchecked")
    private ReportData loadEmployesData() {
        var employes = employeRepository.findAll();
        ObservableList<Object[]> rows = FXCollections.observableArrayList();
        for (var e : employes) {
            rows.add(new Object[]{
                e.getNom(),
                e.getPrenom(),
                e.getPoste().name(),
                String.format("%.2f MAD", e.getSalaireMensuel()),
                e.getDepartement() != null ? e.getDepartement() : "—"
            });
        }
        BigDecimal masseSalariale = employes.stream()
                .map(e -> e.getSalaireMensuel())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long actifsE = employes.stream().filter(e -> e.isActif()).count();
        return new ReportData(rows,
                String.format("%.2f MAD/mois", masseSalariale),
                employes.size() + " employés (" + actifsE + " actifs)",
                null);
    }

    @SuppressWarnings("unchecked")
    private void applyEmployesData(String period, ReportData data) {
        if (reportTable != null) {
            Stream.of(
                createColumn("Nom", 0, 180),
                createColumn("Prénom", 1, 180),
                createColumn("Poste", 2, 150),
                createColumn("Salaire Mensuel", 3, 160),
                createColumn("Département", 4, 150)
            ).forEach(col -> reportTable.getColumns().add(col));
            reportTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
            reportTable.setItems(data.rows());
        }
        if (totalLabel != null) totalLabel.setText(data.totalText());
        if (countLabel != null) countLabel.setText(data.countText());
        if (averageLabel != null) averageLabel.setText(period);
    }

    // ---- Clients ----

    @SuppressWarnings("unchecked")
    private ReportData loadClientsData() {
        var clients = clientRepository.findAll();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        ObservableList<Object[]> rows = FXCollections.observableArrayList();
        for (var c : clients) {
            rows.add(new Object[]{
                c.getNom() + (c.getPrenom() != null ? " " + c.getPrenom() : ""),
                c.getVille() != null ? c.getVille() : "—",
                c.getTypeClient() != null ? c.getTypeClient() : "—",
                c.getTotalAchats() != null ? String.format("%.2f MAD", c.getTotalAchats()) : "0.00 MAD",
                c.getDernierAchat() != null ? c.getDernierAchat().format(fmt) : "—"
            });
        }
        BigDecimal totalAchats = clients.stream()
                .filter(c -> c.getTotalAchats() != null)
                .map(c -> c.getTotalAchats())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int totalCmd = clients.stream().mapToInt(c -> c.getNombreCommandes()).sum();
        return new ReportData(rows,
                String.format("%.2f MAD", totalAchats),
                clients.size() + " clients (" + totalCmd + " commandes)",
                null);
    }

    @SuppressWarnings("unchecked")
    private void applyClientsData(String period, ReportData data) {
        if (reportTable != null) {
            Stream.of(
                createColumn("Nom", 0, 180),
                createColumn("Ville", 1, 130),
                createColumn("Type", 2, 120),
                createColumn("Total Achats", 3, 150),
                createColumn("Dernier Achat", 4, 130)
            ).forEach(col -> reportTable.getColumns().add(col));
            reportTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
            reportTable.setItems(data.rows());
        }
        if (totalLabel != null) totalLabel.setText(data.totalText());
        if (countLabel != null) countLabel.setText(data.countText());
        if (averageLabel != null) averageLabel.setText(period);
    }

    // ---- Financier Général ----

    @SuppressWarnings("unchecked")
    private ReportData loadFinancierData(LocalDate from, LocalDate to) {
        var commandes = commandeRepository.findAll();
        var commandesFiltered = commandes.stream().filter(c -> {
            LocalDate d = c.getDateCommande().toLocalDate();
            return (from == null || !d.isBefore(from)) && (to == null || !d.isAfter(to));
        }).toList();

        var achatsM = achatMatiereRepository.findAll().stream()
                .filter(a -> from == null || !a.getDateAchat().isBefore(from))
                .filter(a -> to == null || !a.getDateAchat().isAfter(to))
                .toList();

        var achatsE = achatEmballageRepository.findAll().stream()
                .filter(a -> from == null || !a.getDateAchat().isBefore(from))
                .filter(a -> to == null || !a.getDateAchat().isAfter(to))
                .toList();

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        ObservableList<Object[]> rows = FXCollections.observableArrayList();

        for (var c : commandesFiltered) {
            BigDecimal total = c.getLignes().stream()
                    .map(l -> l.getSousTotal() != null ? l.getSousTotal()
                            : l.getPrixUnitaire().multiply(BigDecimal.valueOf(l.getQuantite())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            rows.add(new Object[]{"Vente", c.getNumero(), String.format("%.2f", total),
                    c.getDateCommande().format(fmt), c.getStatut().name()});
        }
        for (var a : achatsM) {
            rows.add(new Object[]{"Achat Matière", a.getNumeroLot() != null ? a.getNumeroLot() : "—",
                    String.format("%.2f", a.getMontantTotal()), a.getDateAchat().format(fmt), "Payé"});
        }
        for (var a : achatsE) {
            rows.add(new Object[]{"Achat Emballage", "—",
                    String.format("%.2f", a.getMontantTotal()), a.getDateAchat().format(fmt), "Payé"});
        }

        BigDecimal revenus = commandesFiltered.stream()
                .filter(c -> c.getStatut() == StatutCommande.LIVREE)
                .flatMap(c -> c.getLignes().stream())
                .map(l -> l.getSousTotal() != null ? l.getSousTotal()
                        : l.getPrixUnitaire().multiply(BigDecimal.valueOf(l.getQuantite())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal depensesM = achatsM.stream()
                .map(a -> a.getMontantTotal())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal depensesE = achatsE.stream()
                .map(a -> a.getMontantTotal())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal depenses = depensesM.add(depensesE);
        BigDecimal marge = revenus.subtract(depenses);

        return new ReportData(rows,
                String.format("%.2f MAD", marge),
                "Rev: " + String.format("%.0f", revenus) + " | Dép: " + String.format("%.0f", depenses),
                null);
    }

    @SuppressWarnings("unchecked")
    private void applyFinancierData(String period, ReportData data) {
        if (reportTable != null) {
            Stream.of(
                createColumn("Source", 0, 180),
                createColumn("Référence", 1, 200),
                createColumn("Montant (MAD)", 2, 160),
                createColumn("Date", 3, 120),
                createColumn("Statut", 4, 130)
            ).forEach(col -> reportTable.getColumns().add(col));
            reportTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
            reportTable.setItems(data.rows());
        }
        if (totalLabel != null) totalLabel.setText(data.totalText());
        if (countLabel != null) countLabel.setText(data.countText());
        if (averageLabel != null) averageLabel.setText(period);
    }

    // ---- Export / utilitaires ----

    @FXML
    public void handleExportPdf() {
        if (reportTable == null || reportTable.getItems().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Export PDF", "Générez d'abord un rapport.");
            return;
        }
        FileChooser fc = new FileChooser();
        fc.setTitle("Exporter en PDF");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichier PDF", "*.pdf"));
        fc.setInitialFileName("rapport_" + lastReportType + "_" + LocalDate.now() + ".pdf");
        File file = fc.showSaveDialog(navigationManager.getPrimaryStage());
        if (file == null) return;

        try (FileOutputStream fos = new FileOutputStream(file);
             PdfDocument pdfDoc = new PdfDocument(new PdfWriter(fos));
             Document doc = new Document(pdfDoc)) {

            doc.add(new Paragraph("Rapport : " + lastReportType)
                    .setBold().setFontSize(18));
            doc.add(new Paragraph("Généré le " + LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
                    .setFontSize(10));
            doc.add(new Paragraph(" "));

            var columns = reportTable.getColumns();
            if (columns.isEmpty()) return;

            Table table = new Table(UnitValue.createPercentArray(columns.size()))
                    .useAllAvailableWidth()
                    .setHorizontalAlignment(HorizontalAlignment.CENTER);

            for (var col : columns) {
                table.addHeaderCell(new Cell().add(new Paragraph(col.getText()).setBold().setFontSize(9)));
            }
            for (var row : reportTable.getItems()) {
                Object[] data = (Object[]) row;
                for (int i = 0; i < columns.size() && i < data.length; i++) {
                    table.addCell(new Cell().add(new Paragraph(
                            data[i] != null ? data[i].toString() : "").setFontSize(8)));
                }
            }
            doc.add(table);
            showAlert(Alert.AlertType.INFORMATION, "Export PDF", "Rapport exporté avec succès → " + file.getName());
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Export PDF", "Erreur lors de l'export : " + e.getMessage());
        }
    }

    @FXML
    public void handleExportExcel() {
        if (reportTable == null || reportTable.getItems().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Export Excel", "Générez d'abord un rapport.");
            return;
        }
        FileChooser fc = new FileChooser();
        fc.setTitle("Exporter en Excel");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichier Excel", "*.xlsx"));
        fc.setInitialFileName("rapport_" + lastReportType + "_" + LocalDate.now() + ".xlsx");
        File file = fc.showSaveDialog(navigationManager.getPrimaryStage());
        if (file == null) return;

        try (XSSFWorkbook workbook = new XSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(file)) {

            var sheet = workbook.createSheet("Rapport " + lastReportType);

            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerFont.setFontHeightInPoints((short) 11);

            org.apache.poi.ss.usermodel.CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            org.apache.poi.ss.usermodel.CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);

            var columns = reportTable.getColumns();
            org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(0);
            for (int i = 0; i < columns.size(); i++) {
                var cell = headerRow.createCell(i);
                cell.setCellValue(columns.get(i).getText());
                cell.setCellStyle(headerStyle);
            }

            for (int r = 0; r < reportTable.getItems().size(); r++) {
                Object[] data = (Object[]) reportTable.getItems().get(r);
                org.apache.poi.ss.usermodel.Row row = sheet.createRow(r + 1);
                for (int c = 0; c < columns.size() && c < data.length; c++) {
                    var cell = row.createCell(c);
                    cell.setCellValue(data[c] != null ? data[c].toString() : "");
                    cell.setCellStyle(dataStyle);
                }
            }

            for (int i = 0; i < columns.size(); i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(fos);
            showAlert(Alert.AlertType.INFORMATION, "Export Excel", "Rapport exporté avec succès → " + file.getName());
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Export Excel", "Erreur lors de l'export : " + e.getMessage());
        }
    }

    @FXML
    public void handlePrintReport() {
        if (reportTable == null || reportTable.getItems().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Impression", "Générez d'abord un rapport.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Rapport : ").append(lastReportType).append("\n");
        sb.append("Généré le : ").append(LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n\n");
        for (var col : reportTable.getColumns()) {
            sb.append(String.format("%-20s", col.getText()));
        }
        sb.append("\n").append("-".repeat(100)).append("\n");
        for (var row : reportTable.getItems()) {
            Object[] data = (Object[]) row;
            for (int i = 0; i < reportTable.getColumns().size() && i < data.length; i++) {
                sb.append(String.format("%-20s", data[i] != null ? data[i].toString() : ""));
            }
            sb.append("\n");
        }
        showAlert(Alert.AlertType.INFORMATION, "Impression",
                "Rapport prêt pour impression (" + reportTable.getItems().size() + " lignes).\n\n" + sb);
    }

    @FXML
    public void handleRefresh() {
        LocalDate from = dateFromPicker != null ? dateFromPicker.getValue() : null;
        LocalDate to = dateToPicker != null ? dateToPicker.getValue() : null;
        if (lastReportType != null && reportTypeCombo != null) {
            reportTypeCombo.setValue(lastReportType);
            loadData();
        }
    }

    @FXML
    public void handleBack() {
        navigationManager.navigateTo(Route.DASHBOARD);
    }

    @SuppressWarnings("unchecked")
    private TableColumn<Object[], String> createColumn(String text, int index, double width) {
        TableColumn<Object[], String> col = new TableColumn<>(text);
        col.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue() != null && cd.getValue().length > index && cd.getValue()[index] != null
                        ? cd.getValue()[index].toString() : ""));
        col.setPrefWidth(width);
        return col;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
