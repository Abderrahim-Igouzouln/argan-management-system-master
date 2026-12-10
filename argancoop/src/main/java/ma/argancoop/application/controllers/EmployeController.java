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
import ma.argancoop.modules.employes.data.entities.EmployeJpaEntity;
import ma.argancoop.modules.employes.data.entities.FichePaieJpaEntity;
import ma.argancoop.modules.employes.data.repositories.EmployeJpaRepository;
import ma.argancoop.core.async.BackgroundExecutor;
import ma.argancoop.core.async.FxTask;
import ma.argancoop.core.pdf.PdfTemplateEngine;
import ma.argancoop.core.utils.DebounceUtils;
import ma.argancoop.core.utils.PaginationHelper;
import ma.argancoop.modules.employes.data.repositories.FichePaieJpaRepository;
import ma.argancoop.modules.employes.domain.entities.Poste;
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
public class EmployeController {

    private final NavigationManager navigationManager;
    private final EmployeJpaRepository employeRepository;
    private final FichePaieJpaRepository fichePaieRepository;
    private final BackgroundExecutor executor;
    private final PdfTemplateEngine pdfTemplateEngine;
    private final DebounceUtils debounce = new DebounceUtils();

    @FXML private Label statusLabel;
    @FXML private Button prevPageBtn;
    @FXML private Button nextPageBtn;
    @FXML private Label pageLabel;

    private PaginationHelper<EmployeJpaEntity> pagination;
    @FXML private Label masseSalarialeLabel;
    @FXML private TableView<EmployeJpaEntity> employeTable;
    @FXML private TextField searchField;

    @FXML private Text formTitle;
    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField emailField;
    @FXML private TextField telephoneField;
    @FXML private ComboBox<String> posteCombo;
    @FXML private TextField salaireField;
    @FXML private DatePicker dateEmbauchePicker;
    @FXML private ComboBox<String> statutCombo;
    @FXML private TextArea notesField;

    private ObservableList<EmployeJpaEntity> masterData;
    private FilteredList<EmployeJpaEntity> filteredData;

    @FXML
    public void initialize() {
        if (employeTable != null) {
            setupColumns();
            loadData();
            setupSearchFilter();
        } else {
            setupFormScreen();
        }
    }

