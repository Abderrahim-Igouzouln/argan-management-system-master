package ma.argancoop.application.controllers;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import lombok.RequiredArgsConstructor;
import ma.argancoop.application.navigation.NavigationManager;
import ma.argancoop.application.navigation.Route;
import ma.argancoop.modules.produits.data.entities.MouvementStockJpaEntity;
import ma.argancoop.modules.produits.data.entities.ProduitJpaEntity;
import ma.argancoop.modules.produits.data.repositories.MouvementStockJpaRepository;
import ma.argancoop.modules.produits.data.repositories.ProduitJpaRepository;
import ma.argancoop.modules.produits.domain.services.StockAlert;
import ma.argancoop.shared.events.AppEventBus;
import ma.argancoop.shared.events.StockLowEvent;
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
public class ProduitController {

    private static ProduitJpaEntity pendingEdit;

    private final NavigationManager navigationManager;
    private final ProduitJpaRepository produitRepository;
    private final MouvementStockJpaRepository mouvementStockRepository;
    private final AppEventBus eventBus;
    private final BackgroundExecutor executor;
    private final PdfTemplateEngine pdfTemplateEngine;
    private final DebounceUtils debounce = new DebounceUtils();

    @FXML private TableView<ProduitJpaEntity> produitTable;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryFilter;
    @FXML private Label statusLabel;
    @FXML private Label alertLabel;
    @FXML private Button prevPageBtn;
    @FXML private Button nextPageBtn;
    @FXML private Label pageLabel;

    private PaginationHelper<ProduitJpaEntity> pagination;

    @FXML private Text formTitle;
    @FXML private TextField referenceField;
    @FXML private TextField nomFrField;
    @FXML private TextField nomArField;
    @FXML private ComboBox<String> categorieCombo;
    @FXML private TextField prixVenteField;
    @FXML private TextField prixRevientField;
    @FXML private TextField stockActuelField;
    @FXML private TextField stockMinimumField;
    @FXML private ComboBox<String> uniteCombo;
    @FXML private TextArea descriptionField;

    private ObservableList<ProduitJpaEntity> masterData;
    private FilteredList<ProduitJpaEntity> filteredData;
    private ProduitJpaEntity editingEntity;

    @FXML
    public void initialize() {
        if (produitTable != null) {
            setupListScreen();
        } else if (referenceField != null) {
            setupFormScreen();
        }
    }


