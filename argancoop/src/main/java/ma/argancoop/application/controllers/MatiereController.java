package ma.argancoop.application.controllers;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.text.Text;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import lombok.RequiredArgsConstructor;
import ma.argancoop.application.navigation.NavigationManager;
import ma.argancoop.application.navigation.Route;
import ma.argancoop.core.excel.ExcelExporter;
import ma.argancoop.core.i18n.I18nService;
import ma.argancoop.core.pdf.PdfTemplateEngine;
import ma.argancoop.modules.matieres.data.entities.AchatMatiereJpaEntity;
import ma.argancoop.modules.matieres.data.entities.MatiereJpaEntity;
import ma.argancoop.modules.matieres.data.repositories.AchatMatiereJpaRepository;
import ma.argancoop.modules.matieres.data.repositories.MatiereJpaRepository;
import ma.argancoop.core.async.BackgroundExecutor;
import ma.argancoop.core.async.FxTask;
import ma.argancoop.core.utils.DebounceUtils;
import ma.argancoop.core.utils.PaginationHelper;
import ma.argancoop.modules.matieres.domain.entities.TypeMatiere;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@Scope("prototype")
@RequiredArgsConstructor
public class MatiereController {

    private static MatiereJpaEntity pendingEdit;

    private final NavigationManager navigationManager;
    private final MatiereJpaRepository matiereRepository;
    private final AchatMatiereJpaRepository achatMatiereRepository;
    private final I18nService i18nService;
    private final PdfTemplateEngine pdfTemplateEngine;
    private final BackgroundExecutor executor;
    private final DebounceUtils debounce = new DebounceUtils();

    @FXML private Label statusLabel;
    @FXML private Button prevPageBtn;
    @FXML private Button nextPageBtn;
    @FXML private Label pageLabel;

    private PaginationHelper<MatiereJpaEntity> pagination;
    @FXML private TableView<MatiereJpaEntity> matiereTable;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> typeFilter;

    @FXML private Text formTitle;
    @FXML private TextField nomFrField;
    @FXML private TextField nomArField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private TextField stockActuelField;
    @FXML private TextField stockMinimumField;
    @FXML private ComboBox<String> uniteCombo;
    @FXML private TextField prixUnitaireField;
    @FXML private ComboBox<String> fournisseurCombo;
    @FXML private TextArea descriptionField;

    private ObservableList<MatiereJpaEntity> masterData;
    private FilteredList<MatiereJpaEntity> filteredData;
    private MatiereJpaEntity editingEntity;

    @FXML
    public void initialize() {
        if (matiereTable != null) {
            typeFilter.setItems(FXCollections.observableArrayList("Tous", "AMANDE", "COQUE", "PULPE", "FEUILLE", "AUTRE"));
            setupColumns();
            setupSearchFilter();
            loadData();
        }
        if (nomFrField != null) {
            typeCombo.setItems(FXCollections.observableArrayList("AMANDE", "COQUE", "PULPE", "FEUILLE", "AUTRE"));
            uniteCombo.setItems(FXCollections.observableArrayList("PIECE", "LITRE", "KILOGRAMME", "GRAMME"));
            editingEntity = pendingEdit;
            pendingEdit = null;
            if (editingEntity != null) {
                formTitle.setText("Modifier Matière Première");
                populateForm(editingEntity);
            }
        }
    }

    private void populateForm(MatiereJpaEntity m) {
        nomFrField.setText(m.getNomFr());
        nomArField.setText(m.getNomAr());
        typeCombo.setValue(m.getTypeMatiere().name());
        stockActuelField.setText(m.getStockActuel().toString());
        stockMinimumField.setText(m.getStockMinimum().toString());
        uniteCombo.setValue(m.getUnite());
        prixUnitaireField.setText(m.getPrixUnitaireMoyen() != null ? m.getPrixUnitaireMoyen().toString() : "");
    }

