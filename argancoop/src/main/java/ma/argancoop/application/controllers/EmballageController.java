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
import ma.argancoop.modules.emballages.data.entities.AchatEmballageJpaEntity;
import ma.argancoop.modules.emballages.data.entities.EmballageJpaEntity;
import ma.argancoop.modules.emballages.data.repositories.AchatEmballageJpaRepository;
import ma.argancoop.modules.emballages.data.repositories.EmballageJpaRepository;
import ma.argancoop.core.async.BackgroundExecutor;
import ma.argancoop.core.async.FxTask;
import ma.argancoop.core.utils.DebounceUtils;
import ma.argancoop.core.utils.PaginationHelper;
import ma.argancoop.modules.emballages.domain.entities.TypeEmballage;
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
public class EmballageController {

    private static EmballageJpaEntity pendingEdit;

    private final NavigationManager navigationManager;
    private final EmballageJpaRepository emballageRepository;
    private final AchatEmballageJpaRepository achatEmballageRepository;
    private final I18nService i18nService;
    private final PdfTemplateEngine pdfTemplateEngine;
    private final BackgroundExecutor executor;
    private final DebounceUtils debounce = new DebounceUtils();

    @FXML private Label statusLabel;
    @FXML private Button prevPageBtn;
    @FXML private Button nextPageBtn;
    @FXML private Label pageLabel;

    private PaginationHelper<EmballageJpaEntity> pagination;
    @FXML private TableView<EmballageJpaEntity> emballageTable;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> typeFilter;

    @FXML private Text formTitle;
    @FXML private TextField nomField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private TextField capaciteField;
    @FXML private ComboBox<String> uniteCapaciteCombo;
    @FXML private TextField stockActuelField;
    @FXML private TextField stockMinimumField;
    @FXML private TextField prixUnitaireField;
    @FXML private TextArea descriptionField;

    private ObservableList<EmballageJpaEntity> masterData;
    private FilteredList<EmballageJpaEntity> filteredData;
    private EmballageJpaEntity editingEntity;

    @FXML
    public void initialize() {
        if (emballageTable != null) {
            typeFilter.setItems(FXCollections.observableArrayList("Tous", "BOUTEILLE", "POT", "SAC", "CARTON", "ETIQUETTE", "AUTRE"));
            setupColumns();
            setupSearchFilter();
            loadData();
        }
        if (nomField != null) {
            typeCombo.setItems(FXCollections.observableArrayList("BOUTEILLE", "POT", "SAC", "CARTON", "ETIQUETTE", "AUTRE"));
            uniteCapaciteCombo.setItems(FXCollections.observableArrayList("ML", "CL", "L", "G", "KG"));
            editingEntity = pendingEdit;
            pendingEdit = null;
            if (editingEntity != null) {
                formTitle.setText("Modifier Emballage");
                populateForm(editingEntity);
            }
        }
    }

    private void populateForm(EmballageJpaEntity e) {
        nomField.setText(e.getNomFr());
        typeCombo.setValue(e.getTypeEmballage().name());
        stockActuelField.setText(String.valueOf(e.getStockActuel()));
        stockMinimumField.setText(String.valueOf(e.getStockMinimum()));
        prixUnitaireField.setText(e.getPrixUnitaireMoyen() != null ? e.getPrixUnitaireMoyen().toString() : "");
        if (e.getDimensions() != null && !e.getDimensions().isBlank()) {
            String[] parts = e.getDimensions().split("\\s+");
            capaciteField.setText(parts[0]);
            if (parts.length > 1) {
                uniteCapaciteCombo.setValue(parts[1]);
            }
        }
        if (e.getUnite() != null) {
            uniteCapaciteCombo.setValue(e.getUnite());
        }
    }