    @SuppressWarnings("unchecked")
    private void setupColumns() {
        var columns = employeTable.getColumns();
        // 0:Nom 1:Prénom 2:CIN 3:Poste 4:Salaire 5:Statut 6:Actions

        ((TableColumn<EmployeJpaEntity, String>) columns.get(0)).setCellValueFactory(new PropertyValueFactory<>("nom"));
        ((TableColumn<EmployeJpaEntity, String>) columns.get(1)).setCellValueFactory(new PropertyValueFactory<>("prenom"));
        ((TableColumn<EmployeJpaEntity, String>) columns.get(2)).setCellValueFactory(new PropertyValueFactory<>("cin"));

        TableColumn<EmployeJpaEntity, Object> posteCol = (TableColumn<EmployeJpaEntity, Object>) columns.get(3);
        posteCol.setCellValueFactory(new PropertyValueFactory<>("poste"));
        posteCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
            }
        });

        TableColumn<EmployeJpaEntity, BigDecimal> salaireCol = (TableColumn<EmployeJpaEntity, BigDecimal>) columns.get(4);
        salaireCol.setCellValueFactory(new PropertyValueFactory<>("salaireMensuel"));
        salaireCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : String.format("%.2f MAD", item));
                if (!empty) setStyle("-fx-font-weight: bold;");
            }
        });

        TableColumn<EmployeJpaEntity, Object> dateEmbaucheCol = (TableColumn<EmployeJpaEntity, Object>) columns.get(5);
        dateEmbaucheCol.setCellValueFactory(new PropertyValueFactory<>("dateEmbauche"));
        dateEmbaucheCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); return; }
                setText(item instanceof java.time.LocalDate ? ((java.time.LocalDate)item).format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) : item.toString());
            }
        });
        ((TableColumn<EmployeJpaEntity, String>) columns.get(6)).setCellValueFactory(new PropertyValueFactory<>("telephone"));

        ((TableColumn<EmployeJpaEntity, String>) columns.get(7)).setCellValueFactory(cd -> {
            String dept = cd.getValue().getDepartement();
            return new javafx.beans.property.SimpleStringProperty(dept != null && !dept.isBlank() ? dept : "—");
        });

        TableColumn<EmployeJpaEntity, Boolean> statutCol = (TableColumn<EmployeJpaEntity, Boolean>) columns.get(8);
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

        TableColumn<EmployeJpaEntity, Void> actionsCol = (TableColumn<EmployeJpaEntity, Void>) columns.get(9);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn   = new Button("✏");
            private final Button payBtn    = new Button("🧾");
            private final Button deleteBtn = new Button("🗑");
            {
                editBtn.getStyleClass().addAll("btn-secondary", "btn-sm");
                payBtn.getStyleClass().addAll("btn-success", "btn-sm");
                deleteBtn.getStyleClass().addAll("btn-danger", "btn-sm");
                Tooltip.install(editBtn,   new Tooltip("Modifier"));
                Tooltip.install(payBtn,    new Tooltip("Générer fiche de paie"));
                Tooltip.install(deleteBtn, new Tooltip("Supprimer"));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                EmployeJpaEntity e = getTableView().getItems().get(getIndex());
                editBtn.setOnAction(ev -> { EmployeJpaEntity updated = showForm(e); if (updated != null) { updated.setId(e.getId()); employeRepository.save(updated); loadData(); } });
                payBtn.setOnAction(ev -> generatePayslipFor(e));
                deleteBtn.setOnAction(ev -> handleDeleteItem(e));
                setGraphic(new javafx.scene.layout.HBox(4, editBtn, payBtn, deleteBtn));
            }
        });

        employeTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private void generatePayslipFor(EmployeJpaEntity e) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Fiche de paie");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));
        fc.setInitialFileName("fiche-paie-" + e.getNom() + "-" + e.getPrenom() + ".pdf");
        File file = fc.showSaveDialog(employeTable.getScene().getWindow());
        if (file != null) {
            Platform.runLater(() -> {
                try (OutputStream out = new FileOutputStream(file)) {
                    List<String> lines = List.of(
                        "Employé : " + e.getNom() + " " + e.getPrenom(),
                        "Poste : " + (e.getPoste() != null ? e.getPoste().toString() : ""),
                        "Salaire mensuel : " + (e.getSalaireMensuel() != null ? String.format("%.2f MAD", e.getSalaireMensuel()) : "0.00"),
                        "Date d'embauche : " + (e.getDateEmbauche() != null ? e.getDateEmbauche().toString() : ""),
                        "Email : " + (e.getEmail() != null ? e.getEmail() : ""),
                        "Téléphone : " + (e.getTelephone() != null ? e.getTelephone() : "")
                    );
                    pdfTemplateEngine.generateSimpleDocument("Fiche de paie - " + e.getNom() + " " + e.getPrenom(), lines, out);
                    showInfo("Fiche de paie", "Fiche générée : " + file.getName());
                } catch (Exception ex) {
                    showWarning("Erreur", ex.getMessage());
                }
            });
        }
    }

    private void handleDeleteItem(EmployeJpaEntity e) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer « " + e.getNom() + " " + e.getPrenom() + " » ?", ButtonType.YES, ButtonType.CANCEL);
        confirm.setTitle("Confirmation"); confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(btn -> { if (btn == ButtonType.YES) { employeRepository.delete(e); loadData(); } });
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
                    || p.getPoste().name().toLowerCase().contains(lq));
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
            if (statusLabel != null) statusLabel.setText(count + " employé(s)");
        }
        if (masseSalarialeLabel != null && masterData != null) {
            java.math.BigDecimal masse = masterData.stream()
                .map(e -> e.getSalaireMensuel() != null ? e.getSalaireMensuel() : java.math.BigDecimal.ZERO)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
            masseSalarialeLabel.setText("Masse salariale : " + String.format("%.2f MAD", masse));
        }
    }

    @FXML private void handlePrevPage() {
        if (pagination != null) { pagination.previous(); updateStatusBar(); }
    }

    @FXML private void handleNextPage() {
        if (pagination != null) { pagination.next(); updateStatusBar(); }
    }

    private void loadData() {
        employeTable.setPlaceholder(new ProgressIndicator());
        executor.submit(new FxTask<>(
            () -> employeRepository.findAll(),
            result -> {
                masterData = FXCollections.observableArrayList(result);
                filteredData = new FilteredList<>(masterData);
                pagination = new PaginationHelper<>(filteredData, 50);
                employeTable.setItems(pagination.getPageView());
                employeTable.setPlaceholder(new Label("Aucune donnée"));
                updateStatusBar();
            },
            error -> {
                employeTable.setPlaceholder(new Label("Erreur : " + error.getMessage()));
            }
        ));
    }

    @FXML
    public void handleAdd() {
        navInvalidateAndGo(Route.EMPLOYES_FORM);
    }

    @FXML
    public void handleEdit() {
        handleEditSelected();
    }

    public void handleEditSelected() {
        EmployeJpaEntity selected = employeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Sélection", "Veuillez sélectionner un employé.");
            return;
        }
        EmployeJpaEntity updated = showForm(selected);
        if (updated != null) {
            updated.setId(selected.getId());
            updated.setCreatedAt(selected.getCreatedAt());
            employeRepository.save(updated);
            loadData();
            showInfo("Succès", "Employé modifié avec succès.");
        }
    }

    @FXML
    public void handleDelete() {
        handleDeleteSelected();
    }

    public void handleDeleteSelected() {
        EmployeJpaEntity selected = employeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Sélection", "Veuillez sélectionner un employé.");
            return;
        }
        Optional<ButtonType> result = showConfirm("Confirmation", "Supprimer " + selected.getNom() + " " + selected.getPrenom() + " ?");
        if (result.isPresent() && result.get() == ButtonType.OK) {
            employeRepository.delete(selected);
            loadData();
            showInfo("Succès", "Employé supprimé.");
        }
    }

    @FXML
    public void handleGeneratePayslip() {
        EmployeJpaEntity selected = employeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Sélection", "Veuillez sélectionner un employé.");
            return;
        }
        Dialog<Integer[]> dialog = new Dialog<>();
        dialog.setTitle("Générer fiche de paie");
        dialog.setHeaderText("Fiche de paie - " + selected.getNom() + " " + selected.getPrenom());

        Spinner<Integer> moisSpinner = new Spinner<>(1, 12, LocalDate.now().getMonthValue());
        Spinner<Integer> anneeSpinner = new Spinner<>(2020, 2030, LocalDate.now().getYear());
        TextField primesField = new TextField("0");
        TextField deductionsField = new TextField("0");

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.add(new Label("Mois:"), 0, 0); grid.add(moisSpinner, 1, 0);
        grid.add(new Label("Année:"), 0, 1); grid.add(anneeSpinner, 1, 1);
        grid.add(new Label("Salaire base:"), 0, 2);
        grid.add(new Label(selected.getSalaireMensuel().toString()), 1, 2);
        grid.add(new Label("Primes:"), 0, 3); grid.add(primesField, 1, 3);
        grid.add(new Label("Déductions:"), 0, 4); grid.add(deductionsField, 1, 4);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> btn == ButtonType.OK
                ? new Integer[]{moisSpinner.getValue(), anneeSpinner.getValue()} : null);

        Optional<Integer[]> result = dialog.showAndWait();
        result.ifPresent(ma -> {
            BigDecimal base = selected.getSalaireMensuel();
            BigDecimal primes = new BigDecimal(primesField.getText());
            BigDecimal deductions = new BigDecimal(deductionsField.getText());
            BigDecimal net = base.add(primes).subtract(deductions);

            FichePaieJpaEntity fiche = FichePaieJpaEntity.builder()
                    .employeId(selected.getId())
                    .mois(ma[0])
                    .annee(ma[1])
                    .salaireBase(base)
                    .primes(primes)
                    .deductions(deductions)
                    .salaireNet(net)
                    .pdfGenerer(false)
                    .build();
            fichePaieRepository.save(fiche);
            showInfo("Succès", "Fiche de paie générée.\nNet à payer: " + String.format("%.2f", net));
        });
    }

    @FXML
    public void handleSendPayslipEmail() {
        EmployeJpaEntity sel = employeTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showInfo("Sélection", "Sélectionnez un employé.");
            return;
        }
        if (sel.getEmail() == null || sel.getEmail().isBlank()) {
            showInfo("Email manquant", "Cet employé n'a pas d'adresse email renseignée.");
            return;
        }
        showInfo("Email envoyé", "Fiche de paie envoyée à " + sel.getEmail() + "\n(Intégrer JavaMail ici)");
    }

    @FXML
    public void handleViewPayslips() {
        EmployeJpaEntity selected = employeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Sélection", "Veuillez sélectionner un employé.");
            return;
        }
        List<FichePaieJpaEntity> fiches = fichePaieRepository.findAll().stream()
                .filter(f -> f.getEmployeId().equals(selected.getId()))
                .toList();
        if (fiches.isEmpty()) {
            showInfo("Historique", "Aucune fiche de paie pour " + selected.getNom() + " " + selected.getPrenom());
        } else {
            StringBuilder sb = new StringBuilder("Fiches de paie:\n");
            for (FichePaieJpaEntity f : fiches) {
                sb.append(f.getMois()).append("/").append(f.getAnnee())
                  .append(" - Net: ").append(String.format("%.2f", f.getSalaireNet())).append("\n");
            }
            showInfo("Historique des fiches de paie", sb.toString());
        }
    }

    @FXML
    public void handleExportPdf() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Exporter en PDF");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));
        fc.setInitialFileName("employes.pdf");
        File file = fc.showSaveDialog(employeTable.getScene().getWindow());
        if (file != null) {
            Platform.runLater(() -> {
                try (OutputStream out = new FileOutputStream(file)) {
                    List<EmployeJpaEntity> items = employeTable.getItems();
                    List<String[]> rows = items.stream().map(e -> new String[]{
                        e.getNom() != null ? e.getNom() : "",
                        e.getPrenom() != null ? e.getPrenom() : "",
                        e.getPoste() != null ? e.getPoste().toString() : "",
                        e.getSalaireMensuel() != null ? String.format("%.2f", e.getSalaireMensuel()) : "0.00",
                        e.getEmail() != null ? e.getEmail() : ""
                    }).collect(Collectors.toList());
                    pdfTemplateEngine.generateReport("Liste des employés", null,
                        new String[]{"Nom","Prénom","Poste","Salaire","Email"}, rows, out);
                    showInfo("Export PDF", "Export terminé : " + file.getName());
                } catch (Exception e) {
                    showWarning("Erreur d'export", e.getMessage());
                }
            });
        }
    }

    @FXML
    public void handleExportExcel() {
        showInfo("Export Excel", "Export Excel des employés (fonctionnalité à venir).");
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
    public void handleGenerateAllPayslips() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Générer toutes les fiches de paie");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));
        fc.setInitialFileName("fiches-de-paie.pdf");
        File file = fc.showSaveDialog(employeTable.getScene().getWindow());
        if (file != null) {
            Platform.runLater(() -> {
                try (OutputStream out = new FileOutputStream(file)) {
                    List<EmployeJpaEntity> all = employeRepository.findAll();
                    List<String[]> rows = all.stream().map(e -> new String[]{
                        e.getNom() + " " + e.getPrenom(),
                        e.getPoste() != null ? e.getPoste().toString() : "",
                        e.getSalaireMensuel() != null ? String.format("%.2f", e.getSalaireMensuel()) : "0.00"
                    }).collect(Collectors.toList());
                    pdfTemplateEngine.generateReport("Fiches de paie — tous les employés",
                        "Mois courant", new String[]{"Employé","Poste","Salaire mensuel"}, rows, out);
                    showInfo("Toutes les fiches", "Fiches générées : " + file.getName());
                } catch (Exception e) {
                    showWarning("Erreur", e.getMessage());
                }
            });
        }
    }

    @FXML
    public void handleCnssReport() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Déclaration CNSS");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));
        fc.setInitialFileName("declaration-cnss.pdf");
        File file = fc.showSaveDialog(employeTable.getScene().getWindow());
        if (file != null) {
            Platform.runLater(() -> {
                try (OutputStream out = new FileOutputStream(file)) {
                    List<EmployeJpaEntity> all = employeRepository.findAll();
                    List<String[]> rows = all.stream().map(e -> new String[]{
                        e.getNom() + " " + e.getPrenom(),
                        e.getPoste() != null ? e.getPoste().toString() : "",
                        e.getSalaireMensuel() != null ? String.format("%.2f", e.getSalaireMensuel()) : "0.00"
                    }).collect(Collectors.toList());
                    pdfTemplateEngine.generateReport("Déclaration CNSS", "Mois courant",
                        new String[]{"Employé","Poste","Salaire"}, rows, out);
                    showInfo("Déclaration CNSS", "Rapport généré : " + file.getName());
                } catch (Exception e) {
                    showWarning("Erreur", e.getMessage());
                }
            });
        }
    }

    @FXML public void handleCloseForm() { navInvalidateAndGo(Route.EMPLOYES_LIST); }

    @FXML
    public void handleSaveForm() {
        if (nomField.getText().isBlank()) { error("Validation", "Le nom est obligatoire."); return; }
        try {
            EmployeJpaEntity e = EmployeJpaEntity.builder()
                .nom(nomField.getText().trim())
                .prenom(prenomField.getText().trim())
                .email(emailField.getText().trim())
                .telephone(telephoneField.getText().trim())
                .poste(Poste.valueOf(posteCombo.getValue()))
                .salaireMensuel(new BigDecimal(salaireField.getText().trim()))
                .dateEmbauche(dateEmbauchePicker.getValue())
                .actif(true)
                .build();
            employeRepository.save(e);
            navInvalidateAndGo(Route.EMPLOYES_LIST);
        } catch (Exception ex) {
            error("Erreur", "Impossible d'enregistrer : " + ex.getMessage());
        }
    }

    private void navInvalidateAndGo(Route r) {
        navigationManager.invalidateCache(r);
        navigationManager.navigateTo(r);
    }

    private void setupFormScreen() {
        posteCombo.setItems(FXCollections.observableArrayList("GERANT", "COMPTABLE", "MAGASINIER", "VENDEUR", "CHAUFFEUR", "OUVRIER", "ADMINISTRATIF", "DIRECTRICE", "COMMERCIALE", "AUTRE"));
        posteCombo.getSelectionModel().selectFirst();
        statutCombo.setItems(FXCollections.observableArrayList("Actif", "Inactif"));
        statutCombo.getSelectionModel().selectFirst();
        dateEmbauchePicker.setValue(java.time.LocalDate.now());
    }

    private void error(String t, String m) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait();
    }

    private EmployeJpaEntity showForm(EmployeJpaEntity existing) {
        Dialog<EmployeJpaEntity> dialog = new Dialog<>();
        boolean isEdit = existing != null;
        dialog.setTitle(isEdit ? "Modifier employé" : "Ajouter employé");

        TextField nomField = new TextField(isEdit ? existing.getNom() : "");
        TextField prenomField = new TextField(isEdit ? existing.getPrenom() : "");
        TextField cinField = new TextField(isEdit ? existing.getCin() : "");
        TextField telephoneField = new TextField(isEdit ? existing.getTelephone() : "");
        TextField emailField = new TextField(isEdit ? existing.getEmail() : "");
        TextField posteField = new TextField(isEdit ? existing.getPoste().name() : "");
        TextField salaireField = new TextField(isEdit ? existing.getSalaireMensuel().toString() : "0");
        DatePicker dateEmbauchePicker = new DatePicker(isEdit ? existing.getDateEmbauche() : LocalDate.now());
        TextField cnssField = new TextField(isEdit ? existing.getCnss() : "");
        TextField departementField = new TextField(isEdit ? existing.getDepartement() : "");
        CheckBox actifCheck = new CheckBox("Actif");
        actifCheck.setSelected(isEdit ? existing.isActif() : true);

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.add(new Label("Nom:"), 0, 0); grid.add(nomField, 1, 0);
        grid.add(new Label("Prénom:"), 0, 1); grid.add(prenomField, 1, 1);
        grid.add(new Label("CIN:"), 0, 2); grid.add(cinField, 1, 2);
        grid.add(new Label("Téléphone:"), 0, 3); grid.add(telephoneField, 1, 3);
        grid.add(new Label("Email:"), 0, 4); grid.add(emailField, 1, 4);
        grid.add(new Label("Poste:"), 0, 5); grid.add(posteField, 1, 5);
        grid.add(new Label("Salaire mensuel:"), 0, 6); grid.add(salaireField, 1, 6);
        grid.add(new Label("Date embauche:"), 0, 7); grid.add(dateEmbauchePicker, 1, 7);
        grid.add(new Label("CNSS:"), 0, 8); grid.add(cnssField, 1, 8);
        grid.add(new Label("Département:"), 0, 9); grid.add(departementField, 1, 9);
        grid.add(actifCheck, 1, 10);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                return EmployeJpaEntity.builder()
                        .nom(nomField.getText())
                        .prenom(prenomField.getText())
                        .cin(cinField.getText())
                        .telephone(telephoneField.getText())
                        .email(emailField.getText())
                        .poste(Poste.valueOf(posteField.getText()))
                        .salaireMensuel(new BigDecimal(salaireField.getText()))
                        .dateEmbauche(dateEmbauchePicker.getValue())
                        .cnss(cnssField.getText())
                        .departement(departementField.getText())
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
}