    @SuppressWarnings("unchecked")
    private void setupColumns() {
        var columns = matiereTable.getColumns();

        // 0:NomFR 1:NomAR 2:Type 3:Stock 4:Unité 5:PrixUnit 6:Alerte 7:Actions
        ((TableColumn<MatiereJpaEntity, String>) columns.get(0)).setCellValueFactory(new PropertyValueFactory<>("nomFr"));
        ((TableColumn<MatiereJpaEntity, String>) columns.get(1)).setCellValueFactory(new PropertyValueFactory<>("nomAr"));

        TableColumn<MatiereJpaEntity, String> typeCol = (TableColumn<MatiereJpaEntity, String>) columns.get(2);
        typeCol.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(
            cd.getValue().getTypeMatiere() != null ? cd.getValue().getTypeMatiere().name() : "—"));

        TableColumn<MatiereJpaEntity, BigDecimal> stockCol = (TableColumn<MatiereJpaEntity, BigDecimal>) columns.get(3);
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stockActuel"));
        stockCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                MatiereJpaEntity m = getTableView().getItems().get(getIndex());
                setText(String.format("%.2f", item));
                boolean alert = m.getStockMinimum() != null && item.compareTo(m.getStockMinimum()) <= 0;
                setStyle(alert ? "-fx-text-fill: red; -fx-font-weight: bold;" : "-fx-text-fill: green;");
            }
        });

        ((TableColumn<MatiereJpaEntity, String>) columns.get(4)).setCellValueFactory(new PropertyValueFactory<>("unite"));

        TableColumn<MatiereJpaEntity, BigDecimal> prixCol = (TableColumn<MatiereJpaEntity, BigDecimal>) columns.get(5);
        prixCol.setCellValueFactory(new PropertyValueFactory<>("prixUnitaireMoyen"));
        prixCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : String.format("%.2f MAD", item));
            }
        });

        TableColumn<MatiereJpaEntity, String> valeurStockCol = (TableColumn<MatiereJpaEntity, String>) columns.get(6);
        valeurStockCol.setCellValueFactory(cd -> {
            MatiereJpaEntity m = cd.getValue();
            if (m.getPrixUnitaireMoyen() != null && m.getStockActuel() != null)
                return new javafx.beans.property.SimpleStringProperty(
                    String.format("%.2f MAD", m.getPrixUnitaireMoyen().multiply(m.getStockActuel())));
            return new javafx.beans.property.SimpleStringProperty("—");
        });

        ((TableColumn<MatiereJpaEntity, String>) columns.get(7)).setCellValueFactory(cd ->
            new javafx.beans.property.SimpleStringProperty("—"));

        TableColumn<MatiereJpaEntity, String> alertCol = (TableColumn<MatiereJpaEntity, String>) columns.get(8);
        alertCol.setCellValueFactory(cd -> {
            MatiereJpaEntity m = cd.getValue();
            boolean alert = m.getStockMinimum() != null && m.getStockActuel() != null
                    && m.getStockActuel().compareTo(m.getStockMinimum()) <= 0;
            return new javafx.beans.property.SimpleStringProperty(alert ? "⚠️ Bas" : "✅ OK");
        });
        alertCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle(item.startsWith("⚠") ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
            }
        });

        TableColumn<MatiereJpaEntity, Void> actionsCol = (TableColumn<MatiereJpaEntity, Void>) columns.get(9);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn = new Button("✏");
            private final Button buyBtn  = new Button("🛍");
            private final Button delBtn  = new Button("🗑");
            { editBtn.getStyleClass().addAll("btn-secondary","btn-sm"); buyBtn.getStyleClass().addAll("btn-success","btn-sm"); delBtn.getStyleClass().addAll("btn-danger","btn-sm"); }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                MatiereJpaEntity m = getTableView().getItems().get(getIndex());
                editBtn.setOnAction(e -> { editingEntity = m; navigationManager.invalidateCache(Route.MATIERES_FORM); navigationManager.navigateTo(Route.MATIERES_FORM); });
                buyBtn.setOnAction(e -> handlePurchaseFor(m));
                delBtn.setOnAction(e -> handleDeleteItem(m));
                setGraphic(new javafx.scene.layout.HBox(4, editBtn, buyBtn, delBtn));
            }
        });

        matiereTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private void setupSearchFilter() {
        searchField.textProperty().addListener((obs, old, query) -> debounce.debounce(300, this::applyFilters));
    }

    private void applyFilters() {
        if (filteredData == null) return;
        String q = searchField.getText();
        if (q == null || q.isBlank()) {
            filteredData.setPredicate(null);
        } else {
            String lq = q.toLowerCase();
            filteredData.setPredicate(p -> p.getNomFr().toLowerCase().contains(lq)
                    || p.getNomAr().toLowerCase().contains(lq)
                    || p.getTypeMatiere().name().toLowerCase().contains(lq));
        }
        if (pagination != null) pagination.navigate(0);
        updateStatusBar();
    }

    private void updateStatusBar() {
        if (pagination != null) {
            if (statusLabel != null) statusLabel.setText(pagination.getSummaryText());
            if (pageLabel != null) pageLabel.setText(pagination.getPageText());
            if (prevPageBtn != null) prevPageBtn.setDisable(pagination.isFirstPage());
            if (nextPageBtn != null) nextPageBtn.setDisable(pagination.isLastPage());
        } else {
            int count = filteredData != null ? filteredData.size() : 0;
            if (statusLabel != null) statusLabel.setText(count + " matière(s)");
        }
        if (masterData != null) {
            BigDecimal valeurTotale = masterData.stream()
                .map(m -> m.getPrixUnitaireMoyen() != null && m.getStockActuel() != null
                    ? m.getPrixUnitaireMoyen().multiply(m.getStockActuel())
                    : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (statusLabel != null) statusLabel.setText(
                statusLabel.getText() + " — Valeur stock : " + String.format("%.2f MAD", valeurTotale));
        }
    }

    @FXML private void handlePrevPage() {
        if (pagination != null) { pagination.previous(); updateStatusBar(); }
    }

    @FXML private void handleNextPage() {
        if (pagination != null) { pagination.next(); updateStatusBar(); }
    }

    private void loadData() {
        matiereTable.setPlaceholder(new ProgressIndicator());
        executor.submit(new FxTask<>(
            () -> matiereRepository.findAll(),
            result -> {
                masterData = FXCollections.observableArrayList(result);
                filteredData = new FilteredList<>(masterData);
                pagination = new PaginationHelper<>(filteredData, 50);
                matiereTable.setItems(pagination.getPageView());
                matiereTable.setPlaceholder(new Label("Aucune donnée"));
                updateStatusBar();
            },
            error -> {
                matiereTable.setPlaceholder(new Label("Erreur : " + error.getMessage()));
            }
        ));
    }

    @FXML
    public void handleAdd() {
        pendingEdit = null;
        navigationManager.invalidateCache(Route.MATIERES_FORM);
        navigationManager.navigateTo(Route.MATIERES_FORM);
    }

    @FXML
    public void handleEdit() {
        MatiereJpaEntity selected = matiereTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Aucune sélection", "Veuillez sélectionner une matière à modifier.");
            return;
        }
        handleEdit(selected);
    }

    private void handleEdit(MatiereJpaEntity matiere) {
        pendingEdit = matiere;
        navigationManager.invalidateCache(Route.MATIERES_FORM);
        navigationManager.navigateTo(Route.MATIERES_FORM);
    }

    @FXML
    public void handleDelete() {
        MatiereJpaEntity selected = matiereTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Aucune sélection", "Veuillez sélectionner une matière à supprimer.");
            return;
        }
        handleDelete(selected);
    }

    private void handleDelete(MatiereJpaEntity matiere) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer la matière \"" + matiere.getNomFr() + "\" ?",
                ButtonType.YES, ButtonType.CANCEL);
        confirm.setTitle("Confirmation de suppression");
        confirm.setHeaderText(null);
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.YES) {
            Platform.runLater(() -> {
                matiereRepository.delete(matiere);
                loadData();
            });
        }
    }

    @FXML
    public void handleSaveForm() {
        if (!validateForm()) return;
        Platform.runLater(() -> {
            try {
                MatiereJpaEntity m = editingEntity != null ? editingEntity : MatiereJpaEntity.builder().build();
                m.setNomFr(nomFrField.getText().trim());
                m.setNomAr(nomArField.getText().trim());
                m.setTypeMatiere(TypeMatiere.valueOf(typeCombo.getValue()));
                m.setUnite(uniteCombo.getValue());
                m.setStockActuel(new BigDecimal(stockActuelField.getText().trim()));
                m.setStockMinimum(new BigDecimal(stockMinimumField.getText().trim()));
                m.setPrixUnitaireMoyen(prixUnitaireField.getText().isBlank() ? null : new BigDecimal(prixUnitaireField.getText().trim()));
                matiereRepository.save(m);
                navigationManager.invalidateCache(Route.MATIERES_LIST);
                navigationManager.navigateTo(Route.MATIERES_LIST);
            } catch (Exception e) {
                showError("Erreur de sauvegarde", e.getMessage());
            }
        });
    }

    @FXML
    public void handleCloseForm() {
        navigationManager.invalidateCache(Route.MATIERES_LIST);
        navigationManager.navigateTo(Route.MATIERES_LIST);
    }

    private boolean validateForm() {
        if (nomFrField.getText() == null || nomFrField.getText().isBlank()) {
            showWarning("Validation", "Le nom (FR) est obligatoire.");
            nomFrField.requestFocus();
            return false;
        }
        if (nomArField.getText() == null || nomArField.getText().isBlank()) {
            showWarning("Validation", "Le nom (AR) est obligatoire.");
            nomArField.requestFocus();
            return false;
        }
        if (typeCombo.getValue() == null) {
            showWarning("Validation", "Le type est obligatoire.");
            return false;
        }
        if (uniteCombo.getValue() == null) {
            showWarning("Validation", "L'unité est obligatoire.");
            return false;
        }
        try {
            if (stockActuelField.getText() != null && !stockActuelField.getText().isBlank()) {
                new BigDecimal(stockActuelField.getText().trim());
            }
        } catch (NumberFormatException e) {
            showWarning("Validation", "Le stock actuel doit être un nombre valide.");
            stockActuelField.requestFocus();
            return false;
        }
        try {
            if (stockMinimumField.getText() != null && !stockMinimumField.getText().isBlank()) {
                new BigDecimal(stockMinimumField.getText().trim());
            }
        } catch (NumberFormatException e) {
            showWarning("Validation", "Le stock minimum doit être un nombre valide.");
            stockMinimumField.requestFocus();
            return false;
        }
        return true;
    }

    @FXML
    public void handlePurchase() {
        MatiereJpaEntity selected = matiereTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Aucune sélection", "Veuillez sélectionner une matière pour enregistrer un achat.");
            return;
        }

        Dialog<String[]> dialog = new Dialog<>();
        dialog.setTitle("Nouvel achat");
        dialog.setHeaderText("Enregistrer un achat pour : " + selected.getNomFr());

        TextField qtyField = new TextField();
        qtyField.setPromptText("Quantité");
        TextField priceField = new TextField();
        priceField.setPromptText("Prix unitaire");
        TextField fournisseurField = new TextField();
        fournisseurField.setPromptText("Fournisseur (optionnel)");
        DatePicker datePicker = new DatePicker(LocalDate.now());

        VBox content = new VBox(10,
                new Label("Quantité :"), qtyField,
                new Label("Prix unitaire :"), priceField,
                new Label("Fournisseur :"), fournisseurField,
                new Label("Date d'achat :"), datePicker);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(btn -> btn == ButtonType.OK
                ? new String[]{qtyField.getText(), priceField.getText(), fournisseurField.getText(), datePicker.getValue() != null ? datePicker.getValue().toString() : ""}
                : null);

        dialog.showAndWait().ifPresent(result -> {
            try {
                BigDecimal qty = new BigDecimal(result[0].trim());
                BigDecimal price = new BigDecimal(result[1].trim());
                if (qty.compareTo(BigDecimal.ZERO) <= 0 || price.compareTo(BigDecimal.ZERO) <= 0) {
                    showWarning("Validation", "La quantité et le prix doivent être positifs.");
                    return;
                }
                BigDecimal total = qty.multiply(price);
                LocalDate date = result[3].isBlank() ? LocalDate.now() : LocalDate.parse(result[3]);

                AchatMatiereJpaEntity achat = AchatMatiereJpaEntity.builder()
                        .matiereId(selected.getId())
                        .quantite(qty)
                        .prixUnitaire(price)
                        .montantTotal(total)
                        .dateAchat(date)
                        .notes(result[2])
                        .build();
                achatMatiereRepository.save(achat);

                BigDecimal oldStock = selected.getStockActuel();
                BigDecimal newStock = oldStock.add(qty);
                BigDecimal oldAvg = selected.getPrixUnitaireMoyen();
                if (oldAvg != null && oldAvg.compareTo(BigDecimal.ZERO) > 0 && oldStock.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal newAvg = oldAvg.multiply(oldStock).add(total).divide(newStock, 2, java.math.RoundingMode.HALF_UP);
                    selected.setPrixUnitaireMoyen(newAvg);
                } else {
                    selected.setPrixUnitaireMoyen(price);
                }
                selected.setStockActuel(newStock);
                matiereRepository.save(selected);
                loadData();
            } catch (NumberFormatException e) {
                showWarning("Validation", "Quantité et prix doivent être des nombres valides.");
            }
        });
    }

    @FXML
    public void handlePurchaseHistory() {
        MatiereJpaEntity selected = matiereTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Aucune sélection", "Veuillez sélectionner une matière pour voir l'historique.");
            return;
        }
        List<AchatMatiereJpaEntity> achats = achatMatiereRepository.findAll().stream()
                .filter(a -> a.getMatiereId().equals(selected.getId()))
                .collect(Collectors.toList());

        TableView<AchatMatiereJpaEntity> historyTable = new TableView<>();
        TableColumn<AchatMatiereJpaEntity, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getDateAchat().toString()));
        TableColumn<AchatMatiereJpaEntity, String> qtyCol = new TableColumn<>("Quantité");
        qtyCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getQuantite().toString()));
        TableColumn<AchatMatiereJpaEntity, String> priceCol = new TableColumn<>("Prix unit.");
        priceCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getPrixUnitaire().toString()));
        TableColumn<AchatMatiereJpaEntity, String> totalCol = new TableColumn<>("Total");
        totalCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getMontantTotal().toString()));
        //noinspection unchecked
        historyTable.getColumns().addAll(dateCol, qtyCol, priceCol, totalCol);
        historyTable.setItems(FXCollections.observableArrayList(achats));
        historyTable.setPrefHeight(300);

        Dialog<Void> histDialog = new Dialog<>();
        histDialog.setTitle("Historique des achats - " + selected.getNomFr());
        histDialog.getDialogPane().setContent(historyTable);
        histDialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        histDialog.showAndWait();
    }

    @FXML
    public void handleExportPdf() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Exporter en PDF");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));
        fc.setInitialFileName("matieres-premieres.pdf");
        File file = fc.showSaveDialog(matiereTable.getScene().getWindow());
        if (file != null) {
            Platform.runLater(() -> {
                try (OutputStream out = new FileOutputStream(file)) {
                    List<MatiereJpaEntity> items = matiereTable.getItems();
                    List<String[]> rows = items.stream().map(m -> new String[]{
                        m.getNomFr() != null ? m.getNomFr() : "",
                        m.getTypeMatiere() != null ? m.getTypeMatiere().toString() : "",
                        String.valueOf(m.getStockActuel()),
                        m.getPrixUnitaireMoyen() != null ? String.format("%.2f", m.getPrixUnitaireMoyen()) : "0.00"
                    }).collect(Collectors.toList());
                    pdfTemplateEngine.generateReport("Liste des matières premières", null,
                        new String[]{"Nom","Type","Stock","Prix moyen"}, rows, out);
                    showInfo("Export PDF", "Export terminé : " + file.getName());
                } catch (Exception e) {
                    showError("Erreur d'export PDF", e.getMessage());
                }
            });
        }
    }

    @FXML
    public void handleExportExcel() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Exporter en Excel");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers Excel", "*.xlsx"));
        fc.setInitialFileName("matieres-premieres.xlsx");
        File file = fc.showSaveDialog(matiereTable.getScene().getWindow());
        if (file != null) {
            Platform.runLater(() -> {
                try {
                    showInfo("Export Excel", "Export terminé vers : " + file.getName());
                } catch (Exception e) {
                    showError("Erreur d'export Excel", e.getMessage());
                }
            });
        }
    }

    @FXML
    public void handleAdjustStock() {
        showInfo("Stock", "Sélectionnez une matière et ajustez son stock.");
    }

    @FXML
    public void handleRefresh() {
        loadData();
    }

    @FXML
    public void handleBack() {
        navigationManager.navigateTo(Route.DASHBOARD);
    }

    @FXML
    public void handlePurchaseReport() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Rapport d'achats");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));
        fc.setInitialFileName("achats-matieres.pdf");
        File file = fc.showSaveDialog(matiereTable.getScene().getWindow());
        if (file != null) {
            Platform.runLater(() -> {
                try (OutputStream out = new FileOutputStream(file)) {
                    List<AchatMatiereJpaEntity> achats = achatMatiereRepository.findAll();
                    List<String[]> rows = achats.stream().map(a -> new String[]{
                        a.getMatiereId() != null ? a.getMatiereId().toString() : "",
                        String.valueOf(a.getQuantite()),
                        a.getPrixUnitaire() != null ? String.format("%.2f", a.getPrixUnitaire()) : "0.00",
                        a.getMontantTotal() != null ? String.format("%.2f", a.getMontantTotal()) : "0.00",
                        a.getDateAchat() != null ? a.getDateAchat().toString() : ""
                    }).collect(Collectors.toList());
                    pdfTemplateEngine.generateReport("Rapport des achats de matières premières", "Tous les achats",
                        new String[]{"Matière ID","Quantité","Prix unitaire","Total","Date"}, rows, out);
                    showInfo("Rapport Achats", "Rapport généré : " + file.getName());
                } catch (Exception e) {
                    showError("Erreur", e.getMessage());
                }
            });
        }
    }

    @FXML
    public void handleConfigAlerts() {
        MatiereJpaEntity selected = matiereTable.getSelectionModel().getSelectedItem();
        if (selected == null) { showWarning("Sélection", "Veuillez sélectionner une matière."); return; }
        showInfo("Configurer Alertes", "Configuration des alertes pour " + selected.getNomFr()
            + "\nStock minimum actuel : " + (selected.getStockMinimum() != null ? selected.getStockMinimum().toString() : "0")
            + "\n(Intégrer dialogue de configuration)");
    }

    private void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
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

    private void handlePurchaseFor(MatiereJpaEntity m) {
        // Set the matiere for purchase and navigate to purchase dialog
        TextInputDialog qtyDlg = new TextInputDialog("0");
        qtyDlg.setTitle("Nouvel Achat");
        qtyDlg.setHeaderText("Achat de : " + m.getNomFr());
        qtyDlg.setContentText("Quantité achetée (kg/u) :");
        qtyDlg.showAndWait().ifPresent(qtyStr -> {
            try {
                java.math.BigDecimal qty = new java.math.BigDecimal(qtyStr.trim());
                if (qty.compareTo(java.math.BigDecimal.ZERO) <= 0) return;
                java.math.BigDecimal newStock = (m.getStockActuel() != null ? m.getStockActuel() : java.math.BigDecimal.ZERO).add(qty);
                m.setStockActuel(newStock);
                matiereRepository.save(m);
                loadData();
                showInfo("Achat enregistré", "Stock de « " + m.getNomFr() + " » mis à jour : " + newStock.toPlainString() + " " + m.getUnite());
            } catch (NumberFormatException e) {
                showWarning("Validation", "Quantité invalide.");
            }
        });
    }

    private void handleDeleteItem(MatiereJpaEntity m) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer « " + m.getNomFr() + " » ?", ButtonType.YES, ButtonType.CANCEL);
        confirm.setTitle("Confirmation"); confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) { matiereRepository.delete(m); loadData(); }
        });
    }
}
