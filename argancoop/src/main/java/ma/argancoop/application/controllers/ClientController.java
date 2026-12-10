package ma.argancoop.application.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.application.Platform;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import lombok.RequiredArgsConstructor;
import ma.argancoop.application.navigation.NavigationManager;
import ma.argancoop.application.navigation.Route;
import ma.argancoop.modules.clients.data.entities.ClientJpaEntity;
import ma.argancoop.modules.clients.data.repositories.ClientJpaRepository;
import ma.argancoop.modules.commandes.data.repositories.CommandeJpaRepository;
import ma.argancoop.core.async.BackgroundExecutor;
import ma.argancoop.core.async.FxTask;
import ma.argancoop.core.pdf.PdfTemplateEngine;
import ma.argancoop.core.utils.DebounceUtils;
import ma.argancoop.core.utils.PaginationHelper;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@Scope("prototype")
@RequiredArgsConstructor
public class ClientController {

    private final NavigationManager navigationManager;
    private final ClientJpaRepository clientRepository;
    private final CommandeJpaRepository commandeRepository;
    private final BackgroundExecutor executor;
    private final PdfTemplateEngine pdfTemplateEngine;
    private final DebounceUtils debounce = new DebounceUtils();

    @FXML private TableView<ClientJpaEntity> clientTable;
    @FXML private TextField searchField;
    @FXML private Label statusLabel;
    @FXML private Button prevPageBtn;
    @FXML private Button nextPageBtn;
    @FXML private Label pageLabel;

    private PaginationHelper<ClientJpaEntity> pagination;
    @FXML private ComboBox<String> typeClientFilter;

    @FXML private Text formTitle;
    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private TextField telephoneField;
    @FXML private TextField emailField;
    @FXML private TextArea adresseField;
    @FXML private TextField villeField;
    @FXML private TextField codePostalField;
    @FXML private TextField plafondCreditField;
    @FXML private TextArea notesField;

    private ObservableList<ClientJpaEntity> masterData;
    private FilteredList<ClientJpaEntity> filteredData;

    @FXML
    public void initialize() {
        if (clientTable != null) {
            setupColumns();
            if (typeClientFilter != null) {
                typeClientFilter.setItems(FXCollections.observableArrayList("Tous", "Particulier", "Entreprise", "Grossiste"));
                typeClientFilter.getSelectionModel().selectFirst();
                typeClientFilter.getSelectionModel().selectedItemProperty().addListener((obs, o, v) -> applyFilters());
            }
            loadData();
            setupSearchFilter();
        } else {
            setupFormScreen();
        }
    }