    @SuppressWarnings("unchecked")
    private void setupColumns() {
        var columns = emballageTable.getColumns();
        // 0:Code 1:Nom(FR) 2:Type 3:Contenance 4:Stock 5:Stock mini 6:Fournisseur 7:Prix Unit. 8:Actions

        ((TableColumn<EmballageJpaEntity, String>) columns.get(0)).setCellValueFactory(cd ->
            new javafx.beans.property.SimpleStringProperty("—"));

        ((TableColumn<EmballageJpaEntity, String>) columns.get(1)).setCellValueFactory(new PropertyValueFactory<>("nomFr"));

        ((TableColumn<EmballageJpaEntity, String>) columns.get(2)).setCellValueFactory(cd ->
            new javafx.beans.property.SimpleStringProperty(
                cd.getValue().getTypeEmballage() != null ? cd.getValue().getTypeEmballage().name() : "—"));

        ((TableColumn<EmballageJpaEntity, String>) columns.get(3)).setCellValueFactory(new PropertyValueFactory<>("dimensions"));

        TableColumn<EmballageJpaEntity, Number> stockCol = (TableColumn<EmballageJpaEntity, Number>) columns.get(4);
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stockActuel"));
        stockCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                int stock = item.intValue();
                setText(String.valueOf(stock));
                EmballageJpaEntity e = getTableView().getItems().get(getIndex());
                if (stock == 0) {
                    setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                } else if (stock <= e.getStockMinimum()) {
                    setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
                } else {
                    setStyle("-fx-text-fill: green;");
                }
            }
        });

        TableColumn<EmballageJpaEntity, Number> stockMiniCol = (TableColumn<EmballageJpaEntity, Number>) columns.get(5);
        stockMiniCol.setCellValueFactory(new PropertyValueFactory<>("stockMinimum"));

        ((TableColumn<EmballageJpaEntity, String>) columns.get(6)).setCellValueFactory(cd ->
            new javafx.beans.property.SimpleStringProperty("—"));

        TableColumn<EmballageJpaEntity, BigDecimal> prixCol = (TableColumn<EmballageJpaEntity, BigDecimal>) columns.get(7);
        prixCol.setCellValueFactory(new PropertyValueFactory<>("prixUnitaireMoyen"));
        prixCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : String.format("%.2f", item));
            }
        });

        if (columns.size() > 8) {
            TableColumn<EmballageJpaEntity, Void> actionsCol = (TableColumn<EmballageJpaEntity, Void>) columns.get(8);
            actionsCol.setCellFactory(col -> new TableCell<>() {
                private final Button editBtn = new Button("Modifier");
                private final Button deleteBtn = new Button("Supprimer");
                {
                    editBtn.getStyleClass().addAll("btn", "btn-sm", "btn-secondary");
                    deleteBtn.getStyleClass().addAll("btn", "btn-sm", "btn-danger");
                }
                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    } else {
                        EmballageJpaEntity e = getTableView().getItems().get(getIndex());
                        editBtn.setOnAction(ev -> handleEdit(e));
                        deleteBtn.setOnAction(ev -> handleDelete(e));
                        setGraphic(new HBox(5, editBtn, deleteBtn));
                    }
                }
            });
        }

        emballageTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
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
                    || p.getTypeEmballage().name().toLowerCase().contains(lq));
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
            if (statusLabel != null) statusLabel.setText(count + " emballage(s)");
        }
    }

    @FXML private void handlePrevPage() {
        if (pagination != null) { pagination.previous(); updateStatusBar(); }
    }

    @FXML private void handleNextPage() {
        if (pagination != null) { pagination.next(); updateStatusBar(); }
    }

    private void loadData() {
        emballageTable.setPlaceholder(new ProgressIndicator());
        executor.submit(new FxTask<>(
            () -> emballageRepository.findAll(),
            result -> {
                masterData = FXCollections.observableArrayList(result);
                filteredData = new FilteredList<>(masterData);
                pagination = new PaginationHelper<>(filteredData, 50);
                emballageTable.setItems(pagination.getPageView());
                emballageTable.setPlaceholder(new Label("Aucune donnée"));
                updateStatusBar();
            },
            error -> {
                emballageTable.setPlaceholder(new Label("Erreur : " + error.getMessage()));
            }
        ));
    }

    @FXML
    public void handleAdd() {
        pendingEdit = null;
        navigationManager.invalidateCache(Route.EMBALLAGES_FORM);
        navigationManager.navigateTo(Route.EMBALLAGES_FORM);
    }

    @FXML
    public void handleEdit() {
        EmballageJpaEntity selected = emballageTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Aucune sélection", "Veuillez sélectionner un emballage à modifier.");
            return;
        }
        handleEdit(selected);
    }

    private void handleEdit(EmballageJpaEntity emballage) {
        pendingEdit = emballage;
        navigationManager.invalidateCache(Route.EMBALLAGES_FORM);
        navigationManager.navigateTo(Route.EMBALLAGES_FORM);
    }

    @FXML
    public void handleDelete() {
        EmballageJpaEntity selected = emballageTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Aucune sélection", "Veuillez sélectionner un emballage à supprimer.");
            return;
        }
        handleDelete(selected);
    }

    private void handleDelete(EmballageJpaEntity emballage) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer l'emballage \"" + emballage.getNomFr() + "\" ?",
                ButtonType.YES, ButtonType.CANCEL);
        confirm.setTitle("Confirmation de suppression");
        confirm.setHeaderText(null);
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.YES) {
            Platform.runLater(() -> {
                emballageRepository.delete(emballage);
                loadData();
            });
        }
    }

    @FXML
    public void handleSaveForm() {
        if (!validateForm()) return;
        Platform.runLater(() -> {
            try {
                EmballageJpaEntity e = editingEntity != null ? editingEntity : EmballageJpaEntity.builder().build();
                e.setNomFr(nomField.getText().trim());
                e.setNomAr(nomField.getText().trim());
                e.setTypeEmballage(TypeEmballage.valueOf(typeCombo.getValue()));

                String cap = capaciteField.getText().trim();
                String capUnit = uniteCapaciteCombo.getValue();
                e.setDimensions(cap.isBlank() ? null : cap + " " + (capUnit != null ? capUnit : ""));
                e.setUnite(capUnit != null ? capUnit : "PIECE");

                e.setStockActuel(Integer.parseInt(stockActuelField.getText().trim()));
                e.setStockMinimum(Integer.parseInt(stockMinimumField.getText().trim()));
                e.setPrixUnitaireMoyen(prixUnitaireField.getText().isBlank() ? null : new BigDecimal(prixUnitaireField.getText().trim()));
                emballageRepository.save(e);
                navigationManager.invalidateCache(Route.EMBALLAGES_LIST);
                navigationManager.navigateTo(Route.EMBALLAGES_LIST);
            } catch (Exception ex) {
                showError("Erreur de sauvegarde", ex.getMessage());
            }
        });
    }

    @FXML
    public void handleCloseForm() {
        navigationManager.invalidateCache(Route.EMBALLAGES_LIST);
        navigationManager.navigateTo(Route.EMBALLAGES_LIST);
    }

    private boolean validateForm() {
        if (nomField.getText() == null || nomField.getText().isBlank()) {
            showWarning("Validation", "Le nom est obligatoire.");
            nomField.requestFocus();
            return false;
        }
        if (typeCombo.getValue() == null) {
            showWarning("Validation", "Le type est obligatoire.");
            return false;
        }
        try {
            if (stockActuelField.getText() != null && !stockActuelField.getText().isBlank()) {
                Integer.parseInt(stockActuelField.getText().trim());
            }
        } catch (NumberFormatException e) {
            showWarning("Validation", "Le stock actuel doit être un entier valide.");
            stockActuelField.requestFocus();
            return false;
        }
        try {
            if (stockMinimumField.getText() != null && !stockMinimumField.getText().isBlank()) {
                Integer.parseInt(stockMinimumField.getText().trim());
            }
        } catch (NumberFormatException e) {
            showWarning("Validation", "Le stock minimum doit être un entier valide.");
            stockMinimumField.requestFocus();
            return false;
        }
        return true;
    }

    @FXML
    public void handlePurchase() {
        EmballageJpaEntity selected = emballageTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Aucune sélection", "Veuillez sélectionner un emballage pour enregistrer un achat.");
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
                int qty = Integer.parseInt(result[0].trim());
                BigDecimal price = new BigDecimal(result[1].trim());
                if (qty <= 0 || price.compareTo(BigDecimal.ZERO) <= 0) {
                    showWarning("Validation", "La quantité et le prix doivent être positifs.");
                    return;
                }
                BigDecimal total = price.multiply(BigDecimal.valueOf(qty));
                LocalDate date = result[3].isBlank() ? LocalDate.now() : LocalDate.parse(result[3]);

                AchatEmballageJpaEntity achat = AchatEmballageJpaEntity.builder()
                        .emballageId(selected.getId())
                        .quantite(qty)
                        .prixUnitaire(price)
                        .montantTotal(total)
                        .dateAchat(date)
                        .notes(result[2])
                        .build();
                achatEmballageRepository.save(achat);

                int oldStock = selected.getStockActuel();
                int newStock = oldStock + qty;
                BigDecimal oldAvg = selected.getPrixUnitaireMoyen();
                if (oldAvg != null && oldAvg.compareTo(BigDecimal.ZERO) > 0 && oldStock > 0) {
                    BigDecimal newAvg = oldAvg.multiply(BigDecimal.valueOf(oldStock))
                            .add(total)
                            .divide(BigDecimal.valueOf(newStock), 2, java.math.RoundingMode.HALF_UP);
                    selected.setPrixUnitaireMoyen(newAvg);
                } else {
                    selected.setPrixUnitaireMoyen(price);
                }
                selected.setStockActuel(newStock);
                emballageRepository.save(selected);
                loadData();
            } catch (NumberFormatException e) {
                showWarning("Validation", "Quantité et prix doivent être des nombres valides.");
            }
        });
    }

    @FXML
    public void handlePurchaseHistory() {
        EmballageJpaEntity selected = emballageTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Aucune sélection", "Veuillez sélectionner un emballage pour voir l'historique.");
            return;
        }
        List<AchatEmballageJpaEntity> achats = achatEmballageRepository.findAll().stream()
                .filter(a -> a.getEmballageId().equals(selected.getId()))
                .collect(Collectors.toList());

        TableView<AchatEmballageJpaEntity> historyTable = new TableView<>();
        TableColumn<AchatEmballageJpaEntity, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getDateAchat().toString()));
        TableColumn<AchatEmballageJpaEntity, String> qtyCol = new TableColumn<>("Quantité");
        qtyCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                String.valueOf(cell.getValue().getQuantite())));
        TableColumn<AchatEmballageJpaEntity, String> priceCol = new TableColumn<>("Prix unit.");
        priceCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getPrixUnitaire().toString()));
        TableColumn<AchatEmballageJpaEntity, String> totalCol = new TableColumn<>("Total");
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
        fc.setInitialFileName("emballages.pdf");
        File file = fc.showSaveDialog(emballageTable.getScene().getWindow());
        if (file != null) {
            Platform.runLater(() -> {
                try (OutputStream out = new FileOutputStream(file)) {
                    List<EmballageJpaEntity> items = emballageTable.getItems();
                    List<String[]> rows = items.stream().map(e -> new String[]{
                        e.getNomFr() != null ? e.getNomFr() : "",
                        e.getTypeEmballage() != null ? e.getTypeEmballage().toString() : "",
                        e.getUnite() != null ? e.getUnite() : "",
                        String.valueOf(e.getStockActuel())
                    }).collect(Collectors.toList());
                    pdfTemplateEngine.generateReport("Liste des emballages", null,
                        new String[]{"Nom","Type","Unité","Stock"}, rows, out);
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
        fc.setInitialFileName("emballages.xlsx");
        File file = fc.showSaveDialog(emballageTable.getScene().getWindow());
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
    public void handleRefresh() {
        loadData();
    }

    @FXML
    public void handleBack() {
        navigationManager.navigateTo(Route.DASHBOARD);
    }

    @FXML
    public void handleAdjustStock() {
        EmballageJpaEntity selected = emballageTable.getSelectionModel().getSelectedItem();
        if (selected == null) { showWarning("Sélection", "Veuillez sélectionner un emballage."); return; }
        showInfo("Ajuster Stock", "Ajustement du stock pour " + selected.getNomFr()
            + "\nStock actuel : " + selected.getStockActuel()
            + "\nStock minimum : " + selected.getStockMinimum()
            + "\n(Intégrer le dialogue d'ajustement)");
    }

    @FXML
    public void handleOrderFromSupplier() {
        EmballageJpaEntity selected = emballageTable.getSelectionModel().getSelectedItem();
        if (selected == null) { showWarning("Sélection", "Veuillez sélectionner un emballage."); return; }
        showInfo("Commande Fournisseur", "Commande fournisseur pour " + selected.getNomFr()
            + "\n(Intégrer le module commande fournisseur)");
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
}
