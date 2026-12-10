package ma.argancoop.application.controllers;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.application.Platform;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;
import lombok.RequiredArgsConstructor;
import ma.argancoop.core.async.BackgroundExecutor;
import ma.argancoop.core.async.FxTask;
import ma.argancoop.core.pdf.PdfTemplateEngine;
import ma.argancoop.core.utils.DebounceUtils;
import ma.argancoop.core.utils.PaginationHelper;
import ma.argancoop.application.navigation.NavigationManager;
import ma.argancoop.application.navigation.Route;
import ma.argancoop.modules.clients.data.entities.ClientJpaEntity;
import ma.argancoop.modules.clients.data.repositories.ClientJpaRepository;
import ma.argancoop.modules.commandes.data.entities.CommandeJpaEntity;
import ma.argancoop.modules.commandes.data.entities.LigneCommandeJpaEntity;
import ma.argancoop.modules.commandes.data.repositories.CommandeJpaRepository;
import ma.argancoop.modules.commandes.domain.entities.StatutCommande;
import ma.argancoop.modules.produits.data.entities.ProduitJpaEntity;
import ma.argancoop.modules.produits.data.repositories.ProduitJpaRepository;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Scope("prototype")
@RequiredArgsConstructor
public class CommandeController {

    private final NavigationManager navigationManager;
    private final CommandeJpaRepository commandeRepository;
    private final ClientJpaRepository clientRepository;
    private final ProduitJpaRepository produitRepository;
    private final BackgroundExecutor executor;
    private final PdfTemplateEngine pdfTemplateEngine;
    private final DebounceUtils debounce = new DebounceUtils();

    @FXML private TableView<CommandeJpaEntity> commandeTable;
    @FXML private TableColumn<CommandeJpaEntity, String>        colNum;
    @FXML private TableColumn<CommandeJpaEntity, String>        colClient;
    @FXML private TableColumn<CommandeJpaEntity, LocalDateTime> colDate;
    @FXML private TableColumn<CommandeJpaEntity, LocalDateTime> colDateLiv;
    @FXML private TableColumn<CommandeJpaEntity, Integer>       colNbLignes;
    @FXML private TableColumn<CommandeJpaEntity, String>        colPaiement;
    @FXML private TableColumn<CommandeJpaEntity, BigDecimal>    colTotal;
    @FXML private TableColumn<CommandeJpaEntity, StatutCommande> colStatut;
    @FXML private TableColumn<CommandeJpaEntity, Void>          colActions;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private Label countLabel;
    @FXML private Button prevPageBtn;
    @FXML private Button nextPageBtn;
    @FXML private Label pageLabel;

    private PaginationHelper<CommandeJpaEntity> pagination;
    @FXML private Label totalRevLabel;
    @FXML private HBox selectionActionsBar;

    @FXML private ComboBox<ClientJpaEntity> clientCombo;
    @FXML private DatePicker datePicker;
    @FXML private TextField remiseField;
    @FXML private TextField fraisLivraisonField;
    @FXML private TextField tvaField;
    @FXML private ComboBox<String> modePaiementCombo;
    @FXML private TextArea notesArea;
    @FXML private TableView<LigneCommandeJpaEntity> lignesTable;
    @FXML private TableColumn<LigneCommandeJpaEntity, String>     colProduit;
    @FXML private TableColumn<LigneCommandeJpaEntity, Integer>    colQuantite;
    @FXML private TableColumn<LigneCommandeJpaEntity, BigDecimal> colPrixUnit;
    @FXML private TableColumn<LigneCommandeJpaEntity, BigDecimal> colRemiseLigne;
    @FXML private TableColumn<LigneCommandeJpaEntity, BigDecimal> colSousTotal;
    @FXML private TableColumn<LigneCommandeJpaEntity, Void>       colDelete;
    @FXML private Label sousTotalLabel;
    @FXML private Label remiseLabel;
    @FXML private Label fraisLabel;
    @FXML private Label tvaLabel;
    @FXML private Label totalLabel;
    @FXML private Label clientPhoneLabel;
    @FXML private Label clientEmailLabel;
    @FXML private VBox clientInfoBox;

    @FXML private Label numeroLabel;
    @FXML private Label clientLabel;
    @FXML private Label dateLabel;
    @FXML private Label statutLabel;
    @FXML private Label fraisLivraisonLabel;

    private static UUID displayedCommandeId;

    private ObservableList<CommandeJpaEntity> masterData;
    private FilteredList<CommandeJpaEntity> filteredData;
    private final ObservableList<LigneCommandeJpaEntity> lignes = FXCollections.observableArrayList();
    private StatutCommande currentPillFilter = null;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    public void initialize() {
        // Determine which screen is loaded based on which FXML element exists
        if (commandeTable != null) {
            initListScreen();
        } else if (clientCombo != null) {
            initFormScreen();
        } else if (numeroLabel != null) {
            initDetailScreen();
        }
    }


    @SuppressWarnings("unchecked")
    private void initListScreen() {
        setupListColumns();
        loadData();
        setupSearchFilter();
        setupStatusDropdownFilter();
    }