    @SuppressWarnings("unchecked")
    private void setupColumns() {
        var cols = clientTable.getColumns();
        ((TableColumn<ClientJpaEntity, String>) cols.get(0)).setCellValueFactory(new PropertyValueFactory<>("nom"));
        ((TableColumn<ClientJpaEntity, String>) cols.get(1)).setCellValueFactory(new PropertyValueFactory<>("prenom"));
        ((TableColumn<ClientJpaEntity, String>) cols.get(2)).setCellValueFactory(new PropertyValueFactory<>("telephone"));
        ((TableColumn<ClientJpaEntity, String>) cols.get(3)).setCellValueFactory(new PropertyValueFactory<>("email"));
        ((TableColumn<ClientJpaEntity, String>) cols.get(4)).setCellValueFactory(new PropertyValueFactory<>("ville"));

        TableColumn<ClientJpaEntity, BigDecimal> achatsCol = (TableColumn<ClientJpaEntity, BigDecimal>) cols.get(5);
        achatsCol.setCellValueFactory(new PropertyValueFactory<>("totalAchats"));
        achatsCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%.2f MAD", v));
            }
        });

        TableColumn<ClientJpaEntity, Integer> nbCmdCol = (TableColumn<ClientJpaEntity, Integer>) cols.get(6);
        nbCmdCol.setCellValueFactory(new PropertyValueFactory<>("nombreCommandes"));
        nbCmdCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Integer v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? "0" : String.valueOf(v));
            }
        });

        TableColumn<ClientJpaEntity, String> dernCol = (TableColumn<ClientJpaEntity, String>) cols.get(7);
        dernCol.setCellValueFactory(cd -> {
            if (cd.getValue().getDernierAchat() != null)
                return new javafx.beans.property.SimpleStringProperty(cd.getValue().getDernierAchat().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            return new javafx.beans.property.SimpleStringProperty("—");
        });

        // Actions column
        TableColumn<ClientJpaEntity, Void> actionsCol = (TableColumn<ClientJpaEntity, Void>) cols.get(8);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn    = new Button("✏");
            private final Button histBtn    = new Button("📋");
            private final Button orderBtn   = new Button("🛒");
            private final Button deleteBtn  = new Button("🗑");
            {
                editBtn.getStyleClass().addAll("btn-secondary", "btn-sm");
                histBtn.getStyleClass().addAll("btn-outline", "btn-sm");
                orderBtn.getStyleClass().addAll("btn-primary", "btn-sm");
                deleteBtn.getStyleClass().addAll("btn-danger", "btn-sm");
                Tooltip.install(editBtn,   new Tooltip("Modifier"));
                Tooltip.install(histBtn,   new Tooltip("Historique"));
                Tooltip.install(orderBtn,  new Tooltip("Nouvelle commande"));
                Tooltip.install(deleteBtn, new Tooltip("Supprimer"));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                ClientJpaEntity c = getTableView().getItems().get(getIndex());
                editBtn.setOnAction(e -> doEdit(c));
                histBtn.setOnAction(e -> doHistory(c));
                orderBtn.setOnAction(e -> doNewOrder(c));
                deleteBtn.setOnAction(e -> doDelete(c));
                setGraphic(new HBox(4, editBtn, histBtn, orderBtn, deleteBtn));
            }
        });

        clientTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private void setupSearchFilter() {
        searchField.textProperty().addListener((obs, o, q) -> debounce.debounce(300, this::applyFilters));
    }

    private void applyFilters() {
        if (filteredData == null) return;
        String q = searchField.getText();
        String type = typeClientFilter != null ? typeClientFilter.getSelectionModel().getSelectedItem() : null;
        if (q == null || q.isBlank()) { filteredData.setPredicate(null); }
        else {
            String lq = q.toLowerCase();
            filteredData.setPredicate(c ->
                    c.getNom().toLowerCase().contains(lq)
                    || (c.getPrenom() != null && c.getPrenom().toLowerCase().contains(lq))
                    || (c.getTelephone() != null && c.getTelephone().contains(q))
                    || (c.getEmail() != null && c.getEmail().toLowerCase().contains(lq))
                    || (c.getVille() != null && c.getVille().toLowerCase().contains(lq)));
        }
        if (type != null && !"Tous".equals(type)) {
            java.util.function.Predicate<ClientJpaEntity> cur = (java.util.function.Predicate<ClientJpaEntity>) filteredData.getPredicate();
            filteredData.setPredicate(cur.and(c -> type.equals(c.getTypeClient())));
        }
        if (pagination != null) pagination.navigate(0);
        updateStatusBar();
    }

    private void loadData() {
        clientTable.setPlaceholder(new ProgressIndicator());
        executor.submit(new FxTask<>(
            () -> clientRepository.findAll(),
            result -> {
                masterData = FXCollections.observableArrayList(result);
                filteredData = new FilteredList<>(masterData);
                pagination = new PaginationHelper<>(filteredData, 50);
                clientTable.setItems(pagination.getPageView());
                clientTable.setPlaceholder(new Label("Aucune donnée"));
                updateStatusBar();
            },
            error -> {
                clientTable.setPlaceholder(new Label("Erreur : " + error.getMessage()));
            }
        ));
    }

    private void updateStatusBar() {
        if (pagination != null) {
            if (statusLabel != null) statusLabel.setText(pagination.getSummaryText());
            if (pageLabel != null) pageLabel.setText(pagination.getPageText());
            if (prevPageBtn != null) prevPageBtn.setDisable(pagination.isFirstPage());
            if (nextPageBtn != null) nextPageBtn.setDisable(pagination.isLastPage());
        } else {
            int count = filteredData != null ? filteredData.size() : 0;
            if (statusLabel != null) statusLabel.setText(count + " client(s)");
        }
    }

    @FXML private void handlePrevPage() {
        if (pagination != null) { pagination.previous(); updateStatusBar(); }
    }

    @FXML private void handleNextPage() {
        if (pagination != null) { pagination.next(); updateStatusBar(); }
    }

    @FXML public void handleAdd()            { navInvalidateAndGo(Route.CLIENTS_FORM); }
    @FXML public void handleEditSelected()   {
        ClientJpaEntity sel = clientTable.getSelectionModel().getSelectedItem();
        if (sel == null) { warn("Sélection", "Sélectionnez un client."); return; }
        doEdit(sel);
    }
    @FXML public void handleDeleteSelected() {
        ClientJpaEntity sel = clientTable.getSelectionModel().getSelectedItem();
        if (sel == null) { warn("Sélection", "Sélectionnez un client."); return; }
        doDelete(sel);
    }
    @FXML public void handleViewHistory()    {
        ClientJpaEntity sel = clientTable.getSelectionModel().getSelectedItem();
        if (sel == null) { warn("Sélection", "Sélectionnez un client."); return; }
        doHistory(sel);
    }
    @FXML public void handleNewOrderForClient() {
        ClientJpaEntity sel = clientTable.getSelectionModel().getSelectedItem();
        if (sel == null) { warn("Sélection", "Sélectionnez un client."); return; }
        doNewOrder(sel);
    }
    @FXML public void handleExportPdf() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Exporter en PDF");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));
        fc.setInitialFileName("clients.pdf");
        File file = fc.showSaveDialog(clientTable.getScene().getWindow());
        if (file != null) {
            Platform.runLater(() -> {
                try (OutputStream out = new FileOutputStream(file)) {
                    List<ClientJpaEntity> items = clientTable.getItems();
                    List<String[]> rows = items.stream().map(c -> new String[]{
                        c.getNom() != null ? c.getNom() : "",
                        c.getPrenom() != null ? c.getPrenom() : "",
                        c.getEmail() != null ? c.getEmail() : "",
                        c.getTelephone() != null ? c.getTelephone() : "",
                        c.getAdresse() != null ? c.getAdresse() : ""
                    }).collect(Collectors.toList());
                    pdfTemplateEngine.generateReport("Liste des clients", null,
                        new String[]{"Nom","Prénom","Email","Téléphone","Adresse"}, rows, out);
                    info("Export PDF", "Export terminé : " + file.getName());
                } catch (Exception e) {
                    warn("Erreur d'export", e.getMessage());
                }
            });
        }
    }
    @FXML public void handleExportExcel() { info("Excel", "Export Excel des clients (intégrer Apache POI)"); }
    @FXML public void handleRefresh()     { loadData(); }
    @FXML public void handleBack()        { navigationManager.navigateTo(Route.DASHBOARD); }

    @FXML public void handleSendReminder() {
        ClientJpaEntity sel = clientTable.getSelectionModel().getSelectedItem();
        if (sel == null) { warn("Sélection", "Sélectionnez un client."); return; }
        info("Relance", "Envoi d'un email de relance à " + sel.getEmail() + "\n(Intégrer JavaMail / Spring Mail)");
    }

    @FXML public void handleManageCredit() {
        ClientJpaEntity sel = clientTable.getSelectionModel().getSelectedItem();
        if (sel == null) { warn("Sélection", "Sélectionnez un client."); return; }
        info("Gestion Crédit", "Gestion du crédit pour " + sel.getNom() + " " + (sel.getPrenom() != null ? sel.getPrenom() : "")
            + "\nSolde actuel : " + (sel.getSolde() != null ? String.format("%.2f MAD", sel.getSolde()) : "0,00 MAD"));
    }
    @FXML public void handleCloseForm()   { navInvalidateAndGo(Route.CLIENTS_LIST); }

    @FXML
    public void handleSaveForm() {
        if (nomField.getText().isBlank()) { error("Validation", "Le nom est obligatoire."); return; }
        try {
            ClientJpaEntity c = ClientJpaEntity.builder()
                .nom(nomField.getText().trim())
                .prenom(prenomField.getText().trim())
                .typeClient(typeCombo.getValue())
                .telephone(telephoneField.getText().trim())
                .email(emailField.getText().trim())
                .adresse(adresseField.getText().trim())
                .ville(villeField.getText().trim())
                .notes(notesField.getText().trim())
                .actif(true)
                .totalAchats(BigDecimal.ZERO)
                .nombreCommandes(0)
                .build();
            clientRepository.save(c);
            navInvalidateAndGo(Route.CLIENTS_LIST);
        } catch (Exception e) {
            error("Erreur", "Impossible d'enregistrer : " + e.getMessage());
        }
    }

    private void navInvalidateAndGo(Route r) {
        navigationManager.invalidateCache(r);
        navigationManager.navigateTo(r);
    }

    private void setupFormScreen() {
        typeCombo.setItems(FXCollections.observableArrayList("PARTICULIER", "ENTREPRISE", "COOPERATIVE"));
        typeCombo.getSelectionModel().selectFirst();
    }

    private void error(String t, String m) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait();
    }

    private void doAdd() {
        ClientJpaEntity e = showClientForm(null);
        if (e != null) { clientRepository.save(e); loadData(); info("Succès", "Client ajouté ✅"); }
    }

    private void doEdit(ClientJpaEntity existing) {
        ClientJpaEntity updated = showClientForm(existing);
        if (updated != null) {
            updated.setId(existing.getId());
            updated.setCreatedAt(existing.getCreatedAt());
            updated.setTotalAchats(existing.getTotalAchats());
            updated.setNombreCommandes(existing.getNombreCommandes());
            clientRepository.save(updated);
            loadData();
            info("Succès", "Client modifié ✅");
        }
    }

    private void doDelete(ClientJpaEntity c) {
        Alert dlg = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer « " + c.getNom() + " " + (c.getPrenom() != null ? c.getPrenom() : "") + " » ?",
                ButtonType.YES, ButtonType.CANCEL);
        dlg.setTitle("Confirmation"); dlg.setHeaderText(null);
        dlg.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) { clientRepository.delete(c); loadData(); }
        });
    }

    private void doHistory(ClientJpaEntity c) {
        var orders = commandeRepository.findByClientId(c.getId());
        StringBuilder sb = new StringBuilder();
        sb.append("Client : ").append(c.getNom()).append(" ").append(c.getPrenom() != null ? c.getPrenom() : "").append("\n");
        sb.append("Total commandes : ").append(orders.size()).append("\n");
        sb.append("Total achats : ").append(c.getTotalAchats() != null ? String.format("%.2f MAD", c.getTotalAchats()) : "0.00 MAD").append("\n\n");
        sb.append("Dernières commandes :\n");
        orders.stream().limit(5).forEach(o ->
            sb.append("  • ").append(o.getNumero()).append(" — ").append(o.getStatut().name()).append("\n")
        );
        info("Historique — " + c.getNom(), sb.toString());
    }

    private void doNewOrder(ClientJpaEntity c) {
        navigationManager.invalidateCache(Route.NEW_COMMANDE);
        navigationManager.navigateTo(Route.NEW_COMMANDE);
    }

    private ClientJpaEntity showClientForm(ClientJpaEntity existing) {
        boolean isEdit = existing != null;
        Dialog<ClientJpaEntity> dlg = new Dialog<>();
        dlg.setTitle(isEdit ? "Modifier client" : "Nouveau client");

        TextField nomField            = new TextField(isEdit ? existing.getNom() : "");
        TextField prenomField         = new TextField(isEdit ? existing.getPrenom() : "");
        TextField raisonSocialeField  = new TextField(isEdit && existing.getRaisonSociale() != null ? existing.getRaisonSociale() : "");
        ComboBox<String> typeCombo    = new ComboBox<>(FXCollections.observableArrayList("Particulier", "Entreprise"));
        typeCombo.setValue(isEdit && existing.getTypeClient() != null ? existing.getTypeClient() : "Particulier");
        TextField telephoneField      = new TextField(isEdit ? existing.getTelephone() : "");
        TextField emailField          = new TextField(isEdit ? existing.getEmail() : "");
        TextField villeField          = new TextField(isEdit ? existing.getVille() : "");
        TextField paysField           = new TextField(isEdit && existing.getPays() != null ? existing.getPays() : "Maroc");
        TextArea  adresseArea         = new TextArea(isEdit ? existing.getAdresse() : "");
        adresseArea.setPrefRowCount(2);
        TextArea  notesArea           = new TextArea(isEdit ? existing.getNotes() : "");
        notesArea.setPrefRowCount(2);
        CheckBox  actifCheck          = new CheckBox("Actif");
        actifCheck.setSelected(!isEdit || existing.isActif());

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(15));
        int r = 0;
        grid.add(new Label("Nom *"), 0, r);       grid.add(nomField, 1, r++);
        grid.add(new Label("Prénom"), 0, r);      grid.add(prenomField, 1, r++);
        grid.add(new Label("Raison sociale"), 0, r); grid.add(raisonSocialeField, 1, r++);
        grid.add(new Label("Type *"), 0, r);      grid.add(typeCombo, 1, r++);
        grid.add(new Label("Téléphone"), 0, r);   grid.add(telephoneField, 1, r++);
        grid.add(new Label("Email"), 0, r);       grid.add(emailField, 1, r++);
        grid.add(new Label("Ville"), 0, r);       grid.add(villeField, 1, r++);
        grid.add(new Label("Pays"), 0, r);        grid.add(paysField, 1, r++);
        grid.add(new Label("Adresse"), 0, r);     grid.add(adresseArea, 1, r++);
        grid.add(new Label("Notes"), 0, r);       grid.add(notesArea, 1, r++);
        grid.add(actifCheck, 1, r);

        dlg.getDialogPane().setContent(grid);
        dlg.getDialogPane().setMinWidth(480);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dlg.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            if (nomField.getText().isBlank()) { warn("Validation", "Le nom est obligatoire."); return null; }
            return ClientJpaEntity.builder()
                    .nom(nomField.getText().trim())
                    .prenom(prenomField.getText().trim())
                    .raisonSociale(raisonSocialeField.getText().trim())
                    .typeClient(typeCombo.getValue())
                    .telephone(telephoneField.getText().trim())
                    .email(emailField.getText().trim())
                    .adresse(adresseArea.getText().trim())
                    .ville(villeField.getText().trim())
                    .pays(paysField.getText().trim())
                    .notes(notesArea.getText().trim())
                    .actif(actifCheck.isSelected())
                    .totalAchats(BigDecimal.ZERO)
                    .nombreCommandes(0)
                    .build();
        });

        return dlg.showAndWait().orElse(null);
    }

    private void info(String t, String m) { Alert a = new Alert(Alert.AlertType.INFORMATION); a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait(); }
    private void warn(String t, String m) { Alert a = new Alert(Alert.AlertType.WARNING);     a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait(); }
}
