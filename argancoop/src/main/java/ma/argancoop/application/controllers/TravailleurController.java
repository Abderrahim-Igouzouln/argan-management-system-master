package ma.argancoop.application.controllers;

import javafx.beans.property.SimpleStringProperty;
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
import ma.argancoop.modules.travailleurs.data.entities.PresenceJpaEntity;
import ma.argancoop.modules.travailleurs.data.entities.TravailleurJpaEntity;
import ma.argancoop.modules.travailleurs.data.repositories.PresenceJpaRepository;
import ma.argancoop.modules.travailleurs.data.repositories.TravailleurJpaRepository;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@Scope("prototype")
@RequiredArgsConstructor
public class TravailleurController {

    private final NavigationManager navigationManager;
    private final TravailleurJpaRepository travailleurRepository;
    private final PresenceJpaRepository presenceRepository;
    private final BackgroundExecutor executor;
    private final PdfTemplateEngine pdfTemplateEngine;
    private final DebounceUtils debounce = new DebounceUtils();
    private static UUID displayedTravailleurId;

    @FXML private Label statusLabel;
    @FXML private Button prevPageBtn;
    @FXML private Button nextPageBtn;
    @FXML private Label pageLabel;

    private PaginationHelper<TravailleurJpaEntity> pagination;
    @FXML private Label masseSalarialeLabel;
    @FXML private TableView<TravailleurJpaEntity> travailleurTable;
    @FXML private TextField searchField;

    @FXML private Text formTitle;
    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField telephoneField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private TextField tauxJournalierField;
    @FXML private DatePicker dateEmbauchePicker;
    @FXML private ComboBox<String> statutCombo;
    @FXML private TextArea notesField;
    @FXML private DatePicker datePicker;
    @FXML private TableView<PresenceJpaEntity> presenceTable;

    private ObservableList<TravailleurJpaEntity> masterData;
    private FilteredList<TravailleurJpaEntity> filteredData;

    @FXML
    public void initialize() {
        if (travailleurTable != null) {
            setupColumns();
            loadData();
            setupSearchFilter();
        } else if (presenceTable != null) {
            setupPresenceScreen();
        } else {
            setupFormScreen();
        }
    }

