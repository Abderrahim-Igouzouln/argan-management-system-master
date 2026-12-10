package ma.argancoop.application.controllers;

import javafx.application.Platform;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import ma.argancoop.core.utils.DebounceUtils;
import ma.argancoop.core.utils.PaginationHelper;
import ma.argancoop.modules.inventaire.data.entities.InventaireJpaEntity;
import ma.argancoop.modules.inventaire.data.entities.LigneInventaireJpaEntity;
import ma.argancoop.modules.inventaire.data.repositories.InventaireJpaRepository;
import ma.argancoop.modules.inventaire.data.repositories.LigneInventaireJpaRepository;
import ma.argancoop.modules.produits.data.entities.ProduitJpaEntity;
import ma.argancoop.modules.produits.data.repositories.ProduitJpaRepository;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class InventaireController {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final InventaireJpaRepository inventaireRepo;
    private final LigneInventaireJpaRepository ligneRepo;
    private final ProduitJpaRepository produitRepo;
    private final ma.argancoop.core.pdf.PdfTemplateEngine pdfTemplateEngine;
    private final DebounceUtils debounce = new DebounceUtils();

    private ObservableList<InventaireJpaEntity> masterData = FXCollections.observableArrayList();
    private FilteredList<InventaireJpaEntity> filteredData;
    private PaginationHelper pagination;

    public InventaireController(InventaireJpaRepository inventaireRepo,
                                LigneInventaireJpaRepository ligneRepo,
                                ProduitJpaRepository produitRepo,
                                ma.argancoop.core.pdf.PdfTemplateEngine pdfTemplateEngine) {
        this.inventaireRepo = inventaireRepo;
        this.ligneRepo = ligneRepo;
        this.produitRepo = produitRepo;
        this.pdfTemplateEngine = pdfTemplateEngine;
    }

    @FXML private TableView<InventaireJpaEntity> inventaireTable;
    @FXML private TableColumn<InventaireJpaEntity, String> colDateDebut;
    @FXML private TableColumn<InventaireJpaEntity, String> colDateFin;
    @FXML private TableColumn<InventaireJpaEntity, String> colStatut;
    @FXML private TableColumn<InventaireJpaEntity, Integer> colNbProduits;
    @FXML private TableColumn<InventaireJpaEntity, Integer> colEcarts;
    @FXML private TableColumn<InventaireJpaEntity, String> colNotes;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> statutFilter;
    @FXML private Label statusLabel;
    @FXML private Button prevPageBtn;
    @FXML private Button nextPageBtn;
    @FXML private Label pageInfoLabel;
    @FXML private VBox lignePanel;
    @FXML private TableView<LigneInventaireJpaEntity> ligneTable;
    @FXML private TableColumn<LigneInventaireJpaEntity, String> colLigneProduit;
    @FXML private TableColumn<LigneInventaireJpaEntity, Integer> colLigneTheorique;
    @FXML private TableColumn<LigneInventaireJpaEntity, Integer> colLignePhysique;
    @FXML private TableColumn<LigneInventaireJpaEntity, Integer> colLigneEcart;
    @FXML private Label inventaireDetailTitle;
    @FXML private Button validerBtn;
    @FXML private Button fermerBtn;
    @FXML private TextField notesField;

    private InventaireJpaEntity selectedInventaire;
    private ObservableList<LigneInventaireJpaEntity> lignesData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        statutFilter.setItems(FXCollections.observableArrayList(
                "Tous", "EN_COURS", "TERMINE", "VALIDE"
        ));
        statutFilter.setValue("Tous");

        colDateDebut.setCellValueFactory(cd ->
                new SimpleStringProperty(cd.getValue().getDateDebut().format(DATE_FMT)));
        colDateFin.setCellValueFactory(cd -> {
            LocalDateTime df = cd.getValue().getDateFin();
            return new SimpleStringProperty(df != null ? df.format(DATE_FMT) : "—");
        });
        colStatut.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getStatut()));
        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                switch (item) {
                    case "EN_COURS" -> setStyle("-fx-text-fill: #C9953C; -fx-font-weight: bold;");
                    case "TERMINE"  -> setStyle("-fx-text-fill: #2196F3; -fx-font-weight: bold;");
                    case "VALIDE"   -> setStyle("-fx-text-fill: #4CAF50; -fx-font-weight: bold;");
                    default -> setStyle("");
                }
            }
        });
        colNbProduits.setCellValueFactory(cd -> {
            int nb = (int) ligneRepo.findByInventaireId(cd.getValue().getId()).stream()
                    .filter(l -> l.getStockPhysique() != null)
                    .count();
            return new SimpleObjectProperty<>(nb);
        });
        colEcarts.setCellValueFactory(cd -> {
            Integer ecarts = (int) ligneRepo.findByInventaireId(cd.getValue().getId()).stream()
                    .filter(l -> {
                        Integer e = l.getEcart();
                        return e != null && e.intValue() != 0;
                    })
                    .count();
            return new SimpleObjectProperty<>(ecarts);
        });
        colNotes.setCellValueFactory(cd -> {
            String n = cd.getValue().getNotes();
            return new SimpleStringProperty(n != null && n.length() > 50 ? n.substring(0, 50) + "..." : n != null ? n : "");
        });

        colLigneProduit.setCellValueFactory(cd ->
                new SimpleStringProperty(cd.getValue().getNomProduitSnapshot() != null
                        ? cd.getValue().getNomProduitSnapshot() : "Produit #" + cd.getValue().getProduitId()));
        colLigneTheorique.setCellValueFactory(cd ->
                new SimpleObjectProperty<>(cd.getValue().getStockTheorique()));
        colLignePhysique.setCellValueFactory(cd -> {
            Integer sp = cd.getValue().getStockPhysique();
            return new SimpleObjectProperty<>(sp != null ? sp : 0);
        });
        colLigneEcart.setCellValueFactory(cd -> {
            Integer e = cd.getValue().getEcart();
            return new SimpleObjectProperty<>(e != null ? e : 0);
        });
        colLigneEcart.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(String.valueOf(item));
                if (item < 0) setStyle("-fx-text-fill: #F44336; -fx-font-weight: bold;");
                else if (item > 0) setStyle("-fx-text-fill: #4CAF50; -fx-font-weight: bold;");
                else setStyle("");
            }
        });

        searchField.textProperty().addListener((obs, o, q) ->
                debounce.debounce(300, this::applyFilter));
        statutFilter.valueProperty().addListener((obs, o, n) -> applyFilter());

        inventaireTable.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) showLignes(n);
        });

        loadData();
    }

    private void loadData() {
        List<InventaireJpaEntity> all = inventaireRepo.findAllByOrderByDateDebutDesc();
        masterData.setAll(all);
        filteredData = new FilteredList<>(masterData);
        inventaireTable.setItems(pagination != null ? pagination.getPageView() : null);
        pagination = new PaginationHelper<>(filteredData, 50);
        inventaireTable.setItems(pagination.getPageView());
        updatePaginationButtons();
        updateStatus();
    }

    private void updatePaginationButtons() {
        if (pagination == null) return;
        if (prevPageBtn != null) prevPageBtn.setDisable(pagination.isFirstPage());
        if (nextPageBtn != null) nextPageBtn.setDisable(pagination.isLastPage());
        if (pageInfoLabel != null) pageInfoLabel.setText(pagination.getPageText());
    }

    private void applyFilter() {
        if (filteredData == null) return;
        String q = searchField.getText() != null ? searchField.getText().toLowerCase() : "";
        String statut = statutFilter.getValue();
        filteredData.setPredicate(inv -> {
            if (!q.isEmpty()) {
                String notes = inv.getNotes() != null ? inv.getNotes().toLowerCase() : "";
                String statutStr = inv.getStatut().toLowerCase();
                if (!notes.contains(q) && !statutStr.contains(q)) return false;
            }
            if (statut != null && !"Tous".equals(statut) && !statut.equals(inv.getStatut())) return false;
            return true;
        });
        pagination.refresh();
        updatePaginationButtons();
        updateStatus();
    }

    private void updateStatus() {
        if (statusLabel != null)
            statusLabel.setText(masterData.size() + " inventaire(s) — "
                    + filteredData.size() + " affiché(s)");
    }

    private void showLignes(InventaireJpaEntity inv) {
        this.selectedInventaire = inv;
        lignesData.setAll(ligneRepo.findByInventaireId(inv.getId()));
        ligneTable.setItems(lignesData);
        inventaireDetailTitle.setText("Détail — " + inv.getDateDebut().format(DATE_FMT));
        lignePanel.setVisible(true);

        boolean isTerminable = "EN_COURS".equals(inv.getStatut());
        boolean isValidable = "TERMINE".equals(inv.getStatut());
        validerBtn.setVisible(isValidable);
        fermerBtn.setText(isTerminable ? "Terminer" : "Fermer");
    }

    @FXML
    public void handleNouvelInventaire() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Nouvel inventaire");
        dialog.setHeaderText("Créer un nouvel inventaire");
        dialog.setContentText("Notes (optionnel) :");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(notes -> {
            InventaireJpaEntity inv = InventaireJpaEntity.builder()
                    .dateDebut(LocalDateTime.now())
                    .statut("EN_COURS")
                    .notes(notes)
                    .build();
            inv = inventaireRepo.save(inv);
            var savedInvId = inv.getId();

            List<ProduitJpaEntity> produits = produitRepo.findAll();
            List<LigneInventaireJpaEntity> lignes = produits.stream().map(p -> {
                int stock = p.getStockActuel();
                return LigneInventaireJpaEntity.builder()
                        .inventaireId(savedInvId)
                        .produitId(p.getId())
                        .stockTheorique(stock)
                        .nomProduitSnapshot(p.getNomFr() != null ? p.getNomFr() : "Produit")
                        .build();
            }).collect(Collectors.toList());
            ligneRepo.saveAll(lignes);

            loadData();
            inventaireTable.getSelectionModel().select(inv);
        });
    }

    @FXML
    public void handleSaisirLigne() {
        if (selectedInventaire == null) return;
        LigneInventaireJpaEntity selected = ligneTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            warn("Sélection", "Sélectionnez une ligne de produit.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(String.valueOf(selected.getStockTheorique()));
        dialog.setTitle("Saisie physique");
        dialog.setHeaderText(selected.getNomProduitSnapshot() + " — Stock théorique : " + selected.getStockTheorique());
        dialog.setContentText("Stock physique compté :");
        dialog.showAndWait().ifPresent(val -> {
            try {
                int physique = Integer.parseInt(val.trim());
                selected.setStockPhysique(physique);
                selected.setEcart(physique - selected.getStockTheorique());
                ligneRepo.save(selected);
                showLignes(selectedInventaire);
            } catch (NumberFormatException e) {
                warn("Erreur", "Veuillez entrer un nombre valide.");
            }
        });
    }

    @FXML
    public void handleTerminerInventaire() {
        if (selectedInventaire == null || !"EN_COURS".equals(selectedInventaire.getStatut())) return;

        List<LigneInventaireJpaEntity> lignes = ligneRepo.findByInventaireId(selectedInventaire.getId());
        long nonSaisies = lignes.stream().filter(l -> l.getStockPhysique() == null).count();
        if (nonSaisies > 0) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Terminer l'inventaire");
            confirm.setHeaderText(nonSaisies + " produit(s) sans saisie physique");
            confirm.setContentText("Ces produits auront un écart de 0. Continuer ?");
            confirm.showAndWait().ifPresent(btn -> {
                if (btn != ButtonType.OK) return;
                lignes.stream().filter(l -> l.getStockPhysique() == null).forEach(l -> {
                    l.setStockPhysique(l.getStockTheorique());
                    l.setEcart(0);
                    ligneRepo.save(l);
                });
                cloturer("TERMINE");
            });
        } else {
            cloturer("TERMINE");
        }
    }

    @FXML
    public void handleValiderInventaire() {
        if (selectedInventaire != null && "TERMINE".equals(selectedInventaire.getStatut())) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Valider l'inventaire");
            confirm.setHeaderText("Valider l'inventaire ?");
            confirm.setContentText("La validation ajustera les stocks des produits concernés.");
            confirm.showAndWait().ifPresent(btn -> {
                if (btn != ButtonType.OK) return;
                List<LigneInventaireJpaEntity> lignes = ligneRepo.findByInventaireId(selectedInventaire.getId());
                for (LigneInventaireJpaEntity l : lignes) {
                    if (l.getStockPhysique() != null) {
                        produitRepo.findById(l.getProduitId()).ifPresent(p -> {
                            p.setStockActuel(l.getStockPhysique());
                            produitRepo.save(p);
                        });
                    }
                }
                cloturer("VALIDE");
            });
        }
    }

    private void cloturer(String statut) {
        if (selectedInventaire == null) return;
        selectedInventaire.setStatut(statut);
        selectedInventaire.setDateFin(LocalDateTime.now());
        if (!notesField.getText().isBlank()) {
            String existing = selectedInventaire.getNotes();
            selectedInventaire.setNotes(existing != null
                    ? existing + "\n" + notesField.getText()
                    : notesField.getText());
            notesField.clear();
        }
        inventaireRepo.save(selectedInventaire);
        loadData();
        lignePanel.setVisible(false);
        selectedInventaire = null;
    }

    @FXML
    public void handleExportPdf() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Exporter en PDF");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));
        fc.setInitialFileName("inventaires.pdf");
        File file = fc.showSaveDialog(inventaireTable.getScene().getWindow());
        if (file != null) {
            Platform.runLater(() -> {
                try (OutputStream out = new FileOutputStream(file)) {
                    List<InventaireJpaEntity> items = inventaireTable.getItems();
                    List<String[]> rows = items.stream().map(inv -> new String[]{
                        inv.getDateDebut() != null ? inv.getDateDebut().format(DATE_FMT) : "",
                        inv.getDateFin() != null ? inv.getDateFin().format(DATE_FMT) : "",
                        inv.getStatut() != null ? inv.getStatut() : "",
                        "-",
                        "-",
                        inv.getNotes() != null ? inv.getNotes() : ""
                    }).collect(Collectors.toList());
                    pdfTemplateEngine.generateReport("Liste des inventaires", null,
                        new String[]{"Date début","Date fin","Statut","Produits","Écarts","Notes"}, rows, out);
                    info("Export PDF", "Export terminé : " + file.getName());
                } catch (Exception e) {
                    warn("Erreur d'export", e.getMessage());
                }
            });
        }
    }

    @FXML
    private void handlePrevPage() {
        if (pagination != null) {
            pagination.previous();
            updatePaginationButtons();
        }
    }

    @FXML
    private void handleNextPage() {
        if (pagination != null) {
            pagination.next();
            updatePaginationButtons();
        }
    }

    private void warn(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
        a.setTitle(title); a.setHeaderText(null); a.showAndWait();
    }

    private void info(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setTitle(title); a.setHeaderText(null); a.showAndWait();
    }
}
