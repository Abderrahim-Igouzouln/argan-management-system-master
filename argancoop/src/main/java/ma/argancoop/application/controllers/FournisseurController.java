package ma.argancoop.application.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.application.Platform;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import lombok.RequiredArgsConstructor;
import ma.argancoop.application.navigation.NavigationManager;
import ma.argancoop.application.navigation.Route;
import ma.argancoop.modules.fournisseurs.data.entities.FournisseurJpaEntity;
import ma.argancoop.modules.fournisseurs.data.repositories.FournisseurJpaRepository;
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
public class FournisseurController {

    private final NavigationManager navigationManager;
    private final FournisseurJpaRepository fournisseurRepository;
    private final PdfTemplateEngine pdfTemplateEngine;
    private final BackgroundExecutor executor;
    private final DebounceUtils debounce = new DebounceUtils();

    @FXML private Label statusLabel;
    @FXML private Button prevPageBtn;
    @FXML private Button nextPageBtn;
    @FXML private Label pageLabel;

    private PaginationHelper<FournisseurJpaEntity> pagination;
    @FXML private TableView<FournisseurJpaEntity> fournisseurTable;
    @FXML private TextField searchField;

    @FXML private Text formTitle;
    @FXML private TextField nomField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private TextField contactField;
    @FXML private TextField telephoneField;
    @FXML private TextField emailField;
    @FXML private TextArea adresseField;
    @FXML private TextField villeField;
    @FXML private TextField codePostalField;
    @FXML private TextArea notesField;

    private ObservableList<FournisseurJpaEntity> masterData;
    private FilteredList<FournisseurJpaEntity> filteredData;

    @FXML
    public void initialize() {
        if (fournisseurTable != null) {
            setupColumns();
            loadData();
            setupSearchFilter();
        } else {
            setupFormScreen();
        }
    }