    @SuppressWarnings("unchecked")
    private void setupColumns() {
        var columns = travailleurTable.getColumns();
        // 0:Nom 1:Prénom 2:CIN 3:Téléphone 4:Taux/jour 5:Statut 6:Actions

        ((TableColumn<TravailleurJpaEntity, String>) columns.get(0)).setCellValueFactory(new PropertyValueFactory<>("nom"));
        ((TableColumn<TravailleurJpaEntity, String>) columns.get(1)).setCellValueFactory(new PropertyValueFactory<>("prenom"));
        ((TableColumn<TravailleurJpaEntity, String>) columns.get(2)).setCellValueFactory(new PropertyValueFactory<>("cin"));
        ((TableColumn<TravailleurJpaEntity, String>) columns.get(3)).setCellValueFactory(new PropertyValueFactory<>("telephone"));

        TableColumn<TravailleurJpaEntity, BigDecimal> tauxCol = (TableColumn<TravailleurJpaEntity, BigDecimal>) columns.get(4);
        tauxCol.setCellValueFactory(new PropertyValueFactory<>("tauxJournalier"));
        tauxCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : String.format("%.2f MAD", item));
                if (!empty) setStyle("-fx-font-weight: bold;");
            }
        });

        TableColumn<TravailleurJpaEntity, Long> joursCol = (TableColumn<TravailleurJpaEntity, Long>) columns.get(5);
        joursCol.setCellValueFactory(cd -> {
            java.time.LocalDate now = java.time.LocalDate.now();
            java.time.LocalDate debutMois = now.withDayOfMonth(1);
            java.time.LocalDate finMois = now.withDayOfMonth(now.lengthOfMonth());
            long jours = presenceRepository.findAll().stream()
                .filter(p -> p.getTravailleurId().equals(cd.getValue().getId())
                    && p.isPresent()
                    && !p.getDate().isBefore(debutMois)
                    && !p.getDate().isAfter(finMois))
                .count();
            return new javafx.beans.property.SimpleLongProperty(jours).asObject();
        });

        TableColumn<TravailleurJpaEntity, String> totalMoisCol = (TableColumn<TravailleurJpaEntity, String>) columns.get(6);
        totalMoisCol.setCellValueFactory(cd -> {
            java.time.LocalDate now = java.time.LocalDate.now();
            java.time.LocalDate debutMois = now.withDayOfMonth(1);
            java.time.LocalDate finMois = now.withDayOfMonth(now.lengthOfMonth());
            long jours = presenceRepository.findAll().stream()
                .filter(p -> p.getTravailleurId().equals(cd.getValue().getId())
                    && p.isPresent()
                    && !p.getDate().isBefore(debutMois)
                    && !p.getDate().isAfter(finMois))
                .count();
            BigDecimal total = cd.getValue().getTauxJournalier().multiply(BigDecimal.valueOf(jours));
            return new javafx.beans.property.SimpleStringProperty(String.format("%.2f MAD", total));
        });

        TableColumn<TravailleurJpaEntity, Boolean> statutCol = (TableColumn<TravailleurJpaEntity, Boolean>) columns.get(7);
        statutCol.setCellValueFactory(new PropertyValueFactory<>("actif"));
        statutCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); return; }
                Label badge = new Label(item ? "Actif" : "Inactif");
                badge.getStyleClass().add(item ? "badge-active" : "badge-inactive");
                setGraphic(badge); setText(null);
            }
        });

        TableColumn<TravailleurJpaEntity, Void> actionsCol = (TableColumn<TravailleurJpaEntity, Void>) columns.get(8);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final javafx.scene.control.Button editBtn   = new javafx.scene.control.Button("✏");
            private final javafx.scene.control.Button presBtn   = new javafx.scene.control.Button("📋");
            private final javafx.scene.control.Button deleteBtn = new javafx.scene.control.Button("🗑");
            {
                editBtn.getStyleClass().addAll("btn-secondary", "btn-sm");
                presBtn.getStyleClass().addAll("btn-outline", "btn-sm");
                deleteBtn.getStyleClass().addAll("btn-danger", "btn-sm");
                javafx.scene.control.Tooltip.install(editBtn,   new javafx.scene.control.Tooltip("Modifier"));
                javafx.scene.control.Tooltip.install(presBtn,   new javafx.scene.control.Tooltip("Présences"));
                javafx.scene.control.Tooltip.install(deleteBtn, new javafx.scene.control.Tooltip("Supprimer"));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                TravailleurJpaEntity t = getTableView().getItems().get(getIndex());
                editBtn.setOnAction(e -> handleEditItem(t));
                presBtn.setOnAction(e -> handlePresenceForItem(t));
                deleteBtn.setOnAction(e -> handleDeleteItem(t));
                setGraphic(new javafx.scene.layout.HBox(4, editBtn, presBtn, deleteBtn));
            }
        });

        travailleurTable.setColumnResizePolicy(javafx.scene.control.TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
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
                    || p.getPrenom().toLowerCase().contains(lq)
                    || (p.getCin() != null && p.getCin().toLowerCase().contains(lq)));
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
            if (statusLabel != null) statusLabel.setText(count + " travailleur(s)");
        }
    }

    @FXML private void handlePrevPage() {
        if (pagination != null) { pagination.previous(); updateStatusBar(); }
    }

    @FXML private void handleNextPage() {
        if (pagination != null) { pagination.next(); updateStatusBar(); }
    }

    private void loadData() {
        travailleurTable.setPlaceholder(new ProgressIndicator());
        executor.submit(new FxTask<>(
            () -> travailleurRepository.findAll(),
            result -> {
                masterData = FXCollections.observableArrayList(result);
                filteredData = new FilteredList<>(masterData);
                pagination = new PaginationHelper<>(filteredData, 50);
                travailleurTable.setItems(pagination.getPageView());
                travailleurTable.setPlaceholder(new Label("Aucune donnée"));
                updateStatusBar();
            },
            error -> {
                travailleurTable.setPlaceholder(new Label("Erreur : " + error.getMessage()));
            }
        ));
    }

    @FXML
    public void handleAdd() {
        navInvalidateAndGo(Route.TRAVAILLEURS_FORM);
    }

    @FXML
    public void handleEdit() {
        handleEditSelected();
    }

    public void handleEditSelected() {
        TravailleurJpaEntity selected = travailleurTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Sélection", "Veuillez sélectionner un travailleur.");
            return;
        }
        TravailleurJpaEntity updated = showForm(selected);
        if (updated != null) {
            updated.setId(selected.getId());
            updated.setCreatedAt(selected.getCreatedAt());
            travailleurRepository.save(updated);
            loadData();
            showInfo("Succès", "Travailleur modifié avec succès.");
        }
    }

    @FXML
    public void handleDelete() {
        handleDeleteSelected();
    }

    public void handleDeleteSelected() {
        TravailleurJpaEntity selected = travailleurTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Sélection", "Veuillez sélectionner un travailleur.");
            return;
        }
        Optional<ButtonType> result = showConfirm("Confirmation", "Supprimer " + selected.getNom() + " " + selected.getPrenom() + " ?");
        if (result.isPresent() && result.get() == ButtonType.OK) {
            travailleurRepository.delete(selected);
            loadData();
            showInfo("Succès", "Travailleur supprimé.");
        }
    }

    @FXML
    public void handlePresence() {
        TravailleurJpaEntity selected = travailleurTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Sélection", "Veuillez sélectionner un travailleur.");
            return;
        }
        Dialog<PresenceJpaEntity> dialog = new Dialog<>();
        dialog.setTitle("Gestion des présences");
        dialog.setHeaderText("Présence - " + selected.getNom() + " " + selected.getPrenom());

        DatePicker datePicker = new DatePicker(LocalDate.now());
        ComboBox<String> statusCombo = new ComboBox<>(FXCollections.observableArrayList("Présent", "Absent"));
        statusCombo.getSelectionModel().selectFirst();
        TextField tauxField = new TextField(selected.getTauxJournalier().toString());
        TextArea notesArea = new TextArea();

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.add(new Label("Date:"), 0, 0); grid.add(datePicker, 1, 0);
        grid.add(new Label("Statut:"), 0, 1); grid.add(statusCombo, 1, 1);
        grid.add(new Label("Taux appliqué:"), 0, 2); grid.add(tauxField, 1, 2);
        grid.add(new Label("Notes:"), 0, 3); grid.add(notesArea, 1, 3);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                return PresenceJpaEntity.builder()
                        .travailleurId(selected.getId())
                        .date(datePicker.getValue())
                        .present("Présent".equals(statusCombo.getValue()))
                        .tauxApplique(new BigDecimal(tauxField.getText()))
                        .notes(notesArea.getText())
                        .build();
            }
            return null;
        });

        Optional<PresenceJpaEntity> result = dialog.showAndWait();
        result.ifPresent(presence -> {
            presenceRepository.save(presence);
            showInfo("Succès", "Présence enregistrée.");
        });
    }

    @FXML
    public void handleCalculateSalary() {
        TravailleurJpaEntity selected = travailleurTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Sélection", "Veuillez sélectionner un travailleur.");
            return;
        }
        Dialog<String[]> dialog = new Dialog<>();
        dialog.setTitle("Calcul du salaire");
        dialog.setHeaderText("Salaire - " + selected.getNom() + " " + selected.getPrenom());

        DatePicker debutPicker = new DatePicker();
        DatePicker finPicker = new DatePicker();

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.add(new Label("Période début:"), 0, 0); grid.add(debutPicker, 1, 0);
        grid.add(new Label("Période fin:"), 0, 1); grid.add(finPicker, 1, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> btn == ButtonType.OK ? new String[]{
                debutPicker.getValue().toString(), finPicker.getValue().toString()} : null);

        Optional<String[]> result = dialog.showAndWait();
        result.ifPresent(period -> {
            LocalDate debut = LocalDate.parse(period[0]);
            LocalDate fin = LocalDate.parse(period[1]);
            long joursTravailles = presenceRepository.findAll().stream()
                    .filter(p -> p.getTravailleurId().equals(selected.getId())
                            && p.isPresent()
                            && !p.getDate().isBefore(debut)
                            && !p.getDate().isAfter(fin))
                    .count();
            BigDecimal salaire = selected.getTauxJournalier().multiply(BigDecimal.valueOf(joursTravailles));
            showInfo("Salaire calculé",
                    "Période: " + debut + " au " + fin + "\n"
                    + "Jours travaillés: " + joursTravailles + "\n"
                    + "Salaire: " + String.format("%.2f", salaire));
        });
    }

    @FXML
    public void handlePaymentHistory() {
        TravailleurJpaEntity selected = travailleurTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Sélection", "Veuillez sélectionner un travailleur.");
            return;
        }
        showInfo("Historique des paiements",
                "Historique des paiements pour " + selected.getNom() + " " + selected.getPrenom()
                + "\n(Fonctionnalité complète à venir)");
    }

    @FXML
    public void handleExportPdf() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Exporter en PDF");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));
        fc.setInitialFileName("travailleurs.pdf");
        File file = fc.showSaveDialog(travailleurTable.getScene().getWindow());
        if (file != null) {
            Platform.runLater(() -> {
                try (OutputStream out = new FileOutputStream(file)) {
                    List<TravailleurJpaEntity> items = travailleurTable.getItems();
                    List<String[]> rows = items.stream().map(t -> new String[]{
                        t.getNom() != null ? t.getNom() : "",
                        t.getPrenom() != null ? t.getPrenom() : "",
                        t.getTachePrincipale() != null ? t.getTachePrincipale() : "",
                        String.format("%.2f", t.getTauxJournalier())
                    }).collect(Collectors.toList());
                    pdfTemplateEngine.generateReport("Liste des travailleurs", null,
                        new String[]{"Nom","Prénom","Tâche","Taux journalier"}, rows, out);
                    showInfo("Export PDF", "Export terminé : " + file.getName());
                } catch (Exception e) {
                    showWarning("Erreur d'export", e.getMessage());
                }
            });
        }
    }

    @FXML
    public void handleExportExcel() {
        showInfo("Export Excel", "Export Excel des travailleurs (fonctionnalité à venir).");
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
    public void handleMonthlySheet() {
        TravailleurJpaEntity selected = travailleurTable.getSelectionModel().getSelectedItem();
        if (selected == null) { showWarning("Sélection", "Veuillez sélectionner un travailleur."); return; }
        FileChooser fc = new FileChooser();
        fc.setTitle("Feuille de présence mensuelle");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));
        fc.setInitialFileName("presence-" + selected.getNom() + "-" + selected.getPrenom() + ".pdf");
        File file = fc.showSaveDialog(travailleurTable.getScene().getWindow());
        if (file != null) {
            Platform.runLater(() -> {
                try (OutputStream out = new FileOutputStream(file)) {
                    List<PresenceJpaEntity> presences = presenceRepository.findByTravailleurId(selected.getId());
                    List<String[]> rows = presences.stream().map(p -> new String[]{
                        p.getDate() != null ? p.getDate().toString() : "",
                        p.isPresent() ? "Présent" : "Absent",
                        p.getTauxApplique() != null ? String.format("%.2f", p.getTauxApplique()) : "0.00",
                        p.getNotes() != null ? p.getNotes() : ""
                    }).collect(Collectors.toList());
                    pdfTemplateEngine.generateReport(
                        "Feuille de présence — " + selected.getNom() + " " + selected.getPrenom(),
                        "Mois courant",
                        new String[]{"Date","Présence","Taux","Notes"}, rows, out);
                    showInfo("Feuille du mois", "Feuille générée : " + file.getName());
                } catch (Exception e) {
                    showWarning("Erreur", e.getMessage());
                }
            });
        }
    }

    @FXML
    public void handleMarkPaid() {
        TravailleurJpaEntity selected = travailleurTable.getSelectionModel().getSelectedItem();
        if (selected == null) { showWarning("Sélection", "Veuillez sélectionner un travailleur."); return; }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Marquer " + selected.getNom() + " " + selected.getPrenom() + " comme payé pour ce mois ?",
            ButtonType.YES, ButtonType.CANCEL);
        confirm.setTitle("Confirmation"); confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                showInfo("Succès", selected.getNom() + " " + selected.getPrenom() + " marqué comme payé.");
            }
        });
    }

    @FXML public void handleCloseForm() { navInvalidateAndGo(Route.TRAVAILLEURS_LIST); }

    @FXML
    public void handleSavePresence() {
        if (datePicker == null || datePicker.getValue() == null) {
            showWarning("Date requise", "Veuillez sélectionner une date.");
            return;
        }
        LocalDate date = datePicker.getValue();
        List<TravailleurJpaEntity> travailleurs = travailleurRepository.findAll();
        int saved = 0;
        for (TravailleurJpaEntity t : travailleurs) {
            boolean alreadyExists = presenceRepository.findAll().stream()
                .anyMatch(p -> p.getTravailleurId().equals(t.getId()) && p.getDate().equals(date));
            if (!alreadyExists) {
                presenceRepository.save(PresenceJpaEntity.builder()
                    .travailleurId(t.getId())
                    .date(date)
                    .present(true)
                    .tauxApplique(t.getTauxJournalier())
                    .build());
                saved++;
            }
        }
        loadPresenceForDate(date);
        showInfo("Succès", saved + " présence(s) enregistrée(s) pour le " + date);
    }

    @FXML
    public void handleExport() {
        javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
        fc.setTitle("Exporter les présences");
        fc.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("CSV", "*.csv"));
        java.io.File file = fc.showSaveDialog(null);
        if (file == null) return;
        try (java.io.PrintWriter pw = new java.io.PrintWriter(file)) {
            pw.println("Travailleur,Date,Présent,Taux Appliqué,Notes");
            for (PresenceJpaEntity p : presenceTable.getItems()) {
                String nom = getTravailleurName(p.getTravailleurId());
                pw.printf("\"%s\",%s,%s,%.2f,\"%s\"%n",
                    nom, p.getDate(), p.isPresent() ? "Oui" : "Non",
                    p.getTauxApplique() != null ? p.getTauxApplique() : BigDecimal.ZERO,
                    p.getNotes() != null ? p.getNotes() : "");
            }
            showInfo("Export", "Exporté vers " + file.getName());
        } catch (Exception e) {
            showWarning("Erreur", "Export échoué : " + e.getMessage());
        }
    }

    @FXML
    public void handleSaveForm() {
        if (nomField.getText().isBlank()) { error("Validation", "Le nom est obligatoire."); return; }
        try {
            TravailleurJpaEntity t = TravailleurJpaEntity.builder()
                .nom(nomField.getText().trim())
                .prenom(prenomField.getText().trim())
                .telephone(telephoneField.getText().trim())
                .tauxJournalier(new BigDecimal(tauxJournalierField.getText().trim()))
                .actif(true)
                .build();
            travailleurRepository.save(t);
            navInvalidateAndGo(Route.TRAVAILLEURS_LIST);
        } catch (Exception e) {
            error("Erreur", "Impossible d'enregistrer : " + e.getMessage());
        }
    }

    private void navInvalidateAndGo(Route r) {
        navigationManager.invalidateCache(r);
        navigationManager.navigateTo(r);
    }

    private void setupFormScreen() {
        typeCombo.setItems(FXCollections.observableArrayList("Journalier", "Mensuel", "Saisonnier"));
        typeCombo.getSelectionModel().selectFirst();
        statutCombo.setItems(FXCollections.observableArrayList("Actif", "Inactif"));
        statutCombo.getSelectionModel().selectFirst();
        dateEmbauchePicker.setValue(java.time.LocalDate.now());
    }

    private void setupPresenceScreen() {
        setupPresenceColumns();
        datePicker.setValue(java.time.LocalDate.now());
        datePicker.valueProperty().addListener((obs, o, d) -> loadPresenceForDate(d));
        loadPresenceForDate(datePicker.getValue());
    }

    @SuppressWarnings("unchecked")
    private void setupPresenceColumns() {
        var cols = presenceTable.getColumns();
        ((TableColumn<PresenceJpaEntity, String>) cols.get(0)).setCellValueFactory(p ->
            new javafx.beans.property.SimpleStringProperty(getTravailleurName(p.getValue().getTravailleurId())));
        ((TableColumn<PresenceJpaEntity, LocalDate>) cols.get(1)).setCellValueFactory(new PropertyValueFactory<>("date"));
        ((TableColumn<PresenceJpaEntity, java.time.LocalTime>) cols.get(2)).setCellValueFactory(p ->
            new javafx.beans.property.SimpleObjectProperty<>(null));
        ((TableColumn<PresenceJpaEntity, java.time.LocalTime>) cols.get(3)).setCellValueFactory(p ->
            new javafx.beans.property.SimpleObjectProperty<>(null));
        ((TableColumn<PresenceJpaEntity, BigDecimal>) cols.get(4)).setCellValueFactory(p ->
            new javafx.beans.property.SimpleObjectProperty<>(p.getValue().getTauxApplique()));
        ((TableColumn<PresenceJpaEntity, Boolean>) cols.get(5)).setCellValueFactory(new PropertyValueFactory<>("present"));
    }

    private void loadPresenceForDate(java.time.LocalDate date) {
        List<PresenceJpaEntity> list = presenceRepository.findAll().stream()
            .filter(p -> p.getDate().equals(date))
            .collect(java.util.stream.Collectors.toList());
        presenceTable.setItems(FXCollections.observableArrayList(list));
    }

    private String getTravailleurName(UUID id) {
        return travailleurRepository.findById(id)
            .map(t -> t.getNom() + " " + t.getPrenom())
            .orElse("—");
    }

    private void error(String t, String m) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait();
    }

    private TravailleurJpaEntity showForm(TravailleurJpaEntity existing) {
        Dialog<TravailleurJpaEntity> dialog = new Dialog<>();
        boolean isEdit = existing != null;
        dialog.setTitle(isEdit ? "Modifier travailleur" : "Ajouter travailleur");

        TextField nomField = new TextField(isEdit ? existing.getNom() : "");
        TextField prenomField = new TextField(isEdit ? existing.getPrenom() : "");
        TextField cinField = new TextField(isEdit ? existing.getCin() : "");
        TextField telephoneField = new TextField(isEdit ? existing.getTelephone() : "");
        TextField tauxField = new TextField(isEdit ? existing.getTauxJournalier().toString() : "0");
        TextField tacheField = new TextField(isEdit ? existing.getTachePrincipale() : "");
        CheckBox actifCheck = new CheckBox("Actif");
        actifCheck.setSelected(isEdit ? existing.isActif() : true);

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.add(new Label("Nom:"), 0, 0); grid.add(nomField, 1, 0);
        grid.add(new Label("Prénom:"), 0, 1); grid.add(prenomField, 1, 1);
        grid.add(new Label("CIN:"), 0, 2); grid.add(cinField, 1, 2);
        grid.add(new Label("Téléphone:"), 0, 3); grid.add(telephoneField, 1, 3);
        grid.add(new Label("Taux journalier:"), 0, 4); grid.add(tauxField, 1, 4);
        grid.add(new Label("Tâche principale:"), 0, 5); grid.add(tacheField, 1, 5);
        grid.add(actifCheck, 1, 6);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                return TravailleurJpaEntity.builder()
                        .nom(nomField.getText())
                        .prenom(prenomField.getText())
                        .cin(cinField.getText())
                        .telephone(telephoneField.getText())
                        .tauxJournalier(new BigDecimal(tauxField.getText()))
                        .tachePrincipale(tacheField.getText())
                        .actif(actifCheck.isSelected())
                        .build();
            }
            return null;
        });

        return dialog.showAndWait().orElse(null);
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private Optional<ButtonType> showConfirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert.showAndWait();
    }

    private void handleEditItem(TravailleurJpaEntity t) {
        travailleurTable.getSelectionModel().select(t);
        handleEditSelected();
    }

    private void handlePresenceForItem(TravailleurJpaEntity t) {
        displayedTravailleurId = t.getId();
        travailleurTable.getSelectionModel().select(t);
        navigationManager.invalidateCache(Route.PRESENCE);
        navigationManager.navigateTo(Route.PRESENCE);
    }

    private void handleDeleteItem(TravailleurJpaEntity t) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer le travailleur « " + t.getNom() + " " + t.getPrenom() + " » ?",
                ButtonType.YES, ButtonType.CANCEL);
        confirm.setTitle("Confirmation"); confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                travailleurRepository.delete(t);
                loadData();
            }
        });
    }
}