    @SuppressWarnings("unchecked")
    private void setupListColumns() {
        colNum.setCellValueFactory(new PropertyValueFactory<>("numero"));

        colClient.setCellValueFactory(cd -> {
            UUID cid = cd.getValue().getClientId();
            if (cid == null) return new SimpleStringProperty("—");
            return clientRepository.findById(cid)
                    .map(c -> new SimpleStringProperty(c.getNom()
                            + (c.getPrenom() != null ? " " + c.getPrenom() : "")))
                    .orElse(new SimpleStringProperty("Inconnu"));
        });

        colDate.setCellValueFactory(new PropertyValueFactory<>("dateCommande"));
        colDate.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.format(DATE_FMT));
            }
        });

        colDateLiv.setCellValueFactory(new PropertyValueFactory<>("dateLivraison"));
        colDateLiv.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "—" : item.format(DATE_FMT));
            }
        });

        colNbLignes.setCellValueFactory(cd ->
                new SimpleObjectProperty<>(cd.getValue().getLignes().size()));

        colPaiement.setCellValueFactory(cd -> {
            String mode = cd.getValue().getModePaiement();
            return new SimpleStringProperty(mode != null ? mode : "—");
        });

        colTotal.setCellValueFactory(cd -> new SimpleObjectProperty<>(computeTotal(cd.getValue())));
        colTotal.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : String.format("%.2f", item));
                setStyle(empty ? "" : "-fx-font-weight: bold;");
            }
        });

        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(StatutCommande item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); setText(null); return; }
                Label badge = new Label(formatStatut(item));
                badge.getStyleClass().addAll("status-badge", item.name().toLowerCase());
                setGraphic(badge);
                setText(null);
            }
        });

        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button detailBtn  = new Button("👁");
            private final Button confirmBtn = new Button("✅");
            private final Button cancelBtn  = new Button("❌");
            private final Button invoiceBtn = new Button("🧾");
            {
                detailBtn.getStyleClass().addAll("btn-outline", "btn-sm");
                confirmBtn.getStyleClass().addAll("btn-success", "btn-sm");
                cancelBtn.getStyleClass().addAll("btn-danger", "btn-sm");
                invoiceBtn.getStyleClass().addAll("btn-outline", "btn-sm");
                Tooltip.install(detailBtn,  new Tooltip("Voir détail"));
                Tooltip.install(confirmBtn, new Tooltip("Confirmer"));
                Tooltip.install(cancelBtn,  new Tooltip("Annuler"));
                Tooltip.install(invoiceBtn, new Tooltip("Facture PDF"));
            }
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                CommandeJpaEntity c = getTableView().getItems().get(getIndex());
                confirmBtn.setVisible(c.getStatut() == StatutCommande.EN_ATTENTE);
                confirmBtn.setManaged(c.getStatut() == StatutCommande.EN_ATTENTE);
                boolean cancellable = c.getStatut() != StatutCommande.LIVREE && c.getStatut() != StatutCommande.ANNULEE;
                cancelBtn.setVisible(cancellable);
                cancelBtn.setManaged(cancellable);
                detailBtn.setOnAction(e -> doViewDetail(c));
                confirmBtn.setOnAction(e -> doConfirm(c));
                cancelBtn.setOnAction(e -> doCancel(c));
                invoiceBtn.setOnAction(e -> doInvoice(c));
                setGraphic(new HBox(4, detailBtn, confirmBtn, cancelBtn, invoiceBtn));
            }
        });

        commandeTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private void loadData() {
        commandeTable.setPlaceholder(new ProgressIndicator());
        executor.submit(new FxTask<>(
            () -> {
                List<CommandeJpaEntity> all = commandeRepository.findAll();
                all.sort((a, b) -> b.getDateCommande().compareTo(a.getDateCommande()));
                return all;
            },
            result -> {
                masterData = FXCollections.observableArrayList(result);
                filteredData = new FilteredList<>(masterData);
                pagination = new PaginationHelper<>(filteredData, 50);
                commandeTable.setItems(pagination.getPageView());
                commandeTable.setPlaceholder(new Label("Aucune donnée"));
                updateStatusBar();
            },
            error -> {
                commandeTable.setPlaceholder(new Label("Erreur : " + error.getMessage()));
            }
        ));
    }

    private void setupSearchFilter() {
        if (searchField == null) return;
        searchField.textProperty().addListener((obs, o, q) -> debounce.debounce(300, this::applyFilters));
    }

    private void setupStatusDropdownFilter() {
        if (statusFilter == null) return;
        statusFilter.setItems(FXCollections.observableArrayList("Tous", "EN_ATTENTE", "CONFIRMEE", "EN_PREPARATION", "PRETE", "LIVREE", "ANNULEE"));
        statusFilter.getSelectionModel().selectedItemProperty().addListener((obs, o, v) -> applyFilters());
        statusFilter.getSelectionModel().selectFirst();
    }

    private void applyFilters() {
        if (filteredData == null) return;
        String q   = searchField != null ? searchField.getText() : null;
        String stat = statusFilter != null ? statusFilter.getSelectionModel().getSelectedItem() : null;

        filteredData.setPredicate(c -> {
            boolean matchQ = q == null || q.isBlank()
                    || c.getNumero().toLowerCase().contains(q.toLowerCase());
            boolean matchPill = currentPillFilter == null || c.getStatut() == currentPillFilter;
            boolean matchDrop = stat == null || "Tous".equals(stat) || c.getStatut().name().equals(stat);
            return matchQ && matchPill && matchDrop;
        });
        if (pagination != null) pagination.navigate(0);
        updateStatusBar();
    }

    private void updateStatusBar() {
        if (pagination != null) {
            if (countLabel != null) countLabel.setText(pagination.getSummaryText());
            if (pageLabel != null) pageLabel.setText(pagination.getPageText());
            if (prevPageBtn != null) prevPageBtn.setDisable(pagination.isFirstPage());
            if (nextPageBtn != null) nextPageBtn.setDisable(pagination.isLastPage());
        } else {
            int count = filteredData != null ? filteredData.size() : 0;
            if (countLabel != null) countLabel.setText(count + " commande(s)");
        }
        if (totalRevLabel != null) {
            BigDecimal total = (filteredData != null ? filteredData : FXCollections.<CommandeJpaEntity>emptyObservableList())
                    .stream().map(this::computeTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
            totalRevLabel.setText("Total filtré : " + String.format("%.2f MAD", total));
        }
    }

    @FXML private void handlePrevPage() {
        if (pagination != null) { pagination.previous(); updateStatusBar(); }
    }

    @FXML private void handleNextPage() {
        if (pagination != null) { pagination.next(); updateStatusBar(); }
    }

    @FXML public void filterAll()           { currentPillFilter = null;                          applyFilters(); }
    @FXML public void filterEnAttente()     { currentPillFilter = StatutCommande.EN_ATTENTE;     applyFilters(); }
    @FXML public void filterConfirmee()     { currentPillFilter = StatutCommande.CONFIRMEE;      applyFilters(); }
    @FXML public void filterEnPreparation() { currentPillFilter = StatutCommande.EN_PREPARATION; applyFilters(); }
    @FXML public void filterPrete()         { currentPillFilter = StatutCommande.PRETE;          applyFilters(); }
    @FXML public void filterLivree()        { currentPillFilter = StatutCommande.LIVREE;         applyFilters(); }
    @FXML public void filterAnnulee()       { currentPillFilter = StatutCommande.ANNULEE;        applyFilters(); }

    @FXML public void handleNew() {
        navigationManager.invalidateCache(Route.NEW_COMMANDE);
        navigationManager.navigateTo(Route.NEW_COMMANDE);
    }

    @FXML public void handleViewDetail() {
        CommandeJpaEntity c = commandeTable.getSelectionModel().getSelectedItem();
        if (c == null) { warn("Sélection requise", "Veuillez sélectionner une commande."); return; }
        doViewDetail(c);
    }

    private void doViewDetail(CommandeJpaEntity c) {
        displayedCommandeId = c.getId();
        navigationManager.invalidateCache(Route.COMMANDE_DETAIL);
        navigationManager.navigateTo(Route.COMMANDE_DETAIL);
    }

    @FXML public void handleConfirm() {
        CommandeJpaEntity c = commandeTable.getSelectionModel().getSelectedItem();
        if (c == null) { warn("Sélection requise", "Veuillez sélectionner une commande."); return; }
        doConfirm(c);
    }
    private void doConfirm(CommandeJpaEntity c) {
        if (c.getStatut() != StatutCommande.EN_ATTENTE) {
            warn("Statut invalide", "Seules les commandes EN ATTENTE peuvent être confirmées."); return;
        }
        c.setStatut(StatutCommande.CONFIRMEE);
        commandeRepository.save(c);
        loadData();
        info("Succès", "Commande " + c.getNumero() + " confirmée ✅");
    }

    @FXML public void handleMarkPreparing() {
        CommandeJpaEntity c = commandeTable.getSelectionModel().getSelectedItem();
        if (c == null) { warn("Sélection", "Sélectionnez une commande."); return; }
        if (c.getStatut() != StatutCommande.CONFIRMEE) { warn("Statut", "La commande doit être CONFIRMÉE."); return; }
        c.setStatut(StatutCommande.EN_PREPARATION);
        commandeRepository.save(c); loadData(); info("OK", "Commande en préparation ⚙️");
    }

    @FXML public void handleMarkReady() {
        CommandeJpaEntity c = commandeTable.getSelectionModel().getSelectedItem();
        if (c == null) { warn("Sélection", "Sélectionnez une commande."); return; }
        if (c.getStatut() != StatutCommande.EN_PREPARATION) { warn("Statut", "La commande doit être EN PRÉPARATION."); return; }
        c.setStatut(StatutCommande.PRETE);
        commandeRepository.save(c); loadData(); info("OK", "Commande prête 📦");
    }

    @FXML public void handleMarkDelivered() {
        CommandeJpaEntity c = commandeTable.getSelectionModel().getSelectedItem();
        if (c == null) { warn("Sélection", "Sélectionnez une commande."); return; }
        if (c.getStatut() != StatutCommande.PRETE) { warn("Statut", "La commande doit être PRÊTE."); return; }
        c.setStatut(StatutCommande.LIVREE);
        c.setDateLivraison(LocalDateTime.now());
        commandeRepository.save(c); loadData(); info("OK", "Commande livrée 🚚");
    }

    @FXML public void handleCancel() {
        CommandeJpaEntity c = commandeTable.getSelectionModel().getSelectedItem();
        if (c == null) { warn("Sélection", "Sélectionnez une commande."); return; }
        doCancel(c);
    }
    private void doCancel(CommandeJpaEntity c) {
        if (c.getStatut() == StatutCommande.LIVREE || c.getStatut() == StatutCommande.ANNULEE) {
            warn("Impossible", "Cette commande ne peut plus être annulée."); return;
        }
        TextInputDialog dlg = new TextInputDialog();
        dlg.setTitle("Annulation");
        dlg.setHeaderText("Motif d'annulation pour " + c.getNumero());
        dlg.setContentText("Motif :");
        dlg.showAndWait().ifPresent(reason -> {
            if (reason.isBlank()) { warn("Motif requis", "Le motif ne peut pas être vide."); return; }
            c.setStatut(StatutCommande.ANNULEE);
            c.setMotifAnnulation(reason);
            commandeRepository.save(c);
            loadData();
            info("Annulée", "Commande " + c.getNumero() + " annulée ❌");
        });
    }

    @FXML public void handleGenerateInvoice() {
        CommandeJpaEntity c = commandeTable != null
                ? commandeTable.getSelectionModel().getSelectedItem() : null;
        if (c == null) { warn("Sélection", "Sélectionnez une commande."); return; }
        doInvoice(c);
    }
    private void doInvoice(CommandeJpaEntity c) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Générer la facture");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));
        fc.setInitialFileName("facture-" + c.getNumero() + ".pdf");
        File file = fc.showSaveDialog(commandeTable.getScene().getWindow());
        if (file != null) {
            Platform.runLater(() -> {
                try (OutputStream out = new FileOutputStream(file)) {
                    String clientInfo = "Client ID: " + (c.getClientId() != null ? c.getClientId().toString() : "N/A");
                    List<LigneCommandeJpaEntity> lignes = c.getLignes();
                    List<String[]> rows = lignes.stream().map(l -> new String[]{
                        l.getNomProduitSnapshot() != null ? l.getNomProduitSnapshot() : "",
                        String.valueOf(l.getQuantite()),
                        l.getPrixUnitaire() != null ? String.format("%.2f", l.getPrixUnitaire()) : "0.00",
                        l.getSousTotal() != null ? String.format("%.2f", l.getSousTotal()) : "0.00"
                    }).collect(Collectors.toList());
                    BigDecimal totalCommande = computeTotal(c);
                    pdfTemplateEngine.generateInvoice(
                        "Facture N° " + c.getNumero(),
                        "ArganCoop - Coopérative d'Argan",
                        clientInfo,
                        new String[]{"Produit","Qté","Prix unitaire","Total"},
                        rows,
                        totalCommande.doubleValue(),
                        0.0,  // TVA par défaut
                        totalCommande.doubleValue(),
                        out);
                    info("Facture PDF", "Facture générée : " + file.getName());
                } catch (Exception e) {
                    warn("Erreur", e.getMessage());
                }
            });
        }
    }

    @FXML public void handleExportExcel() {
        info("Export Excel", "Export Excel des commandes\n(Fonctionnalité : intégrer Apache POI)");
    }

    @FXML public void handleRefresh()  { if (masterData != null) loadData(); }
    @FXML public void handleBack()     { navigationManager.navigateTo(Route.DASHBOARD); }

    // Aliases for FXML compatibility
    @FXML public void handleAdd()    { handleNew(); }
    @FXML public void handleEdit()   { handleViewDetail(); }
    @FXML public void handleDelete() { handleCancel(); }

    @FXML public void handlePrintDelivery() {
        CommandeJpaEntity c = commandeTable.getSelectionModel().getSelectedItem();
        if (c == null) { warn("Sélection", "Sélectionnez une commande."); return; }
        FileChooser fc = new FileChooser();
        fc.setTitle("Bon de livraison");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));
        fc.setInitialFileName("BL-" + c.getNumero() + ".pdf");
        File file = fc.showSaveDialog(commandeTable.getScene().getWindow());
        if (file != null) {
            Platform.runLater(() -> {
                try (OutputStream out = new FileOutputStream(file)) {
                    String clientInfo = "Client ID: " + (c.getClientId() != null ? c.getClientId().toString() : "N/A");
                    List<LigneCommandeJpaEntity> lignes = c.getLignes();
                    List<String[]> rows = lignes.stream().map(l -> new String[]{
                        l.getNomProduitSnapshot() != null ? l.getNomProduitSnapshot() : "",
                        String.valueOf(l.getQuantite()),
                        l.getPrixUnitaire() != null ? String.format("%.2f", l.getPrixUnitaire()) : "0.00"
                    }).collect(Collectors.toList());
                    pdfTemplateEngine.generateReport("Bon de livraison N° " + c.getNumero(),
                        "Client : " + clientInfo,
                        new String[]{"Produit","Qté","Prix unitaire"}, rows, out);
                    info("Bon de livraison", "BL généré : " + file.getName());
                } catch (Exception e) {
                    warn("Erreur", e.getMessage());
                }
            });
        }
    }

    @FXML public void handleDuplicate() {
        CommandeJpaEntity src = commandeTable.getSelectionModel().getSelectedItem();
        if (src == null) { warn("Sélection", "Sélectionnez une commande à dupliquer."); return; }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Dupliquer la commande " + src.getNumero() + " ?",
                ButtonType.YES, ButtonType.CANCEL);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn != ButtonType.YES) return;

            String newNum = commandeRepository.findMaxNumero()
                    .map(n -> String.format("CMD-%05d",
                            Integer.parseInt(n.replace("CMD-", "")) + 1))
                    .orElse("CMD-00001");

            CommandeJpaEntity clone = CommandeJpaEntity.builder()
                    .numero(newNum)
                    .clientId(src.getClientId())
                    .statut(StatutCommande.EN_ATTENTE)
                    .dateCommande(LocalDateTime.now())
                    .remise(src.getRemise())
                    .fraisLivraison(src.getFraisLivraison())
                    .modePaiement(src.getModePaiement())
                    .statutPaiement("EN_ATTENTE")
                    .notes("Dupliqué de " + src.getNumero())
                    .lignes(src.getLignes().stream()
                            .map(l -> LigneCommandeJpaEntity.builder()
                                    .produitId(l.getProduitId())
                                    .nomProduitSnapshot(l.getNomProduitSnapshot())
                                    .quantite(l.getQuantite())
                                    .prixUnitaire(l.getPrixUnitaire())
                                    .remiseLigne(l.getRemiseLigne())
                                    .sousTotal(l.getSousTotal())
                                    .build())
                            .collect(java.util.stream.Collectors.toList()))
                    .build();
            commandeRepository.save(clone);
            loadData();
            info("Succès", "Commande dupliquée : " + newNum);
        });
    }

    @FXML public void handleEmailInvoice() {
        CommandeJpaEntity c = commandeTable.getSelectionModel().getSelectedItem();
        if (c == null) { warn("Sélection", "Sélectionnez une commande."); return; }
        info("Email facture",
                "Envoi de la facture pour " + c.getNumero() + " par email" +
                "\n(Intégrer JavaMail / Spring Mail)");
    }


    private void initFormScreen() {
        List<ClientJpaEntity> clients = clientRepository.findAll();
        clientCombo.setItems(FXCollections.observableArrayList(clients));
        clientCombo.setConverter(new StringConverter<>() {
            @Override public String toString(ClientJpaEntity c) {
                return c == null ? "" : c.getNom() + (c.getPrenom() != null ? " " + c.getPrenom() : "");
            }
            @Override public ClientJpaEntity fromString(String s) { return null; }
        });
        if (!clients.isEmpty()) clientCombo.getSelectionModel().selectFirst();
        clientCombo.getSelectionModel().selectedItemProperty().addListener((obs, o, c) -> updateClientInfo(c));

        datePicker.setValue(LocalDate.now());
        modePaiementCombo.setItems(FXCollections.observableArrayList(
                "Espèces", "Virement bancaire", "Chèque", "Crédit client", "Autre"));
        modePaiementCombo.setValue("Espèces");
        lignesTable.setItems(lignes);
        setupFormColumns();
        setupTotalsListeners();
        updateClientInfo(clientCombo.getValue());
    }

    private void initDetailScreen() {
        if (displayedCommandeId == null) {
            warn("Erreur", "Aucune commande sélectionnée.");
            navigationManager.navigateTo(Route.COMMANDES_LIST);
            return;
        }
        commandeRepository.findById(displayedCommandeId).ifPresentOrElse(cmd -> {
            ClientJpaEntity client = cmd.getClientId() != null
                ? clientRepository.findById(cmd.getClientId()).orElse(null) : null;
            numeroLabel.setText(cmd.getNumero());
            clientLabel.setText(client != null ? client.getNom() + " " + (client.getPrenom() != null ? client.getPrenom() : "") : "—");
            dateLabel.setText(cmd.getDateCommande() != null ? cmd.getDateCommande().format(DATE_FMT) : "—");
            statutLabel.setText(formatStatut(cmd.getStatut()));
            lignesTable.setItems(FXCollections.observableArrayList(cmd.getLignes()));
            setupDetailColumns();
            remiseLabel.setText(cmd.getRemise() != null ? cmd.getRemise().toPlainString() + " MAD" : "—");
            fraisLivraisonLabel.setText(cmd.getFraisLivraison() != null ? cmd.getFraisLivraison().toPlainString() + " MAD" : "—");
            BigDecimal tva = cmd.getLignes().stream()
                .map(LigneCommandeJpaEntity::getSousTotal)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .multiply(new BigDecimal("0.20"));
            tvaLabel.setText(tva.toPlainString() + " MAD");
            BigDecimal total = computeTotal(cmd);
            totalLabel.setText(total.toPlainString() + " MAD");
        }, () -> {
            warn("Erreur", "Commande introuvable.");
            navigationManager.navigateTo(Route.COMMANDES_LIST);
        });
    }

    @SuppressWarnings("unchecked")
    private void setupDetailColumns() {
        var cols = lignesTable.getColumns();
        cols.get(0).setCellValueFactory(new PropertyValueFactory<>("nomProduitSnapshot"));
        cols.get(1).setCellValueFactory(new PropertyValueFactory<>("quantite"));
        cols.get(2).setCellValueFactory(new PropertyValueFactory<>("prixUnitaire"));
        ((TableColumn<LigneCommandeJpaEntity, BigDecimal>) cols.get(3)).setCellValueFactory(cd -> {
            BigDecimal st = cd.getValue().getSousTotal();
            return new SimpleObjectProperty<>(st != null ? st : BigDecimal.ZERO);
        });
    }

    @SuppressWarnings("unchecked")
    private void setupFormColumns() {
        colProduit.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getNomProduitSnapshot()));

        colQuantite.setCellValueFactory(cd -> new SimpleObjectProperty<>(cd.getValue().getQuantite()));
        colQuantite.setCellFactory(col -> new TableCell<>() {
            private final Spinner<Integer> spinner = new Spinner<>(1, 9999, 1);
            { spinner.setEditable(true); spinner.setPrefWidth(90); }
            @Override protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); return; }
                spinner.getValueFactory().setValue(item);
                spinner.valueProperty().addListener((obs, o, n) -> {
                    int idx = getIndex();
                    if (idx >= 0 && idx < lignes.size()) {
                        LigneCommandeJpaEntity l = lignes.get(idx);
                        l.setQuantite(n);
                        BigDecimal st = l.getPrixUnitaire()
                                .multiply(BigDecimal.valueOf(n))
                                .multiply(BigDecimal.ONE.subtract(getRemiseLigne(idx)));
                        l.setSousTotal(st.setScale(2, RoundingMode.HALF_UP));
                        lignesTable.refresh();
                        updateTotals();
                    }
                });
                setGraphic(spinner);
            }
            private BigDecimal getRemiseLigne(int idx) {
                return idx >= 0 && idx < lignes.size() ? lignes.get(idx).getRemiseLigne() : BigDecimal.ZERO;
            }
        });

        colPrixUnit.setCellValueFactory(cd -> new SimpleObjectProperty<>(cd.getValue().getPrixUnitaire()));
        colPrixUnit.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : String.format("%.2f", item));
            }
        });

        colRemiseLigne.setCellValueFactory(cd -> {
            BigDecimal r = cd.getValue().getRemiseLigne();
            return new SimpleObjectProperty<>(r != null ? r.multiply(BigDecimal.valueOf(100)) : BigDecimal.ZERO);
        });

        colSousTotal.setCellValueFactory(cd -> new SimpleObjectProperty<>(cd.getValue().getSousTotal()));
        colSousTotal.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(String.format("%.2f", item));
                setStyle("-fx-font-weight: bold; -fx-text-fill: -fx-primary;");
            }
        });

        colDelete.setCellFactory(col -> new TableCell<>() {
            private final Button del = new Button("🗑");
            { del.getStyleClass().addAll("btn-danger", "btn-sm"); }
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                del.setOnAction(e -> {
                    int idx = getIndex();
                    if (idx >= 0 && idx < lignes.size()) { lignes.remove(idx); updateTotals(); }
                });
                setGraphic(del);
            }
        });
    }

    private void setupTotalsListeners() {
        lignes.addListener((javafx.collections.ListChangeListener<LigneCommandeJpaEntity>) c -> updateTotals());
        addFieldListener(remiseField);
        addFieldListener(fraisLivraisonField);
        addFieldListener(tvaField);
    }

    private void addFieldListener(TextField f) {
        if (f != null) f.textProperty().addListener((obs, o, n) -> updateTotals());
    }

    private void updateTotals() {
        BigDecimal st = lignes.stream()
                .map(LigneCommandeJpaEntity::getSousTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal remise = safeDecimal(remiseField != null ? remiseField.getText() : "0");
        BigDecimal frais  = safeDecimal(fraisLivraisonField != null ? fraisLivraisonField.getText() : "0");
        BigDecimal tvaPct = safeDecimal(tvaField != null ? tvaField.getText() : "0");
        BigDecimal baseHt = st.subtract(remise).add(frais);
        BigDecimal tva    = baseHt.multiply(tvaPct).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal total  = baseHt.add(tva);

        setText(sousTotalLabel,  fmt2(st));
        setText(remiseLabel,     fmt2(remise));
        setText(fraisLabel,      fmt2(frais));
        setText(tvaLabel,        fmt2(tva));
        setText(totalLabel,      fmt2(total) + " MAD");
    }

    private void setText(Label l, String v) { if (l != null) l.setText(v); }

    private void updateClientInfo(ClientJpaEntity c) {
        if (clientInfoBox == null) return;
        if (c == null) { clientInfoBox.setVisible(false); clientInfoBox.setManaged(false); return; }
        clientInfoBox.setVisible(true); clientInfoBox.setManaged(true);
        if (clientPhoneLabel != null) clientPhoneLabel.setText("📞 " + (c.getTelephone() != null ? c.getTelephone() : "—"));
        if (clientEmailLabel != null) clientEmailLabel.setText("✉ " + (c.getEmail() != null ? c.getEmail() : "—"));
    }

    @FXML
    public void handleAjouterProduit() {
        List<ProduitJpaEntity> produits = produitRepository.findAll();
        if (produits.isEmpty()) { warn("Aucun produit", "Créez d'abord des produits dans le catalogue."); return; }

        Dialog<LigneCommandeJpaEntity> dlg = new Dialog<>();
        dlg.setTitle("Ajouter un produit");
        dlg.setHeaderText("Sélectionnez un produit à ajouter à la commande");

        ComboBox<ProduitJpaEntity> prodCombo = new ComboBox<>(FXCollections.observableArrayList(produits));
        prodCombo.setConverter(new StringConverter<>() {
            @Override public String toString(ProduitJpaEntity p) {
                return p == null ? "" : "[" + p.getReference() + "] " + p.getNomFr()
                        + " — " + fmt2(p.getPrixVente()) + " MAD (Stock: " + p.getStockActuel() + ")";
            }
            @Override public ProduitJpaEntity fromString(String s) { return null; }
        });
        prodCombo.getSelectionModel().selectFirst();
        prodCombo.setPrefWidth(380);

        Spinner<Integer> qteSpinner = new Spinner<>(1, 9999, 1);
        qteSpinner.setEditable(true);
        TextField discountField = new TextField("0");
        discountField.setPromptText("Remise % (ex: 10)");

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(15));
        grid.add(new Label("Produit :"), 0, 0);  grid.add(prodCombo, 1, 0);
        grid.add(new Label("Quantité :"), 0, 1); grid.add(qteSpinner, 1, 1);
        grid.add(new Label("Remise % :"), 0, 2); grid.add(discountField, 1, 2);

        dlg.getDialogPane().setContent(grid);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dlg.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            ProduitJpaEntity p = prodCombo.getValue();
            if (p == null) return null;
            int qte = qteSpinner.getValue();
            BigDecimal discPct = safeDecimal(discountField.getText())
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            BigDecimal unitPrice = p.getPrixVente();
            BigDecimal st = unitPrice.multiply(BigDecimal.valueOf(qte))
                    .multiply(BigDecimal.ONE.subtract(discPct))
                    .setScale(2, RoundingMode.HALF_UP);
            return LigneCommandeJpaEntity.builder()
                    .produitId(p.getId())
                    .nomProduitSnapshot(p.getNomFr())
                    .quantite(qte)
                    .prixUnitaire(unitPrice)
                    .remiseLigne(discPct)
                    .sousTotal(st)
                    .build();
        });

        dlg.showAndWait().ifPresent(ligne -> {
            // Check if product already in order → update quantity instead
            Optional<LigneCommandeJpaEntity> existing = lignes.stream()
                    .filter(l -> l.getProduitId() != null
                            && l.getProduitId().equals(ligne.getProduitId()))
                    .findFirst();
            if (existing.isPresent()) {
                existing.get().setQuantite(existing.get().getQuantite() + ligne.getQuantite());
                BigDecimal newSt = existing.get().getPrixUnitaire()
                        .multiply(BigDecimal.valueOf(existing.get().getQuantite()));
                existing.get().setSousTotal(newSt.setScale(2, RoundingMode.HALF_UP));
                lignesTable.refresh();
            } else {
                lignes.add(ligne);
            }
            updateTotals();
        });
    }

    @FXML
    public void handleSupprimerLigne() {
        LigneCommandeJpaEntity sel = lignesTable.getSelectionModel().getSelectedItem();
        if (sel == null) { warn("Sélection", "Sélectionnez une ligne à supprimer."); return; }
        lignes.remove(sel);
        updateTotals();
    }

    private boolean validateCommandeForm() {
        if (clientCombo.getValue() == null)
            return err("Client requis", "Sélectionnez un client.");
        if (datePicker.getValue() == null)
            return err("Date requise", "Choisissez une date de commande.");
        if (datePicker.getValue().isAfter(LocalDate.now().plusMonths(6)))
            return err("Date invalide", "La date ne peut pas dépasser 6 mois dans le futur.");
        if (lignes.isEmpty())
            return err("Lignes requises", "Ajoutez au moins un produit.");
        for (var l : lignes) {
            if (l.getQuantite() <= 0)
                return err("Quantité invalide", "Toutes les quantités doivent être > 0.");
            if (l.getPrixUnitaire().compareTo(BigDecimal.ZERO) <= 0)
                return err("Prix invalide", "Le prix unitaire doit être positif.");
        }
        return true;
    }

    private boolean err(String title, String msg) {
        info(title, msg);
        return false;
    }

    @FXML
    public void handleSaveForm() {
        if (clientCombo.getValue() == null) { warn("Client requis", "Veuillez sélectionner un client."); return; }
        if (lignes.isEmpty())               { warn("Lignes requises", "Ajoutez au moins un produit."); return; }
        if (datePicker.getValue() == null)  { warn("Date requise", "Sélectionnez une date."); return; }

        try {
            String nextNum = commandeRepository.findMaxNumero()
                    .map(n -> {
                        try {
                            int num = Integer.parseInt(n.replace("CMD-", ""));
                            return String.format("CMD-%05d", num + 1);
                        } catch (NumberFormatException e) { return "CMD-00001"; }
                    }).orElse("CMD-00001");

            BigDecimal remise = safeDecimal(remiseField != null ? remiseField.getText() : "0");
            BigDecimal frais  = safeDecimal(fraisLivraisonField != null ? fraisLivraisonField.getText() : "0");

            CommandeJpaEntity cmd = CommandeJpaEntity.builder()
                    .numero(nextNum)
                    .clientId(clientCombo.getValue().getId())
                    .statut(StatutCommande.EN_ATTENTE)
                    .dateCommande(datePicker.getValue().atStartOfDay())
                    .remise(remise)
                    .fraisLivraison(frais)
                    .modePaiement(modePaiementCombo.getValue())
                    .statutPaiement("EN_ATTENTE")
                    .notes(notesArea != null ? notesArea.getText() : null)
                    .lignes(new ArrayList<>(lignes))
                    .build();

            commandeRepository.save(cmd);
            info("Commande créée ✅", "Commande " + nextNum + " créée avec succès !");
            navigationManager.invalidateCache(Route.COMMANDES_LIST);
            navigationManager.navigateTo(Route.COMMANDES_LIST);

        } catch (Exception e) {
            error("Erreur", "Impossible de créer la commande : " + e.getMessage());
        }
    }

    @FXML public void handleCloseForm() {
        navigationManager.invalidateCache(Route.COMMANDES_LIST);
        navigationManager.navigateTo(Route.COMMANDES_LIST);
    }


    @FXML
    public void handleConfirmCommande() {
        if (displayedCommandeId == null) return;
        commandeRepository.findById(displayedCommandeId).ifPresent(c -> {
            if (c.getStatut() != StatutCommande.EN_ATTENTE) {
                warn("Statut invalide", "Seules les commandes en attente peuvent être confirmées.");
                return;
            }
            c.setStatut(StatutCommande.CONFIRMEE);
            commandeRepository.save(c);
            initDetailScreen();
            info("Confirmée", "Commande " + c.getNumero() + " confirmée.");
        });
    }

    @FXML
    public void handleMarquerPreparee() {
        if (displayedCommandeId == null) return;
        commandeRepository.findById(displayedCommandeId).ifPresent(c -> {
            if (c.getStatut() != StatutCommande.CONFIRMEE) {
                warn("Statut", "La commande doit être CONFIRMÉE.");
                return;
            }
            c.setStatut(StatutCommande.EN_PREPARATION);
            commandeRepository.save(c);
            initDetailScreen();
            info("Préparation", "Commande en préparation.");
        });
    }

    @FXML
    public void handleMarquerPrete() {
        if (displayedCommandeId == null) return;
        commandeRepository.findById(displayedCommandeId).ifPresent(c -> {
            if (c.getStatut() != StatutCommande.EN_PREPARATION) {
                warn("Statut", "La commande doit être EN PRÉPARATION.");
                return;
            }
            c.setStatut(StatutCommande.PRETE);
            commandeRepository.save(c);
            initDetailScreen();
            info("Prête", "Commande prête.");
        });
    }

    @FXML
    public void handleMarquerLivree() {
        if (displayedCommandeId == null) return;
        commandeRepository.findById(displayedCommandeId).ifPresent(c -> {
            if (c.getStatut() != StatutCommande.PRETE) {
                warn("Statut", "La commande doit être PRÊTE.");
                return;
            }
            c.setStatut(StatutCommande.LIVREE);
            c.setDateLivraison(LocalDateTime.now());
            commandeRepository.save(c);
            initDetailScreen();
            info("Livrée", "Commande livrée.");
        });
    }

    @FXML
    public void handleAnnulerCommande() {
        if (displayedCommandeId == null) return;
        commandeRepository.findById(displayedCommandeId).ifPresent(c -> {
            if (c.getStatut() == StatutCommande.LIVREE || c.getStatut() == StatutCommande.ANNULEE) {
                warn("Impossible", "Cette commande ne peut plus être annulée.");
                return;
            }
            TextInputDialog dlg = new TextInputDialog();
            dlg.setTitle("Annulation");
            dlg.setHeaderText("Motif d'annulation pour " + c.getNumero());
            dlg.setContentText("Motif :");
            dlg.showAndWait().ifPresent(reason -> {
                if (reason.isBlank()) { warn("Motif requis", "Le motif ne peut pas être vide."); return; }
                c.setStatut(StatutCommande.ANNULEE);
                c.setMotifAnnulation(reason);
                commandeRepository.save(c);
                initDetailScreen();
                info("Annulée", "Commande " + c.getNumero() + " annulée.");
            });
        });
    }

    @FXML
    public void handleExportPdf() {
        if (displayedCommandeId == null) return;
        commandeRepository.findById(displayedCommandeId).ifPresent(this::doInvoice);
    }


    private BigDecimal computeTotal(CommandeJpaEntity c) {
        BigDecimal st = c.getLignes().stream()
                .map(l -> l.getSousTotal() != null ? l.getSousTotal()
                        : l.getPrixUnitaire().multiply(BigDecimal.valueOf(l.getQuantite())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (c.getRemise() != null)         st = st.subtract(c.getRemise());
        if (c.getFraisLivraison() != null) st = st.add(c.getFraisLivraison());
        return st.setScale(2, RoundingMode.HALF_UP);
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

    private BigDecimal safeDecimal(String s) {
        if (s == null || s.isBlank()) return BigDecimal.ZERO;
        try { return new BigDecimal(s.trim()); }
        catch (NumberFormatException e) { return BigDecimal.ZERO; }
    }

    private String fmt(BigDecimal v) { return v != null ? String.format("%.2f", v) : "0.00"; }
    private String fmt2(BigDecimal v) { return String.format("%.2f", v != null ? v : BigDecimal.ZERO); }

    private void info(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
    private void warn(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
    private void error(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
}