    @SuppressWarnings("unchecked")
    private void setupListScreen() {
        var cols = produitTable.getColumns();

        ((TableColumn<ProduitJpaEntity, String>) cols.get(0))
                .setCellValueFactory(new PropertyValueFactory<>("reference"));
        ((TableColumn<ProduitJpaEntity, String>) cols.get(1))
                .setCellValueFactory(new PropertyValueFactory<>("nomFr"));
        ((TableColumn<ProduitJpaEntity, String>) cols.get(2))
                .setCellValueFactory(new PropertyValueFactory<>("nomAr"));
        ((TableColumn<ProduitJpaEntity, String>) cols.get(3))
                .setCellValueFactory(new PropertyValueFactory<>("categorie"));

        TableColumn<ProduitJpaEntity, BigDecimal> prixRevCol = (TableColumn<ProduitJpaEntity, BigDecimal>) cols.get(4);
        prixRevCol.setCellValueFactory(new PropertyValueFactory<>("prixRevient"));
        prixRevCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? "—" : String.format("%.2f", v));
            }
        });

        TableColumn<ProduitJpaEntity, BigDecimal> prixCol = (TableColumn<ProduitJpaEntity, BigDecimal>) cols.get(5);
        prixCol.setCellValueFactory(new PropertyValueFactory<>("prixVente"));
        prixCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%.2f MAD", v));
            }
        });

        TableColumn<ProduitJpaEntity, String> margeCol = (TableColumn<ProduitJpaEntity, String>) cols.get(6);
        margeCol.setCellValueFactory(cd -> {
            ProduitJpaEntity p = cd.getValue();
            if (p.getPrixRevient() == null || p.getPrixRevient().compareTo(BigDecimal.ZERO) == 0)
                return new SimpleStringProperty("—");
            BigDecimal marge = p.getPrixVente()
                .subtract(p.getPrixRevient())
                .divide(p.getPrixRevient(), 4, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
            return new SimpleStringProperty(String.format("%.1f%%", marge));
        });

        TableColumn<ProduitJpaEntity, Number> stockCol = (TableColumn<ProduitJpaEntity, Number>) cols.get(7);
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stockActuel"));
        stockCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Number v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                int stock = v.intValue();
                setText(String.valueOf(stock));
                ProduitJpaEntity p = getTableView().getItems().get(getIndex());
                if (stock == 0)                      getStyleClass().addAll("stock-low");
                else if (stock <= p.getStockMinimum()) getStyleClass().addAll("stock-medium");
                else                                  getStyleClass().addAll("stock-high");
            }
        });

        ((TableColumn<ProduitJpaEntity, String>) cols.get(8))
                .setCellValueFactory(new PropertyValueFactory<>("unite"));

        TableColumn<ProduitJpaEntity, Void> actionsCol = (TableColumn<ProduitJpaEntity, Void>) cols.get(9);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn     = new Button("✏");
            private final Button deleteBtn   = new Button("🗑");
            private final Button stockBtn    = new Button("⬆");
            private final Button barcodeBtn  = new Button("📷");
            {
                editBtn.getStyleClass().addAll("btn-secondary", "btn-sm");
                deleteBtn.getStyleClass().addAll("btn-danger", "btn-sm");
                stockBtn.getStyleClass().addAll("btn-outline", "btn-sm");
                barcodeBtn.getStyleClass().addAll("btn-outline", "btn-sm");
                Tooltip.install(editBtn,   new Tooltip("Modifier"));
                Tooltip.install(deleteBtn, new Tooltip("Supprimer"));
                Tooltip.install(stockBtn,  new Tooltip("Ajuster stock"));
                Tooltip.install(barcodeBtn, new Tooltip("Code-barres"));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                ProduitJpaEntity p = getTableView().getItems().get(getIndex());
                editBtn.setOnAction(e -> doEdit(p));
                deleteBtn.setOnAction(e -> doDelete(p));
                stockBtn.setOnAction(e -> doAdjustStock(p));
                barcodeBtn.setOnAction(e -> handleBarcode(p));
                setGraphic(new HBox(4, editBtn, stockBtn, barcodeBtn, deleteBtn));
            }
        });

        produitTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        categoryFilter.setItems(FXCollections.observableArrayList("Toutes", "HUILE_ARGAN", "HUILE_BEAUTE", "HERBES", "ACCESSOIRE"));
        categoryFilter.getSelectionModel().selectedItemProperty().addListener((obs, o, v) -> applyFilter());
        searchField.textProperty().addListener((obs, o, v) -> debounce.debounce(300, this::applyFilter));

        loadData();
        categoryFilter.getSelectionModel().selectFirst();
    }

    private void loadData() {
        produitTable.setPlaceholder(new ProgressIndicator());
        executor.submit(new FxTask<>(
            () -> produitRepository.findAll(),
            result -> {
                masterData = FXCollections.observableArrayList(result);
                filteredData = new FilteredList<>(masterData);
                pagination = new PaginationHelper<>(filteredData, 50);
                produitTable.setItems(pagination.getPageView());
                produitTable.setPlaceholder(new Label("Aucune donnée"));
                updateStatusBar();
            },
            error -> {
                produitTable.setPlaceholder(new Label("Erreur : " + error.getMessage()));
            }
        ));
    }

    private void applyFilter() {
        if (filteredData == null) return;
        String q   = searchField != null ? searchField.getText() : null;
        String cat = categoryFilter != null ? categoryFilter.getSelectionModel().getSelectedItem() : null;
        filteredData.setPredicate(p -> {
            boolean matchQ = q == null || q.isBlank()
                    || p.getReference().toLowerCase().contains(q.toLowerCase())
                    || p.getNomFr().toLowerCase().contains(q.toLowerCase())
                    || (p.getNomAr() != null && p.getNomAr().contains(q));
            boolean matchCat = cat == null || "Toutes".equals(cat) || cat.equals(p.getCategorie());
            return matchQ && matchCat;
        });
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
            if (statusLabel != null) statusLabel.setText(count + " produit(s)");
        }
        if (alertLabel != null) {
            long alerts = masterData != null ? masterData.stream()
                    .filter(p -> p.getStockActuel() <= p.getStockMinimum()).count() : 0;
            alertLabel.setText(alerts > 0 ? alerts + " alerte(s) stock" : "");
            alertLabel.setVisible(alerts > 0);
        }
    }

    @FXML private void handlePrevPage() {
        if (pagination != null) { pagination.previous(); updateStatusBar(); }
    }

    @FXML private void handleNextPage() {
        if (pagination != null) { pagination.next(); updateStatusBar(); }
    }

    @FXML public void handleAdd()    { pendingEdit = null; navInvalidateAndGo(Route.PRODUITS_FORM); }
    @FXML public void handleEdit()   {
        ProduitJpaEntity sel = produitTable.getSelectionModel().getSelectedItem();
        if (sel == null) { warn("Sélection", "Sélectionnez un produit."); return; }
        doEdit(sel);
    }
    @FXML public void handleDelete() {
        ProduitJpaEntity sel = produitTable.getSelectionModel().getSelectedItem();
        if (sel == null) { warn("Sélection", "Sélectionnez un produit."); return; }
        doDelete(sel);
    }
    @FXML public void handleAdjustStock() {
        ProduitJpaEntity sel = produitTable.getSelectionModel().getSelectedItem();
        if (sel == null) { warn("Sélection", "Sélectionnez un produit."); return; }
        doAdjustStock(sel);
    }

    private void doEdit(ProduitJpaEntity p) {
        pendingEdit = p;
        navInvalidateAndGo(Route.PRODUITS_FORM);
    }

    private void doDelete(ProduitJpaEntity p) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer le produit « " + p.getReference() + " — " + p.getNomFr() + " » ?",
                ButtonType.YES, ButtonType.CANCEL);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                produitRepository.delete(p);
                loadData();
            }
        });
    }

    private void doAdjustStock(ProduitJpaEntity p) {
        Dialog<String[]> dlg = new Dialog<>();
        dlg.setTitle("Ajustement de stock");
        dlg.setHeaderText("Produit : " + p.getReference() + " — " + p.getNomFr()
                + "\nStock actuel : " + p.getStockActuel());

        ComboBox<String> typeCombo = new ComboBox<>(FXCollections.observableArrayList("ENTRÉE", "SORTIE"));
        typeCombo.setValue("ENTRÉE");
        TextField qtyField = new TextField();
        qtyField.setPromptText("Quantité");
        TextField notesField = new TextField();
        notesField.setPromptText("Notes (optionnel)");

        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(15));
        grid.add(new Label("Type :"),     0, 0); grid.add(typeCombo, 1, 0);
        grid.add(new Label("Quantité :"), 0, 1); grid.add(qtyField,  1, 1);
        grid.add(new Label("Notes :"),    0, 2); grid.add(notesField, 1, 2);
        dlg.getDialogPane().setContent(grid);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dlg.setResultConverter(btn -> btn == ButtonType.OK
                ? new String[]{ typeCombo.getValue(), qtyField.getText(), notesField.getText() }
                : null);

        dlg.showAndWait().ifPresent(result -> {
            try {
                int qty = Integer.parseInt(result[1].trim());
                if (qty <= 0) { warn("Validation", "La quantité doit être positive."); return; }
                int avant = p.getStockActuel();
                int apres = "ENTRÉE".equals(result[0]) ? avant + qty : avant - qty;
                if (apres < 0) { warn("Stock insuffisant", "Stock : " + avant + " — Impossible de sortir " + qty); return; }
                p.setStockActuel(apres);
                produitRepository.save(p);
                MouvementStockJpaEntity mvt = MouvementStockJpaEntity.builder()
                        .produitId(p.getId())
                        .type(result[0])
                        .quantite(qty)
                        .stockAvant(avant)
                        .stockApres(apres)
                        .notes(result[2])
                        .build();
                mouvementStockRepository.save(mvt);

                var check = StockAlert.checkAdjustment(avant, p.getStockMinimum(), apres - avant);
                if (check.belowMinimum()) {
                    eventBus.publish(new StockLowEvent(
                        p.getId(), p.getNomFr(),
                        BigDecimal.valueOf(apres),
                        BigDecimal.valueOf(p.getStockMinimum())
                    ));
                }

                loadData();
                info("Stock ajusté", "Stock de « " + p.getNomFr() + " » : " + avant + " → " + apres);
            } catch (NumberFormatException e) {
                warn("Validation", "La quantité doit être un entier.");
            }
        });
    }

    @FXML public void handlePrintLabels() {
        List<ProduitJpaEntity> sel = produitTable.getSelectionModel().getSelectedItems();
        if (sel.isEmpty()) { warn("Sélection", "Sélectionnez au moins un produit."); return; }
        FileChooser fc = new FileChooser();
        fc.setTitle("Imprimer les étiquettes");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));
        fc.setInitialFileName("etiquettes.pdf");
        File file = fc.showSaveDialog(produitTable.getScene().getWindow());
        if (file != null) {
            Platform.runLater(() -> {
                try (OutputStream out = new FileOutputStream(file)) {
                    List<String> lines = sel.stream().map(p ->
                        p.getNomFr() + " | " + p.getCategorie() + " | " + String.format("%.2f MAD", p.getPrixVente())
                    ).collect(Collectors.toList());
                    pdfTemplateEngine.generateSimpleDocument("Étiquettes produits", lines, out);
                    info("Impression", "Étiquettes exportées : " + file.getName());
                } catch (Exception e) {
                    warn("Erreur", e.getMessage());
                }
            });
        }
    }

    @FXML public void handleExportPdf() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Exporter en PDF");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));
        fc.setInitialFileName("produits.pdf");
        File file = fc.showSaveDialog(produitTable.getScene().getWindow());
        if (file != null) {
            Platform.runLater(() -> {
                try (OutputStream out = new FileOutputStream(file)) {
                    List<ProduitJpaEntity> items = produitTable.getItems();
                    List<String[]> rows = items.stream().map(p -> new String[]{
                        p.getNomFr() != null ? p.getNomFr() : "",
                        p.getCategorie() != null ? p.getCategorie() : "",
                        String.format("%.2f", p.getPrixVente()),
                        String.valueOf(p.getStockActuel())
                    }).collect(Collectors.toList());
                    pdfTemplateEngine.generateReport("Liste des produits", null,
                        new String[]{"Nom","Catégorie","Prix unitaire","Stock"}, rows, out);
                    info("Export PDF", "Export terminé : " + file.getName());
                } catch (Exception e) {
                    warn("Erreur d'export", e.getMessage());
                }
            });
        }
    }
    @FXML public void handleExportExcel() { info("Excel", "Export Excel en cours…\n(Intégrer Apache POI)"); }
    @FXML public void handleRefresh()     { loadData(); }
    @FXML public void handleBack()        { navigationManager.navigateTo(Route.DASHBOARD); }

    @FXML public void handleStockHistory() {
        ProduitJpaEntity sel = produitTable.getSelectionModel().getSelectedItem();
        if (sel == null) { warn("Sélection", "Sélectionnez un produit."); return; }
        List<MouvementStockJpaEntity> mvts = mouvementStockRepository.findByProduitIdOrderByCreatedAtDesc(sel.getId());
        StringBuilder sb = new StringBuilder("Historique mouvements — " + sel.getNomFr() + "\n\n");
        mvts.stream().limit(20).forEach(m ->
            sb.append(m.getType()).append(" | Qté: ").append(m.getQuantite())
              .append(" | ").append(m.getStockAvant()).append("→").append(m.getStockApres())
              .append("\n"));
        info("Historique Stock", sb.toString());
    }

    @FXML public void handleImportCsv() {
        javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
        fc.setTitle("Importer des produits depuis CSV");
        fc.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("CSV", "*.csv"));
        java.io.File f = fc.showOpenDialog(produitTable.getScene().getWindow());
        if (f != null) {
            info("Import CSV", "Import du fichier : " + f.getName() + "\n(Intégrer Apache Commons CSV ici)");
        }
    }

    @FXML public void handleBarcode() {
        ProduitJpaEntity sel = produitTable.getSelectionModel().getSelectedItem();
        if (sel == null) { warn("Sélection", "Sélectionnez un produit."); return; }
        handleBarcode(sel);
    }

    private void handleBarcode(ProduitJpaEntity p) {
        info("Code-barres", "Produit : " + p.getReference() + "\nGénération du code-barres… (Intégrer ZXing)");
    }

    private void navInvalidateAndGo(Route r) {
        navigationManager.invalidateCache(r);
        navigationManager.navigateTo(r);
    }


    private void setupFormScreen() {
        categorieCombo.setItems(FXCollections.observableArrayList("HUILE_ARGAN", "HUILE_BEAUTE", "HERBES", "ACCESSOIRE"));
        uniteCombo.setItems(FXCollections.observableArrayList("PIECE", "LITRE", "KILOGRAMME", "GRAMME"));
        editingEntity = pendingEdit;
        pendingEdit = null;
        if (editingEntity != null && formTitle != null) {
            formTitle.setText("Modifier Produit");
            populateForm(editingEntity);
        }
    }

    private void populateForm(ProduitJpaEntity p) {
        referenceField.setText(p.getReference());
        nomFrField.setText(p.getNomFr());
        nomArField.setText(p.getNomAr());
        categorieCombo.setValue(p.getCategorie());
        prixVenteField.setText(p.getPrixVente() != null ? p.getPrixVente().toPlainString() : "");
        prixRevientField.setText(p.getPrixRevient() != null ? p.getPrixRevient().toPlainString() : "");
        stockActuelField.setText(String.valueOf(p.getStockActuel()));
        stockMinimumField.setText(String.valueOf(p.getStockMinimum()));
        uniteCombo.setValue(p.getUnite());
        if (descriptionField != null) descriptionField.setText(p.getDescription());
    }

    @FXML
    public void handleSaveForm() {
        if (!validateForm()) return;
        try {
            ProduitJpaEntity p = editingEntity != null ? editingEntity
                    : ProduitJpaEntity.builder().actif(true).build();
            p.setReference(referenceField.getText().trim());
            p.setNomFr(nomFrField.getText().trim());
            p.setNomAr(nomArField.getText().trim());
            p.setCategorie(categorieCombo.getValue());
            p.setPrixVente(new BigDecimal(prixVenteField.getText().trim()));
            p.setPrixRevient(prixRevientField.getText().isBlank() ? null : new BigDecimal(prixRevientField.getText().trim()));
            p.setStockActuel(Integer.parseInt(stockActuelField.getText().trim()));
            p.setStockMinimum(Integer.parseInt(stockMinimumField.getText().trim()));
            p.setUnite(uniteCombo.getValue());
            if (descriptionField != null) p.setDescription(descriptionField.getText().trim());
            produitRepository.save(p);
            navInvalidateAndGo(Route.PRODUITS_LIST);
        } catch (Exception e) {
            error("Erreur", "Impossible d'enregistrer : " + e.getMessage());
        }
    }

    @FXML public void handleCloseForm() { navInvalidateAndGo(Route.PRODUITS_LIST); }

    private boolean validateForm() {
        if (blank(referenceField))  { warn("Validation", "La référence est obligatoire."); referenceField.requestFocus(); return false; }
        if (blank(nomFrField))      { warn("Validation", "Le nom FR est obligatoire."); nomFrField.requestFocus(); return false; }
        if (blank(nomArField))      { warn("Validation", "Le nom AR est obligatoire."); nomArField.requestFocus(); return false; }
        if (categorieCombo.getValue() == null) { warn("Validation", "La catégorie est obligatoire."); return false; }
        if (uniteCombo.getValue() == null)     { warn("Validation", "L'unité est obligatoire."); return false; }
        if (!isDecimal(prixVenteField.getText()))   { warn("Validation", "Prix vente invalide.");  return false; }
        if (!isInt(stockActuelField.getText()))      { warn("Validation", "Stock actuel invalide."); return false; }
        if (!isInt(stockMinimumField.getText()))     { warn("Validation", "Stock minimum invalide."); return false; }
        return true;
    }

    private boolean blank(TextField f) { return f == null || f.getText() == null || f.getText().isBlank(); }
    private boolean isDecimal(String s) {
        if (s == null || s.isBlank()) return true;
        try { new BigDecimal(s); return true; } catch (Exception e) { return false; }
    }
    private boolean isInt(String s) {
        if (s == null || s.isBlank()) return true;
        try { Integer.parseInt(s); return true; } catch (Exception e) { return false; }
    }

    private void info(String t, String m)  { Alert a = new Alert(Alert.AlertType.INFORMATION); a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait(); }
    private void warn(String t, String m)  { Alert a = new Alert(Alert.AlertType.WARNING);     a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait(); }
    private void error(String t, String m) { Alert a = new Alert(Alert.AlertType.ERROR);       a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait(); }
}