    @SuppressWarnings("unchecked")
    private void setupColumns() {
        var columns = fournisseurTable.getColumns();

        ((TableColumn<FournisseurJpaEntity, String>) columns.get(0)).setCellValueFactory(new PropertyValueFactory<>("nom"));
        ((TableColumn<FournisseurJpaEntity, String>) columns.get(1)).setCellValueFactory(new PropertyValueFactory<>("typeFournisseur"));
        ((TableColumn<FournisseurJpaEntity, String>) columns.get(2)).setCellValueFactory(new PropertyValueFactory<>("contact"));
        ((TableColumn<FournisseurJpaEntity, String>) columns.get(3)).setCellValueFactory(new PropertyValueFactory<>("telephone"));
        ((TableColumn<FournisseurJpaEntity, String>) columns.get(4)).setCellValueFactory(new PropertyValueFactory<>("ville"));

        TableColumn<FournisseurJpaEntity, BigDecimal> achatsCol = (TableColumn<FournisseurJpaEntity, BigDecimal>) columns.get(5);
        achatsCol.setCellValueFactory(new PropertyValueFactory<>("totalAchats"));
        achatsCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : String.format("%.2f", item));
            }
        });

        ((TableColumn<FournisseurJpaEntity, String>) columns.get(6)).setCellValueFactory(cd -> {
            int note = cd.getValue().getNote();
            return new javafx.beans.property.SimpleStringProperty(note > 0 ? "★".repeat(note) : "—");
        });

        TableColumn<FournisseurJpaEntity, Void> actionsCol = (TableColumn<FournisseurJpaEntity, Void>) columns.get(7);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn = new Button("✏");
            private final Button histBtn = new Button("📋");
            private final Button delBtn  = new Button("🗑");
            {
                editBtn.getStyleClass().addAll("btn-secondary", "btn-sm");
                histBtn.getStyleClass().addAll("btn-outline", "btn-sm");
                delBtn.getStyleClass().addAll("btn-danger", "btn-sm");
                Tooltip.install(editBtn, new Tooltip("Modifier"));
                Tooltip.install(histBtn, new Tooltip("Historique"));
                Tooltip.install(delBtn, new Tooltip("Supprimer"));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                FournisseurJpaEntity f = getTableView().getItems().get(getIndex());
                editBtn.setOnAction(e -> { fournisseurTable.getSelectionModel().select(f); handleEditSelected(); });
                histBtn.setOnAction(e -> { fournisseurTable.getSelectionModel().select(f); handleViewHistory(); });
                delBtn.setOnAction(e -> { fournisseurTable.getSelectionModel().select(f); handleDeleteSelected(); });
                setGraphic(new javafx.scene.layout.HBox(4, editBtn, histBtn, delBtn));
            }
        });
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
            filteredData.setPredicate(p -> p.getNom().toLowerCase().contains(lq)
                    || (p.getContact() != null && p.getContact().toLowerCase().contains(lq))
                    || (p.getTelephone() != null && p.getTelephone().toLowerCase().contains(lq)));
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
            if (statusLabel != null) statusLabel.setText(count + " fournisseur(s)");
        }
    }

    @FXML private void handlePrevPage() {
        if (pagination != null) { pagination.previous(); updateStatusBar(); }
    }

    @FXML private void handleNextPage() {
        if (pagination != null) { pagination.next(); updateStatusBar(); }
    }

    private void loadData() {
        fournisseurTable.setPlaceholder(new ProgressIndicator());
        executor.submit(new FxTask<>(
            () -> fournisseurRepository.findAll(),
            result -> {
                masterData = FXCollections.observableArrayList(result);
                filteredData = new FilteredList<>(masterData);
                pagination = new PaginationHelper<>(filteredData, 50);
                fournisseurTable.setItems(pagination.getPageView());
                fournisseurTable.setPlaceholder(new Label("Aucune donnée"));
                updateStatusBar();
            },
            error -> {
                fournisseurTable.setPlaceholder(new Label("Erreur : " + error.getMessage()));
            }
        ));
    }

    @FXML
    public void handleAdd() {
        navInvalidateAndGo(Route.FOURNISSEURS_FORM);
    }

    @FXML
    public void handleEdit() {
        handleEditSelected();
    }

    public void handleEditSelected() {
        FournisseurJpaEntity selected = fournisseurTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Sélection", "Veuillez sélectionner un fournisseur.");
            return;
        }
        FournisseurJpaEntity updated = showForm(selected);
        if (updated != null) {
            updated.setId(selected.getId());
            updated.setCreatedAt(selected.getCreatedAt());
            fournisseurRepository.save(updated);
            loadData();
            showInfo("Succès", "Fournisseur modifié avec succès.");
        }
    }

    @FXML
    public void handleDelete() {
        handleDeleteSelected();
    }

    public void handleDeleteSelected() {
        FournisseurJpaEntity selected = fournisseurTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Sélection", "Veuillez sélectionner un fournisseur.");
            return;
        }
        Optional<ButtonType> result = showConfirm("Confirmation", "Supprimer " + selected.getNom() + " ?");
        if (result.isPresent() && result.get() == ButtonType.OK) {
            fournisseurRepository.delete(selected);
            loadData();
            showInfo("Succès", "Fournisseur supprimé.");
        }
    }

    @FXML
    public void handleViewHistory() {
        FournisseurJpaEntity selected = fournisseurTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Sélection", "Veuillez sélectionner un fournisseur.");
            return;
        }
        showInfo("Historique des achats",
                "Fournisseur: " + selected.getNom()
                + "\nContact: " + (selected.getContact() != null ? selected.getContact() : "-")
                + "\nTotal achats: " + (selected.getTotalAchats() != null ? String.format("%.2f", selected.getTotalAchats()) : "0,00"));
    }

    @FXML
    public void handleExportPdf() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Exporter en PDF");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));
        fc.setInitialFileName("fournisseurs.pdf");
        File file = fc.showSaveDialog(fournisseurTable.getScene().getWindow());
        if (file != null) {
            Platform.runLater(() -> {
                try (OutputStream out = new FileOutputStream(file)) {
                    List<FournisseurJpaEntity> items = fournisseurTable.getItems();
                    List<String[]> rows = items.stream().map(f -> new String[]{
                        f.getNom() != null ? f.getNom() : "",
                        f.getContact() != null ? f.getContact() : "",
                        f.getTelephone() != null ? f.getTelephone() : "",
                        f.getEmail() != null ? f.getEmail() : "",
                        f.getAdresse() != null ? f.getAdresse() : ""
                    }).collect(Collectors.toList());
                    pdfTemplateEngine.generateReport("Liste des fournisseurs", null,
                        new String[]{"Nom","Contact","Téléphone","Email","Adresse"}, rows, out);
                    showInfo("Export PDF", "Export terminé : " + file.getName());
                } catch (Exception e) {
                    showWarning("Erreur d'export", e.getMessage());
                }
            });
        }
    }

    @FXML
    public void handleExportExcel() {
        showInfo("Export Excel", "Export Excel des fournisseurs (fonctionnalité à venir).");
    }

    @FXML
    public void handleRefresh() {
        loadData();
    }

    @FXML
    public void handleRateFournisseur() {
        FournisseurJpaEntity selected = fournisseurTable.getSelectionModel().getSelectedItem();
        if (selected == null) { showWarning("Sélection", "Veuillez sélectionner un fournisseur."); return; }
        int note = selected.getNote();
        showInfo("Évaluation", "Évaluation du fournisseur " + selected.getNom() + "\nNote actuelle : " + (note > 0 ? "★".repeat(note) : "—") + "\n(Intégrer le dialogue de notation)");
    }

    @FXML
    public void handleOrderFromFournisseur() {
        FournisseurJpaEntity selected = fournisseurTable.getSelectionModel().getSelectedItem();
        if (selected == null) { showWarning("Sélection", "Veuillez sélectionner un fournisseur."); return; }
        showInfo("Commande", "Passer une commande à " + selected.getNom() + "\n(Intégrer le module commande fournisseur)");
    }

    @FXML
    public void handleBack() {
        navigationManager.navigateTo(Route.DASHBOARD);
    }

    @FXML public void handleCloseForm() { navInvalidateAndGo(Route.FOURNISSEURS_LIST); }

    @FXML
    public void handleSaveForm() {
        if (nomField.getText().isBlank()) { error("Validation", "Le nom est obligatoire."); return; }
        try {
            FournisseurJpaEntity f = FournisseurJpaEntity.builder()
                .nom(nomField.getText().trim())
                .typeFournisseur(typeCombo.getValue())
                .contact(contactField.getText().trim())
                .telephone(telephoneField.getText().trim())
                .email(emailField.getText().trim())
                .adresse(adresseField.getText().trim())
                .ville(villeField.getText().trim())
                .actif(true)
                .totalAchats(BigDecimal.ZERO)
                .build();
            fournisseurRepository.save(f);
            navInvalidateAndGo(Route.FOURNISSEURS_LIST);
        } catch (Exception e) {
            error("Erreur", "Impossible d'enregistrer : " + e.getMessage());
        }
    }

    private void navInvalidateAndGo(Route r) {
        navigationManager.invalidateCache(r);
        navigationManager.navigateTo(r);
    }

    private void setupFormScreen() {
        typeCombo.setItems(FXCollections.observableArrayList("Matière première", "Emballage", "Service", "Autre"));
        typeCombo.getSelectionModel().selectFirst();
    }

    private void error(String t, String m) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait();
    }

    private FournisseurJpaEntity showForm(FournisseurJpaEntity existing) {
        Dialog<FournisseurJpaEntity> dialog = new Dialog<>();
        boolean isEdit = existing != null;
        dialog.setTitle(isEdit ? "Modifier fournisseur" : "Ajouter fournisseur");

        TextField nomField = new TextField(isEdit ? existing.getNom() : "");
        TextField contactField = new TextField(isEdit ? existing.getContact() : "");
        TextField telephoneField = new TextField(isEdit ? existing.getTelephone() : "");
        TextField emailField = new TextField(isEdit ? existing.getEmail() : "");
        TextArea adresseArea = new TextArea(isEdit ? existing.getAdresse() : "");
        TextField villeField = new TextField(isEdit ? existing.getVille() : "");
        ComboBox<String> typeCombo = new ComboBox<>(FXCollections.observableArrayList("Matière première", "Emballage", "Service", "Autre"));
        typeCombo.setValue(isEdit ? existing.getTypeFournisseur() : "Matière première");
        TextField conditionsField = new TextField(isEdit ? existing.getConditionsPaiement() : "");
        CheckBox actifCheck = new CheckBox("Actif");
        actifCheck.setSelected(isEdit ? existing.isActif() : true);

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.add(new Label("Nom:"), 0, 0); grid.add(nomField, 1, 0);
        grid.add(new Label("Contact:"), 0, 1); grid.add(contactField, 1, 1);
        grid.add(new Label("Téléphone:"), 0, 2); grid.add(telephoneField, 1, 2);
        grid.add(new Label("Email:"), 0, 3); grid.add(emailField, 1, 3);
        grid.add(new Label("Adresse:"), 0, 4); grid.add(adresseArea, 1, 4);
        grid.add(new Label("Ville:"), 0, 5); grid.add(villeField, 1, 5);
        grid.add(new Label("Type:"), 0, 6); grid.add(typeCombo, 1, 6);
        grid.add(new Label("Conditions paiement:"), 0, 7); grid.add(conditionsField, 1, 7);
        grid.add(actifCheck, 1, 8);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                return FournisseurJpaEntity.builder()
                        .nom(nomField.getText())
                        .contact(contactField.getText())
                        .telephone(telephoneField.getText())
                        .email(emailField.getText())
                        .adresse(adresseArea.getText())
                        .ville(villeField.getText())
                        .typeFournisseur(typeCombo.getValue())
                        .conditionsPaiement(conditionsField.getText())
                        .actif(actifCheck.isSelected())
                        .totalAchats(isEdit ? existing.getTotalAchats() : BigDecimal.ZERO)
                        .build();
            }
            return null;
        });

        return dialog.showAndWait().orElse(null);
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title); alert.setHeaderText(null); alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title); alert.setHeaderText(null); alert.setContentText(message);
        alert.showAndWait();
    }

    private Optional<ButtonType> showConfirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title); alert.setHeaderText(null); alert.setContentText(message);
        return alert.showAndWait();
    }
}
